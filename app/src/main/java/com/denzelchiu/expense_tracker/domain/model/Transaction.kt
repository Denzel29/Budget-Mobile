package com.denzelchiu.expense_tracker.domain.model

import com.denzelchiu.expense_tracker.core.money.AppCurrency
import java.time.Instant

enum class TxType(val isMoneyIn: Boolean, val isTransferLeg: Boolean) {
    EXPENSE(isMoneyIn = false, isTransferLeg = false),
    INCOME(isMoneyIn = true, isTransferLeg = false),
    TRANSFER_OUT(isMoneyIn = false, isTransferLeg = true),
    TRANSFER_IN(isMoneyIn = true, isTransferLeg = true),
    ;

    /** The amount with the sign it has on the account balance. */
    fun signed(amount: Long): Long = if (isMoneyIn) amount else -amount
}

/** Where a transaction came from. SMS, STATEMENT and UNRECORDED are used from Phase 4. */
enum class TxSource { MANUAL, SMS, STATEMENT, UNRECORDED }

data class Transaction(
    val id: Long = 0,
    val accountId: Long,
    val type: TxType,
    /** Always positive, in minor units of [currency]. The direction comes from [type]. */
    val amount: Long,
    val currency: AppCurrency,
    val occurredAt: Instant,
    /** Who was paid or who paid. For transfer legs, the other account's name. */
    val counterparty: String? = null,
    val note: String? = null,
    /** Set from Phase 2. */
    val categoryId: Long? = null,
    /** Shared by the two legs of a transfer. */
    val transferId: String? = null,
    /** Set on a fee expense that belongs to a transfer. */
    val feeForTransferId: String? = null,
    val source: TxSource = TxSource.MANUAL,
    /** The provider's transaction ID, used for duplicate checks from Phase 4. */
    val externalRef: String? = null,
) {
    val isFee: Boolean get() = feeForTransferId != null
    val signedAmount: Long get() = type.signed(amount)
}
