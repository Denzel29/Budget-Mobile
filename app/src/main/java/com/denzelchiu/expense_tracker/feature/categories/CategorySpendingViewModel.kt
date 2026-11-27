package com.denzelchiu.expense_tracker.feature.categories

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.denzelchiu.expense_tracker.core.money.AppCurrency
import com.denzelchiu.expense_tracker.data.repository.AccountRepository
import com.denzelchiu.expense_tracker.data.repository.BudgetRepository
import com.denzelchiu.expense_tracker.data.repository.CategoryRepository
import com.denzelchiu.expense_tracker.data.repository.TransactionRepository
import com.denzelchiu.expense_tracker.domain.AccountLabels
import com.denzelchiu.expense_tracker.domain.BudgetCalculator
import com.denzelchiu.expense_tracker.domain.BudgetStatus
import com.denzelchiu.expense_tracker.domain.MonthlySummary
import com.denzelchiu.expense_tracker.domain.model.Category
import com.denzelchiu.expense_tracker.domain.model.Transaction
import com.denzelchiu.expense_tracker.domain.model.TxType
import com.denzelchiu.expense_tracker.navigation.NavArgs
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.Clock
import java.time.YearMonth
import javax.inject.Inject

data class CategorySpendingUiState(
    val loading: Boolean = true,
    val month: YearMonth,
    val category: Category? = null,
    /** 0 when this category has no budget this month. */
    val planned: Long = 0,
    /** Spent in the category and its subcategories this month, RWF. */
    val spent: Long = 0,
    /** Subcategories with spending, largest first. */
    val bySub: List<Pair<Category, Long>> = emptyList(),
    /** Spent in the category itself, not in a subcategory. */
    val own: Long = 0,
    val recent: List<Transaction> = emptyList(),
    val labels: Map<Long, String> = emptyMap(),
) {
    val percent: Int get() = BudgetCalculator.percent(spent, planned)
    val status: BudgetStatus get() = BudgetCalculator.status(spent, planned)
    val left: Long get() = planned - spent
}

@HiltViewModel
class CategorySpendingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    categoryRepository: CategoryRepository,
    budgetRepository: BudgetRepository,
    transactionRepository: TransactionRepository,
    accountRepository: AccountRepository,
    clock: Clock,
) : ViewModel() {

    private val categoryId: Long = checkNotNull(savedStateHandle.get<Long>(NavArgs.CATEGORY_ID))
    private val month = YearMonth.now(clock)
    private val range = MonthlySummary.range(month, clock.zone)

    val state: StateFlow<CategorySpendingUiState> = combine(
        categoryRepository.observeAll(),
        budgetRepository.observeBudgets(month),
        transactionRepository.observeBetween(range.first, range.second),
        accountRepository.observeAllAccounts(),
    ) { categories, budgets, monthTransactions, accounts ->
        val byId = categories.associateBy { it.id }
        val category = byId[categoryId]
        if (category == null) {
            CategorySpendingUiState(loading = false, month = month)
        } else {
            val inCategory = monthTransactions.filter {
                it.type == TxType.EXPENSE && it.currency == AppCurrency.RWF &&
                    it.categoryId != null && BudgetCalculator.rootOf(it.categoryId, byId) == category.id
            }
            val spentBy = BudgetCalculator.spentByCategory(inCategory)
            val subs = categories
                .filter { it.parentId == category.id }
                .mapNotNull { sub -> spentBy[sub.id]?.takeIf { it > 0 }?.let { sub to it } }
                .sortedByDescending { it.second }
            CategorySpendingUiState(
                loading = false,
                month = month,
                category = category,
                planned = budgets.firstOrNull { it.categoryId == category.id }?.planned ?: 0L,
                spent = spentBy.values.sum(),
                bySub = subs,
                own = spentBy[category.id] ?: 0L,
                recent = inCategory.take(RECENT_COUNT),
                labels = AccountLabels.of(accounts),
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CategorySpendingUiState(month = month))

    private companion object {
        const val RECENT_COUNT = 8
    }
}
