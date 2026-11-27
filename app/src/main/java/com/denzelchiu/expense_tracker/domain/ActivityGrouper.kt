package com.denzelchiu.expense_tracker.domain

import com.denzelchiu.expense_tracker.core.money.AppCurrency
import com.denzelchiu.expense_tracker.domain.model.Transaction
import com.denzelchiu.expense_tracker.domain.model.TxType
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** One row in the Activity list. */
sealed interface ActivityItem {
    val time: Instant
    val sortId: Long
    val key: String

    /** An expense, income or fee. */
    data class Entry(val tx: Transaction) : ActivityItem {
        override val time: Instant get() = tx.occurredAt
        override val sortId: Long get() = tx.id
        override val key: String get() = "t${tx.id}"
    }

    /** A transfer shown as one row. In a single account's list only one leg is present. */
    data class Transfer(
        val transferId: String,
        val outLeg: Transaction?,
        val inLeg: Transaction?,
    ) : ActivityItem {
        val primary: Transaction get() = outLeg ?: inLeg ?: error("Transfer without legs")
        override val time: Instant get() = primary.occurredAt
        override val sortId: Long get() = primary.id
        override val key: String get() = "x$transferId"
    }
}

/** A day in the Activity list. [totals] is income minus spending per currency; transfers are left out. */
data class DayGroup(
    val date: LocalDate,
    val items: List<ActivityItem>,
    val totals: Map<AppCurrency, Long>,
)

enum class ActivityFilter { ALL, INCOME, EXPENSES, TRANSFERS }

object ActivityGrouper {

    fun items(transactions: List<Transaction>): List<ActivityItem> {
        val (legs, entries) = transactions.partition { it.type.isTransferLeg && it.transferId != null }
        val transfers = legs.groupBy { it.transferId!! }.map { (id, group) ->
            ActivityItem.Transfer(
                transferId = id,
                outLeg = group.firstOrNull { it.type == TxType.TRANSFER_OUT },
                inLeg = group.firstOrNull { it.type == TxType.TRANSFER_IN },
            )
        }
        return entries.map { ActivityItem.Entry(it) } + transfers
    }

    fun group(
        transactions: List<Transaction>,
        zone: ZoneId,
        filter: ActivityFilter = ActivityFilter.ALL,
    ): List<DayGroup> =
        items(transactions)
            .filter { matches(it, filter) }
            .sortedWith(compareByDescending<ActivityItem> { it.time }.thenByDescending { it.sortId })
            .groupBy { it.time.atZone(zone).toLocalDate() }
            .map { (date, items) -> DayGroup(date, items, totals(items)) }

    fun totals(items: List<ActivityItem>): Map<AppCurrency, Long> {
        val entries = items.filterIsInstance<ActivityItem.Entry>()
            .map { it.tx }
            .filterNot { it.type.isTransferLeg }
        val result = LinkedHashMap<AppCurrency, Long>()
        AppCurrency.entries.forEach { currency ->
            val matching = entries.filter { it.currency == currency }
            if (matching.isNotEmpty()) {
                result[currency] = matching.fold(0L) { acc, tx -> Math.addExact(acc, tx.signedAmount) }
            }
        }
        return result
    }

    private fun matches(item: ActivityItem, filter: ActivityFilter): Boolean = when (filter) {
        ActivityFilter.ALL -> true
        ActivityFilter.INCOME -> item is ActivityItem.Entry && item.tx.type == TxType.INCOME
        ActivityFilter.EXPENSES -> item is ActivityItem.Entry && item.tx.type == TxType.EXPENSE
        ActivityFilter.TRANSFERS -> item is ActivityItem.Transfer
    }
}
