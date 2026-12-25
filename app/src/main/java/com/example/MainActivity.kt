package com.example

import android.app.PictureInPictureParams
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.FloatingMiniPlayerBar
import com.example.ui.components.StreamUrlDialog
import com.example.ui.player.FullscreenVideoPlayer
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.MusicScreen
import com.example.ui.screens.ShortsScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.CoralFlare
import com.example.ui.theme.NovaPlayTheme
import com.example.ui.viewmodel.MainTab
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()
    private val pipModeState = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleViewIntent(intent)

        setContent {
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()
            val isInPip by pipModeState

            NovaPlayTheme(darkTheme = prefs.darkTheme) {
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
    val recentlyPlayed by viewModel.recentlyPlayed.collectAsStateWithLifecycle()
    val watchlist by viewModel.watchlist.collectAsStateWithLifecycle()
    val eqPresets by viewModel.eqPresets.collectAsStateWithLifecycle()
    val trimState by viewModel.trimState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showStreamDialog by remember { mutableStateOf(false) }

    LaunchedEffect(snackbarMsg) {
        snackbarMsg?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    // Play-Policy Compliant Zero-Permission Pickers (Photo Picker + SAF)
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
            viewModel.selectTab(MainTab.STUDIO)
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

    // Return to Discover tab when pressing Back on secondary tabs
    BackHandler(enabled = selectedTab != MainTab.DISCOVER && !playbackState.isPlayerFullscreen) {
        viewModel.selectTab(MainTab.DISCOVER)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useNavRail && !isInPipMode) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            tonalElevation = 4.dp,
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
                                        selectedIconColor = CoralFlare,
                                        selectedTextColor = CoralFlare,
                                        indicatorColor = CoralFlare.copy(alpha = 0.16f),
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
                            start = if (useNavRail) innerPadding.calculateLeftPadding(androidx.compose.ui.unit.LayoutDirection.Ltr) else 0.dp,
                        ),
                ) {
                    if (useNavRail && !isInPipMode) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = tab == selectedTab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = { Icon(tabIcon(tab, selected), contentDescription = tab.label) },
                                    label = { Text(tab.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = CoralFlare,
                                        selectedTextColor = CoralFlare,
                                        indicatorColor = CoralFlare.copy(alpha = 0.16f),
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
                                MainTab.DISCOVER -> DiscoverScreen(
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
                                    onJumpToShorts = { viewModel.selectTab(MainTab.SHORTS) },
                                    onJumpToEqualizer = { viewModel.selectTab(MainTab.STUDIO) },
                                    onPlayStream = viewModel::playCatalogStream,
                                    onOpenDetail = viewModel::openStreamDetail,
                                    onCloseDetail = viewModel::closeStreamDetail,
                                    onToggleWatchlist = viewModel::toggleWatchlist,
                                    onPlayLocal = { viewModel.playLocalMedia(it, openFullscreen = true) },
                                    contentBottomPadding = contentPadding,
                                )

                                MainTab.SHORTS -> ShortsScreen(
                                    likedIds = likedShorts,
                                    onToggleLike = viewModel::toggleShortLike,
                                    onPlayShort = viewModel::playShortDrama,
                                    contentBottomPadding = contentPadding,
                                )

                                MainTab.LIBRARY -> LibraryScreen(
                                    videos = localVideos,
                                    onPickVideo = {
                                        videoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly),
                                        )
                                    },
                                    onLinkFolder = { folderPickerLauncher.launch(null) },
                                    onOpenStreamDialog = { showStreamDialog = true },
                                    onPlayVideo = { viewModel.playLocalMedia(it, openFullscreen = true) },
                                    onToggleFavorite = viewModel::toggleFavoriteMedia,
                                    onTrimVideo = {
                                        viewModel.selectLocalMediaForTrim(it)
                                        viewModel.selectTab(MainTab.STUDIO)
                                    },
                                    onDeleteVideo = viewModel::deleteLocalMedia,
                                    contentBottomPadding = contentPadding,
                                )

                                MainTab.MUSIC -> MusicScreen(
                                    playbackState = playbackState,
                                    audioTracks = localAudio,
                                    eqPresetName = prefs.eqPresetName,
                                    onPickAudio = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                                    onOpenEqualizer = { viewModel.selectTab(MainTab.STUDIO) },
                                    onPlayLocalAudio = { viewModel.playLocalMedia(it, openFullscreen = false) },
                                    onPlayDemoTrack = viewModel::playDemoAudioTrack,
                                    onTogglePlayPause = viewModel.playback::togglePlayPause,
                                    onNext = viewModel.playback::playNext,
                                    onPrevious = viewModel.playback::playPrevious,
                                    onSeek = viewModel.playback::seekTo,
                                    onToggleShuffle = viewModel.playback::toggleShuffle,
                                    onToggleRepeat = viewModel.playback::toggleRepeatOne,
                                    onToggleFavorite = viewModel::toggleFavoriteMedia,
                                    contentBottomPadding = contentPadding,
                                )

                                MainTab.STUDIO -> StudioScreen(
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
                                        viewModel.selectTab(MainTab.MUSIC)
                                    } else {
                                        viewModel.playback.openFullscreenPlayer()
                                    }
                                },
                                onTogglePlayPause = viewModel.playback::togglePlayPause,
                                onNext = viewModel.playback::playNext,
                                onClose = viewModel.playback::closePlayer,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(horizontal = 12.dp)
                                    .padding(bottom = innerPadding.calculateBottomPadding() + 8.dp),
                            )
                        }
                    }
                }
            }
        }

        // Fullscreen Gesture-Driven Media3 Video Player Overlay
        AnimatedVisibility(
            visible = playbackState.isPlayerFullscreen && playbackState.activeMedia != null,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            FullscreenVideoPlayer(
                player = viewModel.playback.player,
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
                    viewModel.selectTab(MainTab.STUDIO)
                },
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
    MainTab.DISCOVER -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
    MainTab.SHORTS -> if (selected) Icons.Filled.Bolt else Icons.Outlined.Bolt
    MainTab.LIBRARY -> if (selected) Icons.Filled.VideoLibrary else Icons.Outlined.VideoLibrary
    MainTab.MUSIC -> if (selected) Icons.Filled.MusicNote else Icons.Outlined.MusicNote
    MainTab.STUDIO -> if (selected) Icons.Filled.Tune else Icons.Outlined.Tune
}
