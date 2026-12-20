package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.formatMoney
import com.example.domain.generateCallScript
import com.example.domain.generateSmsPing
import com.example.domain.generateStageTemplate
import com.example.ui.components.BucketBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTone
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneSoft
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalClearARColors
import com.example.ui.theme.ObsidianVoid
import com.example.viewmodel.ClearARViewModel

private val ESCALATION_STAGES = listOf(
    1 to "Friendly Check-in",
    2 to "Firm Reminder",
    3 to "Late Fee Notice",
    4 to "Executive Warning",
    5 to "Final Formal Demand"
)

private val TONES = listOf("Diplomatic", "Direct", "Firm")

private val OBJECTIONS = listOf(
    "We didn't receive the invoice" to "Confirm the AP email address, resend Stage 2 immediately, and verify receipt before hanging up.",
    "Cash flow delay right now" to "Offer a 50% immediate wire for goodwill with a written date for the remainder within 14 days.",
    "Scope dispute on one item" to "Request remittance on the undisputed portion today and schedule a 15-minute review solely for the disputed line.",
    "Approved for next payment cycle" to "Ask for the exact ACH/check run date and update the invoice status to Promised."
)

@Composable
fun StudioScreen(
    viewModel: ClearARViewModel,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val palette = LocalClearARColors.current
    val ws by viewModel.activeWorkspace.collectAsStateWithLifecycle()
    val enriched by viewModel.enrichedInvoices.collectAsStateWithLifecycle()
    val selectedId by viewModel.selectedInvoiceId.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()

    val selected = remember(enriched, selectedId) {
        enriched.firstOrNull { it.invoice.id == selectedId }
            ?: enriched.filter { it.invoice.status != "Paid" && it.invoice.status != "Written Off" }
                .maxByOrNull { it.priorityScore }
            ?: enriched.firstOrNull()
    }

    var stage by remember(selected?.invoice?.id) {
        mutableIntStateOf(((selected?.invoice?.stage ?: 0) + 1).coerceIn(1, 5))
    }
    var tone by remember { mutableStateOf("Direct") }
    var channelTab by remember { mutableStateOf("email") }
    var invoiceMenuOpen by remember { mutableStateOf(false) }
    var openObjectionIndex by remember { mutableIntStateOf(0) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 900.dp).fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "EXECUTIVE CORRESPONDENCE",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono, letterSpacing = 1.2.sp),
                        color = palette.goldAccent
                    )
                    Text(
                        text = "Escalation Studio",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            if (ws == null || selected == null) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Add an invoice in the Ledger tab to draft escalation notices and demand letters.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.mutedText,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
                return@LazyColumn
            }

            val workspace = ws!!
            val template = generateStageTemplate(stage, selected, workspace, tone, language)
            val smsPing = generateSmsPing(selected, workspace, language)
            val callScript = generateCallScript(selected, workspace, language)

            // Target Invoice Selector
            item {
                Box {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth().testTag("studio_invoice_picker"),
                        tone = GlassTone.GOLD,
                        onClick = { invoiceMenuOpen = true }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${selected.invoice.invoiceCode} · ${selected.invoice.clientName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Total Due: ${formatMoney(selected.feeInfo.totalDue, workspace.currency, language.localeTag)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                    color = palette.goldHighlight
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                BucketBadge(
                                    bucket = selected.bucket,
                                    text = if (selected.daysOverdue > 0) "${selected.daysOverdue}d" else "Current"
                                )
                                Icon(Icons.Outlined.ExpandMore, contentDescription = "Select invoice")
                            }
                        }
                    }
                    DropdownMenu(expanded = invoiceMenuOpen, onDismissRequest = { invoiceMenuOpen = false }) {
                        enriched.forEach { item ->
                            DropdownMenuItem(
                                text = { Text("${item.invoice.invoiceCode} — ${item.invoice.clientName} (${item.daysOverdue}d)") },
                                onClick = {
                                    viewModel.selectInvoice(item.invoice.id)
                                    invoiceMenuOpen = false
                                }
                            )
                        }
                    }
                }
            }

            // 5-Stage Escalation Selector
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ESCALATION_STAGES.forEach { (num, title) ->
                        val active = stage == num
                        Surface(
                            onClick = { stage = num },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) ChampagneGold.copy(alpha = 0.22f) else palette.glassWell,
                            border = BorderStroke(
                                width = if (active) 1.5.dp else 1.dp,
                                color = if (active) ChampagneGold else palette.glassBorder
                            ),
                            modifier = Modifier.testTag("stage_button_$num")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "$num",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold),
                                    color = if (active) palette.goldHighlight else palette.mutedText
                                )
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Tone Switcher
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TONES.forEach { tOption ->
                        val active = tone == tOption
                        Surface(
                            onClick = { tone = tOption },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) ObsidianVoid else palette.glassWell,
                            border = BorderStroke(1.dp, if (active) ChampagneGold else palette.glassBorder),
                            modifier = Modifier.weight(1f).testTag("tone_${tOption.lowercase()}")
                        ) {
                            Box(modifier = Modifier.padding(vertical = 11.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = tOption,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) ChampagneSoft else palette.mutedText
                                )
                            }
                        }
                    }
                }
            }

            // Channel Tabs
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = channelTab == "email",
                        onClick = { channelTab = "email" },
                        leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Email") }
                    )
                    FilterChip(
                        selected = channelTab == "sms",
                        onClick = { channelTab = "sms" },
                        leadingIcon = { Icon(Icons.Outlined.Sms, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("SMS") }
                    )
                    FilterChip(
                        selected = channelTab == "call",
                        onClick = { channelTab = "call" },
                        leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Call Script") }
                    )
                    FilterChip(
                        selected = channelTab == "log",
                        onClick = { channelTab = "log" },
                        leadingIcon = { Icon(Icons.Outlined.History, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Audit (${selected.logs.size})") }
                    )
                }
            }

            // Channel Content Card
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        when (channelTab) {
                            "email" -> {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = palette.glassWell,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = template.subject,
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = palette.glassWell,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = template.body,
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono, lineHeight = 19.sp),
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            viewModel.logFollowUp(selected, stage, "Email")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep, contentColor = Color.White),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.testTag("log_followup_button")
                                    ) {
                                        Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Log Sent")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString("${template.subject}\n\n${template.body}"))
                                            onShowMessage("Email notice copied")
                                        },
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Copy")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val uri = Uri.parse(
                                                "mailto:${Uri.encode(selected.invoice.clientEmail)}" +
                                                    "?subject=${Uri.encode(template.subject)}" +
                                                    "&body=${Uri.encode(template.body)}"
                                            )
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_SENDTO, uri))
                                            }.onFailure {
                                                onShowMessage("No email app available")
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Outlined.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Email App")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val share = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_SUBJECT, template.subject)
                                                putExtra(Intent.EXTRA_TEXT, template.body)
                                            }
                                            context.startActivity(Intent.createChooser(share, "Share Demand Notice"))
                                        },
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Share")
                                    }
                                }
                            }
                            "sms" -> {
                                Text(
                                    text = smsPing,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { viewModel.logFollowUp(selected, stage, "SMS") },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep, contentColor = Color.White),
                                        shape = RoundedCornerShape(12.dp)
                                    ) { Text("Log SMS") }
                                    OutlinedButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(smsPing))
                                            onShowMessage("SMS ping copied")
                                        },
                                        shape = RoundedCornerShape(12.dp)
                                    ) { Text("Copy") }
                                }
                            }
                            "call" -> {
                                Surface(shape = RoundedCornerShape(12.dp), color = palette.glassWell) {
                                    Text(
                                        text = callScript,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                                Text("Objection Handling", style = MaterialTheme.typography.titleSmall, color = palette.goldAccent)
                                OBJECTIONS.forEachIndexed { idx, (q, a) ->
                                    val expanded = openObjectionIndex == idx
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = palette.glassWell,
                                        border = BorderStroke(1.dp, palette.glassBorder),
                                        modifier = Modifier.fillMaxWidth().clickable {
                                            openObjectionIndex = if (expanded) -1 else idx
                                        }
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(q, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                                Icon(
                                                    if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                                    contentDescription = "Toggle response"
                                                )
                                            }
                                            if (expanded) {
                                                Spacer(Modifier.height(6.dp))
                                                Text(a, style = MaterialTheme.typography.bodySmall, color = palette.mutedText)
                                            }
                                        }
                                    }
                                }
                                Button(
                                    onClick = { viewModel.logFollowUp(selected, stage, "Call") },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep, contentColor = Color.White),
                                    shape = RoundedCornerShape(12.dp)
                                ) { Text("Log Call") }
                            }
                            "log" -> {
                                if (selected.logs.isEmpty()) {
                                    Text("No follow-up events recorded yet for this invoice.", style = MaterialTheme.typography.bodySmall, color = palette.subtleText)
                                } else {
                                    selected.logs.forEach { entry ->
                                        Surface(shape = RoundedCornerShape(12.dp), color = palette.glassWell, modifier = Modifier.fillMaxWidth()) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("Stage ${entry.stage} · ${entry.channel}", style = MaterialTheme.typography.titleSmall)
                                                Text(
                                                    entry.timestampIso.take(16).replace("T", " "),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                                    color = palette.subtleText
                                                )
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
    }
}
