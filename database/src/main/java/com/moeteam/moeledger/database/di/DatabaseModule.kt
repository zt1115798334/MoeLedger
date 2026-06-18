package com.moeteam.moeledger.database.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.moeteam.moeledger.database.MoeDatabase
import com.moeteam.moeledger.database.dao.AccountDao
import com.moeteam.moeledger.database.dao.AlipayImportDao
import com.moeteam.moeledger.database.dao.AiAnalysisDao
import com.moeteam.moeledger.database.dao.AttachmentDao
import com.moeteam.moeledger.database.dao.BudgetDao
import com.moeteam.moeledger.database.dao.CategoryDao
import com.moeteam.moeledger.database.dao.GiteeSyncDao
import com.moeteam.moeledger.database.dao.GithubSyncDao
import com.moeteam.moeledger.database.dao.IconLibraryDao
import com.moeteam.moeledger.database.dao.LoanDao
import com.moeteam.moeledger.database.dao.PdfReportDao
import com.moeteam.moeledger.database.dao.RepaymentDao
import com.moeteam.moeledger.database.dao.TagDao
import com.moeteam.moeledger.database.dao.TransactionDao
import com.moeteam.moeledger.database.dao.TransactionTagDao
import com.moeteam.moeledger.database.dao.WechatImportDao
import com.moeteam.moeledger.database.migration.Migrations
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt Database Module
 * 提供 Room Database 和所有 DAO 的依赖注入
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): MoeDatabase {
        return Room.databaseBuilder(
            context,
            MoeDatabase::class.java,
            MoeDatabase.DATABASE_NAME
        )
            .addMigrations(*Migrations.getAllMigrations())
            .addCallback(Migrations.DatabaseCallback())
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideAccountDao(database: MoeDatabase): AccountDao {
        return database.accountDao()
    }

    @Provides
    @Singleton
    fun provideTransactionDao(database: MoeDatabase): TransactionDao {
        return database.transactionDao()
    }

    @Provides
    @Singleton
    fun provideLoanDao(database: MoeDatabase): LoanDao {
        return database.loanDao()
    }

    @Provides
    @Singleton
    fun provideRepaymentDao(database: MoeDatabase): RepaymentDao {
        return database.repaymentDao()
    }

    @Provides
    @Singleton
    fun provideCategoryDao(database: MoeDatabase): CategoryDao {
        return database.categoryDao()
    }

    @Provides
    @Singleton
    fun provideTagDao(database: MoeDatabase): TagDao {
        return database.tagDao()
    }

    @Provides
    @Singleton
    fun provideTransactionTagDao(database: MoeDatabase): TransactionTagDao {
        return database.transactionTagDao()
    }

    @Provides
    @Singleton
    fun provideIconLibraryDao(database: MoeDatabase): IconLibraryDao {
        return database.iconLibraryDao()
    }

    @Provides
    @Singleton
    fun provideBudgetDao(database: MoeDatabase): BudgetDao {
        return database.budgetDao()
    }

    @Provides
    @Singleton
    fun provideAttachmentDao(database: MoeDatabase): AttachmentDao {
        return database.attachmentDao()
    }

    @Provides
    @Singleton
    fun provideWechatImportDao(database: MoeDatabase): WechatImportDao {
        return database.wechatImportDao()
    }

    @Provides
    @Singleton
    fun provideAlipayImportDao(database: MoeDatabase): AlipayImportDao {
        return database.alipayImportDao()
    }

    @Provides
    @Singleton
    fun provideAiAnalysisDao(database: MoeDatabase): AiAnalysisDao {
        return database.aiAnalysisDao()
    }

    @Provides
    @Singleton
    fun providePdfReportDao(database: MoeDatabase): PdfReportDao {
        return database.pdfReportDao()
    }

    @Provides
    @Singleton
    fun provideGithubSyncDao(database: MoeDatabase): GithubSyncDao {
        return database.githubSyncDao()
    }

    @Provides
    @Singleton
    fun provideGiteeSyncDao(database: MoeDatabase): GiteeSyncDao {
        return database.giteeSyncDao()
    }
}
