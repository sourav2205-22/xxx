package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AiModelTier
import com.example.model.AnalystMessage
import com.example.model.AnalystPersona
import com.example.model.AnalystTab
import com.example.model.TriageFilterOption
import com.example.model.TriageSortOption
import com.example.model.TriageUiState
import com.example.model.UiState
import com.example.ui.components.AnalystOrb
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTone
import com.example.ui.components.MiniAgingBars
import com.example.ui.components.MiniPortfolioDonut
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneSoft
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalClearARColors
import com.example.ui.theme.ObsidianVoid
import com.example.viewmodel.ClearARViewModel

private val QUICK_PROMPTS = listOf(
    "Analytics" to "Executive AR health summary & aging breakdown",
    "Risk" to "Top 5 highest-risk delinquent clients",
    "Forecast" to "30/60/90 day cash recovery forecast",
    "Reports" to "Board-ready executive collections report",
    "Actions" to "Draft escalation summary for most urgent invoice",
    "Scenario" to "Total late fees and 50% waiver scenario"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnalystScreen(
    viewModel: ClearARViewModel,
    onJumpToInvoiceCode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalClearARColors.current
    val ws by viewModel.activeWorkspace.collectAsStateWithLifecycle()
    val kpis by viewModel.portfolioKpis.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val useGemini by viewModel.analystEngineGemini.collectAsStateWithLifecycle()
    val activeTab by viewModel.analystTab.collectAsStateWithLifecycle()
    val modelTier by viewModel.aiModelTier.collectAsStateWithLifecycle()
    val persona by viewModel.analystPersona.collectAsStateWithLifecycle()
    val thinking by viewModel.analystThinking.collectAsStateWithLifecycle()
    val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val reportsState by viewModel.reportsState.collectAsStateWithLifecycle()
    val triageState by viewModel.triageState.collectAsStateWithLifecycle()
    val triageSort by viewModel.triageSort.collectAsStateWithLifecycle()
    val triageFilter by viewModel.triageFilter.collectAsStateWithLifecycle()
    val enriched by viewModel.enrichedInvoices.collectAsStateWithLifecycle()

    var input by remember { mutableStateOf("") }
    val savedReports = (reportsState as? UiState.Success)?.data.orEmpty()
    val listState = rememberLazyListState()
    val activeInvoiceCount = remember(enriched) {
        enriched.count { it.invoice.status != "Paid" && it.invoice.status != "Written Off" }
    }

    val filteredSortedDecisions = remember(triageState, triageSort, triageFilter) {
        val raw = (triageState as? TriageUiState.Success)?.decisions.orEmpty()
        raw.filter {
            when (triageFilter) {
                TriageFilterOption.ALL -> true
                TriageFilterOption.ESCALATE_YES -> it.escalateNow
                TriageFilterOption.WAIVE_YES -> it.waiveLateFee
            }
        }.let { list ->
            when (triageSort) {
                TriageSortOption.RISK_DESC -> list.sortedByDescending { it.riskScore }
                TriageSortOption.ESCALATE_FIRST -> list.sortedWith(
                    compareByDescending<com.example.model.InvoiceDecision> { it.escalateNow }
                        .thenByDescending { it.riskScore }
                )
                TriageSortOption.CONFIDENCE_DESC -> list.sortedByDescending { it.confidencePct }
            }
        }
    }

    LaunchedEffect(messages.size, activeTab) {
        if (activeTab == AnalystTab.CHAT && messages.isNotEmpty()) {
            // Scroll smoothly toward the latest message without jumping past saved reports unnecessarily
            listState.animateScrollToItem((messages.size + 1).coerceAtLeast(0))
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.widthIn(max = 900.dp).fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header: Mode Switcher (Chat vs Score & Decide) + Engine/Persona/Model Controls
                item {
                    GlassCard(tone = GlassTone.EMERALD, cornerRadius = 22.dp) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AnalystOrb(size = 42.dp, thinking = thinking || triageState is TriageUiState.Loading)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "MULTI-TURN GEMINI & TRIAGE",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono, letterSpacing = 1.1.sp),
                                        color = palette.goldHighlight
                                    )
                                    Text("ClearAR Analyst", style = MaterialTheme.typography.headlineMedium)
                                }
                                if (activeTab == AnalystTab.CHAT && messages.isNotEmpty()) {
                                    TextButton(onClick = viewModel::clearChat) {
                                        Text("Clear", color = palette.goldHighlight)
                                    }
                                }
                            }

                            // Primary Mode Tabs: Chat | Score & Decide
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AnalystTab.entries.forEach { tab ->
                                    val selected = activeTab == tab
                                    Surface(
                                        onClick = { viewModel.setAnalystTab(tab) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) ChampagneSoft else palette.glassWell,
                                        border = BorderStroke(1.dp, if (selected) ChampagneGold else palette.glassBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("analyst_tab_${tab.name.lowercase()}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (tab == AnalystTab.DECIDE) {
                                                Icon(
                                                    Icons.Outlined.FactCheck,
                                                    contentDescription = null,
                                                    tint = if (selected) ObsidianVoid else MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                            }
                                            Text(
                                                text = tab.label,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) ObsidianVoid else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }

                            if (activeTab == AnalystTab.CHAT) {
                                // Engine Toggle: Local Verified vs Gemini AI
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        onClick = { viewModel.setAnalystEngineGemini(false) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (!useGemini) Color(0xFF1F2B27) else palette.glassWell,
                                        border = BorderStroke(1.dp, if (!useGemini) ChampagneGold else palette.glassBorder),
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("engine_local_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "Local Verified",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (!useGemini) ChampagneSoft else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                    Surface(
                                        onClick = { viewModel.setAnalystEngineGemini(true) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (useGemini) EmeraldDeep else palette.glassWell,
                                        border = BorderStroke(1.dp, if (useGemini) ChampagneSoft else palette.glassBorder),
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("engine_gemini_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "Gemini Chat",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (useGemini) Color.White else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }

                                if (useGemini) {
                                    // Persona System Instruction Selector
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "ROLE: ${persona.tagline}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono, fontSize = 10.sp),
                                            color = palette.goldHighlight,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            AnalystPersona.entries.forEach { p ->
                                                FilterChip(
                                                    selected = persona == p,
                                                    onClick = { viewModel.setAnalystPersona(p) },
                                                    label = { Text(p.label, style = MaterialTheme.typography.labelSmall) },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = ChampagneSoft,
                                                        selectedLabelColor = ObsidianVoid
                                                    ),
                                                    modifier = Modifier.minimumInteractiveComponentSize()
                                                )
                                            }
                                        }
                                    }

                                    // Model Tier Routing Selector
                                    Row(
                                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "MODEL:",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono, fontSize = 10.sp),
                                            color = palette.subtleText
                                        )
                                        AiModelTier.entries.forEach { tier ->
                                            FilterChip(
                                                selected = modelTier == tier,
                                                onClick = { viewModel.setAiModelTier(tier) },
                                                label = { Text(tier.label, style = MaterialTheme.typography.labelSmall) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = EmeraldDeep,
                                                    selectedLabelColor = Color.White
                                                ),
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            )
                                        }
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Outlined.Shield, contentDescription = null, tint = palette.goldHighlight, modifier = Modifier.size(13.dp))
                                    Text(
                                        text = if (!useGemini) {
                                            "100% deterministic math on your synced ledger"
                                        } else {
                                            "Multi-turn memory · ${modelTier.modelName} via Firebase AI Logic"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.mutedText
                                    )
                                }
                            }
                        }
                    }
                }

                if (activeTab == AnalystTab.DECIDE) {
                    item {
                        TriageControlHeader(
                            triageState = triageState,
                            sortOption = triageSort,
                            filterOption = triageFilter,
                            openInvoiceCount = activeInvoiceCount,
                            onRunTriage = viewModel::runPortfolioTriage,
                            onSortChange = viewModel::setTriageSort,
                            onFilterChange = viewModel::setTriageFilter
                        )
                    }
                    if (triageState is TriageUiState.Success) {
                        if (filteredSortedDecisions.isEmpty()) {
                            item {
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "No invoices match this decision filter.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.mutedText,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        } else {
                            items(filteredSortedDecisions, key = { "dec-${it.invoiceCode}" }) { decision ->
                                InvoiceDecisionCard(
                                    decision = decision,
                                    onJumpToInvoice = onJumpToInvoiceCode
                                )
                            }
                        }
                    } else {
                        item {
                            TriageStatusPlaceholder(triageState = triageState)
                        }
                    }
                } else {
                    // Quick Prompts
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QUICK_PROMPTS.forEach { (cat, q) ->
                                GlassCard(
                                    cornerRadius = 14.dp,
                                    onClick = { viewModel.sendAnalystPrompt(q) }
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp).widthIn(max = 190.dp)) {
                                        Text(
                                            text = cat.uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono, fontSize = 9.sp),
                                            color = palette.goldAccent
                                        )
                                        Text(
                                            text = q,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Chat Thread
                    items(messages, key = { it.id }) { msg ->
                        AnalystBubble(
                            message = msg,
                            kpisCurrency = ws?.currency ?: "USD",
                            kpisObj = kpis,
                            language = language,
                            onFollowUp = { viewModel.sendAnalystPrompt(it) },
                            onSaveReport = { viewModel.saveReportToCloud(msg) },
                            onShare = {
                                val share = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, msg.title.ifBlank { "ClearAR Report" })
                                    putExtra(Intent.EXTRA_TEXT, "${msg.title}\n\n${msg.summary}")
                                }
                                context.startActivity(Intent.createChooser(share, "Share AR Report"))
                            },
                            onJumpInvoice = onJumpToInvoiceCode
                        )
                    }

                    // Saved Reports Library (Synced in Firestore)
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Outlined.Bookmarks, contentDescription = null, tint = palette.goldAccent, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "Saved Cloud Reports (${savedReports.size})",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                if (savedReports.isEmpty()) {
                                    Text(
                                        text = "Save any analysis above to sync executive reports across all your devices.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.subtleText
                                    )
                                } else {
                                    savedReports.take(10).forEach { rep ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = palette.glassWell,
                                            border = BorderStroke(1.dp, palette.glassBorder),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(rep.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text(rep.engineLabel, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono), color = palette.goldAccent)
                                                }
                                                IconButton(onClick = { viewModel.deleteReport(rep.id) }) {
                                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete report", tint = palette.crimsonText, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Prompt Composer (Chat tab only)
            if (activeTab == AnalystTab.CHAT) {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, palette.glassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = input,
                            onValueChange = { input = it },
                            placeholder = { Text("Ask ${persona.label} a follow-up...") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("analyst_prompt_input")
                        )
                        Button(
                            onClick = {
                                if (input.isNotBlank()) {
                                    viewModel.sendAnalystPrompt(input)
                                    input = ""
                                }
                            },
                            enabled = !thinking && input.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep, contentColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 15.dp),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("analyst_send_button")
                        ) {
                            if (thinking) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = "Analyze", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnalystBubble(
    message: AnalystMessage,
    kpisCurrency: String,
    kpisObj: com.example.model.PortfolioKpis,
    language: com.example.model.AppLanguage,
    onFollowUp: (String) -> Unit,
    onSaveReport: () -> Unit,
    onShare: () -> Unit,
    onJumpInvoice: (String) -> Unit
) {
    val palette = LocalClearARColors.current
    if (message.isUser) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Surface(
                shape = RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp),
                color = EmeraldDeep,
                modifier = Modifier.widthIn(max = 320.dp)
            ) {
                Text(
                    text = message.summary,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }
        return
    }

    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = message.title.ifBlank { "ClearAR Analysis" },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.goldHighlight,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ChampagneGold.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = message.engineLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono, fontSize = 9.sp),
                        color = palette.goldHighlight,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            if (message.kpis.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    message.kpis.forEach { chip ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = palette.glassWell,
                            border = BorderStroke(0.5.dp, palette.glassBorder)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                Text(chip.label.uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = palette.subtleText)
                                Text(chip.value, style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMono))
                            }
                        }
                    }
                }
            }

            if (message.isStreaming && message.summary.isBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = palette.goldHighlight)
                    Text("Generating executive analysis...", style = MaterialTheme.typography.bodySmall, color = palette.mutedText)
                }
            } else {
                Text(
                    text = message.summary,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            when (message.chartType) {
                "bars" -> MiniAgingBars(kpis = kpisObj, currency = kpisCurrency, language = language)
                "donut" -> MiniPortfolioDonut(kpis = kpisObj)
            }

            if (message.topInvoiceCodes.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    message.topInvoiceCodes.forEach { code ->
                        Surface(
                            onClick = { onJumpInvoice(code) },
                            shape = RoundedCornerShape(50),
                            color = EmeraldDeep.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, EmeraldDeep.copy(alpha = 0.5f)),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = "Escalate $code",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                color = if (palette.isDark) ChampagneSoft else EmeraldDeep,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            if (!message.isStreaming && message.summary.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onSaveReport,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Save", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = onShare,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Share", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            if (message.followUps.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    message.followUps.take(2).forEach { fu ->
                        Surface(
                            onClick = { onFollowUp(fu) },
                            shape = RoundedCornerShape(10.dp),
                            color = palette.glassWell,
                            border = BorderStroke(0.5.dp, palette.glassBorder),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = fu,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.mutedText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
