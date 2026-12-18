package com.example.seriestrack.ui.list

import androidx.lifecycle.SavedStateHandle
import com.example.seriestrack.FakeEpisodateApi
import com.example.seriestrack.MainDispatcherRule
import com.example.seriestrack.R
import com.example.seriestrack.data.repository.ShowRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ShowListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val api = FakeEpisodateApi()

    private fun createViewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()) =
        ShowListViewModel(ShowRepository(api), savedStateHandle)

    private val ShowListViewModel.success: ShowListUiState.Success
        get() = uiState.value as ShowListUiState.Success

    @Test
    fun `affiche la premiere page des series populaires au demarrage`() = runTest {
        val viewModel = createViewModel()
        assertEquals(ShowListUiState.Loading, viewModel.uiState.value)

        advanceUntilIdle()

        assertEquals(listOf("popular:1"), api.calls)
        assertEquals(20, viewModel.success.shows.size)
        assertEquals("", viewModel.success.query)
        assertTrue(viewModel.success.canLoadMore)
    }

    @Test
    fun `la page suivante s'ajoute a la liste sans doublon`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.loadNextPage()
        advanceUntilIdle()

        assertEquals(listOf("popular:1", "popular:2"), api.calls)
        val ids = viewModel.success.shows.map { it.id }
        assertEquals(39, ids.size) // 20 + 20 - 1 doublon
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun `s'arrete a la derniere page`() = runTest {
        api.popularPages = 2
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.loadNextPage()
        advanceUntilIdle()
        viewModel.loadNextPage()
        advanceUntilIdle()

        assertEquals(listOf("popular:1", "popular:2"), api.calls)
        assertFalse(viewModel.success.canLoadMore)
    }

    @Test
    fun `aucun appel en double pendant un chargement`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()
        api.gate = CompletableDeferred()

        viewModel.loadNextPage()
        viewModel.loadNextPage()
        advanceUntilIdle()

        assertEquals(listOf("popular:1", "popular:2"), api.calls)
        assertTrue(viewModel.success.isLoadingMore)

        api.gate!!.complete(Unit)
        advanceUntilIdle()
        assertFalse(viewModel.success.isLoadingMore)
        assertEquals(39, viewModel.success.shows.size)
    }

    @Test
    fun `une page inattendue renvoyee par l'API arrete la pagination`() = runTest {
        api.popularPages = 5
        val viewModel = createViewModel()
        advanceUntilIdle()
        api.pageOverride = 1 // l'API renvoie la page 1 au lieu de la page 2

        viewModel.loadNextPage()
        advanceUntilIdle()

        assertEquals(20, viewModel.success.shows.size)
        assertFalse(viewModel.success.canLoadMore)
    }

    @Test
    fun `une nouvelle recherche repart de la page 1`() = runTest {
        api.searchPages["arrow"] = 2
        val viewModel = createViewModel()
        advanceUntilIdle()
        viewModel.loadNextPage()
        advanceUntilIdle()

        viewModel.onQueryChange("arrow")
        viewModel.onSearch()
        advanceUntilIdle()

        assertEquals(listOf("popular:1", "popular:2", "search:arrow:1"), api.calls)
        assertEquals("arrow", viewModel.success.query)
        assertEquals(20, viewModel.success.shows.size)

        viewModel.loadNextPage()
        advanceUntilIdle()
        assertEquals("search:arrow:2", api.calls.last())
    }

    @Test
    fun `effacer la recherche ramene aux series populaires`() = runTest {
        api.searchPages["arrow"] = 1
        val viewModel = createViewModel()
        advanceUntilIdle()
        viewModel.onQueryChange("arrow")
        viewModel.onSearch()
        advanceUntilIdle()

        viewModel.onClearQuery()
        advanceUntilIdle()

        assertEquals("", viewModel.query.value)
        assertEquals("", viewModel.success.query)
        assertEquals("popular:1", api.calls.last())
    }

    @Test
    fun `recherche en direct - attend la fin de la frappe`() = runTest {
        api.searchPages["arrow"] = 1
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onQueryChange("arr")
        advanceTimeBy(300)
        viewModel.onQueryChange("arrow")
        advanceTimeBy(300)
        assertEquals(listOf("popular:1"), api.calls) // rien envoyé pendant la frappe

        advanceUntilIdle()
        assertEquals(listOf("popular:1", "search:arrow:1"), api.calls) // une seule recherche
        assertEquals("arrow", viewModel.success.query)
    }

    @Test
    fun `valider puis attendre ne relance pas la meme recherche`() = runTest {
        api.searchPages["arrow"] = 1
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onQueryChange("arrow")
        viewModel.onSearch()
        advanceUntilIdle()

        assertEquals(listOf("popular:1", "search:arrow:1"), api.calls)
    }

    @Test
    fun `recherche sans resultat`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onQueryChange("zzqqxxyy")
        viewModel.onSearch()
        advanceUntilIdle()

        assertTrue(viewModel.success.shows.isEmpty())
        assertFalse(viewModel.success.canLoadMore)
    }

    @Test
    fun `erreur au premier chargement puis reessayer`() = runTest {
        api.nextError = IOException("hors ligne")
        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(ShowListUiState.Error(R.string.error_network, query = ""), viewModel.uiState.value)

        viewModel.retry()
        advanceUntilIdle()
        assertEquals(20, viewModel.success.shows.size)
    }

    @Test
    fun `erreur sur la page suivante - la liste reste et on peut reessayer`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()
        api.nextError = IOException("hors ligne")

        viewModel.loadNextPage()
        advanceUntilIdle()

        assertEquals(R.string.error_network, viewModel.success.loadMoreError)
        assertEquals(20, viewModel.success.shows.size)

        viewModel.loadNextPage() // ignoré tant que l'erreur n'est pas corrigée
        advanceUntilIdle()
        assertEquals(listOf("popular:1", "popular:2"), api.calls)

        viewModel.retry()
        advanceUntilIdle()
        assertNull(viewModel.success.loadMoreError)
        assertEquals(39, viewModel.success.shows.size)
    }

    @Test
    fun `rafraichir en echec garde la liste et affiche un message`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()
        api.nextError = IOException("hors ligne")

        viewModel.refresh()
        advanceUntilIdle()

        assertEquals(20, viewModel.success.shows.size)
        assertFalse(viewModel.success.isRefreshing)
        assertEquals(R.string.refresh_error, viewModel.success.userMessage)

        viewModel.onUserMessageShown()
        assertNull(viewModel.success.userMessage)
    }

    @Test
    fun `la recherche saisie est restauree depuis le SavedStateHandle`() = runTest {
        api.searchPages["arrow"] = 1
        val viewModel = createViewModel(SavedStateHandle(mapOf("query" to "arrow")))
        advanceUntilIdle()

        assertEquals("arrow", viewModel.query.value)
        assertEquals(listOf("search:arrow:1"), api.calls)
    }
}
