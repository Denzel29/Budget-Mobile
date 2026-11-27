package com.denzelchiu.expense_tracker.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.ui.graphics.vector.ImageVector
import com.denzelchiu.expense_tracker.R

/** Route strings for every screen. */
object Routes {
    const val HOME = "home"
    const val ACTIVITY = "activity"
    const val ACCOUNTS = "accounts"
    const val REPORTS = "reports"
    const val SETTINGS = "settings"
    const val NEW_TRANSACTION = "new_transaction"
}

/** The four tabs in the bottom bar. The + button in the middle opens [Routes.NEW_TRANSACTION]. */
enum class TopLevelDestination(
    val route: String,
    @StringRes val label: Int,
    val icon: ImageVector,
) {
    HOME(Routes.HOME, R.string.nav_home, Icons.Outlined.Home),
    ACTIVITY(Routes.ACTIVITY, R.string.nav_activity, Icons.AutoMirrored.Outlined.ReceiptLong),
    ACCOUNTS(Routes.ACCOUNTS, R.string.nav_accounts, Icons.Outlined.AccountBalanceWallet),
    REPORTS(Routes.REPORTS, R.string.nav_reports, Icons.Outlined.BarChart),
}
