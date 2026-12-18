package com.example.seriestrack.data.model

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lecture du JSON avec Gson (le même que Retrofit), sur de vraies réponses de l'API enregistrées
 * à l'étape 0 (dossier src/test/resources/json).
 */
class JsonParsingTest {

    private val gson = Gson()

    private fun json(name: String): String =
        requireNotNull(javaClass.getResource("/json/$name")) { "Fichier de test introuvable : $name" }.readText()

    @Test
    fun `liste paginee des series populaires`() {
        val response = gson.fromJson(json("popular_page1.json"), ShowListResponse::class.java)

        assertEquals(1, response.page)
        assertTrue(response.pages > 1)
        assertTrue(response.total > response.tvShows.size)
        assertEquals(20, response.tvShows.size)
        val flash = response.tvShows.first()
        assertEquals("The Flash", flash.name)
        assertEquals("the-flash", flash.permalink)
        assertEquals("The CW", flash.network)
        assertEquals("US", flash.country)
        assertNull(flash.endDate) // null même pour une série terminée
        assertTrue(flash.imageThumbnailPath!!.startsWith("https://"))
    }

    @Test
    fun `recherche sans resultat`() {
        val response = gson.fromJson(json("search_no_result.json"), ShowListResponse::class.java)

        assertEquals(0, response.total)
        assertEquals(0, response.pages)
        assertTrue(response.tvShows.isEmpty())
    }

    @Test
    fun `fiche complete avec la note en texte`() {
        val show = gson.fromJson(json("show_details_arrow.json"), ShowDetailsResponse::class.java).tvShow

        assertNotNull(show)
        show!!
        assertEquals("Arrow", show.name)
        assertEquals("9.1052", show.rating)
        assertEquals(9.1052, show.ratingValue!!, 0.0001)
        assertEquals(656, show.ratingCount)
        assertEquals(60, show.runtime)
        assertEquals(listOf("Drama", "Action", "Science-Fiction"), show.genres)
        assertEquals(7, show.pictures.size)
        assertEquals(170, show.episodes.size)
        assertEquals(Episode(1, 1, "Pilot", "2012-10-11 00:00:00"), show.episodes.first())
        assertNull(show.countdown)
        assertNull(show.youtubeLink)
    }

    @Test
    fun `serie inconnue - tableau vide lu comme null`() {
        val response = gson.fromJson(json("show_details_unknown.json"), ShowDetailsResponse::class.java)

        assertNull(response.tvShow)
    }

    @Test
    fun `serie non notee - note envoyee en nombre`() {
        val show = gson.fromJson(json("show_details_unrated.json"), ShowDetailsResponse::class.java).tvShow!!

        assertEquals("0", show.rating)
        assertNull(show.ratingValue)
        assertTrue(show.episodes.isEmpty())
    }

    @Test
    fun `prochain episode et description en HTML`() {
        val show = gson.fromJson(json("show_details_countdown.json"), ShowDetailsResponse::class.java).tvShow!!

        assertEquals(Countdown(38, 12, "The Offendables", "2026-12-21 01:00:00"), show.countdown)
        assertTrue(show.description!!.contains("<br>")) // à nettoyer avant l'affichage
    }

    @Test
    fun `champ absent - valeur par defaut au lieu de null`() {
        val show = gson.fromJson("""{"id": 1}""", TvShow::class.java)
        val details = gson.fromJson("""{"id": 1}""", ShowDetails::class.java)

        assertEquals("", show.name)
        assertTrue(details.episodes.isEmpty())
        assertTrue(details.genres.isEmpty())
    }
}
