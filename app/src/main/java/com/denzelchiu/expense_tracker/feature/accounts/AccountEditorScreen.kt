package com.denzelchiu.expense_tracker.feature.accounts

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.denzelchiu.expense_tracker.R
import com.denzelchiu.expense_tracker.core.money.AppCurrency
import com.denzelchiu.expense_tracker.domain.model.AccountType
import com.denzelchiu.expense_tracker.ui.components.DetailScreen
import com.denzelchiu.expense_tracker.ui.components.ErrorText
import com.denzelchiu.expense_tracker.ui.components.FieldLabel
import com.denzelchiu.expense_tracker.ui.components.FormCard
import com.denzelchiu.expense_tracker.ui.components.FormTextRow
import com.denzelchiu.expense_tracker.ui.components.PrimaryButton
import com.denzelchiu.expense_tracker.ui.components.SecondaryButton
import com.denzelchiu.expense_tracker.ui.components.SegmentedControl
import com.denzelchiu.expense_tracker.ui.components.label
import com.denzelchiu.expense_tracker.ui.theme.ExpenseTheme

@Composable
fun AccountEditorScreen(
    onClose: () -> Unit,
    viewModel: AccountEditorViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(state.done) { if (state.done) onClose() }

    val types = AccountType.entries
    val currencies = AppCurrency.entries

    DetailScreen(
        navigationIcon = Icons.Outlined.Close,
        navigationDescription = stringResource(R.string.action_close),
        onNavigate = onClose,
        titleRegular = stringResource(if (state.isEditing) R.string.heading_edit else R.string.heading_new),
        titleBold = stringResource(R.string.heading_account),
        bottomBar = {
            PrimaryButton(
                text = stringResource(R.string.action_save_account),
                onClick = viewModel::save,
                enabled = !state.loading,
            )
        },
    ) {
        FormCard {
            FormTextRow(
                icon = Icons.Outlined.DriveFileRenameOutline,
                label = stringResource(R.string.field_name),
                value = state.name,
                onValueChange = viewModel::setName,
                placeholder = stringResource(R.string.field_name_placeholder),
                isError = state.nameError,
            )
        }
        if (state.nameError) ErrorText(stringResource(R.string.error_name_required))

        FieldLabel(stringResource(R.string.field_type))
        SegmentedControl(
            options = types.map { it.label() },
            selectedIndex = types.indexOf(state.type),
            onSelect = { viewModel.setType(types[it]) },
        )

        FieldLabel(stringResource(R.string.field_currency))
        SegmentedControl(
            options = currencies.map { it.code },
            selectedIndex = currencies.indexOf(state.currency),
            onSelect = { viewModel.setCurrency(currencies[it]) },
            enabled = !state.currencyLocked,
        )
        if (state.currencyLocked) {
            Text(
                text = stringResource(R.string.currency_locked),
                style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                color = ExpenseTheme.colors.textSecondary,
            )
        }

        FormCard {
            FormTextRow(
                icon = Icons.Outlined.Savings,
                label = stringResource(R.string.field_opening_balance),
                value = state.openingBalance,
                onValueChange = viewModel::setOpeningBalance,
                placeholder = "0",
                keyboardType = KeyboardType.Decimal,
                isError = state.openingError,
                suffix = state.currency.code,
            )
        }
        if (state.openingError) {
            ErrorText(stringResource(R.string.error_amount_invalid))
        } else {
            FieldLabel(stringResource(R.string.opening_balance_hint))
        }

        if (state.canDelete) {
            SecondaryButton(
                text = stringResource(R.string.action_delete_account),
                onClick = { confirmDelete = true },
                danger = true,
            )
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.delete_account_title)) },
            text = { Text(stringResource(R.string.delete_account_body)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    viewModel.delete()
                }) { Text(stringResource(R.string.action_delete), color = ExpenseTheme.colors.danger) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}
