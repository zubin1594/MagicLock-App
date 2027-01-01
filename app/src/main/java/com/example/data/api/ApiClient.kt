package com.example.data.api

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

object ApiConfig {
    const val BASE_URL = "https://new.mldcapp.in/api/v1"
    const val COMPANY_WHATSAPP = "919167320962"
    const val COMPANY_WHATSAPP_DISPLAY = "+91 9167320962"
    const val COMPANY_INSTAGRAM = "https://www.instagram.com/magiclockdc/"
    const val COMPANY_YOUTUBE = "https://www.youtube.com/@magiclockdc"
    const val COMPANY_FACEBOOK = "https://www.facebook.com/magiclockdc/"
    const val COMPANY_WEBSITE = "https://magiclockdc.com"

    fun normalizeBaseUrl(raw: String): String {
        val trimmed = raw.trim().ifEmpty { BASE_URL }
        val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
        return if (withScheme.endsWith("/")) withScheme else "$withScheme/"
    }

    fun insurancePdfUrl(pdfUrl: String?, pdfToken: String?, baseUrl: String = BASE_URL): String {
        val direct = pdfUrl?.trim().orEmpty()
        if (direct.startsWith("https://") || direct.startsWith("http://")) {
            return direct
        }
        val token = pdfToken?.trim().orEmpty()
        if (token.isNotEmpty()) {
            val encoded = URLEncoder.encode(token, "UTF-8")
            return "${normalizeBaseUrl(baseUrl)}insurance_pdf.php?token=$encoded"
        }
        if (direct.isNotEmpty()) {
            val cleaned = direct.removePrefix("/")
            return "${normalizeBaseUrl(baseUrl)}$cleaned"
        }
        return ""
    }

    /**
     * Resolves a backend media URL (such as `profile_photo_url`) into a full absolute URL.
     * Supports full http/https URLs as well as root-relative (`/uploads/...`) or API-relative paths.
     */
    fun resolveMediaUrl(rawUrl: String?, baseUrl: String = BASE_URL): String? {
        val clean = rawUrl?.trim().orEmpty()
        if (clean.isEmpty()) return null
        if (clean.startsWith("https://", ignoreCase = true) ||
            clean.startsWith("http://", ignoreCase = true)
        ) {
            return clean
        }
        val normalizedBase = normalizeBaseUrl(baseUrl)
        return if (clean.startsWith("/")) {
            val uri = runCatching { java.net.URI(normalizedBase) }.getOrNull()
            if (uri != null && !uri.scheme.isNullOrBlank() && !uri.host.isNullOrBlank()) {
                val portPart = if (uri.port != -1) ":${uri.port}" else ""
                "${uri.scheme}://${uri.host}$portPart$clean"
            } else {
                "$normalizedBase${clean.removePrefix("/")}"
            }
        } else {
            "$normalizedBase$clean"
        }
    }
}

class ApiClient(
    private val tokenProvider: () -> String?,
    private val onUnauthorized: () -> Unit,
    baseUrlProvider: () -> String = { ApiConfig.BASE_URL }
) {
    private var currentBaseUrl: String = ApiConfig.normalizeBaseUrl(baseUrlProvider())
    private var cachedApi: MagicLockApi? = null

    private val moshi: Moshi = SafeMoshiFactory.build()

    private val authInterceptor = Interceptor { chain ->
        val original = chain.request()
        val urlStr = original.url.toString()
        val action = original.url.queryParameter("action").orEmpty().lowercase()
        val isPublicAuthAction = urlStr.contains("auth.php") &&
            (action == "login" || action == "forgot_password" || action == "reset_password")
        val isPublicEndpoint = urlStr.contains("products.php") ||
            urlStr.contains("guest_warranty.php") ||
            urlStr.contains("knowledge.php")
        val skipAuth = isPublicAuthAction || isPublicEndpoint

        val token = if (skipAuth) null else tokenProvider()
        val req = if (!token.isNullOrBlank()) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .header("Accept", "application/json")
                .build()
        } else {
            original.newBuilder()
                .removeHeader("Authorization")
                .header("Accept", "application/json")
                .build()
        }
        val response = chain.proceed(req)
        if (!skipAuth && response.code == 401 && !token.isNullOrBlank()) {
            onUnauthorized()
        }
        response
    }

    private val safeLogger = HttpLoggingInterceptor().apply {
        redactHeader("Authorization")
        redactHeader("Cookie")
        level = HttpLoggingInterceptor.Level.NONE
    }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(safeLogger)
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .build()

    @Synchronized
    fun service(baseUrl: String = currentBaseUrl): MagicLockApi {
        val normalized = ApiConfig.normalizeBaseUrl(baseUrl)
        val existing = cachedApi
        if (existing != null && currentBaseUrl == normalized) {
            return existing
        }
        currentBaseUrl = normalized
        val created = Retrofit.Builder()
            .baseUrl(normalized)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi).asLenient())
            .build()
            .create(MagicLockApi::class.java)
        cachedApi = created
        return created
    }
}
