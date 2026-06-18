package com.moeteam.moeledger.backup.di

import com.moeteam.moeledger.backup.data.local.dao.*
import com.moeteam.moeledger.backup.data.remote.api.GitHubApi
import com.moeteam.moeledger.backup.data.remote.api.GiteeApi
import com.moeteam.moeledger.backup.data.repository.BackupRepositoryImpl
import com.moeteam.moeledger.backup.domain.repository.BackupRepository
import com.moeteam.moeledger.backup.util.TokenManager
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton
import android.content.Context

// ==========================================
// Hilt Module
// ==========================================

@Module
@InstallIn(SingletonComponent::class)
object BackupModule {

    @Provides
    @Singleton
    fun provideOAuthTokenDao(
        database: com.moeteam.moeledger.database.MoeDatabase
    ): OAuthTokenDao {
        return database.oauthTokenDao()
    }

    @Provides
    @Singleton
    fun provideCloudUserDao(
        database: com.moeteam.moeledger.database.MoeDatabase
    ): CloudUserDao {
        return database.cloudUserDao()
    }

    @Provides
    @Singleton
    fun provideRepositoryDao(
        database: com.moeteam.moeledger.database.MoeDatabase
    ): RepositoryDao {
        return database.repositoryDao()
    }

    @Provides
    @Singleton
    fun provideBackupRecordDao(
        database: com.moeteam.moeledger.database.MoeDatabase
    ): BackupRecordDao {
        return database.backupRecordDao()
    }

    @Provides
    @Singleton
    fun provideBackupConfigDao(
        database: com.moeteam.moeledger.database.MoeDatabase
    ): BackupConfigDao {
        return database.backupConfigDao()
    }

    @Provides
    @Singleton
    fun provideSyncStateDao(
        database: com.moeteam.moeledger.database.MoeDatabase
    ): SyncStateDao {
        return database.syncStateDao()
    }

    @Provides
    @Singleton
    fun provideTokenManager(
        @ApplicationContext context: Context
    ): TokenManager {
        return TokenManager(context)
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
    fun provideOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    @Named("github")
    fun provideGitHubRetrofit(
        okHttpClient: OkHttpClient,
        json: Json
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://api.github.com/")
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    @Provides
    @Singleton
    @Named("gitee")
    fun provideGiteeRetrofit(
        okHttpClient: OkHttpClient,
        json: Json
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://gitee.com/api/v5/")
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    @Provides
    @Singleton
    fun provideGitHubApi(
        @Named("github") retrofit: Retrofit
    ): GitHubApi {
        return retrofit.create(GitHubApi::class.java)
    }

    @Provides
    @Singleton
    fun provideGiteeApi(
        @Named("gitee") retrofit: Retrofit
    ): GiteeApi {
        return retrofit.create(GiteeApi::class.java)
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class BackupBindModule {

    @Binds
    @Singleton
    abstract fun bindBackupRepository(
        impl: BackupRepositoryImpl
    ): BackupRepository
}
