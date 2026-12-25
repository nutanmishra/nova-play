package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.MediaItemEntity
import com.example.data.local.NetworkServerEntity
import com.example.data.local.PlayerPreferences
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistItemCrossRef
import com.example.data.local.PreferencesRepository
import com.example.ui.theme.CoralFlare
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.SunsetAmber
import com.example.ui.util.formatFileSize

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HubVaultModalHost(
    activeModal: HubModalKind?,
    prefs: PlayerPreferences,
    privateMedia: List<MediaItemEntity>,
    recycleBin: List<MediaItemEntity>,
    allMedia: List<MediaItemEntity>,
    playlists: List<PlaylistEntity>,
    playlistItems: List<PlaylistItemCrossRef>,
    networkServers: List<NetworkServerEntity>,
    cacheBytes: Long,
    downloadsBytes: Long,
    clipsBytes: Long,
    onDismiss: () -> Unit,
    onSetPin: (String) -> Unit,
    onUnlockPrivate: (MediaItemEntity) -> Unit,
    onPlayMedia: (MediaItemEntity) -> Unit,
    onRestoreDeleted: (MediaItemEntity) -> Unit,
    onDeletePermanently: (MediaItemEntity) -> Unit,
    onEmptyRecycleBin: () -> Unit,
    onClearCache: () -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onAddNetworkServer: (label: String, protocol: String, hostUrl: String) -> Unit,
    onDeleteNetworkServer: (String) -> Unit,
    onConnectNetworkServer: (NetworkServerEntity) -> Unit,
    onPickStatusFolder: () -> Unit,
    onSelectTheme: (String) -> Unit,
    onUpdatePopupConfig: (Float, Float, Boolean) -> Unit,
) {
    if (activeModal == null) return

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.testTag("hub_modal_sheet"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (activeModal) {
                HubModalKind.PRIVACY -> PrivacyVaultContent(
                    pinHash = prefs.privatePinHash,
                    privateMedia = privateMedia,
                    onSetPin = onSetPin,
                    onUnlock = onUnlockPrivate,
                    onPlay = { onDismiss(); onPlayMedia(it) },
                )
                HubModalKind.PLAYLISTS -> PlaylistsContent(
                    playlists = playlists,
                    playlistItems = playlistItems,
                    allMedia = allMedia,
                    onCreate = onCreatePlaylist,
                    onDelete = onDeletePlaylist,
                    onPlay = { onDismiss(); onPlayMedia(it) },
                )
                HubModalKind.CLEANER -> CleanerContent(
                    cacheBytes = cacheBytes,
                    downloadsBytes = downloadsBytes,
                    clipsBytes = clipsBytes,
                    recycleBin = recycleBin,
                    onClearCache = onClearCache,
                    onRestore = onRestoreDeleted,
                    onDeleteForever = onDeletePermanently,
                    onEmptyBin = onEmptyRecycleBin,
                )
                HubModalKind.NETWORK_SERVERS -> NetworkServersContent(
                    servers = networkServers,
                    onAdd = onAddNetworkServer,
                    onDelete = onDeleteNetworkServer,
                    onConnect = { onDismiss(); onConnectNetworkServer(it) },
                )
                HubModalKind.STATUS_SAVER -> {
                    Text("Status Saver (SAF)", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Select a folder using Android's private folder picker to import status videos or clips into NovaPlay without broad storage permissions.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(
                        onClick = { onDismiss(); onPickStatusFolder() },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        Icon(Icons.Filled.FolderOpen, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Pick Status / Clips Folder")
                    }
                }
                HubModalKind.APP_THEME -> ThemePickerContent(
                    selectedKey = prefs.appThemeKey,
                    onSelect = onSelectTheme,
                )
                HubModalKind.POPUP_PLAY -> PopupPlayContent(
                    widthFraction = prefs.popupWidthFraction,
                    opacity = prefs.popupOpacity,
                    autoPip = prefs.popupAutoPip,
                    onUpdate = onUpdatePopupConfig,
                )
                HubModalKind.LEGAL -> {
                    Text("Legal & Privacy", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "NovaPlay uses zero broad storage permissions. All local media, folders, and subtitles are accessed strictly through Android's Photo Picker and Storage Access Framework (SAF). Private Vault PINs are stored locally using SHA-256 hashing. Built with AndroidX Media3, Room, DataStore, and Coil.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                HubModalKind.HELP -> {
                    Text("Help & About", style = MaterialTheme.typography.titleLarge)
                    Text("NovaPlay v1.0 — Modern Material 3 Video & Audio Player", style = MaterialTheme.typography.titleSmall, color = ElectricBlue)
                    Text(
                        text = "• Swipe left side up/down in player: Brightness\n• Swipe right side up/down: Volume\n• Swipe horizontally: Seek forward/back\n• Double-tap left/right: Jump -10s / +10s\n• Pinch with two fingers: Zoom up to 3.2x\n• Tap Cast icon: Wireless audio & Smart TV display routing",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun PrivacyVaultContent(
    pinHash: String,
    privateMedia: List<MediaItemEntity>,
    onSetPin: (String) -> Unit,
    onUnlock: (MediaItemEntity) -> Unit,
    onPlay: (MediaItemEntity) -> Unit,
) {
    var pinInput by remember { mutableStateOf("") }
    var unlocked by remember { mutableStateOf(pinHash.isEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }

    Text("Private Folder", style = MaterialTheme.typography.titleLarge)

    if (pinHash.isEmpty()) {
        Text("Create a 4-digit PIN to protect hidden videos.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(
            value = pinInput,
            onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pinInput = it },
            label = { Text("4-digit PIN") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            enabled = pinInput.length == 4,
            onClick = { onSetPin(pinInput); unlocked = true; pinInput = "" },
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            Icon(Icons.Filled.Lock, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Enable Private Vault")
        }
    } else if (!unlocked) {
        Text("Enter your 4-digit PIN to view private items.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(
            value = pinInput,
            onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) { pinInput = it; error = null } },
            label = { Text("Enter PIN") },
            isError = error != null,
            supportingText = error?.let { { Text(it) } },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            enabled = pinInput.length == 4,
            onClick = {
                if (PreferencesRepository.hashPin(pinInput) == pinHash) {
                    unlocked = true
                    error = null
                } else {
                    error = "Incorrect PIN"
                }
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            Icon(Icons.Filled.LockOpen, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Unlock Vault")
        }
    } else {
        if (privateMedia.isEmpty()) {
            Text(
                text = "Your Private Vault is empty. Open any folder and tap ⋮ → Lock to Privacy on a video.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            privateMedia.forEach { item ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth().clickable { onPlay(item) },
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(item.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        IconButton(onClick = { onPlay(item) }) { Icon(Icons.Filled.PlayArrow, "Play") }
                        IconButton(onClick = { onUnlock(item) }) { Icon(Icons.Filled.LockOpen, "Unhide") }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaylistsContent(
    playlists: List<PlaylistEntity>,
    playlistItems: List<PlaylistItemCrossRef>,
    allMedia: List<MediaItemEntity>,
    onCreate: (String) -> Unit,
    onDelete: (String) -> Unit,
    onPlay: (MediaItemEntity) -> Unit,
) {
    var nameInput by remember { mutableStateOf("") }
    Text("My Playlists", style = MaterialTheme.typography.titleLarge)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = nameInput,
            onValueChange = { nameInput = it },
            label = { Text("New playlist") },
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
        Button(
            enabled = nameInput.isNotBlank(),
            onClick = { onCreate(nameInput); nameInput = "" },
            modifier = Modifier.height(52.dp),
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Create playlist")
        }
    }
    if (playlists.isEmpty()) {
        Text("No custom playlists yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    } else {
        playlists.forEach { pl ->
            val mediaIds = playlistItems.filter { it.playlistId == pl.id }.map { it.mediaId }.toSet()
            val firstMedia = allMedia.firstOrNull { it.id in mediaIds }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = firstMedia != null) { firstMedia?.let(onPlay) },
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(pl.name, style = MaterialTheme.typography.titleSmall)
                        Text("${mediaIds.size} item(s)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (firstMedia != null) {
                        IconButton(onClick = { onPlay(firstMedia) }) { Icon(Icons.Filled.PlayArrow, "Play playlist") }
                    }
                    IconButton(onClick = { onDelete(pl.id) }) { Icon(Icons.Filled.DeleteOutline, "Delete playlist") }
                }
            }
        }
    }
}

@Composable
private fun CleanerContent(
    cacheBytes: Long,
    downloadsBytes: Long,
    clipsBytes: Long,
    recycleBin: List<MediaItemEntity>,
    onClearCache: () -> Unit,
    onRestore: (MediaItemEntity) -> Unit,
    onDeleteForever: (MediaItemEntity) -> Unit,
    onEmptyBin: () -> Unit,
) {
    Text("Cleaner & Recycle Bin", style = MaterialTheme.typography.titleLarge)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("App Cache", style = MaterialTheme.typography.bodyMedium)
                Text(formatFileSize(cacheBytes), fontWeight = FontWeight.SemiBold)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Offline Downloads", style = MaterialTheme.typography.bodyMedium)
                Text(formatFileSize(downloadsBytes), fontWeight = FontWeight.SemiBold)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Studio Clips & Audio", style = MaterialTheme.typography.bodyMedium)
                Text(formatFileSize(clipsBytes), fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onClearCache,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Icon(Icons.Filled.CleaningServices, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Clear Temp Cache")
            }
        }
    }

    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Recycle Bin (${recycleBin.size})", style = MaterialTheme.typography.titleSmall)
        if (recycleBin.isNotEmpty()) {
            OutlinedButton(onClick = onEmptyBin) { Text("Empty All") }
        }
    }
    if (recycleBin.isEmpty()) {
        Text("Recycle Bin is clean.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    } else {
        recycleBin.forEach { item ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(item.title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    IconButton(onClick = { onRestore(item) }) { Icon(Icons.Filled.RestoreFromTrash, "Restore", tint = EmeraldLive) }
                    IconButton(onClick = { onDeleteForever(item) }) { Icon(Icons.Filled.DeleteForever, "Delete forever", tint = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }
}

@Composable
private fun NetworkServersContent(
    servers: List<NetworkServerEntity>,
    onAdd: (String, String, String) -> Unit,
    onDelete: (String) -> Unit,
    onConnect: (NetworkServerEntity) -> Unit,
) {
    var label by remember { mutableStateOf("") }
    var host by remember { mutableStateOf("") }
    var protocol by remember { mutableStateOf("HTTP") }
    val protocols = listOf("HTTP", "RTSP", "SMB", "WebDAV")

    Text("Local Network & NAS", style = MaterialTheme.typography.titleLarge)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        protocols.forEach { p ->
            FilterChip(selected = protocol == p, onClick = { protocol = p }, label = { Text(p) })
        }
    }
    OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Server Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(value = host, onValueChange = { host = it }, label = { Text("URL / Host Address") }, singleLine = true, modifier = Modifier.fillMaxWidth())
    Button(
        enabled = host.isNotBlank(),
        onClick = { onAdd(label, protocol, host); label = ""; host = "" },
        modifier = Modifier.fillMaxWidth().height(48.dp),
    ) {
        Icon(Icons.Filled.Lan, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("Save Server Bookmark")
    }
    servers.forEach { srv ->
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth().clickable { onConnect(srv) },
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${srv.label} (${srv.protocol})", style = MaterialTheme.typography.titleSmall)
                    Text(srv.hostUrl, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = { onDelete(srv.id) }) { Icon(Icons.Filled.DeleteOutline, "Remove server") }
            }
        }
    }
}

@Composable
private fun ThemePickerContent(
    selectedKey: String,
    onSelect: (String) -> Unit,
) {
    val options = listOf(
        Triple("oled_blue", "OLED Blue", ElectricBlue),
        Triple("obsidian_coral", "Obsidian Coral", CoralFlare),
        Triple("midnight_indigo", "Midnight Indigo", ElectricIndigo),
        Triple("warm_amber", "Warm Amber", SunsetAmber),
        Triple("light", "Clean Light", Color(0xFF94A3B8)),
    )
    Text("App Theme", style = MaterialTheme.typography.titleLarge)
    options.forEach { (key, title, swatch) ->
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (selectedKey == key) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth().clickable { onSelect(key) },
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(swatch))
                Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                if (selectedKey == key) Icon(Icons.Filled.CheckCircle, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun PopupPlayContent(
    widthFraction: Float,
    opacity: Float,
    autoPip: Boolean,
    onUpdate: (Float, Float, Boolean) -> Unit,
) {
    Text("Custom Pop-up Play", style = MaterialTheme.typography.titleLarge)
    Text("Mini-player Width: ${(widthFraction * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
    Slider(value = widthFraction, onValueChange = { onUpdate(it, opacity, autoPip) }, valueRange = 0.65f..1.0f)
    Text("Backdrop Opacity: ${(opacity * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
    Slider(value = opacity, onValueChange = { onUpdate(widthFraction, it, autoPip) }, valueRange = 0.65f..1.0f)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("Auto Picture-in-Picture on minimize", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = autoPip, onCheckedChange = { onUpdate(widthFraction, opacity, it) })
    }
}
