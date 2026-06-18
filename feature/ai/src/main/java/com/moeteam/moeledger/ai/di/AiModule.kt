package com.moeteam.moeledger.ai.di

import com.moeteam.moeledger.ai.data.local.dao.AiAnalysisDao
import com.moeteam.moeledger.ai.data.local.dao.AiConfigDao
import com.moeteam.moeledger.ai.data.local.dao.AiUsageStatsDao
import com.moeteam.moeledger.ai.data.remote.api.*
import com.moeteam.moeledger.ai.data.repository.AiRepositoryImpl
import com.moeteam.moeledger.ai.domain.repository.AiRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

// ==========================================
// Hilt Module
// ==========================================

@Module
@InstallIn(SingletonComponent::class)
object AiModule {

    @Provides
    @Singleton
    fun provideAiAnalysisDao(
        database: com.moeteam.moeledger.database.MoeDatabase
    ): AiAnalysisDao {
        return database.aiAnalysisDao()
    }

    @Provides
    @Singleton
    fun provideAiConfigDao(
        database: com.moeteam.moeledger.database.MoeDatabase
    ): AiConfigDao {
        return database.aiConfigDao()
    }

    @Provides
    @Singleton
    fun provideAiUsageStatsDao(
        database: com.moeteam.moeledger.database.MoeDatabase
    ): AiUsageStatsDao {
        return database.aiUsageStatsDao()
    }

    @Provides
    @Singleton
    fun provideJson(): Json {
        return Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
            encodeDefaults = true
        }
    }

    @Provides
    @Singleton
    @Named("openai")
    fun provideOpenAiRetrofit(
        @Named("github") baseRetrofit: Retrofit
    ): Retrofit {
        return baseRetrofit.newBuilder()
            .baseUrl("https://api.openai.com/")
            .build()
    }

    @Provides
    @Singleton
    @Named("deepseek")
    fun provideDeepSeekRetrofit(
        @Named("github") baseRetrofit: Retrofit
    ): Retrofit {
        return baseRetrofit.newBuilder()
            .baseUrl("https://api.deepseek.com/")
            .build()
    }

    @Provides
    @Singleton
    @Named("claude")
    fun provideClaudeRetrofit(
        @Named("github") baseRetrofit: Retrofit
    ): Retrofit {
        return baseRetrofit.newBuilder()
            .baseUrl("https://api.anthropic.com/")
            .build()
    }

    @Provides
    @Singleton
    @Named("gemini")
    fun provideGeminiRetrofit(
        @Named("github") baseRetrofit: Retrofit
    ): Retrofit {
        return baseRetrofit.newBuilder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .build()
    }

    @Provides
    @Singleton
    fun provideOpenAiApi(
        @Named("openai") retrofit: Retrofit
    ): OpenAiApi {
        return retrofit.create(OpenAiApi::class.java)
    }

    @Provides
    @Singleton
    fun provideDeepSeekApi(
        @Named("deepseek") retrofit: Retrofit
    ): DeepSeekApi {
        return retrofit.create(DeepSeekApi::class.java)
    }

    @Provides
    @Singleton
    fun provideClaudeApi(
        @Named("claude") retrofit: Retrofit
    ): ClaudeApi {
        return retrofit.create(ClaudeApi::class.java)
    }

    @Provides
    @Singleton
    fun provideGeminiApi(
        @Named("gemini") retrofit: Retrofit
    ): GeminiApi {
        return retrofit.create(GeminiApi::class.java)
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class AiBindModule {

    @Binds
    @Singleton
    abstract fun bindAiRepository(
        impl: AiRepositoryImpl
    ): AiRepository
}
