package com.denzelchiu.expense_tracker.domain

import com.denzelchiu.expense_tracker.core.money.AppCurrency
import com.denzelchiu.expense_tracker.domain.model.Account
import com.denzelchiu.expense_tracker.domain.model.AccountWithBalance
import com.denzelchiu.expense_tracker.domain.model.TxType

/** The summed amount of one transaction type in one account. */
data class TypeTotal(val accountId: Long, val type: TxType, val total: Long)

/** Balance = opening balance + money in - money out. Balances are always calculated, never stored. */
object BalanceCalculator {

    fun balance(openingBalance: Long, totals: List<TypeTotal>): Long =
        totals.fold(openingBalance) { acc, t -> Math.addExact(acc, t.type.signed(t.total)) }

    fun withBalances(accounts: List<Account>, totals: List<TypeTotal>): List<AccountWithBalance> {
        val byAccount = totals.groupBy { it.accountId }
        return accounts.map { AccountWithBalance(it, balance(it.openingBalance, byAccount[it.id].orEmpty())) }
    }

    /** Total balance per currency. Currencies are never added together. Ordered as [AppCurrency.entries]. */
    fun totalsByCurrency(accounts: List<AccountWithBalance>): Map<AppCurrency, Long> {
        val result = LinkedHashMap<AppCurrency, Long>()
        AppCurrency.entries.forEach { currency ->
            val matching = accounts.filter { it.account.currency == currency }
            if (matching.isNotEmpty()) {
                result[currency] = matching.fold(0L) { acc, a -> Math.addExact(acc, a.balance) }
            }
        }
        return result
    }
}
