package com.denzelchiu.expense_tracker.core.money

import com.denzelchiu.expense_tracker.core.money.AppCurrency.RWF
import com.denzelchiu.expense_tracker.core.money.AppCurrency.USD
import com.denzelchiu.expense_tracker.core.money.MoneyParser.Result
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyParserTest {

    private fun ok(minor: Long) = Result.Ok(minor)

    @Test
    fun `RWF whole amounts with and without grouping`() {
        assertEquals(ok(12_400), MoneyParser.parse("12,400", RWF))
        assertEquals(ok(70_570), MoneyParser.parse(" 70570 ", RWF))
        assertEquals(ok(1_240_000), MoneyParser.parse("1 240 000", RWF))
        assertEquals(ok(0), MoneyParser.parse("0", RWF))
    }

    @Test
    fun `RWF rejects decimals`() {
        assertEquals(Result.TooManyDecimals, MoneyParser.parse("12.5", RWF))
    }

    @Test
    fun `RWF accepts a trailing dot`() {
        assertEquals(ok(12), MoneyParser.parse("12.", RWF))
    }

    @Test
    fun `USD amounts become cents`() {
        assertEquals(ok(42_050), MoneyParser.parse("420.50", USD))
        assertEquals(ok(42_050), MoneyParser.parse("420.5", USD))
        assertEquals(ok(42_000), MoneyParser.parse("420", USD))
        assertEquals(ok(50), MoneyParser.parse(".5", USD))
        assertEquals(ok(1_230), MoneyParser.parse("0012.30", USD))
        assertEquals(ok(120_000), MoneyParser.parse("1,200.00", USD))
    }

    @Test
    fun `USD rejects three decimals`() {
        assertEquals(Result.TooManyDecimals, MoneyParser.parse("1.234", USD))
    }

    @Test
    fun `empty and malformed input`() {
        assertEquals(Result.Empty, MoneyParser.parse("", RWF))
        assertEquals(Result.Empty, MoneyParser.parse("   ", RWF))
        assertEquals(Result.Invalid, MoneyParser.parse("abc", RWF))
        assertEquals(Result.Invalid, MoneyParser.parse("-5", RWF))
        assertEquals(Result.Invalid, MoneyParser.parse("1.2.3", USD))
        assertEquals(Result.Invalid, MoneyParser.parse(".", USD))
        assertEquals(Result.Invalid, MoneyParser.parse("12a", RWF))
    }

    @Test
    fun `huge amounts are rejected instead of overflowing`() {
        assertEquals(Result.TooLarge, MoneyParser.parse("9999999999999999999", RWF))
        assertEquals(Result.TooLarge, MoneyParser.parse("99999999999999.00", USD))
        assertEquals(ok(MoneyParser.MAX_MINOR), MoneyParser.parse("999999999999999", RWF))
    }

    @Test
    fun `parsePositive returns null for zero and invalid input`() {
        assertEquals(500L, MoneyParser.parsePositive("500", RWF))
        assertNull(MoneyParser.parsePositive("0", RWF))
        assertNull(MoneyParser.parsePositive("", RWF))
        assertNull(MoneyParser.parsePositive("1.5", RWF))
    }
}
