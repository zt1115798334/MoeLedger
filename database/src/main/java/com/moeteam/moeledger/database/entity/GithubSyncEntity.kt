package com.moeteam.moeledger.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

/**
 * GitHub同步记录实体
 * 功能: 记录与GitHub仓库的同步状态
 */
@Entity(tableName = "github_sync_records")
data class GithubSyncEntity(
    @PrimaryKey
    override val id: String,

    @ColumnInfo(name = "repo_owner")
    val repoOwner: String,

    @ColumnInfo(name = "repo_name")
    val repoName: String,

    @ColumnInfo(name = "repo_url")
    val repoUrl: String,

    @ColumnInfo(name = "branch")
    val branch: String = "main",

    @ColumnInfo(name = "commit_sha")
    val commitSha: String? = null,

    @ColumnInfo(name = "commit_message")
    val commitMessage: String? = null,

    @ColumnInfo(name = "sync_type")
    val syncType: String, // FULL, INCREMENTAL, DATA_ONLY

    @ColumnInfo(name = "status")
    val status: String, // PENDING, SYNCING, COMPLETED, FAILED, CONFLICT

    @ColumnInfo(name = "records_synced")
    val recordsSynced: Int = 0,

    @ColumnInfo(name = "total_records")
    val totalRecords: Int = 0,

    @ColumnInfo(name = "error_message")
    val errorMessage: String? = null,

    @ColumnInfo(name = "last_sync_time")
    val lastSyncTime: Instant? = null,

    @ColumnInfo(name = "access_token_id")
    val accessTokenId: String? = null, // 关联加密存储的token

    @ColumnInfo(name = "auto_sync_enabled")
    val autoSyncEnabled: Boolean = false,

    @ColumnInfo(name = "sync_interval_minutes")
    val syncIntervalMinutes: Int = 60,

    override val createdAt: Instant = Instant.now(),
    override val updatedAt: Instant = Instant.now(),
    override val isDeleted: Boolean = false,
    override val syncStatus: String = BaseEntityDefaults.SYNC_STATUS,
    override val serverVersion: Long = BaseEntityDefaults.SERVER_VERSION
)
