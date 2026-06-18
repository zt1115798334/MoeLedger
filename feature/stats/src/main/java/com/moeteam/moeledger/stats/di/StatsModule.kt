package com.moeteam.moeledger.stats.di

import com.moeteam.moeledger.stats.data.repository.StatsRepositoryImpl
import com.moeteam.moeledger.stats.domain.repository.StatsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// ==========================================
// Hilt Module
// ==========================================

@Module
@InstallIn(SingletonComponent::class)
abstract class StatsBindModule {

    @Binds
    @Singleton
    abstract fun bindStatsRepository(
        impl: StatsRepositoryImpl
    ): StatsRepository
}
