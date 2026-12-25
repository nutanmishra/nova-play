package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MediaKind {
    VIDEO,
    AUDIO,
    STREAM,
}

@Entity(tableName = "media_items")
data class MediaItemEntity(
    @PrimaryKey val id: String,
    val title: String,
    val uriString: String,
    val kind: String = MediaKind.VIDEO.name,
    val subtitleUriString: String? = null,
    val folderName: String = "Imported",
    val durationMs: Long = 0L,
    val lastPositionMs: Long = 0L,
    val fileSizeBytes: Long = 0L,
    val resolutionLabel: String = "HD",
    val artistOrSubtitle: String = "",
    val isFavorite: Boolean = false,
    val isPrivate: Boolean = false,
    val isDeleted: Boolean = false,
    val deletedAt: Long = 0L,
    val lastPlayedAt: Long = 0L,
    val addedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "watchlist_items")
data class WatchlistEntity(
    @PrimaryKey val catalogId: String,
    val title: String,
    val addedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "eq_presets")
data class EqPresetEntity(
    @PrimaryKey val name: String,
    val bandLevelsCsv: String,
    val bassBoost: Int,
    val virtualizer: Int,
    val isBuiltIn: Boolean = false,
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey val id: String,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "playlist_items", primaryKeys = ["playlistId", "mediaId"])
data class PlaylistItemCrossRef(
    val playlistId: String,
    val mediaId: String,
    val addedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey val id: String,
    val title: String,
    val sourceUrl: String,
    val localPath: String = "",
    val mimeType: String = "video/mp4",
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val status: String = "QUEUED", // QUEUED, DOWNLOADING, COMPLETED, FAILED
    val errorMessage: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "network_servers")
data class NetworkServerEntity(
    @PrimaryKey val id: String,
    val label: String,
    val protocol: String, // HTTP, RTSP, SMB, FTP, WebDAV
    val hostUrl: String,
    val addedAt: Long = System.currentTimeMillis(),
)
