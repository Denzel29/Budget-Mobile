package com.denzelchiu.expense_tracker.feature.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.denzelchiu.expense_tracker.data.repository.AccountRepository
import com.denzelchiu.expense_tracker.data.repository.TransactionRepository
import com.denzelchiu.expense_tracker.domain.AccountLabels
import com.denzelchiu.expense_tracker.domain.ActivityFilter
import com.denzelchiu.expense_tracker.domain.ActivityGrouper
import com.denzelchiu.expense_tracker.domain.DayGroup
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

data class ActivityUiState(
    val loading: Boolean = true,
    val filter: ActivityFilter = ActivityFilter.ALL,
    val groups: List<DayGroup> = emptyList(),
    val labels: Map<Long, String> = emptyMap(),
    val hasAnyTransactions: Boolean = false,
    val today: LocalDate = LocalDate.now(),
)

@HiltViewModel
class ActivityViewModel @Inject constructor(
    transactionRepository: TransactionRepository,
    accountRepository: AccountRepository,
    private val clock: Clock,
) : ViewModel() {

    private val filter = MutableStateFlow(ActivityFilter.ALL)

    val state: StateFlow<ActivityUiState> = combine(
        transactionRepository.observeAll(),
        accountRepository.observeAllAccounts(),
        filter,
    ) { transactions, accounts, selected ->
        ActivityUiState(
            loading = false,
            filter = selected,
            groups = ActivityGrouper.group(transactions, clock.zone, selected),
            labels = AccountLabels.of(accounts),
            hasAnyTransactions = transactions.isNotEmpty(),
            today = LocalDate.now(clock),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ActivityUiState())

    fun setFilter(value: ActivityFilter) {
        filter.value = value
    }
}
