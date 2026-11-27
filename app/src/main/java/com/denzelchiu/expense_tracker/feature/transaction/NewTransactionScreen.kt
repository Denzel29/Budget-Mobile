package com.denzelchiu.expense_tracker.feature.transaction

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.denzelchiu.expense_tracker.R
import com.denzelchiu.expense_tracker.ui.components.DetailScreen
import com.denzelchiu.expense_tracker.ui.components.PlaceholderCard
import com.denzelchiu.expense_tracker.ui.components.SegmentedControl

@Composable
fun NewTransactionScreen(onClose: () -> Unit) {
    var type by rememberSaveable { mutableIntStateOf(0) }
    DetailScreen(
        navigationIcon = Icons.Outlined.Close,
        navigationDescription = stringResource(R.string.action_close),
        onNavigate = onClose,
        titleRegular = stringResource(R.string.heading_new),
        titleBold = stringResource(R.string.heading_transaction),
    ) {
        SegmentedControl(
            options = listOf(
                stringResource(R.string.tab_expense),
                stringResource(R.string.tab_income),
                stringResource(R.string.tab_transfer),
            ),
            selectedIndex = type,
            onSelect = { type = it },
        )
        PlaceholderCard(
            icon = Icons.Outlined.EditNote,
            title = stringResource(R.string.placeholder_new_title),
            body = stringResource(R.string.placeholder_new_body),
        )
    }
}
