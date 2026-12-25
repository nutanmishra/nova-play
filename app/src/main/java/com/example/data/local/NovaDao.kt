package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NovaDao {
    @Query("SELECT * FROM media_items WHERE kind IN ('VIDEO', 'STREAM') ORDER BY addedAt DESC")
    fun observeVideos(): Flow<List<MediaItemEntity>>

    @Query("SELECT * FROM media_items WHERE kind = 'AUDIO' ORDER BY addedAt DESC")
    fun observeAudio(): Flow<List<MediaItemEntity>>

    @Query("SELECT * FROM media_items WHERE lastPlayedAt > 0 ORDER BY lastPlayedAt DESC LIMIT 12")
    fun observeRecentlyPlayed(): Flow<List<MediaItemEntity>>

    @Query("SELECT * FROM media_items WHERE isFavorite = 1 ORDER BY addedAt DESC")
    fun observeFavorites(): Flow<List<MediaItemEntity>>

    @Query("SELECT * FROM media_items WHERE id = :id LIMIT 1")
    suspend fun getMediaById(id: String): MediaItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMedia(item: MediaItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllMedia(items: List<MediaItemEntity>)

    @Query("UPDATE media_items SET lastPositionMs = :positionMs, lastPlayedAt = :timestamp, durationMs = CASE WHEN :durationMs > 0 THEN :durationMs ELSE durationMs END WHERE id = :id")
    suspend fun updateProgress(id: String, positionMs: Long, durationMs: Long, timestamp: Long)

    @Query("UPDATE media_items SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: String, isFavorite: Boolean)

    @Query("UPDATE media_items SET subtitleUriString = :subtitleUri WHERE id = :id")
    suspend fun attachSubtitle(id: String, subtitleUri: String?)

    @Query("DELETE FROM media_items WHERE id = :id")
    suspend fun deleteMediaById(id: String)

    @Query("SELECT * FROM watchlist_items ORDER BY addedAt DESC")
    fun observeWatchlist(): Flow<List<WatchlistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToWatchlist(item: WatchlistEntity)

    @Query("DELETE FROM watchlist_items WHERE catalogId = :catalogId")
    suspend fun removeFromWatchlist(catalogId: String)

    @Query("SELECT * FROM eq_presets ORDER BY isBuiltIn DESC, name ASC")
    fun observeEqPresets(): Flow<List<EqPresetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEqPreset(preset: EqPresetEntity)

    @Query("DELETE FROM eq_presets WHERE name = :name AND isBuiltIn = 0")
    suspend fun deleteCustomPreset(name: String)
}
