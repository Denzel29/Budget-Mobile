package com.denzelchiu.expense_tracker.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Query("SELECT * FROM accounts WHERE archived = 0 ORDER BY sortOrder, id")
    fun observeActive(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts ORDER BY sortOrder, id")
    fun observeAll(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts WHERE id = :id")
    suspend fun get(id: Long): AccountEntity?

    @Query("SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM accounts")
    suspend fun nextSortOrder(): Int

    @Insert
    suspend fun insert(account: AccountEntity): Long

    @Update
    suspend fun update(account: AccountEntity)

    @Delete
    suspend fun delete(account: AccountEntity)
}

@Dao
abstract class TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY occurredAt DESC, id DESC")
    abstract fun observeAll(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE accountId = :accountId ORDER BY occurredAt DESC, id DESC")
    abstract fun observeForAccount(accountId: Long): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE occurredAt >= :from AND occurredAt < :to ORDER BY occurredAt DESC, id DESC")
    abstract fun observeBetween(from: Long, to: Long): Flow<List<TransactionEntity>>

    @Query("SELECT accountId, type, SUM(amountMinor) AS total FROM transactions GROUP BY accountId, type")
    abstract fun observeTypeTotals(): Flow<List<TypeTotalRow>>

    @Query("SELECT * FROM transactions WHERE id = :id")
    abstract suspend fun get(id: Long): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE id = :id")
    abstract fun observe(id: Long): Flow<TransactionEntity?>

    @Query("SELECT * FROM transactions WHERE transferId = :transferId OR feeForTransferId = :transferId")
    abstract suspend fun getTransferGroup(transferId: String): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE transferId = :transferId OR feeForTransferId = :transferId")
    abstract fun observeTransferGroup(transferId: String): Flow<List<TransactionEntity>>

    @Query("SELECT COUNT(*) FROM transactions WHERE accountId = :accountId")
    abstract suspend fun countForAccount(accountId: Long): Int

    @Query("UPDATE transactions SET categoryId = :categoryId, updatedAt = :now WHERE id = :id")
    abstract suspend fun setCategory(id: Long, categoryId: Long?, now: Long)

    @Insert
    abstract suspend fun insert(transaction: TransactionEntity): Long

    @Update
    abstract suspend fun update(transaction: TransactionEntity)

    @Upsert
    abstract suspend fun upsertAll(transactions: List<TransactionEntity>)

    @Query("DELETE FROM transactions WHERE id = :id")
    abstract suspend fun deleteById(id: Long)

    @Query("DELETE FROM transactions WHERE transferId = :transferId OR feeForTransferId = :transferId")
    abstract suspend fun deleteTransferGroup(transferId: String)

    @Query(
        "DELETE FROM transactions WHERE (transferId = :transferId OR feeForTransferId = :transferId) " +
            "AND id NOT IN (:keepIds)",
    )
    abstract suspend fun deleteTransferGroupExcept(transferId: String, keepIds: List<Long>)

    /**
     * Saves a transfer's legs and fee in one database transaction. Rows of the same transfer that
     * aren't in [rows] (for example a removed fee) are deleted.
     */
    @Transaction
    open suspend fun saveTransferGroup(transferId: String, rows: List<TransactionEntity>) {
        val keep = rows.map { it.id }.filter { it != 0L }
        if (keep.isEmpty()) deleteTransferGroup(transferId) else deleteTransferGroupExcept(transferId, keep)
        upsertAll(rows)
    }
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY type, sortOrder, id")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun get(id: Long): CategoryEntity?

    @Query("SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM categories WHERE type = :type AND parentId IS :parentId")
    suspend fun nextSortOrder(type: String, parentId: Long?): Int

    @Query("SELECT COUNT(*) FROM transactions WHERE categoryId = :id")
    suspend fun countTransactions(id: Long): Int

    @Query("SELECT COUNT(*) FROM categories WHERE parentId = :id")
    suspend fun countChildren(id: Long): Int

    @Query("SELECT COUNT(*) FROM budgets WHERE categoryId = :id")
    suspend fun countBudgets(id: Long): Int

    @Insert
    suspend fun insert(category: CategoryEntity): Long

    @Update
    suspend fun update(category: CategoryEntity)

    @Query("UPDATE categories SET archived = 1 WHERE id = :id OR parentId = :id")
    suspend fun archiveWithChildren(id: Long)

    @Query("UPDATE categories SET archived = 0 WHERE parentId = :parentId")
    suspend fun unarchiveChildren(parentId: Long)

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
abstract class BudgetDao {
    @Query("SELECT * FROM budgets WHERE month = :month")
    abstract fun observeMonth(month: String): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets WHERE month = :month")
    abstract suspend fun getMonth(month: String): List<BudgetEntity>

    @Query("SELECT * FROM month_plans WHERE month = :month")
    abstract suspend fun getPlan(month: String): MonthPlanEntity?

    @Query("SELECT * FROM month_plans WHERE month = :month")
    abstract fun observePlan(month: String): Flow<MonthPlanEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun upsertPlan(plan: MonthPlanEntity)

    @Query("DELETE FROM budgets WHERE month = :month AND categoryId = :categoryId")
    abstract suspend fun delete(month: String, categoryId: Long)

    @Query("UPDATE budgets SET plannedMinor = :planned WHERE month = :month AND categoryId = :categoryId")
    abstract suspend fun updatePlanned(month: String, categoryId: Long, planned: Long): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertAll(budgets: List<BudgetEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insert(budget: BudgetEntity): Long

    @Transaction
    open suspend fun setPlanned(month: String, categoryId: Long, planned: Long) {
        if (planned <= 0) {
            delete(month, categoryId)
        } else if (updatePlanned(month, categoryId, planned) == 0) {
            insert(BudgetEntity(month = month, categoryId = categoryId, plannedMinor = planned))
        }
    }
}
