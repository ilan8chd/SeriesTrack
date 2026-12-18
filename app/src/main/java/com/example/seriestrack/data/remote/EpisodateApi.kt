package com.example.seriestrack.data.remote

import com.example.seriestrack.data.model.ShowDetailsResponse
import com.example.seriestrack.data.model.ShowListResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Les trois endpoints (GET, sans authentification) de l'API EpisoDate.
 * Retrofit génère l'implémentation ; les fonctions `suspend` s'exécutent hors du thread principal.
 */
interface EpisodateApi {

    /** Séries les plus populaires, par ordre décroissant. */
    @GET("most-popular")
    suspend fun getPopular(@Query("page") page: Int): ShowListResponse

    /** Recherche approximative par nom. */
    @GET("search")
    suspend fun search(
        @Query("q") query: String,
        @Query("page") page: Int,
    ): ShowListResponse

    /** Fiche complète d'une série, à partir de son permalink (ou de son id). */
    @GET("show-details")
    suspend fun getDetails(@Query("q") permalink: String): ShowDetailsResponse
}
