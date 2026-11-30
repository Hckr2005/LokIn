package com.lokin.app.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.notifDataStore by preferencesDataStore("notification_prefs")

data class NotifSettings(
    val waterEnabled: Boolean = false,
    val waterHour: Int = 8,
    val waterMinute: Int = 0,
    val exerciseEnabled: Boolean = false,
    val exerciseHour: Int = 17,
    val exerciseMinute: Int = 0,
    val sleepEnabled: Boolean = false,
    val sleepHour: Int = 22,
    val sleepMinute: Int = 0
)

@Singleton
class NotificationPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val store = context.notifDataStore

    private object Keys {
        val WATER_ENABLED    = booleanPreferencesKey("water_enabled")
        val WATER_HOUR       = intPreferencesKey("water_hour")
        val WATER_MINUTE     = intPreferencesKey("water_minute")
        val EXERCISE_ENABLED = booleanPreferencesKey("exercise_enabled")
        val EXERCISE_HOUR    = intPreferencesKey("exercise_hour")
        val EXERCISE_MINUTE  = intPreferencesKey("exercise_minute")
        val SLEEP_ENABLED    = booleanPreferencesKey("sleep_enabled")
        val SLEEP_HOUR       = intPreferencesKey("sleep_hour")
        val SLEEP_MINUTE     = intPreferencesKey("sleep_minute")
    }

    val settings: Flow<NotifSettings> = store.data.map { p ->
        NotifSettings(
            waterEnabled    = p[Keys.WATER_ENABLED] ?: false,
            waterHour       = p[Keys.WATER_HOUR] ?: 8,
            waterMinute     = p[Keys.WATER_MINUTE] ?: 0,
            exerciseEnabled = p[Keys.EXERCISE_ENABLED] ?: false,
            exerciseHour    = p[Keys.EXERCISE_HOUR] ?: 17,
            exerciseMinute  = p[Keys.EXERCISE_MINUTE] ?: 0,
            sleepEnabled    = p[Keys.SLEEP_ENABLED] ?: false,
            sleepHour       = p[Keys.SLEEP_HOUR] ?: 22,
            sleepMinute     = p[Keys.SLEEP_MINUTE] ?: 0
        )
    }

    suspend fun save(s: NotifSettings) {
        store.edit { p ->
            p[Keys.WATER_ENABLED]    = s.waterEnabled
            p[Keys.WATER_HOUR]       = s.waterHour
            p[Keys.WATER_MINUTE]     = s.waterMinute
            p[Keys.EXERCISE_ENABLED] = s.exerciseEnabled
            p[Keys.EXERCISE_HOUR]    = s.exerciseHour
            p[Keys.EXERCISE_MINUTE]  = s.exerciseMinute
            p[Keys.SLEEP_ENABLED]    = s.sleepEnabled
            p[Keys.SLEEP_HOUR]       = s.sleepHour
            p[Keys.SLEEP_MINUTE]     = s.sleepMinute
        }
    }
}