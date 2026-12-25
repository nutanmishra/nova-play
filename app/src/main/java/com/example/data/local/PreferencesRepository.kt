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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.novaDataStore: DataStore<Preferences> by preferencesDataStore(name = "novaplay_prefs")

data class PlayerPreferences(
    val darkTheme: Boolean = true,
    val nightModeEnabled: Boolean = false,
    val nightModeWarmth: Float = 0.35f,
    val subtitleSizeSp: Float = 18f,
    val subtitleBottomOffsetDp: Float = 42f,
    val subtitleBgOpacity: Float = 0.55f,
    val defaultPlaybackSpeed: Float = 1.0f,
    val hwAccelerationEnabled: Boolean = true,
    val eqEnabled: Boolean = true,
    val eqPresetName: String = "Cinema",
    val eqBands: List<Int> = listOf(300, 150, 0, 200, 400),
    val bassBoostStrength: Int = 380,
    val virtualizerStrength: Int = 260,
    val loudnessGainMb: Int = 0,
    val autoResumeEnabled: Boolean = true,
    val gestureHintsEnabled: Boolean = true,
    val avSyncOffsetMs: Int = 0,
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val NIGHT_MODE = booleanPreferencesKey("night_mode")
        val NIGHT_WARMTH = floatPreferencesKey("night_warmth")
        val SUBTITLE_SIZE = floatPreferencesKey("subtitle_size_sp")
        val SUBTITLE_OFFSET = floatPreferencesKey("subtitle_bottom_offset")
        val SUBTITLE_BG_OPACITY = floatPreferencesKey("subtitle_bg_opacity")
        val PLAYBACK_SPEED = floatPreferencesKey("default_playback_speed")
        val HW_ACCEL = booleanPreferencesKey("hw_acceleration")
        val EQ_ENABLED = booleanPreferencesKey("eq_enabled")
        val EQ_PRESET = stringPreferencesKey("eq_preset")
        val EQ_BANDS = stringPreferencesKey("eq_bands")
        val BASS_BOOST = intPreferencesKey("bass_boost")
        val VIRTUALIZER = intPreferencesKey("virtualizer")
        val LOUDNESS = intPreferencesKey("loudness_gain")
        val AUTO_RESUME = booleanPreferencesKey("auto_resume")
        val GESTURE_HINTS = booleanPreferencesKey("gesture_hints")
        val AV_SYNC = intPreferencesKey("av_sync_offset_ms")
    }

    val preferencesFlow: Flow<PlayerPreferences> = context.novaDataStore.data.map { p ->
        val rawBands = p[Keys.EQ_BANDS]
        val parsedBands = rawBands
            ?.split(",")
            ?.mapNotNull { it.trim().toIntOrNull() }
            ?.takeIf { it.size == 5 }
            ?: listOf(300, 150, 0, 200, 400)

        PlayerPreferences(
            darkTheme = p[Keys.DARK_THEME] ?: true,
            nightModeEnabled = p[Keys.NIGHT_MODE] ?: false,
            nightModeWarmth = p[Keys.NIGHT_WARMTH] ?: 0.35f,
            subtitleSizeSp = p[Keys.SUBTITLE_SIZE] ?: 18f,
            subtitleBottomOffsetDp = p[Keys.SUBTITLE_OFFSET] ?: 42f,
            subtitleBgOpacity = p[Keys.SUBTITLE_BG_OPACITY] ?: 0.55f,
            defaultPlaybackSpeed = p[Keys.PLAYBACK_SPEED] ?: 1.0f,
            hwAccelerationEnabled = p[Keys.HW_ACCEL] ?: true,
            eqEnabled = p[Keys.EQ_ENABLED] ?: true,
            eqPresetName = p[Keys.EQ_PRESET] ?: "Cinema",
            eqBands = parsedBands,
            bassBoostStrength = p[Keys.BASS_BOOST] ?: 380,
            virtualizerStrength = p[Keys.VIRTUALIZER] ?: 260,
            loudnessGainMb = p[Keys.LOUDNESS] ?: 0,
            autoResumeEnabled = p[Keys.AUTO_RESUME] ?: true,
            gestureHintsEnabled = p[Keys.GESTURE_HINTS] ?: true,
            avSyncOffsetMs = p[Keys.AV_SYNC] ?: 0,
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.novaDataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setNightMode(enabled: Boolean) {
        context.novaDataStore.edit { it[Keys.NIGHT_MODE] = enabled }
    }

    suspend fun setNightModeWarmth(warmth: Float) {
        context.novaDataStore.edit { it[Keys.NIGHT_WARMTH] = warmth.coerceIn(0f, 0.75f) }
    }

    suspend fun setSubtitleStyle(sizeSp: Float, offsetDp: Float, bgOpacity: Float) {
        context.novaDataStore.edit {
            it[Keys.SUBTITLE_SIZE] = sizeSp.coerceIn(12f, 34f)
            it[Keys.SUBTITLE_OFFSET] = offsetDp.coerceIn(12f, 220f)
            it[Keys.SUBTITLE_BG_OPACITY] = bgOpacity.coerceIn(0f, 0.9f)
        }
    }

    suspend fun setDefaultSpeed(speed: Float) {
        context.novaDataStore.edit { it[Keys.PLAYBACK_SPEED] = speed.coerceIn(0.25f, 3.0f) }
    }

    suspend fun setHwAcceleration(enabled: Boolean) {
        context.novaDataStore.edit { it[Keys.HW_ACCEL] = enabled }
    }

    suspend fun setAutoResume(enabled: Boolean) {
        context.novaDataStore.edit { it[Keys.AUTO_RESUME] = enabled }
    }

    suspend fun setGestureHints(enabled: Boolean) {
        context.novaDataStore.edit { it[Keys.GESTURE_HINTS] = enabled }
    }

    suspend fun setAvSyncOffset(offsetMs: Int) {
        context.novaDataStore.edit { it[Keys.AV_SYNC] = offsetMs.coerceIn(-500, 500) }
    }

    suspend fun saveAudioSettings(
        enabled: Boolean,
        presetName: String,
        bands: List<Int>,
        bassBoost: Int,
        virtualizer: Int,
        loudnessGainMb: Int,
    ) {
        context.novaDataStore.edit {
            it[Keys.EQ_ENABLED] = enabled
            it[Keys.EQ_PRESET] = presetName
            it[Keys.EQ_BANDS] = bands.joinToString(",")
            it[Keys.BASS_BOOST] = bassBoost.coerceIn(0, 1000)
            it[Keys.VIRTUALIZER] = virtualizer.coerceIn(0, 1000)
            it[Keys.LOUDNESS] = loudnessGainMb.coerceIn(0, 1200)
        }
    }
}
