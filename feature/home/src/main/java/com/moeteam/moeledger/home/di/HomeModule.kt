package com.moeteam.moeledger.home.di

import com.moeteam.moeledger.home.data.repository.HomeRepositoryImpl
import com.moeteam.moeledger.home.domain.repository.HomeRepository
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
abstract class HomeModule {
    
    @Binds
    @Singleton
    abstract fun bindHomeRepository(
        impl: HomeRepositoryImpl
    ): HomeRepository
}
