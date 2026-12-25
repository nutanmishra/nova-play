package com.example.media

import android.content.Context
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class VideoScaleMode(val label: String) {
    FIT("Fit"),
    FILL("Crop"),
    ZOOM("Stretch"),
    RATIO_16_9("16:9"),
    RATIO_4_3("4:3"),
}

data class ActiveMedia(
    val id: String,
    val title: String,
    val subtitle: String,
    val uriString: String,
    val isAudioOnly: Boolean,
    @DrawableRes val artworkRes: Int? = null,
    val localSubtitleUri: String? = null,
    val inlineSrtText: String? = null,
    val resumePositionMs: Long = 0L,
    val qualityLabel: String = "HD",
)

data class PlaybackUiState(
    val activeMedia: ActiveMedia? = null,
    val queue: List<ActiveMedia> = emptyList(),
    val queueIndex: Int = 0,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val bufferedMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val scaleMode: VideoScaleMode = VideoScaleMode.FIT,
    val repeatOne: Boolean = false,
    val shuffleEnabled: Boolean = false,
    val isMuted: Boolean = false,
    val subtitleEnabled: Boolean = true,
    val subtitleCues: List<SubtitleCue> = emptyList(),
    val activeCueText: String? = null,
    val subtitleName: String? = null,
    val isPlayerFullscreen: Boolean = false,
    val isFloatingMiniActive: Boolean = false,
    val videoWidth: Int = 0,
    val videoHeight: Int = 0,
    val decoderLabel: String = "HW+",
    val errorMessage: String? = null,
)

@OptIn(UnstableApi::class)
class MediaPlaybackController(
    private val context: Context,
    private val onPersistProgress: (id: String, positionMs: Long, durationMs: Long) -> Unit,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val audioFx = AudioFxManager()
    private var progressJob: Job? = null
    private var lastPersistAtMs = 0L
    private var exoPlayer: ExoPlayer? = null

    private val _state = MutableStateFlow(PlaybackUiState())
    val state: StateFlow<PlaybackUiState> = _state.asStateFlow()

    private var cachedEqEnabled = true
    private var cachedBands = listOf(300, 150, 0, 200, 400)
    private var cachedBass = 380
    private var cachedVirt = 260
    private var cachedLoudness = 0

    /** Lazily instantiates ExoPlayer so app startup stays lightweight and fast across API 24-37. */
    fun ensurePlayer(): ExoPlayer {
        exoPlayer?.let { return it }

        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("NovaPlay/1.0 (Linux; Android) ExoPlayer")
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(20_000)

        val mediaSourceFactory = DefaultMediaSourceFactory(
            DefaultDataSource.Factory(context, httpDataSourceFactory),
        )

        val created = ExoPlayer.Builder(
            context,
            DefaultRenderersFactory(context)
                .setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_OFF)
                .setEnableDecoderFallback(true),
        )
            .setMediaSourceFactory(mediaSourceFactory)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .build(),
                true,
            )
            .setHandleAudioBecomingNoisy(true)
            .build()

        created.addListener(playerListener)
        exoPlayer = created
        return created
    }

    val playerOrNull: ExoPlayer?
        get() = exoPlayer

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _state.update { it.copy(isPlaying = isPlaying) }
            if (isPlaying) {
                attachAudioFxIfReady(exoPlayer?.audioSessionId ?: 0)
                startProgressLoop()
            } else {
                persistCurrentPosition()
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            val buffering = playbackState == Player.STATE_BUFFERING
            val duration = exoPlayer?.duration?.coerceAtLeast(0L) ?: 0L
            _state.update {
                it.copy(
                    isBuffering = buffering,
                    durationMs = if (duration > 0) duration else it.durationMs,
                    errorMessage = if (playbackState == Player.STATE_READY) null else it.errorMessage,
                )
            }
            if (playbackState == Player.STATE_ENDED) {
                persistCurrentPosition()
                if (!_state.value.repeatOne && _state.value.queueIndex < _state.value.queue.lastIndex) {
                    playNext()
                }
            }
        }

        override fun onAudioSessionIdChanged(audioSessionId: Int) {
            attachAudioFxIfReady(audioSessionId)
        }

        override fun onVideoSizeChanged(videoSize: VideoSize) {
            _state.update {
                it.copy(videoWidth = videoSize.width, videoHeight = videoSize.height)
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            val friendlyMessage = when (val cause = error.cause) {
                is HttpDataSource.InvalidResponseCodeException -> when (cause.responseCode) {
                    403 -> "Access denied (HTTP 403). This stream URL blocked playback."
                    404 -> "Stream not found (HTTP 404). Please verify the link."
                    else -> "Server returned HTTP ${cause.responseCode}."
                }
                is HttpDataSource.HttpDataSourceException ->
                    "Network error while loading stream. Check your connection."
                else -> error.localizedMessage ?: "Unable to play this media stream."
            }
            _state.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    errorMessage = friendlyMessage,
                )
            }
        }
    }

    private fun attachAudioFxIfReady(sessionId: Int) {
        if (sessionId > 0 && _state.value.isPlaying) {
            audioFx.attachToSession(sessionId)
            audioFx.applySettings(cachedEqEnabled, cachedBands, cachedBass, cachedVirt, cachedLoudness)
        }
    }

    fun playMedia(
        media: ActiveMedia,
        queue: List<ActiveMedia> = listOf(media),
        openFullscreen: Boolean = !media.isAudioOnly,
        defaultSpeed: Float = 1.0f,
    ) {
        val index = queue.indexOfFirst { it.id == media.id }.coerceAtLeast(0)
        val cues = when {
            !media.localSubtitleUri.isNullOrBlank() ->
                SubtitleParser.loadFromUri(context, Uri.parse(media.localSubtitleUri))
            !media.inlineSrtText.isNullOrBlank() ->
                SubtitleParser.parse(media.inlineSrtText, "embedded.srt")
            else -> emptyList()
        }
        val subName = when {
            !media.localSubtitleUri.isNullOrBlank() -> Uri.parse(media.localSubtitleUri).lastPathSegment?.substringAfterLast('/') ?: "External"
            !media.inlineSrtText.isNullOrBlank() -> "Built-in SRT"
            else -> null
        }

        _state.update {
            it.copy(
                activeMedia = media,
                queue = queue,
                queueIndex = index,
                positionMs = media.resumePositionMs,
                durationMs = 0L,
                isBuffering = true,
                subtitleCues = cues,
                activeCueText = SubtitleParser.findActiveCue(cues, media.resumePositionMs)?.text,
                subtitleName = subName,
                isPlayerFullscreen = openFullscreen,
                isFloatingMiniActive = !openFullscreen,
                playbackSpeed = defaultSpeed,
                errorMessage = null,
            )
        }

        val player = ensurePlayer()
        val mediaItemBuilder = MediaItem.Builder()
            .setMediaId(media.id)
            .setUri(media.uriString)
        if (media.uriString.contains(".m3u8", ignoreCase = true)) {
            mediaItemBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
        } else if (media.uriString.contains(".mpd", ignoreCase = true)) {
            mediaItemBuilder.setMimeType(MimeTypes.APPLICATION_MPD)
        }
        val mediaItem = mediaItemBuilder.build()

        player.setMediaItem(mediaItem, media.resumePositionMs.coerceAtLeast(0L))
        player.setPlaybackSpeed(defaultSpeed)
        player.prepare()
        player.play()
        startProgressLoop()
    }

    fun togglePlayPause() {
        val player = exoPlayer ?: return
        if (player.isPlaying) {
            player.pause()
        } else {
            if (player.playbackState == Player.STATE_ENDED) {
                player.seekTo(0L)
            }
            player.play()
        }
    }

    fun seekTo(positionMs: Long) {
        val player = exoPlayer ?: return
        val max = _state.value.durationMs.takeIf { it > 0L } ?: Long.MAX_VALUE
        val target = positionMs.coerceIn(0L, max)
        player.seekTo(target)
        val cue = SubtitleParser.findActiveCue(_state.value.subtitleCues, target)?.text
        _state.update { it.copy(positionMs = target, activeCueText = cue) }
    }

    fun seekBy(deltaMs: Long) {
        val player = exoPlayer ?: return
        seekTo(player.currentPosition + deltaMs)
    }

    fun seekToNextSubtitle(): Boolean {
        val player = exoPlayer ?: return false
        val target = SubtitleParser.findNextCueStart(_state.value.subtitleCues, player.currentPosition)
            ?: return false
        seekTo(target)
        return true
    }

    fun seekToPrevSubtitle(): Boolean {
        val player = exoPlayer ?: return false
        val target = SubtitleParser.findPrevCueStart(_state.value.subtitleCues, player.currentPosition)
            ?: return false
        seekTo(target)
        return true
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.25f, 3.0f)
        exoPlayer?.setPlaybackSpeed(clamped)
        _state.update { it.copy(playbackSpeed = clamped) }
    }

    fun cycleScaleMode() {
        val modes = VideoScaleMode.entries
        val next = modes[(_state.value.scaleMode.ordinal + 1) % modes.size]
        _state.update { it.copy(scaleMode = next) }
    }

    fun setScaleMode(mode: VideoScaleMode) {
        _state.update { it.copy(scaleMode = mode) }
    }

    fun toggleRepeatOne() {
        val next = !_state.value.repeatOne
        exoPlayer?.repeatMode = if (next) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
        _state.update { it.copy(repeatOne = next) }
    }

    fun toggleShuffle() {
        _state.update { it.copy(shuffleEnabled = !it.shuffleEnabled) }
    }

    fun toggleMute() {
        val next = !_state.value.isMuted
        exoPlayer?.volume = if (next) 0f else 1f
        _state.update { it.copy(isMuted = next) }
    }

    fun toggleSubtitles() {
        _state.update { it.copy(subtitleEnabled = !it.subtitleEnabled) }
    }

    fun loadExternalSubtitle(uri: Uri, displayName: String? = null) {
        scope.launch {
            val cues = SubtitleParser.loadFromUri(context, uri, displayName.orEmpty())
            val pos = exoPlayer?.currentPosition ?: 0L
            val active = SubtitleParser.findActiveCue(cues, pos)?.text
            _state.update {
                it.copy(
                    subtitleCues = cues,
                    activeCueText = active,
                    subtitleEnabled = true,
                    subtitleName = displayName ?: uri.lastPathSegment?.substringAfterLast('/') ?: "Subtitle",
                )
            }
        }
    }

    fun setDecoderLabel(label: String) {
        _state.update { it.copy(decoderLabel = label) }
    }

    fun openFullscreenPlayer() {
        _state.update { it.copy(isPlayerFullscreen = true, isFloatingMiniActive = false) }
    }

    fun minimizeToFloating() {
        _state.update { it.copy(isPlayerFullscreen = false, isFloatingMiniActive = it.activeMedia != null) }
    }

    fun closePlayer() {
        persistCurrentPosition()
        exoPlayer?.stop()
        exoPlayer?.clearMediaItems()
        progressJob?.cancel()
        _state.update { PlaybackUiState(decoderLabel = it.decoderLabel) }
    }

    fun playNext() {
        val queue = _state.value.queue
        if (queue.isEmpty()) return
        val nextIndex = if (_state.value.shuffleEnabled && queue.size > 1) {
            queue.indices.filter { it != _state.value.queueIndex }.random()
        } else {
            (_state.value.queueIndex + 1) % queue.size
        }
        val current = _state.value
        playMedia(queue[nextIndex], queue, openFullscreen = current.isPlayerFullscreen, defaultSpeed = current.playbackSpeed)
    }

    fun playPrevious() {
        val pos = exoPlayer?.currentPosition ?: 0L
        if (pos > 4000L) {
            seekTo(0L)
            return
        }
        val queue = _state.value.queue
        if (queue.isEmpty()) return
        val prevIndex = if (_state.value.queueIndex - 1 < 0) queue.lastIndex else _state.value.queueIndex - 1
        val current = _state.value
        playMedia(queue[prevIndex], queue, openFullscreen = current.isPlayerFullscreen, defaultSpeed = current.playbackSpeed)
    }

    fun applyAudioEffects(
        enabled: Boolean,
        bandsMb: List<Int>,
        bassBoost: Int,
        virtualizer: Int,
        loudnessGainMb: Int,
    ) {
        cachedEqEnabled = enabled
        cachedBands = bandsMb
        cachedBass = bassBoost
        cachedVirt = virtualizer
        cachedLoudness = loudnessGainMb
        val sessionId = exoPlayer?.audioSessionId ?: 0
        if (sessionId > 0 && _state.value.isPlaying) {
            audioFx.attachToSession(sessionId)
            audioFx.applySettings(enabled, bandsMb, bassBoost, virtualizer, loudnessGainMb)
        }
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                val player = exoPlayer ?: break
                val pos = player.currentPosition.coerceAtLeast(0L)
                val buffered = player.bufferedPosition.coerceAtLeast(0L)
                val dur = player.duration.coerceAtLeast(0L)
                val current = _state.value
                val cue = if (current.subtitleEnabled) {
                    SubtitleParser.findActiveCue(current.subtitleCues, pos)?.text
                } else {
                    null
                }
                _state.update {
                    it.copy(
                        positionMs = pos,
                        bufferedMs = buffered,
                        durationMs = if (dur > 0) dur else it.durationMs,
                        activeCueText = cue,
                    )
                }
                val now = System.currentTimeMillis()
                if (player.isPlaying && now - lastPersistAtMs > 5000L) {
                    persistCurrentPosition()
                }
                delay(200L)
            }
        }
    }

    private fun persistCurrentPosition() {
        val active = _state.value.activeMedia ?: return
        val pos = exoPlayer?.currentPosition?.coerceAtLeast(0L) ?: 0L
        val dur = exoPlayer?.duration?.coerceAtLeast(0L) ?: 0L
        if (pos > 1000L) {
            lastPersistAtMs = System.currentTimeMillis()
            onPersistProgress(active.id, pos, dur)
        }
    }

    fun release() {
        persistCurrentPosition()
        progressJob?.cancel()
        audioFx.release()
        exoPlayer?.release()
        exoPlayer = null
    }
}
