package com.denzelchiu.expense_tracker.core.money

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Exchange rate derived from the two legs of a cross-currency transfer.
 * Only used for display; stored amounts are never converted.
 */
object ExchangeRate {

    /** Units of [received] per one unit of [sent], or null if either amount isn't positive. */
    fun rate(sentMinor: Long, sent: AppCurrency, receivedMinor: Long, received: AppCurrency): BigDecimal? {
        if (sentMinor <= 0 || receivedMinor <= 0) return null
        val sentMajor = BigDecimal.valueOf(sentMinor).movePointLeft(sent.decimals)
        val receivedMajor = BigDecimal.valueOf(receivedMinor).movePointLeft(received.decimals)
        return receivedMajor.divide(sentMajor, 4, RoundingMode.HALF_UP)
    }

    /**
     * A readable rate such as "1 USD = 1,450.00 RWF". The stronger currency is always on the left,
     * so the number is 1 or more whichever direction the money moved.
     */
    fun describe(sentMinor: Long, sent: AppCurrency, receivedMinor: Long, received: AppCurrency): String? {
        if (sent == received) return null
        val forward = rate(sentMinor, sent, receivedMinor, received) ?: return null
        return if (forward >= BigDecimal.ONE) {
            "1 ${sent.code} = ${MoneyFormatter.formatDecimal(forward, 2)} ${received.code}"
        } else {
            val inverse = rate(receivedMinor, received, sentMinor, sent) ?: return null
            "1 ${received.code} = ${MoneyFormatter.formatDecimal(inverse, 2)} ${sent.code}"
        }
    }
}
