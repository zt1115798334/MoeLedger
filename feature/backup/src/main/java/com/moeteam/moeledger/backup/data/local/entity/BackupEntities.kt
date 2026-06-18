package com.moeteam.moeledger.backup.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant

// ==========================================
// OAuth Token Entity
// ==========================================

@Entity(
    tableName = "oauth_tokens",
    indices = [
        Index(value = ["provider"], unique = true)
    ]
)
data class OAuthTokenEntity(
    @PrimaryKey
    val id: String,
    
    @ColumnInfo(name = "provider")
    val provider: String, // GITHUB, GITEE
    
    @ColumnInfo(name = "access_token")
    val accessToken: String,
    
    @ColumnInfo(name = "refresh_token")
    val refreshToken: String?,
    
    @ColumnInfo(name = "token_type")
    val tokenType: String = "Bearer",
    
    @ColumnInfo(name = "expires_in")
    val expiresIn: Long = 3600,
    
    @ColumnInfo(name = "scope")
    val scope: String?,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Instant,
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Instant
)

// ==========================================
// 云用户 Entity
// ==========================================

@Entity(
    tableName = "cloud_users",
    indices = [
        Index(value = ["provider"], unique = true)
    ]
)
data class CloudUserEntity(
    @PrimaryKey
    val id: String,
    
    @ColumnInfo(name = "provider")
    val provider: String,
    
    @ColumnInfo(name = "username")
    val username: String,
    
    @ColumnInfo(name = "display_name")
    val displayName: String?,
    
    @ColumnInfo(name = "avatar_url")
    val avatarUrl: String?,
    
    @ColumnInfo(name = "email")
    val email: String?,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Instant,
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Instant
)

// ==========================================
// 仓库 Entity
// ==========================================

@Entity(
    tableName = "cloud_repositories",
    indices = [
        Index(value = ["provider", "name"], unique = true),
        Index(value = ["provider"])
    ]
)
data class RepositoryEntity(
    @PrimaryKey
    val id: String,
    
    @ColumnInfo(name = "provider")
    val provider: String,
    
    @ColumnInfo(name = "name")
    val name: String,
    
    @ColumnInfo(name = "full_name")
    val fullName: String,
    
    @ColumnInfo(name = "description")
    val description: String?,
    
    @ColumnInfo(name = "is_private")
    val isPrivate: Boolean,
    
    @ColumnInfo(name = "default_branch")
    val defaultBranch: String,
    
    @ColumnInfo(name = "remote_id")
    val remoteId: Long,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Instant,
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Instant
)

// ==========================================
// 备份记录 Entity
// ==========================================

@Entity(
    tableName = "backup_records",
    indices = [
        Index(value = ["provider"]),
        Index(value = ["status"]),
        Index(value = ["created_at"])
    ]
)
data class BackupRecordEntity(
    @PrimaryKey
    val id: String,
    
    @ColumnInfo(name = "type")
    val type: String,
    
    @ColumnInfo(name = "provider")
    val provider: String,
    
    @ColumnInfo(name = "repository_name")
    val repositoryName: String,
    
    @ColumnInfo(name = "branch")
    val branch: String = "main",
    
    @ColumnInfo(name = "commit_sha")
    val commitSha: String?,
    
    @ColumnInfo(name = "commit_message")
    val commitMessage: String?,
    
    @ColumnInfo(name = "file_name")
    val fileName: String,
    
    @ColumnInfo(name = "file_size")
    val fileSize: Long = 0,
    
    @ColumnInfo(name = "file_hash")
    val fileHash: String?,
    
    @ColumnInfo(name = "status")
    val status: String,
    
    @ColumnInfo(name = "progress")
    val progress: Float = 0f,
    
    @ColumnInfo(name = "error_message")
    val errorMessage: String?,
    
    @ColumnInfo(name = "is_incremental")
    val isIncremental: Boolean = false,
    
    @ColumnInfo(name = "changes_count")
    val changesCount: Int = 0,
    
    @ColumnInfo(name = "backup_time")
    val backupTime: Instant?,
    
    @ColumnInfo(name = "restore_time")
    val restoreTime: Instant?,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Instant,
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Instant
)

// ==========================================
// 备份配置 Entity
// ==========================================

@Entity(
    tableName = "backup_configs",
    indices = [
        Index(value = ["provider"], unique = true)
    ]
)
data class BackupConfigEntity(
    @PrimaryKey
    val id: String,
    
    @ColumnInfo(name = "provider")
    val provider: String,
    
    @ColumnInfo(name = "repository_name")
    val repositoryName: String,
    
    @ColumnInfo(name = "branch")
    val branch: String = "main",
    
    @ColumnInfo(name = "backup_type")
    val backupType: String = "FULL",
    
    @ColumnInfo(name = "auto_backup")
    val autoBackup: Boolean = false,
    
    @ColumnInfo(name = "auto_backup_interval")
    val autoBackupInterval: Long = 24 * 60 * 60 * 1000,
    
    @ColumnInfo(name = "last_auto_backup_time")
    val lastAutoBackupTime: Instant?,
    
    @ColumnInfo(name = "encrypt_backup")
    val encryptBackup: Boolean = true,
    
    @ColumnInfo(name = "encryption_key_hash")
    val encryptionKeyHash: String?,
    
    @ColumnInfo(name = "include_attachments")
    val includeAttachments: Boolean = true,
    
    @ColumnInfo(name = "max_backup_count")
    val maxBackupCount: Int = 10,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Instant,
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Instant
)

// ==========================================
// 同步状态 Entity
// ==========================================

@Entity(tableName = "sync_states")
data class SyncStateEntity(
    @PrimaryKey
    val id: String = "current",
    
    @ColumnInfo(name = "status")
    val status: String,
    
    @ColumnInfo(name = "progress")
    val progress: Float = 0f,
    
    @ColumnInfo(name = "message")
    val message: String?,
    
    @ColumnInfo(name = "last_sync_time")
    val lastSyncTime: Instant?,
    
    @ColumnInfo(name = "local_version")
    val localVersion: Long = 0,
    
    @ColumnInfo(name = "remote_version")
    val remoteVersion: Long = 0,
    
    @ColumnInfo(name = "has_conflict")
    val hasConflict: Boolean = false,
    
    @ColumnInfo(name = "conflict_details")
    val conflictDetails: String?,
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Instant
)
