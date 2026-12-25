package com.example.ui.player

import android.app.Activity
import android.content.Context
import android.media.AudioManager
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.ClosedCaptionOff
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.data.local.PlayerPreferences
import com.example.media.PlaybackUiState
import com.example.media.VideoScaleMode
import com.example.ui.components.QualityBadge
import com.example.ui.theme.CoralFlare
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.SunsetAmber
import com.example.ui.util.formatDuration
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.abs

private enum class HudOverlayKind { BRIGHTNESS, VOLUME, SEEK, ZOOM }

@OptIn(UnstableApi::class)
@ExperimentalMaterial3Api
@Composable
fun FullscreenVideoPlayer(
    player: ExoPlayer,
    state: PlaybackUiState,
    prefs: PlayerPreferences,
    isInPipMode: Boolean,
    onBackMinimize: () -> Unit,
    onEnterPip: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSeekBy: (Long) -> Unit,
    onSeekPrevSubtitle: () -> Unit,
    onSeekNextSubtitle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSetSpeed: (Float) -> Unit,
    onCycleScaleMode: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleSubtitles: () -> Unit,
    onLoadExternalSubtitle: () -> Unit,
    onUpdateSubtitleStyle: (Float, Float, Float) -> Unit,
    onToggleNightMode: () -> Unit,
    onOpenEqualizerStudio: () -> Unit,
    onOpenCast: () -> Unit = {},
) {
    BackHandler(enabled = !isInPipMode) { onBackMinimize() }

    val context = LocalContext.current
    val activity = context as? Activity
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }
    val maxVolume = remember { (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1) }

    var controlsVisible by remember { mutableStateOf(true) }
    var isLocked by remember { mutableStateOf(false) }
    var showSubtitleSheet by remember { mutableStateOf(false) }
    var showSpeedSheet by remember { mutableStateOf(false) }

    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    var hudKind by remember { mutableStateOf<HudOverlayKind?>(null) }
    var hudValue by remember { mutableFloatStateOf(0f) }
    var hudText by remember { mutableStateOf("") }

    var brightnessLevel by remember {
        mutableFloatStateOf(
            activity?.window?.attributes?.screenBrightness?.takeIf { it in 0f..1f } ?: 0.55f,
        )
    }
    var seekDragBaseMs by remember { mutableLongStateOf(0L) }
    var seekDragDeltaMs by remember { mutableLongStateOf(0L) }

    // Auto-hide controls while playing
    LaunchedEffect(controlsVisible, state.isPlaying, isLocked, showSubtitleSheet, showSpeedSheet) {
        if (controlsVisible && state.isPlaying && !isLocked && !showSubtitleSheet && !showSpeedSheet) {
            delay(3800L)
            controlsVisible = false
        }
    }

    // Clear transient gesture HUD
    LaunchedEffect(hudKind, hudText) {
        if (hudKind != null) {
            delay(1100L)
            hudKind = null
        }
    }

    // Restore default brightness when player exits
    DisposableEffect(Unit) {
        onDispose {
            activity?.window?.attributes = activity?.window?.attributes?.apply {
                screenBrightness = -1f
            }
        }
    }

    val active = state.activeMedia ?: return

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        val totalWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val totalHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        // Video Surface
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    this.player = player
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    keepScreenOn = true
                }
            },
            update = { view ->
                view.player = player
                view.resizeMode = when (state.scaleMode) {
                    VideoScaleMode.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                    VideoScaleMode.FILL -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    VideoScaleMode.ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                    VideoScaleMode.RATIO_16_9 -> AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH
                    VideoScaleMode.RATIO_4_3 -> AspectRatioFrameLayout.RESIZE_MODE_FIXED_HEIGHT
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = zoomScale,
                    scaleY = zoomScale,
                    translationX = panOffset.x,
                    translationY = panOffset.y,
                ),
        )

        // Night Mode Eye Comfort Warm Overlay
        if (prefs.nightModeEnabled) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFFF8822).copy(alpha = (prefs.nightModeWarmth * 0.42f).coerceIn(0f, 0.35f))),
            )
        }

        // Gesture Interceptor Layer (disabled during PiP)
        if (!isInPipMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(isLocked) {
                        detectTapGestures(
                            onTap = { controlsVisible = !controlsVisible },
                            onDoubleTap = { offset ->
                                if (isLocked) return@detectTapGestures
                                if (offset.x < totalWidthPx * 0.5f) {
                                    onSeekBy(-10_000L)
                                    hudKind = HudOverlayKind.SEEK
                                    hudText = "-10s"
                                } else {
                                    onSeekBy(10_000L)
                                    hudKind = HudOverlayKind.SEEK
                                    hudText = "+10s"
                                }
                            },
                        )
                    }
                    .then(
                        if (!isLocked) {
                            Modifier
                                .pointerInput(Unit) {
                                    detectTransformGestures { _, pan, zoom, _ ->
                                        if (zoom != 1f || zoomScale > 1.02f) {
                                            val nextScale = (zoomScale * zoom).coerceIn(1f, 3.2f)
                                            zoomScale = nextScale
                                            panOffset = if (nextScale <= 1.02f) Offset.Zero else panOffset + pan
                                            hudKind = HudOverlayKind.ZOOM
                                            hudText = "${String.format(Locale.US, "%.1f", nextScale)}x"
                                        }
                                    }
                                }
                                .pointerInput(Unit) {
                                    var isLeftSide = true
                                    detectVerticalDragGestures(
                                        onDragStart = { start ->
                                            isLeftSide = start.x < totalWidthPx / 2f
                                        },
                                        onVerticalDrag = { _, dragAmount ->
                                            val delta = -dragAmount / totalHeightPx
                                            if (isLeftSide) {
                                                brightnessLevel = (brightnessLevel + delta * 1.4f).coerceIn(0.05f, 1f)
                                                activity?.window?.attributes = activity?.window?.attributes?.apply {
                                                    screenBrightness = brightnessLevel
                                                }
                                                hudKind = HudOverlayKind.BRIGHTNESS
                                                hudValue = brightnessLevel
                                                hudText = "${(brightnessLevel * 100).toInt()}%"
                                            } else {
                                                val mgr = audioManager ?: return@detectVerticalDragGestures
                                                val currentVol = mgr.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat()
                                                val nextVol = (currentVol + delta * maxVolume * 1.3f).coerceIn(0f, maxVolume.toFloat())
                                                mgr.setStreamVolume(AudioManager.STREAM_MUSIC, nextVol.toInt(), 0)
                                                val frac = nextVol / maxVolume.toFloat()
                                                hudKind = HudOverlayKind.VOLUME
                                                hudValue = frac
                                                hudText = "${(frac * 100).toInt()}%"
                                            }
                                        },
                                    )
                                }
                                .pointerInput(Unit) {
                                    detectHorizontalDragGestures(
                                        onDragStart = {
                                            seekDragBaseMs = player.currentPosition
                                            seekDragDeltaMs = 0L
                                        },
                                        onHorizontalDrag = { _, dragAmount ->
                                            val stepMs = (dragAmount / totalWidthPx * 120_000f).toLong()
                                            seekDragDeltaMs += stepMs
                                            val target = (seekDragBaseMs + seekDragDeltaMs)
                                                .coerceIn(0L, state.durationMs.coerceAtLeast(1L))
                                            hudKind = HudOverlayKind.SEEK
                                            val sign = if (seekDragDeltaMs >= 0) "+" else "-"
                                            hudText = "${formatDuration(target)}  ($sign${abs(seekDragDeltaMs / 1000L)}s)"
                                        },
                                        onDragEnd = {
                                            if (abs(seekDragDeltaMs) > 600L) {
                                                onSeekTo(seekDragBaseMs + seekDragDeltaMs)
                                            }
                                            seekDragDeltaMs = 0L
                                        },
                                    )
                                }
                        } else Modifier,
                    ),
            )
        }

        // Live Subtitle Overlay
        val cueText = state.activeCueText
        if (state.subtitleEnabled && !cueText.isNullOrBlank() && !isInPipMode) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(
                        horizontal = 24.dp,
                        vertical = (prefs.subtitleBottomOffsetDp + if (controlsVisible && !isLocked) 88f else 0f).dp,
                    )
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = prefs.subtitleBgOpacity))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                Text(
                    text = cueText,
                    fontSize = prefs.subtitleSizeSp.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    lineHeight = (prefs.subtitleSizeSp * 1.3f).sp,
                )
            }
        }

        // Buffering / Error states
        if (state.isBuffering && state.errorMessage == null) {
            CircularProgressIndicator(
                color = CoralFlare,
                strokeWidth = 3.dp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(46.dp),
            )
        }
        state.errorMessage?.let { err ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.Black.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
                    .border(1.dp, CoralFlare.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("Playback Error", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text(err, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.78f), textAlign = TextAlign.Center)
                    Button(
                        onClick = { player.prepare(); player.play() },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralFlare),
                    ) { Text("Retry") }
                }
            }
        }

        // Transient Gesture HUD (Brightness / Volume / Seek / Zoom)
        AnimatedVisibility(
            visible = hudKind != null && !isInPipMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.Black.copy(alpha = 0.74f),
                modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp)),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = when (hudKind) {
                            HudOverlayKind.BRIGHTNESS -> Icons.Filled.BrightnessHigh
                            HudOverlayKind.VOLUME -> Icons.AutoMirrored.Filled.VolumeUp
                            HudOverlayKind.ZOOM -> Icons.Filled.AspectRatio
                            else -> Icons.Filled.FastForward
                        },
                        contentDescription = null,
                        tint = SunsetAmber,
                        modifier = Modifier.size(28.dp),
                    )
                    Text(
                        text = hudText,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                    if (hudKind == HudOverlayKind.BRIGHTNESS || hudKind == HudOverlayKind.VOLUME) {
                        LinearProgressIndicator(
                            progress = { hudValue.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .width(120.dp)
                                .height(4.dp)
                                .clip(CircleShape),
                            color = CoralFlare,
                            trackColor = Color.White.copy(alpha = 0.25f),
                        )
                    }
                }
            }
        }

        // Fullscreen Controls Overlay
        AnimatedVisibility(
            visible = controlsVisible && !isInPipMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize(),
        ) {
            if (isLocked) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Black.copy(alpha = 0.7f),
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 18.dp)
                            .clickable { isLocked = false }
                            .testTag("player_unlock_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = "Unlock", tint = SunsetAmber)
                            Text("Tap to Unlock", style = MaterialTheme.typography.labelLarge, color = Color.White)
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Black.copy(alpha = 0.78f),
                                0.3f to Color.Transparent,
                                0.7f to Color.Transparent,
                                1.0f to Color.Black.copy(alpha = 0.88f),
                            ),
                        )
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                ) {
                    // Top Control Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = onBackMinimize,
                            modifier = Modifier.testTag("player_minimize_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Minimize to floating player",
                                tint = Color.White,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = active.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                QualityBadge(state.decoderLabel, highlight = true)
                            }
                            Text(
                                text = active.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(
                            onClick = onOpenCast,
                            modifier = Modifier.testTag("player_cast_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Cast,
                                contentDescription = "Cast to TV",
                                tint = Color.White,
                            )
                        }
                        IconButton(
                            onClick = { showSubtitleSheet = true },
                            modifier = Modifier.testTag("player_subtitle_button"),
                        ) {
                            Icon(
                                imageVector = if (state.subtitleEnabled) Icons.Filled.ClosedCaption else Icons.Filled.ClosedCaptionOff,
                                contentDescription = "Subtitles",
                                tint = if (state.subtitleEnabled) SunsetAmber else Color.White,
                            )
                        }
                        IconButton(
                            onClick = onEnterPip,
                            modifier = Modifier.testTag("player_pip_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PictureInPictureAlt,
                                contentDescription = "Picture in Picture",
                                tint = Color.White,
                            )
                        }
                        IconButton(onClick = { isLocked = true }) {
                            Icon(
                                imageVector = Icons.Filled.LockOpen,
                                contentDescription = "Lock controls",
                                tint = Color.White,
                            )
                        }
                    }

                    // Center Transport Row
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(28.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.5f),
                            modifier = Modifier
                                .size(52.dp)
                                .clickable { onSeekBy(-10_000L) },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.FastRewind, "Back 10 seconds", tint = Color.White)
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = CoralFlare,
                            modifier = Modifier
                                .size(68.dp)
                                .clickable(onClick = onTogglePlayPause)
                                .testTag("player_play_pause_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (state.isPlaying) "Pause" else "Play",
                                    tint = Color.White,
                                    modifier = Modifier.size(38.dp),
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.5f),
                            modifier = Modifier
                                .size(52.dp)
                                .clickable { onSeekBy(10_000L) },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.FastForward, "Forward 10 seconds", tint = Color.White)
                            }
                        }
                    }

                    // Bottom Control Stack
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        // Timeline Scrubber
                        val maxDur = state.durationMs.coerceAtLeast(1L)
                        val sliderPos = (state.positionMs.toFloat() / maxDur.toFloat()).coerceIn(0f, 1f)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = formatDuration(state.positionMs),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                            )
                            Slider(
                                value = sliderPos,
                                onValueChange = { onSeekTo((it * maxDur).toLong()) },
                                colors = SliderDefaults.colors(
                                    thumbColor = CoralFlare,
                                    activeTrackColor = CoralFlare,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.28f),
                                ),
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = formatDuration(state.durationMs),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                        }

                        // Action Bar (Subtitle seek, Speed, Aspect Ratio, Mute, Night Mode, EQ)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = onPrevious) {
                                    Icon(Icons.Filled.SkipPrevious, "Previous", tint = Color.White)
                                }
                                IconButton(onClick = onNext) {
                                    Icon(Icons.Filled.SkipNext, "Next", tint = Color.White)
                                }
                                IconButton(onClick = onToggleMute) {
                                    Icon(
                                        imageVector = if (state.isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Mute",
                                        tint = if (state.isMuted) CoralFlare else Color.White,
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = onToggleNightMode) {
                                    Icon(
                                        imageVector = Icons.Filled.NightlightRound,
                                        contentDescription = "Night mode",
                                        tint = if (prefs.nightModeEnabled) SunsetAmber else Color.White,
                                    )
                                }
                                IconButton(onClick = { showSpeedSheet = true }) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Speed, "Speed", tint = Color.White, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = String.format(Locale.US, "%.1fx", state.playbackSpeed),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                        )
                                    }
                                }
                                IconButton(onClick = onCycleScaleMode) {
                                    Icon(Icons.Filled.AspectRatio, "Aspect ratio ${state.scaleMode.label}", tint = Color.White)
                                }
                                IconButton(onClick = onOpenEqualizerStudio) {
                                    Icon(Icons.Filled.Equalizer, "Equalizer", tint = Color.White)
                                }
                            }
                        }

                        if (state.subtitleCues.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color.White.copy(alpha = 0.14f),
                                    modifier = Modifier.clickable(onClick = onSeekPrevSubtitle),
                                ) {
                                    Text(
                                        text = "‹ Prev Line",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = state.subtitleName ?: "CC",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SunsetAmber,
                                )
                                Spacer(Modifier.width(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color.White.copy(alpha = 0.14f),
                                    modifier = Modifier.clickable(onClick = onSeekNextSubtitle),
                                ) {
                                    Text(
                                        text = "Next Line ›",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Subtitle Customization Bottom Sheet
    if (showSubtitleSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSubtitleSheet = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Subtitles & Captions", style = MaterialTheme.typography.titleLarge)
                    Switch(
                        checked = state.subtitleEnabled,
                        onCheckedChange = { onToggleSubtitles() },
                    )
                }
                Text(
                    text = "Supports .srt, .ass, .ssa, .vtt, .sub, .smi, .mpl & timecoded .txt",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = {
                        showSubtitleSheet = false
                        onLoadExternalSubtitle()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricIndigo),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Load External Subtitle File")
                }
                Text("Size: ${prefs.subtitleSizeSp.toInt()}sp", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = prefs.subtitleSizeSp,
                    onValueChange = { onUpdateSubtitleStyle(it, prefs.subtitleBottomOffsetDp, prefs.subtitleBgOpacity) },
                    valueRange = 12f..32f,
                )
                Text("Vertical Position: ${prefs.subtitleBottomOffsetDp.toInt()}dp", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = prefs.subtitleBottomOffsetDp,
                    onValueChange = { onUpdateSubtitleStyle(prefs.subtitleSizeSp, it, prefs.subtitleBgOpacity) },
                    valueRange = 12f..200f,
                )
                Text("Backdrop Opacity: ${(prefs.subtitleBgOpacity * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = prefs.subtitleBgOpacity,
                    onValueChange = { onUpdateSubtitleStyle(prefs.subtitleSizeSp, prefs.subtitleBottomOffsetDp, it) },
                    valueRange = 0f..0.9f,
                )
            }
        }
    }

    // Playback Speed Bottom Sheet
    if (showSpeedSheet) {
        val speeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f, 2.5f)
        ModalBottomSheet(
            onDismissRequest = { showSpeedSheet = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Playback Speed", style = MaterialTheme.typography.titleLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    speeds.take(4).forEach { spd ->
                        FilterChip(
                            selected = abs(state.playbackSpeed - spd) < 0.05f,
                            onClick = {
                                onSetSpeed(spd)
                                showSpeedSheet = false
                            },
                            label = { Text("${spd}x") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CoralFlare,
                                selectedLabelColor = Color.White,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    speeds.drop(4).forEach { spd ->
                        FilterChip(
                            selected = abs(state.playbackSpeed - spd) < 0.05f,
                            onClick = {
                                onSetSpeed(spd)
                                showSpeedSheet = false
                            },
                            label = { Text("${spd}x") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CoralFlare,
                                selectedLabelColor = Color.White,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}
