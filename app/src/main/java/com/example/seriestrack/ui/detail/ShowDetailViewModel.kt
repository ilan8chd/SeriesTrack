package com.example.seriestrack.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.seriestrack.data.model.Episode
import com.example.seriestrack.data.repository.ShowRepository
import com.example.seriestrack.navigation.ShowDetail
import com.example.seriestrack.ui.components.toMessageRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel de la fiche détaillée.
 *
 * Le permalink vient directement de la route typée [ShowDetail] grâce au [SavedStateHandle]
 * (rempli par Navigation Compose) : l'écran n'a pas à le transmettre.
 *
 * Le constructeur principal reçoit le permalink déjà lu : les tests unitaires l'utilisent, car
 * `toRoute()` a besoin des classes Android (Bundle), absentes des tests sur la JVM.
 */
@HiltViewModel
class ShowDetailViewModel internal constructor(
    private val permalink: String,
    private val repository: ShowRepository,
) : ViewModel() {

    /** Constructeur utilisé par Hilt : lit le permalink dans les arguments de la route. */
    @Inject
    constructor(savedStateHandle: SavedStateHandle, repository: ShowRepository) :
        this(savedStateHandle.toRoute<ShowDetail>().permalink, repository)

    private val _uiState = MutableStateFlow<ShowDetailUiState>(ShowDetailUiState.Loading)
    val uiState: StateFlow<ShowDetailUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadDetails() // un seul appel à la création, pas à chaque recomposition
    }

    /** Bouton « Réessayer » de l'état d'erreur. */
    fun retry() = loadDetails()

    private fun loadDetails() {
        if (loadJob?.isActive == true) return // pas d'appel en double
        _uiState.value = ShowDetailUiState.Loading
        loadJob = viewModelScope.launch {
            repository.getShowDetails(permalink)
                .onSuccess { show ->
                    _uiState.value = ShowDetailUiState.Success(show, show.episodes.toSeasons())
                }
                .onFailure { error ->
                    _uiState.value = ShowDetailUiState.Error(error.toMessageRes())
                }
        }
    }
}

/**
 * Trie les épisodes et les groupe par saison. Les doublons (même saison et même numéro) sont
 * retirés : chaque ligne de la LazyColumn a ainsi une clé unique.
 */
internal fun List<Episode>.toSeasons(): List<Season> =
    distinctBy { it.season to it.episode }
        .sortedWith(compareBy(Episode::season, Episode::episode))
        .groupBy(Episode::season)
        .map { (number, episodes) -> Season(number, episodes) }
