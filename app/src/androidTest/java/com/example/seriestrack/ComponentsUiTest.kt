package com.example.seriestrack

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.seriestrack.data.model.TvShow
import com.example.seriestrack.ui.components.ErrorView
import com.example.seriestrack.ui.list.ShowCard
import com.example.seriestrack.ui.theme.SeriesTrackTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Tests d'interface Compose (ComposeTestRule), exécutés sur l'émulateur. */
@RunWith(AndroidJUnit4::class)
class ComponentsUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun la_carte_affiche_nom_chaine_pays_et_statut() {
        var clicked = false
        composeRule.setContent {
            SeriesTrackTheme {
                ShowCard(
                    show = TvShow(
                        id = 35624,
                        name = "The Flash",
                        permalink = "the-flash",
                        country = "US",
                        network = "The CW",
                        status = "Running",
                    ),
                    onClick = { clicked = true },
                )
            }
        }

        composeRule.onNodeWithText("The Flash").assertIsDisplayed()
        composeRule.onNodeWithText("The CW").assertIsDisplayed()
        composeRule.onNodeWithText("États-Unis", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("En cours").assertIsDisplayed()

        composeRule.onNodeWithText("The Flash").performClick()
        composeRule.waitForIdle()
        assertEquals(true, clicked)
    }

    @Test
    fun le_bouton_reessayer_previent_l_ecran() {
        var retries = 0
        composeRule.setContent {
            SeriesTrackTheme {
                ErrorView(message = "Hors ligne", onRetry = { retries++ })
            }
        }

        composeRule.onNodeWithText("Hors ligne").assertIsDisplayed()
        composeRule.onNodeWithText("Réessayer").performClick()
        composeRule.waitForIdle()

        assertEquals(1, retries)
    }
}
