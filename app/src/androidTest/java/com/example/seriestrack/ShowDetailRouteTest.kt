package com.example.seriestrack

import androidx.lifecycle.SavedStateHandle
import androidx.navigation.toRoute
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.seriestrack.navigation.ShowDetail
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Vérifie, sur un vrai Android, la lecture de l'argument de navigation faite par
 * ShowDetailViewModel : `savedStateHandle.toRoute<ShowDetail>()`.
 */
@RunWith(AndroidJUnit4::class)
class ShowDetailRouteTest {

    @Test
    fun le_permalink_est_lu_dans_les_arguments_de_la_route() {
        val savedStateHandle = SavedStateHandle(mapOf("permalink" to "the-flash"))

        val route = savedStateHandle.toRoute<ShowDetail>()

        assertEquals(ShowDetail("the-flash"), route)
    }
}
