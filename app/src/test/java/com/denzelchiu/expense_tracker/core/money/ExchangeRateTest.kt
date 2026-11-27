package com.denzelchiu.expense_tracker.core.money

import com.denzelchiu.expense_tracker.core.money.AppCurrency.RWF
import com.denzelchiu.expense_tracker.core.money.AppCurrency.USD
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

class ExchangeRateTest {

    @Test
    fun `rate is derived from the two leg amounts`() {
        // 100.00 USD sent, 145,000 RWF received
        val rate = ExchangeRate.rate(10_000, USD, 145_000, RWF)
        assertEquals(0, BigDecimal("1450").compareTo(rate))
        assertEquals("1 USD = 1,450.00 RWF", ExchangeRate.describe(10_000, USD, 145_000, RWF))
    }

    @Test
    fun `description keeps the stronger currency on the left`() {
        // 145,000 RWF sent, 100.00 USD received
        assertEquals("1 USD = 1,450.00 RWF", ExchangeRate.describe(145_000, RWF, 10_000, USD))
    }

    @Test
    fun `uneven amounts are rounded for display`() {
        // 420.50 USD sent, 610,000 RWF received
        assertEquals("1 USD = 1,450.65 RWF", ExchangeRate.describe(42_050, USD, 610_000, RWF))
    }

    @Test
    fun `no rate without two positive amounts or for the same currency`() {
        assertNull(ExchangeRate.rate(0, USD, 145_000, RWF))
        assertNull(ExchangeRate.describe(10_000, USD, 0, RWF))
        assertNull(ExchangeRate.describe(10_000, RWF, 10_000, RWF))
    }
}
