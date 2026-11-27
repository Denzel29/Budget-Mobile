package com.denzelchiu.expense_tracker.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Raw palette taken from the approved mockups in docs/mockups.
 * Screens must not use these directly; use [ExpenseColors] through ExpenseTheme.colors.
 */
internal object Palette {
    // Light
    val Blue = Color(0xFF1456D6)
    val Navy = Color(0xFF000000)
    val Ink = Color(0xFF111111)
    val Slate700 = Color(0xFF3A3A3F)
    val Slate600 = Color(0xFF55555A)
    val Slate500 = Color(0xFF6C6C72)
    val Slate400 = Color(0xFF9A9AA0)
    val Slate300 = Color(0xFFD2D2D6)
    val Slate200 = Color(0xFFE4E4E7)
    val TintTop = Color(0xFFFFFFFF)
    val White = Color(0xFFFFFFFF)
    val CardBorder = Color(0xFFE9E9EB)
    val Divider = Color(0xFFF0F0F2)
    val IconBackground = Color(0xFFEBF1FD)
    val FieldBackground = Color(0xFFF4F4F5)
    val SegmentTrack = Color(0xFFF1F1F3)
    val NeutralIconBackground = Color(0xFFF4F4F5)
    val ProgressTrack = Color(0xFFEDEDEF)
    val Green = Color(0xFF12A150)
    val Amber = Color(0xFFF59E0B)
    val AmberText = Color(0xFFB45309)
    val AmberBackground = Color(0xFFFEF3E2)
    val Red = Color(0xFFDC2626)
    val RedBackground = Color(0xFFFEECEC)

    // Dark
    val DarkBackground = Color(0xFF0E0E10)
    val DarkTintTop = Color(0xFF0E0E10)
    val DarkSurface = Color(0xFF18181B)
    val DarkBorder = Color(0xFF2A2A2E)
    val DarkDivider = Color(0xFF232326)
    val DarkIconBackground = Color(0xFF182541)
    val DarkFieldBackground = Color(0xFF202023)
    val DarkSegmentTrack = Color(0xFF202023)
    val DarkNeutralIconBackground = Color(0xFF232326)
    val DarkProgressTrack = Color(0xFF2A2A2E)
    val DarkBlue = Color(0xFF4C8DF6)
    val DarkNavy = Color(0xFF000000)
    val DarkText = Color(0xFFEDEDEF)
    val DarkTextSecondary = Color(0xFF9A9AA0)
    val DarkTextMuted = Color(0xFF6C6C72)
    val DarkGreen = Color(0xFF34C77B)
    val DarkAmber = Color(0xFFF5B544)
    val DarkAmberBackground = Color(0xFF3A2A10)
    val DarkRed = Color(0xFFF87171)
    val DarkRedBackground = Color(0xFF3A1616)
}

/** Semantic colors for the app. Material 3's ColorScheme doesn't cover income, warning and so on. */
@Immutable
data class ExpenseColors(
    val primary: Color,
    val onPrimary: Color,
    val primaryDeep: Color,
    val backgroundTop: Color,
    val background: Color,
    val surface: Color,
    val cardBorder: Color,
    val divider: Color,
    val iconBackground: Color,
    val neutralIconBackground: Color,
    val fieldBackground: Color,
    val segmentTrack: Color,
    val progressTrack: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val income: Color,
    val warning: Color,
    val warningText: Color,
    val warningBackground: Color,
    val danger: Color,
    val dangerBackground: Color,
    val scrim: Color,
)

internal val LightExpenseColors = ExpenseColors(
    primary = Palette.Blue,
    onPrimary = Palette.White,
    primaryDeep = Palette.Navy,
    backgroundTop = Palette.TintTop,
    background = Palette.White,
    surface = Palette.White,
    cardBorder = Palette.CardBorder,
    divider = Palette.Divider,
    iconBackground = Palette.IconBackground,
    neutralIconBackground = Palette.NeutralIconBackground,
    fieldBackground = Palette.FieldBackground,
    segmentTrack = Palette.SegmentTrack,
    progressTrack = Palette.ProgressTrack,
    textPrimary = Palette.Ink,
    textSecondary = Palette.Slate500,
    textMuted = Palette.Slate400,
    income = Palette.Green,
    warning = Palette.Amber,
    warningText = Palette.AmberText,
    warningBackground = Palette.AmberBackground,
    danger = Palette.Red,
    dangerBackground = Palette.RedBackground,
    scrim = Palette.Ink.copy(alpha = 0.38f),
)

internal val DarkExpenseColors = ExpenseColors(
    primary = Palette.DarkBlue,
    onPrimary = Palette.White,
    primaryDeep = Palette.DarkNavy,
    backgroundTop = Palette.DarkTintTop,
    background = Palette.DarkBackground,
    surface = Palette.DarkSurface,
    cardBorder = Palette.DarkBorder,
    divider = Palette.DarkDivider,
    iconBackground = Palette.DarkIconBackground,
    neutralIconBackground = Palette.DarkNeutralIconBackground,
    fieldBackground = Palette.DarkFieldBackground,
    segmentTrack = Palette.DarkSegmentTrack,
    progressTrack = Palette.DarkProgressTrack,
    textPrimary = Palette.DarkText,
    textSecondary = Palette.DarkTextSecondary,
    textMuted = Palette.DarkTextMuted,
    income = Palette.DarkGreen,
    warning = Palette.DarkAmber,
    warningText = Palette.DarkAmber,
    warningBackground = Palette.DarkAmberBackground,
    danger = Palette.DarkRed,
    dangerBackground = Palette.DarkRedBackground,
    scrim = Color.Black.copy(alpha = 0.55f),
)
