package com.denzelchiu.expense_tracker.data

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.denzelchiu.expense_tracker.data.db.DefaultCategories
import com.denzelchiu.expense_tracker.data.db.ExpenseDatabase
import com.denzelchiu.expense_tracker.data.db.MIGRATION_1_2
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Opens a real version 1 database, migrates it, and checks the data and the new tables. */
@RunWith(AndroidJUnit4::class)
class MigrationTest {

    private val dbName = "migration-test"

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), ExpenseDatabase::class.java)

    @Test
    fun migrate1To2KeepsDataAddsCategoriesAndFilesFeesUnderFees() {
        helper.createDatabase(dbName, 1).apply {
            execSQL(
                "INSERT INTO accounts (id, name, type, currency, openingBalanceMinor, sortOrder, archived, createdAt) " +
                    "VALUES (1, 'MTN Mobile Money', 'MOBILE_MONEY', 'RWF', 100000, 0, 0, 1)",
            )
            execSQL(
                "INSERT INTO accounts (id, name, type, currency, openingBalanceMinor, sortOrder, archived, createdAt) " +
                    "VALUES (2, 'Ecobank Rwanda', 'BANK', 'USD', 0, 1, 0, 1)",
            )
            // An expense, a transfer fee and the two transfer legs, as Phase 1 wrote them (no categories).
            val columns = "id, accountId, type, amountMinor, currency, occurredAt, counterparty, note, categoryId, " +
                "transferId, feeForTransferId, source, externalRef, createdAt, updatedAt"
            execSQL("INSERT INTO transactions ($columns) VALUES (1, 1, 'EXPENSE', 15000, 'RWF', 10, 'Simba', NULL, NULL, NULL, NULL, 'MANUAL', NULL, 1, 1)")
            execSQL("INSERT INTO transactions ($columns) VALUES (2, 1, 'EXPENSE', 100, 'RWF', 20, NULL, NULL, NULL, NULL, 't1', 'MANUAL', NULL, 1, 1)")
            execSQL("INSERT INTO transactions ($columns) VALUES (3, 1, 'TRANSFER_OUT', 14500, 'RWF', 20, NULL, NULL, NULL, 't1', NULL, 'MANUAL', NULL, 1, 1)")
            execSQL("INSERT INTO transactions ($columns) VALUES (4, 2, 'TRANSFER_IN', 1000, 'USD', 20, NULL, NULL, NULL, 't1', NULL, 'MANUAL', NULL, 1, 1)")
            close()
        }

        val db = helper.runMigrationsAndValidate(dbName, 2, true, MIGRATION_1_2)

        // Existing data is untouched.
        db.query("SELECT COUNT(*) FROM accounts").use {
            it.moveToFirst()
            assertEquals(2, it.getInt(0))
        }
        db.query("SELECT openingBalanceMinor FROM accounts WHERE id = 1").use {
            it.moveToFirst()
            assertEquals(100_000L, it.getLong(0))
        }
        db.query("SELECT COUNT(*) FROM transactions").use {
            it.moveToFirst()
            assertEquals(4, it.getInt(0))
        }

        // Defaults were created: 11 expense, 5 income and 11 subcategories.
        db.query("SELECT COUNT(*) FROM categories").use {
            it.moveToFirst()
            assertEquals(27, it.getInt(0))
        }
        db.query("SELECT name FROM categories WHERE id = ${DefaultCategories.FEES_ID}").use {
            it.moveToFirst()
            assertEquals("Fees", it.getString(0))
        }
        db.query("SELECT COUNT(*) FROM categories WHERE parentId = 1").use {
            it.moveToFirst()
            assertEquals(3, it.getInt(0))
        }

        // Only the fee moved to Fees; the plain expense and the transfer legs stay uncategorized.
        db.query("SELECT id, categoryId FROM transactions ORDER BY id").use {
            val result = LinkedHashMap<Long, Long?>()
            while (it.moveToNext()) result[it.getLong(0)] = if (it.isNull(1)) null else it.getLong(1)
            assertEquals(
                mapOf<Long, Long?>(1L to null, 2L to DefaultCategories.FEES_ID, 3L to null, 4L to null),
                result,
            )
        }

        // The new budget tables exist and accept rows, and the unique index is enforced.
        db.execSQL("INSERT INTO budgets (month, categoryId, plannedMinor) VALUES ('2026-11', 1, 120000)")
        db.execSQL("INSERT INTO month_plans (month, expectedIncomeMinor) VALUES ('2026-11', 480000)")
        var duplicateRejected = false
        try {
            db.execSQL("INSERT INTO budgets (month, categoryId, plannedMinor) VALUES ('2026-11', 1, 5)")
        } catch (e: android.database.sqlite.SQLiteConstraintException) {
            duplicateRejected = true
        }
        assertTrue("A month can plan a category only once", duplicateRejected)
    }
}
