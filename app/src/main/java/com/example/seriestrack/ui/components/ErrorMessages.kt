package com.example.seriestrack.ui.components

import androidx.annotation.StringRes
import com.example.seriestrack.R
import com.example.seriestrack.data.repository.ShowNotFoundException
import retrofit2.HttpException
import java.io.IOException

/**
 * Traduit une erreur technique en message pour l'utilisateur.
 * On renvoie l'identifiant d'une chaîne de strings.xml (et non un texte) : le ViewModel n'a pas
 * besoin de Context, et tous les textes visibles restent dans les ressources.
 */
@StringRes
fun Throwable.toMessageRes(): Int = when (this) {
    is ShowNotFoundException -> R.string.error_show_not_found
    is HttpException -> R.string.error_server // le serveur a répondu 4xx / 5xx
    is IOException -> R.string.error_network // pas de réseau, délai dépassé, hôte introuvable…
    else -> R.string.error_unexpected // réponse JSON inattendue, etc.
}
