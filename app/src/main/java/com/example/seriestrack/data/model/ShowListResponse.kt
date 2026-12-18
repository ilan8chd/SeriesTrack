package com.example.seriestrack.data.model

import com.google.gson.annotations.SerializedName

/**
 * Réponse paginée des endpoints `most-popular?page=N` et `search?q=…&page=N`.
 *
 * @property total nombre total de séries correspondantes
 * @property page numéro de la page renvoyée (attention : une page trop grande renvoie la page 1)
 * @property pages nombre total de pages : c'est à nous de ne pas demander au-delà
 * @property tvShows les séries de la page (20 au maximum)
 */
data class ShowListResponse(
    val total: Int = 0,
    val page: Int = 0,
    val pages: Int = 0,
    @SerializedName("tv_shows") val tvShows: List<TvShow> = emptyList(),
)
