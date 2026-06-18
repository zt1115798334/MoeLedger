package com.moeteam.moeledger.import.di

import com.moeteam.moeledger.import.data.local.dao.ImportRecordDao
import com.moeteam.moeledger.import.data.local.dao.ImportTransactionDao
import com.moeteam.moeledger.import.data.local.dao.CategoryMappingRuleDao
import com.moeteam.moeledger.import.data.repository.ImportRepositoryImpl
import com.moeteam.moeledger.import.domain.repository.ImportRepository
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
object ImportModule {

    @Provides
    @Singleton
    fun provideImportRecordDao(
        database: com.moeteam.moeledger.database.MoeDatabase
    ): ImportRecordDao {
        return database.importRecordDao()
    }

    @Provides
    @Singleton
    fun provideImportTransactionDao(
        database: com.moeteam.moeledger.database.MoeDatabase
    ): ImportTransactionDao {
        return database.importTransactionDao()
    }

    @Provides
    @Singleton
    fun provideCategoryMappingRuleDao(
        database: com.moeteam.moeledger.database.MoeDatabase
    ): CategoryMappingRuleDao {
        return database.categoryMappingRuleDao()
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class ImportBindModule {

    @Binds
    @Singleton
    abstract fun bindImportRepository(
        impl: ImportRepositoryImpl
    ): ImportRepository
}
