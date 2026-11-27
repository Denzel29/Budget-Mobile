package com.denzelchiu.expense_tracker.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.denzelchiu.expense_tracker.R
import com.denzelchiu.expense_tracker.core.money.MoneyFormatter
import com.denzelchiu.expense_tracker.domain.ActivityItem
import com.denzelchiu.expense_tracker.domain.DayGroup
import com.denzelchiu.expense_tracker.domain.model.Transaction
import com.denzelchiu.expense_tracker.domain.model.TxType
import com.denzelchiu.expense_tracker.ui.format.dayLabel
import com.denzelchiu.expense_tracker.ui.format.timeText
import com.denzelchiu.expense_tracker.ui.theme.ExpenseTheme
import java.time.LocalDate

/** Adds day headers and rows for [groups] to a LazyColumn. [onOpen] receives a transaction ID. */
fun LazyListScope.activityDays(
    groups: List<DayGroup>,
    labels: Map<Long, String>,
    today: LocalDate,
    onOpen: (Long) -> Unit,
) {
    groups.forEach { group ->
        item(key = "day-${group.date}") { DayHeader(group, today) }
        items(group.items, key = { it.key }) { item ->
            ActivityRow(item = item, labels = labels, onClick = { onOpen(primaryId(item)) })
        }
    }
}

private fun primaryId(item: ActivityItem): Long = when (item) {
    is ActivityItem.Entry -> item.tx.id
    is ActivityItem.Transfer -> item.primary.id
}

@Composable
private fun DayHeader(group: DayGroup, today: LocalDate) {
    val colors = ExpenseTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, top = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = dayLabel(group.date, today),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f),
        )
        if (group.totals.isNotEmpty()) {
            Text(
                text = buildAnnotatedString {
                    group.totals.entries.forEachIndexed { index, (currency, total) ->
                        if (index > 0) append(" · ")
                        val text = MoneyFormatter.format(total, currency, showPlus = true, withCode = true)
                        if (total > 0) {
                            withStyle(SpanStyle(color = colors.income)) { append(text) }
                        } else {
                            append(text)
                        }
                    }
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
        }
    }
}

@Composable
fun ActivityRow(
    item: ActivityItem,
    labels: Map<Long, String>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (item) {
        is ActivityItem.Entry -> EntryRow(item.tx, labels, onClick, modifier)
        is ActivityItem.Transfer -> TransferRow(item, labels, onClick, modifier)
    }
}

@Composable
private fun EntryRow(tx: Transaction, labels: Map<Long, String>, onClick: () -> Unit, modifier: Modifier) {
    val colors = ExpenseTheme.colors
    val isIncome = tx.type == TxType.INCOME
    RowLayout(
        icon = entryIcon(tx),
        neutral = false,
        title = entryTitle(tx),
        subtitle = "${entryTypeLabel(tx)} · ${tx.occurredAt.timeText()}",
        trailingSubtitle = labels[tx.accountId].orEmpty(),
        onClick = onClick,
        modifier = modifier,
    ) {
        AmountText(
            minor = tx.signedAmount,
            currency = tx.currency,
            showPlus = isIncome,
            color = if (isIncome) colors.income else colors.textPrimary,
        )
    }
}

@Composable
private fun TransferRow(item: ActivityItem.Transfer, labels: Map<Long, String>, onClick: () -> Unit, modifier: Modifier) {
    val colors = ExpenseTheme.colors
    val out = item.outLeg
    val inLeg = item.inLeg
    val title = when {
        out != null && inLeg != null -> stringResource(
            R.string.transfer_title,
            labels[out.accountId].orEmpty(),
            labels[inLeg.accountId].orEmpty(),
        )
        out != null -> stringResource(R.string.transfer_to, out.counterparty.orEmpty())
        else -> stringResource(R.string.transfer_from, inLeg?.counterparty.orEmpty())
    }
    // With both legs, show the amount that left. With one leg (an account's own list), show its effect.
    val amount = if (out != null && inLeg != null) out.amount else item.primary.signedAmount
    RowLayout(
        icon = Icons.Outlined.SwapHoriz,
        neutral = true,
        title = title,
        subtitle = "${stringResource(R.string.type_transfer)} · ${item.primary.occurredAt.timeText()}",
        trailingSubtitle = stringResource(R.string.not_counted),
        onClick = onClick,
        modifier = modifier,
    ) {
        AmountText(
            minor = amount,
            currency = item.primary.currency,
            showPlus = amount > 0 && (out == null || inLeg == null),
            color = colors.textSecondary,
        )
    }
}

@Composable
private fun RowLayout(
    icon: ImageVector,
    neutral: Boolean,
    title: String,
    subtitle: String,
    trailingSubtitle: String,
    onClick: () -> Unit,
    modifier: Modifier,
    amount: @Composable () -> Unit,
) {
    val colors = ExpenseTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconCircle(icon = icon, neutral = neutral)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                maxLines = 1,
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            amount()
            Text(
                text = trailingSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
            )
        }
    }
}

fun entryIcon(tx: Transaction): ImageVector = when {
    tx.isFee -> Icons.AutoMirrored.Outlined.ReceiptLong
    tx.type == TxType.INCOME -> Icons.Outlined.Payments
    else -> Icons.Outlined.Storefront
}

@Composable
fun entryTitle(tx: Transaction): String = tx.counterparty?.takeIf { it.isNotBlank() } ?: when {
    tx.isFee -> stringResource(R.string.transfer_fee_title)
    tx.type == TxType.INCOME -> stringResource(R.string.type_income)
    else -> stringResource(R.string.type_expense)
}

@Composable
fun entryTypeLabel(tx: Transaction): String = when {
    tx.isFee -> stringResource(R.string.type_fee)
    tx.type == TxType.INCOME -> stringResource(R.string.type_income)
    tx.type.isTransferLeg -> stringResource(R.string.type_transfer)
    else -> stringResource(R.string.type_expense)
}
