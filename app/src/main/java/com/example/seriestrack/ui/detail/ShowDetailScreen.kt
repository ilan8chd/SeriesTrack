package com.example.seriestrack.ui.detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.seriestrack.R
import com.example.seriestrack.ui.components.ErrorView
import com.example.seriestrack.ui.components.LoadingView
import com.example.seriestrack.ui.components.toImageUrlOrNull
import com.example.seriestrack.ui.components.youtubeUrl
import com.example.seriestrack.ui.preview.PreviewData
import com.example.seriestrack.ui.theme.SeriesTrackTheme

/** Sous cette hauteur (téléphone en paysage), l'en-tête de la fiche passe à l'horizontale. */
private val CompactHeaderMaxHeight = 480.dp

/**
 * Écran 2 : fiche détaillée d'une série. Tout le contenu défile dans une seule LazyColumn,
 * de l'image principale jusqu'aux épisodes.
 *
 * Le ViewModel lit lui-même le permalink dans la route : l'écran ne reçoit que [onBack].
 *
 * @param isPane vrai quand la fiche est affichée à côté de la liste (tablette / paysage) :
 *               le bouton de la barre du haut ferme alors la fiche au lieu de revenir en arrière.
 */
@Composable
fun ShowDetailScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    isPane: Boolean = false,
    viewModel: ShowDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ShowDetailContent(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::retry,
        modifier = modifier,
        isPane = isPane,
    )
}

/** Version sans ViewModel de la fiche : elle affiche un état et remonte les événements. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowDetailContent(
    uiState: ShowDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    isPane: Boolean = false,
) {
    val listState = rememberLazyListState()
    // Le nom s'affiche dans la barre seulement quand le grand titre de l'en-tête a défilé.
    val showTitleInBar by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }
    val barColor by animateColorAsState(
        targetValue = if (showTitleInBar) {
            MaterialTheme.colorScheme.surfaceContainer
        } else {
            MaterialTheme.colorScheme.background
        },
        label = "topBarColor",
    )
    val title = (uiState as? ShowDetailUiState.Success)?.show?.name.orEmpty()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    AnimatedVisibility(visible = showTitleInBar, enter = fadeIn(), exit = fadeOut()) {
                        Text(text = title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        if (isPane) {
                            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.action_close))
                        } else {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.action_back),
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = barColor),
            )
        },
    ) { innerPadding ->
        AnimatedContent(
            targetState = uiState,
            contentKey = { it::class },
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(220)) },
            label = "showDetailState",
        ) { state ->
            when (state) {
                ShowDetailUiState.Loading -> LoadingView(Modifier.padding(innerPadding))

                is ShowDetailUiState.Error -> ErrorView(
                    message = stringResource(state.message),
                    onRetry = onRetry,
                    modifier = Modifier.padding(innerPadding),
                )

                is ShowDetailUiState.Success -> ShowDetailBody(
                    state = state,
                    listState = listState,
                    contentPadding = innerPadding,
                )
            }
        }
    }
}

/** Le contenu de la fiche, dans une seule LazyColumn. */
@Composable
private fun ShowDetailBody(
    state: ShowDetailUiState.Success,
    listState: LazyListState,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val show = state.show
    val pictures = remember(show.pictures) { show.pictures.mapNotNull { it.toImageUrlOrNull() }.distinct() }
    val genres = remember(show.genres) { show.genres.filter { it.isNotBlank() }.distinct() }
    val trailerUrl = remember(show.youtubeLink) { youtubeUrl(show.youtubeLink) }
    val lastAirDate = remember(state.seasons) { state.seasons.lastOrNull()?.episodes?.lastOrNull()?.airDate }
    val layoutDirection = LocalLayoutDirection.current

    BoxWithConstraints(
        // Le haut de la liste commence sous la barre : les en-têtes de saison s'y accrochent.
        modifier = modifier
            .fillMaxSize()
            .padding(
                start = contentPadding.calculateStartPadding(layoutDirection),
                top = contentPadding.calculateTopPadding(),
                end = contentPadding.calculateEndPadding(layoutDirection),
            ),
    ) {
        // Peu de hauteur (téléphone en paysage) : l'affiche et le titre passent côte à côte, pour
        // que la suite de la fiche reste visible. La barre du haut ne se replie pas, donc cette
        // hauteur ne change pas pendant le défilement.
        val compactHeader = maxHeight < CompactHeaderMaxHeight

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding() + 24.dp),
        ) {
            item(key = "header", contentType = "header") {
                DetailHeader(show = show, compact = compactHeader)
            }
            if (trailerUrl != null) {
                item(key = "trailer", contentType = "trailer") {
                    TrailerButton(url = trailerUrl, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                }
            }
            item(key = "facts", contentType = "facts") {
                FactsSection(
                    show = show,
                    lastAirDate = lastAirDate,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
            if (genres.isNotEmpty()) {
                item(key = "genres", contentType = "genres") {
                    GenresRow(genres = genres, modifier = Modifier.padding(vertical = 8.dp))
                }
            }
            item(key = "description", contentType = "description") {
                DescriptionSection(
                    description = show.description,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
            show.countdown?.let { countdown ->
                item(key = "next-episode", contentType = "next-episode") {
                    NextEpisodeCard(
                        countdown = countdown,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }
            if (pictures.isNotEmpty()) {
                item(key = "gallery", contentType = "gallery") {
                    GallerySection(pictures = pictures, modifier = Modifier.padding(vertical = 8.dp))
                }
            }
            item(key = "episodes-title", contentType = "episodes-title") {
                EpisodesTitle(seasons = state.seasons)
            }
            // Épisodes groupés par saison : l'en-tête de la saison reste accroché en haut
            // pendant qu'on fait défiler ses épisodes.
            state.seasons.forEach { season ->
                stickyHeader(key = "season-${season.number}", contentType = "season") {
                    SeasonHeader(season = season)
                }
                items(
                    items = season.episodes,
                    key = { episode -> "episode-${episode.season}-${episode.episode}" },
                    contentType = { "episode" },
                ) { episode ->
                    EpisodeRow(episode = episode)
                }
            }
        }
    }
}

// ----- Aperçus -----

@Preview(name = "Fiche détaillée", showSystemUi = true)
@Composable
private fun ShowDetailPreview() {
    SeriesTrackTheme {
        ShowDetailContent(uiState = PreviewData.detailSuccess, onBack = {}, onRetry = {})
    }
}

@Preview(name = "Fiche - volet droit en paysage", widthDp = 500, heightDp = 411)
@Composable
private fun ShowDetailCompactPreview() {
    SeriesTrackTheme {
        ShowDetailContent(uiState = PreviewData.detailSuccess, onBack = {}, onRetry = {}, isPane = true)
    }
}

@Preview(name = "Fiche - erreur", showSystemUi = true)
@Composable
private fun ShowDetailErrorPreview() {
    SeriesTrackTheme {
        ShowDetailContent(
            uiState = ShowDetailUiState.Error(R.string.error_show_not_found),
            onBack = {},
            onRetry = {},
        )
    }
}
