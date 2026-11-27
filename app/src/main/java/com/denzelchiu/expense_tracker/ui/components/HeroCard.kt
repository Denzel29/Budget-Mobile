package com.denzelchiu.expense_tracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.denzelchiu.expense_tracker.ui.theme.ExpenseTheme

/** The solid blue card from the mockups, with two faint shapes behind the content. */
@Composable
fun HeroCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = ExpenseTheme.colors
    val shape = MaterialTheme.shapes.large
    val decoration = colors.onPrimary
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(14.dp, shape, ambientColor = colors.primary, spotColor = colors.primary)
            .clip(shape)
            .background(colors.primary)
            .drawBehind {
                drawCircle(
                    color = decoration.copy(alpha = 0.10f),
                    radius = 92.dp.toPx(),
                    center = Offset(size.width - 25.dp.toPx(), 10.dp.toPx()),
                    style = Stroke(width = 22.dp.toPx()),
                )
                rotate(degrees = -18f, pivot = Offset(size.width - 44.dp.toPx(), size.height)) {
                    drawRoundRect(
                        color = decoration.copy(alpha = 0.08f),
                        topLeft = Offset(size.width - 120.dp.toPx(), size.height - 74.dp.toPx()),
                        size = Size(150.dp.toPx(), 120.dp.toPx()),
                        cornerRadius = CornerRadius(26.dp.toPx()),
                    )
                }
            }
            .padding(20.dp),
        content = content,
    )
}
