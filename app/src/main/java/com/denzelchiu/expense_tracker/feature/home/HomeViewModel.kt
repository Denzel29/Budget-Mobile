package com.denzelchiu.expense_tracker.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.denzelchiu.expense_tracker.core.money.AppCurrency
import com.denzelchiu.expense_tracker.data.repository.AccountRepository
import com.denzelchiu.expense_tracker.data.repository.BudgetRepository
import com.denzelchiu.expense_tracker.data.repository.CategoryRepository
import com.denzelchiu.expense_tracker.data.repository.TransactionRepository
import com.denzelchiu.expense_tracker.domain.AccountLabels
import com.denzelchiu.expense_tracker.domain.BudgetCalculator
import com.denzelchiu.expense_tracker.domain.BudgetSummary
import com.denzelchiu.expense_tracker.domain.FlowTotals
import com.denzelchiu.expense_tracker.domain.MonthlySummary
import com.denzelchiu.expense_tracker.domain.model.AccountWithBalance
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.Clock
import java.time.YearMonth
import javax.inject.Inject

data class HomeUiState(
    val month: YearMonth,
    /** RWF only. Budgets and these totals never include USD. */
    val spent: Long = 0,
    val income: Long = 0,
    val accounts: List<AccountWithBalance> = emptyList(),
    val labels: Map<Long, String> = emptyMap(),
    /** This month's plan against actual. Has no lines until a budget is set. */
    val budget: BudgetSummary = BudgetSummary(emptyList(), 0, 0, 0, 0),
) {
    val hasBudget: Boolean get() = budget.lines.isNotEmpty()
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    accountRepository: AccountRepository,
    transactionRepository: TransactionRepository,
    categoryRepository: CategoryRepository,
    budgetRepository: BudgetRepository,
    clock: Clock,
) : ViewModel() {

    private val month = YearMonth.now(clock)
    private val range = MonthlySummary.range(month, clock.zone)

    val state: StateFlow<HomeUiState> = combine(
        accountRepository.observeAccountsWithBalance(),
        transactionRepository.observeBetween(range.first, range.second),
        categoryRepository.observeAll(),
        budgetRepository.observeBudgets(month),
        budgetRepository.observeExpectedIncome(month),
    ) { accounts, monthTransactions, categories, budgets, expectedIncome ->
        val rwf = MonthlySummary.calculate(monthTransactions)[AppCurrency.RWF] ?: FlowTotals()
        HomeUiState(
            month = month,
            spent = rwf.spending,
            income = rwf.income,
            accounts = accounts,
            labels = AccountLabels.of(accounts.map { it.account }),
            budget = BudgetCalculator.summarize(categories, budgets, monthTransactions, expectedIncome),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState(month = month))
}
