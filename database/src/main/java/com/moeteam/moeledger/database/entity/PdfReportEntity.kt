package com.moeteam.moeledger.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

/**
 * PDF报告记录实体
 * 功能: 存储用户生成的PDF报告信息
 */
@Entity(tableName = "pdf_reports")
data class PdfReportEntity(
    @PrimaryKey
    override val id: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "report_type")
    val reportType: String, // MONTHLY, YEARLY, CATEGORY, CUSTOM, TAX

    @ColumnInfo(name = "file_name")
    val fileName: String,

    @ColumnInfo(name = "file_path")
    val filePath: String,

    @ColumnInfo(name = "file_size")
    val fileSize: Long = 0,

    @ColumnInfo(name = "date_range_start")
    val dateRangeStart: String? = null,

    @ColumnInfo(name = "date_range_end")
    val dateRangeEnd: String? = null,

    @ColumnInfo(name = "include_charts")
    val includeCharts: Boolean = true,

    @ColumnInfo(name = "include_transactions")
    val includeTransactions: Boolean = true,

    @ColumnInfo(name = "template_id")
    val templateId: String? = null,

    @ColumnInfo(name = "generation_config")
    val generationConfig: String? = null, // 生成配置(JSON)

    @ColumnInfo(name = "status")
    val status: String, // GENERATING, COMPLETED, FAILED

    @ColumnInfo(name = "error_message")
    val errorMessage: String? = null,

    @ColumnInfo(name = "is_shared")
    val isShared: Boolean = false,

    @ColumnInfo(name = "share_url")
    val shareUrl: String? = null,

    override val createdAt: Instant = Instant.now(),
    override val updatedAt: Instant = Instant.now(),
    override val isDeleted: Boolean = false,
    override val syncStatus: String = BaseEntityDefaults.SYNC_STATUS,
    override val serverVersion: Long = BaseEntityDefaults.SERVER_VERSION
)
