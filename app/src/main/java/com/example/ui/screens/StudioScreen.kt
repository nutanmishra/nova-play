package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.EqPresetEntity
import com.example.data.local.PlayerPreferences
import com.example.ui.theme.CoralFlare
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.SunsetAmber
import com.example.ui.util.formatDuration
import com.example.ui.viewmodel.TrimUiState

private val EqBandLabels = listOf("60Hz", "230Hz", "910Hz", "3.6k", "14k")

@Composable
fun StudioScreen(
    prefs: PlayerPreferences,
    presets: List<EqPresetEntity>,
    trimState: TrimUiState,
    onPickTrimVideo: () -> Unit,
    onUpdateTrimRange: (Long, Long) -> Unit,
    onSetTrimAudioOnly: (Boolean) -> Unit,
    onRunTrim: () -> Unit,
    onSaveAudioSettings: (Boolean, String, List<Int>, Int, Int, Int) -> Unit,
    onSaveCustomPreset: (String, List<Int>, Int, Int) -> Unit,
    onSetNightMode: (Boolean) -> Unit,
    onSetNightWarmth: (Float) -> Unit,
    onSetSubtitleStyle: (Float, Float, Float) -> Unit,
    onSetHwAcceleration: (Boolean) -> Unit,
    onSetAutoResume: (Boolean) -> Unit,
    onSetDefaultSpeed: (Float) -> Unit,
    onSetAvSyncOffset: (Int) -> Unit,
    onSetDarkTheme: (Boolean) -> Unit,
    contentBottomPadding: PaddingValues,
) {
    var showSavePresetDialog by remember { mutableStateOf(false) }
    var presetNameInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = contentBottomPadding.calculateBottomPadding() + 32.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Nova Studio",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Equalizer, Bass Boost, Video Cutter, Audio Extractor & Display Engine",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // 1. 5-Band Equalizer & Bass Booster Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Filled.Equalizer, contentDescription = null, tint = CoralFlare)
                            Text("5-Band Equalizer", style = MaterialTheme.typography.titleLarge)
                        }
                        Switch(
                            checked = prefs.eqEnabled,
                            onCheckedChange = {
                                onSaveAudioSettings(
                                    it,
                                    prefs.eqPresetName,
                                    prefs.eqBands,
                                    prefs.bassBoostStrength,
                                    prefs.virtualizerStrength,
                                    prefs.loudnessGainMb,
                                )
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = CoralFlare),
                            modifier = Modifier.testTag("eq_master_switch"),
                        )
                    }

                    // Preset Chips
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(presets, key = { it.name }) { preset ->
                            val selected = preset.name == prefs.eqPresetName
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    val bands = preset.bandLevelsCsv.split(",").mapNotNull { it.trim().toIntOrNull() }
                                        .takeIf { it.size == 5 } ?: listOf(0, 0, 0, 0, 0)
                                    onSaveAudioSettings(
                                        true,
                                        preset.name,
                                        bands,
                                        preset.bassBoost,
                                        preset.virtualizer,
                                        prefs.loudnessGainMb,
                                    )
                                },
                                label = { Text(preset.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CoralFlare,
                                    selectedLabelColor = Color.White,
                                ),
                            )
                        }
                        item {
                            OutlinedButton(
                                onClick = { showSavePresetDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(48.dp),
                            ) {
                                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Save")
                            }
                        }
                    }

                    // 5 Horizontal precision band sliders
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        prefs.eqBands.forEachIndexed { idx, valueMb ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = EqBandLabels.getOrElse(idx) { "B${idx + 1}" },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.width(48.dp),
                                )
                                Slider(
                                    value = valueMb.toFloat(),
                                    onValueChange = { newVal ->
                                        val next = prefs.eqBands.toMutableList()
                                        next[idx] = newVal.toInt()
                                        onSaveAudioSettings(
                                            prefs.eqEnabled,
                                            "Custom",
                                            next,
                                            prefs.bassBoostStrength,
                                            prefs.virtualizerStrength,
                                            prefs.loudnessGainMb,
                                        )
                                    },
                                    enabled = prefs.eqEnabled,
                                    valueRange = -1200f..1200f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = CoralFlare,
                                        activeTrackColor = CoralFlare,
                                    ),
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "${if (valueMb >= 0) "+" else ""}${valueMb / 100}dB",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.width(42.dp),
                                )
                            }
                        }
                    }

                    // Bass Boost, Virtualizer & Loudness
                    StudioLabeledSlider(
                        label = "Bass Boost",
                        valueText = "${prefs.bassBoostStrength / 10}%",
                        value = prefs.bassBoostStrength.toFloat(),
                        valueRange = 0f..1000f,
                        enabled = prefs.eqEnabled,
                        accent = SunsetAmber,
                        onValueChange = {
                            onSaveAudioSettings(
                                prefs.eqEnabled,
                                prefs.eqPresetName,
                                prefs.eqBands,
                                it.toInt(),
                                prefs.virtualizerStrength,
                                prefs.loudnessGainMb,
                            )
                        },
                    )
                    StudioLabeledSlider(
                        label = "3D Surround",
                        valueText = "${prefs.virtualizerStrength / 10}%",
                        value = prefs.virtualizerStrength.toFloat(),
                        valueRange = 0f..1000f,
                        enabled = prefs.eqEnabled,
                        accent = ElectricIndigo,
                        onValueChange = {
                            onSaveAudioSettings(
                                prefs.eqEnabled,
                                prefs.eqPresetName,
                                prefs.eqBands,
                                prefs.bassBoostStrength,
                                it.toInt(),
                                prefs.loudnessGainMb,
                            )
                        },
                    )
                    StudioLabeledSlider(
                        label = "Volume Boost",
                        valueText = "+${prefs.loudnessGainMb / 100}dB",
                        value = prefs.loudnessGainMb.toFloat(),
                        valueRange = 0f..1200f,
                        enabled = prefs.eqEnabled,
                        accent = CoralFlare,
                        onValueChange = {
                            onSaveAudioSettings(
                                prefs.eqEnabled,
                                prefs.eqPresetName,
                                prefs.eqBands,
                                prefs.bassBoostStrength,
                                prefs.virtualizerStrength,
                                it.toInt(),
                            )
                        },
                    )
                }
            }
        }

        // 2. Lossless Video Cutter & Audio Extractor Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Filled.ContentCut, contentDescription = null, tint = SunsetAmber)
                        Text("Video Cutter & Audio Ripper", style = MaterialTheme.typography.titleLarge)
                    }
                    Text(
                        text = "Hardware-fast lossless MP4 trimming or instant .m4a audio extraction directly on device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = !trimState.audioOnly,
                            onClick = { onSetTrimAudioOnly(false) },
                            leadingIcon = { Icon(Icons.Filled.VideoFile, null, Modifier.size(16.dp)) },
                            label = { Text("Trim MP4") },
                        )
                        FilterChip(
                            selected = trimState.audioOnly,
                            onClick = { onSetTrimAudioOnly(true) },
                            leadingIcon = { Icon(Icons.Filled.Audiotrack, null, Modifier.size(16.dp)) },
                            label = { Text("Extract Audio") },
                        )
                    }

                    OutlinedButton(
                        onClick = onPickTrimVideo,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("studio_pick_trim_video"),
                    ) {
                        Icon(Icons.Filled.VideoFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (trimState.sourceUri == null) "Select Local Video"
                            else "Source: ${trimState.sourceTitle}",
                        )
                    }

                    if (trimState.sourceUri != null) {
                        val maxDur = trimState.sourceDurationMs.coerceAtLeast(1000L).toFloat()
                        Column {
                            RangeSlider(
                                value = trimState.startMs.toFloat()..trimState.endMs.toFloat(),
                                onValueChange = { range ->
                                    onUpdateTrimRange(range.start.toLong(), range.endInclusive.toLong())
                                },
                                valueRange = 0f..maxDur,
                                colors = SliderDefaults.colors(
                                    thumbColor = SunsetAmber,
                                    activeTrackColor = SunsetAmber,
                                ),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "IN ${formatDuration(trimState.startMs)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "CLIP ${formatDuration(trimState.endMs - trimState.startMs)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SunsetAmber,
                                )
                                Text(
                                    text = "OUT ${formatDuration(trimState.endMs)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }

                    trimState.error?.let { err ->
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }

                    trimState.lastResult?.let { res ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Filled.CheckCircle, null, tint = EmeraldLive, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Exported ${res.outputFile.name} (${formatDuration(res.durationMs)})",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldLive,
                            )
                        }
                    }

                    Button(
                        onClick = onRunTrim,
                        enabled = trimState.sourceUri != null && !trimState.isProcessing,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SunsetAmber, contentColor = Color(0xFF1F1400)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("studio_export_trim"),
                    ) {
                        if (trimState.isProcessing) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Exporting...")
                        } else {
                            Text(if (trimState.audioOnly) "Extract Audio (.m4a)" else "Export Trimmed Clip (.mp4)")
                        }
                    }
                }
            }
        }

        // 3. Subtitle Styling Preview Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Filled.Subtitles, contentDescription = null, tint = ElectricIndigo)
                        Text("Subtitle Appearance", style = MaterialTheme.typography.titleLarge)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(92.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF090C14)),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(bottom = (prefs.subtitleBottomOffsetDp / 5f).coerceIn(6f, 44f).dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = prefs.subtitleBgOpacity))
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = "Preview: Live .SRT / .ASS / .VTT captions",
                                fontSize = prefs.subtitleSizeSp.sp,
                                color = Color.White,
                            )
                        }
                    }
                    StudioLabeledSlider(
                        label = "Text Size",
                        valueText = "${prefs.subtitleSizeSp.toInt()}sp",
                        value = prefs.subtitleSizeSp,
                        valueRange = 12f..32f,
                        enabled = true,
                        accent = ElectricIndigo,
                        onValueChange = { onSetSubtitleStyle(it, prefs.subtitleBottomOffsetDp, prefs.subtitleBgOpacity) },
                    )
                    StudioLabeledSlider(
                        label = "Vertical Height",
                        valueText = "${prefs.subtitleBottomOffsetDp.toInt()}dp",
                        value = prefs.subtitleBottomOffsetDp,
                        valueRange = 12f..200f,
                        enabled = true,
                        accent = ElectricIndigo,
                        onValueChange = { onSetSubtitleStyle(prefs.subtitleSizeSp, it, prefs.subtitleBgOpacity) },
                    )
                    StudioLabeledSlider(
                        label = "Box Opacity",
                        valueText = "${(prefs.subtitleBgOpacity * 100).toInt()}%",
                        value = prefs.subtitleBgOpacity,
                        valueRange = 0f..0.9f,
                        enabled = true,
                        accent = ElectricIndigo,
                        onValueChange = { onSetSubtitleStyle(prefs.subtitleSizeSp, prefs.subtitleBottomOffsetDp, it) },
                    )
                }
            }
        }

        // 4. Night Mode & Performance Engine
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Filled.NightlightRound, contentDescription = null, tint = SunsetAmber)
                        Text("Night Mode & Playback", style = MaterialTheme.typography.titleLarge)
                    }
                    StudioToggleRow("Night Mode Eye Filter", prefs.nightModeEnabled, onSetNightMode)
                    if (prefs.nightModeEnabled) {
                        StudioLabeledSlider(
                            label = "Amber Warmth",
                            valueText = "${(prefs.nightModeWarmth * 100).toInt()}%",
                            value = prefs.nightModeWarmth,
                            valueRange = 0.05f..0.7f,
                            enabled = true,
                            accent = SunsetAmber,
                            onValueChange = onSetNightWarmth,
                        )
                    }
                    StudioToggleRow("Hardware Decoding (HW+)", prefs.hwAccelerationEnabled, onSetHwAcceleration)
                    StudioToggleRow("Auto-Resume Last Position", prefs.autoResumeEnabled, onSetAutoResume)
                    StudioToggleRow("Obsidian Dark Theme", prefs.darkTheme, onSetDarkTheme)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Filled.Speed, contentDescription = null, tint = CoralFlare, modifier = Modifier.size(18.dp))
                        Text("Default Speed: ${String.format(java.util.Locale.US, "%.2fx", prefs.defaultPlaybackSpeed)}", style = MaterialTheme.typography.labelLarge)
                    }
                    Slider(
                        value = prefs.defaultPlaybackSpeed,
                        onValueChange = onSetDefaultSpeed,
                        valueRange = 0.5f..2.5f,
                        steps = 7,
                        colors = SliderDefaults.colors(thumbColor = CoralFlare, activeTrackColor = CoralFlare),
                    )
                    StudioLabeledSlider(
                        label = "BT AV Sync",
                        valueText = "${prefs.avSyncOffsetMs}ms",
                        value = prefs.avSyncOffsetMs.toFloat(),
                        valueRange = -500f..500f,
                        enabled = true,
                        accent = CoralFlare,
                        onValueChange = { onSetAvSyncOffset(it.toInt()) },
                    )
                }
            }
        }
    }

    if (showSavePresetDialog) {
        AlertDialog(
            onDismissRequest = { showSavePresetDialog = false },
            title = { Text("Save EQ Preset") },
            text = {
                OutlinedTextField(
                    value = presetNameInput,
                    onValueChange = { presetNameInput = it },
                    label = { Text("Preset name") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveCustomPreset(
                            presetNameInput,
                            prefs.eqBands,
                            prefs.bassBoostStrength,
                            prefs.virtualizerStrength,
                        )
                        presetNameInput = ""
                        showSavePresetDialog = false
                    },
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSavePresetDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun StudioLabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    enabled: Boolean,
    accent: Color,
    onValueChange: (Float) -> Unit,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(valueText, style = MaterialTheme.typography.labelSmall, color = accent)
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            enabled = enabled,
            colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent),
        )
    }
}

@Composable
private fun StudioToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = CoralFlare),
        )
    }
}
