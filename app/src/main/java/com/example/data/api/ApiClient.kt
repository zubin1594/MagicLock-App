package com.example.data.api

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object ApiConfig {
    const val DEFAULT_BASE_URL = "https://magiclockdc.com/api/v1/"
    const val COMPANY_WHATSAPP = "919167320962"
    const val COMPANY_INSTAGRAM = "https://www.instagram.com/magiclockdc/"
    const val COMPANY_YOUTUBE = "https://www.youtube.com/@magiclockdc"
    const val COMPANY_FACEBOOK = "https://www.facebook.com/magiclockdc/"
    const val COMPANY_WEBSITE = "https://magiclockdc.com"

    fun normalizeBaseUrl(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return DEFAULT_BASE_URL
        val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
        return if (withScheme.endsWith("/")) withScheme else "$withScheme/"
    }
}

class ApiClient(
    private val tokenProvider: () -> String?,
    private val onUnauthorized: () -> Unit,
    baseUrlProvider: () -> String
) {
    private var currentBaseUrl: String = ApiConfig.normalizeBaseUrl(baseUrlProvider())
    private var cachedApi: MagicLockApi? = null

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val authInterceptor = Interceptor { chain ->
        val original = chain.request()
        val token = tokenProvider()
        val req = if (!token.isNullOrBlank()) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .header("Accept", "application/json")
                .build()
        } else {
            original.newBuilder()
                .header("Accept", "application/json")
                .build()
        }
        val response = chain.proceed(req)
        if (response.code == 401 && !token.isNullOrBlank()) {
            onUnauthorized()
        }
        response
    }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .build()

    @Synchronized
    fun service(baseUrl: String = currentBaseUrl): MagicLockApi {
        val normalized = ApiConfig.normalizeBaseUrl(baseUrl)
        if (cachedApi == null || currentBaseUrl != normalized) {
            currentBaseUrl = normalized
            cachedApi = Retrofit.Builder()
                .baseUrl(normalized)
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(MagicLockApi::class.java)
        }
        return cachedApi!!
    }
}
