package com.example.seriestrack.data.remote

import com.example.seriestrack.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Point unique de création du client Retrofit (singleton Kotlin).
 * Hilt le fournit ensuite au reste de l'application (voir `di/NetworkModule`).
 */
object RetrofitInstance {

    /** URL de base de l'API : Retrofit exige qu'elle se termine par « / ». */
    private const val BASE_URL = "https://www.episodate.com/api/"

    /** Affiche chaque requête et sa réponse dans Logcat (filtre « okhttp »), en debug uniquement. */
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    /** Créé au premier usage (`by lazy`), puis réutilisé. */
    val api: EpisodateApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EpisodateApi::class.java)
    }
}
