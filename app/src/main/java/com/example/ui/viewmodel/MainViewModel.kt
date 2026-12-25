package com.example.ui.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.NovaPlayApp
import com.example.data.local.DownloadEntity
import com.example.data.local.EqPresetEntity
import com.example.data.local.MediaItemEntity
import com.example.data.local.MediaKind
import com.example.data.local.NetworkServerEntity
import com.example.data.local.PlayerPreferences
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistItemCrossRef
import com.example.data.local.WatchlistEntity
import com.example.data.model.CatalogCategory
import com.example.data.model.CuratedCatalog
import com.example.data.model.ShortDramaItem
import com.example.data.model.StreamAudioTrack
import com.example.data.model.StreamTitle
import com.example.media.ActiveMedia
import com.example.media.CastDeviceItem
import com.example.media.MediaDownloader
import com.example.media.PlaybackUiState
import com.example.media.TrimResult
import com.example.media.VideoTrimmer
import com.example.ui.screens.HubModalKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

enum class MainTab(val route: String, val label: String) {
    LOCAL("local", "Local"),
    VIDEO("video", "Video"),
    FATAFAT("fatafat", "Fatafat"),
    SEARCH("search", "Search"),
    DOWNLOADS("downloads", "Downloads"),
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

data class StorageStats(
    val cacheBytes: Long = 0L,
    val downloadsBytes: Long = 0L,
    val clipsBytes: Long = 0L,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val container: AppContainer = (application as NovaPlayApp).container
    private val repo = container.repository
    private val prefsRepo = container.preferences
    val playback = container.playbackController
    val castController = container.castController

    private val _selectedTab = MutableStateFlow(MainTab.LOCAL)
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

    private val _showHub = MutableStateFlow(false)
    val showHub: StateFlow<Boolean> = _showHub.asStateFlow()

    private val _showSettings = MutableStateFlow(false)
    val showSettings: StateFlow<Boolean> = _showSettings.asStateFlow()

    private val _showMusicOverlay = MutableStateFlow(false)
    val showMusicOverlay: StateFlow<Boolean> = _showMusicOverlay.asStateFlow()

    private val _showStudioOverlay = MutableStateFlow(false)
    val showStudioOverlay: StateFlow<Boolean> = _showStudioOverlay.asStateFlow()

    private val _showCastSheet = MutableStateFlow(false)
    val showCastSheet: StateFlow<Boolean> = _showCastSheet.asStateFlow()

    private val _activeHubModal = MutableStateFlow<HubModalKind?>(null)
    val activeHubModal: StateFlow<HubModalKind?> = _activeHubModal.asStateFlow()

    private val _storageStats = MutableStateFlow(StorageStats())
    val storageStats: StateFlow<StorageStats> = _storageStats.asStateFlow()

    val playbackState: StateFlow<PlaybackUiState> = playback.state
    val castDevices: StateFlow<List<CastDeviceItem>> = castController.devices
    val activeCastRoute: StateFlow<String?> = castController.activeRouteName

    val preferences: StateFlow<PlayerPreferences> = prefsRepo.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlayerPreferences())

    val localVideos: StateFlow<List<MediaItemEntity>> = repo.videos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val localAudio: StateFlow<List<MediaItemEntity>> = repo.audioTracks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val privateMedia: StateFlow<List<MediaItemEntity>> = repo.privateMedia
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recycleBin: StateFlow<List<MediaItemEntity>> = repo.recycleBin
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNonDeletedMedia: StateFlow<List<MediaItemEntity>> = repo.allNonDeleted
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentlyPlayed: StateFlow<List<MediaItemEntity>> = repo.recentlyPlayed
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<List<MediaItemEntity>> = repo.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val watchlist: StateFlow<List<WatchlistEntity>> = repo.watchlist
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val eqPresets: StateFlow<List<EqPresetEntity>> = repo.eqPresets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playlists: StateFlow<List<PlaylistEntity>> = repo.playlists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playlistItems: StateFlow<List<PlaylistItemCrossRef>> = repo.playlistItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloads: StateFlow<List<DownloadEntity>> = repo.downloads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val networkServers: StateFlow<List<NetworkServerEntity>> = repo.networkServers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var defaultTabApplied = false

    init {
        viewModelScope.launch {
            prefsRepo.preferencesFlow.collect { p ->
                if (!defaultTabApplied && p.makeVideosDefault) {
                    _selectedTab.value = MainTab.VIDEO
                    defaultTabApplied = true
                }
                playback.setDecoderLabel(p.decoderMode)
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

    fun openHub() {
        _showHub.value = true
    }

    fun closeHub() {
        _showHub.value = false
    }

    fun openSettings() {
        _showSettings.value = true
    }

    fun closeSettings() {
        _showSettings.value = false
    }

    fun openMusicOverlay() {
        _showMusicOverlay.value = true
    }

    fun closeMusicOverlay() {
        _showMusicOverlay.value = false
    }

    fun openStudioOverlay() {
        _showStudioOverlay.value = true
    }

    fun closeStudioOverlay() {
        _showStudioOverlay.value = false
    }

    fun openHubModal(kind: HubModalKind) {
        if (kind == HubModalKind.CLEANER) refreshStorageStats()
        _activeHubModal.value = kind
    }

    fun closeHubModal() {
        _activeHubModal.value = null
    }

    fun openCastSheet() {
        castController.startDiscovery()
        _showCastSheet.value = true
    }

    fun closeCastSheet() {
        _showCastSheet.value = false
    }

    fun refreshCastDevices() {
        castController.refreshRoutes()
    }

    fun selectCastDevice(device: CastDeviceItem) {
        val ok = castController.selectRouteByName(device.name)
        _snackbarMessage.value = if (ok) "Casting to ${device.name}" else "Unable to connect to ${device.name}"
    }

    fun disconnectCast() {
        castController.disconnectCast()
        _snackbarMessage.value = "Disconnected from Cast device"
    }

    fun openSystemCastSettings() {
        castController.openSystemCastSettings()
    }

    fun refreshStorageStats() {
        viewModelScope.launch(Dispatchers.IO) {
            _storageStats.value = StorageStats(
                cacheBytes = repo.getAppCacheBytes(),
                downloadsBytes = repo.getDownloadsStorageBytes(),
                clipsBytes = repo.getClipsStorageBytes(),
            )
        }
    }

    fun resumeLastOrFeatured() {
        val recent = recentlyPlayed.value.firstOrNull()
        if (recent != null) {
            playLocalMedia(recent, openFullscreen = true)
        } else {
            val active = playbackState.value.activeMedia
            if (active != null) {
                playback.openFullscreenPlayer()
            } else {
                playCatalogStream(CuratedCatalog.streams.first())
            }
        }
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
            val saved = repo.importMediaUri(uri, MediaKind.VIDEO, folderLabel = "Videos")
            _snackbarMessage.value = "Added \"${saved.title}\" to Videos"
            if (playImmediately) playLocalMedia(saved, openFullscreen = true)
        }
    }

    fun importAudioUri(uri: Uri, playImmediately: Boolean = false) {
        viewModelScope.launch {
            val saved = repo.importMediaUri(uri, MediaKind.AUDIO, folderLabel = "Music")
            _snackbarMessage.value = "Added \"${saved.title}\" to Music"
            if (playImmediately) playLocalMedia(saved, openFullscreen = false)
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

    fun startDownload(title: String, url: String) {
        if (!url.trim().startsWith("http://", ignoreCase = true) &&
            !url.trim().startsWith("https://", ignoreCase = true)
        ) {
            _snackbarMessage.value = "Enter a valid HTTP or HTTPS direct media URL."
            return
        }
        viewModelScope.launch {
            _snackbarMessage.value = "Starting download..."
            val res = MediaDownloader.downloadToAppStorage(getApplication(), repo, title, url)
            res.onSuccess {
                _snackbarMessage.value = "Downloaded & saved to Downloads folder"
                refreshStorageStats()
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Download failed"
            }
        }
    }

    fun playDownload(entity: DownloadEntity) {
        if (entity.localPath.isBlank()) return
        val file = File(entity.localPath)
        if (!file.exists()) {
            _snackbarMessage.value = "Downloaded file is missing."
            return
        }
        val active = ActiveMedia(
            id = entity.id,
            title = entity.title,
            subtitle = "Offline Download",
            uriString = Uri.fromFile(file).toString(),
            isAudioOnly = entity.mimeType.startsWith("audio/"),
            qualityLabel = "OFFLINE",
        )
        playback.playMedia(active, listOf(active), openFullscreen = !active.isAudioOnly, defaultSpeed = preferences.value.defaultPlaybackSpeed)
    }

    fun deleteDownload(entity: DownloadEntity) {
        viewModelScope.launch {
            repo.deleteDownload(entity)
            refreshStorageStats()
            _snackbarMessage.value = "Deleted \"${entity.title}\""
        }
    }

    fun attachSubtitleToActive(uri: Uri) {
        val active = playbackState.value.activeMedia
        playback.loadExternalSubtitle(uri)
        if (active != null && (active.id.startsWith("local_") || active.id.startsWith("tree_"))) {
            viewModelScope.launch { repo.attachSubtitle(active.id, uri) }
        }
        _snackbarMessage.value = "Subtitle track loaded"
    }

    fun toggleFavoriteMedia(item: MediaItemEntity) = viewModelScope.launch { repo.toggleFavorite(item) }
    fun moveToPrivate(item: MediaItemEntity) = viewModelScope.launch {
        repo.setPrivate(item.id, true)
        _snackbarMessage.value = "Moved \"${item.title}\" to Private Folder"
    }
    fun unlockFromPrivate(item: MediaItemEntity) = viewModelScope.launch {
        repo.setPrivate(item.id, false)
        _snackbarMessage.value = "Restored \"${item.title}\" from Private Folder"
    }
    fun moveToRecycleBin(item: MediaItemEntity) = viewModelScope.launch {
        repo.moveToRecycleBin(item.id)
        refreshStorageStats()
        _snackbarMessage.value = "Moved \"${item.title}\" to Recycle Bin"
    }
    fun restoreFromRecycleBin(item: MediaItemEntity) = viewModelScope.launch {
        repo.restoreFromRecycleBin(item.id)
        _snackbarMessage.value = "Restored \"${item.title}\""
    }
    fun deleteMediaPermanently(item: MediaItemEntity) = viewModelScope.launch {
        repo.deleteMediaPermanently(item.id)
        refreshStorageStats()
    }
    fun emptyRecycleBin() = viewModelScope.launch {
        repo.emptyRecycleBin()
        refreshStorageStats()
        _snackbarMessage.value = "Recycle Bin emptied"
    }
    fun clearAppCache() = viewModelScope.launch {
        repo.clearAppCache()
        refreshStorageStats()
        _snackbarMessage.value = "Temporary cache cleared"
    }
    fun renameMedia(item: MediaItemEntity, newTitle: String) = viewModelScope.launch {
        repo.renameMedia(item.id, newTitle)
    }

    // Playlists
    fun createPlaylist(name: String) = viewModelScope.launch {
        repo.createPlaylist(name)
        _snackbarMessage.value = "Created playlist \"$name\""
    }
    fun deletePlaylist(id: String) = viewModelScope.launch { repo.deletePlaylist(id) }
    fun addItemToPlaylist(playlistId: String, mediaId: String) = viewModelScope.launch {
        repo.addItemToPlaylist(playlistId, mediaId)
        _snackbarMessage.value = "Added to playlist"
    }
    fun createPlaylistAndAdd(name: String, mediaId: String) = viewModelScope.launch {
        val pl = repo.createPlaylist(name)
        repo.addItemToPlaylist(pl.id, mediaId)
        _snackbarMessage.value = "Added to \"$name\""
    }

    // Network Servers
    fun addNetworkServer(label: String, protocol: String, hostUrl: String) = viewModelScope.launch {
        repo.addNetworkServer(label, protocol, hostUrl)
        _snackbarMessage.value = "Saved $protocol server"
    }
    fun deleteNetworkServer(id: String) = viewModelScope.launch { repo.deleteNetworkServer(id) }

    fun toggleWatchlist(stream: StreamTitle) {
        val saved = watchlist.value.any { it.catalogId == stream.id }
        viewModelScope.launch {
            repo.toggleWatchlist(stream.id, stream.title, saved)
            _snackbarMessage.value = if (saved) "Removed from Watchlist" else "Saved to Watchlist"
        }
    }

    // Share Helper
    fun shareMedia(item: MediaItemEntity) {
        val app = getApplication<Application>()
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, item.title)
            putExtra(Intent.EXTRA_TEXT, "${item.title}\n${item.uriString}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            app.startActivity(
                Intent.createChooser(shareIntent, "Share via File Transfer").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }

    fun shareAppInfo() {
        val app = getApplication<Application>()
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "Check out NovaPlay — modern OLED video & music player.")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            app.startActivity(
                Intent.createChooser(shareIntent, "Share / File Transfer").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }

    // Preferences
    fun setDarkTheme(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setAppThemeKey(if (enabled) "oled_blue" else "light")
    }
    fun setAppThemeKey(key: String) = viewModelScope.launch { prefsRepo.setAppThemeKey(key) }
    fun setAppLanguage(lang: String) = viewModelScope.launch { prefsRepo.setAppLanguage(lang) }
    fun setListViewMode(mode: String) = viewModelScope.launch { prefsRepo.setListViewMode(mode) }
    fun toggleListViewMode() = viewModelScope.launch {
        val next = if (preferences.value.listViewMode == "GRID") "LIST" else "GRID"
        prefsRepo.setListViewMode(next)
    }
    fun setListSortBy(sortBy: String) = viewModelScope.launch { prefsRepo.setListSortBy(sortBy) }
    fun setShowFileExtensions(show: Boolean) = viewModelScope.launch { prefsRepo.setShowFileExtensions(show) }
    fun setNightMode(enabled: Boolean) = viewModelScope.launch { prefsRepo.setNightMode(enabled) }
    fun setNightModeWarmth(value: Float) = viewModelScope.launch { prefsRepo.setNightModeWarmth(value) }
    fun setSubtitleStyle(sizeSp: Float, offsetDp: Float, bgOpacity: Float) =
        viewModelScope.launch { prefsRepo.setSubtitleStyle(sizeSp, offsetDp, bgOpacity) }
    fun setDefaultSpeed(speed: Float) = viewModelScope.launch { prefsRepo.setDefaultSpeed(speed) }
    fun setDoubleTapSeekSec(sec: Int) = viewModelScope.launch { prefsRepo.setDoubleTapSeekSec(sec) }
    fun setKeepScreenOn(enabled: Boolean) = viewModelScope.launch { prefsRepo.setKeepScreenOn(enabled) }
    fun setRememberBrightness(enabled: Boolean) = viewModelScope.launch { prefsRepo.setRememberBrightness(enabled) }
    fun setHwAcceleration(enabled: Boolean) = viewModelScope.launch { prefsRepo.setHwAcceleration(enabled) }
    fun setDecoderMode(mode: String) = viewModelScope.launch { prefsRepo.setDecoderMode(mode) }
    fun setFrameDropEnabled(enabled: Boolean) = viewModelScope.launch { prefsRepo.setFrameDropEnabled(enabled) }
    fun setAutoResume(enabled: Boolean) = viewModelScope.launch { prefsRepo.setAutoResume(enabled) }
    fun setGestureHints(enabled: Boolean) = viewModelScope.launch { prefsRepo.setGestureHints(enabled) }
    fun setAvSyncOffset(ms: Int) = viewModelScope.launch { prefsRepo.setAvSyncOffset(ms) }
    fun setPrivatePin(pin: String) = viewModelScope.launch {
        prefsRepo.setPrivatePin(pin)
        _snackbarMessage.value = "Private Folder PIN enabled"
    }
    fun setPopupConfig(width: Float, opacity: Float, autoPip: Boolean) =
        viewModelScope.launch { prefsRepo.setPopupConfig(width, opacity, autoPip) }
    fun setDebugHudEnabled(enabled: Boolean) = viewModelScope.launch { prefsRepo.setDebugHudEnabled(enabled) }
    fun setCrashDiagnosticsEnabled(enabled: Boolean) = viewModelScope.launch { prefsRepo.setCrashDiagnosticsEnabled(enabled) }
    fun setMakeVideosDefault(enabled: Boolean) = viewModelScope.launch { prefsRepo.setMakeVideosDefault(enabled) }

    fun saveAudioSettings(
        enabled: Boolean,
        presetName: String,
        bands: List<Int>,
        bassBoost: Int,
        virtualizer: Int,
        loudnessGainMb: Int,
    ) = viewModelScope.launch {
        prefsRepo.saveAudioSettings(enabled, presetName, bands, bassBoost, virtualizer, loudnessGainMb)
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
                _snackbarMessage.value = if (trimmed.audioOnly) "Audio extracted (.m4a) & saved to Music" else "Trimmed clip saved to Nova Studio"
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
