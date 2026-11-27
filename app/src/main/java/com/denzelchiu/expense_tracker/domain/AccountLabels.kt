package com.denzelchiu.expense_tracker.domain

import com.denzelchiu.expense_tracker.domain.model.Account

/** Short display names. Accounts that share a name get the currency added, e.g. "Ecobank Rwanda USD". */
object AccountLabels {
    fun of(accounts: List<Account>): Map<Long, String> {
        val counts = accounts.groupingBy { it.name.trim().lowercase() }.eachCount()
        return accounts.associate { account ->
            val shared = (counts[account.name.trim().lowercase()] ?: 0) > 1
            account.id to if (shared) "${account.name} ${account.currency.code}" else account.name
        }
    }
}
