package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NovaDao {
    @Query("SELECT * FROM media_items WHERE kind IN ('VIDEO', 'STREAM') AND isPrivate = 0 AND isDeleted = 0 ORDER BY addedAt DESC")
    fun observeVideos(): Flow<List<MediaItemEntity>>

    @Query("SELECT * FROM media_items WHERE kind = 'AUDIO' AND isPrivate = 0 AND isDeleted = 0 ORDER BY addedAt DESC")
    fun observeAudio(): Flow<List<MediaItemEntity>>

    @Query("SELECT * FROM media_items WHERE isPrivate = 1 AND isDeleted = 0 ORDER BY addedAt DESC")
    fun observePrivateMedia(): Flow<List<MediaItemEntity>>

    @Query("SELECT * FROM media_items WHERE isDeleted = 1 ORDER BY deletedAt DESC")
    fun observeRecycleBin(): Flow<List<MediaItemEntity>>

    @Query("SELECT * FROM media_items WHERE lastPlayedAt > 0 AND isPrivate = 0 AND isDeleted = 0 ORDER BY lastPlayedAt DESC LIMIT 16")
    fun observeRecentlyPlayed(): Flow<List<MediaItemEntity>>

    @Query("SELECT * FROM media_items WHERE isFavorite = 1 AND isPrivate = 0 AND isDeleted = 0 ORDER BY addedAt DESC")
    fun observeFavorites(): Flow<List<MediaItemEntity>>

    @Query("SELECT * FROM media_items WHERE isDeleted = 0 ORDER BY addedAt DESC")
    fun observeAllNonDeleted(): Flow<List<MediaItemEntity>>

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

    @Query("UPDATE media_items SET isPrivate = :isPrivate WHERE id = :id")
    suspend fun setPrivate(id: String, isPrivate: Boolean)

    @Query("UPDATE media_items SET isDeleted = :deleted, deletedAt = :deletedAt WHERE id = :id")
    suspend fun setDeleted(id: String, deleted: Boolean, deletedAt: Long)

    @Query("UPDATE media_items SET title = :newTitle WHERE id = :id")
    suspend fun renameMedia(id: String, newTitle: String)

    @Query("UPDATE media_items SET subtitleUriString = :subtitleUri WHERE id = :id")
    suspend fun attachSubtitle(id: String, subtitleUri: String?)

    @Query("DELETE FROM media_items WHERE id = :id")
    suspend fun deleteMediaById(id: String)

    @Query("DELETE FROM media_items WHERE isDeleted = 1")
    suspend fun emptyRecycleBin()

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

    // Playlists
    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun observePlaylists(): Flow<List<PlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlaylist(playlist: PlaylistEntity)

    @Query("DELETE FROM playlists WHERE id = :id")
    suspend fun deletePlaylist(id: String)

    @Query("SELECT * FROM playlist_items ORDER BY addedAt DESC")
    fun observePlaylistItems(): Flow<List<PlaylistItemCrossRef>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addItemToPlaylist(ref: PlaylistItemCrossRef)

    @Query("DELETE FROM playlist_items WHERE playlistId = :playlistId AND mediaId = :mediaId")
    suspend fun removeItemFromPlaylist(playlistId: String, mediaId: String)

    @Query("DELETE FROM playlist_items WHERE playlistId = :playlistId")
    suspend fun clearPlaylistItems(playlistId: String)

    // Downloads
    @Query("SELECT * FROM downloads ORDER BY createdAt DESC")
    fun observeDownloads(): Flow<List<DownloadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDownload(item: DownloadEntity)

    @Query("UPDATE downloads SET downloadedBytes = :downloaded, totalBytes = :total, status = :status, localPath = :localPath, errorMessage = :error WHERE id = :id")
    suspend fun updateDownloadProgress(id: String, downloaded: Long, total: Long, status: String, localPath: String, error: String?)

    @Query("DELETE FROM downloads WHERE id = :id")
    suspend fun deleteDownload(id: String)

    // Network Servers
    @Query("SELECT * FROM network_servers ORDER BY addedAt DESC")
    fun observeNetworkServers(): Flow<List<NetworkServerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNetworkServer(server: NetworkServerEntity)

    @Query("DELETE FROM network_servers WHERE id = :id")
    suspend fun deleteNetworkServer(id: String)
}
