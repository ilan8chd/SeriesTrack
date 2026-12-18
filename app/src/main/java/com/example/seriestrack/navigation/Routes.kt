package com.example.seriestrack.navigation

import kotlinx.serialization.Serializable

/**
 * Routes typées de Navigation Compose : plus de chaînes « detail/{id} » à construire à la main.
 * Le plugin kotlinx.serialization génère le code qui transforme ces classes en routes.
 */

/** Écran de départ : la liste des séries (populaires ou résultats de recherche). */
@Serializable
data object ShowList

/** Fiche d'une série. Sa propriété est l'argument de navigation, lu par le ViewModel. */
@Serializable
data class ShowDetail(val permalink: String)
