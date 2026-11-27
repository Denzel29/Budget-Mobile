package com.denzelchiu.expense_tracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.denzelchiu.expense_tracker.ui.theme.Dimens
import com.denzelchiu.expense_tracker.ui.theme.ExpenseTheme

/** The soft blue-to-white page background used on every screen. */
@Composable
fun AppBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = ExpenseTheme.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to colors.backgroundTop,
                    0.4f to colors.background,
                ),
            ),
        content = content,
    )
}

/** Soft shadow, thin border and surface fill, as on the mockup cards. */
@Composable
fun Modifier.cardSurface(
    shape: Shape = MaterialTheme.shapes.medium,
    elevation: Dp = Dimens.cardElevation,
): Modifier {
    val colors = ExpenseTheme.colors
    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = colors.primaryDeep.copy(alpha = 0.10f),
            spotColor = colors.primaryDeep.copy(alpha = 0.10f),
        )
        .background(colors.surface, shape)
        .border(Dimens.cardBorderWidth, colors.cardBorder, shape)
}

/** A white card with the standard padding. */
@Composable
fun ExpenseCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .cardSurface()
            .padding(Dimens.cardPadding),
        content = content,
    )
}
