package com.example

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.example.audio.QuranPlayerController
import com.example.data.local.LoveQuranDatabase
import com.example.data.local.SettingsStore
import com.example.data.network.AlQuranCloudApi
import com.example.data.network.Mp3QuranApi
import com.example.data.repository.QuranRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class LoveQuranApplication : Application(), ImageLoaderFactory {

    lateinit var repository: QuranRepository
        private set

    lateinit var playerController: QuranPlayerController
        private set

    private lateinit var okHttpClient: OkHttpClient

    override fun onCreate() {
        super.onCreate()

        okHttpClient = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", "LoveQuranAndroid/1.0 (https://lovequran.app)")
                    .build()
                chain.proceed(request)
            }
            .build()

        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()

        val alQuranApi = Retrofit.Builder()
            .baseUrl("https://api.alquran.cloud/v1/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AlQuranCloudApi::class.java)

        val mp3QuranApi = Retrofit.Builder()
            .baseUrl("https://www.mp3quran.net/api/v3/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(Mp3QuranApi::class.java)

        val db = LoveQuranDatabase.getInstance(this)
        val settingsStore = SettingsStore(this)

        repository = QuranRepository(
            dao = db.quranDao(),
            settingsStore = settingsStore,
            alQuranApi = alQuranApi,
            mp3QuranApi = mp3QuranApi
        )
        playerController = QuranPlayerController(this, repository)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .okHttpClient(okHttpClient)
            .crossfade(true)
            .build()
    }
}
