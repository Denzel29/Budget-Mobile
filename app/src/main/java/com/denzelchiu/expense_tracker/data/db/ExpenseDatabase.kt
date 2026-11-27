package com.denzelchiu.expense_tracker.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.denzelchiu.expense_tracker.core.money.AppCurrency
import com.denzelchiu.expense_tracker.domain.model.AccountType
import com.denzelchiu.expense_tracker.domain.model.CategoryType
import java.time.Clock

@Database(
    entities = [
        AccountEntity::class,
        TransactionEntity::class,
        CategoryEntity::class,
        BudgetEntity::class,
        MonthPlanEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class ExpenseDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun budgetDao(): BudgetDao

    companion object {
        const val NAME = "expense.db"
    }
}

/** The accounts created on first launch. Opening balances start at 0 and are edited by the user. */
object DefaultAccounts {
    data class Seed(val name: String, val type: AccountType, val currency: AppCurrency)

    val seeds = listOf(
        Seed("MTN Mobile Money", AccountType.MOBILE_MONEY, AppCurrency.RWF),
        Seed("Ecobank Rwanda", AccountType.BANK, AppCurrency.RWF),
        Seed("Ecobank Rwanda", AccountType.BANK, AppCurrency.USD),
    )

    fun insertInto(db: SupportSQLiteDatabase, now: Long) {
        seeds.forEachIndexed { index, seed ->
            db.execSQL(
                "INSERT INTO accounts (name, type, currency, openingBalanceMinor, sortOrder, archived, createdAt) " +
                    "VALUES (?, ?, ?, 0, ?, 0, ?)",
                arrayOf<Any?>(seed.name, seed.type.name, seed.currency.name, index, now),
            )
        }
    }
}

/** Seeds the default accounts when the database file is first created. */
class SeedCallback(private val clock: Clock) : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        DefaultAccounts.insertInto(db, clock.millis())
        DefaultCategories.insertInto(db, clock.millis())
    }
}

/**
 * The categories created on first launch (and by the version 2 migration). IDs are fixed so that
 * transfer fees can always be filed under [FEES_ID]. Subcategories start at 20.
 */
object DefaultCategories {
    const val FEES_ID = 11L

    private data class Seed(val id: Long, val name: String, val type: CategoryType, val icon: String, val parentId: Long? = null)

    private val seeds = listOf(
        Seed(1, "Food & Dining", CategoryType.EXPENSE, "food"),
        Seed(2, "Transport", CategoryType.EXPENSE, "transport"),
        Seed(3, "Airtime", CategoryType.EXPENSE, "airtime"),
        Seed(4, "Rent", CategoryType.EXPENSE, "rent"),
        Seed(5, "Shopping", CategoryType.EXPENSE, "shopping"),
        Seed(6, "Utilities", CategoryType.EXPENSE, "utilities"),
        Seed(7, "Health", CategoryType.EXPENSE, "health"),
        Seed(8, "Hobbies", CategoryType.EXPENSE, "hobbies"),
        Seed(9, "Entertainment", CategoryType.EXPENSE, "entertainment"),
        Seed(10, "Education", CategoryType.EXPENSE, "education"),
        Seed(FEES_ID, "Fees", CategoryType.EXPENSE, "fees"),
        Seed(12, "Salary", CategoryType.INCOME, "salary"),
        Seed(13, "Business", CategoryType.INCOME, "business"),
        Seed(14, "Gift", CategoryType.INCOME, "gift"),
        Seed(15, "Refund", CategoryType.INCOME, "refund"),
        Seed(16, "Other income", CategoryType.INCOME, "other_income"),
        Seed(20, "Groceries", CategoryType.EXPENSE, "groceries", parentId = 1),
        Seed(21, "Restaurants", CategoryType.EXPENSE, "restaurant", parentId = 1),
        Seed(22, "Coffee & snacks", CategoryType.EXPENSE, "coffee", parentId = 1),
        Seed(23, "Moto", CategoryType.EXPENSE, "moto", parentId = 2),
        Seed(24, "Bus", CategoryType.EXPENSE, "bus", parentId = 2),
        Seed(25, "Fuel", CategoryType.EXPENSE, "fuel", parentId = 2),
        Seed(26, "Clothes", CategoryType.EXPENSE, "clothes", parentId = 5),
        Seed(27, "Household", CategoryType.EXPENSE, "household", parentId = 5),
        Seed(28, "Electricity", CategoryType.EXPENSE, "electricity", parentId = 6),
        Seed(29, "Water", CategoryType.EXPENSE, "water", parentId = 6),
        Seed(30, "Internet", CategoryType.EXPENSE, "internet", parentId = 6),
    )

    fun insertInto(db: SupportSQLiteDatabase, now: Long) {
        seeds.forEachIndexed { index, seed ->
            db.execSQL(
                "INSERT INTO categories (id, name, type, iconKey, parentId, sortOrder, archived, createdAt) " +
                    "VALUES (?, ?, ?, ?, ?, ?, 0, ?)",
                arrayOf<Any?>(seed.id, seed.name, seed.type.name, seed.icon, seed.parentId, index, now),
            )
        }
    }
}

/** Adds categories, budgets and month plans, and files existing transfer fees under Fees. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `categories` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`name` TEXT NOT NULL, `type` TEXT NOT NULL, `iconKey` TEXT NOT NULL, `parentId` INTEGER, " +
                "`sortOrder` INTEGER NOT NULL, `archived` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL)",
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_categories_parentId` ON `categories` (`parentId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_categories_type` ON `categories` (`type`)")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `budgets` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`month` TEXT NOT NULL, `categoryId` INTEGER NOT NULL, `plannedMinor` INTEGER NOT NULL)",
        )
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_budgets_month_categoryId` ON `budgets` (`month`, `categoryId`)")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `month_plans` (`month` TEXT NOT NULL, " +
                "`expectedIncomeMinor` INTEGER NOT NULL, PRIMARY KEY(`month`))",
        )
        DefaultCategories.insertInto(db, System.currentTimeMillis())
        db.execSQL(
            "UPDATE transactions SET categoryId = ${DefaultCategories.FEES_ID} " +
                "WHERE feeForTransferId IS NOT NULL AND categoryId IS NULL",
        )
    }
}
