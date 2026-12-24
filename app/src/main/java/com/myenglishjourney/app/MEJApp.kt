package com.myenglishjourney.app

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.myenglishjourney.app.domain.model.UserPreferences
import com.myenglishjourney.app.navigation.MEJNavHost
import com.myenglishjourney.app.navigation.TopLevelDestination

/**
 * Root app scaffold: bottom navigation with state preservation across tabs
 * (saveState/restoreState) and a NavHost for the five destinations.
 */
@Composable
fun MEJApp(preferences: UserPreferences, modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val topLevelRoutes = TopLevelDestination.entries.map { it.route }.toSet()

    Scaffold(
        modifier = modifier,
        bottomBar = {
            MEJBottomNavigationBar(
                currentRoute = if (currentRoute in topLevelRoutes) currentRoute else TopLevelDestination.HOME.route,
                onDestinationSelected = { destination ->
                    navController.navigate(destination.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { innerPadding ->
        MEJNavHost(
            navController = navController,
            animationsEnabled = preferences.animationsEnabled,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
private fun MEJBottomNavigationBar(
    currentRoute: String?,
    onDestinationSelected: (TopLevelDestination) -> Unit
) {
    NavigationBar {
        TopLevelDestination.entries.forEach { destination ->
            val selected = currentRoute == destination.route
            NavigationBarItem(
                selected = selected,
                onClick = { if (!selected) onDestinationSelected(destination) },
                icon = {
                    when (destination) {
                        TopLevelDestination.HOME ->
                            Icon(Icons.Outlined.Home, contentDescription = null)
                        TopLevelDestination.LIBRARY ->
                            Icon(painterResource(R.drawable.ic_nav_library), contentDescription = null)
                        TopLevelDestination.ADD ->
                            Icon(Icons.Outlined.Add, contentDescription = null)
                        TopLevelDestination.JOURNAL ->
                            Icon(painterResource(R.drawable.ic_nav_journal), contentDescription = null)
                        TopLevelDestination.INSIGHTS ->
                            Icon(painterResource(R.drawable.ic_nav_insights), contentDescription = null)
                    }
                },
                label = { Text(androidx.compose.ui.res.stringResource(destination.labelRes)) }
            )
        }
    }
}
