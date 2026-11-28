package com.example.data.repository

import com.example.data.local.CachedSurahEntity
import com.example.data.local.FavouriteReciterEntity
import com.example.data.local.FavouriteSurahEntity
import com.example.data.local.LastPlaybackSnapshot
import com.example.data.local.ListeningStatEntity
import com.example.data.local.PlayCountEntity
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistTrackEntity
import com.example.data.local.QuranDao
import com.example.data.local.ReadingBookmarkEntity
import com.example.data.local.RecentlyPlayedEntity
import com.example.data.local.SettingsStore
import com.example.data.model.AppSettings
import com.example.data.model.AudioQuality
import com.example.data.model.AyahItem
import com.example.data.model.BackgroundTheme
import com.example.data.model.PlaylistUi
import com.example.data.model.QuranCatalog
import com.example.data.model.ReadingPosition
import com.example.data.model.Reciter
import com.example.data.model.SurahMeta
import com.example.data.model.TranslationOption
import com.example.data.model.VerseSearchMatch
import com.example.data.network.AlQuranCloudApi
import com.example.data.network.Mp3QuranApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@Serializable
private data class CachedAyahDto(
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

class QuranRepository(
    private val dao: QuranDao,
    private val settingsStore: SettingsStore,
    private val alQuranApi: AlQuranCloudApi,
    private val mp3QuranApi: Mp3QuranApi
) {
    private val json = Json { ignoreUnknownKeys = true }

    private val _reciters = MutableStateFlow(QuranCatalog.curatedReciters)
    val reciters: StateFlow<List<Reciter>> = _reciters.asStateFlow()

    private val _recitersLoading = MutableStateFlow(false)
    val recitersLoading: StateFlow<Boolean> = _recitersLoading.asStateFlow()

    private val _surahs = MutableStateFlow(QuranCatalog.allSurahs)
    val surahs: StateFlow<List<SurahMeta>> = _surahs.asStateFlow()

    val settingsFlow: Flow<AppSettings> = settingsStore.settingsFlow
    val readingPositionFlow: Flow<ReadingPosition> = settingsStore.readingPositionFlow
    val lastPlaybackFlow: Flow<LastPlaybackSnapshot> = settingsStore.lastPlaybackFlow
    val recentSearchesFlow: Flow<List<String>> = settingsStore.recentSearchesFlow

    val favouriteReciterIdsFlow: Flow<Set<String>> = dao.observeFavouriteReciterIds()
        .combine(MutableStateFlow(Unit)) { list, _ -> list.toSet() }

    val favouriteSurahNumbersFlow: Flow<Set<Int>> = dao.observeFavouriteSurahNumbers()
        .combine(MutableStateFlow(Unit)) { list, _ -> list.toSet() }

    val recentlyPlayedFlow: Flow<List<RecentlyPlayedEntity>> = dao.observeRecentlyPlayed()
    val listeningStatsFlow: Flow<List<ListeningStatEntity>> = dao.observeListeningStats()
    val playCountsFlow: Flow<List<PlayCountEntity>> = dao.observePlayCounts()
    val bookmarksFlow: Flow<List<ReadingBookmarkEntity>> = dao.observeBookmarks()

    val playlistsFlow: Flow<List<PlaylistUi>> = combine(
        dao.observePlaylists(),
        dao.observeAllPlaylistTracks()
    ) { playlists, tracks ->
        val grouped = tracks.groupBy { it.playlistId }
        playlists.map { pl ->
            val surahsInPlaylist = grouped[pl.id]
                .orEmpty()
                .sortedBy { it.position }
                .map { track -> QuranCatalog.surahByNumber(track.surahNumber) }
            PlaylistUi(
                id = pl.id,
                title = pl.title,
                description = pl.description,
                categoryTag = pl.categoryTag,
                isDefault = pl.isDefault,
                tracks = surahsInPlaylist
            )
        }
    }

    suspend fun ensureDefaultPlaylistsSeeded() {
        withContext(Dispatchers.IO) {
            if (dao.getPlaylistCount() == 0) {
                seedDefaultPlaylistsInternal()
            }
        }
    }

    private suspend fun seedDefaultPlaylistsInternal() {
        QuranCatalog.defaultPlaylists.forEachIndexed { idx, seed ->
            dao.insertPlaylist(
                PlaylistEntity(
                    id = seed.id,
                    title = seed.title,
                    description = seed.description,
                    categoryTag = seed.categoryTag,
                    isDefault = true,
                    createdAt = 1_000_000L + idx
                )
            )
            val trackEntities = seed.surahNumbers.mapIndexed { pos, surahNum ->
                PlaylistTrackEntity(
                    playlistId = seed.id,
                    surahNumber = surahNum,
                    position = pos
                )
            }
            dao.insertPlaylistTracks(trackEntities)
        }
    }

    suspend fun loadLiveReciters() {
        if (_recitersLoading.value) return
        _recitersLoading.value = true
        try {
            val response = withContext(Dispatchers.IO) {
                mp3QuranApi.getReciters(language = "eng")
            }
            if (response.reciters.isNotEmpty()) {
                val curatedByName = QuranCatalog.curatedReciters.associateBy { normalizeName(it.name) }
                val merged = mutableListOf<Reciter>()
                val seenNormalized = mutableSetOf<String>()

                // First keep our curated icons updated with live servers if matched
                for (curated in QuranCatalog.curatedReciters) {
                    val norm = normalizeName(curated.name)
                    seenNormalized.add(norm)
                    val apiMatch = response.reciters.firstOrNull { dto ->
                        val apiNorm = normalizeName(dto.name)
                        apiNorm == norm ||
                            apiNorm.contains(norm.substringAfterLast(" ")) &&
                            apiNorm.contains(norm.substringBefore(" "))
                    }
                    val bestMoshaf = apiMatch?.moshaf?.maxByOrNull { it.surahTotal }
                    if (bestMoshaf != null && bestMoshaf.server.isNotBlank()) {
                        val surahs = parseSurahList(bestMoshaf.surahList)
                        merged.add(
                            curated.copy(
                                serverUrl = ensureHttpsTrailingSlash(bestMoshaf.server),
                                availableSurahs = if (surahs.isNotEmpty()) surahs else curated.availableSurahs
                            )
                        )
                    } else {
                        merged.add(curated)
                    }
                }

                // Then append all additional authentic reciters from MP3Quran API v3
                for (dto in response.reciters) {
                    val norm = normalizeName(dto.name)
                    if (norm in seenNormalized || curatedByName.containsKey(norm)) continue
                    val bestMoshaf = dto.moshaf.maxByOrNull { it.surahTotal } ?: continue
                    if (bestMoshaf.server.isBlank()) continue
                    val surahs = parseSurahList(bestMoshaf.surahList)
                    if (surahs.isEmpty()) continue
                    seenNormalized.add(norm)
                    merged.add(
                        Reciter(
                            id = "mp3q_${dto.id}",
                            name = dto.name.trim(),
                            country = "",
                            biography = "Authentic Quran recitation (${bestMoshaf.name}) available for ${surahs.size} Surahs.",
                            recitationStyle = bestMoshaf.name.ifBlank { "Hafs 'An Asim" },
                            serverUrl = ensureHttpsTrailingSlash(bestMoshaf.server),
                            availableSurahs = surahs,
                            photoUrl = null,
                            ayahEdition = null,
                            isPopular = surahs.size == 114 && merged.size < 35
                        )
                    )
                }
                _reciters.value = merged
            }
        } catch (_: Exception) {
            // Retain curated reciters gracefully on offline/network error
        } finally {
            _recitersLoading.value = false
        }
    }

    suspend fun getSurahAyahs(
        surahNumber: Int,
        translationOption: TranslationOption
    ): Result<List<AyahItem>> = withContext(Dispatchers.IO) {
        val cacheKey = "${surahNumber}_${translationOption.edition}"
        val cached = dao.getCachedSurah(cacheKey)
        if (cached != null) {
            runCatching {
                val decoded = json.decodeFromString<List<CachedAyahDto>>(cached.ayahsJson)
                return@withContext Result.success(
                    decoded.map {
                        AyahItem(
                            globalNumber = it.globalNumber,
                            numberInSurah = it.numberInSurah,
                            surahNumber = it.surahNumber,
                            surahNameArabic = it.surahNameArabic,
                            surahNameEnglish = it.surahNameEnglish,
                            arabicText = it.arabicText,
                            translationText = it.translationText,
                            juz = it.juz,
                            page = it.page
                        )
                    }
                )
            }
        }

        runCatching {
            val response = alQuranApi.getSurahEditions(
                surahNumber = surahNumber,
                editions = "quran-uthmani,${translationOption.edition}"
            )
            val arabicEdition = response.data.getOrNull(0)
                ?: error("Missing Arabic Surah data")
            val translationEdition = response.data.getOrNull(1)
            val meta = QuranCatalog.surahByNumber(surahNumber)

            val items = arabicEdition.ayahs.mapIndexed { index, arAyah ->
                val trText = translationEdition?.ayahs?.getOrNull(index)?.text.orEmpty()
                AyahItem(
                    globalNumber = arAyah.number,
                    numberInSurah = arAyah.numberInSurah,
                    surahNumber = surahNumber,
                    surahNameArabic = arabicEdition.name.ifBlank { meta.arabicName },
                    surahNameEnglish = arabicEdition.englishName.ifBlank { meta.englishName },
                    arabicText = arAyah.text,
                    translationText = trText,
                    juz = arAyah.juz,
                    page = arAyah.page
                )
            }
            val payload = json.encodeToString(
                items.map {
                    CachedAyahDto(
                        globalNumber = it.globalNumber,
                        numberInSurah = it.numberInSurah,
                        surahNumber = it.surahNumber,
                        surahNameArabic = it.surahNameArabic,
                        surahNameEnglish = it.surahNameEnglish,
                        arabicText = it.arabicText,
                        translationText = it.translationText,
                        juz = it.juz,
                        page = it.page
                    )
                }
            )
            dao.cacheSurah(
                CachedSurahEntity(
                    cacheKey = cacheKey,
                    surahNumber = surahNumber,
                    translationEdition = translationOption.edition,
                    ayahsJson = payload
                )
            )
            items
        }
    }

    suspend fun getJuzAyahs(
        juzNumber: Int,
        translationOption: TranslationOption
    ): Result<List<AyahItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val arabicRes = alQuranApi.getJuz(juzNumber, "quran-uthmani")
            val trRes = alQuranApi.getJuz(juzNumber, translationOption.edition)
            val arAyahs = arabicRes.data?.ayahs.orEmpty()
            val trAyahs = trRes.data?.ayahs.orEmpty()
            arAyahs.mapIndexed { idx, ar ->
                val surahNum = ar.surah?.number ?: 1
                val meta = QuranCatalog.surahByNumber(surahNum)
                AyahItem(
                    globalNumber = ar.number,
                    numberInSurah = ar.numberInSurah,
                    surahNumber = surahNum,
                    surahNameArabic = ar.surah?.name ?: meta.arabicName,
                    surahNameEnglish = ar.surah?.englishName ?: meta.englishName,
                    arabicText = ar.text,
                    translationText = trAyahs.getOrNull(idx)?.text.orEmpty(),
                    juz = ar.juz,
                    page = ar.page
                )
            }
        }
    }

    suspend fun getPageAyahs(
        pageNumber: Int,
        translationOption: TranslationOption
    ): Result<List<AyahItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val arabicRes = alQuranApi.getPage(pageNumber, "quran-uthmani")
            val trRes = alQuranApi.getPage(pageNumber, translationOption.edition)
            val arAyahs = arabicRes.data?.ayahs.orEmpty()
            val trAyahs = trRes.data?.ayahs.orEmpty()
            arAyahs.mapIndexed { idx, ar ->
                val surahNum = ar.surah?.number ?: 1
                val meta = QuranCatalog.surahByNumber(surahNum)
                AyahItem(
                    globalNumber = ar.number,
                    numberInSurah = ar.numberInSurah,
                    surahNumber = surahNum,
                    surahNameArabic = ar.surah?.name ?: meta.arabicName,
                    surahNameEnglish = ar.surah?.englishName ?: meta.englishName,
                    arabicText = ar.text,
                    translationText = trAyahs.getOrNull(idx)?.text.orEmpty(),
                    juz = ar.juz,
                    page = ar.page
                )
            }
        }
    }

    suspend fun searchVerses(
        keyword: String,
        translationOption: TranslationOption
    ): Result<List<VerseSearchMatch>> = withContext(Dispatchers.IO) {
        val clean = keyword.trim()
        if (clean.length < 2) return@withContext Result.success(emptyList())
        runCatching {
            val res = alQuranApi.searchVerses(clean, translationOption.edition)
            res.data?.matches.orEmpty().take(30).map { m ->
                VerseSearchMatch(
                    surahNumber = m.surah?.number ?: 1,
                    surahNameEnglish = m.surah?.englishName ?: QuranCatalog.surahByNumber(m.surah?.number ?: 1).englishName,
                    ayahNumberInSurah = m.numberInSurah,
                    text = m.text,
                    editionName = m.edition?.englishName ?: translationOption.label
                )
            }
        }
    }

    suspend fun toggleFavouriteReciter(reciterId: String, currentlyFav: Boolean) {
        withContext(Dispatchers.IO) {
            if (currentlyFav) dao.removeFavouriteReciter(reciterId)
            else dao.addFavouriteReciter(FavouriteReciterEntity(reciterId))
        }
    }

    suspend fun toggleFavouriteSurah(surahNumber: Int, currentlyFav: Boolean) {
        withContext(Dispatchers.IO) {
            if (currentlyFav) {
                dao.removeFavouriteSurah(surahNumber)
                dao.removeTrackFromPlaylist("pl_favourites", surahNumber)
            } else {
                dao.addFavouriteSurah(FavouriteSurahEntity(surahNumber))
                val existing = dao.getPlaylistTracksOnce("pl_favourites")
                if (existing.none { it.surahNumber == surahNumber }) {
                    dao.insertPlaylistTrack(
                        PlaylistTrackEntity(
                            playlistId = "pl_favourites",
                            surahNumber = surahNumber,
                            position = (existing.maxOfOrNull { it.position } ?: -1) + 1
                        )
                    )
                }
            }
        }
    }

    suspend fun createPlaylist(title: String, description: String) {
        val trimmed = title.trim()
        if (trimmed.isBlank()) return
        withContext(Dispatchers.IO) {
            dao.insertPlaylist(
                PlaylistEntity(
                    id = "custom_${UUID.randomUUID()}",
                    title = trimmed,
                    description = description.ifBlank { "Personal Quran playlist" },
                    categoryTag = "Custom",
                    isDefault = false
                )
            )
        }
    }

    suspend fun renamePlaylist(playlistId: String, newTitle: String) {
        val trimmed = newTitle.trim()
        if (trimmed.isBlank()) return
        withContext(Dispatchers.IO) {
            dao.renamePlaylist(playlistId, trimmed)
        }
    }

    suspend fun deletePlaylist(playlistId: String) {
        withContext(Dispatchers.IO) {
            dao.clearPlaylistTracks(playlistId)
            dao.deleteCustomPlaylist(playlistId)
        }
    }

    suspend fun addSurahToPlaylist(playlistId: String, surahNumber: Int) {
        withContext(Dispatchers.IO) {
            val current = dao.getPlaylistTracksOnce(playlistId)
            if (current.none { it.surahNumber == surahNumber }) {
                dao.insertPlaylistTrack(
                    PlaylistTrackEntity(
                        playlistId = playlistId,
                        surahNumber = surahNumber,
                        position = (current.maxOfOrNull { it.position } ?: -1) + 1
                    )
                )
            }
        }
    }

    suspend fun removeSurahFromPlaylist(playlistId: String, surahNumber: Int) {
        withContext(Dispatchers.IO) {
            dao.removeTrackFromPlaylist(playlistId, surahNumber)
        }
    }

    suspend fun moveTrackInPlaylist(playlistId: String, fromIndex: Int, toIndex: Int) {
        withContext(Dispatchers.IO) {
            val tracks = dao.getPlaylistTracksOnce(playlistId).sortedBy { it.position }.toMutableList()
            if (fromIndex !in tracks.indices || toIndex !in tracks.indices) return@withContext
            val item = tracks.removeAt(fromIndex)
            tracks.add(toIndex, item)
            dao.clearPlaylistTracks(playlistId)
            dao.insertPlaylistTracks(
                tracks.mapIndexed { index, track ->
                    PlaylistTrackEntity(
                        playlistId = playlistId,
                        surahNumber = track.surahNumber,
                        position = index
                    )
                }
            )
        }
    }

    suspend fun recordPlaybackStarted(surahNumber: Int, reciterId: String, reciterName: String) {
        withContext(Dispatchers.IO) {
            dao.upsertRecentlyPlayed(
                RecentlyPlayedEntity(
                    key = "${surahNumber}_${reciterId}",
                    surahNumber = surahNumber,
                    reciterId = reciterId,
                    reciterName = reciterName,
                    playedAt = System.currentTimeMillis()
                )
            )
            val surahKey = "surah_$surahNumber"
            val currentSurahCount = dao.getPlayCount(surahKey)?.count ?: 0
            val surahMeta = QuranCatalog.surahByNumber(surahNumber)
            dao.upsertPlayCount(
                PlayCountEntity(
                    key = surahKey,
                    type = "SURAH",
                    label = surahMeta.englishName,
                    refId = surahNumber.toString(),
                    count = currentSurahCount + 1
                )
            )
            val reciterKey = "reciter_$reciterId"
            val currentReciterCount = dao.getPlayCount(reciterKey)?.count ?: 0
            dao.upsertPlayCount(
                PlayCountEntity(
                    key = reciterKey,
                    type = "RECITER",
                    label = reciterName,
                    refId = reciterId,
                    count = currentReciterCount + 1
                )
            )
        }
    }

    suspend fun addListeningSeconds(seconds: Long) {
        if (seconds <= 0L) return
        withContext(Dispatchers.IO) {
            val dayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val existing = dao.getListeningStatForDay(dayKey)?.totalSeconds ?: 0L
            dao.upsertListeningStat(ListeningStatEntity(dayKey, existing + seconds))
        }
    }

    suspend fun toggleBookmark(ayah: AyahItem, currentlyBookmarked: Boolean) {
        withContext(Dispatchers.IO) {
            if (currentlyBookmarked) {
                dao.deleteBookmark(ayah.globalNumber)
            } else {
                dao.insertBookmark(
                    ReadingBookmarkEntity(
                        globalAyahNumber = ayah.globalNumber,
                        surahNumber = ayah.surahNumber,
                        ayahNumberInSurah = ayah.numberInSurah,
                        surahNameEnglish = ayah.surahNameEnglish,
                        arabicSnippet = ayah.arabicText.take(120),
                        translationSnippet = ayah.translationText.take(140)
                    )
                )
            }
        }
    }

    // Settings & Snapshots
    suspend fun setBackgroundTheme(theme: BackgroundTheme) = settingsStore.setBackgroundTheme(theme)
    suspend fun setAnimationsEnabled(enabled: Boolean) = settingsStore.setAnimationsEnabled(enabled)
    suspend fun setReaderLightMode(light: Boolean) = settingsStore.setReaderLightMode(light)
    suspend fun setArabicFontSize(sizeSp: Float) = settingsStore.setArabicFontSize(sizeSp)
    suspend fun setTranslationOption(option: TranslationOption) = settingsStore.setTranslationOption(option)
    suspend fun setDefaultReciterId(reciterId: String) = settingsStore.setDefaultReciterId(reciterId)
    suspend fun setDefaultPlaybackSpeed(speed: Float) = settingsStore.setDefaultPlaybackSpeed(speed)
    suspend fun setAudioQuality(quality: AudioQuality) = settingsStore.setAudioQuality(quality)
    suspend fun setAppLanguage(language: String) = settingsStore.setAppLanguage(language)
    suspend fun saveReadingPosition(position: ReadingPosition) = settingsStore.saveReadingPosition(position)
    suspend fun saveLastPlayback(surahNumber: Int, reciterId: String, positionMs: Long, durationMs: Long) =
        settingsStore.saveLastPlayback(surahNumber, reciterId, positionMs, durationMs)
    suspend fun addRecentSearch(query: String) = settingsStore.addRecentSearch(query)
    suspend fun clearRecentSearches() = settingsStore.clearRecentSearches()

    suspend fun resetAllLocalData() {
        withContext(Dispatchers.IO) {
            dao.clearFavouriteReciters()
            dao.clearFavouriteSurahs()
            dao.clearAllPlaylistTracks()
            dao.clearPlaylists()
            dao.clearRecentlyPlayed()
            dao.clearListeningStats()
            dao.clearPlayCounts()
            dao.clearBookmarks()
            settingsStore.resetAllPreferences()
            seedDefaultPlaylistsInternal()
        }
    }

    private fun parseSurahList(raw: String): List<Int> =
        raw.split(",").mapNotNull { it.trim().toIntOrNull() }.filter { it in 1..114 }

    private fun ensureHttpsTrailingSlash(url: String): String {
        val https = url.trim().replace("http://", "https://")
        return if (https.endsWith("/")) https else "$https/"
    }

    private fun normalizeName(name: String): String =
        name.lowercase(Locale.US)
            .replace("al-", "")
            .replace("el-", "")
            .replace("-", " ")
            .replace(Regex("[^a-z0-9 ]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
}
