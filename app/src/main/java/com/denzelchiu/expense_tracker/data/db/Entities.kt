package com.denzelchiu.expense_tracker.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.denzelchiu.expense_tracker.core.money.AppCurrency
import com.denzelchiu.expense_tracker.domain.model.AccountType
import com.denzelchiu.expense_tracker.domain.model.CategoryType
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

@Entity(
    tableName = "categories",
    indices = [Index("parentId"), Index("type")],
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: CategoryType,
    val iconKey: String,
    val parentId: Long?,
    val sortOrder: Int,
    val archived: Boolean = false,
    val createdAt: Long,
)

/** One planned amount for a top-level expense category in a month. [month] is "yyyy-MM". */
@Entity(
    tableName = "budgets",
    indices = [Index(value = ["month", "categoryId"], unique = true)],
)
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val month: String,
    val categoryId: Long,
    val plannedMinor: Long,
)

/** The income the user expects in a month. [month] is "yyyy-MM". */
@Entity(tableName = "month_plans")
data class MonthPlanEntity(
    @PrimaryKey val month: String,
    val expectedIncomeMinor: Long,
)
