package com.denzelchiu.expense_tracker.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.denzelchiu.expense_tracker.feature.accounts.AccountsScreen
import com.denzelchiu.expense_tracker.feature.activity.ActivityScreen
import com.denzelchiu.expense_tracker.feature.home.HomeScreen
import com.denzelchiu.expense_tracker.feature.reports.ReportsScreen
import com.denzelchiu.expense_tracker.feature.settings.SettingsScreen
import com.denzelchiu.expense_tracker.feature.transaction.NewTransactionScreen
import com.denzelchiu.expense_tracker.ui.components.AppBackground
import com.denzelchiu.expense_tracker.ui.components.AppBottomBar

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val selectedTab = TopLevelDestination.entries.firstOrNull { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route } == true
    }

    AppBackground {
        Scaffold(
            // The gradient comes from AppBackground, so the scaffold itself is see-through.
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0),
            bottomBar = {
                if (selectedTab != null) {
                    AppBottomBar(
                        selected = selectedTab,
                        onSelect = navController::navigateToTab,
                        onAddClick = { navController.navigate(Routes.NEW_TRANSACTION) },
                    )
                }
            },
        ) { innerPadding ->
            NavHost(navController = navController, startDestination = Routes.HOME) {
                composable(Routes.HOME) {
                    HomeScreen(
                        contentPadding = innerPadding,
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    )
                }
                composable(Routes.ACTIVITY) { ActivityScreen(contentPadding = innerPadding) }
                composable(Routes.ACCOUNTS) { AccountsScreen(contentPadding = innerPadding) }
                composable(Routes.REPORTS) { ReportsScreen(contentPadding = innerPadding) }
                composable(Routes.SETTINGS) { SettingsScreen(onBack = navController::popBackStack) }
                composable(Routes.NEW_TRANSACTION) { NewTransactionScreen(onClose = navController::popBackStack) }
            }
        }
    }
}

/** Switch tabs without stacking copies, keeping each tab's state. */
private fun NavHostController.navigateToTab(tab: TopLevelDestination) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
