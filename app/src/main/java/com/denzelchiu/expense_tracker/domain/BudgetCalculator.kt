package com.denzelchiu.expense_tracker.domain

import com.denzelchiu.expense_tracker.core.money.AppCurrency
import com.denzelchiu.expense_tracker.domain.model.Budget
import com.denzelchiu.expense_tracker.domain.model.Category
import com.denzelchiu.expense_tracker.domain.model.CategoryType
import com.denzelchiu.expense_tracker.domain.model.Transaction
import com.denzelchiu.expense_tracker.domain.model.TxType

enum class BudgetStatus { OK, WARNING, OVER }

/** One planned top-level category with what has been spent so far. */
data class BudgetLine(
    val category: Category,
    val planned: Long,
    /** Spent in the category itself and all its subcategories. */
    val spent: Long,
) {
    val left: Long get() = planned - spent
    val percent: Int get() = BudgetCalculator.percent(spent, planned)
    val status: BudgetStatus get() = BudgetCalculator.status(spent, planned)
}

data class BudgetSummary(
    val lines: List<BudgetLine>,
    val totalPlanned: Long,
    /** Spent in planned categories only, so it compares fairly with [totalPlanned]. */
    val plannedSpent: Long,
    /** Spent in categories that have no planned amount, including uncategorized spending. */
    val unplannedSpent: Long,
    val expectedIncome: Long,
) {
    val totalSpent: Long get() = plannedSpent + unplannedSpent
    val left: Long get() = totalPlanned - plannedSpent
    val percent: Int get() = BudgetCalculator.percent(plannedSpent, totalPlanned)
    val status: BudgetStatus get() = BudgetCalculator.status(plannedSpent, totalPlanned)

    /** What is left of the expected income after planning, for the "Not planned yet" line. */
    val unplannedIncome: Long get() = expectedIncome - totalPlanned
}

/**
 * Planned against actual for one month. Only expenses count: transfers never do, income never
 * does, and transfer fees do because they are expenses (filed under Fees). Budgets are RWF, so
 * spending in other currencies is ignored.
 */
object BudgetCalculator {

    private val Transaction.isRwfExpense: Boolean
        get() = type == TxType.EXPENSE && currency == AppCurrency.RWF

    const val WARNING_PERCENT = 80
    const val LIMIT_PERCENT = 100

    fun status(spent: Long, planned: Long): BudgetStatus = when {
        planned <= 0 -> BudgetStatus.OK
        Math.multiplyExact(spent, 100L) >= Math.multiplyExact(planned, LIMIT_PERCENT.toLong()) -> BudgetStatus.OVER
        Math.multiplyExact(spent, 100L) >= Math.multiplyExact(planned, WARNING_PERCENT.toLong()) -> BudgetStatus.WARNING
        else -> BudgetStatus.OK
    }

    /** Whole percent spent, rounded down. 0 when nothing is planned. */
    fun percent(spent: Long, planned: Long): Int =
        if (planned <= 0) 0 else (Math.multiplyExact(spent, 100L) / planned).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()

    /** The top-level category that [categoryId] belongs to, or itself when it already is one. */
    fun rootOf(categoryId: Long, categories: Map<Long, Category>): Long {
        val category = categories[categoryId] ?: return categoryId
        return category.parentId ?: category.id
    }

    /** Spent per top-level expense category. Uncategorized spending is under the key null. */
    fun spentByRoot(transactions: List<Transaction>, categories: List<Category>): Map<Long?, Long> {
        val byId = categories.associateBy { it.id }
        val result = LinkedHashMap<Long?, Long>()
        transactions.filter { it.isRwfExpense }.forEach { tx ->
            val key = tx.categoryId?.let { rootOf(it, byId) }
            result[key] = Math.addExact(result[key] ?: 0L, tx.amount)
        }
        return result
    }

    /** Spent per category exactly as filed, without rolling subcategories up. */
    fun spentByCategory(transactions: List<Transaction>): Map<Long?, Long> {
        val result = LinkedHashMap<Long?, Long>()
        transactions.filter { it.isRwfExpense }.forEach { tx ->
            result[tx.categoryId] = Math.addExact(result[tx.categoryId] ?: 0L, tx.amount)
        }
        return result
    }

    fun summarize(
        categories: List<Category>,
        budgets: List<Budget>,
        monthTransactions: List<Transaction>,
        expectedIncome: Long,
    ): BudgetSummary {
        val byId = categories.associateBy { it.id }
        val spent = spentByRoot(monthTransactions, categories)
        val lines = budgets
            .filter { it.planned > 0 }
            .mapNotNull { budget ->
                val category = byId[budget.categoryId]?.takeIf { it.type == CategoryType.EXPENSE && !it.isSubcategory }
                category?.let { BudgetLine(it, budget.planned, spent[it.id] ?: 0L) }
            }
            .sortedWith(compareBy({ it.category.sortOrder }, { it.category.id }))
        val plannedIds = lines.map { it.category.id }.toSet()
        val plannedSpent = lines.fold(0L) { a, l -> Math.addExact(a, l.spent) }
        val unplanned = spent.filterKeys { it == null || it !in plannedIds }.values.fold(0L) { a, v -> Math.addExact(a, v) }
        return BudgetSummary(
            lines = lines,
            totalPlanned = lines.fold(0L) { a, l -> Math.addExact(a, l.planned) },
            plannedSpent = plannedSpent,
            unplannedSpent = unplanned,
            expectedIncome = expectedIncome,
        )
    }
}
