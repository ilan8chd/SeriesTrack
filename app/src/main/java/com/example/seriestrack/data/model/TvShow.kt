package com.example.seriestrack.data.model

import com.google.gson.annotations.SerializedName

/**
 * Une série telle qu'elle apparaît dans les listes de l'API (`most-popular` et `search`,
 * tableau `tv_shows`).
 *
 * Toutes les propriétés ont une valeur par défaut : Kotlin génère alors un constructeur sans
 * argument, que Gson utilise. Un champ absent du JSON garde ainsi sa valeur par défaut au lieu
 * de se retrouver à `null` dans une propriété non nullable.
 *
 * Les champs nullables correspondent à ce qu'on a relevé à l'étape 0 :
 * `end_date` vaut souvent `null` (même pour des séries terminées), `network` peut manquer,
 * `start_date` peut être vide ou dans un autre format (« 2009 », « Aug/03/2007 »).
 */
data class TvShow(
    val id: Int = 0,
    val name: String = "",
    val permalink: String = "",
    @SerializedName("start_date") val startDate: String? = null,
    @SerializedName("end_date") val endDate: String? = null,
    val country: String? = null,
    val network: String? = null,
    val status: String? = null,
    @SerializedName("image_thumbnail_path") val imageThumbnailPath: String? = null,
)
