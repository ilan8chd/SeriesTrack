package com.example.seriestrack.ui.preview

import com.example.seriestrack.data.model.Countdown
import com.example.seriestrack.data.model.Episode
import com.example.seriestrack.data.model.ShowDetails
import com.example.seriestrack.data.model.TvShow
import com.example.seriestrack.ui.detail.ShowDetailUiState
import com.example.seriestrack.ui.detail.toSeasons

/**
 * Données d'exemple pour les @Preview : elles reprennent la structure relevée à l'étape 0,
 * sans appel réseau (les images s'affichent comme des emplacements gris dans l'aperçu).
 */
internal object PreviewData {

    val flash = TvShow(
        id = 35624,
        name = "The Flash",
        permalink = "the-flash",
        startDate = "2014-10-07",
        country = "US",
        network = "The CW",
        status = "Ended",
        imageThumbnailPath = "https://static.episodate.com/images/tv-show/thumbnail/35624.jpg",
    )

    val shows = listOf(
        flash,
        TvShow(23455, "Game of Thrones", "game-of-thrones", "2011-04-17", null, "US", "HBO", "Ended"),
        TvShow(43467, "Stranger Things", "stranger-things", "2016-07-15", null, "US", "Netflix", "Ended"),
        TvShow(32157, "Rick and Morty", "rick-and-morty", "2013-12-02", null, "US", "Adult Swim", "Running"),
        TvShow(29560, "Arrow", "arrow", "2012-10-10", null, "US", "The CW", "Ended"),
        TvShow(25523, "Sherlock", "sherlock", "2010-07-25", null, "GB", "BBC One", "Ended"),
    )

    val showDetails = ShowDetails(
        id = 29560,
        name = "Arrow",
        permalink = "arrow",
        description = "Après cinq ans passés sur une île hostile, le milliardaire <b>Oliver Queen</b> " +
            "revient chez lui avec une mission : sauver sa ville.<br><br>Exemple de description " +
            "contenant des <i>balises HTML</i>, nettoyées à l'affichage.",
        startDate = "2012-10-10",
        endDate = null,
        country = "US",
        status = "Running",
        runtime = 60,
        network = "The CW",
        youtubeLink = "exemple",
        rating = "9.1052",
        ratingCount = 656,
        countdown = Countdown(season = 9, episode = 1, name = "Retour à Starling City", airDate = "2030-01-15 01:00:00"),
        genres = listOf("Drama", "Action", "Science-Fiction"),
        pictures = listOf(
            "https://static.episodate.com/images/episode/29560-242.jpg",
            "https://static.episodate.com/images/episode/29560-243.jpg",
        ),
        episodes = listOf(
            Episode(1, 1, "Pilot", "2012-10-11 00:00:00"),
            Episode(1, 2, "Honor Thy Father", "2012-10-18 00:00:00"),
            Episode(1, 3, "Lone Gunmen", "2012-10-25 00:00:00"),
            Episode(2, 1, "City of Heroes", "2013-10-10 00:00:00"),
            Episode(2, 2, "Identity", "2013-10-17 00:00:00"),
        ),
    )

    val detailSuccess = ShowDetailUiState.Success(showDetails, showDetails.episodes.toSeasons())
}
