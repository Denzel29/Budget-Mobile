package com.denzelchiu.expense_tracker.feature.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.denzelchiu.expense_tracker.data.repository.BudgetRepository
import com.denzelchiu.expense_tracker.data.repository.CategoryRepository
import com.denzelchiu.expense_tracker.data.repository.TransactionRepository
import com.denzelchiu.expense_tracker.domain.BudgetCalculator
import com.denzelchiu.expense_tracker.domain.BudgetPlanner
import com.denzelchiu.expense_tracker.domain.BudgetSummary
import com.denzelchiu.expense_tracker.domain.MonthlySummary
import com.denzelchiu.expense_tracker.domain.model.Category
import com.denzelchiu.expense_tracker.domain.model.CategoryType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.YearMonth
import javax.inject.Inject

data class BudgetUiState(
    val month: YearMonth,
    val isCurrentMonth: Boolean = true,
    val summary: BudgetSummary = BudgetSummary(emptyList(), 0, 0, 0, 0),
    /** Active top-level expense categories that have no planned amount yet. */
    val unplanned: List<Category> = emptyList(),
    /** True when last month has categories this month doesn't. */
    val canCopy: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class BudgetViewModel @Inject constructor(
    categoryRepository: CategoryRepository,
    private val budgetRepository: BudgetRepository,
    transactionRepository: TransactionRepository,
    private val clock: Clock,
) : ViewModel() {

    private val currentMonth = YearMonth.now(clock)
    private val month = MutableStateFlow(currentMonth)

    val state: StateFlow<BudgetUiState> = month
        .flatMapLatest { m ->
            val range = MonthlySummary.range(m, clock.zone)
            combine(
                categoryRepository.observeAll(),
                budgetRepository.observeBudgets(m),
                budgetRepository.observeExpectedIncome(m),
                transactionRepository.observeBetween(range.first, range.second),
                budgetRepository.observeBudgets(m.minusMonths(1)),
            ) { categories, budgets, income, transactions, previous ->
                val summary = BudgetCalculator.summarize(categories, budgets, transactions, income)
                val plannedIds = summary.lines.map { it.category.id }.toSet()
                BudgetUiState(
                    month = m,
                    isCurrentMonth = m == currentMonth,
                    summary = summary,
                    unplanned = categories.filter {
                        it.type == CategoryType.EXPENSE && !it.isSubcategory && !it.archived && it.id !in plannedIds
                    },
                    canCopy = BudgetPlanner.missingFrom(previous, budgets).isNotEmpty() ||
                        (income == 0L && previous.isNotEmpty()),
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BudgetUiState(month = currentMonth))

    fun previousMonth() = month.update { it.minusMonths(1) }

    fun nextMonth() = month.update { it.plusMonths(1) }

    fun setPlanned(categoryId: Long, minor: Long) {
        viewModelScope.launch { budgetRepository.setPlanned(month.value, categoryId, minor) }
    }

    fun removePlanned(categoryId: Long) = setPlanned(categoryId, 0)

    fun setExpectedIncome(minor: Long) {
        viewModelScope.launch { budgetRepository.setExpectedIncome(month.value, minor) }
    }

    fun copyPreviousMonth() {
        viewModelScope.launch { budgetRepository.copyPreviousMonth(month.value) }
    }
}
