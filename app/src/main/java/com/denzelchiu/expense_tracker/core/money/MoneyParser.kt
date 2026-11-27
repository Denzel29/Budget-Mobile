package com.denzelchiu.expense_tracker.core.money

/**
 * Turns typed text such as "12,400" or "420.50" into minor units, without floating point.
 */
object MoneyParser {

    /** Upper limit that keeps sums of many amounts far from Long overflow. */
    const val MAX_MINOR: Long = 999_999_999_999_999L

    sealed interface Result {
        data class Ok(val minor: Long) : Result
        data object Empty : Result
        data object Invalid : Result
        data object TooManyDecimals : Result
        data object TooLarge : Result
    }

    fun parse(input: String, currency: AppCurrency): Result {
        val text = input.filterNot { it == ',' || it.isWhitespace() }
        if (text.isEmpty()) return Result.Empty

        val dot = text.indexOf('.')
        if (dot != text.lastIndexOf('.')) return Result.Invalid
        val whole = if (dot < 0) text else text.substring(0, dot)
        val fraction = if (dot < 0) "" else text.substring(dot + 1)

        if (whole.isEmpty() && fraction.isEmpty()) return Result.Invalid
        if (!whole.all { it in '0'..'9' } || !fraction.all { it in '0'..'9' }) return Result.Invalid
        if (fraction.length > currency.decimals) return Result.TooManyDecimals

        val significant = whole.trimStart('0')
        if (significant.length > 15) return Result.TooLarge
        val wholeValue = if (significant.isEmpty()) 0L else significant.toLong()
        val fractionValue = if (currency.decimals == 0) 0L else fraction.padEnd(currency.decimals, '0').toLong()

        val minor = try {
            Math.addExact(Math.multiplyExact(wholeValue, currency.factor), fractionValue)
        } catch (_: ArithmeticException) {
            return Result.TooLarge
        }
        if (minor > MAX_MINOR) return Result.TooLarge
        return Result.Ok(minor)
    }

    /** The parsed amount if it is above zero, otherwise null. */
    fun parsePositive(input: String, currency: AppCurrency): Long? =
        (parse(input, currency) as? Result.Ok)?.minor?.takeIf { it > 0 }
}
