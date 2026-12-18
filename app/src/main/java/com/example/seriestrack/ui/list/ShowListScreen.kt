package com.example.seriestrack.ui.list

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.seriestrack.R
import com.example.seriestrack.ui.components.EmptyView
import com.example.seriestrack.ui.components.ErrorView
import com.example.seriestrack.ui.components.Wordmark
import com.example.seriestrack.ui.components.appLocale
import com.example.seriestrack.ui.preview.PreviewData
import com.example.seriestrack.ui.theme.SeriesTrackTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import java.text.NumberFormat

/** On demande la page suivante quand il reste moins de 6 éléments à afficher. */
private const val LOAD_MORE_THRESHOLD = 6

/** Largeur minimale d'une affiche : 3 colonnes sur un téléphone, davantage sur tablette. */
internal val GridMinCell = 112.dp

/**
 * Sur un écran bas (téléphone en paysage), des affiches un peu plus étroites : 3 colonnes tiennent
 * dans le volet de la liste, et une rangée entière reste visible sous la recherche.
 */
internal val GridMinCellCompact = 96.dp
internal val GridSpacing = 10.dp

/**
 * Écran 1 : barre de recherche en haut, grille paginée en dessous.
 * L'écran ne connaît pas le NavController : il signale le clic sur une série avec [onShowClick].
 *
 * @param selectedPermalink série dont la fiche est affichée à côté (tablette / paysage)
 * @param compactHeight écran bas (téléphone en paysage) : la grille se resserre
 */
@Composable
fun ShowListScreen(
    onShowClick: (permalink: String) -> Unit,
    modifier: Modifier = Modifier,
    selectedPermalink: String? = null,
    compactHeight: Boolean = false,
    viewModel: ShowListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()

    ShowListContent(
        uiState = uiState,
        query = query,
        onQueryChange = viewModel::onQueryChange,
        onSearch = viewModel::onSearch,
        onClearQuery = viewModel::onClearQuery,
        onShowClick = onShowClick,
        onLoadMore = viewModel::loadNextPage,
        onRetry = viewModel::retry,
        onRefresh = viewModel::refresh,
        onUserMessageShown = viewModel::onUserMessageShown,
        modifier = modifier,
        selectedPermalink = selectedPermalink,
        compactHeight = compactHeight,
    )
}

/** Version sans ViewModel de l'écran : elle affiche un état et remonte les événements. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowListContent(
    uiState: ShowListUiState,
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClearQuery: () -> Unit,
    onShowClick: (permalink: String) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onUserMessageShown: () -> Unit,
    modifier: Modifier = Modifier,
    selectedPermalink: String? = null,
    compactHeight: Boolean = false,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    // La barre du titre se replie quand on descend dans la grille et revient dès qu'on remonte :
    // les affiches gagnent sa hauteur, ce qui compte surtout en paysage.
    val topBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topBarState)
    val gridMinCell = if (compactHeight) GridMinCellCompact else GridMinCell

    // Message ponctuel (échec du rafraîchissement) : affiché une fois, puis retiré de l'état.
    val userMessage = (uiState as? ShowListUiState.Success)?.userMessage
    if (userMessage != null) {
        val text = stringResource(userMessage)
        LaunchedEffect(userMessage) {
            snackbarHostState.showSnackbar(text)
            onUserMessageShown()
        }
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Wordmark() },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
                scrollBehavior = scrollBehavior,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val layoutDirection = LocalLayoutDirection.current
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = innerPadding.calculateStartPadding(layoutDirection),
                    top = innerPadding.calculateTopPadding(),
                    end = innerPadding.calculateEndPadding(layoutDirection),
                ),
        ) {
            SearchField(
                query = query,
                onQueryChange = onQueryChange,
                onSearch = onSearch,
                onClear = onClearQuery,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )

            // Bonus animations : fondu entre chargement, erreur et résultats.
            // contentKey = type d'état : l'arrivée d'une nouvelle page ne relance pas l'animation.
            AnimatedContent(
                targetState = uiState,
                contentKey = { it::class },
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(220)) },
                label = "showListState",
                modifier = Modifier.fillMaxSize(),
            ) { state ->
                when (state) {
                    ShowListUiState.Loading -> ShowGridSkeleton(
                        minCellSize = gridMinCell,
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            top = 8.dp,
                            end = 16.dp,
                            bottom = 16.dp + innerPadding.calculateBottomPadding(),
                        ),
                    )

                    is ShowListUiState.Error -> ErrorView(
                        message = stringResource(state.message),
                        onRetry = onRetry,
                    )

                    is ShowListUiState.Success -> if (state.shows.isEmpty()) {
                        EmptyView(
                            title = stringResource(R.string.empty_title),
                            message = if (state.query.isEmpty()) {
                                stringResource(R.string.empty_message_popular)
                            } else {
                                stringResource(R.string.empty_message, state.query)
                            },
                            actionLabel = if (state.query.isEmpty()) null else stringResource(R.string.search_clear),
                            onAction = onClearQuery,
                        )
                    } else {
                        ShowGrid(
                            state = state,
                            onShowClick = onShowClick,
                            onLoadMore = onLoadMore,
                            onRetry = onRetry,
                            onRefresh = onRefresh,
                            selectedPermalink = selectedPermalink,
                            bottomInset = innerPadding.calculateBottomPadding(),
                            minCellSize = gridMinCell,
                            onScrolledToTop = {
                                // Grille revenue en haut (nouvelle recherche, bouton « Revenir en
                                // haut ») : la barre du titre réapparaît avec elle.
                                topBarState.heightOffset = 0f
                                topBarState.contentOffset = 0f
                            },
                        )
                    }
                }
            }
        }
    }
}

/** Grille adaptative + pagination + « tirer pour rafraîchir » + bouton de retour en haut. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShowGrid(
    state: ShowListUiState.Success,
    onShowClick: (permalink: String) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    selectedPermalink: String?,
    bottomInset: Dp,
    minCellSize: Dp,
    onScrolledToTop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Une nouvelle recherche crée un nouvel état de défilement : on repart en haut de la grille.
    key(state.query) {
        val gridState = rememberLazyGridState()
        val scope = rememberCoroutineScope()
        val currentOnLoadMore by rememberUpdatedState(onLoadMore)
        val currentOnScrolledToTop by rememberUpdatedState(onScrolledToTop)
        val showScrollToTop by remember { derivedStateOf { gridState.firstVisibleItemIndex > 8 } }

        // Une nouvelle liste commence en haut : la barre du titre doit alors être visible.
        // Après une rotation, la grille garde sa position et la barre son état.
        LaunchedEffect(gridState) {
            if (gridState.firstVisibleItemIndex == 0 && gridState.firstVisibleItemScrollOffset == 0) {
                currentOnScrolledToTop()
            }
        }

        // Pagination : quand le dernier élément visible approche de la fin, on demande la page
        // suivante. Le nombre d'éléments sert de clé : après chaque ajout, si l'on est encore en
        // bas, on redemande. Le ViewModel ignore la demande s'il charge déjà ou si tout est chargé.
        LaunchedEffect(gridState) {
            snapshotFlow {
                val layoutInfo = gridState.layoutInfo
                val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
                val total = layoutInfo.totalItemsCount
                if (total > 0 && lastVisible >= total - 1 - LOAD_MORE_THRESHOLD) total else -1
            }
                .distinctUntilChanged()
                .filter { it >= 0 }
                .collect { currentOnLoadMore() }
        }

        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = onRefresh,
            modifier = modifier.fillMaxSize(),
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = minCellSize),
                state = gridState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = 8.dp,
                    end = 16.dp,
                    bottom = 16.dp + bottomInset,
                ),
                horizontalArrangement = Arrangement.spacedBy(GridSpacing),
                verticalArrangement = Arrangement.spacedBy(GridSpacing),
            ) {
                item(key = "header", span = { GridItemSpan(maxLineSpan) }, contentType = "header") {
                    ListHeader(query = state.query, total = state.totalResults)
                }
                items(
                    items = state.shows,
                    key = { show -> show.id }, // clé stable : l'id de la série
                    contentType = { "show" },
                ) { show ->
                    ShowCard(
                        show = show,
                        onClick = { onShowClick(show.permalink) },
                        isSelected = show.permalink == selectedPermalink,
                        modifier = Modifier.animateItem(), // bonus : apparition animée
                    )
                }
                item(key = "footer", span = { GridItemSpan(maxLineSpan) }, contentType = "footer") {
                    ListFooter(state = state, onRetry = onRetry)
                }
            }

            ScrollToTopButton(
                visible = showScrollToTop,
                onClick = {
                    scope.launch {
                        gridState.animateScrollToItem(0)
                        currentOnScrolledToTop()
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 16.dp + bottomInset),
            )
        }
    }
}

/** En-tête de la grille : « Séries populaires » ou « Résultats pour « arrow » ». */
@Composable
private fun ListHeader(
    query: String,
    total: Int,
    modifier: Modifier = Modifier,
) {
    val locale = appLocale()
    val formattedTotal = remember(total, locale) { NumberFormat.getIntegerInstance(locale).format(total) }
    Column(modifier = modifier.padding(vertical = 4.dp)) {
        Text(
            text = if (query.isEmpty()) {
                stringResource(R.string.list_title_popular)
            } else {
                stringResource(R.string.list_title_results, query)
            },
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = pluralStringResource(R.plurals.shows_count, total, formattedTotal),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Bas de la grille : chargement de la page suivante, erreur à réessayer, ou fin de liste. */
@Composable
private fun ListFooter(
    state: ShowListUiState.Success,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        when {
            state.loadMoreError != null -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(state.loadMoreError),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                )
                TextButton(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
            }

            state.isLoadingMore -> Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
                Text(
                    text = stringResource(R.string.loading_more),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            !state.canLoadMore -> Text(
                text = stringResource(R.string.end_of_list),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ScrollToTopButton(
    visible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn() + scaleIn(),
        exit = fadeOut() + scaleOut(),
    ) {
        SmallFloatingActionButton(
            onClick = onClick,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ) {
            Icon(Icons.Filled.KeyboardArrowUp, contentDescription = stringResource(R.string.action_scroll_to_top))
        }
    }
}

// ----- Aperçus -----

@Composable
private fun PreviewList(uiState: ShowListUiState, query: String = "", compactHeight: Boolean = false) {
    SeriesTrackTheme {
        ShowListContent(
            uiState = uiState,
            query = query,
            onQueryChange = {},
            onSearch = {},
            onClearQuery = {},
            onShowClick = {},
            onLoadMore = {},
            onRetry = {},
            onRefresh = {},
            onUserMessageShown = {},
            compactHeight = compactHeight,
        )
    }
}

@Preview(name = "Liste - volet gauche en paysage", widthDp = 420, heightDp = 411)
@Composable
private fun ShowListCompactPreview() {
    PreviewList(
        ShowListUiState.Success(
            shows = PreviewData.shows,
            query = "",
            totalResults = 30411,
            canLoadMore = true,
        ),
        compactHeight = true,
    )
}

@Preview(name = "Liste - séries populaires", showSystemUi = true)
@Composable
private fun ShowListSuccessPreview() {
    PreviewList(
        ShowListUiState.Success(
            shows = PreviewData.shows,
            query = "",
            totalResults = 30411,
            canLoadMore = true,
            isLoadingMore = true,
        ),
    )
}

@Preview(name = "Liste - aucun résultat", showSystemUi = true)
@Composable
private fun ShowListEmptyPreview() {
    PreviewList(
        uiState = ShowListUiState.Success(emptyList(), "zzqqxxyy", totalResults = 0, canLoadMore = false),
        query = "zzqqxxyy",
    )
}

@Preview(name = "Liste - erreur", showSystemUi = true)
@Composable
private fun ShowListErrorPreview() {
    PreviewList(ShowListUiState.Error(R.string.error_network, query = ""))
}

@Preview(name = "Liste - chargement", showSystemUi = true)
@Composable
private fun ShowListLoadingPreview() {
    PreviewList(ShowListUiState.Loading)
}
