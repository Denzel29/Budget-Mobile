package com.denzelchiu.expense_tracker.domain

import com.denzelchiu.expense_tracker.domain.model.Account
import com.denzelchiu.expense_tracker.domain.model.Transaction
import com.denzelchiu.expense_tracker.domain.model.TxType
import java.time.Instant

data class TransferRequest(
    val from: Account,
    val to: Account,
    /** In the source account's currency. */
    val amountSent: Long,
    /** In the destination currency. Only used when the currencies differ. */
    val amountReceived: Long?,
    /** In the source account's currency. 0 for no fee. */
    val fee: Long,
    val occurredAt: Instant,
    val note: String?,
)

/** Existing row IDs, so editing a transfer updates rows instead of replacing them. */
data class TransferLegIds(val outId: Long = 0, val inId: Long = 0, val feeId: Long = 0)

enum class TransferError {
    SAME_ACCOUNT,
    AMOUNT_NOT_POSITIVE,
    RECEIVED_REQUIRED,
    RECEIVED_NOT_POSITIVE,
    FEE_NEGATIVE,
}

data class TransferPlan(
    val transferId: String,
    val outLeg: Transaction,
    val inLeg: Transaction,
    val fee: Transaction?,
) {
    val rows: List<Transaction> get() = listOfNotNull(outLeg, inLeg, fee)
}

sealed interface TransferResult {
    data class Ok(val plan: TransferPlan) : TransferResult
    data class Invalid(val errors: Set<TransferError>) : TransferResult
}

/**
 * Builds the two linked legs of a transfer, plus an optional fee expense from the source account.
 * Each leg keeps its own amount and currency.
 */
class TransferBuilder(private val newTransferId: () -> String) {

    fun build(
        request: TransferRequest,
        transferId: String? = null,
        ids: TransferLegIds = TransferLegIds(),
    ): TransferResult {
        val errors = mutableSetOf<TransferError>()
        val from = request.from
        val to = request.to
        if (from.id == to.id) errors += TransferError.SAME_ACCOUNT
        if (request.amountSent <= 0) errors += TransferError.AMOUNT_NOT_POSITIVE

        val crossCurrency = from.currency != to.currency
        val received = if (crossCurrency) request.amountReceived else request.amountSent
        if (crossCurrency) {
            when {
                received == null -> errors += TransferError.RECEIVED_REQUIRED
                received <= 0 -> errors += TransferError.RECEIVED_NOT_POSITIVE
            }
        }
        if (request.fee < 0) errors += TransferError.FEE_NEGATIVE
        if (errors.isNotEmpty() || received == null) return TransferResult.Invalid(errors)

        val id = transferId ?: newTransferId()
        val outLeg = Transaction(
            id = ids.outId,
            accountId = from.id,
            type = TxType.TRANSFER_OUT,
            amount = request.amountSent,
            currency = from.currency,
            occurredAt = request.occurredAt,
            counterparty = to.name,
            note = request.note,
            transferId = id,
        )
        val inLeg = Transaction(
            id = ids.inId,
            accountId = to.id,
            type = TxType.TRANSFER_IN,
            amount = received,
            currency = to.currency,
            occurredAt = request.occurredAt,
            counterparty = from.name,
            note = request.note,
            transferId = id,
        )
        val fee = if (request.fee > 0) {
            Transaction(
                id = ids.feeId,
                accountId = from.id,
                type = TxType.EXPENSE,
                amount = request.fee,
                currency = from.currency,
                occurredAt = request.occurredAt,
                feeForTransferId = id,
            )
        } else {
            null
        }
        return TransferResult.Ok(TransferPlan(id, outLeg, inLeg, fee))
    }
}
