package com.denzelchiu.expense_tracker.core.money

import com.denzelchiu.expense_tracker.core.money.AppCurrency.RWF
import com.denzelchiu.expense_tracker.core.money.AppCurrency.USD
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class MoneyFormatterTest {

    private val minus = MoneyFormatter.MINUS_SIGN

    @Test
    fun `RWF has no decimals and groups thousands`() {
        assertEquals("70,570", MoneyFormatter.format(70_570, RWF))
        assertEquals("1,000,000,000", MoneyFormatter.format(1_000_000_000, RWF))
        assertEquals("999", MoneyFormatter.format(999, RWF))
        assertEquals("0", MoneyFormatter.format(0, RWF))
    }

    @Test
    fun `USD shows two decimals`() {
        assertEquals("420.50", MoneyFormatter.format(42_050, USD))
        assertEquals("0.05", MoneyFormatter.format(5, USD))
        assertEquals("1,200.00", MoneyFormatter.format(120_000, USD))
    }

    @Test
    fun `signs and currency code`() {
        assertEquals("${minus}150,000", MoneyFormatter.format(-150_000, RWF))
        assertEquals("+1,200.00", MoneyFormatter.format(120_000, USD, showPlus = true))
        assertEquals("0", MoneyFormatter.format(0, RWF, showPlus = true))
        assertEquals("70,570 RWF", MoneyFormatter.format(70_570, RWF, withCode = true))
    }

    @Test
    fun `input text has no grouping and round-trips through the parser`() {
        assertEquals("420.50", MoneyFormatter.toInput(42_050, USD))
        assertEquals("12400", MoneyFormatter.toInput(12_400, RWF))
        assertEquals("0.05", MoneyFormatter.toInput(5, USD))
        listOf(0L, 5L, 42_050L, 1_234_567L).forEach { minor ->
            val text = MoneyFormatter.toInput(minor, USD)
            assertEquals(MoneyParser.Result.Ok(minor), MoneyParser.parse(text, USD))
        }
    }

    @Test
    fun `decimal formatting rounds half up`() {
        assertEquals("1,450.26", MoneyFormatter.formatDecimal(BigDecimal("1450.255"), 2))
        assertEquals("0.70", MoneyFormatter.formatDecimal(BigDecimal("0.7"), 2))
    }
}
