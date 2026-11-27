package com.denzelchiu.expense_tracker.domain

import com.denzelchiu.expense_tracker.core.money.AppCurrency
import com.denzelchiu.expense_tracker.domain.model.Account
import com.denzelchiu.expense_tracker.domain.model.AccountType
import com.denzelchiu.expense_tracker.domain.model.Transaction
import com.denzelchiu.expense_tracker.domain.model.TxType
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

internal object TestData {
    val zone: ZoneId = ZoneId.of("Africa/Kigali")

    val momo = Account(id = 1, name = "MTN Mobile Money", type = AccountType.MOBILE_MONEY, currency = AppCurrency.RWF)
    val ecobankRwf = Account(id = 2, name = "Ecobank Rwanda", type = AccountType.BANK, currency = AppCurrency.RWF)
    val ecobankUsd = Account(id = 3, name = "Ecobank Rwanda", type = AccountType.BANK, currency = AppCurrency.USD)

    fun at(text: String): Instant = LocalDateTime.parse(text).atZone(zone).toInstant()

    private var nextId = 100L

    fun tx(
        type: TxType,
        amount: Long,
        account: Account = momo,
        time: String = "2026-11-27T10:00",
        transferId: String? = null,
        feeFor: String? = null,
        categoryId: Long? = null,
        id: Long = nextId++,
    ) = Transaction(
        id = id,
        accountId = account.id,
        type = type,
        amount = amount,
        currency = account.currency,
        occurredAt = at(time),
        transferId = transferId,
        feeForTransferId = feeFor,
        categoryId = categoryId,
    )
}
