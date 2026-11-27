package com.denzelchiu.expense_tracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.denzelchiu.expense_tracker.ui.theme.Dimens
import com.denzelchiu.expense_tracker.ui.theme.ExpenseTheme
import com.denzelchiu.expense_tracker.ui.theme.PillShape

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

/** Line icon inside a pale circle, as used on list rows. [neutral] uses grey for transfers. */
@Composable
fun IconCircle(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = Dimens.iconCircleSize,
    iconSize: Dp = Dimens.iconSize,
    neutral: Boolean = false,
) {
    val colors = ExpenseTheme.colors
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(if (neutral) colors.neutralIconBackground else colors.iconBackground),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (neutral) colors.textSecondary else colors.primary,
            modifier = Modifier.size(iconSize),
        )
    }
}

/** Line icon inside a rounded pale-blue square, as used in forms and account cards. */
@Composable
fun IconSquare(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 34.dp,
    iconSize: Dp = 18.dp,
    corner: Dp = 11.dp,
) {
    val colors = ExpenseTheme.colors
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(corner))
            .background(colors.iconBackground),
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(iconSize))
    }
}

/** Full-width solid blue pill button. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = ExpenseTheme.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(Dimens.buttonHeight)
            .shadow(
                elevation = if (enabled) 10.dp else 0.dp,
                shape = PillShape,
                ambientColor = colors.primary,
                spotColor = colors.primary,
            )
            .clip(PillShape)
            .background(if (enabled) colors.primary else colors.primary.copy(alpha = 0.45f))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge, color = colors.onPrimary)
    }
}

/** Outlined pill button. [danger] switches the outline and text to red. */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    danger: Boolean = false,
) {
    val colors = ExpenseTheme.colors
    val tint = if (danger) colors.danger else colors.primary
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(Dimens.buttonHeight)
            .clip(PillShape)
            .background(colors.surface)
            .border(1.3.dp, tint, PillShape)
            .clickable(role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            Box(Modifier.size(8.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge, color = tint)
    }
}

/** Filter chip from the Activity mockup: solid blue when selected, white with a border otherwise. */
@Composable
fun FilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ExpenseTheme.colors
    Box(
        modifier = modifier
            .height(34.dp)
            .clip(PillShape)
            .background(if (selected) colors.primary else colors.surface)
            .let { if (selected) it else it.border(1.dp, colors.cardBorder, PillShape) }
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) colors.onPrimary else colors.textPrimary,
        )
    }
}

/** Small grey pill showing a currency code. */
@Composable
fun CurrencyTag(code: String, modifier: Modifier = Modifier) {
    val colors = ExpenseTheme.colors
    Box(
        modifier = modifier
            .clip(PillShape)
            .background(colors.fieldBackground)
            .padding(horizontal = 9.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = code,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = colors.textSecondary,
        )
    }
}
