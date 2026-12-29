package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.api.ApiConfig
import com.example.data.api.UserProfile
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.magicLockDataStore: DataStore<Preferences> by preferencesDataStore(name = "magic_lock_prefs")

data class StoredSession(
    val token: String? = null,
    val expiresAt: String? = null,
    val user: UserProfile? = null,
    val demoMode: Boolean = true,
    val baseUrl: String = ApiConfig.DEFAULT_BASE_URL,
    val avatarUri: String? = null,
    val showSalesGraphTile: Boolean = true,
    val showOrdersTile: Boolean = true,
    val showTopProductTile: Boolean = true,
    val showPendingTile: Boolean = true,
    val lastGpsTime: String? = null,
    val lastGpsCoords: String? = null
)

class SessionStore(private val context: Context) {
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val userAdapter = moshi.adapter(UserProfile::class.java)

    private object Keys {
        val TOKEN = stringPreferencesKey("auth_token")
        val EXPIRES_AT = stringPreferencesKey("auth_expires_at")
        val USER_JSON = stringPreferencesKey("user_profile_json")
        val DEMO_MODE = booleanPreferencesKey("demo_mode_enabled")
        val BASE_URL = stringPreferencesKey("api_base_url")
        val AVATAR_URI = stringPreferencesKey("profile_avatar_uri")
        val SHOW_GRAPH = booleanPreferencesKey("widget_show_graph")
        val SHOW_ORDERS = booleanPreferencesKey("widget_show_orders")
        val SHOW_TOP_PRODUCT = booleanPreferencesKey("widget_show_top_product")
        val SHOW_PENDING = booleanPreferencesKey("widget_show_pending")
        val LAST_GPS_TIME = stringPreferencesKey("last_gps_time")
        val LAST_GPS_COORDS = stringPreferencesKey("last_gps_coords")
        val ONBOARD_USER_ID = intPreferencesKey("last_onboard_uid")
    }

    private fun igKey(userId: Int) = booleanPreferencesKey("social_ig_done_$userId")
    private fun ytKey(userId: Int) = booleanPreferencesKey("social_yt_done_$userId")

    val sessionFlow: Flow<StoredSession> = context.magicLockDataStore.data.map { prefs ->
        val user = prefs[Keys.USER_JSON]?.let {
            runCatching { userAdapter.fromJson(it) }.getOrNull()
        }
        StoredSession(
            token = prefs[Keys.TOKEN],
            expiresAt = prefs[Keys.EXPIRES_AT],
            user = user,
            demoMode = prefs[Keys.DEMO_MODE] ?: true,
            baseUrl = prefs[Keys.BASE_URL] ?: ApiConfig.DEFAULT_BASE_URL,
            avatarUri = prefs[Keys.AVATAR_URI],
            showSalesGraphTile = prefs[Keys.SHOW_GRAPH] ?: true,
            showOrdersTile = prefs[Keys.SHOW_ORDERS] ?: true,
            showTopProductTile = prefs[Keys.SHOW_TOP_PRODUCT] ?: true,
            showPendingTile = prefs[Keys.SHOW_PENDING] ?: true,
            lastGpsTime = prefs[Keys.LAST_GPS_TIME],
            lastGpsCoords = prefs[Keys.LAST_GPS_COORDS]
        )
    }

    suspend fun saveSession(token: String, expiresAt: String, user: UserProfile) {
        context.magicLockDataStore.edit { prefs ->
            prefs[Keys.TOKEN] = token
            prefs[Keys.EXPIRES_AT] = expiresAt
            prefs[Keys.USER_JSON] = userAdapter.toJson(user)
            prefs[Keys.ONBOARD_USER_ID] = user.id
        }
    }

    suspend fun updateUser(user: UserProfile) {
        context.magicLockDataStore.edit { prefs ->
            prefs[Keys.USER_JSON] = userAdapter.toJson(user)
        }
    }

    suspend fun clearSession() {
        context.magicLockDataStore.edit { prefs ->
            prefs.remove(Keys.TOKEN)
            prefs.remove(Keys.EXPIRES_AT)
            prefs.remove(Keys.USER_JSON)
        }
    }

    suspend fun setDemoMode(enabled: Boolean) {
        context.magicLockDataStore.edit { it[Keys.DEMO_MODE] = enabled }
    }

    suspend fun setBaseUrl(url: String) {
        context.magicLockDataStore.edit { it[Keys.BASE_URL] = ApiConfig.normalizeBaseUrl(url) }
    }

    suspend fun setAvatarUri(uri: String?) {
        context.magicLockDataStore.edit {
            if (uri == null) it.remove(Keys.AVATAR_URI) else it[Keys.AVATAR_URI] = uri
        }
    }

    suspend fun updateWidgets(graph: Boolean, orders: Boolean, topProduct: Boolean, pending: Boolean) {
        context.magicLockDataStore.edit { prefs ->
            prefs[Keys.SHOW_GRAPH] = graph
            prefs[Keys.SHOW_ORDERS] = orders
            prefs[Keys.SHOW_TOP_PRODUCT] = topProduct
            prefs[Keys.SHOW_PENDING] = pending
        }
    }

    suspend fun saveLastGps(timeLabel: String, coordsLabel: String) {
        context.magicLockDataStore.edit { prefs ->
            prefs[Keys.LAST_GPS_TIME] = timeLabel
            prefs[Keys.LAST_GPS_COORDS] = coordsLabel
        }
    }

    suspend fun getSocialGateState(userId: Int): Pair<Boolean, Boolean> {
        val prefs = context.magicLockDataStore.data.first()
        return (prefs[igKey(userId)] ?: false) to (prefs[ytKey(userId)] ?: false)
    }

    suspend fun setSocialStep(userId: Int, instagramDone: Boolean, youtubeDone: Boolean) {
        context.magicLockDataStore.edit { prefs ->
            prefs[igKey(userId)] = instagramDone
            prefs[ytKey(userId)] = youtubeDone
        }
    }
}
