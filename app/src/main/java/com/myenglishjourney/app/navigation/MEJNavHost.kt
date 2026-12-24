package com.myenglishjourney.app.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.myenglishjourney.app.core.designsystem.Motion
import com.myenglishjourney.app.domain.model.EntryType
import com.myenglishjourney.app.feature.add.AddScreen
import com.myenglishjourney.app.feature.add.EntryEditorScreen
import com.myenglishjourney.app.feature.home.HomeScreen
import com.myenglishjourney.app.feature.insights.InsightsScreen
import com.myenglishjourney.app.feature.journal.JournalScreen
import com.myenglishjourney.app.feature.library.EntryDetailScreen
import com.myenglishjourney.app.feature.library.EntryListFilter
import com.myenglishjourney.app.feature.library.EntryListScreen
import com.myenglishjourney.app.feature.library.LibraryScreen
import com.myenglishjourney.app.feature.library.SearchScreen

/**
 * Root navigation graph. Five top-level destinations plus nested screens
 * (entry detail, filtered lists, search, per-type editors). Transitions are
 * lightweight fades and can be turned off entirely through the animations
 * preference.
 */
@Composable
fun MEJNavHost(
    navController: NavHostController,
    animationsEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val enter: EnterTransition =
        if (animationsEnabled) fadeIn(tween(Motion.normal)) else EnterTransition.None
    val exit: ExitTransition =
        if (animationsEnabled) fadeOut(tween(Motion.fast)) else ExitTransition.None

    fun openEntry(entryId: Long) {
        navController.navigate("entry/$entryId") { launchSingleTop = true }
    }

    fun back() {
        navController.popBackStack()
    }

    NavHost(
        navController = navController,
        startDestination = TopLevelDestination.HOME.route,
        modifier = modifier,
        enterTransition = { enter },
        exitTransition = { exit },
        popEnterTransition = { enter },
        popExitTransition = { exit }
    ) {
        composable(TopLevelDestination.HOME.route) {
            HomeScreen(
                onOpenEntry = ::openEntry,
                onOpenSearch = { navController.navigate("search") },
                onOpenCategory = { categoryId -> navController.navigate("list/CATEGORY/$categoryId") },
                onOpenAddEditor = { type -> navController.navigate("editor/${type.name}") },
                onOpenLibrary = { navController.navigateTopLevel(TopLevelDestination.LIBRARY) },
                onOpenJournal = { navController.navigateTopLevel(TopLevelDestination.JOURNAL) },
                onOpenInsights = { navController.navigateTopLevel(TopLevelDestination.INSIGHTS) }
            )
        }
        composable(TopLevelDestination.LIBRARY.route) {
            LibraryScreen(
                onOpenSearch = { navController.navigate("search") },
                onOpenEntry = ::openEntry,
                onOpenCategory = { categoryId -> navController.navigate("list/CATEGORY/$categoryId") },
                onOpenTag = { tagId -> navController.navigate("list/TAG/$tagId") },
                onOpenCollection = { collectionId -> navController.navigate("list/COLLECTION/$collectionId") }
            )
        }
        composable(TopLevelDestination.ADD.route) {
            AddScreen(
                onOpenEditor = { type -> navController.navigate("editor/${type.name}") }
            )
        }
        composable(TopLevelDestination.JOURNAL.route) { JournalScreen() }
        composable(TopLevelDestination.INSIGHTS.route) { InsightsScreen() }

        composable(
            route = "editor/{type}",
            arguments = listOf(navArgument("type") { type = NavType.StringType })
        ) { backStackEntry ->
            val type = backStackEntry.arguments
                ?.getString("type")
                ?.let { runCatching { EntryType.valueOf(it) }.getOrNull() }
                ?: EntryType.OTHER
            EntryEditorScreen(type = type, onBack = ::back)
        }

        composable(
            route = "entry/{entryId}",
            arguments = listOf(navArgument("entryId") { type = NavType.LongType })
        ) { backStackEntry ->
            val entryId = backStackEntry.arguments?.getLong("entryId") ?: 0L
            EntryDetailScreen(
                entryId = entryId,
                onBack = ::back,
                onOpenEntry = ::openEntry
            )
        }

        composable(
            route = "list/{kind}/{id}",
            arguments = listOf(
                navArgument("kind") { type = NavType.StringType },
                navArgument("id") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val filter = backStackEntry.arguments
                ?.getString("kind")
                ?.let { runCatching { EntryListFilter.valueOf(it) }.getOrNull() }
                ?: EntryListFilter.CATEGORY
            val filterId = backStackEntry.arguments?.getLong("id") ?: 0L
            EntryListScreen(
                filter = filter,
                filterId = filterId,
                onBack = ::back,
                onOpenEntry = ::openEntry
            )
        }

        composable("search") {
            SearchScreen(
                onBack = ::back,
                onOpenEntry = ::openEntry
            )
        }
    }
}

/**
 * Switches between bottom-bar destinations with the same state-preserving
 * options the bottom bar itself uses, so dashboard shortcuts behave exactly
 * like tapping the bar.
 */
private fun NavHostController.navigateTopLevel(destination: TopLevelDestination) {
    navigate(destination.route) {
        popUpTo(graph.startDestinationId) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
