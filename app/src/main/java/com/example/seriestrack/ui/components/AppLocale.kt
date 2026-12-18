package com.example.seriestrack.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.example.seriestrack.R
import java.util.Locale

/**
 * Langue utilisée pour les dates, les nombres et les noms de pays.
 * Elle vient de strings.xml (`format_locale`) : sur un téléphone réglé en anglais, l'application
 * reste entièrement en français, dates et pays compris, au lieu de mélanger les deux langues.
 */
@Composable
fun appLocale(): Locale {
    val tag = stringResource(R.string.format_locale)
    return remember(tag) { Locale.forLanguageTag(tag) }
}
