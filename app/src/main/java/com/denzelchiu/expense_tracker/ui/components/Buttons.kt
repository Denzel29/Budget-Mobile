package com.denzelchiu.expense_tracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.denzelchiu.expense_tracker.ui.theme.Dimens
import com.denzelchiu.expense_tracker.ui.theme.ExpenseTheme

/** Round header button: white with a thin border, or solid blue when [filled]. */
@Composable
fun CircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
    size: Dp = Dimens.headerButtonSize,
) {
    val colors = ExpenseTheme.colors
    val base = if (filled) {
        modifier
            .size(size)
            .shadow(10.dp, CircleShape, ambientColor = colors.primary, spotColor = colors.primary)
            .clip(CircleShape)
            .background(colors.primary)
    } else {
        modifier
            .size(size)
            .cardSurface(shape = CircleShape, elevation = 6.dp)
            .clip(CircleShape)
    }
    Box(
        modifier = base.clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (filled) colors.onPrimary else colors.textPrimary,
            modifier = Modifier.size(Dimens.iconSize),
        )
    }
}

/** Line icon inside a pale-blue circle, as used on list rows. */
@Composable
fun IconCircle(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = Dimens.iconCircleSize,
) {
    val colors = ExpenseTheme.colors
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(colors.iconBackground),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(Dimens.iconSize),
        )
    }
}
