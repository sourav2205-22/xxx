package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.InvoiceDecision
import com.example.model.TriageFilterOption
import com.example.model.TriageSortOption
import com.example.model.TriageUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTone
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneSoft
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalClearARColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TriageControlHeader(
    triageState: TriageUiState,
    sortOption: TriageSortOption,
    filterOption: TriageFilterOption,
    openInvoiceCount: Int,
    onRunTriage: () -> Unit,
    onSortChange: (TriageSortOption) -> Unit,
    onFilterChange: (TriageFilterOption) -> Unit
) {
    val palette = LocalClearARColors.current
    val isLoading = triageState is TriageUiState.Loading

    GlassCard(tone = GlassTone.GOLD, cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.FactCheck,
                    contentDescription = null,
                    tint = palette.goldHighlight,
                    modifier = Modifier.size(22.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Calibrated AR Triage",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Yes/No escalation checks, categories & 0–100 risk rubric on $openInvoiceCount active invoices",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedText
                    )
                }
            }

            Button(
                onClick = onRunTriage,
                enabled = !isLoading && openInvoiceCount > 0,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep, contentColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("run_triage_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Scoring Portfolio...", style = MaterialTheme.typography.labelLarge)
                } else {
                    Icon(
                        imageVector = if (triageState is TriageUiState.Success) Icons.Outlined.Refresh else Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (triageState is TriageUiState.Success) "Re-score Portfolio" else "Sort, Score & Decide",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            if (triageState is TriageUiState.Success) {
                val decisions = triageState.decisions
                val escCount = decisions.count { it.escalateNow }
                val waiveCount = decisions.count { it.waiveLateFee }
                val avgRisk = if (decisions.isNotEmpty()) decisions.sumOf { it.riskScore } / decisions.size else 0

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TriageSummaryPill("Evaluated", "${decisions.size}", palette.goldHighlight)
                    TriageSummaryPill("Escalate Now", "$escCount", palette.crimsonText)
                    TriageSummaryPill("Fee Waivers", "$waiveCount", EmeraldBright)
                    TriageSummaryPill("Avg Risk", "$avgRisk/100", MaterialTheme.colorScheme.onSurface)
                }

                // Filter Chips
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TriageFilterOption.entries.forEach { option ->
                        FilterChip(
                            selected = filterOption == option,
                            onClick = { onFilterChange(option) },
                            label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldDeep,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }

                // Sort Chips
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SORT:",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono, fontSize = 10.sp),
                        color = palette.subtleText
                    )
                    TriageSortOption.entries.forEach { option ->
                        FilterChip(
                            selected = sortOption == option,
                            onClick = { onSortChange(option) },
                            label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampagneSoft,
                                selectedLabelColor = Color(0xFF060908)
                            ),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }

                Text(
                    text = "Engine: ${triageState.modelLabel}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono, fontSize = 10.sp),
                    color = palette.subtleText
                )
            }
        }
    }
}

@Composable
private fun TriageSummaryPill(label: String, value: String, valueColor: Color) {
    val palette = LocalClearARColors.current
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = palette.glassWell,
        border = BorderStroke(0.5.dp, palette.glassBorder)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontFamily = JetBrainsMono),
                color = palette.subtleText
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold),
                color = valueColor
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InvoiceDecisionCard(
    decision: InvoiceDecision,
    onJumpToInvoice: (String) -> Unit
) {
    val palette = LocalClearARColors.current
    val riskColor = when {
        decision.riskScore >= 75 -> palette.crimsonText
        decision.riskScore >= 45 -> palette.goldHighlight
        else -> EmeraldBright
    }

    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${decision.invoiceCode} · ${decision.clientName}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ChampagneGold.copy(alpha = 0.16f),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text(
                            text = decision.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = palette.goldHighlight,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = riskColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, riskColor.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${decision.riskScore}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold
                            ),
                            color = riskColor
                        )
                        Text(
                            text = "${decision.confidencePct}% conf",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontFamily = JetBrainsMono),
                            color = palette.mutedText
                        )
                    }
                }
            }

            // Yes/No Decision Checks
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                YesNoDecisionPill(
                    label = "Escalate Now",
                    yes = decision.escalateNow,
                    yesColor = palette.crimsonText,
                    icon = if (decision.escalateNow) Icons.Outlined.Gavel else Icons.Outlined.CheckCircle
                )
                YesNoDecisionPill(
                    label = "Waive Fee",
                    yes = decision.waiveLateFee,
                    yesColor = EmeraldBright,
                    icon = if (decision.waiveLateFee) Icons.Outlined.CheckCircle else Icons.Outlined.WarningAmber
                )
            }

            Text(
                text = decision.rationale,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                onClick = { onJumpToInvoice(decision.invoiceCode) },
                shape = RoundedCornerShape(12.dp),
                color = EmeraldDeep.copy(alpha = 0.22f),
                border = BorderStroke(1.dp, EmeraldDeep.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Open Stage ${decision.recommendedStage} in Studio",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (palette.isDark) ChampagneSoft else EmeraldDeep
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = "Open in Studio",
                        tint = if (palette.isDark) ChampagneSoft else EmeraldDeep,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun YesNoDecisionPill(
    label: String,
    yes: Boolean,
    yesColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    val palette = LocalClearARColors.current
    val fg = if (yes) yesColor else palette.mutedText
    val bg = if (yes) yesColor.copy(alpha = 0.14f) else palette.glassWell
    Surface(
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(0.5.dp, fg.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(13.dp))
            Text(
                text = "$label: ${if (yes) "YES" else "NO"}",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold),
                color = fg
            )
        }
    }
}

@Composable
fun TriageStatusPlaceholder(triageState: TriageUiState) {
    val palette = LocalClearARColors.current
    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
        Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
            when (triageState) {
                is TriageUiState.Idle -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.FactCheck, contentDescription = null, tint = palette.goldHighlight, modifier = Modifier.size(30.dp))
                        Text("Ready to score your ledger", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Tap \"Sort, Score & Decide\" above to run fast rubric scoring, escalation checks, and waiver recommendations with Gemini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedText
                        )
                    }
                }
                is TriageUiState.Loading -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = palette.goldHighlight)
                        Text("Running calibrated risk scoring...", style = MaterialTheme.typography.bodyMedium, color = palette.mutedText)
                    }
                }
                is TriageUiState.Error -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = palette.crimsonText, modifier = Modifier.size(26.dp))
                        Text(triageState.message, style = MaterialTheme.typography.bodySmall, color = palette.crimsonText)
                    }
                }
                is TriageUiState.Success -> {
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
    }
}
