package com.denzelchiu.expense_tracker.feature.categories

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.denzelchiu.expense_tracker.domain.ActivityItem
import com.denzelchiu.expense_tracker.ui.components.ActivityRow
import com.denzelchiu.expense_tracker.ui.components.AmountText
import com.denzelchiu.expense_tracker.ui.components.BudgetBar
import com.denzelchiu.expense_tracker.ui.components.BudgetStatusChip
import com.denzelchiu.expense_tracker.ui.components.CategoryIconSquare
import com.denzelchiu.expense_tracker.ui.components.DetailScreen
import com.denzelchiu.expense_tracker.ui.components.FieldLabel
import com.denzelchiu.expense_tracker.ui.components.FormCard
import com.denzelchiu.expense_tracker.ui.components.FormDivider
import com.denzelchiu.expense_tracker.ui.components.HeroCard
import com.denzelchiu.expense_tracker.ui.components.PlaceholderCard
import com.denzelchiu.expense_tracker.ui.format.label
import com.denzelchiu.expense_tracker.ui.theme.ExpenseTheme
import com.denzelchiu.expense_tracker.ui.theme.PillShape

/** Where this month's money went in one category, opened from the budget list on Home. */
@Composable
fun CategorySpendingScreen(
    onBack: () -> Unit,
    onOpenTransaction: (Long) -> Unit,
    viewModel: CategorySpendingViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val category = state.category
    val colors = ExpenseTheme.colors
    val onPrimary = colors.onPrimary

    DetailScreen(
        navigationIcon = Icons.AutoMirrored.Outlined.ArrowBack,
        navigationDescription = stringResource(R.string.action_back),
        onNavigate = onBack,
        titleRegular = "",
        titleBold = category?.name.orEmpty(),
    ) {
        if (category == null) return@DetailScreen

        HeroCard {
            Text(
                text = state.month.label(),
                style = MaterialTheme.typography.labelMedium,
                color = onPrimary,
                modifier = Modifier
                    .clip(PillShape)
                    .background(onPrimary.copy(alpha = 0.16f))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            )
            Spacer(Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.spending_spent),
                style = MaterialTheme.typography.bodyMedium,
                color = onPrimary.copy(alpha = 0.78f),
            )
            AmountText(
                minor = state.spent,
                currency = AppCurrency.RWF,
                style = ExpenseTheme.textStyles.amountHero,
                color = onPrimary,
                codeColor = onPrimary.copy(alpha = 0.8f),
            )
            Spacer(Modifier.height(14.dp))
            if (state.planned > 0) {
                BudgetBar(fraction = state.percent / 100f, status = state.status, onPrimary = true)
                Spacer(Modifier.height(10.dp))
                Row {
                    Text(
                        text = stringResource(R.string.home_budget_label, MoneyFormatter.format(state.planned, AppCurrency.RWF)),
                        style = MaterialTheme.typography.bodySmall,
                        color = onPrimary.copy(alpha = 0.85f),
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = if (state.left >= 0) {
                            stringResource(R.string.budget_left_text, MoneyFormatter.format(state.left, AppCurrency.RWF))
                        } else {
                            stringResource(R.string.budget_over_by, MoneyFormatter.format(-state.left, AppCurrency.RWF))
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = onPrimary,
                    )
                }
            } else {
                Text(
                    text = stringResource(R.string.spending_no_budget),
                    style = MaterialTheme.typography.bodySmall,
                    color = onPrimary.copy(alpha = 0.85f),
                )
            }
        }

        if (state.spent == 0L) {
            PlaceholderCard(
                icon = com.denzelchiu.expense_tracker.ui.components.CategoryIcons.get(category.iconKey),
                title = category.name,
                body = stringResource(R.string.spending_none),
            )
            return@DetailScreen
        }

        if (state.bySub.isNotEmpty()) {
            FieldLabel(stringResource(R.string.spending_by_sub))
            FormCard {
                state.bySub.forEach { (sub, amount) ->
                    AmountRow(sub, sub.name, amount)
                    FormDivider()
                }
                if (state.own > 0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.spending_in_category),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                            modifier = Modifier.weight(1f),
                        )
                        AmountText(minor = state.own, currency = AppCurrency.RWF)
                    }
                }
            }
        }

        FieldLabel(stringResource(R.string.spending_recent))
        FormCard {
            state.recent.forEachIndexed { index, tx ->
                if (index > 0) FormDivider()
                ActivityRow(
                    item = ActivityItem.Entry(tx),
                    labels = state.labels,
                    onClick = { onOpenTransaction(tx.id) },
                )
            }
        }
    }
}

@Composable
private fun AmountRow(category: com.denzelchiu.expense_tracker.domain.model.Category, name: String, amount: Long) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryIconSquare(category, size = 40.dp)
        Spacer(Modifier.width(14.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.titleSmall,
            color = ExpenseTheme.colors.textPrimary,
            modifier = Modifier.weight(1f),
        )
        AmountText(minor = amount, currency = AppCurrency.RWF)
    }
}
