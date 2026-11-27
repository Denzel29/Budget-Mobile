package com.denzelchiu.expense_tracker.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.denzelchiu.expense_tracker.core.money.AppCurrency
import com.denzelchiu.expense_tracker.domain.model.AccountType
import com.denzelchiu.expense_tracker.domain.model.TxSource
import com.denzelchiu.expense_tracker.domain.model.TxType

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: AccountType,
    val currency: AppCurrency,
    val openingBalanceMinor: Long,
    val sortOrder: Int,
    val archived: Boolean = false,
    val createdAt: Long,
)

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index("accountId"),
        Index("occurredAt"),
        Index("transferId"),
        Index("feeForTransferId"),
    ],
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: Long,
    val type: TxType,
    /** Always positive, in minor units. */
    val amountMinor: Long,
    val currency: AppCurrency,
    /** Epoch milliseconds. */
    val occurredAt: Long,
    val counterparty: String?,
    val note: String?,
    val categoryId: Long?,
    val transferId: String?,
    val feeForTransferId: String?,
    val source: TxSource,
    val externalRef: String?,
    val createdAt: Long,
    val updatedAt: Long,
)

/** Result row of the per-account, per-type sum used for balances. */
data class TypeTotalRow(
    val accountId: Long,
    val type: TxType,
    val total: Long,
)
