package com.example.di

import android.content.Context
import androidx.room.Room
import com.example.data.local.AppDatabase
import com.example.data.remote.PlayConsoleApi
import com.example.data.repository.AppRepositoryImpl
import com.example.domain.repository.AppRepository
import com.example.domain.usecase.GetAppStatusUseCase
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

interface AppContainer {
    val appRepository: AppRepository
    val getAppStatusUseCase: GetAppStatusUseCase
}

class AppContainerImpl(private val context: Context) : AppContainer {

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()
    }

    private val playConsoleApi: PlayConsoleApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://www.googleapis.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(PlayConsoleApi::class.java)
    }

    private val database: AppDatabase by lazy {
        Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "play_status_tracker.db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    override val appRepository: AppRepository by lazy {
        AppRepositoryImpl(
            appDao = database.appDao(),
            playConsoleApi = playConsoleApi,
            okHttpClient = okHttpClient
        )
    }

    override val getAppStatusUseCase: GetAppStatusUseCase by lazy {
        GetAppStatusUseCase(appRepository)
    }
}
