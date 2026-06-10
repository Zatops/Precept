package com.precept.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.precept.app.ui.components.PreceptBottomNavBar
import com.precept.app.ui.home.HomeScreen
import com.precept.app.ui.record.RecordScreen
import com.precept.app.ui.stats.StatsScreen
import com.precept.app.ui.settings.SettingsScreen

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Record : Screen("record")
    object Stats : Screen("stats")
    object Settings : Screen("settings")
}

@Composable
fun PreceptNavigation(
    onExportData: (String) -> Unit,
    onImportData: () -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        bottomBar = {
            PreceptBottomNavBar(
                currentRoute = currentDestination?.route ?: Screen.Home.route,
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) { HomeScreen() }
            composable(Screen.Record.route) { RecordScreen() }
            composable(Screen.Stats.route) { StatsScreen() }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    onExportData = onExportData,
                    onImportData = onImportData
                )
            }
        }
    }
}