package com.denzelchiu.expense_tracker.di

import android.content.Context
import androidx.room.Room
import com.denzelchiu.expense_tracker.data.db.AccountDao
import com.denzelchiu.expense_tracker.data.db.ExpenseDatabase
import com.denzelchiu.expense_tracker.data.db.SeedCallback
import com.denzelchiu.expense_tracker.data.db.TransactionDao
import com.denzelchiu.expense_tracker.domain.TransferBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import java.util.UUID
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideClock(): Clock = Clock.systemDefaultZone()

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context, clock: Clock): ExpenseDatabase =
        Room.databaseBuilder(context, ExpenseDatabase::class.java, ExpenseDatabase.NAME)
            .addCallback(SeedCallback(clock))
            .build()

    @Provides
    fun provideAccountDao(db: ExpenseDatabase): AccountDao = db.accountDao()

    @Provides
    fun provideTransactionDao(db: ExpenseDatabase): TransactionDao = db.transactionDao()

    @Provides
    fun provideTransferBuilder(): TransferBuilder = TransferBuilder { UUID.randomUUID().toString() }
}
