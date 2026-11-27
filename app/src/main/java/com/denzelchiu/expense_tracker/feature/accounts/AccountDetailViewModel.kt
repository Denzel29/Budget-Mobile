package com.denzelchiu.expense_tracker.feature.accounts

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.denzelchiu.expense_tracker.data.repository.AccountRepository
import com.denzelchiu.expense_tracker.data.repository.TransactionRepository
import com.denzelchiu.expense_tracker.domain.AccountLabels
import com.denzelchiu.expense_tracker.domain.ActivityGrouper
import com.denzelchiu.expense_tracker.domain.DayGroup
import com.denzelchiu.expense_tracker.domain.model.AccountWithBalance
import com.denzelchiu.expense_tracker.navigation.NavArgs
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

data class AccountDetailUiState(
    val loading: Boolean = true,
    val account: AccountWithBalance? = null,
    val label: String = "",
    val groups: List<DayGroup> = emptyList(),
    val labels: Map<Long, String> = emptyMap(),
    val today: LocalDate = LocalDate.now(),
)

@HiltViewModel
class AccountDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    accountRepository: AccountRepository,
    transactionRepository: TransactionRepository,
    clock: Clock,
) : ViewModel() {
    val accountId: Long = checkNotNull(savedStateHandle.get<Long>(NavArgs.ACCOUNT_ID))

    val state: StateFlow<AccountDetailUiState> = combine(
        accountRepository.observeAccount(accountId),
        accountRepository.observeAllAccounts(),
        transactionRepository.observeForAccount(accountId),
    ) { account, allAccounts, transactions ->
        val labels = AccountLabels.of(allAccounts)
        AccountDetailUiState(
            loading = false,
            account = account,
            label = labels[accountId].orEmpty(),
            groups = ActivityGrouper.group(transactions, clock.zone),
            labels = labels,
            today = LocalDate.now(clock),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccountDetailUiState())
}
