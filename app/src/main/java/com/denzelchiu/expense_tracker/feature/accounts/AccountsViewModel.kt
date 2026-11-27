package com.denzelchiu.expense_tracker.feature.accounts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.denzelchiu.expense_tracker.core.money.AppCurrency
import com.denzelchiu.expense_tracker.data.repository.AccountRepository
import com.denzelchiu.expense_tracker.domain.AccountLabels
import com.denzelchiu.expense_tracker.domain.BalanceCalculator
import com.denzelchiu.expense_tracker.domain.model.AccountWithBalance
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class AccountsUiState(
    val accounts: List<AccountWithBalance> = emptyList(),
    val labels: Map<Long, String> = emptyMap(),
    val totals: Map<AppCurrency, Long> = emptyMap(),
)

@HiltViewModel
class AccountsViewModel @Inject constructor(
    accountRepository: AccountRepository,
) : ViewModel() {
    val state: StateFlow<AccountsUiState> = accountRepository.observeAccountsWithBalance()
        .map { accounts ->
            AccountsUiState(
                accounts = accounts,
                labels = AccountLabels.of(accounts.map { it.account }),
                totals = BalanceCalculator.totalsByCurrency(accounts),
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccountsUiState())
}
