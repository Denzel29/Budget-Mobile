package com.denzelchiu.expense_tracker.data

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.denzelchiu.expense_tracker.data.db.ExpenseDatabase
import com.denzelchiu.expense_tracker.data.db.SeedCallback
import com.denzelchiu.expense_tracker.data.repository.AccountRepository
import com.denzelchiu.expense_tracker.data.repository.TransactionRepository
import com.denzelchiu.expense_tracker.domain.TransferBuilder
import com.denzelchiu.expense_tracker.domain.TransferRequest
import com.denzelchiu.expense_tracker.domain.TransferResult
import com.denzelchiu.expense_tracker.domain.model.Transaction
import com.denzelchiu.expense_tracker.domain.model.TxType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

/** Runs on a device or emulator against an in-memory database. */
@RunWith(AndroidJUnit4::class)
class ExpenseDatabaseTest {

    private val clock = Clock.fixed(Instant.parse("2026-11-27T10:00:00Z"), ZoneId.of("Africa/Kigali"))
    private lateinit var db: ExpenseDatabase
    private lateinit var accounts: AccountRepository
    private lateinit var transactions: TransactionRepository
    private val builder = TransferBuilder { "transfer-1" }

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), ExpenseDatabase::class.java)
            .addCallback(SeedCallback(clock))
            .build()
        accounts = AccountRepository(db.accountDao(), db.transactionDao(), clock)
        transactions = TransactionRepository(db.transactionDao(), clock)
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun seedsTheThreeAccounts() = runTest {
        val list = accounts.observeAccountsWithBalance().first()
        assertEquals(listOf("MTN Mobile Money", "Ecobank Rwanda", "Ecobank Rwanda"), list.map { it.account.name })
        assertEquals(listOf("RWF", "RWF", "USD"), list.map { it.account.currency.code })
        assertTrue(list.all { it.balance == 0L })
    }

    @Test
    fun transferWithFeeUpdatesBalancesThenEditAndDelete() = runTest {
        val (momo, ecobank) = accounts.observeAccountsWithBalance().first().map { it.account }
        accounts.save(momo.copy(openingBalance = 300_000))

        val plan = (builder.build(TransferRequest(momo, ecobank, 200_000, null, 250, clock.instant(), null)) as TransferResult.Ok).plan
        transactions.saveTransfer(plan)

        var balances = accounts.observeAccountsWithBalance().first().associate { it.account.id to it.balance }
        assertEquals(99_750L, balances[momo.id])
        assertEquals(200_000L, balances[ecobank.id])

        // Edit: change the amount and remove the fee. Row IDs are kept.
        val group = transactions.getTransferGroup("transfer-1")
        val out = group.first { it.type == TxType.TRANSFER_OUT }
        val inLeg = group.first { it.type == TxType.TRANSFER_IN }
        val edited = (
            builder.build(
                TransferRequest(momo, ecobank, 150_000, null, 0, clock.instant(), null),
                transferId = "transfer-1",
                ids = com.denzelchiu.expense_tracker.domain.TransferLegIds(out.id, inLeg.id, 0),
            ) as TransferResult.Ok
            ).plan
        transactions.saveTransfer(edited)

        val afterEdit = transactions.getTransferGroup("transfer-1")
        assertEquals(2, afterEdit.size)
        assertEquals(setOf(out.id, inLeg.id), afterEdit.map { it.id }.toSet())
        balances = accounts.observeAccountsWithBalance().first().associate { it.account.id to it.balance }
        assertEquals(150_000L, balances[momo.id])
        assertEquals(150_000L, balances[ecobank.id])

        // Deleting one leg deletes the whole transfer.
        transactions.delete(afterEdit.first())
        assertTrue(transactions.getTransferGroup("transfer-1").isEmpty())
        balances = accounts.observeAccountsWithBalance().first().associate { it.account.id to it.balance }
        assertEquals(300_000L, balances[momo.id])
        assertEquals(0L, balances[ecobank.id])
    }

    @Test
    fun accountWithTransactionsCantBeDeletedOrChangeCurrency() = runTest {
        val momo = accounts.observeAccountsWithBalance().first().first().account
        transactions.saveEntry(
            Transaction(
                accountId = momo.id,
                type = TxType.EXPENSE,
                amount = 3_500,
                currency = momo.currency,
                occurredAt = clock.instant(),
            ),
        )
        assertFalse(accounts.delete(momo.id))
        accounts.save(momo.copy(currency = com.denzelchiu.expense_tracker.core.money.AppCurrency.USD))
        assertEquals("RWF", accounts.get(momo.id)!!.currency.code)

        // The foreign key also refuses a direct delete.
        try {
            db.accountDao().delete(db.accountDao().get(momo.id)!!)
            fail("Expected a foreign key failure")
        } catch (e: SQLiteConstraintException) {
            assertNotNull(e)
        }
    }
}
