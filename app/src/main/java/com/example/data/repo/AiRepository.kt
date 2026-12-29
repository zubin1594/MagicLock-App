package com.example.data.repo

import android.util.Log
import com.example.data.api.KnowledgeItem
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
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

private const val TAG = "MagicLockGeminiAI"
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

interface AiRepository {
    suspend fun generateReplyStream(
        query: String,
        languageCode: String,
        languageLabel: String,
        kbMatches: List<KnowledgeItem>,
        onChunk: (String) -> Unit
    ): Result<String>
}

class FirebaseAiRepository : AiRepository {
    private val systemText = """
        You are the official multilingual AI assistant for Magic Lock (magiclockdc.com), an Indian smart security lock brand partnered with New India Assurance.
        Rules:
        - Answer strictly in the requested language (English, Hindi, Marathi, Gujarati, Tamil, or Hinglish).
        - Prioritize facts from the provided Knowledge Base context when present.
        - Be concise, accurate, friendly, and practical for Dealers, Distributors, and General Customers.
        - For direct human support, always share WhatsApp +91 9167320962.
        - Never invent policy numbers, prices, or legal promises not present in the context.
    """.trimIndent()

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(systemText) },
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400; LOW keeps latency snappy.
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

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

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; falling back to gemini-3.5-flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    override suspend fun generateReplyStream(
        query: String,
        languageCode: String,
        languageLabel: String,
        kbMatches: List<KnowledgeItem>,
        onChunk: (String) -> Unit
    ): Result<String> {
        val kbContext = if (kbMatches.isEmpty()) {
            "No direct Knowledge Base articles matched. Answer using general verified Magic Lock guidance and direct to +91 9167320962 if account-specific."
        } else {
            kbMatches.joinToString("\n\n") { item ->
                "Title: ${item.title}\nCategory: ${item.category}\nAnswer: ${item.answer}\nSource: ${item.sourceUrl}"
            }
        }

        val prompt = """
            Requested reply language: $languageLabel (code: $languageCode)

            Magic Lock Knowledge Base context (/knowledge.php):
            $kbContext

            User question:
            $query
        """.trimIndent()

        return try {
            val fullText = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        onChunk(buffer.toString())
                    }
                }
                buffer.toString()
            }
            if (fullText.isNotBlank()) {
                Result.success(fullText)
            } else {
                Result.failure(IllegalStateException("Gemini returned an empty response. Please try again."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini streaming timed out after fallback attempt", e)
            Result.failure(IllegalStateException("Request timed out. Please check your connection and try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI Logic generation failed", e)
            Result.failure(IllegalStateException(e.localizedMessage ?: "AI generation failed. Please try again."))
        }
    }
}
