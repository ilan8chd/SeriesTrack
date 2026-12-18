package com.example.seriestrack.data.repository

import com.example.seriestrack.data.model.ShowDetails
import com.example.seriestrack.data.model.ShowListResponse
import com.example.seriestrack.data.remote.EpisodateApi
import kotlinx.coroutines.CancellationException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Seule porte d'entrée vers les données : les ViewModels ne connaissent ni Retrofit ni le JSON.
 * Chaque fonction renvoie un [Result] (succès ou échec) au lieu de lever une exception.
 * Rien n'est stocké sur l'appareil : chaque appel interroge l'API.
 *
 * `@Inject constructor` : Hilt sait créer ce Repository en lui fournissant [EpisodateApi].
 */
@Singleton
class ShowRepository @Inject constructor(
    private val api: EpisodateApi,
) {

    suspend fun getPopularShows(page: Int): Result<ShowListResponse> =
        safeApiCall { api.getPopular(page) }

    suspend fun searchShows(query: String, page: Int): Result<ShowListResponse> =
        safeApiCall { api.search(query, page) }

    /** Échoue avec [ShowNotFoundException] si l'API ne connaît pas ce permalink. */
    suspend fun getShowDetails(permalink: String): Result<ShowDetails> =
        safeApiCall { api.getDetails(permalink).tvShow ?: throw ShowNotFoundException(permalink) }
}

/** L'API a répondu `{"tvShow":[]}` : aucune série ne correspond à ce permalink. */
class ShowNotFoundException(permalink: String) : Exception("Série introuvable : $permalink")

/**
 * Comme `runCatching`, mais sans avaler la [CancellationException] : quand une nouvelle
 * recherche annule la précédente, la coroutine annulée doit s'arrêter, pas afficher une erreur.
 */
private inline fun <T> safeApiCall(call: () -> T): Result<T> =
    try {
        Result.success(call())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
