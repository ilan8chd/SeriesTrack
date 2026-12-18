package com.example.seriestrack.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Schéma de couleurs Material 3 du thème « cinéma ». L'application est toujours sombre,
 * comme une plateforme de streaming : les affiches ressortent mieux sur un fond noir.
 */
private val CinemaColors = darkColorScheme(
    primary = CinemaRed,
    onPrimary = Color.White,
    primaryContainer = CinemaRedContainer,
    onPrimaryContainer = OnCinemaRedContainer,
    inversePrimary = CinemaRedDeep,
    secondary = Fog,
    onSecondary = Ink,
    secondaryContainer = Night4,
    onSecondaryContainer = Mist,
    tertiary = StatusGreen,
    onTertiary = Color(0xFF00391A),
    tertiaryContainer = Color(0xFF0E3A22),
    onTertiaryContainer = Color(0xFFB4F2C8),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Ink,
    onBackground = Mist,
    surface = Ink,
    onSurface = Mist,
    surfaceVariant = Night4,
    onSurfaceVariant = Fog,
    surfaceTint = Night4,
    inverseSurface = Mist,
    inverseOnSurface = Ink,
    outline = OutlineGrey,
    outlineVariant = OutlineSoft,
    scrim = Color.Black,
    surfaceBright = Night4,
    surfaceDim = Ink,
    surfaceContainerLowest = InkLowest,
    surfaceContainerLow = Night1,
    surfaceContainer = Night2,
    surfaceContainerHigh = Night3,
    surfaceContainerHighest = Night4,
)

/** Thème de l'application : couleurs « cinéma », typographie et formes Material 3. */
@Composable
fun SeriesTrackTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CinemaColors,
        typography = Typography,
        content = content,
    )
}
