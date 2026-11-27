package com.denzelchiu.expense_tracker.feature.transaction

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.denzelchiu.expense_tracker.R
import com.denzelchiu.expense_tracker.core.money.AppCurrency
import com.denzelchiu.expense_tracker.core.money.ExchangeRate
import com.denzelchiu.expense_tracker.core.money.MoneyFormatter
import com.denzelchiu.expense_tracker.domain.model.CategoryType
import com.denzelchiu.expense_tracker.domain.model.Transaction
import com.denzelchiu.expense_tracker.domain.model.TxType
import com.denzelchiu.expense_tracker.ui.components.AmountText
import com.denzelchiu.expense_tracker.ui.components.CategoryIcons
import com.denzelchiu.expense_tracker.ui.components.CategoryPickerSheet
import com.denzelchiu.expense_tracker.ui.components.CircleIconButton
import com.denzelchiu.expense_tracker.ui.components.DetailRow
import com.denzelchiu.expense_tracker.ui.components.DetailScreen
import com.denzelchiu.expense_tracker.ui.components.ExpenseCard
import com.denzelchiu.expense_tracker.ui.components.IconCircle
import com.denzelchiu.expense_tracker.ui.components.categoryPath
import com.denzelchiu.expense_tracker.ui.components.entryIcon
import com.denzelchiu.expense_tracker.ui.components.entryTitle
import com.denzelchiu.expense_tracker.ui.components.entryTypeLabel
import com.denzelchiu.expense_tracker.ui.format.fullDateTimeText
import com.denzelchiu.expense_tracker.ui.theme.ExpenseTheme

@Composable
fun TransactionDetailScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    viewModel: TransactionDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var menuOpen by remember { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var pickCategory by rememberSaveable { mutableStateOf(false) }
    val tx = state.transaction

    DetailScreen(
        navigationIcon = Icons.AutoMirrored.Outlined.ArrowBack,
        navigationDescription = stringResource(R.string.action_back),
        onNavigate = onBack,
        titleRegular = stringResource(R.string.heading_transaction),
        titleBold = stringResource(R.string.heading_details),
        actions = {
            if (tx != null) {
                Box {
                    CircleIconButton(
                        icon = Icons.Outlined.MoreHoriz,
                        contentDescription = stringResource(R.string.action_more),
                        onClick = { menuOpen = true },
                    )
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.action_edit)) },
                            onClick = {
                                menuOpen = false
                                onEdit(tx.id)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.action_delete), color = ExpenseTheme.colors.danger) },
                            onClick = {
                                menuOpen = false
                                confirmDelete = true
                            },
                        )
                    }
                }
            }
        },
    ) {
        when {
            tx == null -> Unit
            tx.type.isTransferLeg -> TransferContent(state)
            else -> EntryContent(tx, state, onCategoryClick = { pickCategory = true })
        }
    }

    if (pickCategory && tx != null) {
        CategoryPickerSheet(
            categories = state.categories,
            type = if (tx.type == TxType.INCOME) CategoryType.INCOME else CategoryType.EXPENSE,
            selectedId = tx.categoryId,
            onSelect = {
                viewModel.setCategory(it)
                pickCategory = false
            },
            onDismiss = { pickCategory = false },
        )
    }

    if (confirmDelete && tx != null) {
        val body = when {
            tx.type.isTransferLeg -> R.string.delete_body_transfer
            tx.isFee -> R.string.delete_body_fee
            else -> R.string.delete_body_entry
        }
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.delete_title)) },
            text = { Text(stringResource(body)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    viewModel.delete(onDone = onBack)
                }) { Text(stringResource(R.string.action_delete), color = ExpenseTheme.colors.danger) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}

@Composable
private fun EntryContent(tx: Transaction, state: TransactionDetailUiState, onCategoryClick: () -> Unit) {
    val colors = ExpenseTheme.colors
    val isIncome = tx.type == TxType.INCOME
    val account = state.labels[tx.accountId].orEmpty()
    Summary(
        icon = entryIcon(tx),
        neutral = false,
        title = entryTitle(tx),
        subtitle = stringResource(R.string.detail_subtitle, entryTypeLabel(tx), account),
        amount = tx.signedAmount,
        currency = tx.currency,
        showPlus = isIncome,
        amountColor = if (isIncome) colors.income else colors.textPrimary,
    )
    val byId = state.categories.associateBy { it.id }
    val category = tx.categoryId?.let { byId[it] }
    CategoryCard(
        name = category?.let { categoryPath(it, byId) },
        icon = category?.let { CategoryIcons.get(it.iconKey) } ?: Icons.Outlined.Sell,
        onClick = onCategoryClick,
    )
    DetailsCard {
        DetailRow(stringResource(R.string.label_account), account)
        Divider()
        DetailRow(stringResource(R.string.label_date), tx.occurredAt.fullDateTimeText())
        val out = state.outLeg
        val inLeg = state.inLeg
        if (tx.isFee && out != null && inLeg != null) {
            Divider()
            DetailRow(
                stringResource(R.string.label_part_of_transfer),
                stringResource(R.string.transfer_title, state.labels[out.accountId].orEmpty(), state.labels[inLeg.accountId].orEmpty()),
            )
        }
        NoteRow(tx.note)
    }
}

@Composable
private fun TransferContent(state: TransactionDetailUiState) {
    val colors = ExpenseTheme.colors
    val out = state.outLeg ?: return
    val inLeg = state.inLeg
    val from = state.labels[out.accountId].orEmpty()
    val to = inLeg?.let { state.labels[it.accountId] }.orEmpty()
    Summary(
        icon = Icons.Outlined.SwapHoriz,
        neutral = true,
        title = stringResource(R.string.transfer_title, from, to),
        subtitle = stringResource(R.string.transfer_subtitle),
        amount = out.amount,
        currency = out.currency,
        showPlus = false,
        amountColor = colors.textPrimary,
    )
    DetailsCard {
        DetailRow(stringResource(R.string.label_from), from)
        Divider()
        DetailRow(stringResource(R.string.label_to), to)
        Divider()
        DetailRow(stringResource(R.string.label_sent), MoneyFormatter.format(out.amount, out.currency, withCode = true))
        if (inLeg != null && inLeg.currency != out.currency) {
            Divider()
            DetailRow(stringResource(R.string.label_received), MoneyFormatter.format(inLeg.amount, inLeg.currency, withCode = true))
            ExchangeRate.describe(out.amount, out.currency, inLeg.amount, inLeg.currency)?.let {
                Divider()
                DetailRow(stringResource(R.string.label_rate), it)
            }
        }
        state.fee?.let { fee ->
            Divider()
            DetailRow(stringResource(R.string.label_fee), MoneyFormatter.format(fee.amount, fee.currency, withCode = true))
        }
        Divider()
        DetailRow(stringResource(R.string.label_date), out.occurredAt.fullDateTimeText())
        NoteRow(out.note)
    }
}

@Composable
private fun Summary(
    icon: ImageVector,
    neutral: Boolean,
    title: String,
    subtitle: String,
    amount: Long,
    currency: AppCurrency,
    showPlus: Boolean,
    amountColor: androidx.compose.ui.graphics.Color,
) {
    val colors = ExpenseTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        IconCircle(icon = icon, neutral = neutral, size = 64.dp, iconSize = 30.dp)
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(12.dp))
        AmountText(
            minor = amount,
            currency = currency,
            showPlus = showPlus,
            color = amountColor,
            style = ExpenseTheme.textStyles.amountHero.copy(fontSize = 34.sp),
        )
    }
}

@Composable
private fun CategoryCard(name: String?, icon: ImageVector, onClick: () -> Unit) {
    ExpenseCard(modifier = Modifier.clip(MaterialTheme.shapes.medium).clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconCircle(icon = icon, size = 40.dp, iconSize = 20.dp)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.label_category),
                    style = MaterialTheme.typography.bodySmall,
                    color = ExpenseTheme.colors.textSecondary,
                )
                Text(
                    text = name ?: stringResource(R.string.uncategorized),
                    style = MaterialTheme.typography.titleSmall,
                    color = if (name == null) ExpenseTheme.colors.textMuted else ExpenseTheme.colors.textPrimary,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = ExpenseTheme.colors.textMuted,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun DetailsCard(content: @Composable () -> Unit) {
    ExpenseCard { content() }
}

@Composable
private fun NoteRow(note: String?) {
    if (note.isNullOrBlank()) return
    Divider()
    DetailRow(stringResource(R.string.label_note), note)
}

@Composable
private fun Divider() {
    HorizontalDivider(thickness = 1.dp, color = ExpenseTheme.colors.divider)
}
