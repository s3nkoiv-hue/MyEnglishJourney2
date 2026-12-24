package com.myenglishjourney.app.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import android.content.Context
import com.myenglishjourney.app.domain.model.ActivityCalendarMode
import com.myenglishjourney.app.domain.model.DashboardConfig
import com.myenglishjourney.app.domain.model.HomeWidget
import com.myenglishjourney.app.domain.model.LibraryLayout
import com.myenglishjourney.app.domain.model.ThemeMode
import com.myenglishjourney.app.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

/** Single DataStore instance for the app. */
val Context.mejDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

/**
 * Persistent application preferences (appearance, motion, display choices).
 * Deliberately kept out of the Room database: content and config have different
 * lifecycles.
 */
class UserPreferencesStore(private val dataStore: DataStore<Preferences>) {

    val preferences: Flow<UserPreferences> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { prefs ->
            UserPreferences(
                themeMode = ThemeMode.entries.firstOrNull { it.name == prefs[KEY_THEME_MODE] }
                    ?: UserPreferences.DEFAULT.themeMode,
                accentKey = prefs[KEY_ACCENT] ?: UserPreferences.DEFAULT.accentKey,
                useDynamicColor = prefs[KEY_DYNAMIC_COLOR] ?: UserPreferences.DEFAULT.useDynamicColor,
                animationsEnabled = prefs[KEY_ANIMATIONS] ?: UserPreferences.DEFAULT.animationsEnabled,
                libraryLayout = LibraryLayout.entries.firstOrNull { it.name == prefs[KEY_LIBRARY_LAYOUT] }
                    ?: UserPreferences.DEFAULT.libraryLayout,
                dashboardConfig = DashboardConfig(
                    widgets = DashboardConfig.decodeWidgets(prefs[KEY_DASHBOARD_WIDGETS]),
                    recentlyAddedLimit = DashboardConfig.sanitizeRecentLimit(prefs[KEY_RECENT_LIMIT]),
                    activityCalendarMode = ActivityCalendarMode.entries.firstOrNull {
                        it.name == prefs[KEY_CALENDAR_MODE]
                    } ?: ActivityCalendarMode.MONTH
                )
            )
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[KEY_THEME_MODE] = mode.name }
    }

    suspend fun setAccentKey(key: String) {
        dataStore.edit { it[KEY_ACCENT] = key }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        dataStore.edit { it[KEY_DYNAMIC_COLOR] = enabled }
    }

    suspend fun setAnimationsEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_ANIMATIONS] = enabled }
    }

    suspend fun setLibraryLayout(layout: LibraryLayout) {
        dataStore.edit { it[KEY_LIBRARY_LAYOUT] = layout.name }
    }

    /** Persists the full Home widget order (add, remove, reorder). */
    suspend fun setDashboardWidgets(widgets: List<HomeWidget>) {
        dataStore.edit { it[KEY_DASHBOARD_WIDGETS] = DashboardConfig.encodeWidgets(widgets) }
    }

    suspend fun setRecentlyAddedLimit(limit: Int) {
        dataStore.edit { it[KEY_RECENT_LIMIT] = DashboardConfig.sanitizeRecentLimit(limit) }
    }

    suspend fun setActivityCalendarMode(mode: ActivityCalendarMode) {
        dataStore.edit { it[KEY_CALENDAR_MODE] = mode.name }
    }

    /** Debug seeding flag (never used in release builds). */
    suspend fun isDebugSeedComplete(): Boolean =
        dataStore.data.first()[KEY_DEBUG_SEED] ?: false

    suspend fun markDebugSeedComplete() {
        dataStore.edit { it[KEY_DEBUG_SEED] = true }
    }

    private companion object {
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_ACCENT = stringPreferencesKey("accent_key")
        val KEY_DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val KEY_ANIMATIONS = booleanPreferencesKey("animations_enabled")
        val KEY_LIBRARY_LAYOUT = stringPreferencesKey("library_layout")
        val KEY_DASHBOARD_WIDGETS = stringPreferencesKey("dashboard_widgets")
        val KEY_RECENT_LIMIT = intPreferencesKey("dashboard_recent_limit")
        val KEY_CALENDAR_MODE = stringPreferencesKey("dashboard_calendar_mode")
        val KEY_DEBUG_SEED = booleanPreferencesKey("debug_seed_complete")
    }
}
