package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.NovaPlayApp
import com.example.data.local.EqPresetEntity
import com.example.data.local.MediaItemEntity
import com.example.data.local.MediaKind
import com.example.data.local.PlayerPreferences
import com.example.data.local.WatchlistEntity
import com.example.data.model.CatalogCategory
import com.example.data.model.CuratedCatalog
import com.example.data.model.ShortDramaItem
import com.example.data.model.StreamAudioTrack
import com.example.data.model.StreamTitle
import com.example.media.ActiveMedia
import com.example.media.PlaybackUiState
import com.example.media.TrimResult
import com.example.media.VideoTrimmer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab(val route: String, val label: String) {
    DISCOVER("discover", "Discover"),
    SHORTS("shorts", "Shorts"),
    LIBRARY("library", "Library"),
    MUSIC("music", "Music"),
    STUDIO("studio", "Studio"),
}

data class TrimUiState(
    val sourceUri: Uri? = null,
    val sourceTitle: String = "",
    val sourceDurationMs: Long = 0L,
    val startMs: Long = 0L,
    val endMs: Long = 15_000L,
    val audioOnly: Boolean = false,
    val isProcessing: Boolean = false,
    val lastResult: TrimResult? = null,
    val error: String? = null,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val container: AppContainer = (application as NovaPlayApp).container
    private val repo = container.repository
    private val prefsRepo = container.preferences
    val playback = container.playbackController

    private val _selectedTab = MutableStateFlow(MainTab.DISCOVER)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _selectedCategory = MutableStateFlow(CatalogCategory.ALL)
    val selectedCategory: StateFlow<CatalogCategory> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _detailStream = MutableStateFlow<StreamTitle?>(null)
    val detailStream: StateFlow<StreamTitle?> = _detailStream.asStateFlow()

    private val _likedShorts = MutableStateFlow<Set<String>>(emptySet())
    val likedShorts: StateFlow<Set<String>> = _likedShorts.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _trimState = MutableStateFlow(TrimUiState())
    val trimState: StateFlow<TrimUiState> = _trimState.asStateFlow()

    val playbackState: StateFlow<PlaybackUiState> = playback.state

    val preferences: StateFlow<PlayerPreferences> = prefsRepo.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlayerPreferences())

    val localVideos: StateFlow<List<MediaItemEntity>> = repo.videos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val localAudio: StateFlow<List<MediaItemEntity>> = repo.audioTracks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentlyPlayed: StateFlow<List<MediaItemEntity>> = repo.recentlyPlayed
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<List<MediaItemEntity>> = repo.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val watchlist: StateFlow<List<WatchlistEntity>> = repo.watchlist
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val eqPresets: StateFlow<List<EqPresetEntity>> = repo.eqPresets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            prefsRepo.preferencesFlow.collect { p ->
                playback.setHwDecoderLabel(p.hwAccelerationEnabled)
                playback.applyAudioEffects(
                    enabled = p.eqEnabled,
                    bandsMb = p.eqBands,
                    bassBoost = p.bassBoostStrength,
                    virtualizer = p.virtualizerStrength,
                    loudnessGainMb = p.loudnessGainMb,
                )
            }
        }
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun selectCategory(category: CatalogCategory) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun openStreamDetail(stream: StreamTitle) {
        _detailStream.value = stream
    }

    fun closeStreamDetail() {
        _detailStream.value = null
    }

    fun toggleShortLike(id: String) {
        _likedShorts.update { current -> if (id in current) current - id else current + id }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun postMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun playCatalogStream(stream: StreamTitle, episodeIndex: Int? = null) {
        val ep = episodeIndex?.let { stream.episodes.getOrNull(it) }
        val url = ep?.streamUrl ?: stream.streamUrl
        val displayTitle = if (ep != null) "${stream.title} • E${ep.number}: ${ep.title}" else stream.title
        val active = ActiveMedia(
            id = if (ep != null) "${stream.id}_ep${ep.number}" else stream.id,
            title = displayTitle,
            subtitle = "${stream.genre} • ${stream.language}",
            uriString = url,
            isAudioOnly = false,
            artworkRes = stream.artworkRes,
            inlineSrtText = stream.sampleSrt,
            qualityLabel = stream.qualityBadge,
        )
        playback.playMedia(active, listOf(active), openFullscreen = true, defaultSpeed = preferences.value.defaultPlaybackSpeed)
        _detailStream.value = null
    }

    fun playShortDrama(item: ShortDramaItem) {
        val queue = CuratedCatalog.shortDramas.map {
            ActiveMedia(
                id = it.id,
                title = "${it.seriesTitle} (${it.episodeLabel})",
                subtitle = it.genre,
                uriString = it.streamUrl,
                isAudioOnly = false,
                artworkRes = it.posterRes,
                inlineSrtText = it.sampleSrt,
                qualityLabel = "9:16 HD",
            )
        }
        val target = queue.firstOrNull { it.id == item.id } ?: queue.first()
        playback.playMedia(target, queue, openFullscreen = true, defaultSpeed = preferences.value.defaultPlaybackSpeed)
    }

    fun playLocalMedia(item: MediaItemEntity, openFullscreen: Boolean = item.kind != MediaKind.AUDIO.name) {
        val queueSource = if (item.kind == MediaKind.AUDIO.name) localAudio.value else localVideos.value
        val queue = queueSource.map { it.toActiveMedia() }.ifEmpty { listOf(item.toActiveMedia()) }
        val target = item.toActiveMedia(
            resumeMs = if (preferences.value.autoResumeEnabled) item.lastPositionMs else 0L,
        )
        playback.playMedia(target, queue, openFullscreen = openFullscreen, defaultSpeed = preferences.value.defaultPlaybackSpeed)
    }

    fun playDemoAudioTrack(track: StreamAudioTrack) {
        val queue = CuratedCatalog.demoStreamAudioTracks.map {
            ActiveMedia(
                id = it.id,
                title = it.title,
                subtitle = "${it.artist} • ${it.album}",
                uriString = it.streamUrl,
                isAudioOnly = true,
                artworkRes = it.artworkRes,
                qualityLabel = "HI-RES",
            )
        }
        val target = queue.firstOrNull { it.id == track.id } ?: queue.first()
        playback.playMedia(target, queue, openFullscreen = false, defaultSpeed = 1.0f)
    }

    fun importVideoUri(uri: Uri, playImmediately: Boolean = true) {
        viewModelScope.launch {
            val saved = repo.importMediaUri(uri, MediaKind.VIDEO, folderLabel = "Picked")
            _snackbarMessage.value = "Added \"${saved.title}\" to Library"
            if (playImmediately) {
                playLocalMedia(saved, openFullscreen = true)
            }
        }
    }

    fun importAudioUri(uri: Uri, playImmediately: Boolean = false) {
        viewModelScope.launch {
            val saved = repo.importMediaUri(uri, MediaKind.AUDIO, folderLabel = "Music")
            _snackbarMessage.value = "Added \"${saved.title}\" to Music"
            if (playImmediately) {
                playLocalMedia(saved, openFullscreen = false)
            }
        }
    }

    fun importFolderTree(treeUri: Uri) {
        viewModelScope.launch {
            _snackbarMessage.value = "Scanning selected folder..."
            val count = repo.importFolderTree(treeUri)
            _snackbarMessage.value = if (count > 0) "Linked $count media file(s)" else "No supported media found in folder"
        }
    }

    fun addNetworkStreamAndPlay(title: String, url: String) {
        if (!url.startsWith("http://", ignoreCase = true) &&
            !url.startsWith("https://", ignoreCase = true) &&
            !url.startsWith("rtsp://", ignoreCase = true)
        ) {
            _snackbarMessage.value = "Enter a valid HTTP, HTTPS, or RTSP stream link."
            return
        }
        viewModelScope.launch {
            val item = repo.addNetworkStream(title, url)
            _snackbarMessage.value = "Saved stream \"${item.title}\""
            playLocalMedia(item, openFullscreen = true)
        }
    }

    fun attachSubtitleToActive(uri: Uri) {
        val active = playbackState.value.activeMedia
        playback.loadExternalSubtitle(uri)
        if (active != null && (active.id.startsWith("local_") || active.id.startsWith("tree_"))) {
            viewModelScope.launch {
                repo.attachSubtitle(active.id, uri)
            }
        }
        _snackbarMessage.value = "Subtitle track loaded"
    }

    fun toggleFavoriteMedia(item: MediaItemEntity) {
        viewModelScope.launch { repo.toggleFavorite(item) }
    }

    fun deleteLocalMedia(item: MediaItemEntity) {
        viewModelScope.launch {
            repo.deleteMedia(item.id)
            _snackbarMessage.value = "Removed \"${item.title}\""
        }
    }

    fun toggleWatchlist(stream: StreamTitle) {
        val saved = watchlist.value.any { it.catalogId == stream.id }
        viewModelScope.launch {
            repo.toggleWatchlist(stream.id, stream.title, saved)
            _snackbarMessage.value = if (saved) "Removed from Watchlist" else "Saved to Watchlist"
        }
    }

    fun setDarkTheme(enabled: Boolean) = viewModelScope.launch { prefsRepo.setDarkTheme(enabled) }
    fun setNightMode(enabled: Boolean) = viewModelScope.launch { prefsRepo.setNightMode(enabled) }
    fun setNightModeWarmth(value: Float) = viewModelScope.launch { prefsRepo.setNightModeWarmth(value) }
    fun setSubtitleStyle(sizeSp: Float, offsetDp: Float, bgOpacity: Float) =
        viewModelScope.launch { prefsRepo.setSubtitleStyle(sizeSp, offsetDp, bgOpacity) }
    fun setDefaultSpeed(speed: Float) = viewModelScope.launch { prefsRepo.setDefaultSpeed(speed) }
    fun setHwAcceleration(enabled: Boolean) = viewModelScope.launch { prefsRepo.setHwAcceleration(enabled) }
    fun setAutoResume(enabled: Boolean) = viewModelScope.launch { prefsRepo.setAutoResume(enabled) }
    fun setAvSyncOffset(ms: Int) = viewModelScope.launch { prefsRepo.setAvSyncOffset(ms) }

    fun saveAudioSettings(
        enabled: Boolean,
        presetName: String,
        bands: List<Int>,
        bassBoost: Int,
        virtualizer: Int,
        loudnessGainMb: Int,
    ) {
        viewModelScope.launch {
            prefsRepo.saveAudioSettings(enabled, presetName, bands, bassBoost, virtualizer, loudnessGainMb)
        }
    }

    fun saveCustomEqPreset(name: String, bands: List<Int>, bassBoost: Int, virtualizer: Int) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repo.saveCustomEqPreset(name, bands, bassBoost, virtualizer)
            _snackbarMessage.value = "Saved preset \"$name\""
        }
    }

    // Video Trimmer Controls
    fun selectTrimSource(uri: Uri, title: String, durationMs: Long) {
        val safeDur = durationMs.coerceAtLeast(1000L)
        _trimState.value = TrimUiState(
            sourceUri = uri,
            sourceTitle = title,
            sourceDurationMs = safeDur,
            startMs = 0L,
            endMs = minOf(safeDur, 30_000L),
        )
    }

    fun selectLocalMediaForTrim(item: MediaItemEntity) {
        val dur = item.durationMs.takeIf { it > 0 } ?: 60_000L
        selectTrimSource(Uri.parse(item.uriString), item.title, dur)
    }

    fun updateTrimRange(startMs: Long, endMs: Long) {
        _trimState.update { it.copy(startMs = startMs, endMs = endMs, error = null) }
    }

    fun setTrimAudioOnly(audioOnly: Boolean) {
        _trimState.update { it.copy(audioOnly = audioOnly, error = null) }
    }

    fun runVideoTrim() {
        val current = _trimState.value
        val uri = current.sourceUri
        if (uri == null) {
            _trimState.update { it.copy(error = "Pick a local video first.") }
            return
        }
        viewModelScope.launch {
            _trimState.update { it.copy(isProcessing = true, error = null, lastResult = null) }
            val result = VideoTrimmer.trimToFile(
                context = getApplication(),
                sourceUri = uri,
                startMs = current.startMs,
                endMs = current.endMs,
                audioOnly = current.audioOnly,
                outputName = current.sourceTitle,
            )
            result.onSuccess { trimmed ->
                val kind = if (trimmed.audioOnly) MediaKind.AUDIO else MediaKind.VIDEO
                repo.importMediaUri(Uri.fromFile(trimmed.outputFile), kind, folderLabel = "Nova Studio")
                _trimState.update { it.copy(isProcessing = false, lastResult = trimmed) }
                _snackbarMessage.value = if (trimmed.audioOnly) "Audio extracted (.m4a) & saved to Music" else "Trimmed clip saved to Library"
            }.onFailure { err ->
                _trimState.update {
                    it.copy(
                        isProcessing = false,
                        error = err.localizedMessage ?: "Export failed. Try another local MP4 file.",
                    )
                }
            }
        }
    }

    private fun MediaItemEntity.toActiveMedia(resumeMs: Long = lastPositionMs): ActiveMedia =
        ActiveMedia(
            id = id,
            title = title,
            subtitle = artistOrSubtitle.ifBlank { folderName },
            uriString = uriString,
            isAudioOnly = kind == MediaKind.AUDIO.name,
            localSubtitleUri = subtitleUriString,
            resumePositionMs = resumeMs,
            qualityLabel = resolutionLabel,
        )
}
