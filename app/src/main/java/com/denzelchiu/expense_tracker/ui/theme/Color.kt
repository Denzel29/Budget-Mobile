package com.denzelchiu.expense_tracker.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Raw palette taken from the approved mockups in docs/mockups.
 * Screens must not use these directly; use [ExpenseColors] through ExpenseTheme.colors.
 */
internal object Palette {
    // Light
    val Blue = Color(0xFF1570EF)
    val Navy = Color(0xFF1E3A8A)
    val Ink = Color(0xFF0F172A)
    val Slate700 = Color(0xFF334155)
    val Slate600 = Color(0xFF475569)
    val Slate500 = Color(0xFF64748B)
    val Slate400 = Color(0xFF94A3B8)
    val Slate300 = Color(0xFFCBD5E1)
    val Slate200 = Color(0xFFE2E8F0)
    val TintTop = Color(0xFFEDF3FD)
    val White = Color(0xFFFFFFFF)
    val CardBorder = Color(0xFFE4ECF7)
    val Divider = Color(0xFFEEF2F7)
    val IconBackground = Color(0xFFEEF4FE)
    val FieldBackground = Color(0xFFF3F6FA)
    val SegmentTrack = Color(0xFFEEF2F8)
    val NeutralIconBackground = Color(0xFFF1F5F9)
    val ProgressTrack = Color(0xFFE8EEF7)
    val Green = Color(0xFF12A150)
    val Amber = Color(0xFFF59E0B)
    val AmberText = Color(0xFFB45309)
    val AmberBackground = Color(0xFFFEF3E2)
    val Red = Color(0xFFDC2626)
    val RedBackground = Color(0xFFFEECEC)

    // Dark
    val DarkBackground = Color(0xFF0B1220)
    val DarkTintTop = Color(0xFF0F1B33)
    val DarkSurface = Color(0xFF111A2E)
    val DarkBorder = Color(0xFF1E2A44)
    val DarkDivider = Color(0xFF1A2540)
    val DarkIconBackground = Color(0xFF16264A)
    val DarkFieldBackground = Color(0xFF17213A)
    val DarkSegmentTrack = Color(0xFF16203A)
    val DarkNeutralIconBackground = Color(0xFF1B2640)
    val DarkProgressTrack = Color(0xFF1E2A44)
    val DarkBlue = Color(0xFF4C8DF6)
    val DarkNavy = Color(0xFFB9D3FB)
    val DarkText = Color(0xFFE8EEF7)
    val DarkTextSecondary = Color(0xFF94A3B8)
    val DarkTextMuted = Color(0xFF64748B)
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
