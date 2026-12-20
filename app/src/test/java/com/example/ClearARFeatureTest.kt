package com.example

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.domain.calculateLateFee
import com.example.domain.computePortfolioKpis
import com.example.domain.daysBetween
import com.example.domain.defaultSampleInvoices
import com.example.domain.enrichInvoices
import com.example.domain.exportInvoicesCsv
import com.example.domain.formatMoney
import com.example.domain.generateCallScript
import com.example.domain.generateSmsPing
import com.example.domain.generateStageTemplate
import com.example.domain.getAgingBucket
import com.example.domain.getInitials
import com.example.domain.parseCsvInvoices
import com.example.domain.parseFollowUpLogs
import com.example.domain.runLocalAnalyticsQuery
import com.example.model.AgingBucket
import com.example.model.AiModelTier
import com.example.model.AnalystPersona
import com.example.model.AppLanguage
import com.example.model.CurrencyOption
import com.example.model.InvoiceDecision
import com.example.model.TriageFilterOption
import com.example.model.TriageSortOption
import com.example.model.TriageUiState
import com.example.model.Workspace
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.InvoiceDecisionCard
import com.example.ui.screens.TriageControlHeader
import com.example.ui.theme.ClearARTheme
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ClearARFeatureTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Before
    fun ensureFirebaseInitializedForRobolectric() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(
                context,
                FirebaseOptions.Builder()
                    .setApplicationId("1:000000000000:android:testclearar")
                    .setApiKey("test-api-key-placeholder")
                    .setProjectId("clearar-robolectric-test")
                    .build()
            )
        }
    }

    private val testWorkspace = Workspace(
        id = "ws-test-001",
        userId = "test-user-uid",
        name = "Test Recovery Portfolio",
        currency = "USD",
        refDate = "2026-12-19",
        businessName = "ClearAR QA Labs LLC",
        contactName = "Alex Rivera",
        senderEmail = "qa@clearar.example",
        paymentLink = "https://pay.clearar.example/qa",
        annualInterestRate = 12.0,
        flatLateFee = 35.0,
        gracePeriodDays = 5,
        autoCalculateFees = true
    )

    @Test
    fun `aging buckets and date math match boundaries`() {
        assertEquals(0, daysBetween("2026-12-19", "2026-12-19"))
        assertEquals(-9, daysBetween("2026-12-28", "2026-12-19"))
        assertEquals(30, daysBetween("2026-11-19", "2026-12-19"))
        assertEquals(0, daysBetween("invalid-date", "2026-12-19"))

        assertEquals(AgingBucket.CURRENT, getAgingBucket(0))
        assertEquals(AgingBucket.CURRENT, getAgingBucket(-5))
        assertEquals(AgingBucket.DAYS_1_30, getAgingBucket(1))
        assertEquals(AgingBucket.DAYS_1_30, getAgingBucket(30))
        assertEquals(AgingBucket.DAYS_31_60, getAgingBucket(31))
        assertEquals(AgingBucket.DAYS_31_60, getAgingBucket(60))
        assertEquals(AgingBucket.DAYS_61_90, getAgingBucket(61))
        assertEquals(AgingBucket.DAYS_61_90, getAgingBucket(90))
        assertEquals(AgingBucket.DAYS_90_PLUS, getAgingBucket(91))
    }

    @Test
    fun `late fee calculation respects grace period and toggle`() {
        // Within 5-day grace period => zero fees
        val inGrace = calculateLateFee(1000.0, 5, testWorkspace)
        assertEquals(0.0, inGrace.totalFee, 0.001)
        assertEquals(1000.0, inGrace.totalDue, 0.001)

        // 40 days overdue with 5-day grace => 35 chargeable days
        val overdue = calculateLateFee(3650.0, 40, testWorkspace)
        // interest = 3650 * 0.12 * (35 / 365) = 42.00; + 35 flat = 77.00
        assertEquals(35, overdue.chargeableDays)
        assertEquals(42.0, overdue.interest, 0.001)
        assertEquals(35.0, overdue.flatFeeApplied, 0.001)
        assertEquals(77.0, overdue.totalFee, 0.001)
        assertEquals(3727.0, overdue.totalDue, 0.001)

        // Fees disabled => zero fees
        val disabledWs = testWorkspace.copy(autoCalculateFees = false)
        val noFee = calculateLateFee(5000.0, 90, disabledWs)
        assertEquals(0.0, noFee.totalFee, 0.001)
    }

    @Test
    fun `sample portfolio enrichment and KPI aggregation are exact`() {
        val sample = defaultSampleInvoices(testWorkspace.id)
        assertEquals(9, sample.size)

        val enriched = enrichInvoices(sample, testWorkspace)
        val paidItem = enriched.first { it.invoice.invoiceCode == "INV-2026-109" }
        assertEquals(0, paidItem.daysOverdue)
        assertEquals(0.0, paidItem.feeInfo.totalFee, 0.001)
        assertEquals(0.0, paidItem.priorityScore, 0.001)

        val kpis = computePortfolioKpis(enriched)
        assertEquals(8, kpis.openCount)
        assertEquals(4100.0, kpis.totalCollected, 0.001)
        assertEquals(26330.0, kpis.totalOutstanding, 0.001)
        assertEquals(24380.0, kpis.totalOverdue, 0.001)
        assertEquals(7, kpis.overdueCount)
        assertTrue(kpis.totalLateFees > 0.0)
        assertTrue(kpis.weightedDso > 0.0)
        assertTrue(kpis.hasSampleData)
    }

    @Test
    fun `CSV import handles quotes currency symbols and export neutralizes formulas`() {
        val rawCsv = """
            InvoiceID,ClientName,ClientEmail,Contact,DueDate,Amount,Notes
            INV-QA-1,"Acme, Corp",ap@acme.example,Pat Lee,2026-10-01,"$1,250.50",Website build
            INV-QA-2,=HYPERLINK("bad"),x@y.example,Sam,2026-11-01,500,Design
            INV-SKIP,Zero Client,z@z.example,No,2026-12-01,0,Should skip
        """.trimIndent()

        val imported = parseCsvInvoices(rawCsv, testWorkspace.id)
        assertEquals(2, imported.size)
        assertEquals("Acme, Corp", imported[0].clientName)
        assertEquals(1250.50, imported[0].amount, 0.001)
        assertFalse(imported[0].sampleEntry)

        val exported = exportInvoicesCsv(enrichInvoices(imported, testWorkspace))
        assertTrue(exported.contains("\"InvoiceID\""))
        assertTrue(exported.contains("\"'=HYPERLINK"))
    }

    @Test
    fun `5-stage templates SMS and call scripts include account specifics`() {
        val item = enrichInvoices(defaultSampleInvoices(testWorkspace.id), testWorkspace)
            .first { it.invoice.invoiceCode == "INV-2026-103" }

        for (stage in 1..5) {
            val tpl = generateStageTemplate(stage, item, testWorkspace, "Diplomatic", AppLanguage.EN)
            assertEquals(stage, tpl.stage)
            assertTrue(tpl.subject.contains("INV-2026-103"))
            assertTrue(tpl.body.contains("Elena Vance"))
            if (stage < 5) {
                assertTrue(tpl.body.contains("Hi Elena Vance,"))
            } else {
                assertTrue(tpl.body.contains("FINAL WRITTEN DEMAND FOR PAYMENT"))
            }
            assertTrue(tpl.body.contains(testWorkspace.paymentLink))
        }

        val firmTpl = generateStageTemplate(2, item, testWorkspace, "Firm", AppLanguage.EN)
        assertTrue(firmTpl.body.contains("Dear Elena Vance,"))
        assertTrue(firmTpl.body.contains("Sincerely,"))

        val sms = generateSmsPing(item, testWorkspace, AppLanguage.EN)
        assertTrue(sms.contains("INV-2026-103") && sms.contains(testWorkspace.paymentLink))

        val call = generateCallScript(item, testWorkspace, AppLanguage.EN)
        assertTrue(call.contains("Elena Vance") && call.contains("INV-2026-103"))
    }

    @Test
    fun `local verified AR analyst handles all executive query types`() {
        val enriched = enrichInvoices(defaultSampleInvoices(testWorkspace.id), testWorkspace)
        val kpis = computePortfolioKpis(enriched)

        val health = runLocalAnalyticsQuery("Executive AR health summary", enriched, kpis, testWorkspace, AppLanguage.EN)
        assertEquals("Local Verified Math", health.engineLabel)
        assertEquals("bars", health.chartType)
        assertTrue(health.topInvoiceCodes.isNotEmpty())

        val waiver = runLocalAnalyticsQuery("Show 25% late fee waiver scenario", enriched, kpis, testWorkspace, AppLanguage.EN)
        assertTrue(waiver.title.contains("25%"))

        val forecast = runLocalAnalyticsQuery("30/60/90 day cash recovery forecast", enriched, kpis, testWorkspace, AppLanguage.EN)
        assertEquals(4, forecast.kpis.size)

        val disputed = runLocalAnalyticsQuery("Audit disputed invoices", enriched, kpis, testWorkspace, AppLanguage.EN)
        assertTrue(disputed.topInvoiceCodes.contains("INV-2026-108"))

        val diagnostic = runLocalAnalyticsQuery("Check status for INV-2026-101", enriched, kpis, testWorkspace, AppLanguage.EN)
        assertTrue(diagnostic.title.contains("Harborview Logistics"))
    }

    @Test
    fun `AI tiers personas currency and audit log helpers are valid`() {
        val supportedModels = setOf("gemini-4-hydrogen", "gemini-3.8-flash", "gemini-3.5-flash-lite")
        AiModelTier.entries.forEach { tier ->
            assertTrue("Unexpected model ${tier.modelName}", tier.modelName in supportedModels)
        }
        assertEquals(4, AnalystPersona.entries.size)
        assertEquals(4, AnalystPersona.entries.map { it.systemPrompt }.toSet().size)

        assertEquals(CurrencyOption.EUR, CurrencyOption.fromCode("eur"))
        assertEquals(CurrencyOption.USD, CurrencyOption.fromCode("UNKNOWN"))
        assertEquals(AppLanguage.JA, AppLanguage.fromCode("ja"))
        assertEquals(AppLanguage.EN, AppLanguage.fromCode("zz"))
        assertEquals("HL", getInitials("Harborview Logistics"))
        assertTrue(formatMoney(1250.0, "USD", "en-US").contains("1,250.00"))

        val logs = parseFollowUpLogs(
            listOf(
                mapOf("stage" to 2, "channel" to "SMS", "timestampIso" to "2026-12-01T10:00:00Z"),
                mapOf("channel" to "Email") // missing stage, should be skipped
            )
        )
        assertEquals(1, logs.size)
        assertEquals(2, logs[0].stage)
        assertEquals("SMS", logs[0].channel)
    }

    @Test
    fun `AuthScreen renders Google Sign-In button with testTag`() {
        composeTestRule.setContent {
            ClearARTheme(darkTheme = true) {
                AuthScreen(onAuthSuccess = {})
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("google_sign_in_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `TriageControlHeader and InvoiceDecisionCard render and jump to Studio`() {
        var clickedCode: String? = null
        var runClicked = false
        val sampleDecision = InvoiceDecision(
            invoiceCode = "INV-2026-103",
            clientName = "Redbridge Architecture",
            riskScore = 88,
            confidencePct = 94,
            category = "Legal Review",
            escalateNow = true,
            waiveLateFee = false,
            recommendedStage = 5,
            rationale = "Over 100 days past due on largest open balance."
        )

        composeTestRule.setContent {
            ClearARTheme(darkTheme = true) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    TriageControlHeader(
                        triageState = TriageUiState.Success(listOf(sampleDecision), "gemini-3.5-flash-lite", 0L),
                        sortOption = TriageSortOption.RISK_DESC,
                        filterOption = TriageFilterOption.ALL,
                        openInvoiceCount = 8,
                        onRunTriage = { runClicked = true },
                        onSortChange = {},
                        onFilterChange = {}
                    )
                    InvoiceDecisionCard(
                        decision = sampleDecision,
                        onJumpToInvoice = { clickedCode = it }
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("run_triage_button").performScrollTo().performClick()
        assertTrue(runClicked)

        composeTestRule.onNodeWithText("88").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Escalate Now: YES").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Waive Fee: NO").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Open Stage 5 in Studio").performScrollTo().performClick()
        assertEquals("INV-2026-103", clickedCode)
    }
}
