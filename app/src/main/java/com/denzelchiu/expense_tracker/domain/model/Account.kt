package com.denzelchiu.expense_tracker.domain.model

import com.denzelchiu.expense_tracker.core.money.AppCurrency

enum class AccountType { MOBILE_MONEY, BANK, CASH }

data class Account(
    val id: Long = 0,
    val name: String,
    val type: AccountType,
    val currency: AppCurrency,
    /** Balance in minor units before the first recorded transaction. */
    val openingBalance: Long = 0,
    val sortOrder: Int = 0,
    val archived: Boolean = false,
)

data class AccountWithBalance(
    val account: Account,
    val balance: Long,
)
