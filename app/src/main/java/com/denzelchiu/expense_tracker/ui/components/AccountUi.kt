package com.denzelchiu.expense_tracker.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.denzelchiu.expense_tracker.R
import com.denzelchiu.expense_tracker.domain.model.AccountType
import com.denzelchiu.expense_tracker.domain.model.AccountWithBalance
import com.denzelchiu.expense_tracker.ui.theme.ExpenseTheme

val AccountType.icon: ImageVector
    get() = when (this) {
        AccountType.MOBILE_MONEY -> Icons.Outlined.AccountBalanceWallet
        AccountType.BANK -> Icons.Outlined.AccountBalance
        AccountType.CASH -> Icons.Outlined.Payments
    }

@Composable
fun AccountType.label(): String = stringResource(
    when (this) {
        AccountType.MOBILE_MONEY -> R.string.account_type_mobile_money
        AccountType.BANK -> R.string.account_type_bank
        AccountType.CASH -> R.string.account_type_cash
    },
)

/** Account row used in the Accounts list and the account picker. */
@Composable
fun AccountRow(
    item: AccountWithBalance,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    showChevron: Boolean = true,
) {
    val colors = ExpenseTheme.colors
    val account = item.account
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconSquare(icon = account.type.icon, size = 44.dp, iconSize = 22.dp, corner = 14.dp)
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.account_subtitle, account.currency.code, account.type.label()),
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
        }
        AmountText(minor = item.balance, currency = account.currency, showCode = false)
        when {
            selected -> Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.padding(start = 8.dp).size(20.dp),
            )
            showChevron -> Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.padding(start = 4.dp).size(20.dp),
            )
        }
    }
}

/** Bottom sheet for choosing an account. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountPickerSheet(
    title: String,
    accounts: List<AccountWithBalance>,
    labels: Map<Long, String>,
    selectedId: Long?,
    onSelect: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ExpenseTheme.colors.surface,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = ExpenseTheme.colors.textPrimary,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp),
        )
        accounts.forEachIndexed { index, item ->
            if (index > 0) FormDivider()
            AccountRow(
                item = item,
                label = labels[item.account.id] ?: item.account.name,
                selected = item.account.id == selectedId,
                showChevron = false,
                onClick = { onSelect(item.account.id) },
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }
        Spacer(Modifier.size(24.dp))
    }
}
