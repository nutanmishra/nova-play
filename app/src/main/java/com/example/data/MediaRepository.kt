package com.example.data

import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import androidx.documentfile.provider.DocumentFile
import com.example.data.local.DownloadEntity
import com.example.data.local.EqPresetEntity
import com.example.data.local.MediaItemEntity
import com.example.data.local.MediaKind
import com.example.data.local.NetworkServerEntity
import com.example.data.local.NovaDao
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistItemCrossRef
import com.example.data.local.WatchlistEntity
import com.example.data.model.CuratedCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class MediaRepository(
    private val context: Context,
    private val dao: NovaDao,
) {
    val videos: Flow<List<MediaItemEntity>> = dao.observeVideos()
    val audioTracks: Flow<List<MediaItemEntity>> = dao.observeAudio()
    val privateMedia: Flow<List<MediaItemEntity>> = dao.observePrivateMedia()
    val recycleBin: Flow<List<MediaItemEntity>> = dao.observeRecycleBin()
    val allNonDeleted: Flow<List<MediaItemEntity>> = dao.observeAllNonDeleted()
    val recentlyPlayed: Flow<List<MediaItemEntity>> = dao.observeRecentlyPlayed()
    val favorites: Flow<List<MediaItemEntity>> = dao.observeFavorites()
    val watchlist: Flow<List<WatchlistEntity>> = dao.observeWatchlist()
    val eqPresets: Flow<List<EqPresetEntity>> = dao.observeEqPresets()
    val playlists: Flow<List<PlaylistEntity>> = dao.observePlaylists()
    val playlistItems: Flow<List<PlaylistItemCrossRef>> = dao.observePlaylistItems()
    val downloads: Flow<List<DownloadEntity>> = dao.observeDownloads()
    val networkServers: Flow<List<NetworkServerEntity>> = dao.observeNetworkServers()

    suspend fun seedBuiltInPresets() = withContext(Dispatchers.IO) {
        CuratedCatalog.builtInAudioPresets.forEach { preset ->
            dao.upsertEqPreset(
                EqPresetEntity(
                    name = preset.name,
                    bandLevelsCsv = preset.bands.joinToString(","),
                    bassBoost = preset.bassBoost,
                    virtualizer = preset.virtualizer,
                    isBuiltIn = true,
                ),
            )
        }
    }

    suspend fun importMediaUri(uri: Uri, kind: MediaKind, folderLabel: String = "Videos"): MediaItemEntity =
        withContext(Dispatchers.IO) {
            tryPersistPermission(uri)
            val meta = extractMetadata(uri, kind)
            val entity = MediaItemEntity(
                id = "local_${uri.toString().hashCode()}_${kind.name}",
                title = meta.displayName,
                uriString = uri.toString(),
                kind = kind.name,
                folderName = folderLabel,
                durationMs = meta.durationMs,
                fileSizeBytes = meta.sizeBytes,
                resolutionLabel = meta.resolutionLabel,
                artistOrSubtitle = meta.artistOrSubtitle,
                addedAt = System.currentTimeMillis(),
            )
            dao.upsertMedia(entity)
            entity
        }

    suspend fun importFolderTree(treeUri: Uri): Int = withContext(Dispatchers.IO) {
        tryPersistPermission(treeUri)
        val root = DocumentFile.fromTreeUri(context, treeUri) ?: return@withContext 0
        val folderName = root.name ?: "Linked Folder"
        val items = mutableListOf<MediaItemEntity>()
        val queue = ArrayDeque<DocumentFile>()
        queue.add(root)
        var scanned = 0
        while (queue.isNotEmpty() && scanned < 200) {
            val dir = queue.removeFirst()
            dir.listFiles().forEach { child ->
                scanned++
                if (child.isDirectory && scanned < 200) {
                    queue.add(child)
                } else if (child.isFile) {
                    val mime = child.type.orEmpty()
                    val name = child.name.orEmpty().lowercase()
                    val kind = when {
                        mime.startsWith("video/") || name.endsWithAny(".mp4", ".mkv", ".webm", ".avi", ".mov", ".3gp") -> MediaKind.VIDEO
                        mime.startsWith("audio/") || name.endsWithAny(".mp3", ".m4a", ".flac", ".wav", ".ogg", ".aac") -> MediaKind.AUDIO
                        else -> null
                    }
                    if (kind != null) {
                        val meta = extractMetadata(child.uri, kind, fallbackName = child.name)
                        items.add(
                            MediaItemEntity(
                                id = "tree_${child.uri.toString().hashCode()}",
                                title = meta.displayName,
                                uriString = child.uri.toString(),
                                kind = kind.name,
                                folderName = dir.name ?: folderName,
                                durationMs = meta.durationMs,
                                fileSizeBytes = child.length().takeIf { it > 0 } ?: meta.sizeBytes,
                                resolutionLabel = meta.resolutionLabel,
                                artistOrSubtitle = meta.artistOrSubtitle,
                                addedAt = System.currentTimeMillis(),
                            ),
                        )
                    }
                }
            }
        }
        if (items.isNotEmpty()) dao.upsertAllMedia(items)
        items.size
    }

    suspend fun addNetworkStream(title: String, url: String, folderLabel: String = "Network"): MediaItemEntity =
        withContext(Dispatchers.IO) {
            val cleanTitle = title.ifBlank {
                url.substringAfterLast('/').substringBefore('?').ifBlank { "Network Stream" }
            }
            val entity = MediaItemEntity(
                id = "stream_${UUID.randomUUID().toString().take(8)}",
                title = cleanTitle,
                uriString = url.trim(),
                kind = MediaKind.STREAM.name,
                folderName = folderLabel,
                resolutionLabel = if (url.contains(".m3u8", ignoreCase = true)) "HLS" else "NET",
                artistOrSubtitle = url.trim(),
                addedAt = System.currentTimeMillis(),
            )
            dao.upsertMedia(entity)
            entity
        }

    suspend fun updatePlaybackProgress(id: String, positionMs: Long, durationMs: Long) {
        dao.updateProgress(id, positionMs, durationMs, System.currentTimeMillis())
    }

    suspend fun toggleFavorite(item: MediaItemEntity) {
        dao.setFavorite(item.id, !item.isFavorite)
    }

    suspend fun setPrivate(id: String, isPrivate: Boolean) {
        dao.setPrivate(id, isPrivate)
    }

    suspend fun moveToRecycleBin(id: String) {
        dao.setDeleted(id, true, System.currentTimeMillis())
    }

    suspend fun restoreFromRecycleBin(id: String) {
        dao.setDeleted(id, false, 0L)
    }

    suspend fun renameMedia(id: String, newTitle: String) {
        if (newTitle.isNotBlank()) dao.renameMedia(id, newTitle.trim())
    }

    suspend fun attachSubtitle(itemId: String, subtitleUri: Uri?) {
        subtitleUri?.let { tryPersistPermission(it) }
        dao.attachSubtitle(itemId, subtitleUri?.toString())
    }

    suspend fun deleteMediaPermanently(id: String) {
        dao.deleteMediaById(id)
    }

    suspend fun emptyRecycleBin() {
        dao.emptyRecycleBin()
    }

    suspend fun toggleWatchlist(catalogId: String, title: String, currentlySaved: Boolean) {
        if (currentlySaved) {
            dao.removeFromWatchlist(catalogId)
        } else {
            dao.addToWatchlist(WatchlistEntity(catalogId = catalogId, title = title))
        }
    }

    suspend fun saveCustomEqPreset(name: String, bands: List<Int>, bassBoost: Int, virtualizer: Int) {
        dao.upsertEqPreset(
            EqPresetEntity(
                name = name.trim(),
                bandLevelsCsv = bands.joinToString(","),
                bassBoost = bassBoost,
                virtualizer = virtualizer,
                isBuiltIn = false,
            ),
        )
    }

    suspend fun deleteCustomEqPreset(name: String) {
        dao.deleteCustomPreset(name)
    }

    // Playlists
    suspend fun createPlaylist(name: String): PlaylistEntity {
        val playlist = PlaylistEntity(
            id = "pl_${UUID.randomUUID().toString().take(8)}",
            name = name.trim().ifBlank { "My Playlist" },
        )
        dao.upsertPlaylist(playlist)
        return playlist
    }

    suspend fun deletePlaylist(id: String) {
        dao.clearPlaylistItems(id)
        dao.deletePlaylist(id)
    }

    suspend fun addItemToPlaylist(playlistId: String, mediaId: String) {
        dao.addItemToPlaylist(PlaylistItemCrossRef(playlistId = playlistId, mediaId = mediaId))
    }

    suspend fun removeItemFromPlaylist(playlistId: String, mediaId: String) {
        dao.removeItemFromPlaylist(playlistId, mediaId)
    }

    // Downloads
    suspend fun upsertDownload(entity: DownloadEntity) = dao.upsertDownload(entity)

    suspend fun updateDownloadProgress(
        id: String,
        downloaded: Long,
        total: Long,
        status: String,
        localPath: String,
        error: String?,
    ) = dao.updateDownloadProgress(id, downloaded, total, status, localPath, error)

    suspend fun deleteDownload(item: DownloadEntity) = withContext(Dispatchers.IO) {
        if (item.localPath.isNotBlank()) {
            runCatching { File(item.localPath).delete() }
        }
        dao.deleteDownload(item.id)
    }

    suspend fun clearAppCache(): Long = withContext(Dispatchers.IO) {
        val cacheDir = context.cacheDir ?: return@withContext 0L
        val before = folderSizeBytes(cacheDir)
        cacheDir.listFiles()?.forEach { child ->
            if (child.name != "novaplay_keep") {
                runCatching { child.deleteRecursively() }
            }
        }
        before
    }

    fun getAppCacheBytes(): Long = folderSizeBytes(context.cacheDir)

    fun getDownloadsStorageBytes(): Long = folderSizeBytes(File(context.filesDir, "novaplay_downloads"))

    fun getClipsStorageBytes(): Long = folderSizeBytes(File(context.filesDir, "novaplay_clips"))

    // Network Servers
    suspend fun addNetworkServer(label: String, protocol: String, hostUrl: String) {
        val server = NetworkServerEntity(
            id = "srv_${UUID.randomUUID().toString().take(8)}",
            label = label.trim().ifBlank { "$protocol Server" },
            protocol = protocol,
            hostUrl = hostUrl.trim(),
        )
        dao.upsertNetworkServer(server)
    }

    suspend fun deleteNetworkServer(id: String) = dao.deleteNetworkServer(id)

    private fun folderSizeBytes(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    private fun tryPersistPermission(uri: Uri) {
        runCatching {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(uri, flags)
        }
    }

    private fun extractMetadata(
        uri: Uri,
        kind: MediaKind,
        fallbackName: String? = null,
    ): ExtractedMeta {
        var displayName = fallbackName ?: queryDisplayName(uri) ?: "Untitled Media"
        val sizeBytes = queryFileSize(uri)
        var durationMs = 0L
        var resolution = if (kind == MediaKind.VIDEO) "HD" else "HI-RES"
        var artist = if (kind == MediaKind.VIDEO) "Local Video" else "Unknown Artist"

        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
            if (kind == MediaKind.VIDEO) {
                val width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
                val height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
                val maxDim = maxOf(width, height)
                resolution = when {
                    maxDim >= 3800 -> "4K"
                    maxDim >= 2500 -> "2K"
                    maxDim >= 1800 -> "1080p"
                    maxDim >= 1200 -> "720p"
                    maxDim > 0 -> "SD"
                    else -> "HD"
                }
                val metaTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                if (!metaTitle.isNullOrBlank()) displayName = metaTitle
            } else {
                val metaTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                val metaArtist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                val bitrate = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)?.toIntOrNull() ?: 0
                if (!metaTitle.isNullOrBlank()) displayName = metaTitle
                if (!metaArtist.isNullOrBlank()) artist = metaArtist
                resolution = when {
                    bitrate >= 900_000 -> "FLAC"
                    bitrate >= 256_000 -> "320k"
                    bitrate > 0 -> "${bitrate / 1000}k"
                    else -> "HD"
                }
            }
        } catch (_: Exception) {
            // Leave graceful fallbacks if URI restricts metadata extraction
        } finally {
            runCatching { retriever.release() }
        }

        val cleanName = displayName.substringBeforeLast('.')
        return ExtractedMeta(
            displayName = cleanName.ifBlank { displayName },
            durationMs = durationMs,
            sizeBytes = sizeBytes,
            resolutionLabel = resolution,
            artistOrSubtitle = artist,
        )
    }

    private fun queryDisplayName(uri: Uri): String? = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    }.getOrNull()

    private fun queryFileSize(uri: Uri): Long = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getLong(0) else 0L
        } ?: 0L
    }.getOrDefault(0L)

    private data class ExtractedMeta(
        val displayName: String,
        val durationMs: Long,
        val sizeBytes: Long,
        val resolutionLabel: String,
        val artistOrSubtitle: String,
    )

    private fun String.endsWithAny(vararg suffixes: String): Boolean =
        suffixes.any { this.endsWith(it) }
}
