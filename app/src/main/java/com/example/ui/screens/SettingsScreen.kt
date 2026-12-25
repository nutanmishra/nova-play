package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.PlayerPreferences

private enum class SettingsCategory(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
) {
    LIST("List", "View mode, sorting, file extensions", Icons.Filled.FolderCopy),
    PLAYER("Player", "Speed, double-tap seek, brightness, screen on", Icons.Filled.PlayCircle),
    DECODER("Decoder", "HW+ / HW / SW engine & frame dropping", Icons.Filled.Memory),
    AUDIO("Audio", "5-band Equalizer, Bass Boost, A/V sync", Icons.Filled.Equalizer),
    SUBTITLE("Subtitle", "Caption size, offset, backdrop opacity", Icons.Filled.Subtitles),
    GENERAL("General", "Night mode, auto-resume, gesture hints", Icons.Filled.Tune),
    DEVELOPMENT("Development", "Debug HUD & crash diagnostics", Icons.Filled.BugReport),
    LANGUAGE("App Language", "Display language preference", Icons.Filled.Language),
}

@Composable
fun SettingsScreen(
    prefs: PlayerPreferences,
    onBack: () -> Unit,
    onOpenStudio: () -> Unit,
    onSetViewMode: (String) -> Unit,
    onSetSortBy: (String) -> Unit,
    onSetShowExtensions: (Boolean) -> Unit,
    onSetDefaultSpeed: (Float) -> Unit,
    onSetDoubleTapSeek: (Int) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit,
    onSetRememberBrightness: (Boolean) -> Unit,
    onSetDecoderMode: (String) -> Unit,
    onSetFrameDrop: (Boolean) -> Unit,
    onSetAvSync: (Int) -> Unit,
    onSetSubtitleStyle: (Float, Float, Float) -> Unit,
    onSetNightMode: (Boolean) -> Unit,
    onSetAutoResume: (Boolean) -> Unit,
    onSetGestureHints: (Boolean) -> Unit,
    onSetDebugHud: (Boolean) -> Unit,
    onSetCrashDiagnostics: (Boolean) -> Unit,
    onSetLanguage: (String) -> Unit,
) {
    var activeCategory by remember { mutableStateOf<SettingsCategory?>(null) }

    BackHandler {
        if (activeCategory != null) activeCategory = null else onBack()
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = { if (activeCategory != null) activeCategory = null else onBack() },
                    modifier = Modifier.testTag("settings_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = activeCategory?.title ?: "Settings",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_header_title"),
                )
            }

            val current = activeCategory
            if (current == null) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("settings_list"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(SettingsCategory.entries) { cat ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { activeCategory = cat }
                                .testTag("settings_cat_${cat.name.lowercase()}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Icon(cat.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(cat.title, style = MaterialTheme.typography.titleSmall)
                                    Text(cat.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    when (current) {
                        SettingsCategory.LIST -> {
                            item {
                                Text("Default View Mode", style = MaterialTheme.typography.labelLarge)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("LIST", "GRID").forEach { mode ->
                                        FilterChip(selected = prefs.listViewMode == mode, onClick = { onSetViewMode(mode) }, label = { Text(mode) })
                                    }
                                }
                            }
                            item {
                                Text("Sort Folders By", style = MaterialTheme.typography.labelLarge)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("DATE", "NAME", "SIZE", "DURATION").forEach { sort ->
                                        FilterChip(selected = prefs.listSortBy == sort, onClick = { onSetSortBy(sort) }, label = { Text(sort) })
                                    }
                                }
                            }
                            item { SettingToggle("Show file extensions", "Display .mp4, .mkv labels", prefs.showFileExtensions, onSetShowExtensions) }
                        }
                        SettingsCategory.PLAYER -> {
                            item {
                                Text("Default Speed: ${prefs.defaultPlaybackSpeed}x", style = MaterialTheme.typography.labelLarge)
                                Slider(value = prefs.defaultPlaybackSpeed, onValueChange = onSetDefaultSpeed, valueRange = 0.5f..2.5f)
                            }
                            item {
                                Text("Double-tap Seek: ${prefs.doubleTapSeekSec}s", style = MaterialTheme.typography.labelLarge)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(5, 10, 15, 30).forEach { sec ->
                                        FilterChip(selected = prefs.doubleTapSeekSec == sec, onClick = { onSetDoubleTapSeek(sec) }, label = { Text("${sec}s") })
                                    }
                                }
                            }
                            item { SettingToggle("Keep screen on", "Prevent sleep during playback", prefs.keepScreenOn, onSetKeepScreenOn) }
                            item { SettingToggle("Remember brightness", "Restore last player brightness", prefs.rememberBrightness, onSetRememberBrightness) }
                        }
                        SettingsCategory.DECODER -> {
                            item {
                                Text("Video Decoder Engine", style = MaterialTheme.typography.labelLarge)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("HW+", "HW", "SW").forEach { mode ->
                                        FilterChip(selected = prefs.decoderMode == mode, onClick = { onSetDecoderMode(mode) }, label = { Text(mode) })
                                    }
                                }
                            }
                            item { SettingToggle("Allow frame drop", "Maintain A/V sync on high-bitrate clips", prefs.frameDropEnabled, onSetFrameDrop) }
                        }
                        SettingsCategory.AUDIO -> {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.fillMaxWidth().clickable { onBack(); onOpenStudio() },
                                ) {
                                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Equalizer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                                            Text("Open 5-Band Equalizer Studio", style = MaterialTheme.typography.titleSmall)
                                            Text("Current preset: ${prefs.eqPresetName}", style = MaterialTheme.typography.bodySmall)
                                        }
                                        Icon(Icons.Filled.ChevronRight, contentDescription = null)
                                    }
                                }
                            }
                            item {
                                Text("A/V Sync Offset: ${prefs.avSyncOffsetMs}ms", style = MaterialTheme.typography.labelLarge)
                                Slider(value = prefs.avSyncOffsetMs.toFloat(), onValueChange = { onSetAvSync(it.toInt()) }, valueRange = -500f..500f)
                            }
                        }
                        SettingsCategory.SUBTITLE -> {
                            item {
                                Text("Caption Size: ${prefs.subtitleSizeSp.toInt()}sp", style = MaterialTheme.typography.labelLarge)
                                Slider(value = prefs.subtitleSizeSp, onValueChange = { onSetSubtitleStyle(it, prefs.subtitleBottomOffsetDp, prefs.subtitleBgOpacity) }, valueRange = 12f..32f)
                            }
                            item {
                                Text("Vertical Offset: ${prefs.subtitleBottomOffsetDp.toInt()}dp", style = MaterialTheme.typography.labelLarge)
                                Slider(value = prefs.subtitleBottomOffsetDp, onValueChange = { onSetSubtitleStyle(prefs.subtitleSizeSp, it, prefs.subtitleBgOpacity) }, valueRange = 12f..200f)
                            }
                            item {
                                Text("Backdrop Opacity: ${(prefs.subtitleBgOpacity * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
                                Slider(value = prefs.subtitleBgOpacity, onValueChange = { onSetSubtitleStyle(prefs.subtitleSizeSp, prefs.subtitleBottomOffsetDp, it) }, valueRange = 0f..0.9f)
                            }
                        }
                        SettingsCategory.GENERAL -> {
                            item { SettingToggle("Night Mode", "Warm eye-comfort overlay in player", prefs.nightModeEnabled, onSetNightMode) }
                            item { SettingToggle("Auto-resume playback", "Continue videos where you left off", prefs.autoResumeEnabled, onSetAutoResume) }
                            item { SettingToggle("Gesture hints", "Show touch control guides", prefs.gestureHintsEnabled, onSetGestureHints) }
                        }
                        SettingsCategory.DEVELOPMENT -> {
                            item { SettingToggle("Debug HUD overlay", "Display decoder & bitrate stats", prefs.debugHudEnabled, onSetDebugHud) }
                            item { SettingToggle("Crash diagnostics", "Collect local diagnostic logs safely", prefs.crashDiagnosticsEnabled, onSetCrashDiagnostics) }
                        }
                        SettingsCategory.LANGUAGE -> {
                            val langs = listOf("English", "हिन्दी (Hindi)", "தமிழ் (Tamil)", "తెలుగు (Telugu)", "Español", "한국어 (Korean)")
                            items(langs) { lang ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (prefs.appLanguage == lang) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                    modifier = Modifier.fillMaxWidth().clickable { onSetLanguage(lang) },
                                ) {
                                    Text(lang, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingToggle(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}
