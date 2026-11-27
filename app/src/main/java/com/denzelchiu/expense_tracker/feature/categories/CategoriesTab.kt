package com.denzelchiu.expense_tracker.feature.categories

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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.denzelchiu.expense_tracker.R
import com.denzelchiu.expense_tracker.domain.model.CategoryType
import com.denzelchiu.expense_tracker.ui.components.AddActionRow
import com.denzelchiu.expense_tracker.ui.components.CategoryIconSquare
import com.denzelchiu.expense_tracker.ui.components.FormCard
import com.denzelchiu.expense_tracker.ui.components.FormDivider
import com.denzelchiu.expense_tracker.ui.components.PlaceholderCard
import com.denzelchiu.expense_tracker.ui.components.SegmentedControl
import com.denzelchiu.expense_tracker.ui.theme.ExpenseTheme

/** The Categories tab: expense and income categories, each with its subcategory count. */
@Composable
fun CategoriesTab(
    onOpenCategory: (Long) -> Unit,
    onAddCategory: (CategoryType) -> Unit,
    viewModel: CategoriesViewModel = hiltViewModel(),
) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    var typeIndex by rememberSaveable { mutableIntStateOf(0) }
    val type = CategoryType.entries[typeIndex]

    SegmentedControl(
        options = listOf(stringResource(R.string.tab_expense), stringResource(R.string.tab_income)),
        selectedIndex = typeIndex,
        onSelect = { typeIndex = it },
    )

    val ofType = categories.filter { it.type == type }
    val childrenOf = ofType.filter { it.isSubcategory && !it.archived }.groupBy { it.parentId }
    val active = ofType.filter { !it.isSubcategory && !it.archived }
    val archived = ofType.filter { it.archived && !it.isSubcategory }

    if (active.isEmpty() && archived.isEmpty()) {
        PlaceholderCard(
            icon = Icons.Outlined.Add,
            title = stringResource(R.string.categories_empty),
            body = stringResource(R.string.action_add_category),
        )
    }
    FormCard {
        active.forEach { category ->
            val count = childrenOf[category.id].orEmpty().size
            CategoryRow(
                title = category.name,
                subtitle = if (count == 0) {
                    stringResource(R.string.no_subcategories)
                } else {
                    pluralStringResource(R.plurals.subcategory_count, count, count)
                },
                iconKey = category,
                onClick = { onOpenCategory(category.id) },
            )
            FormDivider()
        }
        AddActionRow(text = stringResource(R.string.action_add_category), onClick = { onAddCategory(type) })
    }

    if (archived.isNotEmpty()) {
        Text(
            text = stringResource(R.string.category_archived),
            style = MaterialTheme.typography.labelMedium,
            color = ExpenseTheme.colors.textSecondary,
            modifier = Modifier.padding(start = 4.dp, top = 8.dp),
        )
        FormCard {
            archived.forEachIndexed { index, category ->
                if (index > 0) FormDivider()
                CategoryRow(
                    title = category.name,
                    subtitle = null,
                    iconKey = category,
                    onClick = { onOpenCategory(category.id) },
                )
            }
        }
    }
}

@Composable
private fun CategoryRow(
    title: String,
    subtitle: String?,
    iconKey: com.denzelchiu.expense_tracker.domain.model.Category,
    onClick: () -> Unit,
) {
    val colors = ExpenseTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryIconSquare(iconKey, size = 44.dp)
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
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.textMuted,
            modifier = Modifier.size(20.dp),
        )
    }
}
