package com.example

import android.app.PictureInPictureParams
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.CastSheet
import com.example.ui.components.FloatingMiniPlayerBar
import com.example.ui.components.StreamUrlDialog
import com.example.ui.player.FullscreenVideoPlayer
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.FoldersScreen
import com.example.ui.screens.HubScreen
import com.example.ui.screens.HubVaultModalHost
import com.example.ui.screens.MusicScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShortsScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NovaPlayTheme
import com.example.ui.viewmodel.MainTab
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()
    private val pipModeState = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        handleViewIntent(intent)

        setContent {
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()
            val isInPip by pipModeState
            val view = LocalView.current
            val isDark = prefs.darkTheme && prefs.appThemeKey != "light"

            SideEffect {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }

            NovaPlayTheme(themeKey = prefs.appThemeKey, darkTheme = isDark) {
                NovaPlayRoot(
                    viewModel = viewModel,
                    isInPipMode = isInPip,
                    onEnterPip = ::triggerPictureInPicture,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleViewIntent(intent)
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        pipModeState.value = isInPictureInPictureMode
    }

    private fun handleViewIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_VIEW) {
            val uri = intent.data ?: return
            val mime = intent.type.orEmpty()
            if (mime.startsWith("audio/")) {
                viewModel.importAudioUri(uri, playImmediately = true)
            } else {
                viewModel.importVideoUri(uri, playImmediately = true)
            }
        }
    }

    private fun triggerPictureInPicture() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val state = viewModel.playbackState.value
            val aspect = if (state.videoWidth > 0 && state.videoHeight > 0) {
                val ratio = state.videoWidth.toFloat() / state.videoHeight.toFloat()
                val clamped = ratio.coerceIn(0.45f, 2.35f)
                Rational((clamped * 1000).toInt(), 1000)
            } else {
                Rational(16, 9)
            }
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(aspect)
                .build()
            runCatching { enterPictureInPictureMode(params) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NovaPlayRoot(
    viewModel: MainViewModel,
    isInPipMode: Boolean,
    onEnterPip: () -> Unit,
) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val detailStream by viewModel.detailStream.collectAsStateWithLifecycle()
    val likedShorts by viewModel.likedShorts.collectAsStateWithLifecycle()
    val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val localVideos by viewModel.localVideos.collectAsStateWithLifecycle()
    val localAudio by viewModel.localAudio.collectAsStateWithLifecycle()
    val privateMedia by viewModel.privateMedia.collectAsStateWithLifecycle()
    val recycleBin by viewModel.recycleBin.collectAsStateWithLifecycle()
    val allNonDeleted by viewModel.allNonDeletedMedia.collectAsStateWithLifecycle()
    val recentlyPlayed by viewModel.recentlyPlayed.collectAsStateWithLifecycle()
    val watchlist by viewModel.watchlist.collectAsStateWithLifecycle()
    val eqPresets by viewModel.eqPresets.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val playlistItems by viewModel.playlistItems.collectAsStateWithLifecycle()
    val downloads by viewModel.downloads.collectAsStateWithLifecycle()
    val networkServers by viewModel.networkServers.collectAsStateWithLifecycle()
    val storageStats by viewModel.storageStats.collectAsStateWithLifecycle()
    val trimState by viewModel.trimState.collectAsStateWithLifecycle()
    val castDevices by viewModel.castDevices.collectAsStateWithLifecycle()
    val activeCastRoute by viewModel.activeCastRoute.collectAsStateWithLifecycle()
    val showHub by viewModel.showHub.collectAsStateWithLifecycle()
    val showSettings by viewModel.showSettings.collectAsStateWithLifecycle()
    val showMusicOverlay by viewModel.showMusicOverlay.collectAsStateWithLifecycle()
    val showStudioOverlay by viewModel.showStudioOverlay.collectAsStateWithLifecycle()
    val showCastSheet by viewModel.showCastSheet.collectAsStateWithLifecycle()
    val activeHubModal by viewModel.activeHubModal.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showStreamDialog by remember { mutableStateOf(false) }

    LaunchedEffect(snackbarMsg) {
        snackbarMsg?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    // Zero-permission Pickers (Photo Picker + SAF)
    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        uri?.let { viewModel.importVideoUri(it, playImmediately = true) }
    }

    val trimVideoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        uri?.let {
            viewModel.selectTrimSource(it, it.lastPathSegment?.substringAfterLast('/') ?: "Video", 90_000L)
            viewModel.openStudioOverlay()
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        uri?.let { viewModel.importAudioUri(it, playImmediately = true) }
    }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri ->
        uri?.let { viewModel.importFolderTree(it) }
    }

    val subtitlePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        uri?.let { viewModel.attachSubtitleToActive(it) }
    }

    // Back handler for secondary tabs when no overlay is open
    BackHandler(
        enabled = selectedTab != MainTab.LOCAL &&
            !playbackState.isPlayerFullscreen &&
            !showHub &&
            !showSettings &&
            !showMusicOverlay &&
            !showStudioOverlay,
    ) {
        viewModel.selectTab(MainTab.LOCAL)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                floatingActionButton = {
                    if (selectedTab == MainTab.LOCAL &&
                        !isInPipMode &&
                        !showHub &&
                        !showSettings &&
                        !showMusicOverlay &&
                        !showStudioOverlay &&
                        !playbackState.isPlayerFullscreen
                    ) {
                        FloatingActionButton(
                            onClick = { viewModel.resumeLastOrFeatured() },
                            shape = CircleShape,
                            containerColor = ElectricBlue,
                            contentColor = Color.White,
                            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                            modifier = Modifier
                                .padding(bottom = if (playbackState.isFloatingMiniActive) 74.dp else 4.dp)
                                .size(58.dp)
                                .testTag("folders_play_fab"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "Resume last video",
                                modifier = Modifier.size(32.dp),
                            )
                        }
                    }
                },
                bottomBar = {
                    if (!useNavRail && !isInPipMode) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = tab == selectedTab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = { Text(tab.label, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = Color.Transparent,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.route}"),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            top = innerPadding.calculateTopPadding(),
                            start = if (useNavRail) innerPadding.calculateLeftPadding(LayoutDirection.Ltr) else 0.dp,
                        ),
                ) {
                    if (useNavRail && !isInPipMode) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            MainTab.entries.forEach { tab ->
                                val selected = tab == selectedTab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = { Icon(tabIcon(tab, selected), contentDescription = tab.label) },
                                    label = { Text(tab.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    ),
                                    modifier = Modifier.testTag("rail_${tab.route}"),
                                )
                            }
                        }
                    }

                    val contentPadding = PaddingValues(
                        bottom = innerPadding.calculateBottomPadding() +
                            if (playbackState.isFloatingMiniActive && !playbackState.isPlayerFullscreen) 82.dp else 0.dp,
                    )

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        AnimatedContent(targetState = selectedTab, label = "tab_content") { tab ->
                            when (tab) {
                                MainTab.LOCAL -> FoldersScreen(
                                    videos = localVideos,
                                    recentlyPlayed = recentlyPlayed,
                                    downloadsCount = downloads.count { it.status == "COMPLETED" },
                                    playlists = playlists,
                                    listViewMode = prefs.listViewMode,
                                    listSortBy = prefs.listSortBy,
                                    isCastConnected = activeCastRoute != null,
                                    onToggleViewMode = viewModel::toggleListViewMode,
                                    onOpenCast = viewModel::openCastSheet,
                                    onOpenSearch = { viewModel.selectTab(MainTab.SEARCH) },
                                    onOpenHub = viewModel::openHub,
                                    onOpenPrivacy = { viewModel.openHubModal(com.example.ui.screens.HubModalKind.PRIVACY) },
                                    onOpenPlaylists = { viewModel.openHubModal(com.example.ui.screens.HubModalKind.PLAYLISTS) },
                                    onOpenMusic = viewModel::openMusicOverlay,
                                    onOpenTransfer = viewModel::shareAppInfo,
                                    onOpenCleaner = { viewModel.openHubModal(com.example.ui.screens.HubModalKind.CLEANER) },
                                    onPickVideo = {
                                        videoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly),
                                        )
                                    },
                                    onLinkFolder = { folderPickerLauncher.launch(null) },
                                    onOpenStreamDialog = { showStreamDialog = true },
                                    onPlayLocal = { viewModel.playLocalMedia(it, openFullscreen = true) },
                                    onPlayStream = { viewModel.playCatalogStream(it) },
                                    onPlayShort = viewModel::playShortDrama,
                                    onToggleFavorite = viewModel::toggleFavoriteMedia,
                                    onMoveToPrivate = viewModel::moveToPrivate,
                                    onAddToPlaylist = viewModel::addItemToPlaylist,
                                    onCreatePlaylistAndAdd = viewModel::createPlaylistAndAdd,
                                    onRenameVideo = viewModel::renameMedia,
                                    onTrimVideo = {
                                        viewModel.selectLocalMediaForTrim(it)
                                        viewModel.openStudioOverlay()
                                    },
                                    onShareVideo = viewModel::shareMedia,
                                    onMoveToRecycleBin = viewModel::moveToRecycleBin,
                                    contentBottomPadding = contentPadding,
                                )

                                MainTab.VIDEO -> DiscoverScreen(
                                    selectedCategory = selectedCategory,
                                    searchQuery = searchQuery,
                                    recentlyPlayed = recentlyPlayed,
                                    watchlist = watchlist,
                                    darkTheme = prefs.darkTheme,
                                    detailStream = detailStream,
                                    onSelectCategory = viewModel::selectCategory,
                                    onSearchQueryChange = viewModel::setSearchQuery,
                                    onToggleTheme = { viewModel.setDarkTheme(!prefs.darkTheme) },
                                    onPickLocalVideo = {
                                        videoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly),
                                        )
                                    },
                                    onOpenStreamDialog = { showStreamDialog = true },
                                    onJumpToShorts = { viewModel.selectTab(MainTab.FATAFAT) },
                                    onJumpToEqualizer = viewModel::openStudioOverlay,
                                    onPlayStream = viewModel::playCatalogStream,
                                    onOpenDetail = viewModel::openStreamDetail,
                                    onCloseDetail = viewModel::closeStreamDetail,
                                    onToggleWatchlist = viewModel::toggleWatchlist,
                                    onPlayLocal = { viewModel.playLocalMedia(it, openFullscreen = true) },
                                    contentBottomPadding = contentPadding,
                                )

                                MainTab.FATAFAT -> ShortsScreen(
                                    likedIds = likedShorts,
                                    onToggleLike = viewModel::toggleShortLike,
                                    onPlayShort = viewModel::playShortDrama,
                                    contentBottomPadding = contentPadding,
                                )

                                MainTab.SEARCH -> SearchScreen(
                                    query = searchQuery,
                                    localVideos = localVideos,
                                    localAudio = localAudio,
                                    onQueryChange = viewModel::setSearchQuery,
                                    onPlayLocal = { viewModel.playLocalMedia(it, openFullscreen = it.kind != "AUDIO") },
                                    onPlayStream = { viewModel.playCatalogStream(it) },
                                    onPlayShort = viewModel::playShortDrama,
                                    onPlayDemoAudio = viewModel::playDemoAudioTrack,
                                    contentBottomPadding = contentPadding,
                                )

                                MainTab.DOWNLOADS -> DownloadsScreen(
                                    downloads = downloads,
                                    onStartDownload = viewModel::startDownload,
                                    onPlayDownload = viewModel::playDownload,
                                    onDeleteDownload = viewModel::deleteDownload,
                                    contentBottomPadding = contentPadding,
                                )
                            }
                        }

                        // Persistent Draggable Floating Mini-Player Bar
                        if (!isInPipMode) {
                            FloatingMiniPlayerBar(
                                state = playbackState,
                                onExpand = {
                                    if (playbackState.activeMedia?.isAudioOnly == true) {
                                        viewModel.openMusicOverlay()
                                    } else {
                                        viewModel.playback.openFullscreenPlayer()
                                    }
                                },
                                onTogglePlayPause = viewModel.playback::togglePlayPause,
                                onNext = viewModel.playback::playNext,
                                onClose = viewModel.playback::closePlayer,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth(prefs.popupWidthFraction)
                                    .padding(horizontal = 12.dp)
                                    .padding(bottom = innerPadding.calculateBottomPadding() + 8.dp),
                            )
                        }
                    }
                }
            }
        }

        // Music Player Fullscreen Overlay (opened from Quick Tools or Mini-Player)
        AnimatedVisibility(visible = showMusicOverlay, enter = fadeIn(), exit = fadeOut()) {
            BackHandler(onBack = viewModel::closeMusicOverlay)
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 6.dp, top = 36.dp, end = 12.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = viewModel::closeMusicOverlay, modifier = Modifier.testTag("music_overlay_back")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close Music Player")
                        }
                        Text("Music Player", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    MusicScreen(
                        playbackState = playbackState,
                        audioTracks = localAudio,
                        eqPresetName = prefs.eqPresetName,
                        onPickAudio = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                        onOpenEqualizer = viewModel::openStudioOverlay,
                        onPlayLocalAudio = { viewModel.playLocalMedia(it, openFullscreen = false) },
                        onPlayDemoTrack = viewModel::playDemoAudioTrack,
                        onTogglePlayPause = viewModel.playback::togglePlayPause,
                        onNext = viewModel.playback::playNext,
                        onPrevious = viewModel.playback::playPrevious,
                        onSeek = viewModel.playback::seekTo,
                        onToggleShuffle = viewModel.playback::toggleShuffle,
                        onToggleRepeat = viewModel.playback::toggleRepeatOne,
                        onToggleFavorite = viewModel::toggleFavoriteMedia,
                        contentBottomPadding = PaddingValues(bottom = 28.dp),
                    )
                }
            }
        }

        // Equalizer & Video Cutter Studio Overlay
        AnimatedVisibility(visible = showStudioOverlay, enter = fadeIn(), exit = fadeOut()) {
            BackHandler(onBack = viewModel::closeStudioOverlay)
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 6.dp, top = 36.dp, end = 12.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = viewModel::closeStudioOverlay, modifier = Modifier.testTag("studio_overlay_back")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close Studio")
                        }
                        Text("Studio & Equalizer", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    StudioScreen(
                        prefs = prefs,
                        presets = eqPresets,
                        trimState = trimState,
                        onPickTrimVideo = {
                            trimVideoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly),
                            )
                        },
                        onUpdateTrimRange = viewModel::updateTrimRange,
                        onSetTrimAudioOnly = viewModel::setTrimAudioOnly,
                        onRunTrim = viewModel::runVideoTrim,
                        onSaveAudioSettings = viewModel::saveAudioSettings,
                        onSaveCustomPreset = viewModel::saveCustomEqPreset,
                        onSetNightMode = viewModel::setNightMode,
                        onSetNightWarmth = viewModel::setNightModeWarmth,
                        onSetSubtitleStyle = viewModel::setSubtitleStyle,
                        onSetHwAcceleration = viewModel::setHwAcceleration,
                        onSetAutoResume = viewModel::setAutoResume,
                        onSetDefaultSpeed = viewModel::setDefaultSpeed,
                        onSetAvSyncOffset = viewModel::setAvSyncOffset,
                        onSetDarkTheme = viewModel::setDarkTheme,
                        contentBottomPadding = PaddingValues(bottom = 28.dp),
                    )
                }
            }
        }

        // Hub / Me & Tools Overlay
        AnimatedVisibility(visible = showHub, enter = fadeIn(), exit = fadeOut()) {
            Box(modifier = Modifier.fillMaxSize().padding(top = 24.dp)) {
                HubScreen(
                    isPinSet = prefs.privatePinHash.isNotEmpty(),
                    privateCount = privateMedia.size,
                    recycleBinCount = recycleBin.size,
                    playlistsCount = playlists.size,
                    downloadsCount = downloads.count { it.status == "COMPLETED" },
                    makeVideosDefault = prefs.makeVideosDefault,
                    onBack = viewModel::closeHub,
                    onToggleMakeVideosDefault = viewModel::setMakeVideosDefault,
                    onOpenModal = viewModel::openHubModal,
                    onOpenSettings = viewModel::openSettings,
                    onOpenCast = viewModel::openCastSheet,
                    onOpenMusic = viewModel::openMusicOverlay,
                    onOpenStudio = viewModel::openStudioOverlay,
                    onOpenStreamDialog = { showStreamDialog = true },
                    onOpenDownloadsTab = { viewModel.selectTab(MainTab.DOWNLOADS) },
                    onShareApp = viewModel::shareAppInfo,
                )
            }
        }

        // 8-Category Settings Overlay
        AnimatedVisibility(visible = showSettings, enter = fadeIn(), exit = fadeOut()) {
            Box(modifier = Modifier.fillMaxSize().padding(top = 24.dp)) {
                SettingsScreen(
                    prefs = prefs,
                    onBack = viewModel::closeSettings,
                    onOpenStudio = viewModel::openStudioOverlay,
                    onSetViewMode = viewModel::setListViewMode,
                    onSetSortBy = viewModel::setListSortBy,
                    onSetShowExtensions = viewModel::setShowFileExtensions,
                    onSetDefaultSpeed = viewModel::setDefaultSpeed,
                    onSetDoubleTapSeek = viewModel::setDoubleTapSeekSec,
                    onSetKeepScreenOn = viewModel::setKeepScreenOn,
                    onSetRememberBrightness = viewModel::setRememberBrightness,
                    onSetDecoderMode = viewModel::setDecoderMode,
                    onSetFrameDrop = viewModel::setFrameDropEnabled,
                    onSetAvSync = viewModel::setAvSyncOffset,
                    onSetSubtitleStyle = viewModel::setSubtitleStyle,
                    onSetNightMode = viewModel::setNightMode,
                    onSetAutoResume = viewModel::setAutoResume,
                    onSetGestureHints = viewModel::setGestureHints,
                    onSetDebugHud = viewModel::setDebugHudEnabled,
                    onSetCrashDiagnostics = viewModel::setCrashDiagnosticsEnabled,
                    onSetLanguage = viewModel::setAppLanguage,
                )
            }
        }

        // Fullscreen Gesture-Driven Media3 Video Player Overlay
        AnimatedVisibility(
            visible = playbackState.isPlayerFullscreen && playbackState.activeMedia != null,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            val activePlayer = remember(playbackState.activeMedia?.id) { viewModel.playback.ensurePlayer() }
            FullscreenVideoPlayer(
                player = activePlayer,
                state = playbackState,
                prefs = prefs,
                isInPipMode = isInPipMode,
                onBackMinimize = viewModel.playback::minimizeToFloating,
                onEnterPip = onEnterPip,
                onTogglePlayPause = viewModel.playback::togglePlayPause,
                onSeekTo = viewModel.playback::seekTo,
                onSeekBy = viewModel.playback::seekBy,
                onSeekPrevSubtitle = { viewModel.playback.seekToPrevSubtitle() },
                onSeekNextSubtitle = { viewModel.playback.seekToNextSubtitle() },
                onNext = viewModel.playback::playNext,
                onPrevious = viewModel.playback::playPrevious,
                onSetSpeed = viewModel.playback::setPlaybackSpeed,
                onCycleScaleMode = viewModel.playback::cycleScaleMode,
                onToggleMute = viewModel.playback::toggleMute,
                onToggleSubtitles = viewModel.playback::toggleSubtitles,
                onLoadExternalSubtitle = { subtitlePickerLauncher.launch(arrayOf("*/*")) },
                onUpdateSubtitleStyle = viewModel::setSubtitleStyle,
                onToggleNightMode = { viewModel.setNightMode(!prefs.nightModeEnabled) },
                onOpenEqualizerStudio = {
                    viewModel.playback.minimizeToFloating()
                    viewModel.openStudioOverlay()
                },
                onOpenCast = viewModel::openCastSheet,
            )
        }

        // Hub / Quick Tool Bottom Sheet Modals
        HubVaultModalHost(
            activeModal = activeHubModal,
            prefs = prefs,
            privateMedia = privateMedia,
            recycleBin = recycleBin,
            allMedia = allNonDeleted,
            playlists = playlists,
            playlistItems = playlistItems,
            networkServers = networkServers,
            cacheBytes = storageStats.cacheBytes,
            downloadsBytes = storageStats.downloadsBytes,
            clipsBytes = storageStats.clipsBytes,
            onDismiss = viewModel::closeHubModal,
            onSetPin = viewModel::setPrivatePin,
            onUnlockPrivate = viewModel::unlockFromPrivate,
            onPlayMedia = { viewModel.playLocalMedia(it, openFullscreen = it.kind != "AUDIO") },
            onRestoreDeleted = viewModel::restoreFromRecycleBin,
            onDeletePermanently = viewModel::deleteMediaPermanently,
            onEmptyRecycleBin = viewModel::emptyRecycleBin,
            onClearCache = viewModel::clearAppCache,
            onCreatePlaylist = viewModel::createPlaylist,
            onDeletePlaylist = viewModel::deletePlaylist,
            onAddNetworkServer = viewModel::addNetworkServer,
            onDeleteNetworkServer = viewModel::deleteNetworkServer,
            onConnectNetworkServer = { srv -> viewModel.addNetworkStreamAndPlay(srv.label, srv.hostUrl) },
            onPickStatusFolder = { folderPickerLauncher.launch(null) },
            onSelectTheme = viewModel::setAppThemeKey,
            onUpdatePopupConfig = viewModel::setPopupConfig,
        )

        if (showCastSheet) {
            CastSheet(
                devices = castDevices,
                activeRouteName = activeCastRoute,
                onSelectDevice = viewModel::selectCastDevice,
                onDisconnect = viewModel::disconnectCast,
                onRefresh = viewModel::refreshCastDevices,
                onOpenSystemCast = viewModel::openSystemCastSettings,
                onDismiss = viewModel::closeCastSheet,
            )
        }

        if (showStreamDialog) {
            StreamUrlDialog(
                onDismiss = { showStreamDialog = false },
                onConnect = { title, url ->
                    showStreamDialog = false
                    viewModel.addNetworkStreamAndPlay(title, url)
                },
            )
        }
    }
}

private fun tabIcon(tab: MainTab, selected: Boolean) = when (tab) {
    MainTab.LOCAL -> if (selected) Icons.Filled.Folder else Icons.Outlined.Folder
    MainTab.VIDEO -> if (selected) Icons.Filled.PlayCircle else Icons.Outlined.PlayCircle
    MainTab.FATAFAT -> if (selected) Icons.Filled.Bolt else Icons.Outlined.Bolt
    MainTab.SEARCH -> if (selected) Icons.Filled.Search else Icons.Outlined.Search
    MainTab.DOWNLOADS -> if (selected) Icons.Filled.Download else Icons.Outlined.Download
}
