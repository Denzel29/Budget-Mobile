package com.denzelchiu.expense_tracker.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.denzelchiu.expense_tracker.R

@OptIn(ExperimentalTextApi::class)
private fun inter(weight: FontWeight) = Font(
    resId = R.font.inter_variable,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

/** Inter, bundled as one variable font file (licence in docs/licenses/Inter-OFL.txt). */
val Inter = FontFamily(
    inter(FontWeight.Normal),
    inter(FontWeight.Medium),
    inter(FontWeight.SemiBold),
    inter(FontWeight.Bold),
)

private fun style(size: Int, weight: FontWeight, lineHeight: Int, tracking: Double = 0.0) = TextStyle(
    fontFamily = Inter,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = tracking.em,
)

private fun style(size: Double, weight: FontWeight, lineHeight: Int) = TextStyle(
    fontFamily = Inter,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
)

/** Sizes match the mockups (375 dp wide phone frames). */
internal val ExpenseTypography = Typography(
    // Screen headings such as "Your Activity" (regular word plus bold word)
    headlineSmall = style(23, FontWeight.Normal, 30, tracking = -0.013),
    // Sheet titles such as "Choose Category"
    titleLarge = style(20, FontWeight.Normal, 26, tracking = -0.01),
    // Section headings such as "Your Accounts" and centered screen titles
    titleMedium = style(18, FontWeight.Normal, 24, tracking = -0.01),
    // Row titles
    titleSmall = style(16, FontWeight.SemiBold, 22),
    bodyLarge = style(16, FontWeight.Normal, 23),
    bodyMedium = style(15, FontWeight.Normal, 21),
    bodySmall = style(14, FontWeight.Normal, 19),
    // Buttons
    labelLarge = style(16, FontWeight.SemiBold, 22),
    // Chips, tabs
    labelMedium = style(14, FontWeight.Medium, 20),
    // Bottom navigation labels, small caps headers
    labelSmall = style(12, FontWeight.Medium, 16),
)

/** Text styles that Material's Typography doesn't have slots for. */
@Immutable
data class ExpenseTextStyles(
    val amountHero: TextStyle,
    val amountLarge: TextStyle,
    val amountRow: TextStyle,
    val sectionCaps: TextStyle,
)

internal val DefaultExpenseTextStyles = ExpenseTextStyles(
    amountHero = style(32, FontWeight.Bold, 38, tracking = -0.019),
    amountLarge = style(24, FontWeight.Bold, 30, tracking = -0.017),
    amountRow = style(16, FontWeight.SemiBold, 22),
    sectionCaps = style(13, FontWeight.SemiBold, 18, tracking = 0.066),
)
