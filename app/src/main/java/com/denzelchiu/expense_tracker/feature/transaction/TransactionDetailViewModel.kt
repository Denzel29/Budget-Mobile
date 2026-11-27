package com.denzelchiu.expense_tracker.feature.transaction

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.denzelchiu.expense_tracker.data.repository.AccountRepository
import com.denzelchiu.expense_tracker.data.repository.CategoryRepository
import com.denzelchiu.expense_tracker.data.repository.TransactionRepository
import com.denzelchiu.expense_tracker.domain.AccountLabels
import com.denzelchiu.expense_tracker.domain.model.Category
import com.denzelchiu.expense_tracker.domain.model.Transaction
import com.denzelchiu.expense_tracker.domain.model.TxType
import com.denzelchiu.expense_tracker.navigation.NavArgs
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TransactionDetailUiState(
    val loading: Boolean = true,
    val transaction: Transaction? = null,
    /** For transfers and fees: both legs and the fee. Otherwise just [transaction]. */
    val group: List<Transaction> = emptyList(),
    val labels: Map<Long, String> = emptyMap(),
    val categories: List<Category> = emptyList(),
) {
    val outLeg: Transaction? get() = group.firstOrNull { it.type == TxType.TRANSFER_OUT }
    val inLeg: Transaction? get() = group.firstOrNull { it.type == TxType.TRANSFER_IN }
    val fee: Transaction? get() = group.firstOrNull { it.isFee }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TransactionDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val transactionRepository: TransactionRepository,
    accountRepository: AccountRepository,
    categoryRepository: CategoryRepository,
) : ViewModel() {

    val transactionId: Long = checkNotNull(savedStateHandle.get<Long>(NavArgs.TX_ID))

    val state: StateFlow<TransactionDetailUiState> = transactionRepository.observe(transactionId)
        .flatMapLatest { tx ->
            if (tx == null) {
                flowOf(TransactionDetailUiState(loading = false))
            } else {
                val groupId = tx.transferId ?: tx.feeForTransferId
                val group = if (groupId != null) transactionRepository.observeTransferGroup(groupId) else flowOf(listOf(tx))
                combine(group, accountRepository.observeAllAccounts(), categoryRepository.observeAll()) { rows, accounts, categories ->
                    TransactionDetailUiState(
                        loading = false,
                        transaction = tx,
                        group = rows,
                        labels = AccountLabels.of(accounts),
                        categories = categories,
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TransactionDetailUiState())

    fun setCategory(categoryId: Long?) {
        viewModelScope.launch { transactionRepository.setCategory(transactionId, categoryId) }
    }

    fun delete(onDone: () -> Unit) {
        val tx = state.value.transaction ?: return
        viewModelScope.launch {
            transactionRepository.delete(tx)
            onDone()
        }
    }
}
