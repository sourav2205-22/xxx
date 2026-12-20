package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ClearARAiService
import com.example.data.ClearARRepository
import com.example.domain.computePortfolioKpis
import com.example.domain.enrichInvoices
import com.example.domain.exportInvoicesCsv
import com.example.domain.formatMoneyCompact
import com.example.domain.parseCsvInvoices
import com.example.domain.runLocalAnalyticsQuery
import com.example.model.AgingBucket
import com.example.model.AiModelTier
import com.example.model.AnalystMessage
import com.example.model.AnalystPersona
import com.example.model.AnalystTab
import com.example.model.AppLanguage
import com.example.model.EnrichedInvoice
import com.example.model.Invoice
import com.example.model.KpiChipData
import com.example.model.PortfolioKpis
import com.example.model.SavedReport
import com.example.model.TriageFilterOption
import com.example.model.TriageSortOption
import com.example.model.TriageUiState
import com.example.model.UiState
import com.example.model.UserPreferences
import com.example.model.Workspace
import com.example.ui.theme.GlassIntensity
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

private const val TAG = "ClearARViewModel"

enum class SortOption(val label: String) {
    PRIORITY("Priority Score"),
    AMOUNT("Amount"),
    DAYS_OVERDUE("Days Overdue"),
    DUE_DATE("Due Date")
}

@OptIn(ExperimentalCoroutinesApi::class)
class ClearARViewModel(
    private val uid: String,
    private val repository: ClearARRepository,
    private val aiService: ClearARAiService = ClearARAiService()
) : ViewModel() {

    private val _toastMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastMessages: SharedFlow<String> = _toastMessages.asSharedFlow()

    private val _darkTheme = MutableStateFlow(true)
    val darkTheme: StateFlow<Boolean> = _darkTheme.asStateFlow()

    private val _glassIntensity = MutableStateFlow(GlassIntensity.BALANCED)
    val glassIntensity: StateFlow<GlassIntensity> = _glassIntensity.asStateFlow()

    private val _language = MutableStateFlow(AppLanguage.EN)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _activeWorkspaceId = MutableStateFlow("")
    val activeWorkspaceId: StateFlow<String> = _activeWorkspaceId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _bucketFilter = MutableStateFlow<AgingBucket?>(null)
    val bucketFilter: StateFlow<AgingBucket?> = _bucketFilter.asStateFlow()

    private val _statusFilter = MutableStateFlow<String?>(null)
    val statusFilter: StateFlow<String?> = _statusFilter.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.PRIORITY)
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    private val _selectedInvoiceId = MutableStateFlow<String?>(null)
    val selectedInvoiceId: StateFlow<String?> = _selectedInvoiceId.asStateFlow()

    private val _analystEngineGemini = MutableStateFlow(true)
    val analystEngineGemini: StateFlow<Boolean> = _analystEngineGemini.asStateFlow()

    private val _analystTab = MutableStateFlow(AnalystTab.CHAT)
    val analystTab: StateFlow<AnalystTab> = _analystTab.asStateFlow()

    private val _aiModelTier = MutableStateFlow(AiModelTier.GENERAL)
    val aiModelTier: StateFlow<AiModelTier> = _aiModelTier.asStateFlow()

    private val _analystPersona = MutableStateFlow(AnalystPersona.STRATEGIST)
    val analystPersona: StateFlow<AnalystPersona> = _analystPersona.asStateFlow()

    private val _analystThinking = MutableStateFlow(false)
    val analystThinking: StateFlow<Boolean> = _analystThinking.asStateFlow()

    private val _triageState = MutableStateFlow<TriageUiState>(TriageUiState.Idle)
    val triageState: StateFlow<TriageUiState> = _triageState.asStateFlow()

    private val _triageSort = MutableStateFlow(TriageSortOption.RISK_DESC)
    val triageSort: StateFlow<TriageSortOption> = _triageSort.asStateFlow()

    private val _triageFilter = MutableStateFlow(TriageFilterOption.ALL)
    val triageFilter: StateFlow<TriageFilterOption> = _triageFilter.asStateFlow()

    private val aiChatHistory = mutableListOf<Content>()

    private val _chatMessages = MutableStateFlow(
        listOf(
            AnalystMessage(
                id = "welcome",
                isUser = false,
                title = "ClearAR Analyst Ready",
                summary = "Ask anything about your real-time synced AR ledger — aging breakdown, highest-risk accounts, 30/60/90-day recovery forecasts, late-fee waivers, or board-ready reports.",
                engineLabel = "Local Verified Math",
                followUps = listOf(
                    "Executive AR health & aging breakdown",
                    "Top 5 highest-risk delinquent clients",
                    "30/60/90 day cash recovery forecast"
                )
            )
        )
    )
    val chatMessages: StateFlow<List<AnalystMessage>> = _chatMessages.asStateFlow()

    private val _activeReportPreview = MutableStateFlow<AnalystMessage?>(null)
    val activeReportPreview: StateFlow<AnalystMessage?> = _activeReportPreview.asStateFlow()

    val workspacesState: StateFlow<UiState<List<Workspace>>> = repository.observeWorkspaces(uid)
        .map<List<Workspace>, UiState<List<Workspace>>> { list ->
            if (list.isNotEmpty() && _activeWorkspaceId.value.isBlank()) {
                _activeWorkspaceId.value = list.first().id
            } else if (list.isNotEmpty() && list.none { it.id == _activeWorkspaceId.value }) {
                _activeWorkspaceId.value = list.first().id
            }
            UiState.Success(list)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).message ?: "Failed to sync workspaces."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val activeWorkspace: StateFlow<Workspace?> = combine(workspacesState, _activeWorkspaceId) { state, id ->
        val list = (state as? UiState.Success)?.data.orEmpty()
        list.firstOrNull { it.id == id } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val invoicesState: StateFlow<UiState<List<Invoice>>> = _activeWorkspaceId
        .flatMapLatest { wsId ->
            if (wsId.isBlank()) flowOf<UiState<List<Invoice>>>(UiState.Success(emptyList()))
            else repository.observeInvoices(uid, wsId)
                .map<List<Invoice>, UiState<List<Invoice>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(UiState.Error((firestoreError ?: error).message ?: "Failed to sync invoices."))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val reportsState: StateFlow<UiState<List<SavedReport>>> = repository.observeReports(uid)
        .map<List<SavedReport>, UiState<List<SavedReport>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).message ?: "Failed to sync saved reports."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val enrichedInvoices: StateFlow<List<EnrichedInvoice>> = combine(invoicesState, activeWorkspace) { invState, ws ->
        val invoices = (invState as? UiState.Success)?.data.orEmpty()
        if (ws == null) emptyList() else enrichInvoices(invoices, ws)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val portfolioKpis: StateFlow<PortfolioKpis> = enrichedInvoices
        .map { computePortfolioKpis(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), PortfolioKpis())

    val filteredInvoices: StateFlow<List<EnrichedInvoice>> = combine(
        enrichedInvoices, _searchQuery, _bucketFilter, _statusFilter, _sortOption
    ) { list, query, bucket, status, sort ->
        val q = query.trim().lowercase()
        list.filter { item ->
            val matchBucket = bucket == null || item.bucket == bucket
            val matchStatus = status == null || item.invoice.status == status
            val matchQuery = q.isEmpty() ||
                item.invoice.invoiceCode.lowercase().contains(q) ||
                item.invoice.clientName.lowercase().contains(q) ||
                item.invoice.notes.lowercase().contains(q)
            matchBucket && matchStatus && matchQuery
        }.let { filtered ->
            when (sort) {
                SortOption.PRIORITY -> filtered.sortedByDescending { it.priorityScore }
                SortOption.AMOUNT -> filtered.sortedByDescending { it.invoice.amount }
                SortOption.DAYS_OVERDUE -> filtered.sortedByDescending { it.daysOverdue }
                SortOption.DUE_DATE -> filtered.sortedBy { it.invoice.dueDate }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureDefaultWorkspaceSeeded().onSuccess { seededId ->
                if (_activeWorkspaceId.value.isBlank()) {
                    _activeWorkspaceId.value = seededId
                }
            }.onFailure { err ->
                _toastMessages.tryEmit(err.localizedMessage ?: "Cloud workspace initialization failed.")
            }
        }
        viewModelScope.launch {
            repository.observePreferences(uid)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Preferences observation error: ${error.message}")
                }
                .collect { prefs: UserPreferences? ->
                    if (prefs != null) {
                        _darkTheme.value = prefs.themeMode != "light"
                        _glassIntensity.value = GlassIntensity.entries.firstOrNull {
                            it.name.equals(prefs.glassIntensity, ignoreCase = true)
                        } ?: GlassIntensity.BALANCED
                        _language.value = AppLanguage.fromCode(prefs.languageCode)
                        if (prefs.activeWorkspaceId.isNotBlank() && _activeWorkspaceId.value.isBlank()) {
                            _activeWorkspaceId.value = prefs.activeWorkspaceId
                        }
                    }
                }
        }
    }

    fun selectWorkspace(workspaceId: String) {
        _activeWorkspaceId.value = workspaceId
        _selectedInvoiceId.value = null
        syncPreferences()
    }

    fun createWorkspace(name: String, currency: String) {
        val clean = name.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            repository.createWorkspace(clean, currency, activeWorkspace.value)
                .onSuccess { wsId ->
                    _activeWorkspaceId.value = wsId
                    syncPreferences()
                    _toastMessages.tryEmit("Workspace \"$clean\" created & synced")
                }
                .onFailure { _toastMessages.tryEmit(it.localizedMessage ?: "Failed to create workspace") }
        }
    }

    fun updateWorkspace(updated: Workspace) {
        viewModelScope.launch {
            repository.updateWorkspace(updated)
                .onSuccess { _toastMessages.tryEmit("Workspace settings synced") }
                .onFailure { _toastMessages.tryEmit(it.localizedMessage ?: "Failed to update workspace") }
        }
    }

    fun setTheme(dark: Boolean) {
        _darkTheme.value = dark
        syncPreferences()
    }

    fun setGlassIntensity(intensity: GlassIntensity) {
        _glassIntensity.value = intensity
        syncPreferences()
    }

    fun setLanguage(lang: AppLanguage) {
        _language.value = lang
        syncPreferences()
    }

    private fun syncPreferences() {
        viewModelScope.launch {
            repository.savePreferences(
                themeMode = if (_darkTheme.value) "dark" else "light",
                glassIntensity = _glassIntensity.value.name,
                languageCode = _language.value.code,
                activeWorkspaceId = _activeWorkspaceId.value
            )
        }
    }

    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun toggleBucketFilter(bucket: AgingBucket?) {
        _bucketFilter.value = if (_bucketFilter.value == bucket) null else bucket
    }
    fun setStatusFilter(status: String?) { _statusFilter.value = status }
    fun setSortOption(option: SortOption) { _sortOption.value = option }
    fun selectInvoice(invoiceId: String?) { _selectedInvoiceId.value = invoiceId }
    fun setAnalystEngineGemini(enabled: Boolean) { _analystEngineGemini.value = enabled }
    fun setAnalystTab(tab: AnalystTab) { _analystTab.value = tab }
    fun setAiModelTier(tier: AiModelTier) { _aiModelTier.value = tier }
    fun setAnalystPersona(persona: AnalystPersona) {
        if (_analystPersona.value != persona) {
            _analystPersona.value = persona
            _toastMessages.tryEmit("Switched persona to ${persona.label}")
        }
    }
    fun setTriageSort(sort: TriageSortOption) { _triageSort.value = sort }
    fun setTriageFilter(filter: TriageFilterOption) { _triageFilter.value = filter }
    fun setActiveReportPreview(message: AnalystMessage?) { _activeReportPreview.value = message }
    fun clearChat() {
        _chatMessages.value = emptyList()
        aiChatHistory.clear()
    }

    fun saveInvoice(invoice: Invoice, isEditing: Boolean) {
        val wsId = activeWorkspace.value?.id ?: return
        viewModelScope.launch {
            val result = if (isEditing && invoice.id.isNotBlank()) {
                repository.updateInvoice(wsId, invoice)
            } else {
                repository.addInvoice(wsId, invoice.copy(workspaceId = wsId, sampleEntry = false))
            }
            result.onSuccess {
                _toastMessages.tryEmit(if (isEditing) "Invoice updated & synced" else "Invoice added & synced")
            }.onFailure {
                _toastMessages.tryEmit(it.localizedMessage ?: "Failed to save invoice")
            }
        }
    }

    fun importCsvText(rawText: String) {
        val wsId = activeWorkspace.value?.id ?: return
        val parsed = parseCsvInvoices(rawText, wsId)
        if (parsed.isEmpty()) {
            _toastMessages.tryEmit("No valid CSV rows found")
            return
        }
        viewModelScope.launch {
            repository.importInvoices(wsId, parsed)
                .onSuccess { count -> _toastMessages.tryEmit("Imported $count invoices to cloud") }
                .onFailure { _toastMessages.tryEmit(it.localizedMessage ?: "CSV import failed") }
        }
    }

    fun updateInvoiceStatus(invoiceId: String, status: String) {
        val wsId = activeWorkspace.value?.id ?: return
        viewModelScope.launch {
            repository.updateInvoiceStatus(wsId, invoiceId, status)
                .onSuccess { _toastMessages.tryEmit("Marked as $status") }
                .onFailure { _toastMessages.tryEmit(it.localizedMessage ?: "Status update failed") }
        }
    }

    fun logFollowUp(item: EnrichedInvoice, stage: Int, channel: String) {
        val wsId = activeWorkspace.value?.id ?: return
        viewModelScope.launch {
            repository.logFollowUp(wsId, item.invoice, stage, channel)
                .onSuccess { _toastMessages.tryEmit("Logged Stage $stage $channel follow-up") }
                .onFailure { _toastMessages.tryEmit(it.localizedMessage ?: "Failed to log follow-up") }
        }
    }

    fun deleteInvoice(invoiceId: String) {
        val wsId = activeWorkspace.value?.id ?: return
        viewModelScope.launch {
            repository.deleteInvoice(wsId, invoiceId)
                .onSuccess {
                    if (_selectedInvoiceId.value == invoiceId) _selectedInvoiceId.value = null
                    _toastMessages.tryEmit("Invoice deleted")
                }
                .onFailure { _toastMessages.tryEmit(it.localizedMessage ?: "Failed to delete invoice") }
        }
    }

    fun clearSampleData() {
        val wsId = activeWorkspace.value?.id ?: return
        val sampleIds = enrichedInvoices.value.filter { it.invoice.sampleEntry }.map { it.invoice.id }
        if (sampleIds.isEmpty()) return
        viewModelScope.launch {
            repository.clearSampleInvoices(wsId, sampleIds)
                .onSuccess { _toastMessages.tryEmit("Sample data removed") }
                .onFailure { _toastMessages.tryEmit(it.localizedMessage ?: "Failed to clear sample data") }
        }
    }

    fun restoreSampleData() {
        val wsId = activeWorkspace.value?.id ?: return
        viewModelScope.launch {
            repository.restoreSampleInvoices(wsId)
                .onSuccess { _toastMessages.tryEmit("Sample portfolio restored") }
                .onFailure { _toastMessages.tryEmit(it.localizedMessage ?: "Failed to restore samples") }
        }
    }

    fun buildCsvExport(): String = exportInvoicesCsv(enrichedInvoices.value)

    fun saveReportToCloud(msg: AnalystMessage) {
        val wsId = activeWorkspace.value?.id ?: return
        viewModelScope.launch {
            repository.saveReport(
                workspaceId = wsId,
                title = msg.title.ifBlank { "Executive AR Report" },
                summary = msg.summary,
                engineLabel = msg.engineLabel,
                chartType = msg.chartType,
                kpiLabels = msg.kpis.map { it.label },
                kpiValues = msg.kpis.map { it.value },
                topInvoiceCodes = msg.topInvoiceCodes
            ).onSuccess {
                _toastMessages.tryEmit("Report saved to cloud library")
            }.onFailure {
                _toastMessages.tryEmit(it.localizedMessage ?: "Failed to save report")
            }
        }
    }

    fun deleteReport(reportId: String) {
        viewModelScope.launch {
            repository.deleteReport(reportId)
                .onSuccess { _toastMessages.tryEmit("Report removed") }
                .onFailure { _toastMessages.tryEmit(it.localizedMessage ?: "Failed to delete report") }
        }
    }

    fun sendAnalystPrompt(rawPrompt: String) {
        val prompt = rawPrompt.trim()
        if (prompt.isBlank() || _analystThinking.value) return
        val ws = activeWorkspace.value ?: return
        val list = enrichedInvoices.value
        val kpis = portfolioKpis.value
        val lang = _language.value

        val userMsg = AnalystMessage(
            id = "u-${System.currentTimeMillis()}",
            isUser = true,
            summary = prompt
        )
        _chatMessages.value = _chatMessages.value + userMsg
        _analystThinking.value = true

        val localResult = runLocalAnalyticsQuery(prompt, list, kpis, ws, lang)

        if (!_analystEngineGemini.value) {
            _chatMessages.value = _chatMessages.value + localResult
            _activeReportPreview.value = localResult
            _analystThinking.value = false
            return
        }

        val selectedTier = _aiModelTier.value
        val selectedPersona = _analystPersona.value
        val streamingId = "ai-${System.currentTimeMillis()}"
        val engineTag = "${selectedPersona.label} · ${selectedTier.label}"
        val placeholder = localResult.copy(
            id = streamingId,
            summary = "",
            engineLabel = engineTag,
            isStreaming = true
        )
        _chatMessages.value = _chatMessages.value + placeholder

        val topJson = JSONArray().apply {
            list.filter { it.invoice.status != "Paid" && it.invoice.status != "Written Off" && it.daysOverdue > 0 }
                .sortedByDescending { it.priorityScore }
                .take(8)
                .forEach { item ->
                    put(
                        JSONObject().apply {
                            put("code", item.invoice.invoiceCode)
                            put("client", item.invoice.clientName)
                            put("amount", item.invoice.amount)
                            put("daysOverdue", item.daysOverdue)
                            put("lateFee", item.feeInfo.totalFee)
                            put("status", item.invoice.status)
                            put("stage", item.invoice.stage)
                        }
                    )
                }
        }
        val snapshot = JSONObject().apply {
            put("workspace", ws.name)
            put("currency", ws.currency)
            put("refDate", ws.refDate)
            put("totalOutstanding", kpis.totalOutstanding.roundToInt())
            put("totalOverdue", kpis.totalOverdue.roundToInt())
            put("totalLateFees", Math.round(kpis.totalLateFees * 100.0) / 100.0)
            put("weightedDsoDays", kpis.weightedDso.roundToInt())
            put("weightedRecovery", kpis.weightedRecovery.roundToInt())
            put("topDelinquent", topJson)
        }
        val turnPrompt = if (aiChatHistory.isEmpty()) {
            """
                Live synced ledger snapshot:
                $snapshot

                User question: $prompt
            """.trimIndent()
        } else {
            """
                Updated ledger context (outstanding=${kpis.totalOutstanding.roundToInt()} ${ws.currency}, overdue=${kpis.totalOverdue.roundToInt()} ${ws.currency}, dso=${kpis.weightedDso.roundToInt()}d).
                Follow-up: $prompt
            """.trimIndent()
        }

        val historySnapshot = aiChatHistory.toList()

        viewModelScope.launch {
            var latestText = ""
            try {
                aiService.streamChat(
                    tier = selectedTier,
                    persona = selectedPersona,
                    languageDisplayName = lang.displayName,
                    history = historySnapshot,
                    userMessage = turnPrompt
                ).collect { streamed ->
                    latestText = streamed
                    _chatMessages.value = _chatMessages.value.map { msg ->
                        if (msg.id == streamingId) msg.copy(summary = streamed, isStreaming = true) else msg
                    }
                }
                val finalBody = latestText.ifBlank { "Gemini returned an empty response." }
                if (latestText.isNotBlank()) {
                    aiChatHistory.add(content("user") { text(turnPrompt) })
                    aiChatHistory.add(content("model") { text(finalBody) })
                    // Cap history at last 16 turns to keep context crisp and fast
                    while (aiChatHistory.size > 16) {
                        aiChatHistory.removeAt(0)
                    }
                }
                val finalMsg = placeholder.copy(
                    summary = finalBody,
                    isStreaming = false,
                    kpis = if (localResult.kpis.isNotEmpty()) localResult.kpis else listOf(
                        KpiChipData("Outstanding", formatMoneyCompact(kpis.totalOutstanding, ws.currency, lang.localeTag))
                    )
                )
                _chatMessages.value = _chatMessages.value.map { if (it.id == streamingId) finalMsg else it }
                _activeReportPreview.value = finalMsg
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini chat timed out", e)
                val errMsg = placeholder.copy(
                    title = "Gemini Timeout",
                    summary = "AI response timed out. Try the Fast model tier or switch to Local Verified Math.",
                    engineLabel = "Gemini Error",
                    isStreaming = false
                )
                _chatMessages.value = _chatMessages.value.map { if (it.id == streamingId) errMsg else it }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini chat failed", e)
                val errMsg = placeholder.copy(
                    title = "AI Analyst Error",
                    summary = e.localizedMessage ?: "Unable to reach Gemini AI right now. Verify App Check or switch to Local Verified Math.",
                    engineLabel = "Gemini Error",
                    isStreaming = false
                )
                _chatMessages.value = _chatMessages.value.map { if (it.id == streamingId) errMsg else it }
            } finally {
                _analystThinking.value = false
            }
        }
    }

    fun runPortfolioTriage() {
        if (_triageState.value is TriageUiState.Loading) return
        val ws = activeWorkspace.value ?: return
        val activeItems = enrichedInvoices.value
            .filter { it.invoice.status != "Paid" && it.invoice.status != "Written Off" }
            .sortedByDescending { it.priorityScore }
            .take(15)

        if (activeItems.isEmpty()) {
            _triageState.value = TriageUiState.Error("No open or overdue invoices to score.")
            return
        }

        _triageState.value = TriageUiState.Loading

        val payload = JSONArray().apply {
            activeItems.forEach { item ->
                put(
                    JSONObject().apply {
                        put("invoiceCode", item.invoice.invoiceCode)
                        put("clientName", item.invoice.clientName)
                        put("amount", item.invoice.amount)
                        put("currency", ws.currency)
                        put("daysOverdue", item.daysOverdue)
                        put("lateFeeAccrued", item.feeInfo.totalFee)
                        put("status", item.invoice.status)
                        put("currentStage", item.invoice.stage)
                        put("followUpCount", item.logs.size)
                        put("notes", item.invoice.notes.take(120))
                    }
                )
            }
        }.toString()

        viewModelScope.launch {
            try {
                val decisions = aiService.scorePortfolioDecisions(payload)
                _triageState.value = TriageUiState.Success(
                    decisions = decisions,
                    modelLabel = "gemini-3.5-flash-lite · Structured JSON",
                    evaluatedAtMillis = System.currentTimeMillis()
                )
                _toastMessages.tryEmit("Scored ${decisions.size} invoices")
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Portfolio triage timed out", e)
                _triageState.value = TriageUiState.Error("Scoring timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Portfolio triage failed", e)
                _triageState.value = TriageUiState.Error(
                    e.localizedMessage ?: "Failed to score portfolio invoices."
                )
            }
        }
    }
}
