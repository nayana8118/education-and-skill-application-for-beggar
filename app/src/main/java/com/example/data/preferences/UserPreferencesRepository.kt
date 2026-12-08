package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sakshamDataStore: DataStore<Preferences> by preferencesDataStore(name = "saksham_prefs")

data class AppPreferencesState(
    val activeUserId: String? = null,
    val language: AppLanguage = AppLanguage.GUJARATI,
    val fontScale: Float = 1.0f,
    val highContrast: Boolean = false,
    val lowBandwidthMode: Boolean = false,
    val offlineModeEnabled: Boolean = false,
    val notifyLessons: Boolean = true,
    val notifySchedules: Boolean = true,
    val notifyGuardianReports: Boolean = true,
    val notifyVolunteerUpdates: Boolean = true
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val ACTIVE_USER_ID = stringPreferencesKey("active_user_id")
        val LANGUAGE = stringPreferencesKey("language_code")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val LOW_BANDWIDTH = booleanPreferencesKey("low_bandwidth")
        val OFFLINE_MODE = booleanPreferencesKey("offline_mode")
        val NOTIFY_LESSONS = booleanPreferencesKey("notify_lessons")
        val NOTIFY_SCHEDULES = booleanPreferencesKey("notify_schedules")
        val NOTIFY_GUARDIAN = booleanPreferencesKey("notify_guardian")
        val NOTIFY_VOLUNTEER = booleanPreferencesKey("notify_volunteer")
    }

    val preferencesFlow: Flow<AppPreferencesState> = context.sakshamDataStore.data.map { prefs ->
        AppPreferencesState(
            activeUserId = prefs[Keys.ACTIVE_USER_ID],
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: "gu"),
            fontScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
            highContrast = prefs[Keys.HIGH_CONTRAST] ?: false,
            lowBandwidthMode = prefs[Keys.LOW_BANDWIDTH] ?: false,
            offlineModeEnabled = prefs[Keys.OFFLINE_MODE] ?: false,
            notifyLessons = prefs[Keys.NOTIFY_LESSONS] ?: true,
            notifySchedules = prefs[Keys.NOTIFY_SCHEDULES] ?: true,
            notifyGuardianReports = prefs[Keys.NOTIFY_GUARDIAN] ?: true,
            notifyVolunteerUpdates = prefs[Keys.NOTIFY_VOLUNTEER] ?: true
        )
    }

    suspend fun setActiveUser(userId: String?) {
        context.sakshamDataStore.edit { prefs ->
            if (userId == null) prefs.remove(Keys.ACTIVE_USER_ID)
            else prefs[Keys.ACTIVE_USER_ID] = userId
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.sakshamDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setFontScale(scale: Float) {
        context.sakshamDataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.95f, 1.4f) }
    }

    suspend fun setHighContrast(enabled: Boolean) {
        context.sakshamDataStore.edit { it[Keys.HIGH_CONTRAST] = enabled }
    }

    suspend fun setLowBandwidthMode(enabled: Boolean) {
        context.sakshamDataStore.edit { it[Keys.LOW_BANDWIDTH] = enabled }
    }

    suspend fun setOfflineModeEnabled(enabled: Boolean) {
        context.sakshamDataStore.edit { it[Keys.OFFLINE_MODE] = enabled }
    }

    suspend fun updateNotificationPrefs(
        lessons: Boolean,
        schedules: Boolean,
        guardian: Boolean,
        volunteer: Boolean
    ) {
        context.sakshamDataStore.edit { prefs ->
            prefs[Keys.NOTIFY_LESSONS] = lessons
            prefs[Keys.NOTIFY_SCHEDULES] = schedules
            prefs[Keys.NOTIFY_GUARDIAN] = guardian
            prefs[Keys.NOTIFY_VOLUNTEER] = volunteer
        }
    }
}
