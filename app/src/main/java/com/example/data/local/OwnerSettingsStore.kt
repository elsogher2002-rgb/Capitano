package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "pitch_boss_settings")

data class OwnerSettingsState(
    val soundVolume: Float = 0.8f,
    val defaultMatchSpeed: Int = 1,
    val pendingSponsorGrants: Int = 0
)

class OwnerSettingsStore(private val context: Context) {

    private val KEY_SOUND_VOL = floatPreferencesKey("sound_volume")
    private val KEY_DEFAULT_SPEED = intPreferencesKey("default_match_speed")
    private val KEY_PENDING_GRANTS = intPreferencesKey("pending_sponsor_grants")

    val state: Flow<OwnerSettingsState> = context.settingsDataStore.data.map { prefs ->
        OwnerSettingsState(
            soundVolume = prefs[KEY_SOUND_VOL] ?: 0.8f,
            defaultMatchSpeed = prefs[KEY_DEFAULT_SPEED] ?: 1,
            pendingSponsorGrants = prefs[KEY_PENDING_GRANTS] ?: 0
        )
    }

    suspend fun setSoundVolume(vol: Float) {
        context.settingsDataStore.edit { prefs ->
            prefs[KEY_SOUND_VOL] = vol.coerceIn(0f, 1f)
        }
    }

    suspend fun setDefaultMatchSpeed(speed: Int) {
        context.settingsDataStore.edit { prefs ->
            prefs[KEY_DEFAULT_SPEED] = speed.coerceIn(1, 4)
        }
    }

    suspend fun incrementPendingSponsorGrants() {
        context.settingsDataStore.edit { prefs ->
            val current = prefs[KEY_PENDING_GRANTS] ?: 0
            prefs[KEY_PENDING_GRANTS] = (current + 1).coerceAtMost(20)
        }
    }

    suspend fun clearPendingSponsorGrants() {
        context.settingsDataStore.edit { prefs ->
            prefs[KEY_PENDING_GRANTS] = 0
        }
    }
}
