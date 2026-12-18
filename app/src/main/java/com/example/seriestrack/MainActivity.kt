package com.example.seriestrack

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.seriestrack.navigation.AppNavHost
import com.example.seriestrack.ui.theme.SeriesTrackTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * L'unique activité de l'application : elle affiche le graphe de navigation Compose.
 * `@AndroidEntryPoint` permet à Hilt de fournir les ViewModels de ses écrans.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // L'interface s'affiche sous les barres système ; leurs icônes restent claires
        // car le thème est toujours sombre, même si le téléphone est en mode clair.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            SeriesTrackTheme {
                AppNavHost()
            }
        }
    }
}
