package com.example.seriestrack.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.seriestrack.R
import com.example.seriestrack.ui.detail.ShowDetailScreen
import com.example.seriestrack.ui.list.ShowListScreen

/** Largeur à partir de laquelle la liste et la fiche s'affichent côte à côte (tablette, paysage). */
private val TwoPaneMinWidth = 840.dp

/** Hauteur sous laquelle l'écran est « bas » (téléphone en paysage) : la grille se resserre. */
private val CompactMaxHeight = 480.dp

/** Clé, dans le SavedStateHandle de la destination ShowList, de la série ouverte à côté. */
private const val KEY_SELECTED_PERMALINK = "selected_permalink"

private const val TRANSITION_MS = 300

/**
 * Graphe de navigation de l'application : deux destinations typées, ShowList (départ) et
 * ShowDetail(permalink). Les écrans ne reçoivent jamais le NavController, seulement des lambdas.
 */
@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = ShowList,
        modifier = modifier,
        // Bonus animations : la fiche glisse depuis la droite, la liste recule légèrement.
        enterTransition = {
            slideIntoContainer(SlideDirection.Start, tween(TRANSITION_MS)) + fadeIn(tween(TRANSITION_MS))
        },
        exitTransition = {
            slideOutOfContainer(SlideDirection.Start, tween(TRANSITION_MS), targetOffset = { it / 4 }) +
                fadeOut(tween(TRANSITION_MS))
        },
        popEnterTransition = {
            slideIntoContainer(SlideDirection.End, tween(TRANSITION_MS), initialOffset = { it / 4 }) +
                fadeIn(tween(TRANSITION_MS))
        },
        popExitTransition = {
            slideOutOfContainer(SlideDirection.End, tween(TRANSITION_MS)) + fadeOut(tween(TRANSITION_MS))
        },
    ) {
        composable<ShowList> { entry ->
            val selectedPermalink by entry.savedStateHandle
                .getStateFlow<String?>(KEY_SELECTED_PERMALINK, null)
                .collectAsStateWithLifecycle()

            ShowListDestination(
                selectedPermalink = selectedPermalink,
                onSelect = { permalink -> entry.savedStateHandle[KEY_SELECTED_PERMALINK] = permalink },
                onOpenDetail = { permalink ->
                    // Ignore un second clic pendant l'animation (évite d'ouvrir deux fiches).
                    if (entry.isResumed()) navController.navigate(ShowDetail(permalink))
                },
                onReopenDetail = { permalink -> navController.navigate(ShowDetail(permalink)) },
            )
        }

        composable<ShowDetail> { entry ->
            BoxWithConstraints(Modifier.fillMaxSize()) {
                if (maxWidth >= TwoPaneMinWidth) {
                    // L'écran vient de s'élargir (rotation) : on revient à la liste, qui affiche
                    // désormais cette fiche à côté d'elle.
                    val permalink = entry.toRoute<ShowDetail>().permalink
                    LaunchedEffect(permalink) {
                        navController.previousBackStackEntry?.savedStateHandle?.set(KEY_SELECTED_PERMALINK, permalink)
                        navController.popBackStack()
                    }
                } else {
                    ShowDetailScreen(
                        onBack = {
                            // Un double appui ne doit pas dépiler la liste elle-même.
                            if (entry.isResumed()) navController.popBackStack()
                        },
                    )
                }
            }
        }
    }
}

/**
 * Destination ShowList. Sur un écran étroit : la liste seule, un clic ouvre la fiche.
 * Sur un écran large (bonus tablette / paysage) : la liste à gauche, la fiche à droite.
 * La liste reste au même endroit dans l'arbre de composition dans les deux cas : sa position
 * de défilement est donc conservée quand on tourne l'appareil.
 */
@Composable
private fun ShowListDestination(
    selectedPermalink: String?,
    onSelect: (String?) -> Unit,
    onOpenDetail: (String) -> Unit,
    onReopenDetail: (String) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val isTwoPane = maxWidth >= TwoPaneMinWidth
        // Hauteur de la fenêtre et non de la grille : la grille s'agrandit quand la barre du titre
        // se replie, et son nombre de colonnes ne doit pas changer pendant le défilement.
        val isCompactHeight = maxHeight < CompactMaxHeight

        if (!isTwoPane && selectedPermalink != null) {
            // L'écran est redevenu étroit alors qu'une fiche était ouverte à droite :
            // on l'ouvre en plein écran.
            LaunchedEffect(selectedPermalink) {
                onSelect(null)
                onReopenDetail(selectedPermalink)
            }
        }
        // Bouton retour en mode deux volets : il ferme d'abord la fiche affichée à droite.
        BackHandler(enabled = isTwoPane && selectedPermalink != null) { onSelect(null) }

        Row(Modifier.fillMaxSize()) {
            ShowListScreen(
                onShowClick = { permalink -> if (isTwoPane) onSelect(permalink) else onOpenDetail(permalink) },
                selectedPermalink = selectedPermalink.takeIf { isTwoPane },
                compactHeight = isCompactHeight,
                modifier = Modifier
                    .weight(if (isTwoPane) 0.45f else 1f)
                    // En deux volets, la liste ne touche pas le bord droit de l'écran.
                    .then(if (isTwoPane) Modifier.consumeWindowInsets(rightEdgeInsets()) else Modifier),
            )
            if (isTwoPane) {
                VerticalDivider()
                AnimatedContent(
                    targetState = selectedPermalink,
                    contentKey = { it != null },
                    transitionSpec = { fadeIn(tween(TRANSITION_MS)) togetherWith fadeOut(tween(TRANSITION_MS)) },
                    label = "detailPane",
                    modifier = Modifier
                        .weight(0.55f)
                        .fillMaxHeight()
                        // La fiche ne touche pas le bord gauche : pas de marge pour l'encoche de la caméra.
                        .consumeWindowInsets(leftEdgeInsets()),
                ) { permalink ->
                    if (permalink == null) {
                        DetailPlaceholder()
                    } else {
                        DetailPane(permalink = permalink, onClose = { onSelect(null) })
                    }
                }
            }
        }
    }
}

/**
 * Volet de droite. Il contient son propre petit NavHost : la fiche y est une vraie destination
 * ShowDetail(permalink), donc son ViewModel lit le permalink avec toRoute(), exactement comme
 * sur téléphone. Choisir une autre série remplace la destination (et libère l'ancien ViewModel).
 */
@Composable
private fun DetailPane(
    permalink: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val paneNavController = rememberNavController()
    val startDestination = remember { ShowDetail(permalink) }

    LaunchedEffect(permalink) {
        val shown = paneNavController.currentBackStackEntry?.toRoute<ShowDetail>()?.permalink
        if (shown != null && shown != permalink) {
            paneNavController.navigate(ShowDetail(permalink)) {
                popUpTo<ShowDetail> { inclusive = true }
            }
        }
    }

    NavHost(
        navController = paneNavController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = { fadeIn(tween(TRANSITION_MS)) },
        exitTransition = { fadeOut(tween(TRANSITION_MS)) },
    ) {
        showDetailPane(onClose)
    }
}

private fun NavGraphBuilder.showDetailPane(onClose: () -> Unit) {
    composable<ShowDetail> {
        ShowDetailScreen(onBack = onClose, isPane = true)
    }
}

/** Volet de droite tant qu'aucune série n'est choisie. */
@Composable
private fun DetailPlaceholder(modifier: Modifier = Modifier) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(
            modifier = Modifier.padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_tv),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(64.dp),
            )
            Text(
                text = stringResource(R.string.pane_placeholder),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Marges système (barres, encoche) du bord gauche ou droit de l'écran. */
@Composable
private fun leftEdgeInsets(): WindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Start)

@Composable
private fun rightEdgeInsets(): WindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.End)

/** Vrai quand la destination est au premier plan (pas en pleine animation d'entrée ou de sortie). */
private fun NavBackStackEntry.isResumed(): Boolean =
    lifecycle.currentState == Lifecycle.State.RESUMED
