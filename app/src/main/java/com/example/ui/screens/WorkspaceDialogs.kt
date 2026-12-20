package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.parseCsvInvoices
import com.example.model.CurrencyOption
import com.example.model.DEFAULT_REF_DATE
import com.example.model.INVOICE_STATUS_OPTIONS
import com.example.model.Invoice
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalClearARColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceEditorDialog(
    initial: Invoice?,
    workspaceId: String,
    defaultRefDate: String,
    onDismiss: () -> Unit,
    onSave: (Invoice) -> Unit
) {
    val palette = LocalClearARColors.current
    var invoiceCode by remember { mutableStateOf(initial?.invoiceCode ?: "INV-2026-${(300..999).random()}") }
    var clientName by remember { mutableStateOf(initial?.clientName ?: "") }
    var contactName by remember { mutableStateOf(initial?.contactName ?: "") }
    var clientEmail by remember { mutableStateOf(initial?.clientEmail ?: "") }
    var dueDate by remember { mutableStateOf(initial?.dueDate ?: defaultRefDate.ifBlank { DEFAULT_REF_DATE }) }
    var amountText by remember { mutableStateOf(if (initial != null) initial.amount.toString() else "") }
    var status by remember { mutableStateOf(initial?.status ?: "Open") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var statusExpanded by remember { mutableStateOf(false) }

    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0
    val isValid = invoiceCode.isNotBlank() && clientName.isNotBlank() && parsedAmount > 0.0 && dueDate.length == 10

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = if (initial != null) "Edit Invoice" else "Add Invoice",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = invoiceCode,
                        onValueChange = { invoiceCode = it.take(60) },
                        label = { Text("Invoice ID") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("invoice_code_input")
                    )
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("Amount") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f).testTag("invoice_amount_input")
                    )
                }
                OutlinedTextField(
                    value = clientName,
                    onValueChange = { clientName = it.take(120) },
                    label = { Text("Client Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("invoice_client_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = contactName,
                        onValueChange = { contactName = it.take(100) },
                        label = { Text("Contact Person") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = dueDate,
                        onValueChange = { dueDate = it.take(10) },
                        label = { Text("Due (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = clientEmail,
                    onValueChange = { clientEmail = it.take(150) },
                    label = { Text("AP / Client Email") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(
                    expanded = statusExpanded,
                    onExpandedChange = { statusExpanded = !statusExpanded }
                ) {
                    OutlinedTextField(
                        value = status,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Status") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = statusExpanded,
                        onDismissRequest = { statusExpanded = false }
                    ) {
                        INVOICE_STATUS_OPTIONS.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    status = option
                                    statusExpanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(500) },
                    label = { Text("Deliverable / Notes") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!isValid && amountText.isNotEmpty()) {
                    Text(
                        text = "Enter an ID, client name, positive amount, and YYYY-MM-DD due date.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.crimsonText
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val saved = (initial ?: Invoice(workspaceId = workspaceId)).copy(
                        workspaceId = workspaceId,
                        invoiceCode = invoiceCode.trim(),
                        clientName = clientName.trim(),
                        contactName = contactName.trim(),
                        clientEmail = clientEmail.trim(),
                        dueDate = dueDate.trim(),
                        amount = parsedAmount,
                        status = status,
                        notes = notes.trim(),
                        sampleEntry = false
                    )
                    onSave(saved)
                },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("save_invoice_button")
            ) {
                Text("Save Invoice", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun CsvImportDialog(
    workspaceId: String,
    onDismiss: () -> Unit,
    onImport: (String) -> Unit
) {
    var rawText by remember { mutableStateOf("") }
    val previewCount = remember(rawText) { parseCsvInvoices(rawText, workspaceId).size }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("RFC-4180 CSV Importer", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Paste CSV with header row:\nInvoiceID,ClientName,ClientEmail,Contact,DueDate,Amount,Notes",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono)
                )
                OutlinedTextField(
                    value = rawText,
                    onValueChange = { rawText = it },
                    placeholder = {
                        Text("INV-2026-201,Apex Group,ap@apex.example,Jordan,2026-11-15,3500,Q4 Retainer")
                    },
                    minLines = 5,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth().testTag("csv_import_input")
                )
                Text(
                    text = "$previewCount valid invoice row(s) detected",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onImport(rawText) },
                enabled = previewCount > 0,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("confirm_csv_import_button")
            ) {
                Text("Import $previewCount", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewWorkspaceDialog(
    defaultCurrency: String,
    onDismiss: () -> Unit,
    onCreate: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var currency by remember { mutableStateOf(defaultCurrency) }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("New Client Workspace", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(80) },
                    label = { Text("Workspace Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("new_workspace_name_input")
                )
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = CurrencyOption.fromCode(currency).label,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Default Currency") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        CurrencyOption.entries.forEach { opt ->
                            DropdownMenuItem(
                                text = { Text(opt.label) },
                                onClick = {
                                    currency = opt.code
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, currency) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("create_workspace_confirm_button")
            ) {
                Text("Create", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
