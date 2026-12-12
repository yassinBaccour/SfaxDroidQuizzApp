package com.islammicapp.islamicquizz

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.islammicapp.islamicquizz.ui.AppRoot
import com.islammicapp.islamicquizz.ui.theme.IslamicQuizzTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val player by Graph.store.state.collectAsStateWithLifecycle()
            // Icônes de la barre d'état claires sur le thème nuit, sombres sur le thème jour.
            val dark = when (player.theme) {
                1 -> true
                2 -> false
                else -> isSystemInDarkTheme()
            }
            DisposableEffect(dark) {
                val style = if (dark) SystemBarStyle.dark(Color.TRANSPARENT) else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose {}
            }
            IslamicQuizzTheme(player.theme) {
                AppRoot()
            }
        }
    }
}
