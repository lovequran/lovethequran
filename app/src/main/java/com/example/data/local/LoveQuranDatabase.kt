package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FavouriteReciterEntity::class,
        FavouriteSurahEntity::class,
        PlaylistEntity::class,
        PlaylistTrackEntity::class,
        RecentlyPlayedEntity::class,
        ListeningStatEntity::class,
        PlayCountEntity::class,
        ReadingBookmarkEntity::class,
        CachedSurahEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LoveQuranDatabase : RoomDatabase() {
    abstract fun quranDao(): QuranDao

    companion object {
        @Volatile
        private var INSTANCE: LoveQuranDatabase? = null

        fun getInstance(context: Context): LoveQuranDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LoveQuranDatabase::class.java,
                    "love_quran.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
