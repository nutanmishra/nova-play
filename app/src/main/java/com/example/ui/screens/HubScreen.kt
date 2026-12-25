package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BadgePink
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.ToolCleanerAmber
import com.example.ui.theme.ToolMusicPink
import com.example.ui.theme.ToolPlaylistTeal
import com.example.ui.theme.ToolPrivacyGold
import com.example.ui.theme.ToolTransferBlue

enum class HubModalKind {
    PRIVACY,
    PLAYLISTS,
    CLEANER,
    NETWORK_SERVERS,
    STATUS_SAVER,
    APP_THEME,
    POPUP_PLAY,
    LEGAL,
    HELP,
}

@Composable
fun HubScreen(
    isPinSet: Boolean,
    privateCount: Int,
    recycleBinCount: Int,
    playlistsCount: Int,
    downloadsCount: Int,
    makeVideosDefault: Boolean,
    onBack: () -> Unit,
    onToggleMakeVideosDefault: (Boolean) -> Unit,
    onOpenModal: (HubModalKind) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCast: () -> Unit,
    onOpenMusic: () -> Unit,
    onOpenStudio: () -> Unit,
    onOpenStreamDialog: () -> Unit,
    onOpenDownloadsTab: () -> Unit,
    onShareApp: () -> Unit,
) {
    BackHandler(onBack = onBack)

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("hub_screen"),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("hub_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "Me & Tools",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("hub_settings_icon")) {
                    Icon(Icons.Filled.Settings, contentDescription = "Settings")
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("hub_list"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Header card
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Filled.AccountCircle, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(38.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("NovaPlay Local Profile", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Zero-permission private vault • Media3 HW+ Engine",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                // Startup default toggle
                item {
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
                                Text("Open Video tab by default", style = MaterialTheme.typography.titleSmall)
                                Text("Start on Discover instead of Folders", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = makeVideosDefault, onCheckedChange = onToggleMakeVideosDefault)
                        }
                    }
                }

                item { HubSectionTitle("Media & Vault") }
                item {
                    HubRow(
                        icon = Icons.Filled.Lock,
                        tint = ToolPrivacyGold,
                        title = "Private Folder",
                        subtitle = if (isPinSet) "PIN protected • $privateCount hidden" else "Set a 4-digit PIN lock",
                        onClick = { onOpenModal(HubModalKind.PRIVACY) },
                        testTag = "hub_row_privacy",
                    )
                }
                item {
                    HubRow(
                        icon = Icons.AutoMirrored.Filled.PlaylistPlay,
                        tint = ToolPlaylistTeal,
                        title = "My Playlists",
                        subtitle = "$playlistsCount custom playlist(s)",
                        onClick = { onOpenModal(HubModalKind.PLAYLISTS) },
                        testTag = "hub_row_playlists",
                    )
                }
                item {
                    HubRow(
                        icon = Icons.Filled.MusicNote,
                        tint = ToolMusicPink,
                        title = "Music Player",
                        subtitle = "Hi-Res audio & visualizer",
                        onClick = { onBack(); onOpenMusic() },
                    )
                }
                item {
                    HubRow(
                        icon = Icons.Filled.Equalizer,
                        tint = ElectricBlue,
                        title = "Equalizer & Video Cutter",
                        subtitle = "5-band EQ, Bass Boost, MP3/MP4 trimmer",
                        onClick = { onBack(); onOpenStudio() },
                    )
                }
                item {
                    HubRow(
                        icon = Icons.Filled.Download,
                        tint = EmeraldLive,
                        title = "Downloads",
                        subtitle = "$downloadsCount saved item(s)",
                        onClick = { onBack(); onOpenDownloadsTab() },
                    )
                }

                item { HubSectionTitle("Tools & Connectivity") }
                item {
                    HubRow(
                        icon = Icons.Filled.Cast,
                        tint = ToolTransferBlue,
                        title = "Cast to TV",
                        subtitle = "Smart TV & wireless display routing",
                        onClick = onOpenCast,
                    )
                }
                item {
                    HubRow(
                        icon = Icons.Filled.Lan,
                        tint = ToolPlaylistTeal,
                        title = "Local Network & NAS",
                        subtitle = "HTTP, RTSP, SMB, FTP bookmarks",
                        onClick = { onOpenModal(HubModalKind.NETWORK_SERVERS) },
                    )
                }
                item {
                    HubRow(
                        icon = Icons.Filled.Link,
                        tint = ElectricBlue,
                        title = "Open Network Stream",
                        subtitle = "Play HLS (.m3u8), MP4, or RTSP URL",
                        onClick = { onBack(); onOpenStreamDialog() },
                    )
                }
                item {
                    HubRow(
                        icon = Icons.Filled.SaveAlt,
                        tint = EmeraldLive,
                        title = "Status Saver (SAF)",
                        subtitle = "Import & save media from a chosen folder",
                        onClick = { onOpenModal(HubModalKind.STATUS_SAVER) },
                    )
                }
                item {
                    HubRow(
                        icon = Icons.Filled.SwapHoriz,
                        tint = ToolTransferBlue,
                        title = "File Transfer / Share",
                        subtitle = "Share NovaPlay media via Android Share sheet",
                        onClick = onShareApp,
                    )
                }
                item {
                    HubRow(
                        icon = Icons.Filled.CleaningServices,
                        tint = ToolCleanerAmber,
                        title = "Cleaner & Recycle Bin",
                        subtitle = "Storage breakdown • $recycleBinCount in bin",
                        onClick = { onOpenModal(HubModalKind.CLEANER) },
                        testTag = "hub_row_cleaner",
                    )
                }

                item { HubSectionTitle("Personalize & Support") }
                item {
                    HubRow(
                        icon = Icons.Filled.ColorLens,
                        tint = BadgePink,
                        title = "App Theme",
                        subtitle = "OLED Blue, Coral, Indigo, Amber, Light",
                        onClick = { onOpenModal(HubModalKind.APP_THEME) },
                    )
                }
                item {
                    HubRow(
                        icon = Icons.Filled.PictureInPictureAlt,
                        tint = ElectricBlue,
                        title = "Custom Pop-up Play",
                        subtitle = "Mini-player width, opacity & auto-PiP",
                        onClick = { onOpenModal(HubModalKind.POPUP_PLAY) },
                    )
                }
                item {
                    HubRow(
                        icon = Icons.Filled.Settings,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        title = "Settings",
                        subtitle = "List, Player, Decoder, Audio, Subtitle, Language",
                        onClick = onOpenSettings,
                        testTag = "hub_row_settings",
                    )
                }
                item {
                    HubRow(
                        icon = Icons.Filled.Gavel,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        title = "Legal & Privacy",
                        subtitle = "Permissions, data handling & licenses",
                        onClick = { onOpenModal(HubModalKind.LEGAL) },
                    )
                }
                item {
                    HubRow(
                        icon = Icons.AutoMirrored.Filled.HelpOutline,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        title = "Help & About",
                        subtitle = "Gesture tips & NovaPlay v1.0",
                        onClick = { onOpenModal(HubModalKind.HELP) },
                    )
                }
            }
        }
    }
}

@Composable
private fun HubSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 6.dp, start = 4.dp),
    )
}

@Composable
private fun HubRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String? = null,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(21.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
