package com.denzelchiu.expense_tracker.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** Corner radii from the mockups. */
internal val ExpenseShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp), // small icon squares
    small = RoundedCornerShape(12.dp),      // inputs, condition chips
    medium = RoundedCornerShape(18.dp),     // cards and list groups
    large = RoundedCornerShape(24.dp),      // hero card, bottom bar
    extraLarge = RoundedCornerShape(28.dp), // bottom sheets
)

/** Fully rounded ends for buttons, chips and segmented controls. */
val PillShape = RoundedCornerShape(percent = 50)
