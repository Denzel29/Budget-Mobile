package com.denzelchiu.expense_tracker.data.repository

import com.denzelchiu.expense_tracker.data.db.AccountDao
import com.denzelchiu.expense_tracker.data.db.AccountEntity
import com.denzelchiu.expense_tracker.data.db.TransactionDao
import com.denzelchiu.expense_tracker.data.db.toDomain
import com.denzelchiu.expense_tracker.domain.BalanceCalculator
import com.denzelchiu.expense_tracker.domain.model.Account
import com.denzelchiu.expense_tracker.domain.model.AccountWithBalance
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.Clock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccountRepository @Inject constructor(
    private val accountDao: AccountDao,
    private val transactionDao: TransactionDao,
    private val clock: Clock,
) {
    /** Active accounts with their live balances. */
    fun observeAccountsWithBalance(): Flow<List<AccountWithBalance>> =
        combine(accountDao.observeActive(), transactionDao.observeTypeTotals()) { accounts, totals ->
            BalanceCalculator.withBalances(accounts.map { it.toDomain() }, totals.map { it.toDomain() })
        }

    fun observeAccount(id: Long): Flow<AccountWithBalance?> =
        observeAccountsWithBalance().map { list -> list.firstOrNull { it.account.id == id } }

    /** Every account, including archived ones, for labelling old transactions. */
    fun observeAllAccounts(): Flow<List<Account>> =
        accountDao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun get(id: Long): Account? = accountDao.get(id)?.toDomain()

    suspend fun hasTransactions(id: Long): Boolean = transactionDao.countForAccount(id) > 0

    /** Inserts when [Account.id] is 0, otherwise updates. The currency can't change once transactions exist. */
    suspend fun save(account: Account): Long {
        if (account.id == 0L) {
            return accountDao.insert(
                AccountEntity(
                    name = account.name.trim(),
                    type = account.type,
                    currency = account.currency,
                    openingBalanceMinor = account.openingBalance,
                    sortOrder = accountDao.nextSortOrder(),
                    createdAt = clock.millis(),
                ),
            )
        }
        val existing = checkNotNull(accountDao.get(account.id)) { "Account ${account.id} not found" }
        val currency = if (hasTransactions(account.id)) existing.currency else account.currency
        accountDao.update(
            existing.copy(
                name = account.name.trim(),
                type = account.type,
                currency = currency,
                openingBalanceMinor = account.openingBalance,
            ),
        )
        return account.id
    }

    /** Deletes an account that has no transactions. Returns false if it has any. */
    suspend fun delete(id: Long): Boolean {
        if (hasTransactions(id)) return false
        val existing = accountDao.get(id) ?: return true
        accountDao.delete(existing)
        return true
    }
}
