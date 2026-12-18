package com.example.seriestrack.ui.list

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.seriestrack.R
import com.example.seriestrack.data.model.TvShow
import com.example.seriestrack.ui.components.ShowImage
import com.example.seriestrack.ui.components.StatusBadge
import com.example.seriestrack.ui.components.appLocale
import com.example.seriestrack.ui.components.countryLabel
import com.example.seriestrack.ui.preview.PreviewData
import com.example.seriestrack.ui.theme.SeriesTrackTheme

/** Proportions des vignettes de l'API (250 × 322 px). */
internal const val THUMBNAIL_RATIO = 250f / 322f

/** Dégradé qui assombrit le bas de l'affiche pour rendre le texte lisible. */
private val PosterScrim = Brush.verticalGradient(
    0.35f to Color.Transparent,
    0.70f to Color.Black.copy(alpha = 0.60f),
    1.00f to Color.Black.copy(alpha = 0.95f),
)

/**
 * Carte d'une série dans la grille : l'affiche remplit la carte, avec le statut en haut et
 * le nom, la chaîne et le pays en surimpression en bas. Toute la carte est cliquable ;
 * TalkBack lit son contenu comme un seul élément.
 *
 * @param isSelected vrai quand la fiche de cette série est ouverte à côté (tablette / paysage)
 */
@Composable
fun ShowCard(
    show: TvShow,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(THUMBNAIL_RATIO),
        ) {
            ShowImage(
                url = show.imageThumbnailPath,
                contentDescription = null, // le nom est écrit sur la carte
                modifier = Modifier.matchParentSize(),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(PosterScrim),
            )
            StatusBadge(
                status = show.status,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Text(
                    text = show.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = show.network ?: stringResource(R.string.unknown_network),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = countryLabel(show.country, appLocale()) ?: stringResource(R.string.unknown_country),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Preview(name = "Carte d'une série", showBackground = true, backgroundColor = 0xFF0E0E12)
@Composable
private fun ShowCardPreview() {
    SeriesTrackTheme {
        Surface {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ShowCard(show = PreviewData.flash, onClick = {}, modifier = Modifier.width(130.dp))
                ShowCard(
                    show = PreviewData.shows[3],
                    onClick = {},
                    isSelected = true,
                    modifier = Modifier.width(130.dp),
                )
            }
        }
    }
}
