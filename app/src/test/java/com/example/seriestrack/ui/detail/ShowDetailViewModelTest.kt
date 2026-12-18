package com.example.seriestrack.ui.detail

import com.example.seriestrack.FakeEpisodateApi
import com.example.seriestrack.MainDispatcherRule
import com.example.seriestrack.R
import com.example.seriestrack.data.model.Episode
import com.example.seriestrack.data.repository.ShowRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ShowDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val api = FakeEpisodateApi()

    /**
     * On passe le permalink directement : la lecture de la route (toRoute) a besoin d'Android
     * et elle est vérifiée par le test instrumenté ShowDetailRouteTest.
     */
    private fun createViewModel(permalink: String = "arrow") =
        ShowDetailViewModel(permalink, ShowRepository(api))

    @Test
    fun `charge la fiche du permalink recu par la route`() = runTest {
        val viewModel = createViewModel("the-flash")
        assertEquals(ShowDetailUiState.Loading, viewModel.uiState.value)

        advanceUntilIdle()

        assertEquals(listOf("details:the-flash"), api.calls)
        val state = viewModel.uiState.value as ShowDetailUiState.Success
        assertEquals("the-flash", state.show.permalink)
        assertEquals(1, state.seasons.size)
    }

    @Test
    fun `serie inconnue - erreur serie introuvable`() = runTest {
        api.details = null
        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(ShowDetailUiState.Error(R.string.error_show_not_found), viewModel.uiState.value)
    }

    @Test
    fun `reessayer apres une erreur reseau`() = runTest {
        api.nextError = IOException("hors ligne")
        val viewModel = createViewModel()
        advanceUntilIdle()
        assertEquals(ShowDetailUiState.Error(R.string.error_network), viewModel.uiState.value)

        viewModel.retry()
        advanceUntilIdle()

        assertEquals(listOf("details:arrow", "details:arrow"), api.calls)
        assertTrue(viewModel.uiState.value is ShowDetailUiState.Success)
    }

    @Test
    fun `episodes groupes par saison, tries et sans doublon`() {
        val episodes = listOf(
            Episode(2, 1, "S2E1"),
            Episode(1, 2, "S1E2"),
            Episode(1, 1, "S1E1"),
            Episode(1, 2, "S1E2 en double"),
            Episode(0, 1, "Spécial"),
        )

        val seasons = episodes.toSeasons()

        assertEquals(listOf(0, 1, 2), seasons.map { it.number })
        assertEquals(listOf("S1E1", "S1E2"), seasons[1].episodes.map { it.name })
        assertEquals(1, seasons[2].episodes.size)
    }
}
