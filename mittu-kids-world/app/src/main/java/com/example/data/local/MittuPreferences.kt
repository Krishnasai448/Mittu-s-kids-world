package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.model.AppLanguage
import com.example.core.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.mittuDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "mittu_preferences"
)

class MittuPreferences(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val CHILD_NICKNAME = stringPreferencesKey("child_nickname")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val VOICE_ENABLED = booleanPreferencesKey("voice_enabled")
        val SFX_ENABLED = booleanPreferencesKey("sfx_enabled")
        val QUIET_MODE = booleanPreferencesKey("quiet_mode")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val VOICE_VOLUME = floatPreferencesKey("voice_volume")
        val SFX_VOLUME = floatPreferencesKey("sfx_volume")
        val MAX_PARENT_VOLUME = floatPreferencesKey("max_parent_volume")
        val PARENT_PIN_HASH = stringPreferencesKey("parent_pin_hash")
        val DAILY_LIMIT_MINUTES = intPreferencesKey("daily_limit_minutes")
        val BEDTIME_ENABLED = booleanPreferencesKey("bedtime_enabled")
        val BEDTIME_START_HOUR = intPreferencesKey("bedtime_start_hour")
        val BEDTIME_END_HOUR = intPreferencesKey("bedtime_end_hour")
        val CHILD_MODE_ENABLED = booleanPreferencesKey("child_mode_enabled")
        val SPENT_STARS = intPreferencesKey("spent_stars")
    }

    val settingsFlow: Flow<UserSettings> = context.mittuDataStore.data.map { prefs ->
        UserSettings(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: AppLanguage.ENGLISH.code),
            onboardingDone = prefs[Keys.ONBOARDING_DONE] ?: false,
            childNickname = prefs[Keys.CHILD_NICKNAME] ?: "",
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            voiceEnabled = prefs[Keys.VOICE_ENABLED] ?: true,
            sfxEnabled = prefs[Keys.SFX_ENABLED] ?: true,
            quietMode = prefs[Keys.QUIET_MODE] ?: false,
            musicVolume = prefs[Keys.MUSIC_VOLUME] ?: 0.55f,
            voiceVolume = prefs[Keys.VOICE_VOLUME] ?: 0.90f,
            sfxVolume = prefs[Keys.SFX_VOLUME] ?: 0.75f,
            maxParentVolume = prefs[Keys.MAX_PARENT_VOLUME] ?: 0.85f,
            parentPinHash = prefs[Keys.PARENT_PIN_HASH] ?: "",
            dailyLimitMinutes = prefs[Keys.DAILY_LIMIT_MINUTES] ?: 45,
            bedtimeEnabled = prefs[Keys.BEDTIME_ENABLED] ?: false,
            bedtimeStartHour = prefs[Keys.BEDTIME_START_HOUR] ?: 21,
            bedtimeEndHour = prefs[Keys.BEDTIME_END_HOUR] ?: 6,
            childModeEnabled = prefs[Keys.CHILD_MODE_ENABLED] ?: false,
            spentStars = prefs[Keys.SPENT_STARS] ?: 0
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.mittuDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.mittuDataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun setChildNickname(name: String) {
        context.mittuDataStore.edit { it[Keys.CHILD_NICKNAME] = name.take(18).trim() }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.mittuDataStore.edit { it[Keys.MUSIC_ENABLED] = enabled }
    }

    suspend fun setVoiceEnabled(enabled: Boolean) {
        context.mittuDataStore.edit { it[Keys.VOICE_ENABLED] = enabled }
    }

    suspend fun setSfxEnabled(enabled: Boolean) {
        context.mittuDataStore.edit { it[Keys.SFX_ENABLED] = enabled }
    }

    suspend fun setQuietMode(enabled: Boolean) {
        context.mittuDataStore.edit { it[Keys.QUIET_MODE] = enabled }
    }

    suspend fun setMusicVolume(vol: Float) {
        context.mittuDataStore.edit { it[Keys.MUSIC_VOLUME] = vol.coerceIn(0f, 1f) }
    }

    suspend fun setVoiceVolume(vol: Float) {
        context.mittuDataStore.edit { it[Keys.VOICE_VOLUME] = vol.coerceIn(0f, 1f) }
    }

    suspend fun setSfxVolume(vol: Float) {
        context.mittuDataStore.edit { it[Keys.SFX_VOLUME] = vol.coerceIn(0f, 1f) }
    }

    suspend fun setMaxParentVolume(vol: Float) {
        context.mittuDataStore.edit { it[Keys.MAX_PARENT_VOLUME] = vol.coerceIn(0.2f, 1f) }
    }

    suspend fun setParentPinHash(hash: String) {
        context.mittuDataStore.edit { it[Keys.PARENT_PIN_HASH] = hash }
    }

    suspend fun setDailyLimitMinutes(minutes: Int) {
        context.mittuDataStore.edit { it[Keys.DAILY_LIMIT_MINUTES] = minutes }
    }

    suspend fun setBedtime(enabled: Boolean, startHour: Int, endHour: Int) {
        context.mittuDataStore.edit {
            it[Keys.BEDTIME_ENABLED] = enabled
            it[Keys.BEDTIME_START_HOUR] = startHour.coerceIn(0, 23)
            it[Keys.BEDTIME_END_HOUR] = endHour.coerceIn(0, 23)
        }
    }

    suspend fun setChildModeEnabled(enabled: Boolean) {
        context.mittuDataStore.edit { it[Keys.CHILD_MODE_ENABLED] = enabled }
    }

    suspend fun addSpentStars(delta: Int) {
        context.mittuDataStore.edit { prefs ->
            val current = prefs[Keys.SPENT_STARS] ?: 0
            prefs[Keys.SPENT_STARS] = (current + delta).coerceAtLeast(0)
        }
    }

    suspend fun resetSpentStars() {
        context.mittuDataStore.edit { it[Keys.SPENT_STARS] = 0 }
    }
}
