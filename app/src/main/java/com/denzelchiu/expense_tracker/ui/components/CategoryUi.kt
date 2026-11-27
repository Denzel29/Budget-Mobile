package com.denzelchiu.expense_tracker.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.denzelchiu.expense_tracker.R
import com.denzelchiu.expense_tracker.core.money.AppCurrency
import com.denzelchiu.expense_tracker.core.money.MoneyFormatter
import com.denzelchiu.expense_tracker.domain.BudgetLine
import com.denzelchiu.expense_tracker.domain.BudgetStatus
import com.denzelchiu.expense_tracker.domain.model.Category
import com.denzelchiu.expense_tracker.domain.model.CategoryType
import com.denzelchiu.expense_tracker.ui.theme.ExpenseTheme
import com.denzelchiu.expense_tracker.ui.theme.PillShape

/** "Food & Dining" for a top-level category, "Food & Dining · Groceries" for a subcategory. */
fun categoryPath(category: Category, byId: Map<Long, Category>): String {
    val parent = category.parentId?.let { byId[it] } ?: return category.name
    return "${parent.name} · ${category.name}"
}

/** Colors for a budget status: blue when fine, amber near the limit, red when over. */
@Composable
fun BudgetStatus.barColor(): Color = when (this) {
    BudgetStatus.OK -> ExpenseTheme.colors.primary
    BudgetStatus.WARNING -> ExpenseTheme.colors.warning
    BudgetStatus.OVER -> ExpenseTheme.colors.danger
}

@Composable
fun BudgetStatus.textColor(): Color = when (this) {
    BudgetStatus.OK -> ExpenseTheme.colors.textPrimary
    BudgetStatus.WARNING -> ExpenseTheme.colors.warningText
    BudgetStatus.OVER -> ExpenseTheme.colors.danger
}

/** Thin progress bar. [fraction] is capped at 1 so an overspent bar is simply full. */
@Composable
fun BudgetBar(
    fraction: Float,
    status: BudgetStatus,
    modifier: Modifier = Modifier,
    onPrimary: Boolean = false,
) {
    val colors = ExpenseTheme.colors
    val track = if (onPrimary) colors.onPrimary.copy(alpha = 0.22f) else colors.progressTrack
    val fill = if (onPrimary) colors.onPrimary else status.barColor()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(5.dp)
            .clip(PillShape)
            .background(track),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .height(5.dp)
                .clip(PillShape)
                .background(fill),
        )
    }
}

@Composable
fun BudgetStatusChip(status: BudgetStatus, percent: Int) {
    val colors = ExpenseTheme.colors
    when (status) {
        BudgetStatus.OK -> Text(
            text = "$percent%",
            style = MaterialTheme.typography.labelMedium,
            color = colors.textPrimary,
        )
        BudgetStatus.WARNING -> Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(colors.warning))
            Spacer(Modifier.width(6.dp))
            Text(text = "$percent%", style = MaterialTheme.typography.labelMedium, color = colors.warningText)
        }
        BudgetStatus.OVER -> Text(
            text = stringResource(R.string.budget_over),
            style = MaterialTheme.typography.labelSmall,
            color = colors.danger,
            modifier = Modifier
                .clip(PillShape)
                .background(colors.dangerBackground)
                .padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

/** A category's icon in the pale rounded square used across the app. */
@Composable
fun CategoryIconSquare(category: Category?, size: androidx.compose.ui.unit.Dp = 44.dp) {
    IconSquare(
        icon = category?.let { CategoryIcons.get(it.iconKey) } ?: Icons.Outlined.Sell,
        size = size,
        iconSize = size * 0.5f,
        corner = size * 0.32f,
    )
}

/**
 * Bottom sheet for choosing a category. Top-level categories first; one with subcategories opens a
 * second step that offers "Just <category>" or one of its subcategories. [onSelect] receives null
 * when the user picks "No category".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryPickerSheet(
    categories: List<Category>,
    type: CategoryType,
    selectedId: Long?,
    onSelect: (Long?) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = ExpenseTheme.colors
    val visible = categories.filter { it.type == type && !it.archived }
    val topLevel = visible.filter { !it.isSubcategory }
    val childrenOf = visible.filter { it.isSubcategory }.groupBy { it.parentId }
    val selected = categories.firstOrNull { it.id == selectedId }
    var parentId by remember { mutableStateOf<Long?>(null) }
    val parent = topLevel.firstOrNull { it.id == parentId }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = colors.surface) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            if (parent == null) {
                SheetTitle(stringResource(R.string.picker_category))
                PickerRow(
                    icon = Icons.Outlined.Sell,
                    title = stringResource(R.string.no_category),
                    selected = selectedId == null,
                    chevron = false,
                    onClick = { onSelect(null) },
                )
                topLevel.forEach { category ->
                    val hasChildren = childrenOf[category.id].orEmpty().isNotEmpty()
                    val inside = selected != null && (selected.id == category.id || selected.parentId == category.id)
                    PickerRow(
                        icon = CategoryIcons.get(category.iconKey),
                        title = category.name,
                        subtitle = if (hasChildren) {
                            pluralStringResource(R.plurals.subcategory_count, childrenOf[category.id].orEmpty().size, childrenOf[category.id].orEmpty().size)
                        } else {
                            null
                        },
                        selected = inside && !hasChildren,
                        chevron = hasChildren,
                        onClick = { if (hasChildren) parentId = category.id else onSelect(category.id) },
                    )
                }
            } else {
                Row(
                    modifier = Modifier.padding(start = 12.dp, end = 24.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircleIconButton(
                        icon = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        onClick = { parentId = null },
                        size = 40.dp,
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = parent.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary,
                    )
                }
                PickerRow(
                    icon = CategoryIcons.get(parent.iconKey),
                    title = stringResource(R.string.just_category, parent.name),
                    selected = selectedId == parent.id,
                    chevron = false,
                    onClick = { onSelect(parent.id) },
                )
                childrenOf[parent.id].orEmpty().forEach { child ->
                    PickerRow(
                        icon = CategoryIcons.get(child.iconKey),
                        title = child.name,
                        selected = selectedId == child.id,
                        chevron = false,
                        onClick = { onSelect(child.id) },
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SheetTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        color = ExpenseTheme.colors.textPrimary,
        modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp),
    )
}

@Composable
private fun PickerRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    selected: Boolean,
    chevron: Boolean,
    onClick: () -> Unit,
    subtitle: String? = null,
) {
    val colors = ExpenseTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconSquare(icon = icon, size = 40.dp, iconSize = 20.dp, corner = 13.dp)
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            }
        }
        when {
            selected -> Icon(Icons.Outlined.Check, contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
            chevron -> Icon(
                Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/** A planned category: icon, name, "spent of planned", status and a progress bar. */
@Composable
fun BudgetLineRow(line: BudgetLine, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = ExpenseTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconCircle(icon = CategoryIcons.get(line.category.iconKey))
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = line.category.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(
                        R.string.budget_of,
                        MoneyFormatter.format(line.spent, AppCurrency.RWF),
                        MoneyFormatter.format(line.planned, AppCurrency.RWF),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (line.status == BudgetStatus.OK) colors.textSecondary else line.status.textColor(),
                )
            }
            BudgetStatusChip(status = line.status, percent = line.percent)
        }
        Spacer(Modifier.height(10.dp))
        BudgetBar(fraction = line.percent / 100f, status = line.status)
    }
}
