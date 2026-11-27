package com.denzelchiu.expense_tracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.denzelchiu.expense_tracker.R
import com.denzelchiu.expense_tracker.navigation.TopLevelDestination
import com.denzelchiu.expense_tracker.ui.theme.Dimens
import com.denzelchiu.expense_tracker.ui.theme.ExpenseTheme

/**
 * Floating rounded bottom bar: Home, Activity, [+], Accounts, Reports.
 */
@Composable
fun AppBottomBar(
    selected: TopLevelDestination?,
    onSelect: (TopLevelDestination) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = TopLevelDestination.entries
    Row(
        modifier = modifier
            .navigationBarsPadding()
            .padding(
                start = Dimens.bottomBarHorizontalPadding,
                end = Dimens.bottomBarHorizontalPadding,
                bottom = Dimens.bottomBarBottomPadding,
            )
            .fillMaxWidth()
            .height(Dimens.bottomBarHeight)
            .cardSurface(shape = MaterialTheme.shapes.large)
            .selectableGroup(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        tabs.take(2).forEach { tab ->
            BottomBarItem(tab = tab, selected = tab == selected, onClick = { onSelect(tab) })
        }
        AddButton(onClick = onAddClick, modifier = Modifier.weight(1f))
        tabs.drop(2).forEach { tab ->
            BottomBarItem(tab = tab, selected = tab == selected, onClick = { onSelect(tab) })
        }
    }
}

@Composable
private fun RowScope.BottomBarItem(
    tab: TopLevelDestination,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = ExpenseTheme.colors
    val tint = if (selected) colors.primary else colors.textSecondary
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clip(MaterialTheme.shapes.large)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = tab.icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(Dimens.iconSize),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(tab.label),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = tint,
        )
    }
}

@Composable
private fun AddButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = ExpenseTheme.colors
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(Dimens.addButtonSize)
                .shadow(10.dp, CircleShape, ambientColor = colors.primary, spotColor = colors.primary)
                .clip(CircleShape)
                .background(colors.primary)
                .clickable(role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.nav_add),
                tint = colors.onPrimary,
                modifier = Modifier.size(Dimens.iconSize),
            )
        }
    }
}
