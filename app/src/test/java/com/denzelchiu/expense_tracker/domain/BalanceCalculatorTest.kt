package com.denzelchiu.expense_tracker.domain

import com.denzelchiu.expense_tracker.core.money.AppCurrency
import com.denzelchiu.expense_tracker.domain.TestData.ecobankRwf
import com.denzelchiu.expense_tracker.domain.TestData.ecobankUsd
import com.denzelchiu.expense_tracker.domain.TestData.momo
import com.denzelchiu.expense_tracker.domain.model.AccountWithBalance
import com.denzelchiu.expense_tracker.domain.model.TxType
import org.junit.Assert.assertEquals
import org.junit.Test

class BalanceCalculatorTest {

    @Test
    fun `balance is opening plus money in minus money out`() {
        val totals = listOf(
            TypeTotal(1, TxType.INCOME, 5_000),
            TypeTotal(1, TxType.EXPENSE, 3_000),
            TypeTotal(1, TxType.TRANSFER_IN, 2_000),
            TypeTotal(1, TxType.TRANSFER_OUT, 1_000),
        )
        assertEquals(13_000, BalanceCalculator.balance(10_000, totals))
    }

    @Test
    fun `no transactions leaves the opening balance`() {
        assertEquals(70_570, BalanceCalculator.balance(70_570, emptyList()))
    }

    @Test
    fun `each account only uses its own totals`() {
        val accounts = listOf(momo.copy(openingBalance = 100_000), ecobankRwf.copy(openingBalance = 50_000))
        val totals = listOf(
            TypeTotal(momo.id, TxType.EXPENSE, 30_000),
            TypeTotal(ecobankRwf.id, TxType.INCOME, 20_000),
        )
        val result = BalanceCalculator.withBalances(accounts, totals)
        assertEquals(70_000, result[0].balance)
        assertEquals(70_000, result[1].balance)
    }

    @Test
    fun `a transfer between own accounts keeps the combined balance and a fee reduces it`() {
        val accounts = listOf(momo.copy(openingBalance = 300_000), ecobankRwf)
        val totals = listOf(
            TypeTotal(momo.id, TxType.TRANSFER_OUT, 200_000),
            TypeTotal(momo.id, TxType.EXPENSE, 250), // fee
            TypeTotal(ecobankRwf.id, TxType.TRANSFER_IN, 200_000),
        )
        val result = BalanceCalculator.withBalances(accounts, totals)
        assertEquals(99_750, result[0].balance)
        assertEquals(200_000, result[1].balance)
        assertEquals(299_750, result.sumOf { it.balance })
    }

    @Test
    fun `currencies are totalled separately`() {
        val balances = listOf(
            AccountWithBalance(ecobankUsd, 42_050),
            AccountWithBalance(momo, 70_570),
            AccountWithBalance(ecobankRwf, 1_240_000),
        )
        val totals = BalanceCalculator.totalsByCurrency(balances)
        assertEquals(listOf(AppCurrency.RWF, AppCurrency.USD), totals.keys.toList())
        assertEquals(1_310_570L, totals[AppCurrency.RWF])
        assertEquals(42_050L, totals[AppCurrency.USD])
    }
}
