package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.formatMoney
import com.example.domain.formatMoneyCompact
import com.example.domain.getInitials
import com.example.model.AgingBucket
import com.example.model.EnrichedInvoice
import com.example.model.INVOICE_STATUS_OPTIONS
import com.example.model.Invoice
import com.example.model.UiState
import com.example.ui.components.BucketBadge
import com.example.ui.components.ClearARMonogram
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTone
import com.example.ui.components.bucketColor
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneSoft
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalClearARColors
import com.example.viewmodel.ClearARViewModel
import com.example.viewmodel.SortOption
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkspaceScreen(
    viewModel: ClearARViewModel,
    onEscalateInvoice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalClearARColors.current
    val workspacesState by viewModel.workspacesState.collectAsStateWithLifecycle()
    val activeWorkspace by viewModel.activeWorkspace.collectAsStateWithLifecycle()
    val invoicesState by viewModel.invoicesState.collectAsStateWithLifecycle()
    val filtered by viewModel.filteredInvoices.collectAsStateWithLifecycle()
    val allEnriched by viewModel.enrichedInvoices.collectAsStateWithLifecycle()
    val kpis by viewModel.portfolioKpis.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val bucketFilter by viewModel.bucketFilter.collectAsStateWithLifecycle()
    val statusFilter by viewModel.statusFilter.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()

    var showEditor by remember { mutableStateOf(false) }
    var editingInvoice by remember { mutableStateOf<Invoice?>(null) }
    var showCsvDialog by remember { mutableStateOf(false) }
    var showWorkspaceMenu by remember { mutableStateOf(false) }
    var showNewWorkspaceDialog by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var deleteCandidate by remember { mutableStateOf<EnrichedInvoice?>(null) }
    var confirmClearSample by remember { mutableStateOf(false) }

    val ws = activeWorkspace
    val maxPriority = remember(allEnriched) {
        (allEnriched.maxOfOrNull { it.priorityScore } ?: 1.0).coerceAtLeast(1.0)
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        when {
            workspacesState is UiState.Loading || (ws == null && invoicesState is UiState.Loading) -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = ChampagneSoft)
                    Text("Syncing real-time ledger...", style = MaterialTheme.typography.bodyMedium, color = palette.mutedText)
                }
            }
            workspacesState is UiState.Error -> {
                val err = (workspacesState as UiState.Error).message
                GlassCard(modifier = Modifier.padding(20.dp).align(Alignment.Center), tone = GlassTone.GOLD) {
                    Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.WarningAmber, contentDescription = "Sync error", tint = palette.crimsonText)
                        Spacer(Modifier.height(8.dp))
                        Text(err, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
            ws != null -> {
                val workspacesList = (workspacesState as? UiState.Success)?.data.orEmpty()
                LazyColumn(
                    modifier = Modifier.widthIn(max = 920.dp).fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header with Workspace Switcher & Sync Pill
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                ClearARMonogram(size = 38.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "EXECUTIVE LEDGER",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMono,
                                            letterSpacing = 1.2.sp
                                        ),
                                        color = palette.goldAccent
                                    )
                                    Box {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { showWorkspaceMenu = true }
                                                .padding(vertical = 2.dp)
                                                .testTag("workspace_switcher")
                                        ) {
                                            Text(
                                                text = ws.name,
                                                style = MaterialTheme.typography.headlineMedium,
                                                color = MaterialTheme.colorScheme.onBackground,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Icon(
                                                Icons.Outlined.FilterList,
                                                contentDescription = "Switch workspace",
                                                tint = palette.goldAccent,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        DropdownMenu(
                                            expanded = showWorkspaceMenu,
                                            onDismissRequest = { showWorkspaceMenu = false }
                                        ) {
                                            workspacesList.forEach { itemWs ->
                                                DropdownMenuItem(
                                                    text = { Text("${itemWs.name} (${itemWs.currency})") },
                                                    onClick = {
                                                        viewModel.selectWorkspace(itemWs.id)
                                                        showWorkspaceMenu = false
                                                    }
                                                )
                                            }
                                            DropdownMenuItem(
                                                text = { Text("+ New Client Workspace", fontWeight = FontWeight.Bold) },
                                                onClick = {
                                                    showWorkspaceMenu = false
                                                    showNewWorkspaceDialog = true
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = EmeraldBright.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Outlined.CloudDone, contentDescription = "Synced live", tint = EmeraldBright, modifier = Modifier.size(13.dp))
                                    Text(
                                        text = "LIVE",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold),
                                        color = EmeraldBright
                                    )
                                }
                            }
                        }
                    }

                    // Action Strip
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    editingInvoice = null
                                    showEditor = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep, contentColor = Color.White),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("add_invoice_button")
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = "Add invoice", modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Add Invoice")
                            }
                            OutlinedButton(
                                onClick = { showCsvDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, palette.glassBorder),
                                modifier = Modifier.testTag("import_csv_button")
                            ) {
                                Icon(Icons.Outlined.UploadFile, contentDescription = "Import CSV", tint = EmeraldBright, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Import CSV")
                            }
                            OutlinedButton(
                                onClick = {
                                    val csv = viewModel.buildCsvExport()
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/csv"
                                        putExtra(Intent.EXTRA_SUBJECT, "ClearAR Ledger (${ws.refDate})")
                                        putExtra(Intent.EXTRA_TEXT, csv)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Share Ledger CSV"))
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, palette.glassBorder),
                                modifier = Modifier.testTag("export_csv_button")
                            ) {
                                Icon(Icons.Outlined.Download, contentDescription = "Export CSV", tint = palette.goldAccent, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Export CSV")
                            }
                        }
                    }

                    // Sample Data Notice
                    if (kpis.hasSampleData) {
                        item {
                            GlassCard(tone = GlassTone.GOLD, cornerRadius = 16.dp) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Outlined.Scale, contentDescription = "Sample data", tint = palette.goldHighlight, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = "Sample portfolio pre-loaded & synced. Clear anytime.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    TextButton(
                                        onClick = { confirmClearSample = true },
                                        modifier = Modifier.testTag("clear_sample_button")
                                    ) {
                                        Text("Clear", color = palette.goldHighlight, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // 6-Card KPI Grid (2x3 for mobile clarity)
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                KpiTile(
                                    label = "OUTSTANDING",
                                    value = formatMoneyCompact(kpis.totalOutstanding, ws.currency, language.localeTag),
                                    sub = "${kpis.openCount} open invoices",
                                    icon = Icons.Outlined.Scale,
                                    tone = GlassTone.DEFAULT,
                                    modifier = Modifier.weight(1f)
                                )
                                KpiTile(
                                    label = "OVERDUE",
                                    value = formatMoneyCompact(kpis.totalOverdue, ws.currency, language.localeTag),
                                    sub = "${kpis.overduePercent.roundToInt()}% of AR",
                                    icon = Icons.Outlined.WarningAmber,
                                    tone = GlassTone.DEFAULT,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                KpiTile(
                                    label = "ACCRUED FEES",
                                    value = formatMoney(kpis.totalLateFees, ws.currency, language.localeTag),
                                    sub = "${ws.annualInterestRate}% APR + grace ${ws.gracePeriodDays}d",
                                    icon = Icons.Outlined.Scale,
                                    tone = GlassTone.GOLD,
                                    modifier = Modifier.weight(1f)
                                )
                                KpiTile(
                                    label = "WEIGHTED DSO",
                                    value = "${kpis.weightedDso.roundToInt()}d",
                                    sub = "Ref ${ws.refDate}",
                                    icon = Icons.Outlined.Schedule,
                                    tone = GlassTone.DEFAULT,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                KpiTile(
                                    label = "RECOVERY EST.",
                                    value = formatMoneyCompact(kpis.weightedRecovery, ws.currency, language.localeTag),
                                    sub = "Aging-weighted",
                                    icon = Icons.Outlined.TrendingUp,
                                    tone = GlassTone.EMERALD,
                                    modifier = Modifier.weight(1f)
                                )
                                KpiTile(
                                    label = "COLLECTED",
                                    value = formatMoneyCompact(kpis.totalCollected, ws.currency, language.localeTag),
                                    sub = "Paid invoices",
                                    icon = Icons.Outlined.CheckCircle,
                                    tone = GlassTone.DEFAULT,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Interactive Aging Breakdown
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Aging Risk Breakdown", style = MaterialTheme.typography.titleMedium)
                                        Text("Tap any bucket to filter the ledger below", style = MaterialTheme.typography.bodySmall, color = palette.subtleText)
                                    }
                                    if (bucketFilter != null) {
                                        TextButton(onClick = { viewModel.toggleBucketFilter(null) }) {
                                            Text("Reset", color = palette.goldHighlight)
                                        }
                                    }
                                }

                                // Stacked Bar
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(14.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(palette.glassWell)
                                ) {
                                    AgingBucket.entries.forEach { b ->
                                        val amt = kpis.buckets[b]?.amount ?: 0.0
                                        val ratio = if (kpis.totalOutstanding > 0.0) (amt / kpis.totalOutstanding).toFloat() else 0f
                                        if (ratio > 0f) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(ratio.coerceAtLeast(0.02f))
                                                    .height(14.dp)
                                                    .background(bucketColor(b))
                                                    .clickable { viewModel.toggleBucketFilter(b) }
                                            )
                                        }
                                    }
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AgingBucket.entries.forEach { b ->
                                        val summary = kpis.buckets[b]
                                        val selected = bucketFilter == b
                                        Surface(
                                            onClick = { viewModel.toggleBucketFilter(b) },
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (selected) bucketColor(b).copy(alpha = 0.25f) else palette.glassWell,
                                            border = BorderStroke(
                                                width = if (selected) 1.5.dp else 1.dp,
                                                color = if (selected) bucketColor(b) else palette.glassBorder
                                            ),
                                            modifier = Modifier.testTag("aging_bucket_${b.key}")
                                        ) {
                                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                                                Text(
                                                    text = "${b.label} (${summary?.count ?: 0})",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.mutedText
                                                )
                                                Text(
                                                    text = formatMoneyCompact(summary?.amount ?: 0.0, ws.currency, language.localeTag),
                                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMono),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Search, Status & Sort
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = viewModel::setSearchQuery,
                                    placeholder = { Text("Search client, ID, notes...") },
                                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Search") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f).testTag("ledger_search_input")
                                )
                                Box {
                                    Surface(
                                        onClick = { showSortMenu = true },
                                        shape = RoundedCornerShape(14.dp),
                                        color = palette.glassWell,
                                        border = BorderStroke(1.dp, palette.glassBorder),
                                        modifier = Modifier.testTag("sort_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Outlined.FilterList, contentDescription = "Sort", modifier = Modifier.size(18.dp))
                                            Text("Sort", style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                    DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                                        SortOption.entries.forEach { opt ->
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = opt.label,
                                                        fontWeight = if (opt == sortOption) FontWeight.Bold else FontWeight.Normal
                                                    )
                                                },
                                                onClick = {
                                                    viewModel.setSortOption(opt)
                                                    showSortMenu = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = statusFilter == null,
                                    onClick = { viewModel.setStatusFilter(null) },
                                    label = { Text("All (${allEnriched.size})") }
                                )
                                INVOICE_STATUS_OPTIONS.forEach { st ->
                                    FilterChip(
                                        selected = statusFilter == st,
                                        onClick = { viewModel.setStatusFilter(if (statusFilter == st) null else st) },
                                        label = { Text(st) }
                                    )
                                }
                            }
                        }
                    }

                    // Invoice List
                    if (filtered.isEmpty()) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Outlined.Scale, contentDescription = "Empty ledger", tint = palette.subtleText, modifier = Modifier.size(34.dp))
                                    Text("No invoices match these filters.", style = MaterialTheme.typography.titleSmall, color = palette.mutedText)
                                }
                            }
                        }
                    } else {
                        items(filtered, key = { it.invoice.id }) { item ->
                            InvoiceCard(
                                item = item,
                                currency = ws.currency,
                                localeTag = language.localeTag,
                                maxPriority = maxPriority,
                                onStatusChange = { newStatus -> viewModel.updateInvoiceStatus(item.invoice.id, newStatus) },
                                onEscalate = { onEscalateInvoice(item.invoice.id) },
                                onEdit = {
                                    editingInvoice = item.invoice
                                    showEditor = true
                                },
                                onDelete = { deleteCandidate = item }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditor && ws != null) {
        InvoiceEditorDialog(
            initial = editingInvoice,
            workspaceId = ws.id,
            defaultRefDate = ws.refDate,
            onDismiss = {
                showEditor = false
                editingInvoice = null
            },
            onSave = { inv ->
                viewModel.saveInvoice(inv, isEditing = editingInvoice != null)
                showEditor = false
                editingInvoice = null
            }
        )
    }

    if (showCsvDialog && ws != null) {
        CsvImportDialog(
            workspaceId = ws.id,
            onDismiss = { showCsvDialog = false },
            onImport = { raw ->
                viewModel.importCsvText(raw)
                showCsvDialog = false
            }
        )
    }

    if (showNewWorkspaceDialog && ws != null) {
        NewWorkspaceDialog(
            defaultCurrency = ws.currency,
            onDismiss = { showNewWorkspaceDialog = false },
            onCreate = { name, currency ->
                viewModel.createWorkspace(name, currency)
                showNewWorkspaceDialog = false
            }
        )
    }

    deleteCandidate?.let { candidate ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text("Delete ${candidate.invoice.invoiceCode}?") },
            text = { Text("This permanently deletes the invoice across all synced devices.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteInvoice(candidate.invoice.id)
                        deleteCandidate = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.crimson)
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleteCandidate = null }) { Text("Cancel") } }
        )
    }

    if (confirmClearSample) {
        AlertDialog(
            onDismissRequest = { confirmClearSample = false },
            title = { Text("Clear Sample Data?") },
            text = { Text("Removes pre-loaded demonstration invoices while keeping your real entries intact.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearSampleData()
                        confirmClearSample = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep)
                ) { Text("Clear Samples") }
            },
            dismissButton = { TextButton(onClick = { confirmClearSample = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun KpiTile(
    label: String,
    value: String,
    sub: String,
    icon: ImageVector,
    tone: GlassTone,
    modifier: Modifier = Modifier
) {
    val palette = LocalClearARColors.current
    GlassCard(modifier = modifier, tone = tone, cornerRadius = 18.dp) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
                    color = palette.subtleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(icon, contentDescription = label, tint = palette.goldAccent, modifier = Modifier.size(14.dp))
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelSmall,
                color = palette.mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun InvoiceCard(
    item: EnrichedInvoice,
    currency: String,
    localeTag: String,
    maxPriority: Double,
    onStatusChange: (String) -> Unit,
    onEscalate: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalClearARColors.current
    val inv = item.invoice
    var statusMenuOpen by remember { mutableStateOf(false) }
    val urgency = (item.priorityScore / maxPriority).toFloat().coerceIn(0f, 1f)

    GlassCard(modifier = Modifier.fillMaxWidth().testTag("invoice_card_${inv.invoiceCode}"), cornerRadius = 18.dp) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(EmeraldDeep.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = getInitials(inv.clientName),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (palette.isDark) ChampagneSoft else EmeraldDeep
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = inv.clientName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${inv.invoiceCode} · Due ${inv.dueDate}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                        color = palette.subtleText
                    )
                }
                BucketBadge(
                    bucket = item.bucket,
                    text = if (item.daysOverdue > 0) "${item.daysOverdue}d" else "Current"
                )
            }

            // Urgency bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(palette.glassWell)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(urgency)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(bucketColor(item.bucket))
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = formatMoney(inv.amount, currency, localeTag),
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold)
                    )
                    if (item.feeInfo.totalFee > 0.0) {
                        Text(
                            text = "+ ${formatMoney(item.feeInfo.totalFee, currency, localeTag)} late fee",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                            color = palette.goldHighlight
                        )
                    }
                }
                Box {
                    Surface(
                        onClick = { statusMenuOpen = true },
                        shape = RoundedCornerShape(10.dp),
                        color = palette.glassWell,
                        border = BorderStroke(1.dp, palette.glassBorder)
                    ) {
                        Text(
                            text = inv.status,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                    DropdownMenu(expanded = statusMenuOpen, onDismissRequest = { statusMenuOpen = false }) {
                        INVOICE_STATUS_OPTIONS.forEach { st ->
                            DropdownMenuItem(
                                text = { Text(st) },
                                onClick = {
                                    onStatusChange(st)
                                    statusMenuOpen = false
                                }
                            )
                        }
                    }
                }
            }

            if (inv.notes.isNotBlank()) {
                Text(
                    text = inv.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(
                    onClick = onEscalate,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep, contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("escalate_button_${inv.invoiceCode}")
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = "Escalate", modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Escalate", style = MaterialTheme.typography.labelLarge)
                }
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_button_${inv.invoiceCode}")) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit invoice", tint = palette.mutedText, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_button_${inv.invoiceCode}")) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete invoice", tint = palette.crimsonText, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}
