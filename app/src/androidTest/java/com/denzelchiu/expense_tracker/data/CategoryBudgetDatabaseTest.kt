package com.denzelchiu.expense_tracker.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.denzelchiu.expense_tracker.data.db.DefaultCategories
import com.denzelchiu.expense_tracker.data.db.ExpenseDatabase
import com.denzelchiu.expense_tracker.data.db.SeedCallback
import com.denzelchiu.expense_tracker.data.repository.AccountRepository
import com.denzelchiu.expense_tracker.data.repository.BudgetRepository
import com.denzelchiu.expense_tracker.data.repository.CategoryRepository
import com.denzelchiu.expense_tracker.data.repository.RemoveResult
import com.denzelchiu.expense_tracker.data.repository.TransactionRepository
import com.denzelchiu.expense_tracker.domain.TransferBuilder
import com.denzelchiu.expense_tracker.domain.TransferRequest
import com.denzelchiu.expense_tracker.domain.TransferResult
import com.denzelchiu.expense_tracker.domain.model.Budget
import com.denzelchiu.expense_tracker.domain.model.Category
import com.denzelchiu.expense_tracker.domain.model.CategoryType
import com.denzelchiu.expense_tracker.domain.model.Transaction
import com.denzelchiu.expense_tracker.domain.model.TxType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId

/** Categories and budgets against an in-memory database on a device or emulator. */
@RunWith(AndroidJUnit4::class)
class CategoryBudgetDatabaseTest {

    private val clock = Clock.fixed(Instant.parse("2026-11-27T10:00:00Z"), ZoneId.of("Africa/Kigali"))
    private lateinit var db: ExpenseDatabase
    private lateinit var categories: CategoryRepository
    private lateinit var budgets: BudgetRepository
    private lateinit var transactions: TransactionRepository
    private lateinit var accounts: AccountRepository
    private val november = YearMonth.of(2026, 11)
    private val december = YearMonth.of(2026, 12)

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), ExpenseDatabase::class.java)
            .addCallback(SeedCallback(clock))
            .build()
        categories = CategoryRepository(db.categoryDao(), clock)
        budgets = BudgetRepository(db.budgetDao())
        transactions = TransactionRepository(db.transactionDao(), clock)
        accounts = AccountRepository(db.accountDao(), db.transactionDao(), clock)
    }

    @After
    fun tearDown() = db.close()

    private suspend fun food() = categories.observeAll().first().first { it.name == "Food & Dining" }

    private suspend fun expenseOn(category: Long?) {
        val momo = accounts.observeAccountsWithBalance().first().first().account
        transactions.saveEntry(
            Transaction(
                accountId = momo.id,
                type = TxType.EXPENSE,
                amount = 5_000,
                currency = momo.currency,
                occurredAt = clock.instant(),
                categoryId = category,
            ),
        )
    }

    @Test
    fun seedsDefaultCategoriesWithSubcategories() = runTest {
        val all = categories.observeAll().first()
        assertEquals(11, all.count { it.type == CategoryType.EXPENSE && !it.isSubcategory })
        assertEquals(5, all.count { it.type == CategoryType.INCOME })
        assertEquals(3, all.count { it.parentId == food().id })
        assertEquals("Fees", all.first { it.id == DefaultCategories.FEES_ID }.name)
    }

    @Test
    fun transferFeeIsFiledUnderFees() = runTest {
        val (momo, ecobank) = accounts.observeAccountsWithBalance().first().map { it.account }
        val builder = TransferBuilder { "t1" }
        val plan = (builder.build(TransferRequest(momo, ecobank, 50_000, null, 250, clock.instant(), null)) as TransferResult.Ok).plan
        transactions.saveTransfer(plan)

        val group = transactions.getTransferGroup("t1")
        assertEquals(DefaultCategories.FEES_ID, group.first { it.isFee }.categoryId)
        assertTrue(group.filter { it.type.isTransferLeg }.all { it.categoryId == null })
    }

    @Test
    fun transferLegsCantBeCategorized() = runTest {
        val (momo, ecobank) = accounts.observeAccountsWithBalance().first().map { it.account }
        val plan = (TransferBuilder { "t2" }.build(TransferRequest(momo, ecobank, 1_000, null, 0, clock.instant(), null)) as TransferResult.Ok).plan
        transactions.saveTransfer(plan)
        val leg = transactions.getTransferGroup("t2").first()
        transactions.setCategory(leg.id, food().id)
        assertNull(transactions.get(leg.id)!!.categoryId)
    }

    @Test
    fun unusedCategoryIsDeletedAndUsedOneIsArchived() = runTest {
        val unused = categories.save(Category(name = "Gym", type = CategoryType.EXPENSE, iconKey = "fitness"))
        assertEquals(RemoveResult.DELETED, categories.remove(unused))
        assertNull(categories.get(unused))

        val used = categories.save(Category(name = "Pets", type = CategoryType.EXPENSE, iconKey = "pets"))
        expenseOn(used)
        assertEquals(RemoveResult.ARCHIVED, categories.remove(used))
        assertTrue(categories.get(used)!!.archived)
    }

    @Test
    fun archivingAParentArchivesItsSubcategoriesAndRestoreBringsThemBack() = runTest {
        val parent = food()
        assertEquals(RemoveResult.ARCHIVED, categories.remove(parent.id))
        val all = categories.observeAll().first()
        assertTrue(all.filter { it.parentId == parent.id }.all { it.archived })

        val groceries = all.first { it.name == "Groceries" }
        categories.restore(groceries.id)
        val restored = categories.observeAll().first()
        assertFalse(restored.first { it.id == groceries.id }.archived)
        // Restoring a subcategory also restores its archived parent.
        assertFalse(restored.first { it.id == parent.id }.archived)
    }

    @Test
    fun restoringAParentBringsAllItsSubcategoriesBack() = runTest {
        val parent = food()
        categories.remove(parent.id)
        assertTrue(categories.observeAll().first().filter { it.parentId == parent.id }.all { it.archived })

        categories.restore(parent.id)
        val after = categories.observeAll().first()
        assertFalse(after.first { it.id == parent.id }.archived)
        assertEquals(3, after.count { it.parentId == parent.id && !it.archived })
    }

    @Test
    fun feesCategoryCantBeRemoved() = runTest {
        assertFalse(categories.canRemove(DefaultCategories.FEES_ID))
        try {
            categories.remove(DefaultCategories.FEES_ID)
            fail("Expected the Fees category to be protected")
        } catch (e: IllegalArgumentException) {
            assertNotNull(e)
        }
    }

    @Test
    fun subcategoryNeedsATopLevelParentOfTheSameType() = runTest {
        val groceries = categories.observeAll().first().first { it.name == "Groceries" }
        val salary = categories.observeAll().first().first { it.name == "Salary" }
        try {
            categories.save(Category(name = "Deep", type = CategoryType.EXPENSE, iconKey = "other", parentId = groceries.id))
            fail("A subcategory can't have a subcategory")
        } catch (e: IllegalArgumentException) {
            assertNotNull(e)
        }
        try {
            categories.save(Category(name = "Mixed", type = CategoryType.EXPENSE, iconKey = "other", parentId = salary.id))
            fail("A subcategory must have the parent's type")
        } catch (e: IllegalArgumentException) {
            assertNotNull(e)
        }
        val ok = categories.save(Category(name = "Bakery", type = CategoryType.EXPENSE, iconKey = "food", parentId = food().id))
        assertEquals(food().id, categories.get(ok)!!.parentId)
    }

    @Test
    fun plannedAmountIsSetUpdatedAndRemoved() = runTest {
        val id = food().id
        budgets.setPlanned(november, id, 120_000)
        assertEquals(listOf(Budget(id, 120_000)), budgets.observeBudgets(november).first())

        budgets.setPlanned(november, id, 90_000)
        assertEquals(listOf(Budget(id, 90_000)), budgets.observeBudgets(november).first())

        budgets.setPlanned(november, id, 0)
        assertTrue(budgets.observeBudgets(november).first().isEmpty())
        // Other months are untouched.
        assertTrue(budgets.observeBudgets(december).first().isEmpty())
    }

    @Test
    fun copyPreviousMonthFillsGapsKeepsAmountsAndCopiesIncomeOnce() = runTest {
        val all = categories.observeAll().first()
        val foodId = food().id
        val transportId = all.first { it.name == "Transport" }.id
        budgets.setPlanned(november, foodId, 120_000)
        budgets.setPlanned(november, transportId, 60_000)
        budgets.setExpectedIncome(november, 480_000)
        budgets.setPlanned(december, foodId, 150_000)

        assertEquals(1, budgets.copyPreviousMonth(december))
        val copied = budgets.observeBudgets(december).first().associate { it.categoryId to it.planned }
        assertEquals(mapOf(foodId to 150_000L, transportId to 60_000L), copied)
        assertEquals(480_000L, budgets.observeExpectedIncome(december).first())

        // Running it again adds nothing and doesn't overwrite a changed income.
        budgets.setExpectedIncome(december, 500_000)
        assertEquals(0, budgets.copyPreviousMonth(december))
        assertEquals(500_000L, budgets.observeExpectedIncome(december).first())
    }

    @Test
    fun deletingACategoryThatHasABudgetArchivesIt() = runTest {
        val id = categories.save(Category(name = "Holiday", type = CategoryType.EXPENSE, iconKey = "travel"))
        budgets.setPlanned(november, id, 40_000)
        assertEquals(RemoveResult.ARCHIVED, categories.remove(id))
    }
}
