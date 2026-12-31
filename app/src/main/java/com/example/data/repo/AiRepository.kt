package com.example.data.repo

import com.example.data.api.ApiConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.TimeUnit

data class AiReplyResult(
    val text: String,
    val isError: Boolean = false,
    val isHighVolume: Boolean = false
)

interface AiRepository {
    suspend fun generateReply(
        message: String,
        languageCode: String
    ): AiReplyResult
}

/**
 * Backend AI Chat client posting directly to `${BASE_URL}/ai_chat.php`.
 * No direct Google Gemini API call and no client-side GEMINI_API_KEY.
 * Automatically retries once on high-volume / HTTP 503 / 429 responses.
 */
class BackendAiRepository(
    private val baseUrlProvider: () -> String,
    private val tokenProvider: () -> String? = { null }
) : AiRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private fun looksLikeHighVolume(code: Int, text: String): Boolean {
        if (code == 503 || code == 429 || code == 502 || code == 504) return true
        val lower = text.lowercase(Locale.US)
        return lower.contains("high volume") ||
            lower.contains("overloaded") ||
            lower.contains("rate limit") ||
            lower.contains("too many requests") ||
            lower.contains("temporarily unavailable") ||
            lower.contains("model is busy") ||
            lower.contains("capacity") ||
            lower.contains("resource exhausted")
    }

    private fun executeSingleRequest(
        url: String,
        payloadJson: String,
        token: String?
    ): AiReplyResult {
        val requestBuilder = Request.Builder()
            .url(url)
            .post(payloadJson.toRequestBody(jsonMediaType))
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")

        if (!token.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        return client.newCall(requestBuilder.build()).execute().use { response ->
            val rawBody = response.body?.string().orEmpty().trim()
            val parsed = runCatching { JSONObject(rawBody) }.getOrNull()

            if (parsed != null) {
                val success = parsed.optBoolean("success", false)
                if (success) {
                    val reply = parsed.optString("reply").trim()
                    if (reply.isNotEmpty()) {
                        return@use AiReplyResult(text = reply, isError = false, isHighVolume = false)
                    }
                }
                val serverError = parsed.optString("error").trim()
                    .ifEmpty { parsed.optString("message").trim() }
                if (serverError.isNotEmpty()) {
                    val highVol = looksLikeHighVolume(response.code, serverError)
                    return@use AiReplyResult(
                        text = serverError,
                        isError = true,
                        isHighVolume = highVol
                    )
                }
            }

            val highVol = looksLikeHighVolume(response.code, rawBody)
            AiReplyResult(
                text = when {
                    highVol -> "Suraksha AI is experiencing high volume right now. Please try again in a moment."
                    !response.isSuccessful -> "Unable to get a response (HTTP ${response.code}). Please try again."
                    else -> "Received an empty response from the assistant. Please try again."
                },
                isError = true,
                isHighVolume = highVol
            )
        }
    }

    override suspend fun generateReply(
        message: String,
        languageCode: String
    ): AiReplyResult = withContext(Dispatchers.IO) {
        val base = ApiConfig.normalizeBaseUrl(baseUrlProvider()).trimEnd('/')
        val url = "$base/ai_chat.php"
        val token = tokenProvider()

        val payloadJson = JSONObject().apply {
            put("message", message)
            put("lang", languageCode)
        }.toString()

        return@withContext try {
            val firstAttempt = executeSingleRequest(url, payloadJson, token)
            if (firstAttempt.isError && firstAttempt.isHighVolume) {
                // Automatic 1.5s backoff retry once for transient high-volume load
                delay(1500L)
                executeSingleRequest(url, payloadJson, token)
            } else {
                firstAttempt
            }
        } catch (_: Exception) {
            AiReplyResult(
                text = "Could not reach the AI server. Please check your connection and try again.",
                isError = true,
                isHighVolume = false
            )
        }
    }
}
