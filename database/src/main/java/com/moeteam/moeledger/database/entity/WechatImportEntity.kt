package com.moeteam.moeledger.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

/**
 * 微信账单导入记录实体
 * 功能: 记录微信账单导入的状态和详情
 */
@Entity(tableName = "wechat_imports")
data class WechatImportEntity(
    @PrimaryKey
    override val id: String,

    @ColumnInfo(name = "file_name")
    val fileName: String,

    @ColumnInfo(name = "file_path")
    val filePath: String,

    @ColumnInfo(name = "file_hash")
    val fileHash: String, // 文件哈希，防止重复导入

    @ColumnInfo(name = "total_records")
    val totalRecords: Int, // 总记录数

    @ColumnInfo(name = "imported_records")
    val importedRecords: Int = 0, // 已导入数

    @ColumnInfo(name = "skipped_records")
    val skippedRecords: Int = 0, // 跳过数(重复)

    @ColumnInfo(name = "failed_records")
    val failedRecords: Int = 0, // 失败数

    @ColumnInfo(name = "status")
    val status: String, // PENDING, PROCESSING, COMPLETED, FAILED

    @ColumnInfo(name = "date_range_start")
    val dateRangeStart: String? = null, // 账单日期范围

    @ColumnInfo(name = "date_range_end")
    val dateRangeEnd: String? = null,

    @ColumnInfo(name = "error_message")
    val errorMessage: String? = null,

    @ColumnInfo(name = "mapping_config")
    val mappingConfig: String? = null, // 字段映射配置(JSON)

    override val createdAt: Instant = Instant.now(),
    override val updatedAt: Instant = Instant.now(),
    override val isDeleted: Boolean = false,
    override val syncStatus: String = BaseEntityDefaults.SYNC_STATUS,
    override val serverVersion: Long = BaseEntityDefaults.SERVER_VERSION
)
