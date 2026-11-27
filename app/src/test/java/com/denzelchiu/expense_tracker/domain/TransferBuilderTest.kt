package com.denzelchiu.expense_tracker.domain

import com.denzelchiu.expense_tracker.core.money.AppCurrency
import com.denzelchiu.expense_tracker.domain.TestData.ecobankRwf
import com.denzelchiu.expense_tracker.domain.TestData.ecobankUsd
import com.denzelchiu.expense_tracker.domain.TestData.momo
import com.denzelchiu.expense_tracker.domain.model.Account
import com.denzelchiu.expense_tracker.domain.model.TxType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TransferBuilderTest {

    private val builder = TransferBuilder { "transfer-1" }
    private val time = TestData.at("2026-11-27T09:30")

    private fun request(
        from: Account = momo,
        to: Account = ecobankRwf,
        sent: Long = 200_000,
        received: Long? = null,
        fee: Long = 0,
    ) = TransferRequest(from, to, sent, received, fee, time, note = "Rent savings")

    private fun ok(result: TransferResult): TransferPlan {
        assertTrue("Expected Ok but was $result", result is TransferResult.Ok)
        return (result as TransferResult.Ok).plan
    }

    @Test
    fun `same currency transfer creates two linked legs`() {
        val plan = ok(builder.build(request()))
        assertEquals("transfer-1", plan.transferId)
        with(plan.outLeg) {
            assertEquals(TxType.TRANSFER_OUT, type)
            assertEquals(momo.id, accountId)
            assertEquals(200_000L, amount)
            assertEquals("transfer-1", transferId)
            assertEquals("Ecobank Rwanda", counterparty)
        }
        with(plan.inLeg) {
            assertEquals(TxType.TRANSFER_IN, type)
            assertEquals(ecobankRwf.id, accountId)
            assertEquals(200_000L, amount)
            assertEquals("transfer-1", transferId)
            assertEquals("MTN Mobile Money", counterparty)
        }
        assertNull(plan.fee)
        assertEquals(2, plan.rows.size)
    }

    @Test
    fun `same currency ignores a different received amount`() {
        val plan = ok(builder.build(request(received = 150_000)))
        assertEquals(200_000L, plan.inLeg.amount)
    }

    @Test
    fun `cross currency legs keep their own amount and currency`() {
        val plan = ok(builder.build(request(from = ecobankUsd, to = ecobankRwf, sent = 10_000, received = 145_000)))
        assertEquals(AppCurrency.USD, plan.outLeg.currency)
        assertEquals(10_000L, plan.outLeg.amount)
        assertEquals(AppCurrency.RWF, plan.inLeg.currency)
        assertEquals(145_000L, plan.inLeg.amount)
    }

    @Test
    fun `cross currency needs a positive received amount`() {
        val missing = builder.build(request(from = ecobankUsd, to = ecobankRwf, sent = 10_000, received = null))
        assertEquals(TransferResult.Invalid(setOf(TransferError.RECEIVED_REQUIRED)), missing)
        val zero = builder.build(request(from = ecobankUsd, to = ecobankRwf, sent = 10_000, received = 0))
        assertEquals(TransferResult.Invalid(setOf(TransferError.RECEIVED_NOT_POSITIVE)), zero)
    }

    @Test
    fun `invalid requests list every problem`() {
        val result = builder.build(request(to = momo, sent = 0, fee = -1))
        assertEquals(
            TransferResult.Invalid(
                setOf(TransferError.SAME_ACCOUNT, TransferError.AMOUNT_NOT_POSITIVE, TransferError.FEE_NEGATIVE),
            ),
            result,
        )
    }

    @Test
    fun `a fee is a separate expense from the source account linked to the transfer`() {
        val plan = ok(builder.build(request(fee = 250)))
        val fee = plan.fee!!
        assertEquals(TxType.EXPENSE, fee.type)
        assertEquals(momo.id, fee.accountId)
        assertEquals(250L, fee.amount)
        assertEquals(AppCurrency.RWF, fee.currency)
        assertEquals("transfer-1", fee.feeForTransferId)
        assertNull(fee.transferId)
        assertTrue(fee.isFee)
        assertEquals(3, plan.rows.size)
    }

    @Test
    fun `balances after a transfer with a fee`() {
        val plan = ok(builder.build(request(fee = 250)))
        val totals = plan.rows.map { TypeTotal(it.accountId, it.type, it.amount) }
        val balances = BalanceCalculator.withBalances(listOf(momo.copy(openingBalance = 300_000), ecobankRwf), totals)
        assertEquals(99_750, balances[0].balance)
        assertEquals(200_000, balances[1].balance)
    }

    @Test
    fun `editing keeps the transfer id and row ids`() {
        val plan = ok(
            builder.build(
                request(fee = 100),
                transferId = "existing",
                ids = TransferLegIds(outId = 11, inId = 12, feeId = 13),
            ),
        )
        assertEquals("existing", plan.transferId)
        assertEquals(11L, plan.outLeg.id)
        assertEquals(12L, plan.inLeg.id)
        assertEquals(13L, plan.fee!!.id)
        assertEquals("existing", plan.fee!!.feeForTransferId)
    }
}
