package com.myenglishjourney.app.domain.model

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class LibraryLayout { LIST, GRID }

/**
 * Application preferences. Persisted in DataStore, never in the content database.
 * [accentKey] is the name of a design-system accent option (see AccentOption),
 * [dashboardConfig] carries the Home widget layout and its display options.
 */
data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentKey: String = "AURORA",
    val useDynamicColor: Boolean = false,
    val animationsEnabled: Boolean = true,
    val libraryLayout: LibraryLayout = LibraryLayout.LIST,
    val dashboardConfig: DashboardConfig = DashboardConfig()
) {
    companion object {
        val DEFAULT = UserPreferences()
    }
}
