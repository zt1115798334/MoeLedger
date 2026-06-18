package com.moeteam.moeledger.backup.domain.repository

import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.backup.domain.model.*
import kotlinx.coroutines.flow.Flow
import java.io.InputStream

// ==========================================
// Repository Interface
// ==========================================

interface BackupRepository {

    // ==========================================
    // OAuth 认证
    // ==========================================
    
    suspend fun getAuthorizationUrl(provider: CloudProvider): String
    
    suspend fun exchangeCodeForToken(
        provider: CloudProvider,
        code: String
    ): MoeResult<OAuthToken>
    
    suspend fun refreshToken(provider: CloudProvider): MoeResult<OAuthToken>
    
    suspend fun logout(provider: CloudProvider): MoeResult<Unit>
    
    suspend fun isLoggedIn(provider: CloudProvider): Boolean
    
    suspend fun getCurrentUser(provider: CloudProvider): MoeResult<CloudUser>

    // ==========================================
    // 仓库操作
    // ==========================================
    
    suspend fun getRepositories(provider: CloudProvider): MoeResult<List<Repository>>
    
    suspend fun createRepository(
        provider: CloudProvider,
        name: String,
        description: String?,
        isPrivate: Boolean
    ): MoeResult<Repository>
    
    suspend fun getRepository(
        provider: CloudProvider,
        owner: String,
        name: String
    ): MoeResult<Repository>

    // ==========================================
    // 备份操作
    // ==========================================
    
    suspend fun backupDatabase(
        provider: CloudProvider,
        repositoryName: String,
        databasePath: String,
        isIncremental: Boolean = false,
        onProgress: (Float) -> Unit = {}
    ): MoeResult<BackupRecord>
    
    suspend fun backupJson(
        provider: CloudProvider,
        repositoryName: String,
        jsonData: String,
        fileName: String,
        onProgress: (Float) -> Unit = {}
    ): MoeResult<BackupRecord>
    
    suspend fun backupAttachments(
        provider: CloudProvider,
        repositoryName: String,
        attachments: List<Pair<String, InputStream>>,
        onProgress: (Float) -> Unit = {}
    ): MoeResult<BackupRecord>

    // ==========================================
    // 恢复操作
    // ==========================================
    
    suspend fun restoreDatabase(
        provider: CloudProvider,
        repositoryName: String,
        backupId: String,
        onProgress: (Float) -> Unit = {}
    ): MoeResult<InputStream>
    
    suspend fun restoreJson(
        provider: CloudProvider,
        repositoryName: String,
        backupId: String
    ): MoeResult<String>
    
    suspend fun restoreAttachments(
        provider: CloudProvider,
        repositoryName: String,
        backupId: String,
        onProgress: (Float) -> Unit = {}
    ): MoeResult<List<Pair<String, InputStream>>>

    // ==========================================
    // 增量同步
    // ==========================================
    
    suspend fun getLatestVersion(
        provider: CloudProvider,
        repositoryName: String
    ): MoeResult<VersionInfo>
    
    suspend fun getChangedRecords(
        provider: CloudProvider,
        repositoryName: String,
        sinceVersion: Long
    ): MoeResult<List<VersionChange>>

    // ==========================================
    // 版本管理
    // ==========================================
    
    suspend fun getVersionHistory(
        provider: CloudProvider,
        repositoryName: String,
        limit: Int = 30
    ): MoeResult<List<VersionInfo>>
    
    suspend fun restoreToVersion(
        provider: CloudProvider,
        repositoryName: String,
        version: Long
    ): MoeResult<Unit>

    // ==========================================
    // 记录管理
    // ==========================================
    
    suspend fun getBackupRecords(): Flow<List<BackupRecord>>
    
    suspend fun getBackupRecordsByProvider(provider: CloudProvider): Flow<List<BackupRecord>>
    
    suspend fun getBackupRecord(id: String): MoeResult<BackupRecord>
    
    suspend fun deleteBackupRecord(id: String): MoeResult<Unit>

    // ==========================================
    // 配置管理
    // ==========================================
    
    suspend fun getBackupConfig(provider: CloudProvider): BackupConfig?
    
    suspend fun saveBackupConfig(config: BackupConfig): MoeResult<Unit>
    
    suspend fun getAutoBackupConfigs(): Flow<List<BackupConfig>>

    // ==========================================
    // 自动备份
    // ==========================================
    
    suspend fun checkAutoBackup(): MoeResult<List<BackupRecord>>
    
    suspend fun performAutoBackup(config: BackupConfig): MoeResult<BackupRecord>

    // ==========================================
    // 冲突解决
    // ==========================================
    
    suspend fun getSyncState(): SyncState?
    
    suspend fun resolveConflict(
        strategy: ConflictStrategy,
        localData: Any?,
        remoteData: Any?
    ): MoeResult<Unit>

    // ==========================================
    // 统计
    // ==========================================
    
    suspend fun getStatistics(): MoeResult<BackupStatistics>
}
