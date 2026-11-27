package com.denzelchiu.expense_tracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val LocalExpenseColors = staticCompositionLocalOf { LightExpenseColors }
private val LocalExpenseTextStyles = staticCompositionLocalOf { DefaultExpenseTextStyles }

private fun materialColors(c: ExpenseColors, dark: Boolean) =
    if (dark) {
        darkColorScheme(
            primary = c.primary, onPrimary = c.onPrimary,
            background = c.background, onBackground = c.textPrimary,
            surface = c.surface, onSurface = c.textPrimary,
            surfaceVariant = c.fieldBackground, onSurfaceVariant = c.textSecondary,
            surfaceTint = Color.Transparent,
            surfaceContainerLowest = c.surface, surfaceContainerLow = c.surface,
            surfaceContainer = c.surface, surfaceContainerHigh = c.surface,
            surfaceContainerHighest = c.fieldBackground,
            outline = c.cardBorder, outlineVariant = c.divider,
            error = c.danger, scrim = c.scrim,
        )
    } else {
        lightColorScheme(
            primary = c.primary, onPrimary = c.onPrimary,
            background = c.background, onBackground = c.textPrimary,
            surface = c.surface, onSurface = c.textPrimary,
            surfaceVariant = c.fieldBackground, onSurfaceVariant = c.textSecondary,
            surfaceTint = Color.Transparent,
            surfaceContainerLowest = c.surface, surfaceContainerLow = c.surface,
            surfaceContainer = c.surface, surfaceContainerHigh = c.surface,
            surfaceContainerHighest = c.fieldBackground,
            outline = c.cardBorder, outlineVariant = c.divider,
            error = c.danger, scrim = c.scrim,
        )
    }

@Composable
fun ExpenseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkExpenseColors else LightExpenseColors
    CompositionLocalProvider(
        LocalExpenseColors provides colors,
        LocalExpenseTextStyles provides DefaultExpenseTextStyles,
    ) {
        MaterialTheme(
            colorScheme = materialColors(colors, darkTheme),
            typography = ExpenseTypography,
            shapes = ExpenseShapes,
            content = content,
        )
    }
}

/** Access point for the app's own tokens, alongside MaterialTheme. */
object ExpenseTheme {
    val colors: ExpenseColors
        @Composable @ReadOnlyComposable get() = LocalExpenseColors.current

    val textStyles: ExpenseTextStyles
        @Composable @ReadOnlyComposable get() = LocalExpenseTextStyles.current
}
