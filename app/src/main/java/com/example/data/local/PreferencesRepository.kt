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
import java.security.MessageDigest

private val Context.novaDataStore: DataStore<Preferences> by preferencesDataStore(name = "novaplay_prefs")

data class PlayerPreferences(
    val darkTheme: Boolean = true,
    val appThemeKey: String = "oled_blue",
    val appLanguage: String = "English",
    val listViewMode: String = "LIST", // LIST or GRID
    val listSortBy: String = "DATE", // DATE, NAME, SIZE, DURATION
    val showFileExtensions: Boolean = false,
    val nightModeEnabled: Boolean = false,
    val nightModeWarmth: Float = 0.35f,
    val subtitleSizeSp: Float = 18f,
    val subtitleBottomOffsetDp: Float = 42f,
    val subtitleBgOpacity: Float = 0.55f,
    val defaultPlaybackSpeed: Float = 1.0f,
    val hwAccelerationEnabled: Boolean = true,
    val decoderMode: String = "HW+", // HW+, HW, SW
    val frameDropEnabled: Boolean = true,
    val doubleTapSeekSec: Int = 10,
    val keepScreenOn: Boolean = true,
    val rememberBrightness: Boolean = true,
    val eqEnabled: Boolean = true,
    val eqPresetName: String = "Cinema",
    val eqBands: List<Int> = listOf(300, 150, 0, 200, 400),
    val bassBoostStrength: Int = 380,
    val virtualizerStrength: Int = 260,
    val loudnessGainMb: Int = 0,
    val autoResumeEnabled: Boolean = true,
    val gestureHintsEnabled: Boolean = true,
    val avSyncOffsetMs: Int = 0,
    val privatePinHash: String = "",
    val popupWidthFraction: Float = 0.94f,
    val popupOpacity: Float = 0.96f,
    val popupAutoPip: Boolean = true,
    val debugHudEnabled: Boolean = false,
    val crashDiagnosticsEnabled: Boolean = true,
    val makeVideosDefault: Boolean = false,
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val APP_THEME_KEY = stringPreferencesKey("app_theme_key")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val LIST_VIEW_MODE = stringPreferencesKey("list_view_mode")
        val LIST_SORT_BY = stringPreferencesKey("list_sort_by")
        val SHOW_EXTENSIONS = booleanPreferencesKey("show_file_extensions")
        val NIGHT_MODE = booleanPreferencesKey("night_mode")
        val NIGHT_WARMTH = floatPreferencesKey("night_warmth")
        val SUBTITLE_SIZE = floatPreferencesKey("subtitle_size_sp")
        val SUBTITLE_OFFSET = floatPreferencesKey("subtitle_bottom_offset")
        val SUBTITLE_BG_OPACITY = floatPreferencesKey("subtitle_bg_opacity")
        val PLAYBACK_SPEED = floatPreferencesKey("default_playback_speed")
        val HW_ACCEL = booleanPreferencesKey("hw_acceleration")
        val DECODER_MODE = stringPreferencesKey("decoder_mode")
        val FRAME_DROP = booleanPreferencesKey("frame_drop_enabled")
        val DOUBLE_TAP_SEEK = intPreferencesKey("double_tap_seek_sec")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val REMEMBER_BRIGHTNESS = booleanPreferencesKey("remember_brightness")
        val EQ_ENABLED = booleanPreferencesKey("eq_enabled")
        val EQ_PRESET = stringPreferencesKey("eq_preset")
        val EQ_BANDS = stringPreferencesKey("eq_bands")
        val BASS_BOOST = intPreferencesKey("bass_boost")
        val VIRTUALIZER = intPreferencesKey("virtualizer")
        val LOUDNESS = intPreferencesKey("loudness_gain")
        val AUTO_RESUME = booleanPreferencesKey("auto_resume")
        val GESTURE_HINTS = booleanPreferencesKey("gesture_hints")
        val AV_SYNC = intPreferencesKey("av_sync_offset_ms")
        val PRIVATE_PIN_HASH = stringPreferencesKey("private_pin_hash")
        val POPUP_WIDTH = floatPreferencesKey("popup_width_fraction")
        val POPUP_OPACITY = floatPreferencesKey("popup_opacity")
        val POPUP_AUTO_PIP = booleanPreferencesKey("popup_auto_pip")
        val DEBUG_HUD = booleanPreferencesKey("debug_hud_enabled")
        val CRASH_DIAG = booleanPreferencesKey("crash_diagnostics_enabled")
        val MAKE_VIDEOS_DEFAULT = booleanPreferencesKey("make_videos_default")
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
            appThemeKey = p[Keys.APP_THEME_KEY] ?: "oled_blue",
            appLanguage = p[Keys.APP_LANGUAGE] ?: "English",
            listViewMode = p[Keys.LIST_VIEW_MODE] ?: "LIST",
            listSortBy = p[Keys.LIST_SORT_BY] ?: "DATE",
            showFileExtensions = p[Keys.SHOW_EXTENSIONS] ?: false,
            nightModeEnabled = p[Keys.NIGHT_MODE] ?: false,
            nightModeWarmth = p[Keys.NIGHT_WARMTH] ?: 0.35f,
            subtitleSizeSp = p[Keys.SUBTITLE_SIZE] ?: 18f,
            subtitleBottomOffsetDp = p[Keys.SUBTITLE_OFFSET] ?: 42f,
            subtitleBgOpacity = p[Keys.SUBTITLE_BG_OPACITY] ?: 0.55f,
            defaultPlaybackSpeed = p[Keys.PLAYBACK_SPEED] ?: 1.0f,
            hwAccelerationEnabled = p[Keys.HW_ACCEL] ?: true,
            decoderMode = p[Keys.DECODER_MODE] ?: "HW+",
            frameDropEnabled = p[Keys.FRAME_DROP] ?: true,
            doubleTapSeekSec = p[Keys.DOUBLE_TAP_SEEK] ?: 10,
            keepScreenOn = p[Keys.KEEP_SCREEN_ON] ?: true,
            rememberBrightness = p[Keys.REMEMBER_BRIGHTNESS] ?: true,
            eqEnabled = p[Keys.EQ_ENABLED] ?: true,
            eqPresetName = p[Keys.EQ_PRESET] ?: "Cinema",
            eqBands = parsedBands,
            bassBoostStrength = p[Keys.BASS_BOOST] ?: 380,
            virtualizerStrength = p[Keys.VIRTUALIZER] ?: 260,
            loudnessGainMb = p[Keys.LOUDNESS] ?: 0,
            autoResumeEnabled = p[Keys.AUTO_RESUME] ?: true,
            gestureHintsEnabled = p[Keys.GESTURE_HINTS] ?: true,
            avSyncOffsetMs = p[Keys.AV_SYNC] ?: 0,
            privatePinHash = p[Keys.PRIVATE_PIN_HASH].orEmpty(),
            popupWidthFraction = p[Keys.POPUP_WIDTH] ?: 0.94f,
            popupOpacity = p[Keys.POPUP_OPACITY] ?: 0.96f,
            popupAutoPip = p[Keys.POPUP_AUTO_PIP] ?: true,
            debugHudEnabled = p[Keys.DEBUG_HUD] ?: false,
            crashDiagnosticsEnabled = p[Keys.CRASH_DIAG] ?: true,
            makeVideosDefault = p[Keys.MAKE_VIDEOS_DEFAULT] ?: false,
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.novaDataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setAppThemeKey(key: String) {
        context.novaDataStore.edit {
            it[Keys.APP_THEME_KEY] = key
            it[Keys.DARK_THEME] = key != "light"
        }
    }

    suspend fun setAppLanguage(lang: String) {
        context.novaDataStore.edit { it[Keys.APP_LANGUAGE] = lang }
    }

    suspend fun setListViewMode(mode: String) {
        context.novaDataStore.edit { it[Keys.LIST_VIEW_MODE] = mode }
    }

    suspend fun setListSortBy(sortBy: String) {
        context.novaDataStore.edit { it[Keys.LIST_SORT_BY] = sortBy }
    }

    suspend fun setShowFileExtensions(show: Boolean) {
        context.novaDataStore.edit { it[Keys.SHOW_EXTENSIONS] = show }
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
        context.novaDataStore.edit {
            it[Keys.HW_ACCEL] = enabled
            it[Keys.DECODER_MODE] = if (enabled) "HW+" else "SW"
        }
    }

    suspend fun setDecoderMode(mode: String) {
        context.novaDataStore.edit {
            it[Keys.DECODER_MODE] = mode
            it[Keys.HW_ACCEL] = mode != "SW"
        }
    }

    suspend fun setFrameDropEnabled(enabled: Boolean) {
        context.novaDataStore.edit { it[Keys.FRAME_DROP] = enabled }
    }

    suspend fun setDoubleTapSeekSec(sec: Int) {
        context.novaDataStore.edit { it[Keys.DOUBLE_TAP_SEEK] = sec.coerceIn(5, 60) }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        context.novaDataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
    }

    suspend fun setRememberBrightness(enabled: Boolean) {
        context.novaDataStore.edit { it[Keys.REMEMBER_BRIGHTNESS] = enabled }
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

    suspend fun setPrivatePin(pin: String) {
        context.novaDataStore.edit { it[Keys.PRIVATE_PIN_HASH] = hashPin(pin) }
    }

    suspend fun clearPrivatePin() {
        context.novaDataStore.edit { it[Keys.PRIVATE_PIN_HASH] = "" }
    }

    suspend fun setPopupConfig(widthFraction: Float, opacity: Float, autoPip: Boolean) {
        context.novaDataStore.edit {
            it[Keys.POPUP_WIDTH] = widthFraction.coerceIn(0.65f, 1.0f)
            it[Keys.POPUP_OPACITY] = opacity.coerceIn(0.65f, 1.0f)
            it[Keys.POPUP_AUTO_PIP] = autoPip
        }
    }

    suspend fun setDebugHudEnabled(enabled: Boolean) {
        context.novaDataStore.edit { it[Keys.DEBUG_HUD] = enabled }
    }

    suspend fun setCrashDiagnosticsEnabled(enabled: Boolean) {
        context.novaDataStore.edit { it[Keys.CRASH_DIAG] = enabled }
    }

    suspend fun setMakeVideosDefault(enabled: Boolean) {
        context.novaDataStore.edit { it[Keys.MAKE_VIDEOS_DEFAULT] = enabled }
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

    companion object {
        fun hashPin(pin: String): String {
            if (pin.isEmpty()) return ""
            val digest = MessageDigest.getInstance("SHA-256")
            return digest.digest(("novaplay:$pin").toByteArray())
                .joinToString("") { "%02x".format(it) }
        }
    }
}
