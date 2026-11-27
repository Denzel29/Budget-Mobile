package com.denzelchiu.expense_tracker.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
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
