package com.example.data.repo

import com.example.data.api.ApiConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class AiReplyResult(
    val text: String,
    val isError: Boolean = false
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

    override suspend fun generateReply(
        message: String,
        languageCode: String
    ): AiReplyResult = withContext(Dispatchers.IO) {
        val base = ApiConfig.normalizeBaseUrl(baseUrlProvider()).trimEnd('/')
        val url = "$base/ai_chat.php"

        val payload = JSONObject().apply {
            put("message", message)
            put("lang", languageCode)
        }

        return@withContext try {
            val requestBuilder = Request.Builder()
                .url(url)
                .post(payload.toString().toRequestBody(jsonMediaType))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")

            val token = tokenProvider()
            if (!token.isNullOrBlank()) {
                requestBuilder.header("Authorization", "Bearer $token")
            }

            client.newCall(requestBuilder.build()).execute().use { response ->
                val rawBody = response.body?.string().orEmpty().trim()
                val parsed = runCatching { JSONObject(rawBody) }.getOrNull()

                if (parsed != null) {
                    val success = parsed.optBoolean("success", false)
                    if (success) {
                        val reply = parsed.optString("reply").trim()
                        if (reply.isNotEmpty()) {
                            return@use AiReplyResult(text = reply, isError = false)
                        }
                    }
                    val serverError = parsed.optString("error").trim()
                        .ifEmpty { parsed.optString("message").trim() }
                    if (serverError.isNotEmpty()) {
                        return@use AiReplyResult(text = serverError, isError = true)
                    }
                }

                AiReplyResult(
                    text = if (!response.isSuccessful) {
                        "Unable to get a response (HTTP ${response.code}). Please try again."
                    } else {
                        "Received an empty response from the assistant. Please try again."
                    },
                    isError = true
                )
            }
        } catch (_: Exception) {
            AiReplyResult(
                text = "Could not reach the AI server. Please check your connection and try again.",
                isError = true
            )
        }
    }
}
