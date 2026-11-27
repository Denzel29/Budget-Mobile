package com.denzelchiu.expense_tracker.feature.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.denzelchiu.expense_tracker.R
import com.denzelchiu.expense_tracker.ui.components.AddActionRow
import com.denzelchiu.expense_tracker.ui.components.CategoryIconSquare
import com.denzelchiu.expense_tracker.ui.components.CategoryIcons
import com.denzelchiu.expense_tracker.ui.components.DetailScreen
import com.denzelchiu.expense_tracker.ui.components.ErrorText
import com.denzelchiu.expense_tracker.ui.components.FieldLabel
import com.denzelchiu.expense_tracker.ui.components.FormCard
import com.denzelchiu.expense_tracker.ui.components.FormDivider
import com.denzelchiu.expense_tracker.ui.components.FormTextRow
import com.denzelchiu.expense_tracker.ui.components.PrimaryButton
import com.denzelchiu.expense_tracker.ui.components.SecondaryButton
import com.denzelchiu.expense_tracker.ui.theme.ExpenseTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryEditorScreen(
    onClose: () -> Unit,
    onOpenCategory: (Long) -> Unit,
    onAddSubcategory: (parentId: Long) -> Unit,
    viewModel: CategoryEditorViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var confirmRemove by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(state.done) { if (state.done) onClose() }

    val isSub = state.parent != null
    DetailScreen(
        navigationIcon = Icons.Outlined.Close,
        navigationDescription = stringResource(R.string.action_close),
        onNavigate = onClose,
        titleRegular = stringResource(if (state.isEditing) R.string.heading_edit else R.string.heading_new),
        titleBold = stringResource(R.string.heading_category),
        bottomBar = {
            PrimaryButton(
                text = stringResource(R.string.action_save_category),
                onClick = viewModel::save,
                enabled = !state.loading,
            )
        },
    ) {
        state.parent?.let { parent ->
            Text(
                text = stringResource(R.string.category_in_parent, parent.name),
                style = MaterialTheme.typography.bodyMedium,
                color = ExpenseTheme.colors.textSecondary,
                modifier = Modifier.padding(start = 4.dp),
            )
        }
        FormCard {
            FormTextRow(
                icon = Icons.Outlined.DriveFileRenameOutline,
                label = stringResource(R.string.field_category_name),
                value = state.name,
                onValueChange = viewModel::setName,
                placeholder = stringResource(R.string.placeholder_category_name),
                isError = state.nameError,
            )
        }
        if (state.nameError) ErrorText(stringResource(R.string.error_name_required))

        FieldLabel(stringResource(R.string.field_category_icon))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            CategoryIcons.keys.forEach { key ->
                IconChoice(key = key, selected = key == state.iconKey, onClick = { viewModel.setIcon(key) })
            }
        }

        if (state.isEditing && !isSub && !state.archived) {
            FieldLabel(stringResource(R.string.heading_subcategories))
            FormCard {
                state.children.forEach { child ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenCategory(child.id) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CategoryIconSquare(child, size = 40.dp)
                        Spacer(Modifier.width(14.dp))
                        Text(
                            text = child.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = ExpenseTheme.colors.textPrimary,
                        )
                    }
                    FormDivider()
                }
                AddActionRow(
                    text = stringResource(R.string.action_add_subcategory),
                    onClick = { onAddSubcategory(state.id) },
                )
            }
        }

        if (state.isFees) {
            Text(
                text = stringResource(R.string.category_fees_note),
                style = MaterialTheme.typography.bodySmall,
                color = ExpenseTheme.colors.textSecondary,
            )
        }
        if (state.isEditing && state.archived) {
            SecondaryButton(text = stringResource(R.string.action_restore), onClick = viewModel::restore)
        }
        if (state.isEditing && state.canRemove && !state.archived) {
            SecondaryButton(
                text = stringResource(R.string.action_delete_category),
                onClick = { confirmRemove = true },
                danger = true,
            )
        }
    }

    if (confirmRemove) {
        AlertDialog(
            onDismissRequest = { confirmRemove = false },
            title = { Text(stringResource(R.string.category_remove_title)) },
            text = {
                Text(stringResource(if (state.inUse) R.string.category_remove_used else R.string.category_remove_unused))
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmRemove = false
                    viewModel.remove()
                }) { Text(stringResource(R.string.action_remove), color = ExpenseTheme.colors.danger) }
            },
            dismissButton = {
                TextButton(onClick = { confirmRemove = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}

@Composable
private fun IconChoice(key: String, selected: Boolean, onClick: () -> Unit) {
    val colors = ExpenseTheme.colors
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) colors.primary else colors.iconBackground)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = CategoryIcons.get(key),
            contentDescription = null,
            tint = if (selected) colors.onPrimary else colors.primary,
            modifier = Modifier.size(24.dp),
        )
    }
}
