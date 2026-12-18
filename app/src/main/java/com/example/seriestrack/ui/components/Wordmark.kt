package com.example.seriestrack.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.seriestrack.R

/** Logo texte de l'application : une télévision rouge, « SERIES » en blanc, « TRACK » en rouge. */
@Composable
fun Wordmark(modifier: Modifier = Modifier) {
    val appName = stringResource(R.string.app_name)
    val start = stringResource(R.string.wordmark_start)
    val end = stringResource(R.string.wordmark_end)
    val accent = MaterialTheme.colorScheme.primary
    Row(
        // TalkBack lit simplement « SeriesTrack ».
        modifier = modifier.clearAndSetSemantics { contentDescription = appName },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_tv),
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(26.dp),
        )
        Text(
            text = buildAnnotatedString {
                append(start)
                withStyle(SpanStyle(color = accent)) { append(end) }
            },
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black, letterSpacing = 1.5.sp),
        )
    }
}
