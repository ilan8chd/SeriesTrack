package com.example.seriestrack.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

class FormattersTest {

    @Test
    fun `dates de debut - tous les formats relevés dans l'API`() {
        assertEquals(ApiDate.Full(LocalDate.of(2014, 10, 7)), parseApiDate("2014-10-07"))
        assertEquals(ApiDate.Full(LocalDate.of(2007, 8, 3)), parseApiDate("Aug/03/2007"))
        assertEquals(ApiDate.YearOnly(2009), parseApiDate("2009"))
        assertNull(parseApiDate(""))
        assertNull(parseApiDate(null))
        assertNull(parseApiDate("bientôt"))
    }

    @Test
    fun `date affichee dans la langue du telephone`() {
        assertEquals("2009", ApiDate.YearOnly(2009).format(Locale.FRANCE))
        assertEquals(2014, parseApiDate("2014-10-07")!!.year)
    }

    @Test
    fun `heure de diffusion GMT convertie dans le fuseau local`() {
        val paris = parseAirDate("2026-12-21 01:00:00", ZoneId.of("Europe/Paris"))!!
        assertEquals(2, paris.hour) // GMT+1 en hiver
        assertEquals(21, paris.dayOfMonth)

        val newYork = parseAirDate("2026-12-21 01:00:00", ZoneId.of("America/New_York"))!!
        assertEquals(20, newYork.dayOfMonth) // la veille au soir à New York
        assertEquals(20, newYork.hour)

        assertNull(parseAirDate("0000-00-00 00:00:00"))
        assertNull(parseAirDate(null))
    }

    @Test
    fun `jours restants avant la diffusion`() {
        val airDate = parseAirDate("2026-12-21 01:00:00", ZoneId.of("Europe/Paris"))!!
        assertEquals(0L, airDate.daysFromToday(LocalDate.of(2026, 12, 21)))
        assertEquals(3L, airDate.daysFromToday(LocalDate.of(2026, 12, 18)))
    }

    @Test
    fun `note avec une decimale`() {
        assertEquals("9,1", formatRating(9.1052, Locale.FRANCE))
        assertEquals("9.1", formatRating(9.1052, Locale.US))
    }

    @Test
    fun `pays - nom traduit et drapeau`() {
        assertEquals("États-Unis", countryName("US", Locale.FRANCE))
        assertEquals("\uD83C\uDDEB\uD83C\uDDF7", countryFlag("FR")) // 🇫🇷
        assertNull(countryFlag("X1"))
        assertNull(countryName(null))
    }

    @Test
    fun `image - on ignore une URL sans fichier`() {
        assertNull("https://static.episodate.com".toImageUrlOrNull())
        assertNull("https://static.episodate.com/".toImageUrlOrNull())
        assertNull(null.toImageUrlOrNull())
        val url = "https://static.episodate.com/images/tv-show/thumbnail/35624.jpg"
        assertEquals(url, url.toImageUrlOrNull())
    }

    @Test
    fun `bande-annonce YouTube`() {
        assertEquals("https://www.youtube.com/watch?v=abc123", youtubeUrl("abc123"))
        assertEquals("https://youtu.be/abc123", youtubeUrl("https://youtu.be/abc123"))
        assertNull(youtubeUrl(""))
    }

    @Test
    fun `statuts de l'API`() {
        assertEquals(ShowStatus.RUNNING, ShowStatus.from("Running"))
        assertEquals(ShowStatus.CANCELED, ShowStatus.from("Canceled/Ended"))
        assertEquals(ShowStatus.TO_BE_DETERMINED, ShowStatus.from("To Be Determined"))
        assertEquals(ShowStatus.UNKNOWN, ShowStatus.from("Pilot Ordered"))
    }
}
