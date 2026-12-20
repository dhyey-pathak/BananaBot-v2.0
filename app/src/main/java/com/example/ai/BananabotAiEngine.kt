package com.example.ai

import android.util.Log
import com.example.data.ChatMessageEntity
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "BananabotAiEngine"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class AiReplyResult(
    val text: String,
    val modelUsed: String,
    val thinkingLabel: String
)

class BananabotAiEngine {

    private val systemInstruction: Content by lazy {
        content { text(BananabotPrompts.SYSTEM_PROMPT.trim()) }
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemInstruction,
            generationConfig = generationConfig {
                maxOutputTokens = BananabotPrompts.MAX_OUTPUT_TOKENS
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    // Lazy initialization prevents Firebase.ai access before App Check setup completes.
    private val deepPrimaryModel: GenerativeModel by lazy {
        // gemini-4-hydrogen supports LOW, MEDIUM, HIGH (MINIMAL throws HTTP 400).
        createModel(BananabotPrompts.PRIMARY_MODEL, ThinkingLevel.MEDIUM)
    }

    private val standardPrimaryModel: GenerativeModel by lazy {
        createModel(BananabotPrompts.PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val deepFallbackModel: GenerativeModel by lazy {
        createModel(BananabotPrompts.FALLBACK_MODEL, ThinkingLevel.LOW)
    }

    private val standardFallbackModel: GenerativeModel by lazy {
        createModel(BananabotPrompts.FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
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

    suspend fun streamReply(
        historyMessages: List<ChatMessageEntity>,
        userMessage: String,
        deepMode: Boolean,
        onChunk: (String) -> Unit
    ): AiReplyResult {
        val historyContent = historyMessages.map { item ->
            val role = if (item.role == "assistant") "model" else "user"
            content(role) { text(item.content) }
        }
        val primary = if (deepMode) deepPrimaryModel else standardPrimaryModel
        val fallback = if (deepMode) deepFallbackModel else standardFallbackModel
        val thinkingLabel = if (deepMode) "deep" else "standard"

        val primaryAttempt: suspend () -> AiReplyResult = {
            val text = executeStreamingChat(primary, historyContent, userMessage, onChunk)
            AiReplyResult(
                text = text,
                modelUsed = BananabotPrompts.PRIMARY_MODEL,
                thinkingLabel = thinkingLabel
            )
        }

        return try {
            withTimeout(PRIMARY_TIMEOUT_MS) { primaryAttempt() }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
            onChunk("")
            withTimeout(FALLBACK_TIMEOUT_MS) {
                val text = executeStreamingChat(fallback, historyContent, userMessage, onChunk)
                AiReplyResult(
                    text = text,
                    modelUsed = BananabotPrompts.FALLBACK_MODEL,
                    thinkingLabel = thinkingLabel
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back to ${BananabotPrompts.FALLBACK_MODEL}", e)
            onChunk("")
            withTimeout(FALLBACK_TIMEOUT_MS) {
                val text = executeStreamingChat(fallback, historyContent, userMessage, onChunk)
                AiReplyResult(
                    text = text,
                    modelUsed = BananabotPrompts.FALLBACK_MODEL,
                    thinkingLabel = thinkingLabel
                )
            }
        }
    }

    private suspend fun executeStreamingChat(
        model: GenerativeModel,
        history: List<Content>,
        userMessage: String,
        onChunk: (String) -> Unit
    ): String {
        val chat = model.startChat(history = history)
        val accumulated = StringBuilder()
        chat.sendMessageStream(userMessage).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                accumulated.append(delta)
                onChunk(accumulated.toString())
            }
        }
        val finalText = accumulated.toString().trim()
        if (finalText.isEmpty()) {
            throw IllegalStateException("Gemini returned an empty response.")
        }
        return finalText
    }
}
