package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLanguage
import com.example.model.CurrencyOption
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTone
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneSoft
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GlassIntensity
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalClearARColors
import com.example.ui.theme.ObsidianVoid
import com.example.viewmodel.ClearARViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    viewModel: ClearARViewModel,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalClearARColors.current
    val ws by viewModel.activeWorkspace.collectAsStateWithLifecycle()
    val darkTheme by viewModel.darkTheme.collectAsStateWithLifecycle()
    val glassIntensity by viewModel.glassIntensity.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val user = remember { Firebase.auth.currentUser }

    var businessName by remember(ws?.id) { mutableStateOf(ws?.businessName.orEmpty()) }
    var contactName by remember(ws?.id) { mutableStateOf(ws?.contactName.orEmpty()) }
    var senderEmail by remember(ws?.id) { mutableStateOf(ws?.senderEmail.orEmpty()) }
    var paymentLink by remember(ws?.id) { mutableStateOf(ws?.paymentLink.orEmpty()) }
    var wireInstructions by remember(ws?.id) { mutableStateOf(ws?.wireInstructions.orEmpty()) }
    var currency by remember(ws?.id) { mutableStateOf(ws?.currency ?: "USD") }
    var refDate by remember(ws?.id) { mutableStateOf(ws?.refDate ?: "2026-12-19") }
    var aprText by remember(ws?.id) { mutableStateOf((ws?.annualInterestRate ?: 12.0).toString()) }
    var flatFeeText by remember(ws?.id) { mutableStateOf((ws?.flatLateFee ?: 35.0).toString()) }
    var graceText by remember(ws?.id) { mutableStateOf((ws?.gracePeriodDays ?: 5).toString()) }
    var autoCalcFees by remember(ws?.id) { mutableStateOf(ws?.autoCalculateFees ?: true) }

    LaunchedEffect(ws?.updatedAt) {
        ws?.let {
            businessName = it.businessName
            contactName = it.contactName
            senderEmail = it.senderEmail
            paymentLink = it.paymentLink
            wireInstructions = it.wireInstructions
            currency = it.currency
            refDate = it.refDate
            aprText = it.annualInterestRate.toString()
            flatFeeText = it.flatLateFee.toString()
            graceText = it.gracePeriodDays.toString()
            autoCalcFees = it.autoCalculateFees
        }
    }

    // ROI Calculator
    var roiBalance by remember { mutableFloatStateOf(28500f) }
    var roiDays by remember { mutableFloatStateOf(58f) }
    var roiLift by remember { mutableFloatStateOf(30f) }
    val roiLateFees = roiBalance * 0.12f * (max(0f, roiDays - 5f) / 365f)
    val roiRecovered = roiBalance * (roiLift / 100f) + roiLateFees

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 900.dp).fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "CLOUD CONFIGURATION",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono, letterSpacing = 1.2.sp),
                        color = palette.goldAccent
                    )
                    Text("Settings & Sync", style = MaterialTheme.typography.headlineMedium)
                }
            }

            // Account & Real-Time Sync Status
            item {
                GlassCard(tone = GlassTone.EMERALD, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.Person, contentDescription = null, tint = palette.goldHighlight, modifier = Modifier.size(28.dp))
                            Column {
                                Text(user?.displayName ?: "Signed-In Account", style = MaterialTheme.typography.titleMedium)
                                Text(user?.email ?: "", style = MaterialTheme.typography.bodySmall, color = palette.mutedText)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Outlined.CloudSync, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(13.dp))
                                    Text(
                                        text = "Synced across Android, iOS, Windows & Web",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldBright
                                    )
                                }
                            }
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("sign_out_button")
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = "Sign out", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Sign out")
                        }
                    }
                }
            }

            // Appearance & Liquid Glass Studio
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.Palette, contentDescription = null, tint = palette.goldAccent, modifier = Modifier.size(18.dp))
                            Text("Liquid Glass Studio", style = MaterialTheme.typography.titleMedium)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeTogglePill("Obsidian Dark", darkTheme, { viewModel.setTheme(true) }, Modifier.weight(1f))
                            ThemeTogglePill("Alabaster Light", !darkTheme, { viewModel.setTheme(false) }, Modifier.weight(1f))
                        }
                        Text("Glass Intensity", style = MaterialTheme.typography.labelMedium, color = palette.subtleText)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassIntensity.entries.forEach { preset ->
                                ThemeTogglePill(
                                    label = preset.label,
                                    selected = glassIntensity == preset,
                                    onClick = { viewModel.setGlassIntensity(preset) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Text("Language", style = MaterialTheme.typography.labelMedium, color = palette.subtleText)
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                val selected = language == lang
                                Surface(
                                    onClick = { viewModel.setLanguage(lang) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) EmeraldDeep else palette.glassWell,
                                    border = BorderStroke(1.dp, if (selected) ChampagneSoft else palette.glassBorder)
                                ) {
                                    Text(
                                        text = "${lang.shortLabel} · ${lang.displayName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Sender Profile & Late Fee Policy
            if (ws != null) {
                val workspace = ws!!
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Sender Profile & Late-Fee Policy", style = MaterialTheme.typography.titleMedium)
                            OutlinedTextField(
                                value = businessName,
                                onValueChange = { businessName = it.take(120) },
                                label = { Text("Business Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = contactName,
                                    onValueChange = { contactName = it.take(100) },
                                    label = { Text("Contact Name") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = refDate,
                                    onValueChange = { refDate = it.take(10) },
                                    label = { Text("Ref Date") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            OutlinedTextField(
                                value = senderEmail,
                                onValueChange = { senderEmail = it.take(150) },
                                label = { Text("Reply-To Email") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = paymentLink,
                                onValueChange = { paymentLink = it.take(300) },
                                label = { Text("Payment Link (HTTPS)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = wireInstructions,
                                onValueChange = { wireInstructions = it.take(300) },
                                label = { Text("ACH / Wire Instructions") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text("Currency", style = MaterialTheme.typography.labelMedium, color = palette.subtleText)
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CurrencyOption.entries.forEach { opt ->
                                    val selected = currency == opt.code
                                    Surface(
                                        onClick = { currency = opt.code },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) ChampagneSoft else palette.glassWell,
                                        border = BorderStroke(1.dp, if (selected) ChampagneGold else palette.glassBorder)
                                    ) {
                                        Text(
                                            text = opt.label,
                                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                                            color = if (selected) ObsidianVoid else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = aprText,
                                    onValueChange = { aprText = it },
                                    label = { Text("APR %") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = flatFeeText,
                                    onValueChange = { flatFeeText = it },
                                    label = { Text("Flat Fee") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = graceText,
                                    onValueChange = { graceText = it },
                                    label = { Text("Grace Days") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Auto-calculate statutory late fees", style = MaterialTheme.typography.bodyMedium)
                                Switch(checked = autoCalcFees, onCheckedChange = { autoCalcFees = it })
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        viewModel.updateWorkspace(
                                            workspace.copy(
                                                businessName = businessName,
                                                contactName = contactName,
                                                senderEmail = senderEmail,
                                                paymentLink = paymentLink,
                                                wireInstructions = wireInstructions,
                                                currency = currency,
                                                refDate = refDate,
                                                annualInterestRate = aprText.toDoubleOrNull() ?: 12.0,
                                                flatLateFee = flatFeeText.toDoubleOrNull() ?: 35.0,
                                                gracePeriodDays = graceText.toIntOrNull() ?: 5,
                                                autoCalculateFees = autoCalcFees
                                            )
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep, contentColor = Color.White),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).testTag("save_settings_button")
                                ) {
                                    Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Save & Sync")
                                }
                                OutlinedButton(
                                    onClick = viewModel::restoreSampleData,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Outlined.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Samples")
                                }
                            }
                        }
                    }
                }
            }

            // ROI Recovery Calculator
            item {
                GlassCard(tone = GlassTone.GOLD, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.TrendingUp, contentDescription = null, tint = palette.goldHighlight, modifier = Modifier.size(18.dp))
                            Text("Recovery ROI Calculator", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "Projected Recovered Cash: $${roiRecovered.roundToInt().toString().replace(Regex("(\\d)(?=(\\d{3})+$)"), "$1,")}",
                            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = JetBrainsMono),
                            color = palette.goldHighlight
                        )
                        Text("Overdue Balance: $${roiBalance.roundToInt()}", style = MaterialTheme.typography.labelMedium)
                        Slider(
                            value = roiBalance,
                            onValueChange = { roiBalance = it },
                            valueRange = 2000f..150000f,
                            colors = SliderDefaults.colors(thumbColor = ChampagneSoft, activeTrackColor = ChampagneGold)
                        )
                        Text("Average Days Overdue: ${roiDays.roundToInt()}d", style = MaterialTheme.typography.labelMedium)
                        Slider(
                            value = roiDays,
                            onValueChange = { roiDays = it },
                            valueRange = 10f..180f,
                            colors = SliderDefaults.colors(thumbColor = ChampagneSoft, activeTrackColor = ChampagneGold)
                        )
                        Text("Expected Recovery Lift: ${roiLift.roundToInt()}%", style = MaterialTheme.typography.labelMedium)
                        Slider(
                            value = roiLift,
                            onValueChange = { roiLift = it },
                            valueRange = 5f..65f,
                            colors = SliderDefaults.colors(thumbColor = ChampagneSoft, activeTrackColor = ChampagneGold)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Illustration only: simple 12% APR past a 5-day grace period.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.subtleText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeTogglePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalClearARColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) ChampagneSoft else palette.glassWell,
        border = BorderStroke(1.dp, if (selected) ChampagneGold else palette.glassBorder),
        modifier = modifier
    ) {
        Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) ObsidianVoid else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
