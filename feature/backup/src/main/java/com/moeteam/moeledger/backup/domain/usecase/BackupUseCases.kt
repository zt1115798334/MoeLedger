package com.moeteam.moeledger.backup.domain.usecase

import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.backup.domain.model.*
import com.moeteam.moeledger.backup.domain.repository.BackupRepository
import kotlinx.coroutines.flow.Flow
import java.io.InputStream
import javax.inject.Inject

// ==========================================
// OAuth UseCases
// ==========================================

class GetAuthorizationUrlUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    suspend operator fun invoke(provider: CloudProvider): MoeResult<String> {
        return repository.getAuthorizationUrl(provider)
    }
}

class ExchangeCodeForTokenUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    suspend operator fun invoke(
        provider: CloudProvider,
        code: String
    ): MoeResult<OAuthToken> {
        return repository.exchangeCodeForToken(provider, code)
    }
}

class LogoutUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    suspend operator fun invoke(provider: CloudProvider): MoeResult<Unit> {
        return repository.logout(provider)
    }
}

class CheckLoginStatusUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    suspend operator fun invoke(provider: CloudProvider): Boolean {
        return repository.isLoggedIn(provider)
    }
}

class GetCurrentUserUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    suspend operator fun invoke(provider: CloudProvider): MoeResult<CloudUser> {
        return repository.getCurrentUser(provider)
    }
}

// ==========================================
// 仓库 UseCases
// ==========================================

class GetRepositoriesUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    suspend operator fun invoke(provider: CloudProvider): MoeResult<List<Repository>> {
        return repository.getRepositories(provider)
    }
}

class CreateRepositoryUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    suspend operator fun invoke(
        provider: CloudProvider,
        name: String,
        description: String? = null,
        isPrivate: Boolean = false
    ): MoeResult<Repository> {
        if (name.isBlank()) {
            return MoeResult.Error("仓库名称不能为空")
        }
        
        if (!name.matches(Regex("^[a-zA-Z0-9._-]+$"))) {
            return MoeResult.Error("仓库名称只能包含字母、数字、点、下划线和连字符")
        }
        
        return repository.createRepository(provider, name, description, isPrivate)
    }
}

// ==========================================
// 备份 UseCases
// ==========================================

class BackupDatabaseUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    suspend operator fun invoke(
        params: Params,
        onProgress: (Float) -> Unit = {}
    ): MoeResult<BackupRecord> {
        return repository.backupDatabase(
            provider = params.provider,
            repositoryName = params.repositoryName,
            databasePath = params.databasePath,
            isIncremental = params.isIncremental,
            onProgress = onProgress
        )
    }
    
    data class Params(
        val provider: CloudProvider,
        val repositoryName: String,
        val databasePath: String,
        val isIncremental: Boolean = false
    )
}

class BackupJsonUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    suspend operator fun invoke(
        params: Params,
        onProgress: (Float) -> Unit = {}
    ): MoeResult<BackupRecord> {
        return repository.backupJson(
            provider = params.provider,
            repositoryName = params.repositoryName,
            jsonData = params.jsonData,
            fileName = params.fileName,
            onProgress = onProgress
        )
    }
    
    data class Params(
        val provider: CloudProvider,
        val repositoryName: String,
        val jsonData: String,
        val fileName: String
    )
}

class BackupAttachmentsUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    suspend operator fun invoke(
        params: Params,
        onProgress: (Float) -> Unit = {}
    ): MoeResult<BackupRecord> {
        return repository.backupAttachments(
            provider = params.provider,
            repositoryName = params.repositoryName,
            attachments = params.attachments,
            onProgress = onProgress
        )
    }
    
    data class Params(
        val provider: CloudProvider,
        val repositoryName: String,
        val attachments: List<Pair<String, InputStream>>
    )
}

// ==========================================
// 恢复 UseCases
// ==========================================

class RestoreDatabaseUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    suspend operator fun invoke(
        params: Params,
        onProgress: (Float) -> Unit = {}
    ): MoeResult<InputStream> {
        return repository.restoreDatabase(
            provider = params.provider,
            repositoryName = params.repositoryName,
            backupId = params.backupId,
            onProgress = onProgress
        )
    }
    
    data class Params(
        val provider: CloudProvider,
        val repositoryName: String,
        val backupId: String
    )
}

class RestoreJsonUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    suspend operator fun invoke(
        params: Params
    ): MoeResult<String> {
        return repository.restoreJson(
            provider = params.provider,
            repositoryName = params.repositoryName,
            backupId = params.backupId
        )
    }
    
    data class Params(
        val provider: CloudProvider,
        val repositoryName: String,
        val backupId: String
    )
}

// ==========================================
// 增量同步 UseCases
// ==========================================

class GetLatestVersionUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    suspend operator fun invoke(
        provider: CloudProvider,
        repositoryName: String
    ): MoeResult<VersionInfo> {
        return repository.getLatestVersion(provider, repositoryName)
    }
}

class GetChangedRecordsUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    suspend operator fun invoke(
        provider: CloudProvider,
        repositoryName: String,
        sinceVersion: Long
    ): MoeResult<List<VersionChange>> {
        return repository.getChangedRecords(provider, repositoryName, sinceVersion)
    }
}

// ==========================================
// 版本管理 UseCases
// ==========================================

class GetVersionHistoryUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    suspend operator fun invoke(
        provider: CloudProvider,
        repositoryName: String,
        limit: Int = 30
    ): MoeResult<List<VersionInfo>> {
        return repository.getVersionHistory(provider, repositoryName, limit)
    }
}

class RestoreToVersionUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    suspend operator fun invoke(
        provider: CloudProvider,
        repositoryName: String,
        version: Long
    ): MoeResult<Unit> {
        return repository.restoreToVersion(provider, repositoryName, version)
    }
}

// ==========================================
// 记录管理 UseCases
// ==========================================

class GetBackupRecordsUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    operator fun invoke(provider: CloudProvider? = null): Flow<List<BackupRecord>> {
        return if (provider != null) {
            repository.getBackupRecordsByProvider(provider)
        } else {
            repository.getBackupRecords()
        }
    }
}

class DeleteBackupRecordUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    suspend operator fun invoke(id: String): MoeResult<Unit> {
        return repository.deleteBackupRecord(id)
    }
}

// ==========================================
// 配置管理 UseCases
// ==========================================

class GetBackupConfigUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    suspend operator fun invoke(provider: CloudProvider): BackupConfig? {
        return repository.getBackupConfig(provider)
    }
}

class SaveBackupConfigUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    suspend operator fun invoke(config: BackupConfig): MoeResult<Unit> {
        return repository.saveBackupConfig(config)
    }
}

class GetAutoBackupConfigsUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    operator fun invoke(): Flow<List<BackupConfig>> {
        return repository.getAutoBackupConfigs()
    }
}

// ==========================================
// 自动备份 UseCases
// ==========================================

class CheckAutoBackupUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    suspend operator fun invoke(): MoeResult<List<BackupRecord>> {
        return repository.checkAutoBackup()
    }
}

class PerformAutoBackupUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    suspend operator fun invoke(config: BackupConfig): MoeResult<BackupRecord> {
        return repository.performAutoBackup(config)
    }
}

// ==========================================
// 冲突解决 UseCases
// ==========================================

class GetSyncStateUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    suspend operator fun invoke(): SyncState? {
        return repository.getSyncState()
    }
}

class ResolveConflictUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    suspend operator fun invoke(
        strategy: ConflictStrategy,
        localData: Any?,
        remoteData: Any?
    ): MoeResult<Unit> {
        return repository.resolveConflict(strategy, localData, remoteData)
    }
}

// ==========================================
// 统计 UseCases
// ==========================================

class GetBackupStatisticsUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    suspend operator fun invoke(): MoeResult<BackupStatistics> {
        return repository.getStatistics()
    }
}

// ==========================================
// 完整备份流程 UseCase
// ==========================================

class FullBackupUseCase @Inject constructor(
    private val backupDatabase: BackupDatabaseUseCase,
    private val backupJson: BackupJsonUseCase,
    private val backupAttachments: BackupAttachmentsUseCase,
    private val saveConfig: SaveBackupConfigUseCase,
    private val repository: BackupRepository
) {
    suspend operator fun invoke(
        params: Params,
        onProgress: (BackupProgress) -> Unit = {}
    ): MoeResult<BackupResult> {
        val results = mutableListOf<BackupRecord>()
        
        try {
            // 1. 备份数据库
            onProgress(BackupProgress("备份数据库...", 0.1f))
            val dbResult = backupDatabase(
                BackupDatabaseUseCase.Params(
                    provider = params.provider,
                    repositoryName = params.repositoryName,
                    databasePath = params.databasePath,
                    isIncremental = params.isIncremental
                )
            )
            if (dbResult is MoeResult.Error) {
                return MoeResult.Error("数据库备份失败: ${dbResult.message}")
            }
            results.add((dbResult as MoeResult.Success).data)
            
            // 2. 备份JSON配置
            if (params.jsonData != null) {
                onProgress(BackupProgress("备份配置...", 0.4f))
                val jsonResult = backupJson(
                    BackupJsonUseCase.Params(
                        provider = params.provider,
                        repositoryName = params.repositoryName,
                        jsonData = params.jsonData,
                        fileName = "config.json"
                    )
                )
                if (jsonResult is MoeResult.Error) {
                    return MoeResult.Error("配置备份失败: ${jsonResult.message}")
                }
                results.add((jsonResult as MoeResult.Success).data)
            }
            
            // 3. 备份附件
            if (params.attachments != null && params.attachments.isNotEmpty()) {
                onProgress(BackupProgress("备份附件...", 0.7f))
                val attachResult = backupAttachments(
                    BackupAttachmentsUseCase.Params(
                        provider = params.provider,
                        repositoryName = params.repositoryName,
                        attachments = params.attachments
                    )
                )
                if (attachResult is MoeResult.Error) {
                    return MoeResult.Error("附件备份失败: ${attachResult.message}")
                }
                results.add((attachResult as MoeResult.Success).data)
            }
            
            // 4. 保存配置
            onProgress(BackupProgress("保存配置...", 0.9f))
            val config = BackupConfig(
                provider = params.provider,
                repositoryName = params.repositoryName,
                branch = params.branch,
                backupType = params.backupType,
                autoBackup = params.autoBackup,
                encryptBackup = params.encryptBackup,
                includeAttachments = params.includeAttachments
            )
            saveConfig(config)
            
            onProgress(BackupProgress("备份完成", 1f))
            
            return MoeResult.Success(BackupResult(
                records = results,
                totalSize = results.sumOf { it.fileSize },
                successCount = results.size
            ))
        } catch (e: Exception) {
            return MoeResult.Error("备份失败: ${e.message}")
        }
    }
    
    data class Params(
        val provider: CloudProvider,
        val repositoryName: String,
        val databasePath: String,
        val jsonData: String? = null,
        val attachments: List<Pair<String, InputStream>>? = null,
        val branch: String = "main",
        val backupType: BackupType = BackupType.FULL,
        val isIncremental: Boolean = false,
        val autoBackup: Boolean = false,
        val encryptBackup: Boolean = true,
        val includeAttachments: Boolean = true
    )
}

data class BackupProgress(
    val message: String,
    val progress: Float
)

data class BackupResult(
    val records: List<BackupRecord>,
    val totalSize: Long,
    val successCount: Int
)
