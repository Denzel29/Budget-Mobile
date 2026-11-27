package com.denzelchiu.expense_tracker.domain

import com.denzelchiu.expense_tracker.domain.model.Budget

object BudgetPlanner {

    /** The budgets in [previous] for categories that [current] doesn't have yet. */
    fun missingFrom(previous: List<Budget>, current: List<Budget>): List<Budget> {
        val have = current.map { it.categoryId }.toSet()
        return previous.filter { it.categoryId !in have && it.planned > 0 }
    }
}
