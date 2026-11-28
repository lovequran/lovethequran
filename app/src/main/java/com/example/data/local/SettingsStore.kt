package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppSettings
import com.example.data.model.AudioQuality
import com.example.data.model.BackgroundTheme
import com.example.data.model.ReadingPosition
import com.example.data.model.TranslationOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "love_quran_prefs")

data class LastPlaybackSnapshot(
    val surahNumber: Int = 1,
    val reciterId: String = "curated_alafasy",
    val positionMs: Long = 0L,
    val durationMs: Long = 0L
)

class SettingsStore(private val context: Context) {

    private object Keys {
        val BACKGROUND_THEME = stringPreferencesKey("background_theme")
        val ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
        val READER_LIGHT_MODE = booleanPreferencesKey("reader_light_mode")
        val ARABIC_FONT_SIZE = floatPreferencesKey("arabic_font_size")
        val TRANSLATION_EDITION = stringPreferencesKey("translation_edition")
        val DEFAULT_RECITER_ID = stringPreferencesKey("default_reciter_id")
        val DEFAULT_SPEED = floatPreferencesKey("default_playback_speed")
        val AUDIO_QUALITY = intPreferencesKey("audio_quality")
        val APP_LANGUAGE = stringPreferencesKey("app_language")

        val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
        val LAST_READ_AYAH = intPreferencesKey("last_read_ayah")
        val LAST_READ_JUZ = intPreferencesKey("last_read_juz")
        val LAST_READ_PAGE = intPreferencesKey("last_read_page")

        val LAST_PLAYED_SURAH = intPreferencesKey("last_played_surah")
        val LAST_PLAYED_RECITER_ID = stringPreferencesKey("last_played_reciter_id")
        val LAST_PLAYED_POS_MS = longPreferencesKey("last_played_pos_ms")
        val LAST_PLAYED_DUR_MS = longPreferencesKey("last_played_dur_ms")

        val RECENT_SEARCHES = stringPreferencesKey("recent_searches")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        val bgKey = prefs[Keys.BACKGROUND_THEME] ?: BackgroundTheme.MOUNTAIN_MIST.key
        val editionKey = prefs[Keys.TRANSLATION_EDITION] ?: TranslationOption.SAHEEH.edition
        val bitrate = prefs[Keys.AUDIO_QUALITY] ?: AudioQuality.HIGH.bitrate
        AppSettings(
            backgroundTheme = BackgroundTheme.entries.firstOrNull { it.key == bgKey }
                ?: BackgroundTheme.MOUNTAIN_MIST,
            animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: true,
            readerLightMode = prefs[Keys.READER_LIGHT_MODE] ?: false,
            arabicFontSizeSp = prefs[Keys.ARABIC_FONT_SIZE] ?: 26f,
            translationOption = TranslationOption.entries.firstOrNull { it.edition == editionKey }
                ?: TranslationOption.SAHEEH,
            defaultReciterId = prefs[Keys.DEFAULT_RECITER_ID] ?: "curated_alafasy",
            defaultPlaybackSpeed = prefs[Keys.DEFAULT_SPEED] ?: 1.0f,
            audioQuality = AudioQuality.entries.firstOrNull { it.bitrate == bitrate }
                ?: AudioQuality.HIGH,
            appLanguage = prefs[Keys.APP_LANGUAGE] ?: "English"
        )
    }

    val readingPositionFlow: Flow<ReadingPosition> = context.dataStore.data.map { prefs ->
        ReadingPosition(
            surahNumber = prefs[Keys.LAST_READ_SURAH] ?: 1,
            ayahNumber = prefs[Keys.LAST_READ_AYAH] ?: 1,
            juzNumber = prefs[Keys.LAST_READ_JUZ] ?: 1,
            pageNumber = prefs[Keys.LAST_READ_PAGE] ?: 1
        )
    }

    val lastPlaybackFlow: Flow<LastPlaybackSnapshot> = context.dataStore.data.map { prefs ->
        LastPlaybackSnapshot(
            surahNumber = prefs[Keys.LAST_PLAYED_SURAH] ?: 1,
            reciterId = prefs[Keys.LAST_PLAYED_RECITER_ID] ?: "curated_alafasy",
            positionMs = prefs[Keys.LAST_PLAYED_POS_MS] ?: 0L,
            durationMs = prefs[Keys.LAST_PLAYED_DUR_MS] ?: 0L
        )
    }

    val recentSearchesFlow: Flow<List<String>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.RECENT_SEARCHES].orEmpty()
        if (raw.isBlank()) emptyList() else raw.split("||").filter { it.isNotBlank() }
    }

    suspend fun setBackgroundTheme(theme: BackgroundTheme) {
        context.dataStore.edit { it[Keys.BACKGROUND_THEME] = theme.key }
    }

    suspend fun setAnimationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ANIMATIONS_ENABLED] = enabled }
    }

    suspend fun setReaderLightMode(light: Boolean) {
        context.dataStore.edit { it[Keys.READER_LIGHT_MODE] = light }
    }

    suspend fun setArabicFontSize(sizeSp: Float) {
        context.dataStore.edit { it[Keys.ARABIC_FONT_SIZE] = sizeSp.coerceIn(18f, 44f) }
    }

    suspend fun setTranslationOption(option: TranslationOption) {
        context.dataStore.edit { it[Keys.TRANSLATION_EDITION] = option.edition }
    }

    suspend fun setDefaultReciterId(reciterId: String) {
        context.dataStore.edit { it[Keys.DEFAULT_RECITER_ID] = reciterId }
    }

    suspend fun setDefaultPlaybackSpeed(speed: Float) {
        context.dataStore.edit { it[Keys.DEFAULT_SPEED] = speed }
    }

    suspend fun setAudioQuality(quality: AudioQuality) {
        context.dataStore.edit { it[Keys.AUDIO_QUALITY] = quality.bitrate }
    }

    suspend fun setAppLanguage(language: String) {
        context.dataStore.edit { it[Keys.APP_LANGUAGE] = language }
    }

    suspend fun saveReadingPosition(position: ReadingPosition) {
        context.dataStore.edit {
            it[Keys.LAST_READ_SURAH] = position.surahNumber
            it[Keys.LAST_READ_AYAH] = position.ayahNumber
            it[Keys.LAST_READ_JUZ] = position.juzNumber
            it[Keys.LAST_READ_PAGE] = position.pageNumber
        }
    }

    suspend fun saveLastPlayback(
        surahNumber: Int,
        reciterId: String,
        positionMs: Long,
        durationMs: Long
    ) {
        context.dataStore.edit {
            it[Keys.LAST_PLAYED_SURAH] = surahNumber
            it[Keys.LAST_PLAYED_RECITER_ID] = reciterId
            it[Keys.LAST_PLAYED_POS_MS] = positionMs
            it[Keys.LAST_PLAYED_DUR_MS] = durationMs
        }
    }

    suspend fun addRecentSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_SEARCHES]
                .orEmpty()
                .split("||")
                .filter { it.isNotBlank() && !it.equals(trimmed, ignoreCase = true) }
            val updated = (listOf(trimmed) + current).take(8)
            prefs[Keys.RECENT_SEARCHES] = updated.joinToString("||")
        }
    }

    suspend fun clearRecentSearches() {
        context.dataStore.edit { it.remove(Keys.RECENT_SEARCHES) }
    }

    suspend fun resetAllPreferences() {
        context.dataStore.edit { it.clear() }
    }
}
