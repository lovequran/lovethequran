package com.example.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class SurahMeta(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val englishTranslation: String,
    val ayahCount: Int,
    val revelationType: String, // "Meccan" or "Medinan"
    val startJuz: Int,
    val startPage: Int
)

@Immutable
data class Reciter(
    val id: String,
    val name: String,
    val country: String = "",
    val biography: String = "",
    val recitationStyle: String = "Hafs 'An Asim",
    val serverUrl: String,
    val availableSurahs: List<Int> = (1..114).toList(),
    val photoUrl: String? = null,
    val ayahEdition: String? = null,
    val isPopular: Boolean = false
) {
    fun audioUrlForSurah(surahNumber: Int): String {
        val base = if (serverUrl.endsWith("/")) serverUrl else "$serverUrl/"
        val padded = surahNumber.toString().padStart(3, '0')
        return "$base$padded.mp3"
    }
}

@Immutable
data class AyahItem(
    val globalNumber: Int,
    val numberInSurah: Int,
    val surahNumber: Int,
    val surahNameArabic: String,
    val surahNameEnglish: String,
    val arabicText: String,
    val translationText: String,
    val juz: Int,
    val page: Int
)

@Immutable
data class QueueTrack(
    val surahNumber: Int,
    val surahNameEnglish: String,
    val surahNameArabic: String,
    val reciterId: String,
    val reciterName: String,
    val reciterPhotoUrl: String?,
    val audioUrl: String,
    val isSingleAyah: Boolean = false,
    val ayahNumberInSurah: Int? = null,
    val globalAyahNumber: Int? = null
)

enum class BackgroundTheme(
    val key: String,
    val title: String,
    val subtitle: String
) {
    MOUNTAIN_MIST("mountain_mist", "Mountain Mist", "Drifting twilight peaks & silver fog"),
    MADINAH_ATMOSPHERE("madinah_atmosphere", "Madinah Atmosphere", "Serene dusk arches & lantern glow"),
    NIGHT_SKY("night_sky", "Night Sky", "Starlit cosmos & crescent horizon"),
    RAINY_MOUNTAINS("rainy_mountains", "Rainy Mountains", "Gentle rainfall over misty valleys"),
    PEACEFUL_NATURE("peaceful_nature", "Peaceful Nature", "Deep emerald aurora & tranquil mist"),
    DARK_MINIMAL("dark_minimal", "Dark Minimal", "Pure obsidian & midnight purple")
}

enum class TranslationOption(
    val edition: String,
    val label: String,
    val attribution: String
) {
    SAHEEH("en.sahih", "Saheeh International", "Saheeh International (Al-Quran Cloud)"),
    ASAD("en.asad", "Muhammad Asad", "The Message of the Quran — M. Asad"),
    YUSUF_ALI("en.yusufali", "Abdullah Yusuf Ali", "Abdullah Yusuf Ali Translation"),
    PICKTHALL("en.pickthall", "Marmaduke Pickthall", "The Meaning of the Glorious Quran")
}

enum class AudioQuality(val bitrate: Int, val label: String) {
    HIGH(128, "High (128 kbps)"),
    STANDARD(64, "Standard (64 kbps)"),
    DATA_SAVER(32, "Data Saver (32 kbps)")
}

enum class RepeatModeState {
    OFF, REPEAT_ALL, REPEAT_ONE
}

@Immutable
data class AppSettings(
    val backgroundTheme: BackgroundTheme = BackgroundTheme.MOUNTAIN_MIST,
    val animationsEnabled: Boolean = true,
    val readerLightMode: Boolean = false,
    val arabicFontSizeSp: Float = 26f,
    val translationOption: TranslationOption = TranslationOption.SAHEEH,
    val defaultReciterId: String = "curated_alafasy",
    val defaultPlaybackSpeed: Float = 1.0f,
    val audioQuality: AudioQuality = AudioQuality.HIGH,
    val appLanguage: String = "English"
)

@Immutable
data class PlaylistUi(
    val id: String,
    val title: String,
    val description: String,
    val categoryTag: String,
    val isDefault: Boolean,
    val tracks: List<SurahMeta>
)

@Immutable
data class AudioCollection(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val surahNumbers: List<Int>
)

@Immutable
data class PlayerUiState(
    val currentTrack: QueueTrack? = null,
    val queue: List<QueueTrack> = emptyList(),
    val currentIndex: Int = 0,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val repeatMode: RepeatModeState = RepeatModeState.OFF,
    val shuffleEnabled: Boolean = false,
    val errorMessage: String? = null,
    val activeReaderAyahGlobal: Int? = null
)

@Immutable
data class ReadingPosition(
    val surahNumber: Int = 1,
    val ayahNumber: Int = 1,
    val juzNumber: Int = 1,
    val pageNumber: Int = 1
)

@Immutable
data class VerseSearchMatch(
    val surahNumber: Int,
    val surahNameEnglish: String,
    val ayahNumberInSurah: Int,
    val text: String,
    val editionName: String
)
