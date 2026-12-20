package com.example.domain

import com.example.model.AgingBucket
import com.example.model.AnalystMessage
import com.example.model.AppLanguage
import com.example.model.BucketSummary
import com.example.model.CurrencyOption
import com.example.model.DEFAULT_REF_DATE
import com.example.model.EnrichedInvoice
import com.example.model.FollowUpEntry
import com.example.model.Invoice
import com.example.model.KpiChipData
import com.example.model.LateFeeInfo
import com.example.model.PortfolioKpis
import com.example.model.StageTemplate
import com.example.model.Workspace
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Currency
import java.util.Locale
import java.util.TimeZone
import kotlin.math.max
import kotlin.math.roundToInt

private fun parseIsoDateMillis(dateStr: String): Long? {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("UTC")
        }
        sdf.parse(dateStr.trim())?.time
    } catch (_: Exception) {
        null
    }
}

fun daysBetween(dueDateStr: String, refDateStr: String): Int {
    val dueMs = parseIsoDateMillis(dueDateStr) ?: return 0
    val refMs = parseIsoDateMillis(refDateStr) ?: return 0
    return ((refMs - dueMs) / (1000L * 60L * 60L * 24L)).toInt()
}

fun getAgingBucket(daysOverdue: Int): AgingBucket = when {
    daysOverdue <= 0 -> AgingBucket.CURRENT
    daysOverdue <= 30 -> AgingBucket.DAYS_1_30
    daysOverdue <= 60 -> AgingBucket.DAYS_31_60
    daysOverdue <= 90 -> AgingBucket.DAYS_61_90
    else -> AgingBucket.DAYS_90_PLUS
}

fun calculateLateFee(amount: Double, daysOverdue: Int, workspace: Workspace): LateFeeInfo {
    val principal = max(0.0, amount)
    if (!workspace.autoCalculateFees) {
        return LateFeeInfo(0.0, 0.0, 0.0, principal, 0)
    }
    val annualRate = max(0.0, workspace.annualInterestRate)
    val flatFee = max(0.0, workspace.flatLateFee)
    val graceDays = max(0, workspace.gracePeriodDays)
    if (daysOverdue <= graceDays) {
        return LateFeeInfo(0.0, 0.0, 0.0, principal, 0)
    }
    val chargeableDays = daysOverdue - graceDays
    val interest = principal * (annualRate / 100.0) * (chargeableDays / 365.0)
    val totalFee = interest + flatFee
    return LateFeeInfo(interest, flatFee, totalFee, principal + totalFee, chargeableDays)
}

fun parseFollowUpLogs(raw: List<Map<String, Any>>): List<FollowUpEntry> =
    raw.mapNotNull { entry ->
        val stage = (entry["stage"] as? Number)?.toInt() ?: return@mapNotNull null
        val channel = entry["channel"] as? String ?: "Email"
        val ts = entry["timestampIso"] as? String ?: ""
        FollowUpEntry(stage = stage, channel = channel, timestampIso = ts)
    }

fun enrichInvoices(invoices: List<Invoice>, workspace: Workspace): List<EnrichedInvoice> =
    invoices.map { inv ->
        val closed = inv.status == "Paid" || inv.status == "Written Off"
        val days = if (closed) 0 else daysBetween(inv.dueDate, workspace.refDate)
        val bucket = getAgingBucket(days)
        val feeInfo = if (closed) {
            LateFeeInfo(0.0, 0.0, 0.0, inv.amount, 0)
        } else {
            calculateLateFee(inv.amount, days, workspace)
        }
        val priority = if (closed) 0.0 else max(0, days) * inv.amount
        EnrichedInvoice(
            invoice = inv,
            daysOverdue = days,
            bucket = bucket,
            feeInfo = feeInfo,
            priorityScore = priority,
            logs = parseFollowUpLogs(inv.followUpLogs)
        )
    }

fun computePortfolioKpis(enriched: List<EnrichedInvoice>): PortfolioKpis {
    var totalOutstanding = 0.0
    var totalOverdue = 0.0
    var totalLateFees = 0.0
    var weightedRecovery = 0.0
    var totalCollected = 0.0
    var weightedDaysNum = 0.0
    var openCount = 0
    var overdueCount = 0
    val bucketAmounts = mutableMapOf<AgingBucket, Double>().withDefault { 0.0 }
    val bucketCounts = mutableMapOf<AgingBucket, Int>().withDefault { 0 }

    for (item in enriched) {
        when (item.invoice.status) {
            "Paid" -> {
                totalCollected += item.invoice.amount
                continue
            }
            "Written Off" -> continue
        }
        openCount += 1
        totalOutstanding += item.invoice.amount
        bucketAmounts[item.bucket] = bucketAmounts.getValue(item.bucket) + item.invoice.amount
        bucketCounts[item.bucket] = bucketCounts.getValue(item.bucket) + 1
        weightedRecovery += item.invoice.amount * item.bucket.recoveryWeight
        if (item.daysOverdue > 0) {
            overdueCount += 1
            totalOverdue += item.invoice.amount
            totalLateFees += item.feeInfo.totalFee
            weightedDaysNum += item.daysOverdue * item.invoice.amount
        }
    }

    val buckets = AgingBucket.entries.associateWith { b ->
        BucketSummary(amount = bucketAmounts.getValue(b), count = bucketCounts.getValue(b))
    }

    return PortfolioKpis(
        totalOutstanding = totalOutstanding,
        totalOverdue = totalOverdue,
        totalLateFees = totalLateFees,
        weightedDso = if (totalOutstanding > 0.0) weightedDaysNum / totalOutstanding else 0.0,
        weightedRecovery = weightedRecovery,
        totalCollected = totalCollected,
        overduePercent = if (totalOutstanding > 0.0) (totalOverdue / totalOutstanding) * 100.0 else 0.0,
        openCount = openCount,
        overdueCount = overdueCount,
        hasSampleData = enriched.any { it.invoice.sampleEntry },
        buckets = buckets
    )
}

fun formatMoney(amount: Double, currencyCode: String, localeTag: String = "en-US"): String {
    return try {
        val locale = Locale.forLanguageTag(localeTag)
        val nf = NumberFormat.getCurrencyInstance(locale)
        nf.currency = Currency.getInstance(currencyCode)
        nf.minimumFractionDigits = 2
        nf.maximumFractionDigits = 2
        nf.format(amount)
    } catch (_: Exception) {
        val sym = CurrencyOption.fromCode(currencyCode).symbol
        "$sym${String.format(Locale.US, "%,.2f", amount)}"
    }
}

fun formatMoneyCompact(amount: Double, currencyCode: String, localeTag: String = "en-US"): String {
    return try {
        val locale = Locale.forLanguageTag(localeTag)
        val nf = NumberFormat.getCurrencyInstance(locale)
        nf.currency = Currency.getInstance(currencyCode)
        nf.minimumFractionDigits = 0
        nf.maximumFractionDigits = 0
        nf.format(amount)
    } catch (_: Exception) {
        val sym = CurrencyOption.fromCode(currencyCode).symbol
        "$sym${String.format(Locale.US, "%,.0f", amount)}"
    }
}

fun getInitials(name: String): String {
    if (name.isBlank()) return "AR"
    return name.trim().split(Regex("\\s+")).take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar()?.toString() }
        .joinToString("")
        .ifBlank { "AR" }
}

fun generateStageTemplate(
    stage: Int,
    item: EnrichedInvoice,
    workspace: Workspace,
    tone: String,
    language: AppLanguage
): StageTemplate {
    val inv = item.invoice
    val cur = workspace.currency
    val loc = language.localeTag
    val principalStr = formatMoney(inv.amount, cur, loc)
    val interestStr = formatMoney(item.feeInfo.interest, cur, loc)
    val flatFeeStr = formatMoney(item.feeInfo.flatFeeApplied, cur, loc)
    val totalFeeStr = formatMoney(item.feeInfo.totalFee, cur, loc)
    val totalDueStr = formatMoney(item.feeInfo.totalDue, cur, loc)
    val contact = inv.contactName.ifBlank { inv.clientName }
    val biz = workspace.businessName.ifBlank { workspace.name }
    val payLink = workspace.paymentLink.ifBlank { "[Payment Link]" }
    val greeting = when (tone) {
        "Diplomatic" -> "Hi $contact,"
        "Direct" -> "Hello $contact,"
        else -> "Dear $contact,"
    }
    val signoff = buildString {
        append(
            when (tone) {
                "Diplomatic" -> "Warm regards,"
                "Direct" -> "Best regards,"
                else -> "Sincerely,"
            }
        )
        append("\n")
        if (workspace.contactName.isNotBlank()) append("${workspace.contactName}\n")
        append("$biz\n${workspace.senderEmail}")
    }

    return when (stage) {
        1 -> StageTemplate(
            stage = 1,
            title = "Friendly Check-in",
            subject = "Friendly check-in: Invoice ${inv.invoiceCode} ($principalStr)",
            body = "$greeting\n\nAs we finalize our books, I wanted to share a brief check-in regarding Invoice ${inv.invoiceCode} for $principalStr (${inv.notes.ifBlank { "services rendered" }}), due ${inv.dueDate}.\n\nDirect payment link:\n$payLink\n\nIf payment is already scheduled, please share the expected remittance date.\n\n$signoff"
        )
        2 -> StageTemplate(
            stage = 2,
            title = "Firm Reminder",
            subject = "Past Due Notice: Invoice ${inv.invoiceCode} ($principalStr) — ${item.daysOverdue}d overdue",
            body = "$greeting\n\nI am following up regarding Invoice ${inv.invoiceCode} for $principalStr, now ${item.daysOverdue} days past due.\n\n${if (tone == "Firm") "Please confirm settlement today to prevent escalation." else "Please arrange remittance at your earliest convenience."}\n\nPayment link:\n$payLink\n\n$signoff"
        )
        3 -> StageTemplate(
            stage = 3,
            title = "Late Fee Notice",
            subject = "Notice of Accrued Late Fees: Invoice ${inv.invoiceCode} — Total Due $totalDueStr",
            body = "$greeting\n\nInvoice ${inv.invoiceCode} is now ${item.daysOverdue} days past due. Per our terms (${workspace.defaultTerms}), late fees are accruing:\n\n• Principal: $principalStr\n• Interest (${workspace.annualInterestRate}% APR × ${item.feeInfo.chargeableDays}d): $interestStr\n• Flat Admin Fee: $flatFeeStr\n• Total Fees: $totalFeeStr\n• UPDATED TOTAL DUE: $totalDueStr\n\nPlease remit within 5 business days:\n$payLink\n\n$signoff"
        )
        4 -> StageTemplate(
            stage = 4,
            title = "Executive Warning",
            subject = "Executive Notice: Account Hold for Invoice ${inv.invoiceCode} ($totalDueStr)",
            body = "$greeting\n\nDespite prior outreach, Invoice ${inv.invoiceCode} remains unpaid at ${item.daysOverdue} days past due ($totalDueStr).\n\nDeliverables for ${inv.clientName} are placed on temporary administrative hold pending payment confirmation.\n\n$payLink${if (workspace.wireInstructions.isNotBlank()) "\nWire: ${workspace.wireInstructions}" else ""}\n\n$signoff"
        )
        else -> StageTemplate(
            stage = 5,
            title = "Final Formal Demand",
            subject = "FINAL WRITTEN DEMAND: Invoice ${inv.invoiceCode} — $totalDueStr",
            body = "FINAL WRITTEN DEMAND FOR PAYMENT\nReference Date: ${workspace.refDate}\nTo: ${inv.clientName} (Attn: $contact)\nFrom: $biz, ${workspace.senderAddress}\n\nFormal notice that Invoice ${inv.invoiceCode} remains unpaid (${item.daysOverdue} days past due).\n- Principal: $principalStr\n- Interest: $interestStr\n- Flat Fee: $flatFeeStr\n- TOTAL DEMANDED: $totalDueStr\n\nRemit within seven (7) calendar days via $payLink.\n\nOperational template only; not legal advice.\n\n$signoff"
        )
    }
}

fun generateSmsPing(item: EnrichedInvoice, workspace: Workspace, language: AppLanguage): String {
    val inv = item.invoice
    val contact = inv.contactName.ifBlank { inv.clientName }
    val dueStr = formatMoney(item.feeInfo.totalDue, workspace.currency, language.localeTag)
    return "Hi $contact — brief note regarding Invoice ${inv.invoiceCode} ($dueStr). Direct link: ${workspace.paymentLink}"
}

fun generateCallScript(item: EnrichedInvoice, workspace: Workspace, language: AppLanguage): String {
    val inv = item.invoice
    val contact = inv.contactName.ifBlank { inv.clientName }
    val principalStr = formatMoney(inv.amount, workspace.currency, language.localeTag)
    return "“Hi $contact, calling regarding Invoice ${inv.invoiceCode} ($principalStr), currently ${item.daysOverdue}d past due. Can we confirm settlement today?”"
}

fun parseCsvInvoices(rawText: String, workspaceId: String): List<Invoice> {
    val lines = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
    if (lines.size < 2) return emptyList()
    return lines.drop(1).mapIndexedNotNull { idx, line ->
        val cols = splitCsvLine(line)
        if (cols.size < 2) return@mapIndexedNotNull null
        val code = cols.getOrNull(0)?.take(60).orEmpty().ifBlank { "CSV-${idx + 1}" }
        val client = cols.getOrNull(1)?.take(120).orEmpty().ifBlank { "Client" }
        val email = cols.getOrNull(2)?.take(150).orEmpty()
        val contact = cols.getOrNull(3)?.take(100).orEmpty()
        val due = cols.getOrNull(4)?.take(10).orEmpty().ifBlank { DEFAULT_REF_DATE }
        val amountRaw = cols.getOrNull(5).orEmpty().replace(Regex("[^0-9.-]"), "")
        val amount = amountRaw.toDoubleOrNull() ?: 0.0
        val notes = cols.getOrNull(6)?.take(500).orEmpty()
        if (amount <= 0.0) return@mapIndexedNotNull null
        Invoice(
            workspaceId = workspaceId,
            invoiceCode = code,
            clientName = client,
            clientEmail = email,
            contactName = contact,
            issueDate = due,
            dueDate = if (due.length == 10) due else DEFAULT_REF_DATE,
            amount = amount,
            status = "Open",
            stage = 0,
            notes = notes,
            sampleEntry = false
        )
    }
}

private fun splitCsvLine(line: String): List<String> {
    val result = mutableListOf<String>()
    val current = StringBuilder()
    var inQuotes = false
    var i = 0
    while (i < line.length) {
        val ch = line[i]
        when {
            inQuotes && ch == '"' && i + 1 < line.length && line[i + 1] == '"' -> {
                current.append('"')
                i++
            }
            ch == '"' -> inQuotes = !inQuotes
            ch == ',' && !inQuotes -> {
                result.add(current.toString().trim())
                current.clear()
            }
            else -> current.append(ch)
        }
        i++
    }
    result.add(current.toString().trim())
    return result
}

private fun sanitizeCsvField(value: String): String {
    val safe = if (Regex("^[=+\\-@\\t\\r]").containsMatchIn(value)) "'$value" else value
    return "\"${safe.replace("\"", "\"\"")}\""
}

fun exportInvoicesCsv(enriched: List<EnrichedInvoice>): String {
    val header = listOf("InvoiceID", "ClientName", "ClientEmail", "DueDate", "DaysOverdue", "Bucket", "Amount", "LateFee", "TotalDue", "Status", "Stage", "Notes")
        .joinToString(",") { sanitizeCsvField(it) }
    val rows = enriched.map { item ->
        val inv = item.invoice
        listOf(
            inv.invoiceCode,
            inv.clientName,
            inv.clientEmail,
            inv.dueDate,
            item.daysOverdue.toString(),
            item.bucket.key,
            String.format(Locale.US, "%.2f", inv.amount),
            String.format(Locale.US, "%.2f", item.feeInfo.totalFee),
            String.format(Locale.US, "%.2f", item.feeInfo.totalDue),
            inv.status,
            inv.stage.toString(),
            inv.notes
        ).joinToString(",") { sanitizeCsvField(it) }
    }
    return (listOf(header) + rows).joinToString("\n")
}

fun runLocalAnalyticsQuery(
    prompt: String,
    enriched: List<EnrichedInvoice>,
    kpis: PortfolioKpis,
    workspace: Workspace,
    language: AppLanguage
): AnalystMessage {
    val q = prompt.lowercase(Locale.ROOT)
    val cur = workspace.currency
    val loc = language.localeTag
    val fmt = { n: Double -> formatMoney(n, cur, loc) }
    val fmtC = { n: Double -> formatMoneyCompact(n, cur, loc) }

    val open = enriched.filter { it.invoice.status != "Paid" && it.invoice.status != "Written Off" }
    val overdue = open.filter { it.daysOverdue > 0 }.sortedByDescending { it.priorityScore }
    val top5 = overdue.take(5)

    val baseKpis = listOf(
        KpiChipData("Outstanding AR", fmtC(kpis.totalOutstanding)),
        KpiChipData("Overdue", fmtC(kpis.totalOverdue)),
        KpiChipData("Late Fees", fmt(kpis.totalLateFees)),
        KpiChipData("Weighted DSO", "${kpis.weightedDso.roundToInt()}d")
    )

    val matched = enriched.firstOrNull {
        q.contains(it.invoice.invoiceCode.lowercase(Locale.ROOT)) ||
            (it.invoice.clientName.length > 3 && q.contains(it.invoice.clientName.lowercase(Locale.ROOT)))
    }
    if (matched != null && !q.contains("top") && !q.contains("board") && !q.contains("forecast")) {
        return AnalystMessage(
            id = "a-${System.currentTimeMillis()}",
            isUser = false,
            title = "Account Diagnostic: ${matched.invoice.clientName}",
            summary = "Invoice ${matched.invoice.invoiceCode} (${matched.invoice.clientName}) has a principal balance of ${fmt(matched.invoice.amount)}, status \"${matched.invoice.status}\", and is ${if (matched.daysOverdue > 0) "${matched.daysOverdue} days past due" else "current"}. Accrued late fees: ${fmt(matched.feeInfo.totalFee)} (total due ${fmt(matched.feeInfo.totalDue)}). Follow-up logs recorded: ${matched.logs.size}.",
            engineLabel = "Local Verified Math",
            chartType = "donut",
            kpis = listOf(
                KpiChipData("Principal", fmt(matched.invoice.amount)),
                KpiChipData("Days Overdue", "${matched.daysOverdue}d"),
                KpiChipData("Late Fee", fmt(matched.feeInfo.totalFee)),
                KpiChipData("Total Due", fmt(matched.feeInfo.totalDue))
            ),
            topInvoiceCodes = listOf(matched.invoice.invoiceCode),
            followUps = listOf(
                "Draft an escalation summary for the most urgent invoice",
                "List top 5 highest risk delinquent clients"
            )
        )
    }

    if (q.contains("waiv") || q.contains("fee") || q.contains("interest")) {
        val pct = Regex("(\\d{1,2})\\s*%").find(q)?.groupValues?.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 100) ?: 50
        val retained = kpis.totalLateFees * (1.0 - pct / 100.0)
        return AnalystMessage(
            id = "a-${System.currentTimeMillis()}",
            isUser = false,
            title = "Late-Fee Accrual & $pct% Waiver Scenario",
            summary = "Across ${overdue.size} overdue accounts, statutory late fees total ${fmt(kpis.totalLateFees)} (${workspace.annualInterestRate}% APR + ${fmtC(workspace.flatLateFee)} flat fee past ${workspace.gracePeriodDays}d grace).\n\nUnder a $pct% goodwill waiver for immediate settlement, you waive ${fmt(kpis.totalLateFees - retained)} and collect ${fmt(retained)} in fees plus ${fmt(kpis.totalOverdue)} in principal.",
            engineLabel = "Local Verified Math",
            chartType = "bars",
            kpis = listOf(
                KpiChipData("Accrued Fees", fmt(kpis.totalLateFees)),
                KpiChipData("$pct% Waiver", fmt(kpis.totalLateFees - retained)),
                KpiChipData("Retained Fees", fmt(retained)),
                KpiChipData("Total Recovery", fmtC(kpis.totalOverdue + retained))
            ),
            topInvoiceCodes = top5.map { it.invoice.invoiceCode },
            followUps = listOf("Give me an executive AR health summary", "Generate a 30/60/90 day cash recovery forecast")
        )
    }

    if (q.contains("forecast") || q.contains("30") || q.contains("60") || q.contains("90")) {
        val b = kpis.buckets
        val d30 = (b[AgingBucket.CURRENT]?.amount ?: 0.0) * 0.92 +
            (b[AgingBucket.DAYS_1_30]?.amount ?: 0.0) * 0.72 +
            (b[AgingBucket.DAYS_31_60]?.amount ?: 0.0) * 0.45
        val d60 = d30 + (b[AgingBucket.DAYS_31_60]?.amount ?: 0.0) * 0.35 +
            (b[AgingBucket.DAYS_61_90]?.amount ?: 0.0) * 0.42
        val d90 = d60 + (b[AgingBucket.DAYS_61_90]?.amount ?: 0.0) * 0.22 +
            (b[AgingBucket.DAYS_90_PLUS]?.amount ?: 0.0) * 0.40
        return AnalystMessage(
            id = "a-${System.currentTimeMillis()}",
            isUser = false,
            title = "30 / 60 / 90-Day Cash Recovery Forecast",
            summary = "Baseline aging weights applied to your live ${fmtC(kpis.totalOutstanding)} open ledger:\n• Next 30 days projected inflow: ${fmtC(d30)}\n• Cumulative 60 days inflow: ${fmtC(d60)}\n• Cumulative 90 days inflow: ${fmtC(d90)}\n\nAssumes consistent Stage 2–4 follow-up cadence.",
            engineLabel = "Local Verified Math",
            chartType = "bars",
            kpis = listOf(
                KpiChipData("30-Day Inflow", fmtC(d30)),
                KpiChipData("60-Day Cumul.", fmtC(d60)),
                KpiChipData("90-Day Cumul.", fmtC(d90)),
                KpiChipData("Weighted Est.", fmtC(kpis.weightedRecovery))
            ),
            topInvoiceCodes = top5.map { it.invoice.invoiceCode },
            followUps = listOf("List top 5 highest risk delinquent clients", "Create a board-ready executive collections report")
        )
    }

    if (q.contains("disput")) {
        val disputed = enriched.filter { it.invoice.status == "Disputed" }
        val sum = disputed.sumOf { it.invoice.amount }
        return AnalystMessage(
            id = "a-${System.currentTimeMillis()}",
            isUser = false,
            title = "Disputed Invoices Audit",
            summary = if (disputed.isNotEmpty()) {
                "There are ${disputed.size} disputed invoice(s) totaling ${fmt(sum)}. Isolate undisputed line items for immediate partial settlement."
            } else {
                "There are currently zero disputed invoices in your active workspace."
            },
            engineLabel = "Local Verified Math",
            chartType = "donut",
            kpis = baseKpis,
            topInvoiceCodes = disputed.map { it.invoice.invoiceCode },
            followUps = listOf("Give me an executive AR health summary")
        )
    }

    if (q.contains("draft") || q.contains("urgent") || q.contains("escalat")) {
        val top = overdue.firstOrNull()
        return if (top != null) {
            val nextStage = (top.invoice.stage + 1).coerceIn(1, 5)
            AnalystMessage(
                id = "a-${System.currentTimeMillis()}",
                isUser = false,
                title = "Urgent Escalation Brief: ${top.invoice.clientName}",
                summary = "Highest-priority account: ${top.invoice.clientName} (${top.invoice.invoiceCode}) with ${fmt(top.invoice.amount)} principal + ${fmt(top.feeInfo.totalFee)} late fees (${top.daysOverdue}d past due). Recommended next action: issue Stage $nextStage notice via Escalation Studio.",
                engineLabel = "Local Verified Math",
                chartType = "bars",
                kpis = listOf(
                    KpiChipData("Priority ID", top.invoice.invoiceCode),
                    KpiChipData("Days Overdue", "${top.daysOverdue}d"),
                    KpiChipData("Total Due", fmt(top.feeInfo.totalDue)),
                    KpiChipData("Next Stage", "Stage $nextStage")
                ),
                topInvoiceCodes = listOf(top.invoice.invoiceCode),
                followUps = listOf("List top 5 highest risk delinquent clients", "Create a board-ready executive collections report")
            )
        } else {
            AnalystMessage(
                id = "a-${System.currentTimeMillis()}",
                isUser = false,
                title = "No Overdue Accounts",
                summary = "All invoices in this workspace are currently settled or within payment terms.",
                engineLabel = "Local Verified Math",
                chartType = "donut",
                kpis = baseKpis
            )
        }
    }

    val isBoard = q.contains("board") || q.contains("report")
    val topListText = if (top5.isNotEmpty()) {
        "\n\nTop Delinquent Accounts:\n" + top5.joinToString("\n") {
            "• ${it.invoice.invoiceCode} · ${it.invoice.clientName}: ${fmt(it.invoice.amount)} (${it.daysOverdue}d overdue)"
        }
    } else ""

    return AnalystMessage(
        id = "a-${System.currentTimeMillis()}",
        isUser = false,
        title = if (isBoard) "Board-Ready Executive Collections Report" else "Executive AR Health & Risk Summary",
        summary = "Portfolio snapshot as of ${workspace.refDate} for ${workspace.name}:\n• Total Outstanding AR: ${fmt(kpis.totalOutstanding)} (${open.size} open)\n• Overdue Exposure: ${fmt(kpis.totalOverdue)} (${String.format(Locale.US, "%.1f", kpis.overduePercent)}%)\n• Weighted DSO: ${kpis.weightedDso.roundToInt()} days\n• Accrued Late Fees: ${fmt(kpis.totalLateFees)}\n• Weighted Recovery Est.: ${fmt(kpis.weightedRecovery)}$topListText",
        engineLabel = "Local Verified Math",
        chartType = if (isBoard) "donut" else "bars",
        kpis = baseKpis,
        topInvoiceCodes = top5.map { it.invoice.invoiceCode },
        followUps = listOf(
            "Generate a 30/60/90 day cash recovery forecast",
            "Show total late fees and a 50% waiver scenario",
            "Draft an escalation summary for the most urgent invoice"
        )
    )
}

fun defaultSampleInvoices(workspaceId: String): List<Invoice> = listOf(
    Invoice(
        workspaceId = workspaceId, invoiceCode = "INV-2026-101", clientName = "Harborview Logistics",
        clientEmail = "ap@harborviewlogistics.example", contactName = "David Miller",
        issueDate = "2026-09-06", dueDate = "2026-10-06", amount = 4800.0, status = "Escalated", stage = 3,
        notes = "Q3 Freight Dashboard & Analytics Module", sampleEntry = true,
        followUpLogs = listOf(
            mapOf("stage" to 1, "channel" to "Email", "timestampIso" to "2026-10-12T14:20:00Z"),
            mapOf("stage" to 2, "channel" to "Email", "timestampIso" to "2026-11-04T09:15:00Z"),
            mapOf("stage" to 3, "channel" to "Email", "timestampIso" to "2026-11-26T16:40:00Z")
        )
    ),
    Invoice(
        workspaceId = workspaceId, invoiceCode = "INV-2026-102", clientName = "Northstar Dental Group",
        clientEmail = "billing@northstardental.example", contactName = "Sarah Jenkins",
        issueDate = "2026-10-04", dueDate = "2026-11-03", amount = 2250.0, status = "Open", stage = 1,
        notes = "Patient Booking Portal UX Redesign", sampleEntry = true,
        followUpLogs = listOf(mapOf("stage" to 1, "channel" to "Email", "timestampIso" to "2026-11-10T11:00:00Z"))
    ),
    Invoice(
        workspaceId = workspaceId, invoiceCode = "INV-2026-103", clientName = "Redbridge Architecture",
        clientEmail = "accounts@redbridgearch.example", contactName = "Elena Vance",
        issueDate = "2026-08-08", dueDate = "2026-09-08", amount = 6400.0, status = "Escalated", stage = 4,
        notes = "Commercial Portfolio Website Build & CMS", sampleEntry = true,
        followUpLogs = listOf(
            mapOf("stage" to 1, "channel" to "Email", "timestampIso" to "2026-09-15T10:00:00Z"),
            mapOf("stage" to 2, "channel" to "Email", "timestampIso" to "2026-10-01T15:30:00Z")
        )
    ),
    Invoice(
        workspaceId = workspaceId, invoiceCode = "INV-2026-104", clientName = "Maple & Co Retail",
        clientEmail = "finance@maplecoretail.example", contactName = "Marcus Chen",
        issueDate = "2026-11-01", dueDate = "2026-12-01", amount = 1650.0, status = "Promised", stage = 1,
        notes = "Holiday Campaign Email Automation Setup", sampleEntry = true,
        followUpLogs = listOf(mapOf("stage" to 1, "channel" to "Email", "timestampIso" to "2026-12-06T16:10:00Z"))
    ),
    Invoice(
        workspaceId = workspaceId, invoiceCode = "INV-2026-105", clientName = "Crestline Consulting",
        clientEmail = "payables@crestlineconsult.example", contactName = "Rachel Foster",
        issueDate = "2026-10-18", dueDate = "2026-11-17", amount = 3100.0, status = "Partial", stage = 2,
        notes = "Annual Financial Reporting Automation Scripts", sampleEntry = true
    ),
    Invoice(
        workspaceId = workspaceId, invoiceCode = "INV-2026-106", clientName = "CivicPulse Media",
        clientEmail = "ap@civicpulsemedia.example", contactName = "Jordan Brooks",
        issueDate = "2026-11-28", dueDate = "2026-12-28", amount = 1950.0, status = "Open", stage = 0,
        notes = "December Editorial Workflow Retainer", sampleEntry = true
    ),
    Invoice(
        workspaceId = workspaceId, invoiceCode = "INV-2026-107", clientName = "Oakmont HVAC",
        clientEmail = "office@oakmonthvac.example", contactName = "Tom Halstead",
        issueDate = "2026-11-07", dueDate = "2026-12-07", amount = 980.0, status = "Open", stage = 0,
        notes = "Local SEO Landing Pages & Schema Setup", sampleEntry = true
    ),
    Invoice(
        workspaceId = workspaceId, invoiceCode = "INV-2026-108", clientName = "Pinecrest Events",
        clientEmail = "accounting@pinecrestevents.example", contactName = "Claire Novak",
        issueDate = "2026-09-17", dueDate = "2026-10-17", amount = 5200.0, status = "Disputed", stage = 2,
        notes = "Ticketing Microsite & Sponsor Hub", sampleEntry = true,
        followUpLogs = listOf(mapOf("stage" to 1, "channel" to "Email", "timestampIso" to "2026-10-25T13:00:00Z"))
    ),
    Invoice(
        workspaceId = workspaceId, invoiceCode = "INV-2026-109", clientName = "Alderbrook Advisory",
        clientEmail = "treasury@alderbrook.example", contactName = "Nadia Sterling",
        issueDate = "2026-10-10", dueDate = "2026-11-09", amount = 4100.0, status = "Paid", stage = 2,
        notes = "Executive Board Deck & Data Pipeline", sampleEntry = true,
        followUpLogs = listOf(mapOf("stage" to 1, "channel" to "Email", "timestampIso" to "2026-11-12T10:00:00Z"))
    )
)
