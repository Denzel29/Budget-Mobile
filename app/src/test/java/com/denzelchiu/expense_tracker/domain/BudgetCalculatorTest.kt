package com.denzelchiu.expense_tracker.domain

import com.denzelchiu.expense_tracker.domain.TestData.ecobankRwf
import com.denzelchiu.expense_tracker.domain.TestData.ecobankUsd
import com.denzelchiu.expense_tracker.domain.TestData.momo
import com.denzelchiu.expense_tracker.domain.TestData.tx
import com.denzelchiu.expense_tracker.domain.model.Budget
import com.denzelchiu.expense_tracker.domain.model.Category
import com.denzelchiu.expense_tracker.domain.model.CategoryType
import com.denzelchiu.expense_tracker.domain.model.TxType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BudgetCalculatorTest {

    private val food = Category(id = 1, name = "Food & Dining", type = CategoryType.EXPENSE, iconKey = "food", sortOrder = 0)
    private val groceries = Category(id = 20, name = "Groceries", type = CategoryType.EXPENSE, iconKey = "groceries", parentId = 1)
    private val coffee = Category(id = 22, name = "Coffee", type = CategoryType.EXPENSE, iconKey = "coffee", parentId = 1)
    private val transport = Category(id = 2, name = "Transport", type = CategoryType.EXPENSE, iconKey = "transport", sortOrder = 1)
    private val airtime = Category(id = 3, name = "Airtime", type = CategoryType.EXPENSE, iconKey = "airtime", sortOrder = 2)
    private val fees = Category(id = 11, name = "Fees", type = CategoryType.EXPENSE, iconKey = "fees", sortOrder = 3)
    private val salary = Category(id = 12, name = "Salary", type = CategoryType.INCOME, iconKey = "salary")
    private val categories = listOf(food, groceries, coffee, transport, airtime, fees, salary)

    @Test
    fun `status is ok below 80 percent, warning from 80, over from 100`() {
        assertEquals(BudgetStatus.OK, BudgetCalculator.status(spent = 79_999, planned = 100_000))
        assertEquals(BudgetStatus.WARNING, BudgetCalculator.status(spent = 80_000, planned = 100_000))
        assertEquals(BudgetStatus.WARNING, BudgetCalculator.status(spent = 99_999, planned = 100_000))
        assertEquals(BudgetStatus.OVER, BudgetCalculator.status(spent = 100_000, planned = 100_000))
        assertEquals(BudgetStatus.OVER, BudgetCalculator.status(spent = 150_000, planned = 100_000))
    }

    @Test
    fun `nothing planned is never an alert and has no percent`() {
        assertEquals(BudgetStatus.OK, BudgetCalculator.status(spent = 5_000, planned = 0))
        assertEquals(0, BudgetCalculator.percent(spent = 5_000, planned = 0))
    }

    @Test
    fun `percent rounds down`() {
        assertEquals(70, BudgetCalculator.percent(spent = 85_000, planned = 120_000))
        assertEquals(106, BudgetCalculator.percent(spent = 32_000, planned = 30_000))
    }

    @Test
    fun `subcategory spending rolls up into its parent`() {
        val txs = listOf(
            tx(TxType.EXPENSE, 12_400, momo, categoryId = groceries.id),
            tx(TxType.EXPENSE, 8_500, momo, categoryId = coffee.id),
            tx(TxType.EXPENSE, 4_000, momo, categoryId = food.id),
        )
        val summary = BudgetCalculator.summarize(categories, listOf(Budget(food.id, 120_000)), txs, expectedIncome = 0)
        assertEquals(1, summary.lines.size)
        assertEquals(24_900, summary.lines.single().spent)
        assertEquals(95_100, summary.lines.single().left)
    }

    @Test
    fun `transfers never count toward a budget`() {
        val txs = listOf(
            tx(TxType.EXPENSE, 10_000, momo, categoryId = food.id),
            tx(TxType.TRANSFER_OUT, 200_000, momo, transferId = "t1", categoryId = food.id),
            tx(TxType.TRANSFER_IN, 200_000, ecobankRwf, transferId = "t1", categoryId = food.id),
        )
        val summary = BudgetCalculator.summarize(categories, listOf(Budget(food.id, 100_000)), txs, expectedIncome = 0)
        assertEquals(10_000, summary.plannedSpent)
        assertEquals(0, summary.unplannedSpent)
    }

    @Test
    fun `income does not count as spending`() {
        val txs = listOf(
            tx(TxType.INCOME, 480_000, ecobankRwf, categoryId = salary.id),
            tx(TxType.EXPENSE, 30_000, momo, categoryId = airtime.id),
        )
        val summary = BudgetCalculator.summarize(categories, listOf(Budget(airtime.id, 30_000)), txs, expectedIncome = 480_000)
        assertEquals(30_000, summary.totalSpent)
        assertEquals(BudgetStatus.OVER, summary.lines.single().status)
    }

    @Test
    fun `transfer fees count as spending in the Fees category`() {
        val txs = listOf(
            tx(TxType.EXPENSE, 250, momo, feeFor = "t1", categoryId = fees.id),
            tx(TxType.TRANSFER_OUT, 50_000, momo, transferId = "t1"),
            tx(TxType.TRANSFER_IN, 50_000, ecobankRwf, transferId = "t1"),
        )
        val summary = BudgetCalculator.summarize(categories, listOf(Budget(fees.id, 2_000)), txs, expectedIncome = 0)
        assertEquals(250, summary.lines.single().spent)
    }

    @Test
    fun `spending outside planned categories and uncategorized spending is reported separately`() {
        val txs = listOf(
            tx(TxType.EXPENSE, 20_000, momo, categoryId = food.id),
            tx(TxType.EXPENSE, 7_000, momo, categoryId = transport.id),
            tx(TxType.EXPENSE, 3_000, momo, categoryId = null),
        )
        val summary = BudgetCalculator.summarize(categories, listOf(Budget(food.id, 100_000)), txs, expectedIncome = 480_000)
        assertEquals(20_000, summary.plannedSpent)
        assertEquals(10_000, summary.unplannedSpent)
        assertEquals(30_000, summary.totalSpent)
        assertEquals(80_000, summary.left)
        assertEquals(380_000, summary.unplannedIncome)
    }

    @Test
    fun `spending in other currencies is ignored`() {
        val txs = listOf(
            tx(TxType.EXPENSE, 12_000, ecobankUsd, categoryId = food.id),
            tx(TxType.EXPENSE, 5_000, momo, categoryId = food.id),
        )
        val summary = BudgetCalculator.summarize(categories, listOf(Budget(food.id, 100_000)), txs, expectedIncome = 0)
        assertEquals(5_000, summary.plannedSpent)
    }

    @Test
    fun `lines follow category order and skip empty or unknown budgets`() {
        val budgets = listOf(
            Budget(airtime.id, 30_000),
            Budget(food.id, 120_000),
            Budget(transport.id, 0),
            Budget(groceries.id, 50_000),
            Budget(salary.id, 10_000),
            Budget(999, 10_000),
        )
        val summary = BudgetCalculator.summarize(categories, budgets, emptyList(), expectedIncome = 0)
        assertEquals(listOf("Food & Dining", "Airtime"), summary.lines.map { it.category.name })
        assertEquals(150_000, summary.totalPlanned)
        assertTrue(summary.lines.all { it.spent == 0L })
    }

    @Test
    fun `spent by category keeps subcategories apart`() {
        val txs = listOf(
            tx(TxType.EXPENSE, 12_400, momo, categoryId = groceries.id),
            tx(TxType.EXPENSE, 8_500, momo, categoryId = coffee.id),
            tx(TxType.EXPENSE, 1_000, momo, categoryId = groceries.id),
        )
        val result = BudgetCalculator.spentByCategory(txs)
        assertEquals(13_400L, result[groceries.id])
        assertEquals(8_500L, result[coffee.id])
    }
}
