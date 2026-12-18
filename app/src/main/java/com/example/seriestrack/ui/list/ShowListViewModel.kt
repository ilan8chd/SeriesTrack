package com.example.seriestrack.ui.list

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.seriestrack.R
import com.example.seriestrack.data.model.ShowListResponse
import com.example.seriestrack.data.model.TvShow
import com.example.seriestrack.data.repository.ShowRepository
import com.example.seriestrack.ui.components.toMessageRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel de l'écran liste : recherche et pagination.
 *
 * - Sans recherche, on affiche `most-popular` ; avec une recherche, `search`.
 * - La pagination est gérée ici : page courante, nombre total de pages (dans l'état), liste
 *   cumulée sans doublon, et jamais deux chargements en même temps ([loadJob]).
 * - Le texte saisi est conservé dans le [SavedStateHandle] : il survit à la rotation et même
 *   à l'arrêt du processus par Android. Ce n'est pas de la persistance : rien n'est écrit sur
 *   l'appareil par l'application.
 */
@OptIn(FlowPreview::class)
@HiltViewModel
class ShowListViewModel @Inject constructor(
    private val repository: ShowRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    /** Texte du champ de recherche, tel que l'utilisateur le tape. */
    val query: StateFlow<String> = savedStateHandle.getStateFlow(KEY_QUERY, "")

    private val _uiState = MutableStateFlow<ShowListUiState>(ShowListUiState.Loading)
    val uiState: StateFlow<ShowListUiState> = _uiState.asStateFlow()

    /** Recherche dont les résultats sont affichés ("" = séries populaires). */
    private var activeQuery = query.value.trim()

    /** Dernière page reçue pour [activeQuery]. */
    private var currentPage = 0

    /** Chargement en cours (première page, page suivante ou rafraîchissement). */
    private var loadJob: Job? = null

    init {
        // Chargement initial ici, et non dans un composable : il n'a lieu qu'une fois,
        // pas à chaque recomposition ni à chaque rotation de l'écran.
        loadFirstPage(activeQuery)

        // Bonus « recherche en direct » : on lance la recherche quand l'utilisateur
        // arrête de taper pendant 500 ms (debounce), pour limiter les appels à l'API.
        viewModelScope.launch {
            query
                .drop(1) // la valeur initiale est déjà chargée ci-dessus
                .debounce(SEARCH_DEBOUNCE_MS)
                .map { it.trim() }
                .distinctUntilChanged()
                .collect { text -> showListFor(text) }
        }
    }

    fun onQueryChange(text: String) {
        savedStateHandle[KEY_QUERY] = text
    }

    /** Recherche validée au clavier : on n'attend pas le délai du debounce. */
    fun onSearch() {
        showListFor(query.value.trim())
    }

    /** Effacer la recherche ramène immédiatement aux séries populaires. */
    fun onClearQuery() {
        savedStateHandle[KEY_QUERY] = ""
        showListFor("")
    }

    /** Appelée par l'écran quand l'utilisateur approche du bas de la grille. */
    fun loadNextPage() {
        val state = _uiState.value as? ShowListUiState.Success ?: return
        // Garde-fous : dernière page atteinte, erreur à corriger d'abord (bouton « Réessayer »),
        // ou chargement déjà en cours : aucun appel en double.
        if (!state.canLoadMore || state.isLoadingMore || state.loadMoreError != null) return
        if (loadJob?.isActive == true) return

        val listQuery = activeQuery
        val nextPage = currentPage + 1
        _uiState.value = state.copy(isLoadingMore = true)
        loadJob = viewModelScope.launch {
            fetchPage(listQuery, nextPage)
                .onSuccess { response ->
                    // L'API renvoie la page 1 si on demande une page qui n'existe pas :
                    // on vérifie donc que la page reçue est bien celle demandée.
                    val isExpectedPage = response.page == nextPage
                    if (isExpectedPage) currentPage = nextPage
                    updateSuccess { current ->
                        current.copy(
                            shows = if (isExpectedPage) {
                                (current.shows + response.tvShows).distinctBy(TvShow::id)
                            } else {
                                current.shows
                            },
                            totalResults = response.total,
                            canLoadMore = isExpectedPage && nextPage < response.pages,
                            isLoadingMore = false,
                        )
                    }
                }
                .onFailure { error ->
                    updateSuccess { it.copy(isLoadingMore = false, loadMoreError = error.toMessageRes()) }
                }
        }
    }

    /** Bouton « Réessayer » : relance la première page ou la page suivante qui a échoué. */
    fun retry() {
        when (val state = _uiState.value) {
            is ShowListUiState.Error -> loadFirstPage(activeQuery)
            is ShowListUiState.Success -> if (state.loadMoreError != null) {
                _uiState.value = state.copy(loadMoreError = null)
                loadNextPage()
            }
            ShowListUiState.Loading -> Unit
        }
    }

    /** Bonus « tirer pour rafraîchir » : recharge la page 1 en gardant la liste visible. */
    fun refresh() {
        val state = _uiState.value
        if (state !is ShowListUiState.Success) {
            loadFirstPage(activeQuery)
            return
        }
        if (state.isRefreshing) return

        loadJob?.cancel()
        val listQuery = activeQuery
        _uiState.value = state.copy(isRefreshing = true, isLoadingMore = false, loadMoreError = null)
        loadJob = viewModelScope.launch {
            fetchPage(listQuery, page = 1)
                .onSuccess { response ->
                    currentPage = 1
                    _uiState.value = response.toSuccess(listQuery)
                }
                .onFailure {
                    updateSuccess { current ->
                        current.copy(isRefreshing = false, userMessage = R.string.refresh_error)
                    }
                }
        }
    }

    /** L'écran a affiché la Snackbar : on retire le message de l'état. */
    fun onUserMessageShown() {
        updateSuccess { it.copy(userMessage = null) }
    }

    /** Affiche la liste de [newQuery], sauf si c'est déjà celle à l'écran (pas d'appel inutile). */
    private fun showListFor(newQuery: String) {
        if (newQuery == activeQuery && _uiState.value !is ShowListUiState.Error) return
        loadFirstPage(newQuery)
    }

    /** Nouvelle liste : on repart toujours de la page 1. */
    private fun loadFirstPage(newQuery: String) {
        activeQuery = newQuery
        loadJob?.cancel() // une ancienne recherche encore en cours ne doit plus rien afficher
        _uiState.value = ShowListUiState.Loading
        loadJob = viewModelScope.launch {
            fetchPage(newQuery, page = 1)
                .onSuccess { response ->
                    currentPage = 1
                    _uiState.value = response.toSuccess(newQuery)
                }
                .onFailure { error ->
                    _uiState.value = ShowListUiState.Error(error.toMessageRes(), newQuery)
                }
        }
    }

    private suspend fun fetchPage(query: String, page: Int): Result<ShowListResponse> =
        if (query.isEmpty()) {
            repository.getPopularShows(page)
        } else {
            repository.searchShows(query, page)
        }

    private fun ShowListResponse.toSuccess(query: String) = ShowListUiState.Success(
        shows = tvShows.distinctBy(TvShow::id),
        query = query,
        totalResults = total,
        canLoadMore = 1 < pages,
    )

    /** Modifie l'état seulement s'il s'agit d'un Success (sinon ne change rien). */
    private inline fun updateSuccess(transform: (ShowListUiState.Success) -> ShowListUiState.Success) {
        _uiState.update { state ->
            if (state is ShowListUiState.Success) transform(state) else state
        }
    }

    companion object {
        const val SEARCH_DEBOUNCE_MS = 500L
        private const val KEY_QUERY = "query"
    }
}
