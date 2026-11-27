package com.denzelchiu.expense_tracker.domain

import com.denzelchiu.expense_tracker.domain.model.Budget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BudgetPlannerTest {

    @Test
    fun `copies everything when the month has no plan`() {
        val previous = listOf(Budget(1, 120_000), Budget(2, 60_000))
        assertEquals(previous, BudgetPlanner.missingFrom(previous, current = emptyList()))
    }

    @Test
    fun `keeps amounts already set in the month`() {
        val previous = listOf(Budget(1, 120_000), Budget(2, 60_000))
        val current = listOf(Budget(1, 150_000))
        assertEquals(listOf(Budget(2, 60_000)), BudgetPlanner.missingFrom(previous, current))
    }

    @Test
    fun `copies nothing when the month already has every category`() {
        val previous = listOf(Budget(1, 120_000))
        assertTrue(BudgetPlanner.missingFrom(previous, listOf(Budget(1, 1))).isEmpty())
    }

    @Test
    fun `skips empty amounts`() {
        assertTrue(BudgetPlanner.missingFrom(listOf(Budget(1, 0)), emptyList()).isEmpty())
    }
}
