package com.denzelchiu.expense_tracker.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.denzelchiu.expense_tracker.feature.accounts.AccountDetailScreen
import com.denzelchiu.expense_tracker.feature.accounts.AccountEditorScreen
import com.denzelchiu.expense_tracker.feature.accounts.AccountsScreen
import com.denzelchiu.expense_tracker.feature.activity.ActivityScreen
import com.denzelchiu.expense_tracker.feature.categories.CategoryEditorScreen
import com.denzelchiu.expense_tracker.feature.categories.CategorySpendingScreen
import com.denzelchiu.expense_tracker.feature.home.HomeScreen
import com.denzelchiu.expense_tracker.feature.reports.ReportsScreen
import com.denzelchiu.expense_tracker.feature.settings.SettingsScreen
import com.denzelchiu.expense_tracker.feature.transaction.EntryKind
import com.denzelchiu.expense_tracker.feature.transaction.TransactionDetailScreen
import com.denzelchiu.expense_tracker.feature.transaction.TransactionEditorScreen
import com.denzelchiu.expense_tracker.ui.components.AppBackground
import com.denzelchiu.expense_tracker.ui.components.AppBottomBar

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val selectedTab = TopLevelDestination.entries.firstOrNull { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route } == true
    }

    // The Accounts screen's tab, kept here so Home can open it straight on the Budget tab.
    var accountsTab by rememberSaveable { mutableIntStateOf(0) }

    val openTransaction: (Long) -> Unit = { navController.navigate(Routes.transactionDetail(it)) }
    val openAccount: (Long) -> Unit = { navController.navigate(Routes.accountDetail(it)) }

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
                        onAddClick = { navController.navigate(Routes.transactionEditor()) },
                    )
                }
            },
        ) { innerPadding ->
            NavHost(navController = navController, startDestination = Routes.HOME) {
                composable(Routes.HOME) {
                    HomeScreen(
                        contentPadding = innerPadding,
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                        onOpenAccount = openAccount,
                        onSeeAllAccounts = {
                            accountsTab = 0
                            navController.navigateToTab(TopLevelDestination.ACCOUNTS)
                        },
                        onEditBudget = {
                            accountsTab = 2
                            navController.navigateToTab(TopLevelDestination.ACCOUNTS)
                        },
                        onOpenCategory = { navController.navigate(Routes.categorySpending(it)) },
                    )
                }
                composable(Routes.ACTIVITY) {
                    ActivityScreen(contentPadding = innerPadding, onOpenTransaction = openTransaction)
                }
                composable(Routes.ACCOUNTS) {
                    AccountsScreen(
                        contentPadding = innerPadding,
                        onOpenAccount = openAccount,
                        onAddAccount = { navController.navigate(Routes.accountEditor()) },
                        onTransfer = { navController.navigate(Routes.transactionEditor(kind = EntryKind.TRANSFER.name)) },
                        tab = accountsTab,
                        onTabChange = { accountsTab = it },
                        onOpenCategory = { navController.navigate(Routes.categoryEditor(id = it)) },
                        onAddCategory = { navController.navigate(Routes.categoryEditor(type = it.name)) },
                    )
                }
                composable(Routes.REPORTS) { ReportsScreen(contentPadding = innerPadding) }
                composable(Routes.SETTINGS) { SettingsScreen(onBack = navController::popBackStack) }

                composable(
                    route = Routes.ACCOUNT_DETAIL,
                    arguments = listOf(navArgument(NavArgs.ACCOUNT_ID) { type = NavType.LongType }),
                ) {
                    AccountDetailScreen(
                        onBack = navController::popBackStack,
                        onEdit = { navController.navigate(Routes.accountEditor(it)) },
                        onOpenTransaction = openTransaction,
                        onAddTransaction = { navController.navigate(Routes.transactionEditor(accountId = it)) },
                    )
                }
                composable(
                    route = Routes.ACCOUNT_EDITOR,
                    arguments = listOf(
                        navArgument(NavArgs.ACCOUNT_ID) {
                            type = NavType.LongType
                            defaultValue = -1L
                        },
                    ),
                ) {
                    AccountEditorScreen(onClose = navController::popBackStack)
                }
                composable(
                    route = Routes.CATEGORY_EDITOR,
                    arguments = listOf(
                        navArgument(NavArgs.CATEGORY_ID) {
                            type = NavType.LongType
                            defaultValue = -1L
                        },
                        navArgument(NavArgs.CATEGORY_TYPE) {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                        navArgument(NavArgs.PARENT_ID) {
                            type = NavType.LongType
                            defaultValue = -1L
                        },
                    ),
                ) {
                    CategoryEditorScreen(
                        onClose = navController::popBackStack,
                        onOpenCategory = { navController.navigate(Routes.categoryEditor(id = it)) },
                        onAddSubcategory = { navController.navigate(Routes.categoryEditor(parentId = it)) },
                    )
                }
                composable(
                    route = Routes.CATEGORY_SPENDING,
                    arguments = listOf(navArgument(NavArgs.CATEGORY_ID) { type = NavType.LongType }),
                ) {
                    CategorySpendingScreen(
                        onBack = navController::popBackStack,
                        onOpenTransaction = openTransaction,
                    )
                }
                composable(
                    route = Routes.TRANSACTION_DETAIL,
                    arguments = listOf(navArgument(NavArgs.TX_ID) { type = NavType.LongType }),
                ) {
                    TransactionDetailScreen(
                        onBack = navController::popBackStack,
                        onEdit = { navController.navigate(Routes.transactionEditor(txId = it)) },
                    )
                }
                composable(
                    route = Routes.TRANSACTION_EDITOR,
                    arguments = listOf(
                        navArgument(NavArgs.TX_ID) {
                            type = NavType.LongType
                            defaultValue = -1L
                        },
                        navArgument(NavArgs.KIND) {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                        navArgument(NavArgs.ACCOUNT_ID) {
                            type = NavType.LongType
                            defaultValue = -1L
                        },
                    ),
                ) {
                    TransactionEditorScreen(onClose = navController::popBackStack)
                }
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
