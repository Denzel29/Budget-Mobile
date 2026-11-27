package com.denzelchiu.expense_tracker.domain

import com.denzelchiu.expense_tracker.core.money.AppCurrency
import com.denzelchiu.expense_tracker.domain.TestData.ecobankRwf
import com.denzelchiu.expense_tracker.domain.TestData.ecobankUsd
import com.denzelchiu.expense_tracker.domain.TestData.momo
import com.denzelchiu.expense_tracker.domain.TestData.tx
import com.denzelchiu.expense_tracker.domain.TestData.zone
import com.denzelchiu.expense_tracker.domain.model.TxType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ActivityGrouperTest {

    private val transferOut = tx(TxType.TRANSFER_OUT, 200_000, momo, "2026-11-27T09:30", transferId = "t1")
    private val transferIn = tx(TxType.TRANSFER_IN, 200_000, ecobankRwf, "2026-11-27T09:30", transferId = "t1")
    private val transferFee = tx(TxType.EXPENSE, 250, momo, "2026-11-27T09:30", feeFor = "t1")
    private val payment = tx(TxType.EXPENSE, 45_000, momo, "2026-11-27T14:07")
    private val salary = tx(TxType.INCOME, 120_000, ecobankUsd, "2026-11-26T08:20")
    private val airtime = tx(TxType.EXPENSE, 3_500, momo, "2026-11-26T19:42")

    private val all = listOf(transferOut, transferIn, transferFee, payment, salary, airtime)

    @Test
    fun `days are newest first and items newest first within a day`() {
        val groups = ActivityGrouper.group(all, zone)
        assertEquals(listOf(LocalDate.of(2026, 11, 27), LocalDate.of(2026, 11, 26)), groups.map { it.date })
        val first = groups[0].items
        assertEquals(payment, (first[0] as ActivityItem.Entry).tx)
        val second = groups[1].items
        assertEquals(airtime, (second[0] as ActivityItem.Entry).tx)
        assertEquals(salary, (second[1] as ActivityItem.Entry).tx)
    }

    @Test
    fun `a transfer is one row with both legs`() {
        val day = ActivityGrouper.group(all, zone)[0]
        val transfers = day.items.filterIsInstance<ActivityItem.Transfer>()
        assertEquals(1, transfers.size)
        assertEquals(transferOut, transfers[0].outLeg)
        assertEquals(transferIn, transfers[0].inLeg)
        // payment, transfer and fee
        assertEquals(3, day.items.size)
    }

    @Test
    fun `day totals leave out transfers but count fees`() {
        val day = ActivityGrouper.group(all, zone)[0]
        assertEquals(mapOf(AppCurrency.RWF to -45_250L), day.totals)
    }

    @Test
    fun `day totals keep currencies apart`() {
        val day = ActivityGrouper.group(all, zone)[1]
        assertEquals(listOf(AppCurrency.RWF, AppCurrency.USD), day.totals.keys.toList())
        assertEquals(-3_500L, day.totals[AppCurrency.RWF])
        assertEquals(120_000L, day.totals[AppCurrency.USD])
    }

    @Test
    fun `filters`() {
        val income = ActivityGrouper.group(all, zone, ActivityFilter.INCOME).flatMap { it.items }
        assertEquals(listOf(salary), income.map { (it as ActivityItem.Entry).tx })

        val expenses = ActivityGrouper.group(all, zone, ActivityFilter.EXPENSES).flatMap { it.items }
        assertEquals(setOf(payment, transferFee, airtime), expenses.map { (it as ActivityItem.Entry).tx }.toSet())

        val transfers = ActivityGrouper.group(all, zone, ActivityFilter.TRANSFERS).flatMap { it.items }
        assertEquals(1, transfers.size)
        assertTrue(transfers[0] is ActivityItem.Transfer)
    }

    @Test
    fun `a transfer-only day has no totals`() {
        val day = ActivityGrouper.group(listOf(transferOut, transferIn), zone)[0]
        assertTrue(day.totals.isEmpty())
    }

    @Test
    fun `in a single account list only that account's leg is present`() {
        val momoOnly = all.filter { it.accountId == momo.id }
        val transfer = ActivityGrouper.group(momoOnly, zone)
            .flatMap { it.items }
            .filterIsInstance<ActivityItem.Transfer>()
            .single()
        assertEquals(transferOut, transfer.outLeg)
        assertNull(transfer.inLeg)
        assertEquals(transferOut, transfer.primary)
    }
}
