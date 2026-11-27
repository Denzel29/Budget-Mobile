package com.denzelchiu.expense_tracker.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.ui.graphics.vector.ImageVector
import com.denzelchiu.expense_tracker.R

/** Navigation argument names, shared with the ViewModels that read them from SavedStateHandle. */
object NavArgs {
    const val ACCOUNT_ID = "accountId"
    const val TX_ID = "txId"
    const val KIND = "kind"
    const val CATEGORY_ID = "categoryId"
    const val CATEGORY_TYPE = "categoryType"
    const val PARENT_ID = "parentId"
}

/** Route patterns and builders for every screen. */
object Routes {
    const val HOME = "home"
    const val ACTIVITY = "activity"
    const val ACCOUNTS = "accounts"
    const val REPORTS = "reports"
    const val SETTINGS = "settings"

    const val ACCOUNT_DETAIL = "account/{${NavArgs.ACCOUNT_ID}}"
    const val ACCOUNT_EDITOR = "account_edit?${NavArgs.ACCOUNT_ID}={${NavArgs.ACCOUNT_ID}}"
    const val TRANSACTION_DETAIL = "transaction/{${NavArgs.TX_ID}}"
    const val TRANSACTION_EDITOR =
        "transaction_edit?${NavArgs.TX_ID}={${NavArgs.TX_ID}}&${NavArgs.KIND}={${NavArgs.KIND}}" +
            "&${NavArgs.ACCOUNT_ID}={${NavArgs.ACCOUNT_ID}}"

    const val CATEGORY_EDITOR =
        "category_edit?${NavArgs.CATEGORY_ID}={${NavArgs.CATEGORY_ID}}&${NavArgs.CATEGORY_TYPE}={${NavArgs.CATEGORY_TYPE}}" +
            "&${NavArgs.PARENT_ID}={${NavArgs.PARENT_ID}}"
    const val CATEGORY_SPENDING = "category_spending/{${NavArgs.CATEGORY_ID}}"

    /** Edit [id], or create a category of [type], or a subcategory of [parentId]. */
    fun categoryEditor(id: Long? = null, type: String? = null, parentId: Long? = null): String {
        val params = buildList {
            if (id != null) add("${NavArgs.CATEGORY_ID}=$id")
            if (type != null) add("${NavArgs.CATEGORY_TYPE}=$type")
            if (parentId != null) add("${NavArgs.PARENT_ID}=$parentId")
        }
        return if (params.isEmpty()) "category_edit" else "category_edit?" + params.joinToString("&")
    }

    fun categorySpending(id: Long) = "category_spending/$id"

    fun accountDetail(id: Long) = "account/$id"

    fun accountEditor(id: Long? = null) = if (id == null) "account_edit" else "account_edit?${NavArgs.ACCOUNT_ID}=$id"

    fun transactionDetail(id: Long) = "transaction/$id"

    /** New transaction when [txId] is null. [kind] is EXPENSE, INCOME or TRANSFER. */
    fun transactionEditor(txId: Long? = null, kind: String? = null, accountId: Long? = null): String {
        val params = buildList {
            if (txId != null) add("${NavArgs.TX_ID}=$txId")
            if (kind != null) add("${NavArgs.KIND}=$kind")
            if (accountId != null) add("${NavArgs.ACCOUNT_ID}=$accountId")
        }
        return if (params.isEmpty()) "transaction_edit" else "transaction_edit?" + params.joinToString("&")
    }
}

/** The four tabs in the bottom bar. The + button in the middle opens the transaction editor. */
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
