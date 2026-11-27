package com.denzelchiu.expense_tracker.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.denzelchiu.expense_tracker.core.money.AppCurrency
import com.denzelchiu.expense_tracker.domain.model.AccountType
import java.time.Clock

@Database(
    entities = [AccountEntity::class, TransactionEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class ExpenseDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun transactionDao(): TransactionDao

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
    }
}
