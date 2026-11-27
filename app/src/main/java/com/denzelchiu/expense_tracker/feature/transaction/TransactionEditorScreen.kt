package com.denzelchiu.expense_tracker.feature.transaction

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.denzelchiu.expense_tracker.R
import com.denzelchiu.expense_tracker.core.money.ExchangeRate
import com.denzelchiu.expense_tracker.core.money.MoneyParser
import com.denzelchiu.expense_tracker.ui.components.AccountPickerSheet
import com.denzelchiu.expense_tracker.ui.components.CategoryIcons
import com.denzelchiu.expense_tracker.ui.components.CategoryPickerSheet
import com.denzelchiu.expense_tracker.ui.components.CurrencyTag
import com.denzelchiu.expense_tracker.ui.components.DetailScreen
import com.denzelchiu.expense_tracker.ui.components.ErrorText
import com.denzelchiu.expense_tracker.ui.components.FieldLabel
import com.denzelchiu.expense_tracker.ui.components.FormCard
import com.denzelchiu.expense_tracker.ui.components.FormDivider
import com.denzelchiu.expense_tracker.ui.components.FormRow
import com.denzelchiu.expense_tracker.ui.components.FormTextRow
import com.denzelchiu.expense_tracker.ui.components.PrimaryButton
import com.denzelchiu.expense_tracker.ui.components.categoryPath
import com.denzelchiu.expense_tracker.ui.components.SegmentedControl
import com.denzelchiu.expense_tracker.ui.format.dateFieldLabel
import com.denzelchiu.expense_tracker.ui.format.text
import com.denzelchiu.expense_tracker.ui.theme.ExpenseTheme
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

private enum class Picker { FROM, TO }

@Composable
fun TransactionEditorScreen(
    onClose: () -> Unit,
    viewModel: TransactionEditorViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var picker by rememberSaveable { mutableStateOf<Picker?>(null) }
    var showDate by rememberSaveable { mutableStateOf(false) }
    var showCategory by rememberSaveable { mutableStateOf(false) }
    var showTime by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(state.saved) { if (state.saved) onClose() }

    val kinds = EntryKind.entries
    val saveLabel = when {
        state.isEditing -> R.string.action_save_changes
        state.kind == EntryKind.INCOME -> R.string.action_save_income
        state.kind == EntryKind.TRANSFER -> R.string.action_save_transfer
        else -> R.string.action_save_expense
    }

    DetailScreen(
        navigationIcon = Icons.Outlined.Close,
        navigationDescription = stringResource(R.string.action_close),
        onNavigate = onClose,
        titleRegular = stringResource(if (state.isEditing) R.string.heading_edit else R.string.heading_new),
        titleBold = stringResource(R.string.heading_transaction),
        bottomBar = {
            PrimaryButton(
                text = stringResource(saveLabel),
                onClick = viewModel::save,
                enabled = !state.loading && !state.saving,
            )
        },
    ) {
        SegmentedControl(
            options = listOf(
                stringResource(R.string.tab_expense),
                stringResource(R.string.tab_income),
                stringResource(R.string.tab_transfer),
            ),
            selectedIndex = kinds.indexOf(state.kind),
            onSelect = { viewModel.setKind(kinds[it]) },
            enabled = !state.isEditing,
        )

        AmountInput(
            label = stringResource(if (state.kind == EntryKind.TRANSFER) R.string.field_amount_sent else R.string.field_amount),
            value = state.amount,
            onValueChange = viewModel::setAmount,
            currencyCode = state.account?.currency?.code,
            error = if (EditorField.AMOUNT in state.errors) stringResource(R.string.error_amount) else null,
        )

        if (state.kind == EntryKind.TRANSFER) {
            TransferFields(state, viewModel, onPick = { picker = it }, onDate = { showDate = true }, onTime = { showTime = true })
        } else {
            EntryFields(state, viewModel, onPick = { picker = Picker.FROM }, onCategory = { showCategory = true }, onDate = { showDate = true }, onTime = { showTime = true })
        }
    }

    picker?.let { target ->
        AccountPickerSheet(
            title = stringResource(
                when (target) {
                    Picker.FROM -> if (state.kind == EntryKind.TRANSFER) R.string.picker_from else R.string.picker_account
                    Picker.TO -> R.string.picker_to
                },
            ),
            accounts = state.accounts,
            labels = state.labels,
            selectedId = if (target == Picker.FROM) state.accountId else state.toAccountId,
            onSelect = { id ->
                if (target == Picker.FROM) viewModel.setAccount(id) else viewModel.setToAccount(id)
                picker = null
            },
            onDismiss = { picker = null },
        )
    }
    if (showCategory) {
        CategoryPickerSheet(
            categories = state.categories,
            type = state.categoryType,
            selectedId = state.categoryId,
            onSelect = {
                viewModel.setCategory(it)
                showCategory = false
            },
            onDismiss = { showCategory = false },
        )
    }
    if (showDate) DateDialog(state.date, onConfirm = viewModel::setDate, onDismiss = { showDate = false })
    if (showTime) TimeDialog(state.time, onConfirm = viewModel::setTime, onDismiss = { showTime = false })
}

@Composable
private fun EntryFields(
    state: TransactionEditorUiState,
    viewModel: TransactionEditorViewModel,
    onPick: () -> Unit,
    onCategory: () -> Unit,
    onDate: () -> Unit,
    onTime: () -> Unit,
) {
    val isIncome = state.kind == EntryKind.INCOME
    FormCard {
        AccountField(
            label = stringResource(R.string.field_account),
            accountId = state.accountId,
            state = state,
            isError = EditorField.ACCOUNT in state.errors,
            onClick = onPick,
        )
        FormDivider()
        val byId = state.categories.associateBy { it.id }
        val categoryName = state.category?.let { categoryPath(it, byId) }
        FormRow(
            icon = state.category?.let { CategoryIcons.get(it.iconKey) } ?: Icons.Outlined.Sell,
            label = stringResource(R.string.label_category),
            value = categoryName ?: stringResource(R.string.uncategorized),
            valueIsPlaceholder = categoryName == null,
            onClick = onCategory,
        )
        FormDivider()
        FormTextRow(
            icon = Icons.Outlined.Storefront,
            label = stringResource(if (isIncome) R.string.field_received_from else R.string.field_paid_to),
            value = state.counterparty,
            onValueChange = viewModel::setCounterparty,
            placeholder = stringResource(R.string.placeholder_counterparty),
        )
        FormDivider()
        DateTimeRows(state, onDate, onTime)
        FormDivider()
        NoteField(state, viewModel)
    }
    if (!state.isEditing) FieldLabel(stringResource(R.string.hint_transfer))
}

@Composable
private fun TransferFields(
    state: TransactionEditorUiState,
    viewModel: TransactionEditorViewModel,
    onPick: (Picker) -> Unit,
    onDate: () -> Unit,
    onTime: () -> Unit,
) {
    val from = state.account
    val to = state.toAccount
    FormCard {
        AccountField(
            label = stringResource(R.string.field_from),
            accountId = state.accountId,
            state = state,
            isError = EditorField.ACCOUNT in state.errors || EditorField.SAME_ACCOUNT in state.errors,
            onClick = { onPick(Picker.FROM) },
        )
        FormDivider()
        AccountField(
            label = stringResource(R.string.field_to),
            accountId = state.toAccountId,
            state = state,
            isError = EditorField.TO_ACCOUNT in state.errors || EditorField.SAME_ACCOUNT in state.errors,
            onClick = { onPick(Picker.TO) },
            isDestination = true,
        )
        if (state.isCrossCurrency && to != null) {
            FormDivider()
            FormTextRow(
                icon = Icons.Outlined.CurrencyExchange,
                label = stringResource(R.string.field_received),
                value = state.received,
                onValueChange = viewModel::setReceived,
                placeholder = "0",
                keyboardType = KeyboardType.Decimal,
                isError = EditorField.RECEIVED in state.errors,
                suffix = to.currency.code,
            )
        }
        FormDivider()
        FormTextRow(
            icon = Icons.AutoMirrored.Outlined.ReceiptLong,
            label = stringResource(R.string.field_fee),
            value = state.fee,
            onValueChange = viewModel::setFee,
            placeholder = "0",
            keyboardType = KeyboardType.Decimal,
            isError = EditorField.FEE in state.errors,
            suffix = from?.currency?.code,
        )
        FormDivider()
        DateTimeRows(state, onDate, onTime)
        FormDivider()
        NoteField(state, viewModel)
    }
    when {
        EditorField.SAME_ACCOUNT in state.errors -> ErrorText(stringResource(R.string.error_same_account))
        EditorField.TO_ACCOUNT in state.errors -> ErrorText(stringResource(R.string.error_to_account))
        EditorField.RECEIVED in state.errors -> ErrorText(stringResource(R.string.error_received))
        EditorField.FEE in state.errors -> ErrorText(stringResource(R.string.error_fee))
    }
    if (from != null && to != null && state.isCrossCurrency) {
        val sent = MoneyParser.parsePositive(state.amount, from.currency)
        val received = MoneyParser.parsePositive(state.received, to.currency)
        val rate = if (sent != null && received != null) {
            ExchangeRate.describe(sent, from.currency, received, to.currency)
        } else {
            null
        }
        if (rate != null) FieldLabel(stringResource(R.string.rate_line, rate))
    }
    FieldLabel(stringResource(R.string.hint_fee))
}

@Composable
private fun AccountField(
    label: String,
    accountId: Long?,
    state: TransactionEditorUiState,
    isError: Boolean,
    onClick: () -> Unit,
    isDestination: Boolean = false,
) {
    val name = accountId?.let { state.labels[it] }
    FormRow(
        icon = if (isDestination) Icons.AutoMirrored.Outlined.ArrowForward else Icons.Outlined.AccountBalanceWallet,
        label = label,
        value = name ?: stringResource(R.string.choose_account),
        valueIsPlaceholder = name == null,
        isError = isError,
        onClick = onClick,
    )
}

@Composable
private fun DateTimeRows(state: TransactionEditorUiState, onDate: () -> Unit, onTime: () -> Unit) {
    FormRow(
        icon = Icons.Outlined.CalendarToday,
        label = stringResource(R.string.field_date),
        value = dateFieldLabel(state.date, state.today),
        onClick = onDate,
    )
    FormDivider()
    FormRow(
        icon = Icons.Outlined.Schedule,
        label = stringResource(R.string.field_time),
        value = state.time.text(),
        onClick = onTime,
    )
}

@Composable
private fun NoteField(state: TransactionEditorUiState, viewModel: TransactionEditorViewModel) {
    FormTextRow(
        icon = Icons.Outlined.EditNote,
        label = stringResource(R.string.field_note),
        value = state.note,
        onValueChange = viewModel::setNote,
        placeholder = stringResource(R.string.placeholder_optional),
        singleLine = false,
    )
}

@Composable
private fun AmountInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    currencyCode: String?,
    error: String?,
) {
    val colors = ExpenseTheme.colors
    val style = ExpenseTheme.textStyles.amountHero.copy(
        fontSize = 44.sp,
        lineHeight = 52.sp,
        textAlign = TextAlign.Center,
        color = colors.textPrimary,
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = style,
            singleLine = true,
            cursorBrush = SolidColor(colors.primary),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                    if (value.isEmpty()) Text(text = "0", style = style.copy(color = colors.textMuted))
                    inner()
                }
            },
        )
        if (currencyCode != null) CurrencyTag(code = currencyCode)
        if (error != null) {
            Spacer(Modifier.height(6.dp))
            Text(text = error, style = MaterialTheme.typography.bodySmall, color = colors.danger)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateDialog(date: LocalDate, onConfirm: (LocalDate) -> Unit, onDismiss: () -> Unit) {
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                pickerState.selectedDateMillis?.let { millis ->
                    onConfirm(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                }
                onDismiss()
            }) { Text(stringResource(R.string.action_ok)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    ) {
        DatePicker(state = pickerState)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeDialog(time: LocalTime, onConfirm: (LocalTime) -> Unit, onDismiss: () -> Unit) {
    val pickerState = rememberTimePickerState(initialHour = time.hour, initialMinute = time.minute, is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                onConfirm(LocalTime.of(pickerState.hour, pickerState.minute))
                onDismiss()
            }) { Text(stringResource(R.string.action_ok)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
        text = { TimePicker(state = pickerState) },
    )
}
