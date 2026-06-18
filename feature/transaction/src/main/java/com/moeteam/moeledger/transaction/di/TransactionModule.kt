package com.moeteam.moeledger.transaction.di

import com.moeteam.moeledger.transaction.data.local.dao.TransactionDao
import com.moeteam.moeledger.transaction.data.local.dao.TransactionTagDao
import com.moeteam.moeledger.transaction.data.local.dao.TransactionAttachmentDao
import com.moeteam.moeledger.transaction.data.local.dao.TagDao
import com.moeteam.moeledger.transaction.data.local.dao.CategoryDao
import com.moeteam.moeledger.transaction.data.repository.TransactionRepositoryImpl
import com.moeteam.moeledger.transaction.domain.repository.TransactionRepository
import com.moeteam.moeledger.transaction.domain.usecase.*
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
object TransactionModule {

    @Provides
    @Singleton
    fun provideTransactionDao(
        database: com.moeteam.moeledger.database.MoeDatabase
    ): TransactionDao {
        return database.transactionDao()
    }

    @Provides
    @Singleton
    fun provideTransactionTagDao(
        database: com.moeteam.moeledger.database.MoeDatabase
    ): TransactionTagDao {
        return database.transactionTagDao()
    }

    @Provides
    @Singleton
    fun provideTransactionAttachmentDao(
        database: com.moeteam.moeledger.database.MoeDatabase
    ): TransactionAttachmentDao {
        return database.transactionAttachmentDao()
    }

    @Provides
    @Singleton
    fun provideTagDao(
        database: com.moeteam.moeledger.database.MoeDatabase
    ): TagDao {
        return database.tagDao()
    }

    @Provides
    @Singleton
    fun provideCategoryDao(
        database: com.moeteam.moeledger.database.MoeDatabase
    ): CategoryDao {
        return database.categoryDao()
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class TransactionBindModule {

    @Binds
    @Singleton
    abstract fun bindTransactionRepository(
        impl: TransactionRepositoryImpl
    ): TransactionRepository
}
