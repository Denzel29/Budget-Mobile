package com.denzelchiu.expense_tracker.data.db

import com.denzelchiu.expense_tracker.domain.TypeTotal
import com.denzelchiu.expense_tracker.domain.model.Account
import com.denzelchiu.expense_tracker.domain.model.Budget
import com.denzelchiu.expense_tracker.domain.model.Category
import com.denzelchiu.expense_tracker.domain.model.Transaction
import java.time.Instant

fun AccountEntity.toDomain() = Account(
    id = id,
    name = name,
    type = type,
    currency = currency,
    openingBalance = openingBalanceMinor,
    sortOrder = sortOrder,
    archived = archived,
)

fun TransactionEntity.toDomain() = Transaction(
    id = id,
    accountId = accountId,
    type = type,
    amount = amountMinor,
    currency = currency,
    occurredAt = Instant.ofEpochMilli(occurredAt),
    counterparty = counterparty,
    note = note,
    categoryId = categoryId,
    transferId = transferId,
    feeForTransferId = feeForTransferId,
    source = source,
    externalRef = externalRef,
)

fun Transaction.toEntity(createdAt: Long, updatedAt: Long) = TransactionEntity(
    id = id,
    accountId = accountId,
    type = type,
    amountMinor = amount,
    currency = currency,
    occurredAt = occurredAt.toEpochMilli(),
    counterparty = counterparty,
    note = note,
    categoryId = categoryId,
    transferId = transferId,
    feeForTransferId = feeForTransferId,
    source = source,
    externalRef = externalRef,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun TypeTotalRow.toDomain() = TypeTotal(accountId = accountId, type = type, total = total)

fun CategoryEntity.toDomain() = Category(
    id = id,
    name = name,
    type = type,
    iconKey = iconKey,
    parentId = parentId,
    sortOrder = sortOrder,
    archived = archived,
)

fun BudgetEntity.toDomain() = Budget(categoryId = categoryId, planned = plannedMinor)
