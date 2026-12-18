package com.example.seriestrack.di

import com.example.seriestrack.data.remote.EpisodateApi
import com.example.seriestrack.data.remote.RetrofitInstance
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Bonus « injection de dépendances avec Hilt ».
 *
 * Hilt sait déjà créer les classes annotées `@Inject constructor` (ShowRepository, ViewModels).
 * Ce module lui explique comment obtenir ce qu'il ne peut pas construire seul : l'interface
 * Retrofit [EpisodateApi]. Une seule instance vit pendant toute l'application (`@Singleton`).
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideEpisodateApi(): EpisodateApi = RetrofitInstance.api
}
