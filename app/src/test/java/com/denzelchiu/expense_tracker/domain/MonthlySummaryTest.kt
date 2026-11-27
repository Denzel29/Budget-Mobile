package com.denzelchiu.expense_tracker.domain

import com.denzelchiu.expense_tracker.core.money.AppCurrency
import com.denzelchiu.expense_tracker.domain.TestData.ecobankRwf
import com.denzelchiu.expense_tracker.domain.TestData.ecobankUsd
import com.denzelchiu.expense_tracker.domain.TestData.momo
import com.denzelchiu.expense_tracker.domain.TestData.tx
import com.denzelchiu.expense_tracker.domain.TestData.zone
import com.denzelchiu.expense_tracker.domain.model.Account
import com.denzelchiu.expense_tracker.domain.model.AccountType
import com.denzelchiu.expense_tracker.domain.model.TxType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth

class MonthlySummaryTest {

    @Test
    fun `income and spending per currency without transfers but with fees`() {
        val txs = listOf(
            tx(TxType.EXPENSE, 45_000, momo),
            tx(TxType.EXPENSE, 250, momo, feeFor = "t1"),
            tx(TxType.TRANSFER_OUT, 200_000, momo, transferId = "t1"),
            tx(TxType.TRANSFER_IN, 200_000, ecobankRwf, transferId = "t1"),
            tx(TxType.INCOME, 480_000, ecobankRwf),
            tx(TxType.INCOME, 120_000, ecobankUsd),
        )
        val result = MonthlySummary.calculate(txs)
        assertEquals(FlowTotals(income = 480_000, spending = 45_250), result[AppCurrency.RWF])
        assertEquals(FlowTotals(income = 120_000, spending = 0), result[AppCurrency.USD])
    }

    @Test
    fun `a month of only transfers has no totals`() {
        val cash = Account(id = 9, name = "Cash", type = AccountType.CASH, currency = AppCurrency.RWF)
        val txs = listOf(
            tx(TxType.TRANSFER_OUT, 10_000, momo, transferId = "t2"),
            tx(TxType.TRANSFER_IN, 10_000, cash, transferId = "t2"),
        )
        assertTrue(MonthlySummary.calculate(txs).isEmpty())
    }

    @Test
    fun `month range covers the whole month in local time`() {
        val (start, end) = MonthlySummary.range(YearMonth.of(2026, 11), zone)
        assertEquals(TestData.at("2026-11-01T00:00"), start)
        assertEquals(TestData.at("2026-12-01T00:00"), end)
    }
}
