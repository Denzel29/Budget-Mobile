package com.denzelchiu.expense_tracker.domain

import com.denzelchiu.expense_tracker.core.money.AppCurrency
import com.denzelchiu.expense_tracker.domain.model.Transaction
import com.denzelchiu.expense_tracker.domain.model.TxType
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId

data class FlowTotals(val income: Long = 0, val spending: Long = 0)

/** Income and spending per currency. Transfers are left out; fees count as spending. */
object MonthlySummary {

    fun calculate(transactions: List<Transaction>): Map<AppCurrency, FlowTotals> {
        val result = LinkedHashMap<AppCurrency, FlowTotals>()
        AppCurrency.entries.forEach { currency ->
            val matching = transactions.filter { it.currency == currency && !it.type.isTransferLeg }
            if (matching.isNotEmpty()) {
                result[currency] = FlowTotals(
                    income = matching.filter { it.type == TxType.INCOME }.fold(0L) { a, t -> Math.addExact(a, t.amount) },
                    spending = matching.filter { it.type == TxType.EXPENSE }.fold(0L) { a, t -> Math.addExact(a, t.amount) },
                )
            }
        }
        return result
    }

    /** Start (inclusive) and end (exclusive) of [month] in [zone]. */
    fun range(month: YearMonth, zone: ZoneId): Pair<Instant, Instant> =
        month.atDay(1).atStartOfDay(zone).toInstant() to
            month.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant()
}
