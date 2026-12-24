package com.myenglishjourney.app.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/** Base neutrals for the dark theme: deep, cool "night" surfaces. */
val DarkBackground = Color(0xFF0A0E16)
val DarkSurface = Color(0xFF101623)
val DarkSurfaceVariant = Color(0xFF18202F)
val DarkOutline = Color(0xFF2C3752)
val DarkOutlineVariant = Color(0xFF1F2740)
val DarkOnBackground = Color(0xFFE8EDF8)
val DarkOnSurface = Color(0xFFE8EDF8)
val DarkOnSurfaceVariant = Color(0xFF98A4BC)

/** Base neutrals for the light theme: cool paper whites. */
val LightBackground = Color(0xFFF6F8FC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE9EEF7)
val LightOutline = Color(0xFFC4CFDF)
val LightOutlineVariant = Color(0xFFDDE4EF)
val LightOnBackground = Color(0xFF101623)
val LightOnSurface = Color(0xFF101623)
val LightOnSurfaceVariant = Color(0xFF51607A)

/** Accent colors derived for one accent option in a given theme. */
data class AccentColors(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val secondaryContainer: Color
)

/** Named, user-selectable accent colors. Keys are persisted in DataStore by name. */
enum class AccentOption(val label: String, val primary: Color) {
    AURORA("Aurora", Color(0xFF35D9C6)),
    VOLTAGE("Voltage", Color(0xFF5B9DFF)),
    PULSE("Pulse", Color(0xFF9F7BFF)),
    EMBER("Ember", Color(0xFFFFB454)),
    MINT("Mint", Color(0xFF58D68D)),
    ROSE("Rose", Color(0xFFFF6E96)),
    OCEAN("Ocean", Color(0xFF39C7F5)),
    SLATE("Slate", Color(0xFF9AA8C7));

    companion object {
        fun fromKey(key: String?): AccentOption =
            entries.firstOrNull { it.name.equals(key, ignoreCase = true) } ?: AURORA
    }
}

private fun accentPalette(accent: AccentOption, darkTheme: Boolean): AccentColors {
    val base = accent.primary
    return if (darkTheme) {
        AccentColors(
            primary = base,
            onPrimary = lerp(base, Color.Black, 0.72f),
            primaryContainer = lerp(base, DarkBackground, 0.82f),
            onPrimaryContainer = lerp(base, Color.White, 0.45f),
            secondary = lerp(base, DarkOnSurfaceVariant, 0.40f),
            secondaryContainer = lerp(base, DarkBackground, 0.88f)
        )
    } else {
        AccentColors(
            primary = lerp(base, Color.Black, 0.25f),
            onPrimary = Color.White,
            primaryContainer = lerp(base, Color.White, 0.82f),
            onPrimaryContainer = lerp(base, Color.Black, 0.45f),
            secondary = lerp(base, LightOnSurfaceVariant, 0.40f),
            secondaryContainer = lerp(base, Color.White, 0.88f)
        )
    }
}

/** Builds the Material 3 color scheme from the base neutrals and the chosen accent. */
fun buildColorScheme(darkTheme: Boolean, accent: AccentOption): ColorScheme {
    val a = accentPalette(accent, darkTheme)
    return if (darkTheme) {
        darkColorScheme(
            primary = a.primary,
            onPrimary = a.onPrimary,
            primaryContainer = a.primaryContainer,
            onPrimaryContainer = a.onPrimaryContainer,
            secondary = a.secondary,
            onSecondary = a.onPrimary,
            secondaryContainer = a.secondaryContainer,
            onSecondaryContainer = a.onPrimaryContainer,
            tertiary = a.primary,
            onTertiary = a.onPrimary,
            background = DarkBackground,
            onBackground = DarkOnBackground,
            surface = DarkSurface,
            onSurface = DarkOnSurface,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkOnSurfaceVariant,
            outline = DarkOutline,
            outlineVariant = DarkOutlineVariant
        )
    } else {
        lightColorScheme(
            primary = a.primary,
            onPrimary = a.onPrimary,
            primaryContainer = a.primaryContainer,
            onPrimaryContainer = a.onPrimaryContainer,
            secondary = a.secondary,
            onSecondary = a.onPrimary,
            secondaryContainer = a.secondaryContainer,
            onSecondaryContainer = a.onPrimaryContainer,
            tertiary = a.primary,
            onTertiary = a.onPrimary,
            background = LightBackground,
            onBackground = LightOnBackground,
            surface = LightSurface,
            onSurface = LightOnSurface,
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = LightOnSurfaceVariant,
            outline = LightOutline,
            outlineVariant = LightOutlineVariant
        )
    }
}
