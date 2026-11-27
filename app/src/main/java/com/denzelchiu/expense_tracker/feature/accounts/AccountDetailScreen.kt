package com.denzelchiu.expense_tracker.feature.accounts

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.denzelchiu.expense_tracker.R
import com.denzelchiu.expense_tracker.core.money.MoneyFormatter
import com.denzelchiu.expense_tracker.ui.components.AmountText
import com.denzelchiu.expense_tracker.ui.components.CircleIconButton
import com.denzelchiu.expense_tracker.ui.components.DetailListScreen
import com.denzelchiu.expense_tracker.ui.components.ExpenseCard
import com.denzelchiu.expense_tracker.ui.components.IconSquare
import com.denzelchiu.expense_tracker.ui.components.PlaceholderCard
import com.denzelchiu.expense_tracker.ui.components.SecondaryButton
import com.denzelchiu.expense_tracker.ui.components.activityDays
import com.denzelchiu.expense_tracker.ui.components.icon
import com.denzelchiu.expense_tracker.ui.components.label
import com.denzelchiu.expense_tracker.ui.theme.ExpenseTheme

@Composable
fun AccountDetailScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onOpenTransaction: (Long) -> Unit,
    onAddTransaction: (Long) -> Unit,
    viewModel: AccountDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val item = state.account
    DetailListScreen(
        navigationIcon = Icons.AutoMirrored.Outlined.ArrowBack,
        navigationDescription = stringResource(R.string.action_back),
        onNavigate = onBack,
        titleRegular = "",
        titleBold = state.label,
        actions = {
            CircleIconButton(
                icon = Icons.Outlined.Edit,
                contentDescription = stringResource(R.string.action_edit_account),
                onClick = { onEdit(viewModel.accountId) },
            )
        },
    ) {
        if (item != null) {
            item(key = "balance") {
                ExpenseCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconSquare(icon = item.account.type.icon, size = 44.dp, iconSize = 22.dp, corner = 14.dp)
                        Spacer(Modifier.width(14.dp))
                        Text(
                            text = stringResource(
                                R.string.account_subtitle,
                                item.account.currency.code,
                                item.account.type.label(),
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = ExpenseTheme.colors.textSecondary,
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.label_balance),
                        style = MaterialTheme.typography.bodySmall,
                        color = ExpenseTheme.colors.textSecondary,
                    )
                    AmountText(
                        minor = item.balance,
                        currency = item.account.currency,
                        style = ExpenseTheme.textStyles.amountLarge,
                    )
                    Text(
                        text = stringResource(
                            R.string.opening_balance_value,
                            MoneyFormatter.format(item.account.openingBalance, item.account.currency, withCode = true),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = ExpenseTheme.colors.textMuted,
                    )
                }
            }
            item(key = "add") {
                SecondaryButton(
                    text = stringResource(R.string.action_add_transaction),
                    icon = Icons.Outlined.Add,
                    onClick = { onAddTransaction(viewModel.accountId) },
                )
            }
        }
        if (!state.loading && state.groups.isEmpty()) {
            item(key = "empty") {
                PlaceholderCard(
                    icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                    title = stringResource(R.string.account_empty_title),
                    body = stringResource(R.string.account_empty_body),
                )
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
