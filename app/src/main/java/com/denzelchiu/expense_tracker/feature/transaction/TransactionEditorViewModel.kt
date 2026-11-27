package com.denzelchiu.expense_tracker.feature.transaction

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.denzelchiu.expense_tracker.core.money.MoneyFormatter
import com.denzelchiu.expense_tracker.core.money.MoneyParser
import com.denzelchiu.expense_tracker.data.repository.AccountRepository
import com.denzelchiu.expense_tracker.data.repository.CategoryRepository
import com.denzelchiu.expense_tracker.data.repository.TransactionRepository
import com.denzelchiu.expense_tracker.domain.AccountLabels
import com.denzelchiu.expense_tracker.domain.TransferBuilder
import com.denzelchiu.expense_tracker.domain.TransferError
import com.denzelchiu.expense_tracker.domain.TransferLegIds
import com.denzelchiu.expense_tracker.domain.TransferRequest
import com.denzelchiu.expense_tracker.domain.TransferResult
import com.denzelchiu.expense_tracker.domain.model.Account
import com.denzelchiu.expense_tracker.domain.model.AccountWithBalance
import com.denzelchiu.expense_tracker.domain.model.Category
import com.denzelchiu.expense_tracker.domain.model.CategoryType
import com.denzelchiu.expense_tracker.domain.model.Transaction
import com.denzelchiu.expense_tracker.domain.model.TxSource
import com.denzelchiu.expense_tracker.domain.model.TxType
import com.denzelchiu.expense_tracker.navigation.NavArgs
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import javax.inject.Inject

enum class EntryKind { EXPENSE, INCOME, TRANSFER }

enum class EditorField { AMOUNT, ACCOUNT, TO_ACCOUNT, SAME_ACCOUNT, RECEIVED, FEE }

data class TransactionEditorUiState(
    val loading: Boolean = true,
    val isEditing: Boolean = false,
    val kind: EntryKind = EntryKind.EXPENSE,
    val accounts: List<AccountWithBalance> = emptyList(),
    val labels: Map<Long, String> = emptyMap(),
    val categories: List<Category> = emptyList(),
    val categoryId: Long? = null,
    val accountId: Long? = null,
    val toAccountId: Long? = null,
    val amount: String = "",
    val received: String = "",
    val fee: String = "",
    val counterparty: String = "",
    val note: String = "",
    val date: LocalDate,
    val time: LocalTime,
    val today: LocalDate,
    val errors: Set<EditorField> = emptySet(),
    val saving: Boolean = false,
    val saved: Boolean = false,
) {
    val account: Account? get() = accounts.firstOrNull { it.account.id == accountId }?.account
    val category: Category? get() = categories.firstOrNull { it.id == categoryId }
    val categoryType: CategoryType get() = if (kind == EntryKind.INCOME) CategoryType.INCOME else CategoryType.EXPENSE
    val toAccount: Account? get() = accounts.firstOrNull { it.account.id == toAccountId }?.account
    val isCrossCurrency: Boolean
        get() = kind == EntryKind.TRANSFER && account != null && toAccount != null && account?.currency != toAccount?.currency
}

@HiltViewModel
class TransactionEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val accountRepository: AccountRepository,
    private val categoryRepository: CategoryRepository,
    private val transactionRepository: TransactionRepository,
    private val transferBuilder: TransferBuilder,
    private val clock: Clock,
) : ViewModel() {

    private val editId: Long = savedStateHandle.get<Long>(NavArgs.TX_ID) ?: -1L
    private val initialKind: EntryKind? = savedStateHandle.get<String>(NavArgs.KIND)
        ?.let { name -> EntryKind.entries.firstOrNull { it.name == name } }
    private val initialAccountId: Long = savedStateHandle.get<Long>(NavArgs.ACCOUNT_ID) ?: -1L

    /** The expense or income being edited, so fields this screen doesn't show are kept. */
    private var original: Transaction? = null
    private var transferId: String? = null
    private var legIds = TransferLegIds()

    private val _state = MutableStateFlow(
        TransactionEditorUiState(
            date = LocalDate.now(clock),
            time = LocalTime.now(clock).withSecond(0).withNano(0),
            today = LocalDate.now(clock),
        ),
    )
    val state: StateFlow<TransactionEditorUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch { load() }
    }

    private suspend fun load() {
        val accounts = accountRepository.observeAccountsWithBalance().first()
        val labels = AccountLabels.of(accounts.map { it.account })
        val categories = categoryRepository.observeAll().first()
        _state.update { it.copy(categories = categories) }
        if (editId > 0 && loadExisting(editId, accounts, labels)) return

        val from = accounts.firstOrNull { it.account.id == initialAccountId }?.account ?: accounts.firstOrNull()?.account
        val to = accounts.firstOrNull { it.account.id != from?.id }?.account
        _state.update {
            it.copy(
                loading = false,
                accounts = accounts,
                labels = labels,
                kind = initialKind ?: EntryKind.EXPENSE,
                accountId = from?.id,
                toAccountId = to?.id,
            )
        }
    }

    private suspend fun loadExisting(id: Long, accounts: List<AccountWithBalance>, labels: Map<Long, String>): Boolean {
        val tx = transactionRepository.get(id) ?: return false
        val groupId = tx.transferId ?: tx.feeForTransferId
        if (groupId != null) {
            val group = transactionRepository.getTransferGroup(groupId)
            val out = group.firstOrNull { it.type == TxType.TRANSFER_OUT }
            val inLeg = group.firstOrNull { it.type == TxType.TRANSFER_IN }
            val fee = group.firstOrNull { it.isFee }
            if (out != null && inLeg != null) {
                transferId = groupId
                legIds = TransferLegIds(outId = out.id, inId = inLeg.id, feeId = fee?.id ?: 0)
                val local = out.occurredAt.atZone(clock.zone)
                _state.update {
                    it.copy(
                        loading = false,
                        isEditing = true,
                        kind = EntryKind.TRANSFER,
                        accounts = accounts,
                        labels = labels,
                        accountId = out.accountId,
                        toAccountId = inLeg.accountId,
                        amount = MoneyFormatter.toInput(out.amount, out.currency),
                        received = if (out.currency != inLeg.currency) MoneyFormatter.toInput(inLeg.amount, inLeg.currency) else "",
                        fee = fee?.let { f -> MoneyFormatter.toInput(f.amount, f.currency) }.orEmpty(),
                        note = out.note.orEmpty(),
                        date = local.toLocalDate(),
                        time = local.toLocalTime().withSecond(0).withNano(0),
                    )
                }
                return true
            }
        }
        original = tx
        val local = tx.occurredAt.atZone(clock.zone)
        _state.update {
            it.copy(
                loading = false,
                isEditing = true,
                kind = if (tx.type == TxType.INCOME) EntryKind.INCOME else EntryKind.EXPENSE,
                accounts = accounts,
                labels = labels,
                accountId = tx.accountId,
                categoryId = tx.categoryId,
                toAccountId = accounts.firstOrNull { a -> a.account.id != tx.accountId }?.account?.id,
                amount = MoneyFormatter.toInput(tx.amount, tx.currency),
                counterparty = tx.counterparty.orEmpty(),
                note = tx.note.orEmpty(),
                date = local.toLocalDate(),
                time = local.toLocalTime().withSecond(0).withNano(0),
            )
        }
        return true
    }

    fun setKind(kind: EntryKind) = _state.update {
        if (it.isEditing) {
            it
        } else {
            // A category belongs to expenses or to income, so switching between them clears it.
            it.copy(kind = kind, errors = emptySet(), categoryId = null)
        }
    }

    fun setCategory(id: Long?) = _state.update { it.copy(categoryId = id) }

    fun setAccount(id: Long) = _state.update {
        val to = if (it.toAccountId == id) it.accounts.firstOrNull { a -> a.account.id != id }?.account?.id else it.toAccountId
        it.copy(accountId = id, toAccountId = to, errors = it.errors - EditorField.ACCOUNT - EditorField.SAME_ACCOUNT - EditorField.AMOUNT)
    }

    fun setToAccount(id: Long) = _state.update {
        it.copy(toAccountId = id, errors = it.errors - EditorField.TO_ACCOUNT - EditorField.SAME_ACCOUNT - EditorField.RECEIVED)
    }

    fun setAmount(value: String) = _state.update { it.copy(amount = digitsOnly(value), errors = it.errors - EditorField.AMOUNT) }

    fun setReceived(value: String) = _state.update { it.copy(received = digitsOnly(value), errors = it.errors - EditorField.RECEIVED) }

    fun setFee(value: String) = _state.update { it.copy(fee = digitsOnly(value), errors = it.errors - EditorField.FEE) }

    fun setCounterparty(value: String) = _state.update { it.copy(counterparty = value) }

    fun setNote(value: String) = _state.update { it.copy(note = value) }

    fun setDate(value: LocalDate) = _state.update { it.copy(date = value) }

    fun setTime(value: LocalTime) = _state.update { it.copy(time = value) }

    fun save() {
        val s = _state.value
        if (s.saving || s.loading) return
        val from = s.account
        if (from == null) {
            _state.update { it.copy(errors = setOf(EditorField.ACCOUNT)) }
            return
        }
        val occurredAt = LocalDateTime.of(s.date, s.time).atZone(clock.zone).toInstant()
        val amount = MoneyParser.parsePositive(s.amount, from.currency)
        if (s.kind == EntryKind.TRANSFER) saveTransfer(s, from, amount, occurredAt) else saveEntry(s, from, amount, occurredAt)
    }

    private fun saveEntry(s: TransactionEditorUiState, from: Account, amount: Long?, occurredAt: java.time.Instant) {
        if (amount == null) {
            _state.update { it.copy(errors = setOf(EditorField.AMOUNT)) }
            return
        }
        val base = original
        val tx = Transaction(
            id = base?.id ?: 0,
            accountId = from.id,
            type = if (s.kind == EntryKind.INCOME) TxType.INCOME else TxType.EXPENSE,
            amount = amount,
            currency = from.currency,
            occurredAt = occurredAt,
            counterparty = s.counterparty.trim().ifBlank { null },
            note = s.note.trim().ifBlank { null },
            categoryId = s.categoryId,
            source = base?.source ?: TxSource.MANUAL,
            externalRef = base?.externalRef,
        )
        persist { transactionRepository.saveEntry(tx) }
    }

    private fun saveTransfer(s: TransactionEditorUiState, from: Account, amount: Long?, occurredAt: java.time.Instant) {
        val errors = mutableSetOf<EditorField>()
        val to = s.toAccount
        if (amount == null) errors += EditorField.AMOUNT
        if (to == null) errors += EditorField.TO_ACCOUNT
        val received = if (to != null && to.currency != from.currency) {
            MoneyParser.parsePositive(s.received, to.currency).also { if (it == null) errors += EditorField.RECEIVED }
        } else {
            null
        }
        val fee = when (val r = MoneyParser.parse(s.fee, from.currency)) {
            is MoneyParser.Result.Ok -> r.minor
            MoneyParser.Result.Empty -> 0L
            else -> {
                errors += EditorField.FEE
                0L
            }
        }
        if (errors.isNotEmpty() || to == null || amount == null) {
            _state.update { it.copy(errors = errors) }
            return
        }
        val request = TransferRequest(
            from = from,
            to = to,
            amountSent = amount,
            amountReceived = received,
            fee = fee,
            occurredAt = occurredAt,
            note = s.note.trim().ifBlank { null },
        )
        when (val result = transferBuilder.build(request, transferId, legIds)) {
            is TransferResult.Ok -> persist { transactionRepository.saveTransfer(result.plan) }
            is TransferResult.Invalid -> _state.update { it.copy(errors = result.errors.map(::toField).toSet()) }
        }
    }

    private fun toField(error: TransferError): EditorField = when (error) {
        TransferError.SAME_ACCOUNT -> EditorField.SAME_ACCOUNT
        TransferError.AMOUNT_NOT_POSITIVE -> EditorField.AMOUNT
        TransferError.RECEIVED_REQUIRED, TransferError.RECEIVED_NOT_POSITIVE -> EditorField.RECEIVED
        TransferError.FEE_NEGATIVE -> EditorField.FEE
    }

    private fun persist(block: suspend () -> Unit) {
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            block()
            _state.update { it.copy(saving = false, saved = true) }
        }
    }

    private fun digitsOnly(value: String) = value.filter { it in '0'..'9' || it == '.' || it == ',' }
}
