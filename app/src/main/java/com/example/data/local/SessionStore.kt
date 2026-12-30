package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.api.ApiConfig
import com.example.data.api.UserProfile
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.magicLockDataStore: DataStore<Preferences> by preferencesDataStore(name = "magic_lock_session_v2")

data class StoredSession(
    val token: String? = null,
    val expiresAt: String? = null,
    val user: UserProfile? = null,
    val baseUrl: String = ApiConfig.BASE_URL,
    val avatarUri: String? = null,
    val lastGpsTime: String? = null,
    val lastGpsCoords: String? = null,
    val lastGpsCity: String? = null,
    val lastGpsState: String? = null,
    val lastGpsLat: Double? = null,
    val lastGpsLng: Double? = null
)

class SessionStore(private val context: Context) {
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val userAdapter = moshi.adapter(UserProfile::class.java)

    private object Keys {
        val TOKEN = stringPreferencesKey("auth_token")
        val EXPIRES_AT = stringPreferencesKey("auth_expires_at")
        val USER_JSON = stringPreferencesKey("user_profile_json")
        val AVATAR_URI = stringPreferencesKey("profile_avatar_uri")
        val LAST_GPS_TIME = stringPreferencesKey("last_gps_time")
        val LAST_GPS_COORDS = stringPreferencesKey("last_gps_coords")
        val LAST_GPS_CITY = stringPreferencesKey("last_gps_city")
        val LAST_GPS_STATE = stringPreferencesKey("last_gps_state")
        val LAST_GPS_LAT = doublePreferencesKey("last_gps_lat")
        val LAST_GPS_LNG = doublePreferencesKey("last_gps_lng")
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
            baseUrl = ApiConfig.BASE_URL,
            avatarUri = prefs[Keys.AVATAR_URI],
            lastGpsTime = prefs[Keys.LAST_GPS_TIME],
            lastGpsCoords = prefs[Keys.LAST_GPS_COORDS],
            lastGpsCity = prefs[Keys.LAST_GPS_CITY],
            lastGpsState = prefs[Keys.LAST_GPS_STATE],
            lastGpsLat = prefs[Keys.LAST_GPS_LAT],
            lastGpsLng = prefs[Keys.LAST_GPS_LNG]
        )
    }

    suspend fun saveSession(token: String, expiresAt: String, user: UserProfile) {
        context.magicLockDataStore.edit { prefs ->
            prefs[Keys.TOKEN] = token
            prefs[Keys.EXPIRES_AT] = expiresAt
            prefs[Keys.USER_JSON] = userAdapter.toJson(user)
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

    suspend fun setAvatarUri(uri: String?) {
        context.magicLockDataStore.edit {
            if (uri == null) it.remove(Keys.AVATAR_URI) else it[Keys.AVATAR_URI] = uri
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
