package com.example.data.network

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// ---------- Al-Quran Cloud API (https://api.alquran.cloud/v1/) ----------

interface AlQuranCloudApi {
    @GET("surah")
    suspend fun getAllSurahs(): SurahListResponse

    @GET("surah/{number}/editions/{editions}")
    suspend fun getSurahEditions(
        @Path("number") surahNumber: Int,
        @Path("editions") editions: String
    ): SurahEditionsResponse

    @GET("juz/{juz}/{edition}")
    suspend fun getJuz(
        @Path("juz") juzNumber: Int,
        @Path("edition") edition: String
    ): JuzOrPageResponse

    @GET("page/{page}/{edition}")
    suspend fun getPage(
        @Path("page") pageNumber: Int,
        @Path("edition") edition: String
    ): JuzOrPageResponse

    @GET("search/{keyword}/all/{edition}")
    suspend fun searchVerses(
        @Path("keyword") keyword: String,
        @Path("edition") edition: String
    ): QuranSearchResponse
}

@JsonClass(generateAdapter = true)
data class SurahListResponse(
    val code: Int,
    val status: String,
    val data: List<SurahApiDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SurahApiDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val englishNameTranslation: String,
    val numberOfAyahs: Int,
    val revelationType: String
)

@JsonClass(generateAdapter = true)
data class SurahEditionsResponse(
    val code: Int,
    val status: String,
    val data: List<SurahEditionDataDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SurahEditionDataDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val englishNameTranslation: String,
    val revelationType: String,
    val numberOfAyahs: Int,
    val ayahs: List<AyahApiDto> = emptyList(),
    val edition: EditionInfoDto? = null
)

@JsonClass(generateAdapter = true)
data class JuzOrPageResponse(
    val code: Int,
    val status: String,
    val data: JuzOrPageDataDto? = null
)

@JsonClass(generateAdapter = true)
data class JuzOrPageDataDto(
    val number: Int = 1,
    val ayahs: List<AyahWithSurahDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AyahApiDto(
    val number: Int,
    val text: String,
    val numberInSurah: Int,
    val juz: Int,
    val page: Int
)

@JsonClass(generateAdapter = true)
data class AyahWithSurahDto(
    val number: Int,
    val text: String,
    val numberInSurah: Int,
    val juz: Int,
    val page: Int,
    val surah: SurahApiDto? = null
)

@JsonClass(generateAdapter = true)
data class EditionInfoDto(
    val identifier: String = "",
    val language: String = "",
    val name: String = "",
    val englishName: String = ""
)

@JsonClass(generateAdapter = true)
data class QuranSearchResponse(
    val code: Int,
    val status: String,
    val data: QuranSearchDataDto? = null
)

@JsonClass(generateAdapter = true)
data class QuranSearchDataDto(
    val count: Int = 0,
    val matches: List<SearchMatchDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SearchMatchDto(
    val number: Int,
    val text: String,
    val numberInSurah: Int,
    val surah: SurahApiDto? = null,
    val edition: EditionInfoDto? = null
)

// ---------- MP3Quran API v3 (https://www.mp3quran.net/api/v3/) ----------

interface Mp3QuranApi {
    @GET("reciters")
    suspend fun getReciters(
        @Query("language") language: String = "eng"
    ): Mp3QuranRecitersResponse
}

@JsonClass(generateAdapter = true)
data class Mp3QuranRecitersResponse(
    val reciters: List<Mp3QuranReciterDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class Mp3QuranReciterDto(
    val id: Int,
    val name: String,
    val moshaf: List<MoshafDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class MoshafDto(
    val id: Int,
    val name: String,
    val server: String,
    @Json(name = "surah_total") val surahTotal: Int = 0,
    @Json(name = "surah_list") val surahList: String = ""
)
