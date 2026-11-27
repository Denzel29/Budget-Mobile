package com.denzelchiu.expense_tracker.feature.accounts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.denzelchiu.expense_tracker.R
import com.denzelchiu.expense_tracker.core.money.AppCurrency
import com.denzelchiu.expense_tracker.core.money.MoneyFormatter
import com.denzelchiu.expense_tracker.ui.components.AccountRow
import com.denzelchiu.expense_tracker.ui.components.AmountText
import com.denzelchiu.expense_tracker.ui.components.CircleIconButton
import com.denzelchiu.expense_tracker.ui.components.FormCard
import com.denzelchiu.expense_tracker.ui.components.FormDivider
import com.denzelchiu.expense_tracker.ui.components.HeroCard
import com.denzelchiu.expense_tracker.ui.components.PlaceholderCard
import com.denzelchiu.expense_tracker.ui.components.SectionHeader
import com.denzelchiu.expense_tracker.ui.components.SegmentedControl
import com.denzelchiu.expense_tracker.ui.components.TabScreen
import com.denzelchiu.expense_tracker.ui.components.TwoPartHeading
import com.denzelchiu.expense_tracker.ui.theme.ExpenseTheme
import com.denzelchiu.expense_tracker.ui.theme.PillShape

@Composable
fun AccountsScreen(
    contentPadding: PaddingValues,
    onOpenAccount: (Long) -> Unit,
    onAddAccount: () -> Unit,
    onTransfer: () -> Unit,
    viewModel: AccountsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    TabScreen(
        contentPadding = contentPadding,
        header = {
            TwoPartHeading(
                regular = stringResource(R.string.heading_your),
                bold = stringResource(R.string.heading_accounts),
                modifier = Modifier.weight(1f),
            )
            CircleIconButton(
                icon = Icons.Outlined.Add,
                contentDescription = stringResource(R.string.action_add_account),
                onClick = onAddAccount,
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
            0 -> {
                TotalBalanceCard(totals = state.totals, onTransfer = onTransfer)
                Spacer(Modifier.height(4.dp))
                SectionHeader(
                    regular = stringResource(R.string.heading_source),
                    bold = stringResource(R.string.heading_accounts),
                )
                FormCard {
                    state.accounts.forEach { item ->
                        AccountRow(
                            item = item,
                            label = state.labels[item.account.id] ?: item.account.name,
                            onClick = { onOpenAccount(item.account.id) },
                        )
                        FormDivider()
                    }
                    AddAccountRow(onClick = onAddAccount)
                }
            }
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

@Composable
private fun TotalBalanceCard(totals: Map<AppCurrency, Long>, onTransfer: () -> Unit) {
    val colors = ExpenseTheme.colors
    val onPrimary = colors.onPrimary
    HeroCard {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.total_balance),
                    style = MaterialTheme.typography.bodyMedium,
                    color = onPrimary.copy(alpha = 0.78f),
                )
                val entries = totals.entries.toList()
                val first = entries.firstOrNull()
                if (first != null) {
                    AmountText(
                        minor = first.value,
                        currency = first.key,
                        style = ExpenseTheme.textStyles.amountHero,
                        color = onPrimary,
                        codeColor = onPrimary.copy(alpha = 0.8f),
                    )
                }
                entries.drop(1).forEach { (currency, total) ->
                    Text(
                        text = "+ " + MoneyFormatter.format(total, currency, withCode = true),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = onPrimary.copy(alpha = 0.9f),
                    )
                }
            }
            Row(
                modifier = Modifier
                    .clip(PillShape)
                    .background(colors.surface)
                    .clickable(onClick = onTransfer)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.SwapHoriz, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.action_transfer),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.primary,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.totals_note),
            style = MaterialTheme.typography.labelSmall,
            color = onPrimary.copy(alpha = 0.7f),
        )
    }
}

@Composable
private fun AddAccountRow(onClick: () -> Unit) {
    val colors = ExpenseTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Outlined.Add, contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            text = stringResource(R.string.action_add_account),
            style = MaterialTheme.typography.labelLarge,
            color = colors.primary,
        )
    }
}
