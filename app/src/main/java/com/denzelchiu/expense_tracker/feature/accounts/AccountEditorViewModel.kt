package com.denzelchiu.expense_tracker.feature.accounts

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.denzelchiu.expense_tracker.core.money.AppCurrency
import com.denzelchiu.expense_tracker.core.money.MoneyFormatter
import com.denzelchiu.expense_tracker.core.money.MoneyParser
import com.denzelchiu.expense_tracker.data.repository.AccountRepository
import com.denzelchiu.expense_tracker.domain.model.Account
import com.denzelchiu.expense_tracker.domain.model.AccountType
import com.denzelchiu.expense_tracker.navigation.NavArgs
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AccountEditorUiState(
    val loading: Boolean = true,
    val isEditing: Boolean = false,
    val name: String = "",
    val type: AccountType = AccountType.MOBILE_MONEY,
    val currency: AppCurrency = AppCurrency.RWF,
    val openingBalance: String = "",
    /** The currency can't change once the account has transactions. */
    val currencyLocked: Boolean = false,
    val canDelete: Boolean = false,
    val nameError: Boolean = false,
    val openingError: Boolean = false,
    val done: Boolean = false,
)

@HiltViewModel
class AccountEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: AccountRepository,
) : ViewModel() {

    private val accountId: Long = savedStateHandle.get<Long>(NavArgs.ACCOUNT_ID) ?: -1L
    private var original: Account? = null

    private val _state = MutableStateFlow(AccountEditorUiState())
    val state: StateFlow<AccountEditorUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val account = if (accountId > 0) repository.get(accountId) else null
            original = account
            if (account == null) {
                _state.update { it.copy(loading = false) }
            } else {
                val locked = repository.hasTransactions(account.id)
                _state.update {
                    it.copy(
                        loading = false,
                        isEditing = true,
                        name = account.name,
                        type = account.type,
                        currency = account.currency,
                        openingBalance = MoneyFormatter.toInput(account.openingBalance, account.currency),
                        currencyLocked = locked,
                        canDelete = !locked,
                    )
                }
            }
        }
    }

    fun setName(value: String) = _state.update { it.copy(name = value, nameError = false) }

    fun setType(value: AccountType) = _state.update { it.copy(type = value) }

    fun setCurrency(value: AppCurrency) = _state.update {
        if (it.currencyLocked) it else it.copy(currency = value, openingError = false)
    }

    fun setOpeningBalance(value: String) = _state.update {
        it.copy(openingBalance = value.filter { c -> c in '0'..'9' || c == '.' || c == ',' }, openingError = false)
    }

    fun save() {
        val s = _state.value
        val nameError = s.name.isBlank()
        val opening = when (val r = MoneyParser.parse(s.openingBalance, s.currency)) {
            is MoneyParser.Result.Ok -> r.minor
            MoneyParser.Result.Empty -> 0L
            else -> null
        }
        if (nameError || opening == null) {
            _state.update { it.copy(nameError = nameError, openingError = opening == null) }
            return
        }
        val base = original
        val account = Account(
            id = base?.id ?: 0,
            name = s.name.trim(),
            type = s.type,
            currency = s.currency,
            openingBalance = opening,
            sortOrder = base?.sortOrder ?: 0,
            archived = base?.archived ?: false,
        )
        viewModelScope.launch {
            repository.save(account)
            _state.update { it.copy(done = true) }
        }
    }

    fun delete() {
        val id = original?.id ?: return
        viewModelScope.launch {
            if (repository.delete(id)) _state.update { it.copy(done = true) }
        }
    }
}
