package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranDao {

    // Favourite Reciters
    @Query("SELECT reciterId FROM favourite_reciters ORDER BY addedAt DESC")
    fun observeFavouriteReciterIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavouriteReciter(entity: FavouriteReciterEntity)

    @Query("DELETE FROM favourite_reciters WHERE reciterId = :reciterId")
    suspend fun removeFavouriteReciter(reciterId: String)

    // Favourite Surahs
    @Query("SELECT surahNumber FROM favourite_surahs ORDER BY addedAt DESC")
    fun observeFavouriteSurahNumbers(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavouriteSurah(entity: FavouriteSurahEntity)

    @Query("DELETE FROM favourite_surahs WHERE surahNumber = :surahNumber")
    suspend fun removeFavouriteSurah(surahNumber: Int)

    // Playlists
    @Query("SELECT * FROM playlists ORDER BY isDefault DESC, createdAt ASC")
    fun observePlaylists(): Flow<List<PlaylistEntity>>

    @Query("SELECT COUNT(*) FROM playlists")
    suspend fun getPlaylistCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity)

    @Query("UPDATE playlists SET title = :title WHERE id = :id")
    suspend fun renamePlaylist(id: String, title: String)

    @Query("DELETE FROM playlists WHERE id = :id AND isDefault = 0")
    suspend fun deleteCustomPlaylist(id: String)

    @Query("SELECT * FROM playlist_tracks ORDER BY position ASC")
    fun observeAllPlaylistTracks(): Flow<List<PlaylistTrackEntity>>

    @Query("SELECT * FROM playlist_tracks WHERE playlistId = :playlistId ORDER BY position ASC")
    suspend fun getPlaylistTracksOnce(playlistId: String): List<PlaylistTrackEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylistTrack(track: PlaylistTrackEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylistTracks(tracks: List<PlaylistTrackEntity>)

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId AND surahNumber = :surahNumber")
    suspend fun removeTrackFromPlaylist(playlistId: String, surahNumber: Int)

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId")
    suspend fun clearPlaylistTracks(playlistId: String)

    // Recently Played
    @Query("SELECT * FROM recently_played ORDER BY playedAt DESC LIMIT 20")
    fun observeRecentlyPlayed(): Flow<List<RecentlyPlayedEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecentlyPlayed(entity: RecentlyPlayedEntity)

    // Listening Insights
    @Query("SELECT * FROM listening_stats ORDER BY dayKey DESC LIMIT 14")
    fun observeListeningStats(): Flow<List<ListeningStatEntity>>

    @Query("SELECT * FROM listening_stats WHERE dayKey = :dayKey LIMIT 1")
    suspend fun getListeningStatForDay(dayKey: String): ListeningStatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertListeningStat(stat: ListeningStatEntity)

    @Query("SELECT * FROM play_counts ORDER BY count DESC")
    fun observePlayCounts(): Flow<List<PlayCountEntity>>

    @Query("SELECT * FROM play_counts WHERE `key` = :key LIMIT 1")
    suspend fun getPlayCount(key: String): PlayCountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlayCount(entity: PlayCountEntity)

    // Reading Bookmarks
    @Query("SELECT * FROM reading_bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<ReadingBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: ReadingBookmarkEntity)

    @Query("DELETE FROM reading_bookmarks WHERE globalAyahNumber = :globalAyahNumber")
    suspend fun deleteBookmark(globalAyahNumber: Int)

    // Cached Surahs
    @Query("SELECT * FROM cached_surahs WHERE cacheKey = :cacheKey LIMIT 1")
    suspend fun getCachedSurah(cacheKey: String): CachedSurahEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun cacheSurah(entity: CachedSurahEntity)

    // Reset all user tables
    @Query("DELETE FROM favourite_reciters")
    suspend fun clearFavouriteReciters()

    @Query("DELETE FROM favourite_surahs")
    suspend fun clearFavouriteSurahs()

    @Query("DELETE FROM playlists")
    suspend fun clearPlaylists()

    @Query("DELETE FROM playlist_tracks")
    suspend fun clearAllPlaylistTracks()

    @Query("DELETE FROM recently_played")
    suspend fun clearRecentlyPlayed()

    @Query("DELETE FROM listening_stats")
    suspend fun clearListeningStats()

    @Query("DELETE FROM play_counts")
    suspend fun clearPlayCounts()

    @Query("DELETE FROM reading_bookmarks")
    suspend fun clearBookmarks()
}
