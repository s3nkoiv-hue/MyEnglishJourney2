package com.myenglishjourney.app.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.myenglishjourney.app.core.designsystem.Motion
import com.myenglishjourney.app.feature.add.AddScreen
import com.myenglishjourney.app.feature.home.HomeScreen
import com.myenglishjourney.app.feature.insights.InsightsScreen
import com.myenglishjourney.app.feature.journal.JournalScreen
import com.myenglishjourney.app.feature.library.LibraryScreen

/**
 * Root navigation graph. Transitions are lightweight fades and can be turned
 * off entirely through the animations preference.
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

    NavHost(
        navController = navController,
        startDestination = TopLevelDestination.HOME.route,
        modifier = modifier,
        enterTransition = { enter },
        exitTransition = { exit },
        popEnterTransition = { enter },
        popExitTransition = { exit }
    ) {
        composable(TopLevelDestination.HOME.route) { HomeScreen() }
        composable(TopLevelDestination.LIBRARY.route) { LibraryScreen() }
        composable(TopLevelDestination.ADD.route) { AddScreen() }
        composable(TopLevelDestination.JOURNAL.route) { JournalScreen() }
        composable(TopLevelDestination.INSIGHTS.route) { InsightsScreen() }
    }
}
