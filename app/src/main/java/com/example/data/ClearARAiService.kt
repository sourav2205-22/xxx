package com.example.data

import android.util.Log
import com.example.model.AiModelTier
import com.example.model.AnalystPersona
import com.example.model.InvoiceDecision
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "ClearARAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

private val DECISION_CATEGORIES = listOf(
    "Legal Review",
    "Senior Outreach",
    "Settlement Offer",
    "Friendly Reminder",
    "Monitor",
    "Write-Off Review"
)

class ClearARAiService {

    private val decisionSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "decisions" to Schema.array(
                    description = "Calibrated AR triage decisions for each evaluated invoice",
                    items = Schema.obj(
                        properties = mapOf(
                            "invoiceCode" to Schema.string(description = "Exact invoice code from input"),
                            "clientName" to Schema.string(description = "Exact client name from input"),
                            "riskScore" to Schema.integer(description = "Integer delinquency risk rubric score from 0 to 100"),
                            "confidencePct" to Schema.integer(description = "Calibrated confidence percentage from 50 to 99"),
                            "category" to Schema.enumeration(
                                values = DECISION_CATEGORIES,
                                description = "Recommended triage bucket"
                            ),
                            "escalateNow" to Schema.boolean(description = "Yes/No check: should this invoice escalate immediately?"),
                            "waiveLateFee" to Schema.boolean(description = "Yes/No check: should a late-fee waiver be offered to speed payment?"),
                            "recommendedStage" to Schema.integer(description = "Escalation stage from 1 to 5"),
                            "rationale" to Schema.string(description = "One concise sentence explaining the score and decision")
                        )
                    )
                )
            )
        )
    }

    private val triageModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = decisionSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = content {
                text(
                    "You are ClearAR Decision Engine, a calibrated accounts receivable triage scorer. " +
                        "Evaluate each invoice strictly from the supplied JSON ledger facts. " +
                        "Never invent invoice codes. Keep each rationale under 20 words."
                )
            }
        )
    }

    private fun buildChatModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstructionText: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = content {
            text(systemInstructionText)
        }
    )

    private fun primaryModelFor(tier: AiModelTier, systemInstructionText: String): GenerativeModel =
        when (tier) {
            AiModelTier.GENERAL -> buildChatModel("gemini-4-hydrogen", ThinkingLevel.LOW, systemInstructionText)
            AiModelTier.DEEP -> buildChatModel("gemini-4-hydrogen", ThinkingLevel.MEDIUM, systemInstructionText)
            AiModelTier.INTERACTIVE -> buildChatModel("gemini-3.8-flash", ThinkingLevel.LOW, systemInstructionText)
            AiModelTier.FAST -> buildChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, systemInstructionText)
        }

    private fun fallbackModelFor(systemInstructionText: String): GenerativeModel =
        buildChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, systemInstructionText)

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    /**
     * Multi-turn streaming chat preserving prior conversation history, persona systemInstruction,
     * task-based model routing, and split-timeout failover to gemini-3.5-flash-lite.
     */
    fun streamChat(
        tier: AiModelTier,
        persona: AnalystPersona,
        languageDisplayName: String,
        history: List<Content>,
        userMessage: String
    ): Flow<String> = flow {
        val systemText = "${persona.systemPrompt} Always respond in $languageDisplayName. Use plain text without markdown hashes."
        val primary = primaryModelFor(tier, systemText)
        val hasSeparateFallback = tier != AiModelTier.FAST

        val accumulated = StringBuilder()
        try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                val chat = primary.startChat(history = history)
                chat.sendMessageStream(userMessage).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        emit(accumulated.toString())
                    }
                }
            }
            return@flow
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            if (!hasSeparateFallback) throw e
            Log.w(TAG, "Primary chat model (${tier.modelName}) timed out; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!hasSeparateFallback || !isTransientAiFailure(e)) {
                Log.e(TAG, "Non-transient AI chat error on ${tier.modelName}", e)
                throw e
            }
            Log.w(TAG, "Primary chat model hit transient error; failing over", e)
        }

        val fallback = fallbackModelFor(systemText)
        val fallbackAccumulated = StringBuilder()
        withTimeout(FALLBACK_TIMEOUT_MS) {
            val chat = fallback.startChat(history = history)
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    fallbackAccumulated.append(delta)
                    emit(fallbackAccumulated.toString())
                }
            }
        }
    }

    /**
     * Fast calibrated yes/no checks, categorization, and 0-100 rubric scoring via
     * Firebase AI Logic structured JSON output (gemini-3.5-flash-lite).
     */
    suspend fun scorePortfolioDecisions(portfolioJson: String): List<InvoiceDecision> {
        val prompt = """
            Evaluate every invoice in this accounts receivable JSON array.
            Apply a strict rubric:
            - riskScore (0-100): combine overdue days, amount concentration, current status, and follow-up stage.
            - confidencePct (50-99): calibrated certainty based on available signals.
            - escalateNow (true/false): true if overdue >= 30 days or high balance without payment commitment.
            - waiveLateFee (true/false): true if waiving fee could unlock rapid settlement for disputed/partial/relationship accounts.
            - recommendedStage (1-5): next escalation stage to execute in studio.

            Invoices JSON:
            $portfolioJson
        """.trimIndent()

        val rawJson = withTimeout(PRIMARY_TIMEOUT_MS) {
            val buffer = StringBuilder()
            triageModel.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("Decision engine returned an empty response.")
        }

        val root = JSONObject(rawJson)
        val arr = root.getJSONArray("decisions")
        val results = mutableListOf<InvoiceDecision>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val rawCategory = obj.optString("category", "Monitor")
            results.add(
                InvoiceDecision(
                    invoiceCode = obj.optString("invoiceCode", "INV"),
                    clientName = obj.optString("clientName", "Client"),
                    riskScore = obj.optInt("riskScore", 50).coerceIn(0, 100),
                    confidencePct = obj.optInt("confidencePct", 75).coerceIn(0, 100),
                    category = if (rawCategory in DECISION_CATEGORIES) rawCategory else "Monitor",
                    escalateNow = obj.optBoolean("escalateNow", false),
                    waiveLateFee = obj.optBoolean("waiveLateFee", false),
                    recommendedStage = obj.optInt("recommendedStage", 1).coerceIn(1, 5),
                    rationale = obj.optString("rationale", "Reviewed against live aging and balance exposure.")
                )
            )
        }
        return results
    }
}
