package com.moeteam.moeledger.database.entity

import androidx.room.ColumnInfo
import java.time.Instant

/**
 * 基础实体类 - 所有实体的父类
 * 包含通用字段: id, 创建时间, 更新时间, 删除标记, 同步状态, 版本号
 */
interface BaseEntity {
    val id: String
    @ColumnInfo(name = "created_at") val createdAt: Instant
    @ColumnInfo(name = "updated_at") val updatedAt: Instant
    @ColumnInfo(name = "is_deleted") val isDeleted: Boolean
    @ColumnInfo(name = "sync_status") val syncStatus: String
    @ColumnInfo(name = "server_version") val serverVersion: Long
}

/**
 * 同步状态枚举
 */
enum class SyncStatus {
    SYNCED,      // 已同步
    PENDING,     // 待同步
    CONFLICT,    // 冲突
    LOCAL_ONLY   // 仅本地
}

/**
 * 默认基础字段值
 */
object BaseEntityDefaults {
    const val SYNC_STATUS = "LOCAL_ONLY"
    const val SERVER_VERSION = 0L
    const val IS_DELETED = false
}
