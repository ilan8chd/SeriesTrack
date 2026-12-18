package com.example.seriestrack

import com.example.seriestrack.data.model.Episode
import com.example.seriestrack.data.model.ShowDetails
import com.example.seriestrack.data.model.ShowDetailsResponse
import com.example.seriestrack.data.model.ShowListResponse
import com.example.seriestrack.data.model.TvShow
import com.example.seriestrack.data.remote.EpisodateApi
import kotlinx.coroutines.CompletableDeferred

/**
 * Fausse API pour les tests : pas de réseau, des réponses prévisibles, et un journal des appels
 * pour vérifier qu'on ne demande jamais une page en double ni au-delà de la dernière.
 */
class FakeEpisodateApi : EpisodateApi {

    /** Nombre de pages des séries populaires. */
    var popularPages = 3

    /** Nombre de pages de résultats par recherche (recherche absente = aucun résultat). */
    val searchPages = mutableMapOf<String, Int>()

    /** Fiche renvoyée par `show-details` ; null simule la réponse `{"tvShow":[]}`. */
    var details: ShowDetails? = ShowDetails(
        id = 29560,
        name = "Arrow",
        permalink = "arrow",
        episodes = listOf(Episode(1, 1, "Pilot", "2012-10-11 00:00:00")),
    )

    /** Si non null, le prochain appel échoue avec cette exception (une seule fois). */
    var nextError: Throwable? = null

    /** Si non null, chaque appel attend que ce verrou soit libéré (réseau lent). */
    var gate: CompletableDeferred<Unit>? = null

    /** Page renvoyée à la place de celle demandée (l'API renvoie la page 1 si la page n'existe pas). */
    var pageOverride: Int? = null

    /** Journal des appels : "popular:2", "search:arrow:1", "details:arrow"… */
    val calls = mutableListOf<String>()

    override suspend fun getPopular(page: Int): ShowListResponse {
        calls += "popular:$page"
        return respond(listName = "popular", page = page, pages = popularPages)
    }

    override suspend fun search(query: String, page: Int): ShowListResponse {
        calls += "search:$query:$page"
        return respond(listName = query, page = page, pages = searchPages[query] ?: 0)
    }

    override suspend fun getDetails(permalink: String): ShowDetailsResponse {
        calls += "details:$permalink"
        awaitAndMaybeFail()
        return ShowDetailsResponse(details?.copy(permalink = permalink))
    }

    private suspend fun respond(listName: String, page: Int, pages: Int): ShowListResponse {
        awaitAndMaybeFail()
        if (pages == 0) return ShowListResponse(total = 0, page = 1, pages = 0, tvShows = emptyList())
        val servedPage = pageOverride ?: page
        return ShowListResponse(
            total = pages * PAGE_SIZE,
            page = servedPage,
            pages = pages,
            tvShows = List(PAGE_SIZE) { index -> show(listName, servedPage, index) },
        )
    }

    private suspend fun awaitAndMaybeFail() {
        gate?.await()
        nextError?.let { error ->
            nextError = null
            throw error
        }
    }

    companion object {
        const val PAGE_SIZE = 20

        /**
         * La première série de chaque page (à partir de la 2e) reprend la dernière de la page
         * précédente : c'est le doublon que le ViewModel doit retirer.
         */
        fun show(listName: String, page: Int, index: Int): TvShow {
            val (idPage, idIndex) = if (page > 1 && index == 0) (page - 1) to (PAGE_SIZE - 1) else page to index
            val id = (listName.hashCode() and 0xFFFF) * 100_000 + idPage * 1_000 + idIndex
            return TvShow(id = id, name = "$listName $id", permalink = "$listName-$id", status = "Running")
        }
    }
}
