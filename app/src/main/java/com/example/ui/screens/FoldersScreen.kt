package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.CastConnected
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MediaItemEntity
import com.example.data.local.PlaylistEntity
import com.example.data.model.CuratedCatalog
import com.example.data.model.ShortDramaItem
import com.example.data.model.StreamTitle
import com.example.ui.components.NovaArtworkImage
import com.example.ui.components.QualityBadge
import com.example.ui.theme.BadgePink
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueContainer
import com.example.ui.theme.ElectricBlueLight
import com.example.ui.theme.FolderSlate
import com.example.ui.theme.ToolAllTint
import com.example.ui.theme.ToolCleanerAmber
import com.example.ui.theme.ToolMusicPink
import com.example.ui.theme.ToolPlaylistTeal
import com.example.ui.theme.ToolPrivacyGold
import com.example.ui.theme.ToolTransferBlue
import com.example.ui.util.formatDuration
import com.example.ui.util.formatFileSize

private data class FolderEntry(
    val id: String,
    val name: String,
    val videoCount: Int,
    val badgeCount: Int = 0,
    val isHighlighted: Boolean = false,
    val isVirtual: Boolean = false,
    val isCameraGlyph: Boolean = false,
)

private enum class QuickToolKind { ALL, PRIVACY, PLAYLIST, MUSIC, TRANSFER, CLEANER }

@Composable
fun FoldersScreen(
    videos: List<MediaItemEntity>,
    recentlyPlayed: List<MediaItemEntity>,
    downloadsCount: Int,
    playlists: List<PlaylistEntity>,
    listViewMode: String,
    listSortBy: String,
    isCastConnected: Boolean,
    onToggleViewMode: () -> Unit,
    onOpenCast: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenHub: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenPlaylists: () -> Unit,
    onOpenMusic: () -> Unit,
    onOpenTransfer: () -> Unit,
    onOpenCleaner: () -> Unit,
    onPickVideo: () -> Unit,
    onLinkFolder: () -> Unit,
    onOpenStreamDialog: () -> Unit,
    onPlayLocal: (MediaItemEntity) -> Unit,
    onPlayStream: (StreamTitle) -> Unit,
    onPlayShort: (ShortDramaItem) -> Unit,
    onToggleFavorite: (MediaItemEntity) -> Unit,
    onMoveToPrivate: (MediaItemEntity) -> Unit,
    onAddToPlaylist: (playlistId: String, mediaId: String) -> Unit,
    onCreatePlaylistAndAdd: (playlistName: String, mediaId: String) -> Unit,
    onRenameVideo: (MediaItemEntity, String) -> Unit,
    onTrimVideo: (MediaItemEntity) -> Unit,
    onShareVideo: (MediaItemEntity) -> Unit,
    onMoveToRecycleBin: (MediaItemEntity) -> Unit,
    contentBottomPadding: PaddingValues,
) {
    var selectedSegment by remember { mutableIntStateOf(1) } // 0 = New Show, 1 = Local History (matching reference)
    var openedFolderId by remember { mutableStateOf<String?>(null) }

    val sortedVideos = remember(videos, listSortBy) {
        when (listSortBy) {
            "NAME" -> videos.sortedBy { it.title.lowercase() }
            "SIZE" -> videos.sortedByDescending { it.fileSizeBytes }
            "DURATION" -> videos.sortedByDescending { it.durationMs }
            else -> videos.sortedByDescending { it.addedAt }
        }
    }

    val now = System.currentTimeMillis()
    val folderEntries = remember(sortedVideos, downloadsCount) {
        val grouped = sortedVideos.groupBy { it.folderName.ifBlank { "Videos" } }
        val result = mutableListOf<FolderEntry>()

        // Always keep Featured Streams & Shorts accessible cleanly without faking phone storage folders
        grouped.entries.sortedBy { it.key.lowercase() }.forEach { (name, items) ->
            val recentCount = items.count { now - it.addedAt < 86_400_000L }
            result.add(
                FolderEntry(
                    id = "local:$name",
                    name = name,
                    videoCount = items.size,
                    badgeCount = recentCount.takeIf { it > 0 } ?: 0,
                    isHighlighted = name.equals("Downloads", ignoreCase = true) || name.equals("Download", ignoreCase = true),
                    isCameraGlyph = name.equals("Camera", ignoreCase = true) || name.equals("Videos", ignoreCase = true),
                ),
            )
        }

        if (result.none { it.name.equals("Downloads", ignoreCase = true) }) {
            result.add(
                FolderEntry(
                    id = "local:Downloads",
                    name = "Downloads",
                    videoCount = downloadsCount,
                    badgeCount = downloadsCount.takeIf { it > 0 } ?: 0,
                    isHighlighted = true,
                ),
            )
        }

        result.add(
            FolderEntry(
                id = "virtual:featured",
                name = "Featured Streams",
                videoCount = CuratedCatalog.streams.size,
                badgeCount = 1,
                isVirtual = true,
                isCameraGlyph = true,
            ),
        )
        result.add(
            FolderEntry(
                id = "virtual:shorts",
                name = "Fatafat Dramas",
                videoCount = CuratedCatalog.shortDramas.size,
                isVirtual = true,
            ),
        )
        result.add(
            FolderEntry(
                id = "virtual:favorites",
                name = "Favorites",
                videoCount = sortedVideos.count { it.isFavorite },
                isVirtual = true,
            ),
        )
        result
    }

    // In-place folder detail view
    if (openedFolderId != null) {
        val currentId = openedFolderId!!
        val folderTitle = when (currentId) {
            "all" -> "All Videos"
            "virtual:featured" -> "Featured Streams"
            "virtual:shorts" -> "Fatafat Dramas"
            "virtual:favorites" -> "Favorites"
            else -> currentId.removePrefix("local:")
        }
        FolderDetailOverlay(
            folderId = currentId,
            title = folderTitle,
            allVideos = sortedVideos,
            playlists = playlists,
            onBack = { openedFolderId = null },
            onPickVideo = onPickVideo,
            onOpenStreamDialog = onOpenStreamDialog,
            onPlayLocal = onPlayLocal,
            onPlayStream = onPlayStream,
            onPlayShort = onPlayShort,
            onToggleFavorite = onToggleFavorite,
            onMoveToPrivate = onMoveToPrivate,
            onAddToPlaylist = onAddToPlaylist,
            onCreatePlaylistAndAdd = onCreatePlaylistAndAdd,
            onRenameVideo = onRenameVideo,
            onTrimVideo = onTrimVideo,
            onShareVideo = onShareVideo,
            onMoveToRecycleBin = onMoveToRecycleBin,
            contentBottomPadding = contentBottomPadding,
        )
        return
    }

    val isGrid = listViewMode == "GRID"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("folders_screen"),
        contentPadding = PaddingValues(
            bottom = contentBottomPadding.calculateBottomPadding() + 92.dp,
        ),
    ) {
        // 1. Top Header Bar ("Folders" + Cast, Search, Grid/List, Profile/Hub)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 6.dp, top = 12.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Folders",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onOpenCast,
                    modifier = Modifier.testTag("folders_cast_button"),
                ) {
                    Icon(
                        imageVector = if (isCastConnected) Icons.Filled.CastConnected else Icons.Filled.Cast,
                        contentDescription = "Cast to TV",
                        tint = if (isCastConnected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                    )
                }
                IconButton(
                    onClick = onOpenSearch,
                    modifier = Modifier.testTag("folders_search_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search media",
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
                IconButton(
                    onClick = onToggleViewMode,
                    modifier = Modifier.testTag("folders_view_toggle"),
                ) {
                    Icon(
                        imageVector = if (isGrid) Icons.Filled.ViewAgenda else Icons.Filled.GridView,
                        contentDescription = if (isGrid) "Switch to list view" else "Switch to grid view",
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
                IconButton(
                    onClick = onOpenHub,
                    modifier = Modifier.testTag("folders_hub_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountCircle,
                        contentDescription = "Profile and Settings",
                        tint = ElectricBlueLight,
                        modifier = Modifier.size(30.dp),
                    )
                }
            }
        }

        // 2. Quick Tools Icon Row (All, Privacy, My Playlist, Music Player, File Transfer, Cleaner)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                QuickToolItem(
                    label = "All",
                    icon = Icons.Filled.GridView,
                    tint = ToolAllTint,
                    isSquare = true,
                    onClick = { openedFolderId = "all" },
                    testTag = "quick_tool_all",
                    modifier = Modifier.weight(1f),
                )
                QuickToolItem(
                    label = "Privacy",
                    icon = Icons.Filled.Lock,
                    tint = ToolPrivacyGold,
                    showBadgeDot = true,
                    onClick = onOpenPrivacy,
                    testTag = "quick_tool_privacy",
                    modifier = Modifier.weight(1f),
                )
                QuickToolItem(
                    label = "My Playlist",
                    icon = Icons.AutoMirrored.Filled.PlaylistAdd,
                    tint = ToolPlaylistTeal,
                    onClick = onOpenPlaylists,
                    testTag = "quick_tool_playlist",
                    modifier = Modifier.weight(1f),
                )
                QuickToolItem(
                    label = "Music Player",
                    icon = Icons.Filled.MusicNote,
                    tint = ToolMusicPink,
                    onClick = onOpenMusic,
                    testTag = "quick_tool_music",
                    modifier = Modifier.weight(1f),
                )
                QuickToolItem(
                    label = "File Transfer",
                    icon = Icons.Filled.SwapHoriz,
                    tint = ToolTransferBlue,
                    onClick = onOpenTransfer,
                    testTag = "quick_tool_transfer",
                    modifier = Modifier.weight(1f),
                )
                QuickToolItem(
                    label = "Cleaner",
                    icon = Icons.Filled.CleaningServices,
                    tint = ToolCleanerAmber,
                    onClick = onOpenCleaner,
                    testTag = "quick_tool_cleaner",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // 3. Segmented Toggle Pill ("New Show" | "Local History")
        item {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .height(44.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(3.dp),
                ) {
                    SegmentPill(
                        label = "New Show",
                        selected = selectedSegment == 0,
                        onClick = { selectedSegment = 0 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("segment_new_show"),
                    )
                    SegmentPill(
                        label = "Local History",
                        selected = selectedSegment == 1,
                        onClick = { selectedSegment = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("segment_local_history"),
                    )
                }
            }
        }

        // 4. Horizontal Thumbnail Carousel (matches reference cards with blue bottom bar & duration)
        item {
            Spacer(Modifier.height(6.dp))
            if (selectedSegment == 1) {
                if (recentlyPlayed.isNotEmpty()) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(recentlyPlayed, key = { it.id }) { media ->
                            val frac = if (media.durationMs > 0L) {
                                (media.lastPositionMs.toFloat() / media.durationMs.toFloat()).coerceIn(0.05f, 1f)
                            } else {
                                0.3f
                            }
                            HistoryThumbnailCard(
                                title = media.title,
                                durationText = if (media.durationMs > 0L) formatDuration(media.durationMs) else media.resolutionLabel,
                                progressFraction = frac,
                                artworkRes = null,
                                onClick = { onPlayLocal(media) },
                                onMoreClick = { onMoveToRecycleBin(media) },
                            )
                        }
                    }
                } else {
                    // Show curated quick-resume cards with real artwork when history is empty
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(CuratedCatalog.streams.take(4), key = { it.id }) { stream ->
                            HistoryThumbnailCard(
                                title = stream.title,
                                durationText = stream.durationLabel,
                                progressFraction = if (stream.isFeatured) 0.42f else 0.18f,
                                artworkRes = stream.artworkRes,
                                onClick = { onPlayStream(stream) },
                                onMoreClick = { onPlayStream(stream) },
                            )
                        }
                    }
                }
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(CuratedCatalog.streams, key = { "new_${it.id}" }) { stream ->
                        HistoryThumbnailCard(
                            title = stream.title,
                            durationText = stream.qualityBadge,
                            progressFraction = 0f,
                            artworkRes = stream.artworkRes,
                            onClick = { onPlayStream(stream) },
                            onMoreClick = { onPlayStream(stream) },
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        // 5. Folders List or 2-Column Grid
        if (isGrid) {
            item {
                val rows = folderEntries.chunked(2)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            rowItems.forEach { entry ->
                                FolderGridCard(
                                    entry = entry,
                                    onClick = { openedFolderId = entry.id },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (rowItems.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        } else {
            items(folderEntries, key = { it.id }) { entry ->
                FolderListRow(
                    entry = entry,
                    onClick = { openedFolderId = entry.id },
                )
            }
        }

        // 6. Zero-permission Import Footer Row
        item {
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onPickVideo,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("folders_add_video_button"),
                ) {
                    Icon(Icons.Filled.VideoFile, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Add Video", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onLinkFolder,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("folders_link_folder_button"),
                ) {
                    Icon(Icons.Filled.CreateNewFolder, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Link Folder", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onOpenStreamDialog,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("folders_stream_url_button"),
                ) {
                    Icon(Icons.Filled.Link, contentDescription = "Stream URL", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun QuickToolItem(
    label: String,
    icon: ImageVector,
    tint: Color,
    isSquare: Boolean = false,
    showBadgeDot: Boolean = false,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(testTag),
    ) {
        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            Surface(
                shape = if (isSquare) RoundedCornerShape(14.dp) else CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.size(width = if (isSquare) 44.dp else 48.dp, height = 42.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = tint,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
            if (showBadgeDot) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 1.dp, bottom = 2.dp)
                        .size(15.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.background)
                        .padding(1.5.dp)
                        .clip(CircleShape)
                        .background(ElectricBlue),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun SegmentPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = CircleShape,
        color = if (selected) ElectricBlueContainer else Color.Transparent,
        modifier = modifier
            .fillMaxHeight()
            .clip(CircleShape)
            .clickable(onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun HistoryThumbnailCard(
    title: String,
    durationText: String,
    progressFraction: Float,
    @DrawableRes artworkRes: Int?,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .width(152.dp)
            .height(90.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(onClick = onClick),
    ) {
        if (artworkRes != null) {
            NovaArtworkImage(
                modelRes = artworkRes,
                contentDescription = title,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF1A2232), Color(0xFF0E131D)),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(30.dp),
                )
            }
        }

        // Subtle scrim for legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.35f),
                        0.5f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.78f),
                    ),
                ),
        )

        // Top-right 3-dot icon
        IconButton(
            onClick = onMoreClick,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(36.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = "More for $title",
                tint = Color.White,
                modifier = Modifier.size(18.dp),
            )
        }

        // Bottom-right duration badge
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 6.dp, bottom = 7.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.Black.copy(alpha = 0.62f))
                .padding(horizontal = 5.dp, vertical = 2.dp),
        ) {
            Text(
                text = durationText,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = Color.White,
                fontWeight = FontWeight.Medium,
            )
        }

        // Bottom progress bar (blue accent matching screenshot)
        if (progressFraction > 0f) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(Color.White.copy(alpha = 0.25f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFraction.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .background(ElectricBlue),
                )
            }
        }
    }
}

@Composable
private fun FolderListRow(
    entry: FolderEntry,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("folder_row_${entry.name.lowercase().replace(" ", "_")}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FolderGlyph(
            isCameraGlyph = entry.isCameraGlyph,
            badgeCount = entry.badgeCount,
            modifier = Modifier.size(width = 76.dp, height = 56.dp),
        )
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.name,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                fontWeight = FontWeight.Medium,
                color = if (entry.isHighlighted) ElectricBlueLight else MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (entry.videoCount == 1) "1 video" else "${entry.videoCount} videos",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun FolderGridCard(
    entry: FolderEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("folder_grid_${entry.name.lowercase().replace(" ", "_")}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            FolderGlyph(
                isCameraGlyph = entry.isCameraGlyph,
                badgeCount = entry.badgeCount,
                modifier = Modifier.size(width = 82.dp, height = 60.dp),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = entry.name,
                style = MaterialTheme.typography.titleSmall,
                color = if (entry.isHighlighted) ElectricBlueLight else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (entry.videoCount == 1) "1 video" else "${entry.videoCount} videos",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun FolderGlyph(
    isCameraGlyph: Boolean,
    badgeCount: Int,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(end = 6.dp, top = 4.dp),
        ) {
            val w = size.width
            val h = size.height
            val tabWidth = w * 0.44f
            val tabHeight = h * 0.22f
            val path = Path().apply {
                moveTo(0f, h * 0.14f)
                lineTo(0f, tabHeight)
                lineTo(w, tabHeight)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            // Tab shape
            drawRoundRect(
                color = FolderSlate,
                topLeft = Offset(0f, 0f),
                size = Size(tabWidth, tabHeight * 1.45f),
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
            )
            // Body shape
            drawRoundRect(
                color = FolderSlate,
                topLeft = Offset(0f, tabHeight * 0.72f),
                size = Size(w, h - tabHeight * 0.72f),
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
            )
            if (isCameraGlyph) {
                val cw = w * 0.36f
                val ch = h * 0.34f
                val cx = (w - cw) / 2f
                val cy = tabHeight * 0.72f + (h - tabHeight * 0.72f - ch) / 2f
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.22f),
                    topLeft = Offset(cx, cy),
                    size = Size(cw, ch),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                )
                drawCircle(
                    color = FolderSlate,
                    radius = ch * 0.28f,
                    center = Offset(w / 2f, cy + ch / 2f),
                )
            }
            // Suppress unused warning
            path.reset()
        }

        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(BadgePink),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = badgeCount.coerceAtMost(99).toString(),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
private fun FolderDetailOverlay(
    folderId: String,
    title: String,
    allVideos: List<MediaItemEntity>,
    playlists: List<PlaylistEntity>,
    onBack: () -> Unit,
    onPickVideo: () -> Unit,
    onOpenStreamDialog: () -> Unit,
    onPlayLocal: (MediaItemEntity) -> Unit,
    onPlayStream: (StreamTitle) -> Unit,
    onPlayShort: (ShortDramaItem) -> Unit,
    onToggleFavorite: (MediaItemEntity) -> Unit,
    onMoveToPrivate: (MediaItemEntity) -> Unit,
    onAddToPlaylist: (String, String) -> Unit,
    onCreatePlaylistAndAdd: (String, String) -> Unit,
    onRenameVideo: (MediaItemEntity, String) -> Unit,
    onTrimVideo: (MediaItemEntity) -> Unit,
    onShareVideo: (MediaItemEntity) -> Unit,
    onMoveToRecycleBin: (MediaItemEntity) -> Unit,
    contentBottomPadding: PaddingValues,
) {
    BackHandler(onBack = onBack)

    var renameTarget by remember { mutableStateOf<MediaItemEntity?>(null) }
    var renameInput by remember { mutableStateOf("") }
    var playlistTarget by remember { mutableStateOf<MediaItemEntity?>(null) }
    var newPlaylistName by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("folder_detail_overlay"),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("folder_detail_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to folders")
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onPickVideo) {
                    Icon(Icons.Filled.Add, contentDescription = "Add video")
                }
            }

            when (folderId) {
                "virtual:featured" -> {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = contentBottomPadding.calculateBottomPadding() + 24.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(CuratedCatalog.streams, key = { it.id }) { stream ->
                            VirtualStreamRow(stream = stream, onClick = { onPlayStream(stream) })
                        }
                    }
                }
                "virtual:shorts" -> {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = contentBottomPadding.calculateBottomPadding() + 24.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(CuratedCatalog.shortDramas, key = { it.id }) { drama ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onPlayShort(drama) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(68.dp)
                                            .height(92.dp)
                                            .clip(RoundedCornerShape(10.dp)),
                                    ) {
                                        NovaArtworkImage(drama.posterRes, drama.seriesTitle, Modifier.fillMaxSize())
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(drama.seriesTitle, style = MaterialTheme.typography.titleMedium)
                                        Text("${drama.episodeLabel} • ${drama.genre}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(drama.synopsis, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Icon(Icons.Filled.PlayArrow, contentDescription = "Play ${drama.seriesTitle}", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
                else -> {
                    val itemsInFolder = remember(allVideos, folderId) {
                        when (folderId) {
                            "all" -> allVideos
                            "virtual:favorites" -> allVideos.filter { it.isFavorite }
                            else -> {
                                val target = folderId.removePrefix("local:")
                                allVideos.filter { it.folderName.equals(target, ignoreCase = true) }
                            }
                        }
                    }
                    if (itemsInFolder.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(Icons.Filled.Folder, contentDescription = null, tint = FolderSlate, modifier = Modifier.size(64.dp))
                                Text("No videos in $title yet", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Add a local video from your device or paste a direct stream link.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = onPickVideo) { Text("Add Video") }
                                    OutlinedButton(onClick = onOpenStreamDialog) { Text("Stream URL") }
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                bottom = contentBottomPadding.calculateBottomPadding() + 24.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(itemsInFolder, key = { it.id }) { video ->
                                LocalVideoDetailRow(
                                    video = video,
                                    onPlay = { onPlayLocal(video) },
                                    onToggleFavorite = { onToggleFavorite(video) },
                                    onMoveToPrivate = { onMoveToPrivate(video) },
                                    onAddToPlaylist = { playlistTarget = video },
                                    onRename = {
                                        renameTarget = video
                                        renameInput = video.title
                                    },
                                    onTrim = { onTrimVideo(video) },
                                    onShare = { onShareVideo(video) },
                                    onDelete = { onMoveToRecycleBin(video) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Rename Video") },
            text = {
                OutlinedTextField(
                    value = renameInput,
                    onValueChange = { renameInput = it },
                    singleLine = true,
                    label = { Text("Title") },
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onRenameVideo(target, renameInput)
                    renameTarget = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text("Cancel") }
            },
        )
    }

    playlistTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { playlistTarget = null },
            title = { Text("Add to Playlist") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    playlists.forEach { pl ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onAddToPlaylist(pl.id, target.id)
                                    playlistTarget = null
                                },
                        ) {
                            Text(pl.name, modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.titleSmall)
                        }
                    }
                    OutlinedTextField(
                        value = newPlaylistName,
                        onValueChange = { newPlaylistName = it },
                        singleLine = true,
                        label = { Text("New playlist name") },
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = newPlaylistName.isNotBlank(),
                    onClick = {
                        onCreatePlaylistAndAdd(newPlaylistName, target.id)
                        newPlaylistName = ""
                        playlistTarget = null
                    },
                ) { Text("Create & Add") }
            },
            dismissButton = {
                TextButton(onClick = { playlistTarget = null }) { Text("Close") }
            },
        )
    }
}

@Composable
private fun VirtualStreamRow(stream: StreamTitle, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .aspectRatio(16f / 10f)
                    .clip(RoundedCornerShape(10.dp)),
            ) {
                NovaArtworkImage(stream.artworkRes, stream.title, Modifier.fillMaxSize())
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(5.dp),
                ) {
                    QualityBadge(stream.qualityBadge, highlight = stream.isFeatured)
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(stream.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${stream.genre} • ${stream.durationLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(stream.language, style = MaterialTheme.typography.labelSmall, color = ElectricBlueLight)
            }
            Icon(Icons.Filled.PlayArrow, contentDescription = "Play ${stream.title}", tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun LocalVideoDetailRow(
    video: MediaItemEntity,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onMoveToPrivate: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onRename: () -> Unit,
    onTrim: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPlay),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(110.dp)
                    .height(66.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.Black.copy(alpha = 0.72f))
                        .padding(horizontal = 4.dp, vertical = 1.dp),
                ) {
                    Text(
                        text = if (video.durationMs > 0) formatDuration(video.durationMs) else video.resolutionLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = Color.White,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(video.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = "${video.resolutionLabel} • ${formatFileSize(video.fileSizeBytes)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (video.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (video.isFavorite) BadgePink else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "More options")
                }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(text = { Text("Add to Playlist") }, leadingIcon = { Icon(Icons.AutoMirrored.Filled.PlaylistAdd, null) }, onClick = { menuExpanded = false; onAddToPlaylist() })
                    DropdownMenuItem(text = { Text("Lock to Privacy") }, leadingIcon = { Icon(Icons.Filled.Lock, null) }, onClick = { menuExpanded = false; onMoveToPrivate() })
                    DropdownMenuItem(text = { Text("Trim / Extract Audio") }, leadingIcon = { Icon(Icons.Filled.ContentCut, null) }, onClick = { menuExpanded = false; onTrim() })
                    DropdownMenuItem(text = { Text("Share") }, leadingIcon = { Icon(Icons.Filled.Share, null) }, onClick = { menuExpanded = false; onShare() })
                    DropdownMenuItem(text = { Text("Rename") }, leadingIcon = { Icon(Icons.Filled.VideoFile, null) }, onClick = { menuExpanded = false; onRename() })
                    DropdownMenuItem(text = { Text("Move to Recycle Bin") }, leadingIcon = { Icon(Icons.Filled.DeleteOutline, null) }, onClick = { menuExpanded = false; onDelete() })
                }
            }
        }
    }
}
