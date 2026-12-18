package com.example.seriestrack.ui.components

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.temporal.ChronoUnit
import java.util.IllformedLocaleException
import java.util.Locale

/*
 * Fonctions de mise en forme (dates, note, pays…) utilisées par les écrans.
 * Ce sont des fonctions pures, testées dans FormattersTest.
 */

/** Formats de date relevés dans l'API à l'étape 0. */
private val ISO_DATE: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE // 2014-10-07
private val US_DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM/dd/yyyy", Locale.ENGLISH) // Aug/03/2007
private val AIR_DATE_TIME: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss") // en GMT
private val YEAR_ONLY = Regex("""^\d{4}$""") // 2009

/** Date de début ou de fin d'une série : complète, ou réduite à une année. */
sealed interface ApiDate {
    val year: Int

    data class Full(val date: LocalDate) : ApiDate {
        override val year: Int get() = date.year
    }

    data class YearOnly(override val year: Int) : ApiDate
}

/** Lit une date `start_date` / `end_date` ; renvoie null si elle est vide ou illisible. */
fun parseApiDate(raw: String?): ApiDate? {
    val text = raw?.trim().orEmpty()
    if (text.isEmpty()) return null
    if (YEAR_ONLY.matches(text)) return ApiDate.YearOnly(text.toInt())
    return listOf(ISO_DATE, US_DATE).firstNotNullOfOrNull { formatter ->
        runCatching { LocalDate.parse(text, formatter) }.getOrNull()
    }?.let(ApiDate::Full)
}

/** « 7 oct. 2014 » (selon la langue du téléphone), ou « 2009 » si seule l'année est connue. */
fun ApiDate.format(locale: Locale = Locale.getDefault()): String = when (this) {
    is ApiDate.Full -> date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale))
    is ApiDate.YearOnly -> year.toString()
}

/** `air_date` (« 2026-12-21 01:00:00 », en GMT) convertie dans le fuseau horaire du téléphone. */
fun parseAirDate(raw: String?, zone: ZoneId = ZoneId.systemDefault()): ZonedDateTime? {
    val text = raw?.trim().orEmpty()
    if (text.isEmpty()) return null
    return runCatching {
        LocalDateTime.parse(text, AIR_DATE_TIME).atOffset(ZoneOffset.UTC).atZoneSameInstant(zone)
    }.getOrNull()
}

/** « 11 oct. 2012 » */
fun ZonedDateTime.formatDate(locale: Locale = Locale.getDefault()): String =
    format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale))

/** « dimanche 21 décembre 2026 à 02:00 » */
fun ZonedDateTime.formatDateTime(locale: Locale = Locale.getDefault()): String =
    format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.FULL, FormatStyle.SHORT).withLocale(locale))

/** Nombre de jours entre aujourd'hui et cette date (0 = aujourd'hui, 1 = demain…). */
fun ZonedDateTime.daysFromToday(today: LocalDate = LocalDate.now(zone)): Long =
    ChronoUnit.DAYS.between(today, toLocalDate())

/** 9.1052 → « 9,1 » en français. */
fun formatRating(value: Double, locale: Locale = Locale.getDefault()): String =
    String.format(locale, "%.1f", value)

/** « US » → « États-Unis » (dans la langue du téléphone). */
fun countryName(code: String?, locale: Locale = Locale.getDefault()): String? {
    val region = code?.trim()?.uppercase(Locale.ROOT).orEmpty()
    if (region.isEmpty()) return null
    return try {
        Locale.Builder().setRegion(region).build().getDisplayCountry(locale).ifBlank { region }
    } catch (e: IllformedLocaleException) {
        region // code non standard : on l'affiche tel quel
    }
}

/** « FR » → 🇫🇷 (les drapeaux sont des paires de lettres Unicode « indicateur régional »). */
fun countryFlag(code: String?): String? {
    val region = code?.trim()?.uppercase(Locale.ROOT).orEmpty()
    if (region.length != 2 || !region.all { it in 'A'..'Z' }) return null
    return region.map { letter -> String(Character.toChars(0x1F1E6 + (letter - 'A'))) }.joinToString("")
}

/** « 🇺🇸 États-Unis », ou null si le pays est inconnu. */
fun countryLabel(code: String?, locale: Locale = Locale.getDefault()): String? {
    val name = countryName(code, locale) ?: return null
    return countryFlag(code)?.let { "$it $name" } ?: name
}

/**
 * L'API renvoie parfois une « image » qui n'est que le nom du serveur
 * (« https://static.episodate.com ») : on ne garde que les URL qui désignent un fichier.
 */
fun String?.toImageUrlOrNull(): String? {
    val url = this?.trim().orEmpty()
    val path = url.substringAfter("://", missingDelimiterValue = "")
    return url.takeIf { path.contains('/') && path.substringAfterLast('/').contains('.') }
}

/** `youtube_link` contient l'identifiant de la vidéo (ou parfois une URL complète). */
fun youtubeUrl(link: String?): String? {
    val value = link?.trim().orEmpty()
    if (value.isEmpty()) return null
    return if (value.startsWith("http")) value else "https://www.youtube.com/watch?v=$value"
}
