package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.QuranPlayerController
import com.example.data.local.LastPlaybackSnapshot
import com.example.data.local.ListeningStatEntity
import com.example.data.local.PlayCountEntity
import com.example.data.local.ReadingBookmarkEntity
import com.example.data.local.RecentlyPlayedEntity
import com.example.data.model.AppSettings
import com.example.data.model.AudioCollection
import com.example.data.model.AudioQuality
import com.example.data.model.AyahItem
import com.example.data.model.BackgroundTheme
import com.example.data.model.PlayerUiState
import com.example.data.model.PlaylistUi
import com.example.data.model.QueueTrack
import com.example.data.model.QuranCatalog
import com.example.data.model.ReadingPosition
import com.example.data.model.Reciter
import com.example.data.model.SurahMeta
import com.example.data.model.TranslationOption
import com.example.data.model.VerseSearchMatch
import com.example.data.repository.QuranRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ReaderMode { SURAH, JUZ, PAGE }

data class ReaderUiState(
    val isInReadingView: Boolean = false,
    val mode: ReaderMode = ReaderMode.SURAH,
    val selectedSurahNumber: Int = 1,
    val selectedJuzNumber: Int = 1,
    val selectedPageNumber: Int = 1,
    val ayahs: List<AyahItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class SearchUiState(
    val query: String = "",
    val verseMatches: List<VerseSearchMatch> = emptyList(),
    val isSearchingVerses: Boolean = false,
    val verseSearchError: String? = null
)

class LoveQuranViewModel(
    private val repository: QuranRepository,
    private val playerController: QuranPlayerController
) : ViewModel() {

    val reciters: StateFlow<List<Reciter>> = repository.reciters
    val recitersLoading: StateFlow<Boolean> = repository.recitersLoading
    val surahs: StateFlow<List<SurahMeta>> = repository.surahs

    val settings: StateFlow<AppSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    val readingPosition: StateFlow<ReadingPosition> = repository.readingPositionFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReadingPosition())

    val lastPlayback: StateFlow<LastPlaybackSnapshot> = repository.lastPlaybackFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LastPlaybackSnapshot())

    val recentSearches: StateFlow<List<String>> = repository.recentSearchesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favouriteReciterIds: StateFlow<Set<String>> = repository.favouriteReciterIdsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val favouriteSurahNumbers: StateFlow<Set<Int>> = repository.favouriteSurahNumbersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val playlists: StateFlow<List<PlaylistUi>> = repository.playlistsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentlyPlayed: StateFlow<List<RecentlyPlayedEntity>> = repository.recentlyPlayedFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val listeningStats: StateFlow<List<ListeningStatEntity>> = repository.listeningStatsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playCounts: StateFlow<List<PlayCountEntity>> = repository.playCountsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<ReadingBookmarkEntity>> = repository.bookmarksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playerState: StateFlow<PlayerUiState> = playerController.state

    private val _selectedReciterId = MutableStateFlow("curated_alafasy")
    val selectedReciterId: StateFlow<String> = _selectedReciterId.asStateFlow()

    private val _readerState = MutableStateFlow(ReaderUiState())
    val readerState: StateFlow<ReaderUiState> = _readerState.asStateFlow()

    private val _searchState = MutableStateFlow(SearchUiState())
    val searchState: StateFlow<SearchUiState> = _searchState.asStateFlow()

    private var verseSearchJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureDefaultPlaylistsSeeded()
            val savedSettings = repository.settingsFlow.first()
            _selectedReciterId.value = savedSettings.defaultReciterId
            playerController.setPlaybackSpeed(savedSettings.defaultPlaybackSpeed)
            repository.loadLiveReciters()
        }
    }

    fun currentReciter(): Reciter {
        val list = reciters.value
        return list.firstOrNull { it.id == _selectedReciterId.value }
            ?: list.firstOrNull()
            ?: QuranCatalog.curatedReciters.first()
    }

    fun selectReciter(reciter: Reciter) {
        _selectedReciterId.value = reciter.id
        viewModelScope.launch {
            repository.setDefaultReciterId(reciter.id)
        }
    }

    fun playSurah(
        surahNumber: Int,
        reciter: Reciter = currentReciter(),
        startPositionMs: Long = 0L
    ) {
        val available = reciter.availableSurahs.ifEmpty { (1..114).toList() }
        val queueSurahs = if (surahNumber in available) available else (1..114).toList()
        val tracks = queueSurahs.map { num ->
            val meta = QuranCatalog.surahByNumber(num)
            QueueTrack(
                surahNumber = num,
                surahNameEnglish = meta.englishName,
                surahNameArabic = meta.arabicName,
                reciterId = reciter.id,
                reciterName = reciter.name,
                reciterPhotoUrl = reciter.photoUrl,
                audioUrl = reciter.audioUrlForSurah(num)
            )
        }
        val startIdx = queueSurahs.indexOf(surahNumber).coerceAtLeast(0)
        playerController.playQueue(tracks, startIdx, startPositionMs)
    }

    fun playSurahList(
        surahNumbers: List<Int>,
        startIndex: Int = 0,
        reciter: Reciter = currentReciter()
    ) {
        val valid = surahNumbers.filter { it in 1..114 }
        if (valid.isEmpty()) return
        val tracks = valid.map { num ->
            val meta = QuranCatalog.surahByNumber(num)
            QueueTrack(
                surahNumber = num,
                surahNameEnglish = meta.englishName,
                surahNameArabic = meta.arabicName,
                reciterId = reciter.id,
                reciterName = reciter.name,
                reciterPhotoUrl = reciter.photoUrl,
                audioUrl = reciter.audioUrlForSurah(num)
            )
        }
        playerController.playQueue(tracks, startIndex.coerceIn(0, tracks.lastIndex))
    }

    fun playCollection(collection: AudioCollection) {
        playSurahList(collection.surahNumbers, 0, currentReciter())
    }

    fun playPlaylist(playlist: PlaylistUi, startIndex: Int = 0) {
        playSurahList(playlist.tracks.map { it.number }, startIndex, currentReciter())
    }

    fun addSurahToQueue(surahNumber: Int, reciter: Reciter = currentReciter()) {
        val meta = QuranCatalog.surahByNumber(surahNumber)
        playerController.addToQueue(
            QueueTrack(
                surahNumber = surahNumber,
                surahNameEnglish = meta.englishName,
                surahNameArabic = meta.arabicName,
                reciterId = reciter.id,
                reciterName = reciter.name,
                reciterPhotoUrl = reciter.photoUrl,
                audioUrl = reciter.audioUrlForSurah(surahNumber)
            )
        )
    }

    fun continueLastListening() {
        val snap = lastPlayback.value
        val reciter = reciters.value.firstOrNull { it.id == snap.reciterId } ?: currentReciter()
        playSurah(snap.surahNumber, reciter, snap.positionMs)
    }

    fun playSingleAyahAndFollow(ayah: AyahItem, allAyahsInView: List<AyahItem>) {
        val reciter = currentReciter()
        val edition = reciter.ayahEdition ?: "ar.alafasy"
        val bitrate = settings.value.audioQuality.bitrate
        val startIdx = allAyahsInView.indexOfFirst { it.globalNumber == ayah.globalNumber }.coerceAtLeast(0)
        val tracks = allAyahsInView.map { item ->
            val meta = QuranCatalog.surahByNumber(item.surahNumber)
            QueueTrack(
                surahNumber = item.surahNumber,
                surahNameEnglish = meta.englishName,
                surahNameArabic = meta.arabicName,
                reciterId = reciter.id,
                reciterName = if (reciter.ayahEdition != null) reciter.name else "Mishary Rashid Alafasy",
                reciterPhotoUrl = if (reciter.ayahEdition != null) reciter.photoUrl else QuranCatalog.curatedReciters.first().photoUrl,
                audioUrl = "https://cdn.islamic.network/quran/audio/$bitrate/$edition/${item.globalNumber}.mp3",
                isSingleAyah = true,
                ayahNumberInSurah = item.numberInSurah,
                globalAyahNumber = item.globalNumber
            )
        }
        playerController.playQueue(tracks, startIdx)
    }

    fun togglePlayPause() = playerController.togglePlayPause()
    fun seekTo(ms: Long) = playerController.seekTo(ms)
    fun skipNext() = playerController.skipNext()
    fun skipPrevious() = playerController.skipPrevious()
    fun jumpToQueueIndex(index: Int) = playerController.jumpToQueueIndex(index)
    fun removeFromQueue(index: Int) = playerController.removeFromQueue(index)
    fun setPlaybackSpeed(speed: Float) = playerController.setPlaybackSpeed(speed)
    fun cycleRepeatMode() = playerController.cycleRepeatMode()
    fun toggleShuffle() = playerController.toggleShuffle()
    fun clearPlayerError() = playerController.clearError()

    // Reader actions
    fun openSurahInReader(surahNumber: Int) {
        val meta = QuranCatalog.surahByNumber(surahNumber)
        _readerState.update {
            it.copy(
                isInReadingView = true,
                mode = ReaderMode.SURAH,
                selectedSurahNumber = surahNumber,
                isLoading = true,
                error = null
            )
        }
        viewModelScope.launch {
            repository.saveReadingPosition(
                ReadingPosition(
                    surahNumber = surahNumber,
                    ayahNumber = 1,
                    juzNumber = meta.startJuz,
                    pageNumber = meta.startPage
                )
            )
            val result = repository.getSurahAyahs(surahNumber, settings.value.translationOption)
            result.onSuccess { ayahs ->
                _readerState.update { it.copy(ayahs = ayahs, isLoading = false, error = null) }
            }.onFailure { err ->
                _readerState.update {
                    it.copy(
                        isLoading = false,
                        error = "Could not load Surah text. Please verify internet connection and retry."
                    )
                }
            }
        }
    }

    fun openJuzInReader(juzNumber: Int) {
        _readerState.update {
            it.copy(
                isInReadingView = true,
                mode = ReaderMode.JUZ,
                selectedJuzNumber = juzNumber,
                isLoading = true,
                error = null
            )
        }
        viewModelScope.launch {
            val result = repository.getJuzAyahs(juzNumber, settings.value.translationOption)
            result.onSuccess { ayahs ->
                val first = ayahs.firstOrNull()
                if (first != null) {
                    repository.saveReadingPosition(
                        ReadingPosition(
                            surahNumber = first.surahNumber,
                            ayahNumber = first.numberInSurah,
                            juzNumber = juzNumber,
                            pageNumber = first.page
                        )
                    )
                }
                _readerState.update { it.copy(ayahs = ayahs, isLoading = false, error = null) }
            }.onFailure {
                _readerState.update {
                    it.copy(isLoading = false, error = "Unable to load Juz $juzNumber right now.")
                }
            }
        }
    }

    fun openPageInReader(pageNumber: Int) {
        val safePage = pageNumber.coerceIn(1, 604)
        _readerState.update {
            it.copy(
                isInReadingView = true,
                mode = ReaderMode.PAGE,
                selectedPageNumber = safePage,
                isLoading = true,
                error = null
            )
        }
        viewModelScope.launch {
            val result = repository.getPageAyahs(safePage, settings.value.translationOption)
            result.onSuccess { ayahs ->
                val first = ayahs.firstOrNull()
                if (first != null) {
                    repository.saveReadingPosition(
                        ReadingPosition(
                            surahNumber = first.surahNumber,
                            ayahNumber = first.numberInSurah,
                            juzNumber = first.juz,
                            pageNumber = safePage
                        )
                    )
                }
                _readerState.update { it.copy(ayahs = ayahs, isLoading = false, error = null) }
            }.onFailure {
                _readerState.update {
                    it.copy(isLoading = false, error = "Unable to load Page $safePage right now.")
                }
            }
        }
    }

    fun closeReaderView() {
        _readerState.update { it.copy(isInReadingView = false) }
    }

    fun reloadCurrentReaderWithTranslation(option: TranslationOption) {
        viewModelScope.launch {
            repository.setTranslationOption(option)
            val state = _readerState.value
            if (state.isInReadingView) {
                when (state.mode) {
                    ReaderMode.SURAH -> openSurahInReader(state.selectedSurahNumber)
                    ReaderMode.JUZ -> openJuzInReader(state.selectedJuzNumber)
                    ReaderMode.PAGE -> openPageInReader(state.selectedPageNumber)
                }
            }
        }
    }

    fun saveAyahReadingMarker(ayah: AyahItem) {
        viewModelScope.launch {
            repository.saveReadingPosition(
                ReadingPosition(
                    surahNumber = ayah.surahNumber,
                    ayahNumber = ayah.numberInSurah,
                    juzNumber = ayah.juz,
                    pageNumber = ayah.page
                )
            )
        }
    }

    fun toggleBookmark(ayah: AyahItem) {
        val isBookmarked = bookmarks.value.any { it.globalAyahNumber == ayah.globalNumber }
        viewModelScope.launch {
            repository.toggleBookmark(ayah, isBookmarked)
        }
    }

    fun toggleFavouriteReciter(reciterId: String) {
        val isFav = reciterId in favouriteReciterIds.value
        viewModelScope.launch { repository.toggleFavouriteReciter(reciterId, isFav) }
    }

    fun toggleFavouriteSurah(surahNumber: Int) {
        val isFav = surahNumber in favouriteSurahNumbers.value
        viewModelScope.launch { repository.toggleFavouriteSurah(surahNumber, isFav) }
    }

    // Playlists
    fun createPlaylist(title: String, description: String) {
        viewModelScope.launch { repository.createPlaylist(title, description) }
    }

    fun renamePlaylist(playlistId: String, newTitle: String) {
        viewModelScope.launch { repository.renamePlaylist(playlistId, newTitle) }
    }

    fun deletePlaylist(playlistId: String) {
        viewModelScope.launch { repository.deletePlaylist(playlistId) }
    }

    fun addSurahToPlaylist(playlistId: String, surahNumber: Int) {
        viewModelScope.launch { repository.addSurahToPlaylist(playlistId, surahNumber) }
    }

    fun removeSurahFromPlaylist(playlistId: String, surahNumber: Int) {
        viewModelScope.launch { repository.removeSurahFromPlaylist(playlistId, surahNumber) }
    }

    fun moveTrackInPlaylist(playlistId: String, fromIndex: Int, toIndex: Int) {
        viewModelScope.launch { repository.moveTrackInPlaylist(playlistId, fromIndex, toIndex) }
    }

    // Global Search
    fun updateSearchQuery(query: String) {
        _searchState.update { it.copy(query = query) }
        verseSearchJob?.cancel()
        if (query.trim().length < 3) {
            _searchState.update { it.copy(verseMatches = emptyList(), isSearchingVerses = false, verseSearchError = null) }
            return
        }
        verseSearchJob = viewModelScope.launch {
            kotlinx.coroutines.delay(400L)
            _searchState.update { it.copy(isSearchingVerses = true, verseSearchError = null) }
            val result = repository.searchVerses(query, settings.value.translationOption)
            result.onSuccess { matches ->
                _searchState.update { it.copy(verseMatches = matches, isSearchingVerses = false) }
            }.onFailure {
                _searchState.update {
                    it.copy(isSearchingVerses = false, verseSearchError = "Verse search unavailable offline.")
                }
            }
        }
    }

    fun commitRecentSearch(query: String) {
        viewModelScope.launch { repository.addRecentSearch(query) }
    }

    fun clearRecentSearches() {
        viewModelScope.launch { repository.clearRecentSearches() }
    }

    // Settings
    fun setBackgroundTheme(theme: BackgroundTheme) {
        viewModelScope.launch { repository.setBackgroundTheme(theme) }
    }

    fun setAnimationsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setAnimationsEnabled(enabled) }
    }

    fun setReaderLightMode(light: Boolean) {
        viewModelScope.launch { repository.setReaderLightMode(light) }
    }

    fun setArabicFontSize(sizeSp: Float) {
        viewModelScope.launch { repository.setArabicFontSize(sizeSp) }
    }

    fun setDefaultPlaybackSpeed(speed: Float) {
        playerController.setPlaybackSpeed(speed)
        viewModelScope.launch { repository.setDefaultPlaybackSpeed(speed) }
    }

    fun setAudioQuality(quality: AudioQuality) {
        viewModelScope.launch { repository.setAudioQuality(quality) }
    }

    fun setAppLanguage(language: String) {
        viewModelScope.launch { repository.setAppLanguage(language) }
    }

    fun resetAllLocalData() {
        viewModelScope.launch {
            repository.resetAllLocalData()
            _selectedReciterId.value = "curated_alafasy"
        }
    }

    class Factory(
        private val repository: QuranRepository,
        private val playerController: QuranPlayerController
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LoveQuranViewModel(repository, playerController) as T
        }
    }
}
