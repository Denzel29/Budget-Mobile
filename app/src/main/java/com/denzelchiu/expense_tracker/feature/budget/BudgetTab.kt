package com.denzelchiu.expense_tracker.feature.budget

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.denzelchiu.expense_tracker.R
import com.denzelchiu.expense_tracker.core.money.AppCurrency
import com.denzelchiu.expense_tracker.core.money.MoneyFormatter
import com.denzelchiu.expense_tracker.core.money.MoneyParser
import com.denzelchiu.expense_tracker.domain.BudgetLine
import com.denzelchiu.expense_tracker.domain.BudgetStatus
import com.denzelchiu.expense_tracker.domain.model.Category
import com.denzelchiu.expense_tracker.ui.components.AddActionRow
import com.denzelchiu.expense_tracker.ui.components.AmountText
import com.denzelchiu.expense_tracker.ui.components.BudgetBar
import com.denzelchiu.expense_tracker.ui.components.BudgetLineRow
import com.denzelchiu.expense_tracker.ui.components.BudgetStatusChip
import com.denzelchiu.expense_tracker.ui.components.CategoryIcons
import com.denzelchiu.expense_tracker.ui.components.CircleIconButton
import com.denzelchiu.expense_tracker.ui.components.ExpenseCard
import com.denzelchiu.expense_tracker.ui.components.FormCard
import com.denzelchiu.expense_tracker.ui.components.FormDivider
import com.denzelchiu.expense_tracker.ui.components.FormRow
import com.denzelchiu.expense_tracker.ui.components.HeroCard
import com.denzelchiu.expense_tracker.ui.components.IconCircle
import com.denzelchiu.expense_tracker.ui.components.PlaceholderCard
import com.denzelchiu.expense_tracker.ui.components.SecondaryButton
import com.denzelchiu.expense_tracker.ui.components.textColor
import com.denzelchiu.expense_tracker.ui.format.label
import com.denzelchiu.expense_tracker.ui.theme.ExpenseTheme
import java.time.format.TextStyle
import java.util.Locale

private val Rwf = AppCurrency.RWF

/** The Budget tab: plan the month, then watch planned against actual. All amounts are RWF. */
@Composable
fun BudgetTab(viewModel: BudgetViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val summary = state.summary
    var editing by rememberSaveable { mutableStateOf<Long?>(null) }
    var showIncome by rememberSaveable { mutableStateOf(false) }
    var showAdd by rememberSaveable { mutableStateOf(false) }
    var adding by rememberSaveable { mutableStateOf<Long?>(null) }

    MonthSwitcher(
        label = state.month.label(),
        onPrevious = viewModel::previousMonth,
        onNext = viewModel::nextMonth,
    )

    if (summary.lines.isEmpty()) {
        PlaceholderCard(
            icon = Icons.Outlined.PieChart,
            title = stringResource(R.string.budget_empty_title),
            body = stringResource(R.string.budget_empty_body),
        )
    } else {
        PlanCard(summary.totalPlanned, summary.plannedSpent, summary.left, summary.percent, summary.status)
    }

    FormCard {
        FormRow(
            icon = Icons.Outlined.Savings,
            label = stringResource(R.string.budget_expected_income),
            value = if (summary.expectedIncome > 0) {
                MoneyFormatter.format(summary.expectedIncome, Rwf, withCode = true)
            } else {
                stringResource(R.string.budget_not_planned)
            },
            valueIsPlaceholder = summary.expectedIncome <= 0,
            onClick = { showIncome = true },
        )
        if (summary.expectedIncome > 0 && summary.lines.isNotEmpty()) {
            FormDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.budget_not_planned),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ExpenseTheme.colors.textSecondary,
                    modifier = Modifier.weight(1f),
                )
                AmountText(
                    minor = summary.unplannedIncome,
                    currency = Rwf,
                    color = if (summary.unplannedIncome < 0) ExpenseTheme.colors.danger else ExpenseTheme.colors.textPrimary,
                )
            }
        }
    }

    if (state.canCopy) {
        val previousName = state.month.minusMonths(1).month.getDisplayName(TextStyle.FULL, Locale.getDefault())
        SecondaryButton(
            text = stringResource(R.string.budget_copy, previousName),
            icon = Icons.Outlined.ContentCopy,
            onClick = viewModel::copyPreviousMonth,
        )
    }

    if (summary.lines.isNotEmpty()) {
        ExpenseCard {
            summary.lines.forEachIndexed { index, line ->
                if (index > 0) Spacer(Modifier.height(16.dp))
                BudgetLineRow(line = line, onClick = { editing = line.category.id })
            }
        }
    }

    if (state.unplanned.isNotEmpty()) {
        FormCard {
            AddActionRow(
                text = stringResource(R.string.budget_add_category),
                onClick = { showAdd = true },
            )
        }
    }

    if (summary.unplannedSpent > 0) {
        FormCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.budget_unplanned_spending),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ExpenseTheme.colors.textSecondary,
                    modifier = Modifier.weight(1f),
                )
                AmountText(minor = summary.unplannedSpent, currency = Rwf)
            }
        }
    }

    Text(
        text = stringResource(R.string.budget_rwf_note),
        style = MaterialTheme.typography.bodySmall,
        color = ExpenseTheme.colors.textSecondary,
        modifier = Modifier.padding(start = 4.dp),
    )

    // Dialogs and sheets
    if (showIncome) {
        AmountDialog(
            title = stringResource(R.string.budget_income_title),
            initial = summary.expectedIncome,
            allowZero = true,
            onConfirm = viewModel::setExpectedIncome,
            onDismiss = { showIncome = false },
        )
    }
    if (showAdd) {
        UnplannedSheet(
            categories = state.unplanned,
            onPick = {
                showAdd = false
                adding = it.id
            },
            onDismiss = { showAdd = false },
        )
    }
    adding?.let { categoryId ->
        AmountDialog(
            title = state.unplanned.firstOrNull { it.id == categoryId }?.name ?: stringResource(R.string.budget_edit_title),
            initial = 0,
            allowZero = false,
            onConfirm = { viewModel.setPlanned(categoryId, it) },
            onDismiss = { adding = null },
        )
    }
    editing?.let { categoryId ->
        val line = summary.lines.firstOrNull { it.category.id == categoryId }
        if (line == null) {
            editing = null
        } else {
            AmountDialog(
                title = line.category.name,
                initial = line.planned,
                allowZero = false,
                onConfirm = { viewModel.setPlanned(categoryId, it) },
                onRemove = { viewModel.removePlanned(categoryId) },
                onDismiss = { editing = null },
            )
        }
    }
}

@Composable
private fun MonthSwitcher(label: String, onPrevious: () -> Unit, onNext: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        CircleIconButton(
            icon = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
            contentDescription = stringResource(R.string.budget_previous_month),
            onClick = onPrevious,
            size = 40.dp,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = ExpenseTheme.colors.textPrimary,
        )
        CircleIconButton(
            icon = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = stringResource(R.string.budget_next_month),
            onClick = onNext,
            size = 40.dp,
        )
    }
}

@Composable
private fun PlanCard(planned: Long, spent: Long, left: Long, percent: Int, status: BudgetStatus) {
    val onPrimary = ExpenseTheme.colors.onPrimary
    HeroCard {
        Text(
            text = stringResource(R.string.budget_planned),
            style = MaterialTheme.typography.bodyMedium,
            color = onPrimary.copy(alpha = 0.78f),
        )
        AmountText(
            minor = planned,
            currency = Rwf,
            style = ExpenseTheme.textStyles.amountHero,
            color = onPrimary,
            codeColor = onPrimary.copy(alpha = 0.8f),
        )
        Spacer(Modifier.height(16.dp))
        BudgetBar(fraction = percent / 100f, status = status, onPrimary = true)
        Spacer(Modifier.height(10.dp))
        Row {
            Text(
                text = stringResource(R.string.home_spent_label, MoneyFormatter.format(spent, Rwf)),
                style = MaterialTheme.typography.bodySmall,
                color = onPrimary.copy(alpha = 0.85f),
                modifier = Modifier.weight(1f),
            )
            Text(
                text = if (left >= 0) {
                    stringResource(R.string.budget_left_text, MoneyFormatter.format(left, Rwf))
                } else {
                    stringResource(R.string.budget_over_by, MoneyFormatter.format(-left, Rwf))
                },
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = onPrimary,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UnplannedSheet(categories: List<Category>, onPick: (Category) -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = ExpenseTheme.colors.surface) {
        Text(
            text = stringResource(R.string.budget_add_category),
            style = MaterialTheme.typography.titleLarge,
            color = ExpenseTheme.colors.textPrimary,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp),
        )
        Column(modifier = Modifier.padding(bottom = 24.dp)) {
            categories.forEach { category ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPick(category) }
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconCircle(icon = CategoryIcons.get(category.iconKey), size = 40.dp, iconSize = 20.dp)
                    Spacer(Modifier.size(14.dp))
                    Text(
                        text = category.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = ExpenseTheme.colors.textPrimary,
                    )
                }
            }
        }
    }
}

/**
 * Asks for an RWF amount. With [onRemove] the dialog also offers to take the category out of the
 * plan. [allowZero] lets the expected income be cleared.
 */
@Composable
private fun AmountDialog(
    title: String,
    initial: Long,
    allowZero: Boolean,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit,
    onRemove: (() -> Unit)? = null,
) {
    val initialText = if (initial > 0) MoneyFormatter.toInput(initial, Rwf) else ""
    // The current amount starts selected, so typing replaces it instead of adding to it.
    var field by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(initialText, TextRange(0, initialText.length)))
    }
    val text = field.text
    var error by rememberSaveable { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                OutlinedTextField(
                    value = field,
                    onValueChange = { value ->
                        field = value.copy(text = value.text.filter { it.isDigit() })
                        error = false
                    },
                    singleLine = true,
                    isError = error,
                    suffix = { Text(Rwf.code) },
                    placeholder = { Text("0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().focusRequester(focus),
                )
                if (error) {
                    Text(
                        text = stringResource(R.string.error_amount),
                        style = MaterialTheme.typography.bodySmall,
                        color = ExpenseTheme.colors.danger,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val minor = if (text.isBlank() && allowZero) 0L else MoneyParser.parsePositive(text, Rwf)
                if (minor == null) {
                    error = true
                } else {
                    onConfirm(minor)
                    onDismiss()
                }
            }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            Row {
                if (onRemove != null) {
                    TextButton(onClick = {
                        onRemove()
                        onDismiss()
                    }) { Text(stringResource(R.string.action_remove), color = ExpenseTheme.colors.danger) }
                }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
}
