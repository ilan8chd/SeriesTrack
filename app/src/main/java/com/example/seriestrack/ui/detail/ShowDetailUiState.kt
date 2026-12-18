package com.example.seriestrack.ui.detail

import androidx.annotation.StringRes
import com.example.seriestrack.data.model.Episode
import com.example.seriestrack.data.model.ShowDetails

/** État de la fiche détaillée, exposé par [ShowDetailViewModel] dans un StateFlow. */
sealed interface ShowDetailUiState {

    data object Loading : ShowDetailUiState

    /**
     * @property show la fiche reçue de l'API
     * @property seasons les épisodes déjà triés et groupés par saison (un stickyHeader par saison)
     */
    data class Success(
        val show: ShowDetails,
        val seasons: List<Season>,
    ) : ShowDetailUiState

    data class Error(@param:StringRes val message: Int) : ShowDetailUiState
}

/** Les épisodes d'une saison (la saison 0 regroupe les épisodes spéciaux). */
data class Season(
    val number: Int,
    val episodes: List<Episode>,
)
