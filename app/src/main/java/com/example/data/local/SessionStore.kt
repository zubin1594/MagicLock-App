package com.example.data.local

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.api.ApiConfig
import com.example.data.api.SafeMoshiFactory
import com.example.data.api.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale

private val Context.magicLockDataStore: DataStore<Preferences> by preferencesDataStore(name = "magic_lock_session_v2")

object DashboardWidgetIds {
    // Dealer / Distributor widgets (6 customizable, select 4–6)
    const val TOTAL_SALES = "TOTAL_SALES"
    const val TOTAL_ORDERS = "TOTAL_ORDERS"
    const val TOP_PRODUCT = "TOP_PRODUCT"
    const val PENDING_PAYMENTS = "PENDING_PAYMENTS"
    const val INSURANCE_RENEWED = "INSURANCE_RENEWED"
    const val MONTHLY_TARGET = "MONTHLY_TARGET"

    val ALL_DEALER_WIDGETS = listOf(
        TOTAL_SALES, TOTAL_ORDERS, TOP_PRODUCT, PENDING_PAYMENTS, INSURANCE_RENEWED, MONTHLY_TARGET
    )
    val DEFAULT_DEALER_WIDGETS = listOf(
        TOTAL_SALES, TOTAL_ORDERS, TOP_PRODUCT, PENDING_PAYMENTS
    )

    // Telecaller widgets (6 customizable, select 4–6)
    const val TOTAL_LEADS = "TOTAL_LEADS"
    const val UNATTENDED_LEADS = "UNATTENDED_LEADS"
    const val FOLLOWUP_DUE = "FOLLOWUP_DUE"
    const val CLOSED_LEADS = "CLOSED_LEADS"
    const val CALLS_LOGGED = "CALLS_LOGGED"
    const val CONVERSION_RATE = "CONVERSION_RATE"

    val ALL_TELECALLER_WIDGETS = listOf(
        TOTAL_LEADS, UNATTENDED_LEADS, FOLLOWUP_DUE, CLOSED_LEADS, CALLS_LOGGED, CONVERSION_RATE
    )
    val DEFAULT_TELECALLER_WIDGETS = listOf(
        TOTAL_LEADS, UNATTENDED_LEADS, FOLLOWUP_DUE, CLOSED_LEADS
    )
}

data class StoredSession(
    val token: String? = null,
    val expiresAt: String? = null,
    val user: UserProfile? = null,
    val baseUrl: String = ApiConfig.BASE_URL,
    val avatarUri: String? = null,
    val isDarkMode: Boolean = true,
    val appLanguage: String = "en",
    val isBiometricEnabled: Boolean = false,
    val isPasscodeEnabled: Boolean = false,
    val passcodeHash: String? = null,
    val passcodeSalt: String? = null,
    val dealerWidgets: List<String> = DashboardWidgetIds.DEFAULT_DEALER_WIDGETS,
    val telecallerWidgets: List<String> = DashboardWidgetIds.DEFAULT_TELECALLER_WIDGETS,
    val lastGpsTime: String? = null,
    val lastGpsCoords: String? = null,
    val lastGpsCity: String? = null,
    val lastGpsState: String? = null,
    val lastGpsLat: Double? = null,
    val lastGpsLng: Double? = null,
    // Persistent quick-auth vault (mirrors ml_quick_auth — never wiped on logout)
    val quickAuthToken: String? = null,
    val quickAuthExpiresAt: String? = null,
    val quickAuthUser: UserProfile? = null,
    val quickAuthEmail: String? = null,
    val quickAuthDealerId: Int? = null,
    val quickAuthDealerName: String? = null
) {
    val hasAppLockConfigured: Boolean
        get() = isBiometricEnabled || (isPasscodeEnabled && !passcodeHash.isNullOrBlank() && !passcodeSalt.isNullOrBlank())

    val hasQuickAuthCredentials: Boolean
        get() = !quickAuthToken.isNullOrBlank() &&
            quickAuthUser != null &&
            !quickAuthEmail.isNullOrBlank()
}

/**
 * Cryptographic helper for local 4-digit passcode (salted SHA-256 + constant-time compare).
 * Never stores plaintext PINs.
 */
object PasscodeCrypto {
    fun generateSaltBase64(): String {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        return Base64.encodeToString(salt, Base64.NO_WRAP)
    }

    fun hashPin(pin: String, saltBase64: String): String {
        val saltBytes = Base64.decode(saltBase64, Base64.NO_WRAP)
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(saltBytes)
        digest.update(pin.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(digest.digest(), Base64.NO_WRAP)
    }

    fun verifyPin(pin: String, saltBase64: String?, expectedHashBase64: String?): Boolean {
        if (saltBase64.isNullOrBlank() || expectedHashBase64.isNullOrBlank()) return false
        return runCatching {
            val actual = Base64.decode(hashPin(pin, saltBase64), Base64.NO_WRAP)
            val expected = Base64.decode(expectedHashBase64, Base64.NO_WRAP)
            MessageDigest.isEqual(actual, expected)
        }.getOrDefault(false)
    }
}

class SessionStore(private val context: Context) {
    private val moshi = SafeMoshiFactory.build()
    private val userAdapter = moshi.adapter(UserProfile::class.java).lenient()

    // Synchronous SharedPreferences strictly for one-time social gate persistence keyed by user.id
    private val gatePrefs = context.getSharedPreferences("magic_lock_social_gate_prefs", Context.MODE_PRIVATE)
    // Synchronous SharedPreferences mirror for instant Light/Dark theme persistence across restarts
    private val themePrefs = context.getSharedPreferences("magic_lock_theme_prefs", Context.MODE_PRIVATE)

    fun getSavedDarkModeSync(defaultValue: Boolean = true): Boolean =
        themePrefs.getBoolean("ui_dark_mode", defaultValue)

    fun setDarkModeSync(enabled: Boolean) {
        themePrefs.edit().putBoolean("ui_dark_mode", enabled).apply()
    }

    private object Keys {
        val TOKEN = stringPreferencesKey("auth_token")
        val EXPIRES_AT = stringPreferencesKey("auth_expires_at")
        val USER_JSON = stringPreferencesKey("user_profile_json")
        val AVATAR_URI = stringPreferencesKey("profile_avatar_uri")
        val IS_DARK_MODE = booleanPreferencesKey("ui_dark_mode")
        val APP_LANGUAGE = stringPreferencesKey("ui_app_language")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("app_lock_biometric_enabled")
        val PASSCODE_ENABLED = booleanPreferencesKey("app_lock_passcode_enabled")
        val PASSCODE_HASH = stringPreferencesKey("app_lock_passcode_hash")
        val PASSCODE_SALT = stringPreferencesKey("app_lock_passcode_salt")
        val DEALER_WIDGETS = stringPreferencesKey("dashboard_dealer_widgets")
        val TELECALLER_WIDGETS = stringPreferencesKey("dashboard_telecaller_widgets")
        val LAST_GPS_TIME = stringPreferencesKey("last_gps_time")
        val LAST_GPS_COORDS = stringPreferencesKey("last_gps_coords")
        val LAST_GPS_CITY = stringPreferencesKey("last_gps_city")
        val LAST_GPS_STATE = stringPreferencesKey("last_gps_state")
        val LAST_GPS_LAT = doublePreferencesKey("last_gps_lat")
        val LAST_GPS_LNG = doublePreferencesKey("last_gps_lng")
        // Persistent quick-auth vault (ml_quick_auth) — separated from active session
        val QUICK_AUTH_TOKEN = stringPreferencesKey("ml_quick_auth_token")
        val QUICK_AUTH_EXPIRES_AT = stringPreferencesKey("ml_quick_auth_expires_at")
        val QUICK_AUTH_USER_JSON = stringPreferencesKey("ml_quick_auth_user_json")
        val QUICK_AUTH_EMAIL = stringPreferencesKey("ml_quick_auth_email")
        val QUICK_AUTH_DEALER_ID = stringPreferencesKey("ml_quick_auth_dealer_id")
        val QUICK_AUTH_DEALER_NAME = stringPreferencesKey("ml_quick_auth_dealer_name")
    }

    val sessionFlow: Flow<StoredSession> = context.magicLockDataStore.data
        .catch { emit(emptyPreferences()) }
        .map { prefs ->
            val user = prefs[Keys.USER_JSON]?.let {
                runCatching { userAdapter.fromJson(it) }.getOrNull()
            }
        val parsedDealerWidgets = prefs[Keys.DEALER_WIDGETS]
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it in DashboardWidgetIds.ALL_DEALER_WIDGETS }
            ?.takeIf { it.size in 4..6 }
            ?: DashboardWidgetIds.DEFAULT_DEALER_WIDGETS

        val parsedTelecallerWidgets = prefs[Keys.TELECALLER_WIDGETS]
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it in DashboardWidgetIds.ALL_TELECALLER_WIDGETS }
            ?.takeIf { it.size in 4..6 }
            ?: DashboardWidgetIds.DEFAULT_TELECALLER_WIDGETS

        val quickUser = prefs[Keys.QUICK_AUTH_USER_JSON]?.let {
            runCatching { userAdapter.fromJson(it) }.getOrNull()
        }

        StoredSession(
            token = prefs[Keys.TOKEN],
            expiresAt = prefs[Keys.EXPIRES_AT],
            user = user,
            baseUrl = ApiConfig.BASE_URL,
            avatarUri = prefs[Keys.AVATAR_URI],
            isDarkMode = prefs[Keys.IS_DARK_MODE] ?: getSavedDarkModeSync(true),
            appLanguage = prefs[Keys.APP_LANGUAGE] ?: "en",
            isBiometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: false,
            isPasscodeEnabled = prefs[Keys.PASSCODE_ENABLED] ?: false,
            passcodeHash = prefs[Keys.PASSCODE_HASH],
            passcodeSalt = prefs[Keys.PASSCODE_SALT],
            dealerWidgets = parsedDealerWidgets,
            telecallerWidgets = parsedTelecallerWidgets,
            lastGpsTime = prefs[Keys.LAST_GPS_TIME],
            lastGpsCoords = prefs[Keys.LAST_GPS_COORDS],
            lastGpsCity = prefs[Keys.LAST_GPS_CITY],
            lastGpsState = prefs[Keys.LAST_GPS_STATE],
            lastGpsLat = prefs[Keys.LAST_GPS_LAT],
            lastGpsLng = prefs[Keys.LAST_GPS_LNG],
            quickAuthToken = prefs[Keys.QUICK_AUTH_TOKEN],
            quickAuthExpiresAt = prefs[Keys.QUICK_AUTH_EXPIRES_AT],
            quickAuthUser = quickUser,
            quickAuthEmail = prefs[Keys.QUICK_AUTH_EMAIL] ?: quickUser?.email,
            quickAuthDealerId = prefs[Keys.QUICK_AUTH_DEALER_ID]?.toIntOrNull() ?: quickUser?.id,
            quickAuthDealerName = prefs[Keys.QUICK_AUTH_DEALER_NAME] ?: quickUser?.fullName
        )
    }

    suspend fun saveSession(token: String, expiresAt: String, user: UserProfile) {
        val userJson = userAdapter.toJson(user)
        context.magicLockDataStore.edit { prefs ->
            // Active session keys (cleared on logout)
            prefs[Keys.TOKEN] = token
            prefs[Keys.EXPIRES_AT] = expiresAt
            prefs[Keys.USER_JSON] = userJson
            // Persistent quick-auth vault (ml_quick_auth — preserved across logout)
            prefs[Keys.QUICK_AUTH_TOKEN] = token
            prefs[Keys.QUICK_AUTH_EXPIRES_AT] = expiresAt
            prefs[Keys.QUICK_AUTH_USER_JSON] = userJson
            prefs[Keys.QUICK_AUTH_EMAIL] = user.email
            prefs[Keys.QUICK_AUTH_DEALER_ID] = user.id.toString()
            prefs[Keys.QUICK_AUTH_DEALER_NAME] = user.fullName
        }
    }

    suspend fun updateUser(user: UserProfile) {
        val userJson = userAdapter.toJson(user)
        context.magicLockDataStore.edit { prefs ->
            prefs[Keys.USER_JSON] = userJson
            // Keep persistent quick-auth user profile in sync
            prefs[Keys.QUICK_AUTH_USER_JSON] = userJson
            prefs[Keys.QUICK_AUTH_EMAIL] = user.email
            prefs[Keys.QUICK_AUTH_DEALER_ID] = user.id.toString()
            prefs[Keys.QUICK_AUTH_DEALER_NAME] = user.fullName
        }
    }

    /**
     * CRITICAL LOGOUT FIX:
     * Only clears active session keys (ml_active_session).
     * NEVER clears ml_quick_auth, passcode hash/salt, or biometric toggle.
     */
    suspend fun clearSession() {
        context.magicLockDataStore.edit { prefs ->
            prefs.remove(Keys.TOKEN)
            prefs.remove(Keys.EXPIRES_AT)
            prefs.remove(Keys.USER_JSON)
        }
    }

    /**
     * Used strictly on HTTP 401 Unauthorized (token truly expired/revoked on server).
     * Clears both active session and expired quick-auth token while preserving the user's
     * local biometric/passcode preference so they can re-bind automatically after one login.
     */
    suspend fun clearSessionAndQuickAuthToken() {
        context.magicLockDataStore.edit { prefs ->
            prefs.remove(Keys.TOKEN)
            prefs.remove(Keys.EXPIRES_AT)
            prefs.remove(Keys.USER_JSON)
            prefs.remove(Keys.QUICK_AUTH_TOKEN)
            prefs.remove(Keys.QUICK_AUTH_EXPIRES_AT)
            prefs.remove(Keys.QUICK_AUTH_USER_JSON)
        }
    }

    /**
     * Restores the active session directly from persistent ml_quick_auth vault.
     * Returns true when a saved token & user were restored.
     */
    suspend fun restoreSessionFromQuickAuth(): Boolean {
        var restored = false
        context.magicLockDataStore.edit { prefs ->
            val qToken = prefs[Keys.QUICK_AUTH_TOKEN]
            val qUserJson = prefs[Keys.QUICK_AUTH_USER_JSON]
            val qExpires = prefs[Keys.QUICK_AUTH_EXPIRES_AT].orEmpty()
            if (!qToken.isNullOrBlank() && !qUserJson.isNullOrBlank()) {
                prefs[Keys.TOKEN] = qToken
                prefs[Keys.EXPIRES_AT] = qExpires
                prefs[Keys.USER_JSON] = qUserJson
                restored = true
            }
        }
        return restored
    }

    suspend fun setAvatarUri(uri: String?) {
        context.magicLockDataStore.edit {
            if (uri == null) it.remove(Keys.AVATAR_URI) else it[Keys.AVATAR_URI] = uri
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        setDarkModeSync(enabled)
        context.magicLockDataStore.edit { prefs ->
            prefs[Keys.IS_DARK_MODE] = enabled
        }
    }

    suspend fun setAppLanguage(langCode: String) {
        val safe = if (langCode == "hi") "hi" else "en"
        context.magicLockDataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = safe
        }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.magicLockDataStore.edit { prefs ->
            prefs[Keys.BIOMETRIC_ENABLED] = enabled
            if (enabled) {
                // Automatically bind current active session into persistent ml_quick_auth
                val activeToken = prefs[Keys.TOKEN]
                val activeUserJson = prefs[Keys.USER_JSON]
                val activeExpires = prefs[Keys.EXPIRES_AT].orEmpty()
                if (!activeToken.isNullOrBlank() && !activeUserJson.isNullOrBlank()) {
                    prefs[Keys.QUICK_AUTH_TOKEN] = activeToken
                    prefs[Keys.QUICK_AUTH_EXPIRES_AT] = activeExpires
                    prefs[Keys.QUICK_AUTH_USER_JSON] = activeUserJson
                    runCatching { userAdapter.fromJson(activeUserJson) }.getOrNull()?.let { u ->
                        prefs[Keys.QUICK_AUTH_EMAIL] = u.email
                        prefs[Keys.QUICK_AUTH_DEALER_ID] = u.id.toString()
                        prefs[Keys.QUICK_AUTH_DEALER_NAME] = u.fullName
                    }
                }
            }
        }
    }

    suspend fun enablePasscode(pin: String) {
        val salt = PasscodeCrypto.generateSaltBase64()
        val hash = PasscodeCrypto.hashPin(pin, salt)
        context.magicLockDataStore.edit { prefs ->
            prefs[Keys.PASSCODE_SALT] = salt
            prefs[Keys.PASSCODE_HASH] = hash
            prefs[Keys.PASSCODE_ENABLED] = true
            // Automatically bind current active session into persistent ml_quick_auth
            val activeToken = prefs[Keys.TOKEN]
            val activeUserJson = prefs[Keys.USER_JSON]
            val activeExpires = prefs[Keys.EXPIRES_AT].orEmpty()
            if (!activeToken.isNullOrBlank() && !activeUserJson.isNullOrBlank()) {
                prefs[Keys.QUICK_AUTH_TOKEN] = activeToken
                prefs[Keys.QUICK_AUTH_EXPIRES_AT] = activeExpires
                prefs[Keys.QUICK_AUTH_USER_JSON] = activeUserJson
                runCatching { userAdapter.fromJson(activeUserJson) }.getOrNull()?.let { u ->
                    prefs[Keys.QUICK_AUTH_EMAIL] = u.email
                    prefs[Keys.QUICK_AUTH_DEALER_ID] = u.id.toString()
                    prefs[Keys.QUICK_AUTH_DEALER_NAME] = u.fullName
                }
            }
        }
    }

    suspend fun disablePasscode() {
        context.magicLockDataStore.edit { prefs ->
            prefs[Keys.PASSCODE_ENABLED] = false
            prefs.remove(Keys.PASSCODE_HASH)
            prefs.remove(Keys.PASSCODE_SALT)
        }
    }

    suspend fun setDealerWidgets(widgets: List<String>) {
        val valid = widgets.distinct().filter { it in DashboardWidgetIds.ALL_DEALER_WIDGETS }
        if (valid.size !in 4..6) return
        context.magicLockDataStore.edit { prefs ->
            prefs[Keys.DEALER_WIDGETS] = valid.joinToString(",")
        }
    }

    suspend fun setTelecallerWidgets(widgets: List<String>) {
        val valid = widgets.distinct().filter { it in DashboardWidgetIds.ALL_TELECALLER_WIDGETS }
        if (valid.size !in 4..6) return
        context.magicLockDataStore.edit { prefs ->
            prefs[Keys.TELECALLER_WIDGETS] = valid.joinToString(",")
        }
    }

    suspend fun saveLastGps(
        timeLabel: String,
        coordsLabel: String,
        city: String,
        state: String,
        latitude: Double,
        longitude: Double
    ) {
        context.magicLockDataStore.edit { prefs ->
            prefs[Keys.LAST_GPS_TIME] = timeLabel
            prefs[Keys.LAST_GPS_COORDS] = coordsLabel
            prefs[Keys.LAST_GPS_CITY] = city
            prefs[Keys.LAST_GPS_STATE] = state
            prefs[Keys.LAST_GPS_LAT] = latitude
            prefs[Keys.LAST_GPS_LNG] = longitude
        }
    }

    private fun emailNorm(email: String) = email.trim().lowercase(Locale.US)

    private fun gateDoneKeyForId(id: Int) = "social_gate_done_$id"
    private fun gateDoneKeyForEmail(email: String) = "social_gate_done_email_${emailNorm(email)}"

    /**
     * Strictly ONE-TIME social gate check keyed by `social_gate_done_${user.id}`
     * (plus normalized email & userCode fallback so it never reappears across logout/restart).
     */
    fun isSocialGateDone(user: UserProfile): Boolean {
        val e = emailNorm(user.email)
        val code = user.userCode.trim().lowercase(Locale.US)
        if (user.id > 0 && gatePrefs.getBoolean(gateDoneKeyForId(user.id), false)) return true
        if (e.isNotEmpty() && gatePrefs.getBoolean(gateDoneKeyForEmail(e), false)) return true
        if (code.isNotEmpty() && gatePrefs.getBoolean("social_gate_done_code_$code", false)) return true
        return false
    }

    fun getSocialGateState(user: UserProfile): Pair<Boolean, Boolean> {
        if (isSocialGateDone(user)) return true to true
        val e = emailNorm(user.email)
        val code = user.userCode.trim().lowercase(Locale.US)
        val igDone = (user.id > 0 && gatePrefs.getBoolean("social_ig_${user.id}", false)) ||
            (e.isNotEmpty() && gatePrefs.getBoolean("social_ig_email_$e", false)) ||
            (code.isNotEmpty() && gatePrefs.getBoolean("social_ig_code_$code", false))
        val ytDone = (user.id > 0 && gatePrefs.getBoolean("social_yt_${user.id}", false)) ||
            (e.isNotEmpty() && gatePrefs.getBoolean("social_yt_email_$e", false)) ||
            (code.isNotEmpty() && gatePrefs.getBoolean("social_yt_code_$code", false))
        if (igDone && ytDone) {
            markSocialGateDone(user)
            return true to true
        }
        return igDone to ytDone
    }

    fun setSocialStep(user: UserProfile, instagramDone: Boolean, youtubeDone: Boolean) {
        val e = emailNorm(user.email)
        val code = user.userCode.trim().lowercase(Locale.US)
        val bothDone = instagramDone && youtubeDone
        gatePrefs.edit().apply {
            if (user.id > 0) {
                putBoolean("social_ig_${user.id}", instagramDone)
                putBoolean("social_yt_${user.id}", youtubeDone)
                if (bothDone) putBoolean(gateDoneKeyForId(user.id), true)
            }
            if (e.isNotEmpty()) {
                putBoolean("social_ig_email_$e", instagramDone)
                putBoolean("social_yt_email_$e", youtubeDone)
                if (bothDone) putBoolean(gateDoneKeyForEmail(e), true)
            }
            if (code.isNotEmpty()) {
                putBoolean("social_ig_code_$code", instagramDone)
                putBoolean("social_yt_code_$code", youtubeDone)
                if (bothDone) putBoolean("social_gate_done_code_$code", true)
            }
        }.commit()
    }

    fun markSocialGateDone(user: UserProfile) {
        setSocialStep(user, instagramDone = true, youtubeDone = true)
    }
}
