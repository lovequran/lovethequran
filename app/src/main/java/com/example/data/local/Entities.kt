package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favourite_reciters")
data class FavouriteReciterEntity(
    @PrimaryKey val reciterId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favourite_surahs")
data class FavouriteSurahEntity(
    @PrimaryKey val surahNumber: Int,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val categoryTag: String,
    val isDefault: Boolean,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "playlist_tracks")
data class PlaylistTrackEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val playlistId: String,
    val surahNumber: Int,
    val position: Int
)

@Entity(tableName = "recently_played")
data class RecentlyPlayedEntity(
    @PrimaryKey val key: String, // "${surahNumber}_${reciterId}"
    val surahNumber: Int,
    val reciterId: String,
    val reciterName: String,
    val playedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "listening_stats")
data class ListeningStatEntity(
    @PrimaryKey val dayKey: String, // e.g., "2026-11-28"
    val totalSeconds: Long = 0L
)

@Entity(tableName = "play_counts")
data class PlayCountEntity(
    @PrimaryKey val key: String, // "surah_1" or "reciter_id"
    val type: String, // "SURAH" or "RECITER"
    val label: String,
    val refId: String,
    val count: Int = 0
)

@Entity(tableName = "reading_bookmarks")
data class ReadingBookmarkEntity(
    @PrimaryKey val globalAyahNumber: Int,
    val surahNumber: Int,
    val ayahNumberInSurah: Int,
    val surahNameEnglish: String,
    val arabicSnippet: String,
    val translationSnippet: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cached_surahs")
data class CachedSurahEntity(
    @PrimaryKey val cacheKey: String, // "${surahNumber}_${translationEdition}"
    val surahNumber: Int,
    val translationEdition: String,
    val ayahsJson: String,
    val cachedAt: Long = System.currentTimeMillis()
)
