package com.denzelchiu.expense_tracker.data.repository

import com.denzelchiu.expense_tracker.data.db.DefaultCategories
import com.denzelchiu.expense_tracker.data.db.TransactionDao
import com.denzelchiu.expense_tracker.data.db.TransactionEntity
import com.denzelchiu.expense_tracker.data.db.toDomain
import com.denzelchiu.expense_tracker.data.db.toEntity
import com.denzelchiu.expense_tracker.domain.TransferPlan
import com.denzelchiu.expense_tracker.domain.model.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepository @Inject constructor(
    private val dao: TransactionDao,
    private val clock: Clock,
) {
    fun observeAll(): Flow<List<Transaction>> = dao.observeAll().map { it.toDomain() }

    fun observeForAccount(accountId: Long): Flow<List<Transaction>> =
        dao.observeForAccount(accountId).map { it.toDomain() }

    fun observeBetween(from: Instant, to: Instant): Flow<List<Transaction>> =
        dao.observeBetween(from.toEpochMilli(), to.toEpochMilli()).map { it.toDomain() }

    fun observe(id: Long): Flow<Transaction?> = dao.observe(id).map { it?.toDomain() }

    fun observeTransferGroup(transferId: String): Flow<List<Transaction>> =
        dao.observeTransferGroup(transferId).map { it.toDomain() }

    suspend fun get(id: Long): Transaction? = dao.get(id)?.toDomain()

    suspend fun getTransferGroup(transferId: String): List<Transaction> =
        dao.getTransferGroup(transferId).toDomain()

    /** Saves an expense or income. Inserts when [Transaction.id] is 0. */
    suspend fun saveEntry(transaction: Transaction): Long {
        require(!transaction.type.isTransferLeg) { "Use saveTransfer for transfers" }
        val now = clock.millis()
        if (transaction.id == 0L) return dao.insert(transaction.toEntity(createdAt = now, updatedAt = now))
        val createdAt = dao.get(transaction.id)?.createdAt ?: now
        dao.update(transaction.toEntity(createdAt = createdAt, updatedAt = now))
        return transaction.id
    }

    /** Changes only the category of one transaction. Transfer legs never have a category. */
    suspend fun setCategory(id: Long, categoryId: Long?) {
        val tx = dao.get(id) ?: return
        if (tx.transferId != null) return
        dao.setCategory(id, categoryId, clock.millis())
    }

    /** Saves both legs and the fee of a transfer together. */
    suspend fun saveTransfer(plan: TransferPlan) {
        val now = clock.millis()
        val created = dao.getTransferGroup(plan.transferId).associate { it.id to it.createdAt }
        val rows = plan.rows.map { row ->
            // Transfer fees are expenses filed under Fees, so they count in reports and budgets.
            val filed = if (row.isFee && row.categoryId == null) row.copy(categoryId = DefaultCategories.FEES_ID) else row
            filed.toEntity(createdAt = created[row.id] ?: now, updatedAt = now)
        }
        dao.saveTransferGroup(plan.transferId, rows)
    }

    /** Deleting a transfer leg deletes the whole transfer and its fee. Deleting a fee removes only the fee. */
    suspend fun delete(transaction: Transaction) {
        val transferId = transaction.transferId
        if (transferId != null) dao.deleteTransferGroup(transferId) else dao.deleteById(transaction.id)
    }

    private fun List<TransactionEntity>.toDomain() = map { it.toDomain() }
}
