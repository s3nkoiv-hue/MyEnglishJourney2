package com.myenglishjourney.app.core.designsystem

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import com.myenglishjourney.app.domain.model.ThemeMode

/** Whether animations are enabled by user preference; read by motion-sensitive components. */
val LocalAnimationsEnabled = staticCompositionLocalOf { true }

/**
 * Root theme of the app: light/dark modes, configurable accent color,
 * optional Material You dynamic color and a global animation toggle.
 */
@Composable
fun MEJTheme(
    themeMode: ThemeMode,
    accentKey: String,
    useDynamicColor: Boolean,
    animationsEnabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colorScheme = if (useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        buildColorScheme(darkTheme, AccentOption.fromKey(accentKey))
    }

    CompositionLocalProvider(LocalAnimationsEnabled provides animationsEnabled) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MEJTypography,
            shapes = MEJShapes,
            content = content
        )
    }
}
