package com.moeteam.moeledger.backup.domain.model

import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDateTime

// ==========================================
// 云服务提供商
// ==========================================

enum class CloudProvider {
    GITHUB,
    GITEE
}

// ==========================================
// 备份类型
// ==========================================

enum class BackupType {
    DATABASE,       // Room数据库
    JSON,           // JSON格式
    ATTACHMENTS,    // 图片附件
    FULL            // 完整备份
}

// ==========================================
// 同步状态
// ==========================================

enum class SyncStatus {
    IDLE,           // 空闲
    SYNCING,        // 同步中
    UPLOADING,      // 上传中
    DOWNLOADING,    // 下载中
    COMPLETED,      // 已完成
    FAILED,         // 失败
    CONFLICT        // 冲突
}

// ==========================================
// 冲突解决策略
// ==========================================

enum class ConflictStrategy {
    USE_LOCAL,      // 使用本地
    USE_REMOTE,     // 使用远程
    MERGE,          // 自动合并
    ASK_USER        // 询问用户
}

// ==========================================
// OAuth Token
// ==========================================

data class OAuthToken(
    val accessToken: String,
    val refreshToken: String? = null,
    val tokenType: String = "Bearer",
    val expiresIn: Long = 3600,
    val scope: String? = null,
    val createdAt: Instant = Instant.now()
) {
    fun isExpired(): Boolean {
        return Instant.now().isAfter(createdAt.plusSeconds(expiresIn))
    }
}

// ==========================================
// 用户信息
// ==========================================

data class CloudUser(
    val id: String,
    val username: String,
    val displayName: String?,
    val avatarUrl: String?,
    val email: String?,
    val provider: CloudProvider
)

// ==========================================
// 仓库信息
// ==========================================

data class Repository(
    val id: String,
    val name: String,
    val fullName: String,
    val description: String?,
    val isPrivate: Boolean,
    val defaultBranch: String = "main",
    val createdAt: Instant,
    val updatedAt: Instant,
    val size: Long = 0,
    val provider: CloudProvider
)

// ==========================================
// 提交信息
// ==========================================

data class CommitInfo(
    val sha: String,
    val message: String,
    val author: String,
    val date: Instant,
    val url: String?
)

// ==========================================
// 备份记录
// ==========================================

data class BackupRecord(
    val id: String = "",
    val type: BackupType,
    val provider: CloudProvider,
    val repositoryName: String,
    val branch: String = "main",
    val commitSha: String? = null,
    val commitMessage: String? = null,
    val fileName: String,
    val fileSize: Long = 0,
    val fileHash: String? = null,
    val status: SyncStatus = SyncStatus.IDLE,
    val progress: Float = 0f,
    val errorMessage: String? = null,
    val isIncremental: Boolean = false,
    val changesCount: Int = 0,
    val backupTime: Instant? = null,
    val restoreTime: Instant? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)

// ==========================================
// 备份配置
// ==========================================

data class BackupConfig(
    val provider: CloudProvider,
    val repositoryName: String,
    val branch: String = "main",
    val backupType: BackupType = BackupType.FULL,
    val autoBackup: Boolean = false,
    val autoBackupInterval: Long = 24 * 60 * 60 * 1000, // 24小时
    val lastAutoBackupTime: Instant? = null,
    val encryptBackup: Boolean = true,
    val encryptionKey: String? = null,
    val includeAttachments: Boolean = true,
    val maxBackupCount: Int = 10
)

// ==========================================
// 同步状态
// ==========================================

data class SyncState(
    val status: SyncStatus = SyncStatus.IDLE,
    val progress: Float = 0f,
    val message: String? = null,
    val lastSyncTime: Instant? = null,
    val localVersion: Long = 0,
    val remoteVersion: Long = 0,
    val hasConflict: Boolean = false,
    val conflictDetails: ConflictDetails? = null
)

data class ConflictDetails(
    val localVersion: Long,
    val remoteVersion: Long,
    val localModifiedTime: Instant,
    val remoteModifiedTime: Instant,
    val conflictFields: List<String> = emptyList()
)

// ==========================================
// 备份文件信息
// ==========================================

data class BackupFileInfo(
    val path: String,
    val name: String,
    val size: Long,
    val sha: String,
    val downloadUrl: String?,
    val lastModified: Instant
)

// ==========================================
// 版本信息
// ==========================================

data class VersionInfo(
    val version: Long,
    val commitSha: String,
    val commitMessage: String,
    val author: String,
    val date: Instant,
    val changes: List<VersionChange>
)

data class VersionChange(
    val table: String,
    val operation: String, // INSERT, UPDATE, DELETE
    val recordId: String,
    val changeTime: Instant
)

// ==========================================
// 加密配置
// ==========================================

data class EncryptionConfig(
    val algorithm: String = "AES/GCM/NoPadding",
    val keySize: Int = 256,
    val ivSize: Int = 12,
    val tagSize: Int = 128
)

// ==========================================
// 备份统计
// ==========================================

data class BackupStatistics(
    val totalBackups: Int = 0,
    val totalUploads: Int = 0,
    val totalDownloads: Int = 0,
    val totalSize: Long = 0,
    val lastBackupTime: Instant? = null,
    val lastRestoreTime: Instant? = null,
    val successRate: Float = 0f
)
