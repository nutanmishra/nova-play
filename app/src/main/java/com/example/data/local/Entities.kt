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
