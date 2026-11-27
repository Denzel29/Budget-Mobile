package com.denzelchiu.expense_tracker.feature.accounts

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.denzelchiu.expense_tracker.R
import com.denzelchiu.expense_tracker.ui.components.CircleIconButton
import com.denzelchiu.expense_tracker.ui.components.PlaceholderCard
import com.denzelchiu.expense_tracker.ui.components.SegmentedControl
import com.denzelchiu.expense_tracker.ui.components.TabScreen
import com.denzelchiu.expense_tracker.ui.components.TwoPartHeading

@Composable
fun AccountsScreen(contentPadding: PaddingValues) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    TabScreen(
        contentPadding = contentPadding,
        header = {
            TwoPartHeading(
                regular = stringResource(R.string.heading_your),
                bold = stringResource(R.string.heading_accounts),
                modifier = Modifier.weight(1f),
            )
            // Adding accounts is built in Phase 1.
            CircleIconButton(
                icon = Icons.Outlined.Add,
                contentDescription = stringResource(R.string.action_add_account),
                onClick = {},
            )
        },
    ) {
        SegmentedControl(
            options = listOf(
                stringResource(R.string.tab_accounts),
                stringResource(R.string.tab_categories),
                stringResource(R.string.tab_budget),
            ),
            selectedIndex = tab,
            onSelect = { tab = it },
        )
        when (tab) {
            0 -> PlaceholderCard(
                icon = Icons.Outlined.AccountBalance,
                title = stringResource(R.string.placeholder_accounts_title),
                body = stringResource(R.string.placeholder_accounts_body),
            )
            1 -> PlaceholderCard(
                icon = Icons.Outlined.Category,
                title = stringResource(R.string.placeholder_categories_title),
                body = stringResource(R.string.placeholder_categories_body),
            )
            else -> PlaceholderCard(
                icon = Icons.Outlined.PieChart,
                title = stringResource(R.string.placeholder_budget_title),
                body = stringResource(R.string.placeholder_budget_body),
            )
        }
    }
}
