package com.denzelchiu.expense_tracker.data.repository

import com.denzelchiu.expense_tracker.data.db.BudgetDao
import com.denzelchiu.expense_tracker.data.db.BudgetEntity
import com.denzelchiu.expense_tracker.data.db.MonthPlanEntity
import com.denzelchiu.expense_tracker.data.db.toDomain
import com.denzelchiu.expense_tracker.domain.BudgetPlanner
import com.denzelchiu.expense_tracker.domain.model.Budget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Singleton

/** Budgets are always in RWF. Months are stored as "yyyy-MM". */
@Singleton
class BudgetRepository @Inject constructor(
    private val dao: BudgetDao,
) {
    fun observeBudgets(month: YearMonth): Flow<List<Budget>> =
        dao.observeMonth(month.toString()).map { rows -> rows.map { it.toDomain() } }

    fun observeExpectedIncome(month: YearMonth): Flow<Long> =
        dao.observePlan(month.toString()).map { it?.expectedIncomeMinor ?: 0L }

    /** Sets the planned amount for a category. An amount of 0 or less removes it from the plan. */
    suspend fun setPlanned(month: YearMonth, categoryId: Long, planned: Long) =
        dao.setPlanned(month.toString(), categoryId, planned)

    suspend fun setExpectedIncome(month: YearMonth, amount: Long) =
        dao.upsertPlan(MonthPlanEntity(month = month.toString(), expectedIncomeMinor = amount.coerceAtLeast(0)))

    /**
     * Copies last month's plan into [month]. Categories that already have an amount keep it, and
     * the expected income is copied only when [month] has none. Returns how many budgets were added.
     */
    suspend fun copyPreviousMonth(month: YearMonth): Int {
        val previous = month.minusMonths(1).toString()
        val key = month.toString()
        val toAdd = BudgetPlanner.missingFrom(
            previous = dao.getMonth(previous).map { it.toDomain() },
            current = dao.getMonth(key).map { it.toDomain() },
        )
        dao.insertAll(toAdd.map { BudgetEntity(month = key, categoryId = it.categoryId, plannedMinor = it.planned) })
        val previousIncome = dao.getPlan(previous)?.expectedIncomeMinor ?: 0L
        val currentIncome = dao.getPlan(key)?.expectedIncomeMinor ?: 0L
        if (currentIncome == 0L && previousIncome > 0) {
            dao.upsertPlan(MonthPlanEntity(month = key, expectedIncomeMinor = previousIncome))
        }
        return toAdd.size
    }
}
