package com.example.seriestrack.ui.list

import androidx.annotation.StringRes
import com.example.seriestrack.data.model.TvShow

/**
 * État de l'écran liste, exposé par [ShowListViewModel] dans un StateFlow.
 * L'interface scellée oblige le `when` de l'écran à traiter les trois cas.
 */
sealed interface ShowListUiState {

    /** Chargement de la première page : rien à afficher pour l'instant. */
    data object Loading : ShowListUiState

    /**
     * Au moins une page a été reçue. Une liste vide correspond à l'état « aucun résultat ».
     *
     * @property shows liste cumulée de toutes les pages chargées, sans doublon
     * @property query recherche affichée ("" = séries populaires)
     * @property canLoadMore faux une fois la dernière page (`pages`) atteinte
     * @property isLoadingMore une page suivante est en cours de chargement (indicateur en bas)
     * @property loadMoreError échec de la page suivante : message + bouton « Réessayer » en bas
     * @property isRefreshing rafraîchissement par « tirer pour rafraîchir » en cours
     * @property userMessage message ponctuel à afficher dans une Snackbar
     */
    data class Success(
        val shows: List<TvShow>,
        val query: String,
        val totalResults: Int,
        val canLoadMore: Boolean,
        val isLoadingMore: Boolean = false,
        @param:StringRes val loadMoreError: Int? = null,
        val isRefreshing: Boolean = false,
        @param:StringRes val userMessage: Int? = null,
    ) : ShowListUiState

    /** Échec du chargement de la première page : message + bouton « Réessayer ». */
    data class Error(
        @param:StringRes val message: Int,
        val query: String,
    ) : ShowListUiState
}
