package com.denzelchiu.expense_tracker.core.money

import java.math.BigDecimal
import java.math.RoundingMode

/** Formats minor units for display, for example 70570 RWF as "70,570" and 42050 USD as "420.50". */
object MoneyFormatter {

    /** The typographic minus used in the mockups. */
    const val MINUS_SIGN = "\u2212"

    fun format(
        minor: Long,
        currency: AppCurrency,
        showPlus: Boolean = false,
        withCode: Boolean = false,
    ): String {
        val negative = minor < 0
        val abs = if (negative) -minor else minor
        val sign = when {
            negative -> MINUS_SIGN
            showPlus && minor > 0 -> "+"
            else -> ""
        }
        val code = if (withCode) " ${currency.code}" else ""
        return sign + digits(abs, currency) + code
    }

    /** Plain text for an input field: no grouping, no sign. 42050 USD becomes "420.50". */
    fun toInput(minor: Long, currency: AppCurrency): String {
        val abs = if (minor < 0) -minor else minor
        val whole = abs / currency.factor
        if (currency.decimals == 0) return whole.toString()
        val fraction = (abs % currency.factor).toString().padStart(currency.decimals, '0')
        return "$whole.$fraction"
    }

    /** Formats a decimal such as an exchange rate with grouping and a fixed number of decimals. */
    fun formatDecimal(value: BigDecimal, scale: Int): String {
        val scaled = value.setScale(scale, RoundingMode.HALF_UP)
        val plain = scaled.abs().toPlainString()
        val dot = plain.indexOf('.')
        val whole = if (dot < 0) plain else plain.substring(0, dot)
        val fraction = if (dot < 0) "" else plain.substring(dot)
        val sign = if (scaled.signum() < 0) MINUS_SIGN else ""
        return sign + groupDigits(whole) + fraction
    }

    private fun digits(abs: Long, currency: AppCurrency): String {
        val whole = groupDigits((abs / currency.factor).toString())
        if (currency.decimals == 0) return whole
        val fraction = (abs % currency.factor).toString().padStart(currency.decimals, '0')
        return "$whole.$fraction"
    }

    internal fun groupDigits(digits: String): String = buildString {
        digits.forEachIndexed { index, c ->
            if (index > 0 && (digits.length - index) % 3 == 0) append(',')
            append(c)
        }
    }
}
