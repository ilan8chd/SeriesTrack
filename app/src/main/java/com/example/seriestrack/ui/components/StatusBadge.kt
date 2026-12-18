package com.example.seriestrack.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.seriestrack.R
import com.example.seriestrack.ui.theme.SeriesTrackTheme
import com.example.seriestrack.ui.theme.StatusAmber
import com.example.seriestrack.ui.theme.StatusBlue
import com.example.seriestrack.ui.theme.StatusGreen
import com.example.seriestrack.ui.theme.StatusGrey
import java.util.Locale

/** Statuts renvoyés par l'API (relevés à l'étape 0), avec leur libellé français. */
enum class ShowStatus(@param:StringRes val label: Int?) {
    RUNNING(R.string.status_running),
    ENDED(R.string.status_ended),
    CANCELED(R.string.status_canceled),
    TO_BE_DETERMINED(R.string.status_tbd),
    IN_DEVELOPMENT(R.string.status_in_development),
    NEW_SERIES(R.string.status_new_series),
    UNKNOWN(null),
    ;

    companion object {
        fun from(raw: String?): ShowStatus = when (raw?.trim()?.lowercase(Locale.ROOT)) {
            "running" -> RUNNING
            "ended" -> ENDED
            "canceled/ended", "canceled", "cancelled" -> CANCELED
            "to be determined" -> TO_BE_DETERMINED
            "in development" -> IN_DEVELOPMENT
            "new series" -> NEW_SERIES
            else -> UNKNOWN
        }
    }
}

/** Libellé traduit du statut ; un statut inconnu est affiché tel que l'API l'envoie. */
@Composable
fun statusLabel(raw: String?): String? {
    val status = ShowStatus.from(raw)
    return status.label?.let { stringResource(it) } ?: raw?.takeIf { it.isNotBlank() }
}

/**
 * Pastille de statut, lisible sur une affiche : fond noir translucide, point de couleur
 * (vert = en cours, rouge = annulée, ambre = à confirmer, bleu = en développement, gris = terminée).
 */
@Composable
fun StatusBadge(
    status: String?,
    modifier: Modifier = Modifier,
) {
    val label = statusLabel(status) ?: return
    val dotColor = when (ShowStatus.from(status)) {
        ShowStatus.RUNNING, ShowStatus.NEW_SERIES -> StatusGreen
        ShowStatus.CANCELED -> MaterialTheme.colorScheme.primary
        ShowStatus.TO_BE_DETERMINED -> StatusAmber
        ShowStatus.IN_DEVELOPMENT -> StatusBlue
        else -> StatusGrey
    }
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.62f),
        contentColor = Color.White,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(dotColor, CircleShape),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(name = "Statuts", showBackground = true, backgroundColor = 0xFF0E0E12)
@Composable
private fun StatusBadgePreview() {
    SeriesTrackTheme {
        Row(
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatusBadge("Running")
            StatusBadge("Ended")
            StatusBadge("Canceled/Ended")
            StatusBadge("To Be Determined")
        }
    }
}
