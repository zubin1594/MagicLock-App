package com.example.data.repo

import android.util.Log
import com.example.BuildConfig
import com.example.data.api.KnowledgeItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

private const val TAG = "MagicLockGeminiRest"
private const val GEMINI_REST_URL =
    "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"

data class AiReplyResult(
    val text: String,
    val usedKnowledgeBaseFallback: Boolean,
    val statusNote: String? = null
)

interface AiRepository {
    suspend fun generateReply(
        query: String,
        languageCode: String,
        languageLabel: String,
        kbMatches: List<KnowledgeItem>
    ): AiReplyResult
}

/**
 * Direct Gemini 2.5 Flash REST API client using OkHttp + BuildConfig.GEMINI_API_KEY.
 * Zero Firebase / FirebaseApp dependency. Gracefully serves verified /knowledge.php answers
 * when no key is configured or when offline.
 */
class GeminiRestAiRepository : AiRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private fun resolveApiKey(): String {
        val raw = runCatching { BuildConfig.GEMINI_API_KEY }.getOrDefault("").trim()
        if (raw.isBlank() || raw == "MY_GEMINI_API_KEY" || raw.startsWith("YOUR_")) return ""
        return raw
    }

    override suspend fun generateReply(
        query: String,
        languageCode: String,
        languageLabel: String,
        kbMatches: List<KnowledgeItem>
    ): AiReplyResult = withContext(Dispatchers.IO) {
        val apiKey = resolveApiKey()
        if (apiKey.isEmpty()) {
            return@withContext formatKnowledgeBaseFallback(
                kbMatches = kbMatches,
                languageLabel = languageLabel,
                note = "Knowledge Base mode • Add GEMINI_API_KEY in Secrets for live Gemini replies"
            )
        }

        val kbContext = if (kbMatches.isEmpty()) {
            "No direct Knowledge Base articles matched. Provide helpful general Magic Lock guidance and share WhatsApp +91 9167320962 for human support."
        } else {
            kbMatches.joinToString("\n\n") { item ->
                "Title: ${item.title}\nCategory: ${item.category}\nAnswer: ${item.answer}\nSource: ${item.sourceUrl}"
            }
        }

        val systemInstruction = """
            You are the official multilingual AI assistant for Magic Lock (magiclockdc.com), an Indian smart security lock brand partnered with New India Assurance.
            - Respond strictly in $languageLabel (language code: $languageCode).
            - Ground facts strictly in the provided Magic Lock Knowledge Base (/knowledge.php).
            - Be concise, accurate, friendly, and practical for Dealers, Distributors, and Customers.
            - Share WhatsApp +91 9167320962 for direct human support.
            - Do not invent policy numbers, prices, or legal guarantees not present in the context.
        """.trimIndent()

        val payload = JSONObject().apply {
            put(
                "system_instruction",
                JSONObject().put(
                    "parts",
                    JSONArray().put(JSONObject().put("text", systemInstruction))
                )
            )
            put(
                "contents",
                JSONArray().put(
                    JSONObject()
                        .put("role", "user")
                        .put(
                            "parts",
                            JSONArray().put(
                                JSONObject().put(
                                    "text",
                                    "Knowledge Base Context:\n$kbContext\n\nUser Question:\n$query"
                                )
                            )
                        )
                )
            )
            put(
                "generationConfig",
                JSONObject()
                    .put("temperature", 0.35)
                    .put("maxOutputTokens", 700)
            )
        }

        return@withContext try {
            val request = Request.Builder()
                .url("$GEMINI_REST_URL?key=$apiKey")
                .post(payload.toString().toRequestBody(jsonMediaType))
                .header("Content-Type", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    Log.w(TAG, "Gemini REST HTTP ${response.code}: $body")
                    return@use formatKnowledgeBaseFallback(
                        kbMatches = kbMatches,
                        languageLabel = languageLabel,
                        note = "Showing verified Magic Lock Knowledge Base (HTTP ${response.code})"
                    )
                }
                val parsed = JSONObject(body)
                val replyText = parsed
                    .optJSONArray("candidates")
                    ?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                    ?.optJSONObject(0)
                    ?.optString("text")
                    ?.trim()
                    .orEmpty()

                if (replyText.isNotBlank()) {
                    AiReplyResult(
                        text = replyText,
                        usedKnowledgeBaseFallback = false,
                        statusNote = null
                    )
                } else {
                    formatKnowledgeBaseFallback(
                        kbMatches = kbMatches,
                        languageLabel = languageLabel,
                        note = "Showing verified Magic Lock Knowledge Base"
                    )
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Gemini REST unavailable; falling back to /knowledge.php matches", e)
            formatKnowledgeBaseFallback(
                kbMatches = kbMatches,
                languageLabel = languageLabel,
                note = "Offline mode • Showing verified Magic Lock Knowledge Base"
            )
        }
    }

    private fun formatKnowledgeBaseFallback(
        kbMatches: List<KnowledgeItem>,
        languageLabel: String,
        note: String
    ): AiReplyResult {
        if (kbMatches.isEmpty()) {
            return AiReplyResult(
                text = "I couldn't find an exact Knowledge Base match for that query right now. For instant assistance in $languageLabel, please message Magic Lock Support on WhatsApp at +91 9167320962 (Mon–Sat, 9:30 AM – 7:00 PM IST) or visit magiclockdc.com.",
                usedKnowledgeBaseFallback = true,
                statusNote = note
            )
        }
        val formatted = buildString {
            kbMatches.take(3).forEachIndexed { idx, item ->
                if (idx > 0) append("\n\n")
                append("• ")
                append(item.title)
                append("\n")
                append(item.answer)
            }
            append("\n\nNeed personal help? WhatsApp Magic Lock Support: +91 9167320962")
        }
        return AiReplyResult(
            text = formatted,
            usedKnowledgeBaseFallback = true,
            statusNote = note
        )
    }
}
