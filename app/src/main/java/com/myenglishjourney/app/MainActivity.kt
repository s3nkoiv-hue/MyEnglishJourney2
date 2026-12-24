package com.myenglishjourney.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.myenglishjourney.app.core.designsystem.MEJTheme
import com.myenglishjourney.app.domain.model.ThemeMode

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as MEJApplication).container

        setContent {
            val appearanceViewModel: AppearanceViewModel =
                viewModel { AppearanceViewModel(container.userPreferencesStore) }
            val preferences by appearanceViewModel.preferences.collectAsStateWithLifecycle()

            val darkTheme = when (preferences.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            LaunchedEffect(darkTheme) {
                WindowCompat.getInsetsController(window, window.decorView)
                    .isAppearanceLightStatusBars = !darkTheme
            }

            CompositionLocalProvider(LocalAppContainer provides container) {
                MEJTheme(
                    themeMode = preferences.themeMode,
                    accentKey = preferences.accentKey,
                    useDynamicColor = preferences.useDynamicColor,
                    animationsEnabled = preferences.animationsEnabled
                ) {
                    MEJApp(preferences)
                }
            }
        }
    }
}
