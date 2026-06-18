package com.moeteam.moeledger.report.di

import com.moeteam.moeledger.report.data.repository.ReportRepositoryImpl
import com.moeteam.moeledger.report.domain.repository.ReportRepository
import com.moeteam.moeledger.report.pdf.PdfGenerator
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import android.content.Context
import javax.inject.Singleton

// ==========================================
// Hilt Module
// ==========================================

@Module
@InstallIn(SingletonComponent::class)
object ReportModule {

    @Provides
    @Singleton
    fun providePdfGenerator(
        @ApplicationContext context: Context
    ): PdfGenerator {
        return PdfGenerator(context)
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class ReportBindModule {

    @Binds
    @Singleton
    abstract fun bindReportRepository(
        impl: ReportRepositoryImpl
    ): ReportRepository
}
