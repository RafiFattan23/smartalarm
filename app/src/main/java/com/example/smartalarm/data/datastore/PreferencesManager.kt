package com.example.smartalarm.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class PreferencesManager(private val context: Context) {

    companion object {
        val SHAKE_SENSITIVITY = intPreferencesKey("shake_sensitivity")
        val GRADUAL_MODE_DURATION = intPreferencesKey("gradual_mode_duration")
        val DEFAULT_RINGTONE = stringPreferencesKey("default_ringtone")
        val VIBRATE_DEFAULT = booleanPreferencesKey("vibrate_default")
        val SNOOZE_DURATION = intPreferencesKey("snooze_duration")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val shakeSensitivity: Flow<Int> = context.dataStore.data
        .map { it[SHAKE_SENSITIVITY] ?: 3 }

    val gradualModeDuration: Flow<Int> = context.dataStore.data
        .map { it[GRADUAL_MODE_DURATION] ?: 300 } // 5 minutes in seconds

    val defaultRingtone: Flow<String> = context.dataStore.data
        .map { it[DEFAULT_RINGTONE] ?: "" }

    val vibrateDefault: Flow<Boolean> = context.dataStore.data
        .map { it[VIBRATE_DEFAULT] ?: true }

    val snoozeDuration: Flow<Int> = context.dataStore.data
        .map { it[SNOOZE_DURATION] ?: 5 }

    val themeMode: Flow<String> = context.dataStore.data
        .map { it[THEME_MODE] ?: "system" }

    suspend fun updateShakeSensitivity(value: Int) {
        context.dataStore.edit { it[SHAKE_SENSITIVITY] = value }
    }

    suspend fun updateGradualModeDuration(value: Int) {
        context.dataStore.edit { it[GRADUAL_MODE_DURATION] = value }
    }

    suspend fun updateDefaultRingtone(uri: String) {
        context.dataStore.edit { it[DEFAULT_RINGTONE] = uri }
    }

    suspend fun updateVibrateDefault(value: Boolean) {
        context.dataStore.edit { it[VIBRATE_DEFAULT] = value }
    }

    suspend fun updateSnoozeDuration(value: Int) {
        context.dataStore.edit { it[SNOOZE_DURATION] = value }
    }

    suspend fun updateThemeMode(mode: String) {
        context.dataStore.edit { it[THEME_MODE] = mode }
    }
}