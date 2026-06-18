package com.moeteam.moeledger.debt.di

import com.moeteam.moeledger.debt.data.local.dao.DebtDao
import com.moeteam.moeledger.debt.data.local.dao.RepaymentDao
import com.moeteam.moeledger.debt.data.local.dao.DebtReminderDao
import com.moeteam.moeledger.debt.data.repository.DebtRepositoryImpl
import com.moeteam.moeledger.debt.domain.repository.DebtRepository
import com.moeteam.moeledger.debt.notification.DebtNotificationManager
import com.moeteam.moeledger.debt.notification.DebtNotificationScheduler
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// ==========================================
// Hilt Module
// ==========================================

@Module
@InstallIn(SingletonComponent::class)
object DebtModule {

    @Provides
    @Singleton
    fun provideDebtDao(
        database: com.moeteam.moeledger.database.MoeDatabase
    ): DebtDao {
        return database.debtDao()
    }

    @Provides
    @Singleton
    fun provideRepaymentDao(
        database: com.moeteam.moeledger.database.MoeDatabase
    ): RepaymentDao {
        return database.repaymentDao()
    }

    @Provides
    @Singleton
    fun provideDebtReminderDao(
        database: com.moeteam.moeledger.database.MoeDatabase
    ): DebtReminderDao {
        return database.debtReminderDao()
    }

    @Provides
    @Singleton
    fun provideDebtNotificationManager(
        @dagger.hilt.android.qualifiers.ApplicationContext context: android.content.Context
    ): DebtNotificationManager {
        return DebtNotificationManager(context)
    }

    @Provides
    @Singleton
    fun provideDebtNotificationScheduler(
        @dagger.hilt.android.qualifiers.ApplicationContext context: android.content.Context,
        notificationManager: DebtNotificationManager,
        debtRepository: DebtRepository
    ): DebtNotificationScheduler {
        return DebtNotificationScheduler(context, notificationManager, debtRepository)
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class DebtBindModule {

    @Binds
    @Singleton
    abstract fun bindDebtRepository(
        impl: DebtRepositoryImpl
    ): DebtRepository
}
