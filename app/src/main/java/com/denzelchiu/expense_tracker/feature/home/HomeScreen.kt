package com.denzelchiu.expense_tracker.feature.home

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.denzelchiu.expense_tracker.R
import com.denzelchiu.expense_tracker.core.money.AppCurrency
import com.denzelchiu.expense_tracker.core.money.MoneyFormatter
import com.denzelchiu.expense_tracker.domain.BudgetSummary
import com.denzelchiu.expense_tracker.domain.model.AccountWithBalance
import com.denzelchiu.expense_tracker.ui.components.AmountText
import com.denzelchiu.expense_tracker.ui.components.BudgetBar
import com.denzelchiu.expense_tracker.ui.components.BudgetLineRow
import com.denzelchiu.expense_tracker.ui.components.ExpenseCard
import com.denzelchiu.expense_tracker.ui.components.SecondaryButton
import com.denzelchiu.expense_tracker.ui.components.CircleIconButton
import com.denzelchiu.expense_tracker.ui.components.CurrencyTag
import com.denzelchiu.expense_tracker.ui.components.HeroCard
import com.denzelchiu.expense_tracker.ui.components.IconSquare
import com.denzelchiu.expense_tracker.ui.components.SectionHeader
import com.denzelchiu.expense_tracker.ui.components.TabScreen
import com.denzelchiu.expense_tracker.ui.components.cardSurface
import com.denzelchiu.expense_tracker.ui.components.icon
import com.denzelchiu.expense_tracker.ui.format.label
import com.denzelchiu.expense_tracker.ui.theme.ExpenseTheme
import com.denzelchiu.expense_tracker.ui.theme.PillShape
import java.time.LocalTime
import java.time.YearMonth

@Composable
fun HomeScreen(
    contentPadding: PaddingValues,
    onOpenSettings: () -> Unit,
    onOpenAccount: (Long) -> Unit,
    onSeeAllAccounts: () -> Unit,
    onEditBudget: () -> Unit,
    onOpenCategory: (Long) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val greeting = remember { greetingFor(LocalTime.now()) }
    TabScreen(
        contentPadding = contentPadding,
        header = {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(greeting),
                    style = MaterialTheme.typography.headlineSmall,
                    color = ExpenseTheme.colors.textPrimary,
                )
                Text(
                    text = stringResource(R.string.user_name),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = ExpenseTheme.colors.textPrimary,
                )
            }
            CircleIconButton(
                icon = Icons.Outlined.Tune,
                contentDescription = stringResource(R.string.action_settings),
                onClick = onOpenSettings,
            )
        },
    ) {
        if (state.hasBudget) {
            BudgetCard(month = state.month, summary = state.budget)
        } else {
            MonthCard(month = state.month, spent = state.spent, income = state.income)
            PlanPrompt(onPlan = onEditBudget)
        }
        Spacer(Modifier.height(8.dp))
        SectionHeader(
            regular = stringResource(R.string.heading_your),
            bold = stringResource(R.string.heading_accounts),
            action = stringResource(R.string.action_see_all),
            onAction = onSeeAllAccounts,
        )
        AccountCards(accounts = state.accounts, labels = state.labels, onOpen = onOpenAccount)
        if (state.hasBudget) {
            Spacer(Modifier.height(8.dp))
            SectionHeader(
                regular = stringResource(R.string.heading_budget),
                bold = stringResource(R.string.heading_by_category),
                action = stringResource(R.string.action_edit_plan),
                onAction = onEditBudget,
            )
            ExpenseCard {
                state.budget.lines.forEachIndexed { index, line ->
                    if (index > 0) Spacer(Modifier.height(16.dp))
                    BudgetLineRow(line = line, onClick = { onOpenCategory(line.category.id) })
                }
            }
        }
    }
}

/** The blue card when a budget is set: what is left to spend this month. */
@Composable
private fun BudgetCard(month: YearMonth, summary: BudgetSummary) {
    val onPrimary = ExpenseTheme.colors.onPrimary
    val over = summary.left < 0
    HeroCard {
        Text(
            text = month.label(),
            style = MaterialTheme.typography.labelMedium,
            color = onPrimary,
            modifier = Modifier
                .clip(PillShape)
                .background(onPrimary.copy(alpha = 0.16f))
                .padding(horizontal = 14.dp, vertical = 6.dp),
        )
        Spacer(Modifier.height(18.dp))
        Text(
            text = stringResource(if (over) R.string.home_over_budget else R.string.home_left_to_spend),
            style = MaterialTheme.typography.bodyMedium,
            color = onPrimary.copy(alpha = 0.78f),
        )
        AmountText(
            minor = kotlin.math.abs(summary.left),
            currency = AppCurrency.RWF,
            style = ExpenseTheme.textStyles.amountHero,
            color = onPrimary,
            codeColor = onPrimary.copy(alpha = 0.8f),
        )
        Spacer(Modifier.height(16.dp))
        BudgetBar(fraction = summary.percent / 100f, status = summary.status, onPrimary = true)
        Spacer(Modifier.height(10.dp))
        Row {
            Text(
                text = stringResource(R.string.home_spent_label, MoneyFormatter.format(summary.plannedSpent, AppCurrency.RWF)),
                style = MaterialTheme.typography.bodySmall,
                color = onPrimary.copy(alpha = 0.85f),
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.home_budget_label, MoneyFormatter.format(summary.totalPlanned, AppCurrency.RWF)),
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = onPrimary,
            )
        }
    }
}

@Composable
private fun PlanPrompt(onPlan: () -> Unit) {
    ExpenseCard {
        Text(
            text = stringResource(R.string.home_plan_title),
            style = MaterialTheme.typography.titleSmall,
            color = ExpenseTheme.colors.textPrimary,
        )
        Text(
            text = stringResource(R.string.home_plan_body),
            style = MaterialTheme.typography.bodyMedium,
            color = ExpenseTheme.colors.textSecondary,
        )
        Spacer(Modifier.height(12.dp))
        SecondaryButton(text = stringResource(R.string.action_plan_budget), onClick = onPlan)
    }
}

/** Without a budget, the blue card shows this month's RWF spending and income. */
@Composable
private fun MonthCard(month: YearMonth, spent: Long, income: Long) {
    val onPrimary = ExpenseTheme.colors.onPrimary
    HeroCard {
        Text(
            text = month.label(),
            style = MaterialTheme.typography.labelMedium,
            color = onPrimary,
            modifier = Modifier
                .clip(PillShape)
                .background(onPrimary.copy(alpha = 0.16f))
                .padding(horizontal = 14.dp, vertical = 6.dp),
        )
        Spacer(Modifier.height(18.dp))
        Text(
            text = stringResource(R.string.spent_this_month),
            style = MaterialTheme.typography.bodyMedium,
            color = onPrimary.copy(alpha = 0.78f),
        )
        AmountText(
            minor = spent,
            currency = AppCurrency.RWF,
            style = ExpenseTheme.textStyles.amountHero,
            color = onPrimary,
            codeColor = onPrimary.copy(alpha = 0.8f),
        )
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.income_this_month),
                style = MaterialTheme.typography.bodySmall,
                color = onPrimary.copy(alpha = 0.85f),
                modifier = Modifier.weight(1f),
            )
            AmountText(
                minor = income,
                currency = AppCurrency.RWF,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = onPrimary,
                codeColor = onPrimary.copy(alpha = 0.8f),
            )
        }
    }
}

@Composable
private fun AccountCards(accounts: List<AccountWithBalance>, labels: Map<Long, String>, onOpen: (Long) -> Unit) {
    val fits = accounts.size <= 3
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .let { if (fits) it else it.horizontalScroll(rememberScrollState()) },
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        accounts.forEach { item ->
            val cardModifier = if (fits) Modifier.weight(1f) else Modifier.width(112.dp)
            // The currency tag already tells same-named accounts apart, so the plain name is enough here.
            AccountCard(
                item = item,
                label = item.account.name,
                onClick = { onOpen(item.account.id) },
                modifier = cardModifier,
            )
        }
    }
}

@Composable
private fun AccountCard(item: AccountWithBalance, label: String, onClick: () -> Unit, modifier: Modifier) {
    val colors = ExpenseTheme.colors
    Column(
        modifier = modifier
            .cardSurface()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconSquare(icon = item.account.type.icon)
            Spacer(Modifier.weight(1f))
            CurrencyTag(code = item.account.currency.code)
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        AmountText(
            minor = item.balance,
            currency = item.account.currency,
            showCode = false,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        )
    }
}

@StringRes
private fun greetingFor(time: LocalTime): Int = when (time.hour) {
    in 0..11 -> R.string.greeting_morning
    in 12..16 -> R.string.greeting_afternoon
    else -> R.string.greeting_evening
}
