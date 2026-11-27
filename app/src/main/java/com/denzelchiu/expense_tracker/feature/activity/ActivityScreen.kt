package com.denzelchiu.expense_tracker.feature.activity

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.denzelchiu.expense_tracker.R
import com.denzelchiu.expense_tracker.domain.ActivityFilter
import com.denzelchiu.expense_tracker.ui.components.FilterPill
import com.denzelchiu.expense_tracker.ui.components.PlaceholderCard
import com.denzelchiu.expense_tracker.ui.components.TabListScreen
import com.denzelchiu.expense_tracker.ui.components.TwoPartHeading
import com.denzelchiu.expense_tracker.ui.components.activityDays

@Composable
fun ActivityScreen(
    contentPadding: PaddingValues,
    onOpenTransaction: (Long) -> Unit,
    viewModel: ActivityViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    TabListScreen(
        contentPadding = contentPadding,
        header = {
            TwoPartHeading(
                regular = stringResource(R.string.heading_your),
                bold = stringResource(R.string.heading_activity),
                modifier = Modifier.weight(1f),
            )
        },
    ) {
        item(key = "filters") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FILTERS.forEach { (filter, label) ->
                    FilterPill(
                        label = stringResource(label),
                        selected = state.filter == filter,
                        onClick = { viewModel.setFilter(filter) },
                    )
                }
            }
        }
        if (!state.loading && state.groups.isEmpty()) {
            item(key = "empty") {
                if (state.hasAnyTransactions) {
                    PlaceholderCard(
                        icon = Icons.Outlined.FilterList,
                        title = stringResource(R.string.filter_empty_title),
                        body = stringResource(R.string.filter_empty_body),
                    )
                } else {
                    PlaceholderCard(
                        icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                        title = stringResource(R.string.placeholder_activity_title),
                        body = stringResource(R.string.placeholder_activity_body),
                    )
                }
            }
        }
        activityDays(
            groups = state.groups,
            labels = state.labels,
            today = state.today,
            onOpen = onOpenTransaction,
        )
    }
}

private val FILTERS = listOf(
    ActivityFilter.ALL to R.string.filter_all,
    ActivityFilter.INCOME to R.string.filter_income,
    ActivityFilter.EXPENSES to R.string.filter_expenses,
    ActivityFilter.TRANSFERS to R.string.filter_transfers,
)
