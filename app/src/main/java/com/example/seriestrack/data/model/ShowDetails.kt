package com.example.seriestrack.data.model

import com.google.gson.annotations.SerializedName

/**
 * Fiche complète d'une série (`show-details`). Les dates de l'API sont en GMT.
 *
 * Points relevés à l'étape 0 :
 * - `rating` arrive en texte (« 9.1052 ») ou en nombre (0 quand personne n'a voté) :
 *   on le lit en `String` (Gson accepte les deux) puis on le convertit avec [ratingValue] ;
 * - `description` contient du HTML (`<b>`, `<br>`, liens…) à nettoyer avant affichage ;
 * - `countdown` vaut `null` s'il n'y a pas d'épisode à venir ;
 * - `youtube_link`, `end_date` et `network` peuvent valoir `null`.
 */
data class ShowDetails(
    val id: Int = 0,
    val name: String = "",
    val permalink: String = "",
    val url: String? = null,
    val description: String? = null,
    @SerializedName("description_source") val descriptionSource: String? = null,
    @SerializedName("start_date") val startDate: String? = null,
    @SerializedName("end_date") val endDate: String? = null,
    val country: String? = null,
    val status: String? = null,
    val runtime: Int? = null,
    val network: String? = null,
    @SerializedName("youtube_link") val youtubeLink: String? = null,
    @SerializedName("image_path") val imagePath: String? = null,
    @SerializedName("image_thumbnail_path") val imageThumbnailPath: String? = null,
    val rating: String? = null,
    @SerializedName("rating_count") val ratingCount: Int? = null,
    val countdown: Countdown? = null,
    val genres: List<String> = emptyList(),
    val pictures: List<String> = emptyList(),
    val episodes: List<Episode> = emptyList(),
) {
    /** Note sur 10, ou `null` si la série n'a pas encore été notée (l'API renvoie alors 0). */
    val ratingValue: Double?
        get() = rating?.toDoubleOrNull()?.takeIf { it > 0.0 }
}

/** Un épisode de la liste `episodes`. `air_date` est au format « yyyy-MM-dd HH:mm:ss » (GMT). */
data class Episode(
    val season: Int = 0,
    val episode: Int = 0,
    val name: String? = null,
    @SerializedName("air_date") val airDate: String? = null,
)

/** Le prochain épisode à diffuser (même structure qu'un [Episode]), ou absent. */
data class Countdown(
    val season: Int = 0,
    val episode: Int = 0,
    val name: String? = null,
    @SerializedName("air_date") val airDate: String? = null,
)
