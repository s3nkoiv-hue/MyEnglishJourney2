package com.myenglishjourney.app.navigation

import androidx.annotation.StringRes
import com.myenglishjourney.app.R

/** The five top-level destinations. Routes are simple stable strings. */
enum class TopLevelDestination(val route: String, @StringRes val labelRes: Int) {
    HOME("home", R.string.nav_home),
    LIBRARY("library", R.string.nav_library),
    ADD("add", R.string.nav_add),
    JOURNAL("journal", R.string.nav_journal),
    INSIGHTS("insights", R.string.nav_insights)
}
