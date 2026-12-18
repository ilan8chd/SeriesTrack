package com.example.seriestrack.ui.detail

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.seriestrack.R
import com.example.seriestrack.data.model.Countdown
import com.example.seriestrack.data.model.Episode
import com.example.seriestrack.data.model.ShowDetails
import com.example.seriestrack.ui.components.ShowImage
import com.example.seriestrack.ui.components.ShowStatus
import com.example.seriestrack.ui.components.StatusBadge
import com.example.seriestrack.ui.components.appLocale
import com.example.seriestrack.ui.components.countryLabel
import com.example.seriestrack.ui.components.daysFromToday
import com.example.seriestrack.ui.components.format
import com.example.seriestrack.ui.components.formatDate
import com.example.seriestrack.ui.components.formatDateTime
import com.example.seriestrack.ui.components.formatRating
import com.example.seriestrack.ui.components.parseAirDate
import com.example.seriestrack.ui.components.parseApiDate
import com.example.seriestrack.ui.components.toImageUrlOrNull
import com.example.seriestrack.ui.preview.PreviewData
import com.example.seriestrack.ui.theme.CinemaRed
import com.example.seriestrack.ui.theme.CinemaRedDeep
import com.example.seriestrack.ui.theme.RatingStar
import com.example.seriestrack.ui.theme.SeriesTrackTheme
import java.time.ZonedDateTime
import java.util.Locale

/** Proportions des affiches de l'API (332 × 500 px) et des images de la galerie (275 × 180 px). */
private const val POSTER_RATIO = 332f / 500f
private const val PICTURE_RATIO = 275f / 180f

/**
 * Image principale : l'affiche nette, posée sur une version agrandie et floutée d'elle-même
 * qui se fond dans le noir, avec le nom, la chaîne, le pays et le statut.
 *
 * @param compact écran bas (téléphone en paysage) : affiche à gauche et texte à droite,
 *                au lieu de l'affiche centrée au-dessus du texte
 */
@Composable
internal fun DetailHeader(
    show: ShowDetails,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val imageUrl = show.imagePath.toImageUrlOrNull() ?: show.imageThumbnailPath.toImageUrlOrNull()
    val background = MaterialTheme.colorScheme.background
    Box(modifier = modifier.fillMaxWidth()) {
        if (imageUrl != null) {
            // Le flou n'existe qu'à partir d'Android 12 ; avant, l'image est seulement atténuée.
            ShowImage(
                url = imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .matchParentSize()
                    .blur(20.dp)
                    .alpha(0.5f),
            )
        }
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0f to background.copy(alpha = 0.3f),
                        0.6f to background.copy(alpha = 0.55f),
                        1f to background,
                    ),
                ),
        )
        if (compact) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HeaderPoster(imageUrl = imageUrl, showName = show.name, width = 96.dp)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HeaderTitles(show = show, centered = false)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                HeaderPoster(imageUrl = imageUrl, showName = show.name, width = 150.dp)
                HeaderTitles(show = show, centered = true)
            }
        }
    }
}

/** L'affiche nette, dans une carte surélevée. */
@Composable
private fun HeaderPoster(
    imageUrl: String?,
    showName: String,
    width: Dp,
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
    ) {
        ShowImage(
            url = imageUrl,
            contentDescription = stringResource(R.string.cd_poster, showName),
            modifier = Modifier
                .width(width)
                .aspectRatio(POSTER_RATIO),
        )
    }
}

/** Nom, chaîne · pays et statut : centrés sous l'affiche, ou alignés à sa droite. */
@Composable
private fun HeaderTitles(
    show: ShowDetails,
    centered: Boolean,
) {
    val textAlign = if (centered) TextAlign.Center else TextAlign.Start
    Text(
        text = show.name,
        style = if (centered) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.headlineSmall,
        textAlign = textAlign,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
    )
    val subtitle = listOfNotNull(show.network, countryLabel(show.country, appLocale())).joinToString(" · ")
    if (subtitle.isNotEmpty()) {
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = textAlign,
        )
    }
    StatusBadge(status = show.status)
}

/** Grand bouton rouge qui ouvre la bande-annonce dans YouTube (ou le navigateur). */
@Composable
internal fun TrailerButton(
    url: String,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    Button(
        onClick = {
            try {
                uriHandler.openUri(url)
            } catch (e: IllegalArgumentException) {
                // Aucune application ne sait ouvrir le lien (pas de navigateur) : le clic est ignoré.
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(10.dp),
    ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.detail_trailer))
    }
}

/**
 * Note, durée d'un épisode et période de diffusion, puis les dates exactes de début et de fin.
 *
 * @param lastAirDate date du dernier épisode connu : sert de date de fin quand l'API n'en donne pas
 */
@Composable
internal fun FactsSection(
    show: ShowDetails,
    lastAirDate: String?,
    modifier: Modifier = Modifier,
) {
    val locale = appLocale()
    val start = remember(show.startDate) { parseApiDate(show.startDate) }
    val end = remember(show.endDate) { parseApiDate(show.endDate) }
    val lastEpisode = remember(lastAirDate) { parseAirDate(lastAirDate) }
    val isRunning = ShowStatus.from(show.status) == ShowStatus.RUNNING
    val rating = show.ratingValue
    val votes = show.ratingCount ?: 0

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FactTile(
                icon = rememberVectorPainter(Icons.Filled.Star),
                iconTint = RatingStar,
                value = rating?.let { stringResource(R.string.rating_value, formatRating(it, locale)) }
                    ?: stringResource(R.string.not_available),
                label = if (rating != null) {
                    pluralStringResource(R.plurals.votes_count, votes, votes)
                } else {
                    stringResource(R.string.rating_none)
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
            FactTile(
                icon = painterResource(R.drawable.ic_schedule),
                value = show.runtime?.takeIf { it > 0 }?.let { stringResource(R.string.runtime_value, it) }
                    ?: stringResource(R.string.not_available),
                label = stringResource(R.string.runtime_label),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
            val endYear = end?.year ?: lastEpisode?.year?.takeIf { !isRunning }
            FactTile(
                icon = rememberVectorPainter(Icons.Filled.DateRange),
                value = when {
                    start == null -> stringResource(R.string.not_available)
                    isRunning -> stringResource(R.string.years_since, start.year)
                    endYear != null && endYear != start.year -> stringResource(R.string.years_range, start.year, endYear)
                    else -> start.year.toString()
                },
                label = stringResource(R.string.airing_label),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
        }

        val startText = start?.format(locale) ?: stringResource(R.string.date_unknown)
        val endText = when {
            end != null -> end.format(locale)
            isRunning -> stringResource(R.string.date_running)
            lastEpisode != null -> stringResource(R.string.date_last_episode, lastEpisode.formatDate(locale))
            else -> stringResource(R.string.date_unknown)
        }
        Text(
            text = stringResource(R.string.detail_dates, startText, endText),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FactTile(
    icon: Painter,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    iconTint: Color = MaterialTheme.colorScheme.primary,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(painter = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Genres affichés en puces dans une LazyRow. */
@Composable
internal fun GenresRow(
    genres: List<String>,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(items = genres, key = { it }) { genre ->
            Surface(
                shape = CircleShape,
                color = Color.Transparent,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Text(
                    text = genre,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }
        }
    }
}

/**
 * Description sans balises HTML : `AnnotatedString.fromHtml` interprète le HTML (gras,
 * italique, liens cliquables, retours à la ligne) et ne garde que le texte mis en forme.
 */
@Composable
internal fun DescriptionSection(
    description: String?,
    modifier: Modifier = Modifier,
) {
    val linkColor = MaterialTheme.colorScheme.primary
    val text = remember(description, linkColor) {
        description?.toCleanHtml()?.takeIf { it.isNotBlank() }?.let { html ->
            AnnotatedString.fromHtml(
                htmlString = html,
                linkStyles = TextLinkStyles(SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline)),
            )
        }
    }
    var expanded by rememberSaveable { mutableStateOf(false) }
    var isTruncated by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        SectionTitle(stringResource(R.string.detail_synopsis))
        if (text == null) {
            Text(
                text = stringResource(R.string.detail_no_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = if (expanded) Int.MAX_VALUE else 5,
                overflow = TextOverflow.Ellipsis,
                onTextLayout = { result -> if (!expanded) isTruncated = result.hasVisualOverflow },
                modifier = Modifier.animateContentSize(),
            )
            if (isTruncated || expanded) {
                TextButton(onClick = { expanded = !expanded }) {
                    Text(stringResource(if (expanded) R.string.action_show_less else R.string.action_read_more))
                }
            }
        }
    }
}

/** Retire les retours à la ligne superflus en fin de description. */
private fun String.toCleanHtml(): String =
    trim().replace(Regex("""(<br\s*/?>\s*)+$""", RegexOption.IGNORE_CASE), "").trim()

/** Encart « Prochain épisode », affiché seulement si `countdown` n'est pas null. */
@Composable
internal fun NextEpisodeCard(
    countdown: Countdown,
    modifier: Modifier = Modifier,
) {
    val airDate = remember(countdown.airDate) { parseAirDate(countdown.airDate) }
    val locale = appLocale()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(CinemaRed, CinemaRedDeep))),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Notifications,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(32.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.detail_next_episode).uppercase(locale),
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.2.sp),
                    color = Color.White.copy(alpha = 0.85f),
                )
                Text(
                    text = stringResource(R.string.episode_code, countdown.season, countdown.episode),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                )
                countdown.name?.takeIf { it.isNotBlank() }?.let { name ->
                    Text(text = name, style = MaterialTheme.typography.bodyLarge, color = Color.White)
                }
                if (airDate != null) {
                    Text(
                        text = airDate.formatDateTime(locale),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                    relativeDayLabel(airDate)?.let { label ->
                        Text(text = label, style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
            }
        }
    }
}

/** « Aujourd'hui », « Demain » ou « Dans 3 jours » ; rien si la date est déjà passée. */
@Composable
private fun relativeDayLabel(date: ZonedDateTime): String? {
    val days = remember(date) { date.daysFromToday() }
    return when {
        days < 0 -> null
        days == 0L -> stringResource(R.string.relative_today)
        days == 1L -> stringResource(R.string.relative_tomorrow)
        else -> pluralStringResource(R.plurals.relative_in_days, days.toInt(), days.toInt())
    }
}

/** Galerie des images (`pictures`) dans une LazyRow. */
@Composable
internal fun GallerySection(
    pictures: List<String>,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        SectionTitle(
            text = stringResource(R.string.detail_gallery),
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(items = pictures, key = { it }) { url ->
                ShowImage(
                    url = url,
                    contentDescription = stringResource(R.string.cd_picture),
                    modifier = Modifier
                        .height(120.dp)
                        .aspectRatio(PICTURE_RATIO)
                        .clip(RoundedCornerShape(10.dp)),
                )
            }
        }
    }
}

@Composable
internal fun EpisodesTitle(
    seasons: List<Season>,
    modifier: Modifier = Modifier,
) {
    val episodeCount = seasons.sumOf { it.episodes.size }
    Column(modifier = modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)) {
        SectionTitle(stringResource(R.string.detail_episodes))
        Text(
            text = if (episodeCount == 0) {
                stringResource(R.string.detail_no_episodes)
            } else {
                stringResource(
                    R.string.detail_episodes_summary,
                    pluralStringResource(R.plurals.episodes_count, episodeCount, episodeCount),
                    pluralStringResource(R.plurals.seasons_count, seasons.size, seasons.size),
                )
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** En-tête d'une saison, accroché en haut de la liste (stickyHeader). */
@Composable
internal fun SeasonHeader(
    season: Season,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(width = 4.dp, height = 18.dp)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp)),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = if (season.number == 0) {
                    stringResource(R.string.season_specials)
                } else {
                    stringResource(R.string.season_title, season.number)
                },
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = pluralStringResource(R.plurals.episodes_count, season.episodes.size, season.episodes.size),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Une ligne d'épisode : numéro, titre, date de diffusion (heure locale), « À venir » si futur. */
@Composable
internal fun EpisodeRow(
    episode: Episode,
    modifier: Modifier = Modifier,
) {
    val locale = appLocale()
    val airDate = remember(episode.airDate) { parseAirDate(episode.airDate) }
    val isUpcoming = remember(airDate) { airDate?.isAfter(ZonedDateTime.now()) == true }
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = String.format(Locale.ROOT, "%02d", episode.episode),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.End,
                modifier = Modifier.widthIn(min = 28.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = episode.name?.takeIf { it.isNotBlank() }
                        ?: stringResource(R.string.episode_untitled, episode.episode),
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (airDate != null) {
                    Text(
                        text = airDate.formatDate(locale),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (isUpcoming) {
                Surface(
                    shape = CircleShape,
                    color = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.primary,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                ) {
                    Text(
                        text = stringResource(R.string.episode_upcoming),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
        }
        HorizontalDivider(
            modifier = Modifier.padding(start = 60.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        )
    }
}

@Composable
private fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = modifier.padding(bottom = 8.dp),
    )
}

// ----- Aperçus -----

@Preview(name = "Prochain épisode", showBackground = true, backgroundColor = 0xFF0E0E12)
@Composable
private fun NextEpisodeCardPreview() {
    SeriesTrackTheme {
        NextEpisodeCard(
            countdown = PreviewData.showDetails.countdown!!,
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview(name = "Saison et épisodes", showBackground = true, backgroundColor = 0xFF0E0E12)
@Composable
private fun SeasonPreview() {
    SeriesTrackTheme {
        Surface {
            Column {
                val season = PreviewData.detailSuccess.seasons.first()
                SeasonHeader(season)
                season.episodes.forEach { EpisodeRow(it) }
            }
        }
    }
}
