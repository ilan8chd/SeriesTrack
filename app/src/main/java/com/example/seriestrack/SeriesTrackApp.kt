package com.example.seriestrack

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Classe Application déclarée dans le manifeste (`android:name`).
 * `@HiltAndroidApp` démarre Hilt : c'est le point de départ de l'injection de dépendances.
 */
@HiltAndroidApp
class SeriesTrackApp : Application()
