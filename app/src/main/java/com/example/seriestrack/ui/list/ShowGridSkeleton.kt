package com.example.seriestrack.ui.list

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.seriestrack.R
import com.example.seriestrack.ui.theme.SeriesTrackTheme

/**
 * État « chargement initial » de la liste : une grille d'affiches fantômes traversée par un
 * reflet animé (effet « shimmer »), à la place exacte des cartes qui vont arriver.
 */
@Composable
fun ShowGridSkeleton(
    modifier: Modifier = Modifier,
    minCellSize: Dp = GridMinCell,
    contentPadding: PaddingValues = PaddingValues(16.dp),
) {
    val loadingLabel = stringResource(R.string.loading)
    val transition = rememberInfiniteTransition(label = "shimmer")
    val shift by transition.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1200, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmerShift",
    )
    val base = MaterialTheme.colorScheme.surfaceContainerHigh
    val highlight = MaterialTheme.colorScheme.surfaceContainerHighest
    val brush = Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(x = shift * 600f, y = 0f),
        end = Offset(x = shift * 600f + 600f, y = 600f),
    )

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = minCellSize),
        modifier = modifier
            .fillMaxSize()
            .clearAndSetSemantics { contentDescription = loadingLabel },
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(GridSpacing),
        verticalArrangement = Arrangement.spacedBy(GridSpacing),
        userScrollEnabled = false,
    ) {
        items(count = 12) {
            Box(
                modifier = Modifier
                    .aspectRatio(THUMBNAIL_RATIO)
                    .clip(RoundedCornerShape(12.dp))
                    .background(brush),
            )
        }
    }
}

@Preview(name = "Liste - chargement (squelette)", showBackground = true, backgroundColor = 0xFF0E0E12)
@Composable
private fun ShowGridSkeletonPreview() {
    SeriesTrackTheme {
        Surface { ShowGridSkeleton() }
    }
}
