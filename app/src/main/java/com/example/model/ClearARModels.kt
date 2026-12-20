package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val DEFAULT_REF_DATE = "2026-12-19"

enum class CurrencyOption(val code: String, val symbol: String, val label: String) {
    USD("USD", "$", "USD ($)"),
    EUR("EUR", "€", "EUR (€)"),
    GBP("GBP", "£", "GBP (£)"),
    INR("INR", "₹", "INR (₹)"),
    AED("AED", "د.إ", "AED (د.إ)"),
    JPY("JPY", "¥", "JPY (¥)"),
    CAD("CAD", "CA$", "CAD ($)"),
    AUD("AUD", "A$", "AUD ($)");

    companion object {
        fun fromCode(code: String): CurrencyOption =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: USD
    }
}

enum class AppLanguage(val code: String, val shortLabel: String, val displayName: String, val localeTag: String) {
    EN("en", "EN", "English", "en-US"),
    ES("es", "ES", "Español", "es-ES"),
    FR("fr", "FR", "Français", "fr-FR"),
    DE("de", "DE", "Deutsch", "de-DE"),
    HI("hi", "HI", "हिन्दी", "hi-IN"),
    AR("ar", "AR", "العربية", "ar-AE"),
    JA("ja", "JA", "日本語", "ja-JP");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EN
    }
}

enum class AgingBucket(val key: String, val label: String, val recoveryWeight: Double) {
    CURRENT("current", "Current", 0.98),
    DAYS_1_30("1-30", "1–30 Days", 0.92),
    DAYS_31_60("31-60", "31–60 Days", 0.80),
    DAYS_61_90("61-90", "61–90 Days", 0.62),
    DAYS_90_PLUS("90+", "90+ Days", 0.40)
}

val INVOICE_STATUS_OPTIONS = listOf(
    "Open", "Partial", "Escalated", "Promised", "Disputed", "Paid", "Written Off"
)

@Keep
@IgnoreExtraProperties
data class Workspace(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "Northwind Studio",
    val currency: String = "USD",
    val refDate: String = DEFAULT_REF_DATE,
    val businessName: String = "Northwind Digital Studio LLC",
    val contactName: String = "Morgan Vance",
    val senderEmail: String = "billing@yourstudio.example",
    val senderPhone: String = "+1 (512) 555-0194",
    val senderAddress: String = "410 Market Street, Suite 200, Austin, TX 78701",
    val paymentLink: String = "https://pay.yourstudio.example/invoice",
    val wireInstructions: String = "ACH Routing: 021000021 · Account: ****4821",
    val defaultTerms: String = "Net 30",
    val annualInterestRate: Double = 12.0,
    val flatLateFee: Double = 35.0,
    val gracePeriodDays: Int = 5,
    val autoCalculateFees: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Invoice(
    @DocumentId val id: String = "",
    val userId: String = "",
    val workspaceId: String = "",
    val invoiceCode: String = "",
    val clientName: String = "",
    val clientEmail: String = "",
    val contactName: String = "",
    val issueDate: String = "",
    val dueDate: String = DEFAULT_REF_DATE,
    val amount: Double = 0.0,
    val status: String = "Open",
    val stage: Int = 0,
    val notes: String = "",
    val sampleEntry: Boolean = false,
    val followUpLogs: List<Map<String, Any>> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedReport(
    @DocumentId val id: String = "",
    val userId: String = "",
    val workspaceId: String = "",
    val title: String = "",
    val summary: String = "",
    val engineLabel: String = "Local Verified Math",
    val chartType: String = "bars",
    val kpiLabels: List<String> = emptyList(),
    val kpiValues: List<String> = emptyList(),
    val topInvoiceCodes: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserPreferences(
    @DocumentId val id: String = "",
    val userId: String = "",
    val themeMode: String = "dark",
    val glassIntensity: String = "BALANCED",
    val languageCode: String = "en",
    val activeWorkspaceId: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class FollowUpEntry(
    val stage: Int,
    val channel: String,
    val timestampIso: String
)

data class LateFeeInfo(
    val interest: Double,
    val flatFeeApplied: Double,
    val totalFee: Double,
    val totalDue: Double,
    val chargeableDays: Int
)

data class EnrichedInvoice(
    val invoice: Invoice,
    val daysOverdue: Int,
    val bucket: AgingBucket,
    val feeInfo: LateFeeInfo,
    val priorityScore: Double,
    val logs: List<FollowUpEntry>
)

data class BucketSummary(
    val amount: Double = 0.0,
    val count: Int = 0
)

data class PortfolioKpis(
    val totalOutstanding: Double = 0.0,
    val totalOverdue: Double = 0.0,
    val totalLateFees: Double = 0.0,
    val weightedDso: Double = 0.0,
    val weightedRecovery: Double = 0.0,
    val totalCollected: Double = 0.0,
    val overduePercent: Double = 0.0,
    val openCount: Int = 0,
    val overdueCount: Int = 0,
    val hasSampleData: Boolean = false,
    val buckets: Map<AgingBucket, BucketSummary> = AgingBucket.entries.associateWith { BucketSummary() }
)

data class StageTemplate(
    val stage: Int,
    val title: String,
    val subject: String,
    val body: String
)

data class KpiChipData(
    val label: String,
    val value: String
)

data class AnalystMessage(
    val id: String,
    val isUser: Boolean,
    val title: String = "",
    val summary: String,
    val engineLabel: String = "Local Verified Math",
    val chartType: String = "none",
    val kpis: List<KpiChipData> = emptyList(),
    val topInvoiceCodes: List<String> = emptyList(),
    val followUps: List<String> = emptyList(),
    val isStreaming: Boolean = false
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class AiModelTier(
    val label: String,
    val subtitle: String,
    val modelName: String
) {
    GENERAL("Balanced", "Hydrogen · Everyday", "gemini-4-hydrogen"),
    DEEP("Deep", "Hydrogen · Reasoning", "gemini-4-hydrogen"),
    INTERACTIVE("Interactive", "Flash 3.8 · Complex", "gemini-3.8-flash"),
    FAST("Fast", "Flash-Lite · Instant", "gemini-3.5-flash-lite")
}

enum class AnalystPersona(
    val label: String,
    val tagline: String,
    val systemPrompt: String
) {
    STRATEGIST(
        "Strategist",
        "Private-banking AR recovery advisor",
        "You are ClearAR Strategist, a concise private-banking accounts receivable advisor. Ground every number strictly in the provided live ledger snapshot. Give prioritized, actionable recovery plans in plain text bullets without markdown hashes."
    ),
    DIPLOMAT(
        "Diplomat",
        "Client-preserving relationship collector",
        "You are ClearAR Diplomat, an executive client-relationship specialist focused on collecting overdue balances while preserving high-value long-term partnerships. Suggest empathetic wording, structured payment plans, and strategic fee waivers. Ground every number in the live snapshot."
    ),
    AUDITOR(
        "Auditor",
        "Strict credit-risk & dispute analyst",
        "You are ClearAR Auditor, a rigorous credit-risk and compliance analyst. Identify delinquency concentration, aging cliffs, statutory interest exposure, and write-off triggers. Be precise and skeptical. Ground every number in the live snapshot."
    ),
    CFO(
        "CFO",
        "Board-level cash-flow & DSO advisor",
        "You are ClearAR CFO Advisor, speaking directly to founders and finance executives. Focus on working capital velocity, weighted DSO reduction, cash runway impact, and board-ready summaries. Ground every number in the live snapshot."
    )
}

enum class AnalystTab(val label: String) {
    CHAT("Chat"),
    DECIDE("Score & Decide")
}

enum class TriageSortOption(val label: String) {
    RISK_DESC("Risk Score"),
    ESCALATE_FIRST("Escalate First"),
    CONFIDENCE_DESC("Confidence")
}

enum class TriageFilterOption(val label: String) {
    ALL("All"),
    ESCALATE_YES("Escalate: Yes"),
    WAIVE_YES("Waive Fee: Yes")
}

data class InvoiceDecision(
    val invoiceCode: String,
    val clientName: String,
    val riskScore: Int,
    val confidencePct: Int,
    val category: String,
    val escalateNow: Boolean,
    val waiveLateFee: Boolean,
    val recommendedStage: Int,
    val rationale: String
)

sealed interface TriageUiState {
    data object Idle : TriageUiState
    data object Loading : TriageUiState
    data class Success(
        val decisions: List<InvoiceDecision>,
        val modelLabel: String,
        val evaluatedAtMillis: Long
    ) : TriageUiState
    data class Error(val message: String) : TriageUiState
}

