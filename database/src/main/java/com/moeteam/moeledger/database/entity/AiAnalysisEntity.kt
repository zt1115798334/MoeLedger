package com.moeteam.moeledger.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

/**
 * AI分析记录实体
 * 功能: 存储AI对用户财务数据的分析结果
 */
@Entity(tableName = "ai_analysis_records")
data class AiAnalysisEntity(
    @PrimaryKey
    override val id: String,

    @ColumnInfo(name = "analysis_type")
    val analysisType: String, // SPENDING_PATTERN, SAVINGS_GOAL, INVESTMENT, DEBT_ADVICE, MONTHLY_SUMMARY

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "summary")
    val summary: String, // 分析摘要

    @ColumnInfo(name = "detail")
    val detail: String? = null, // 详细分析(JSON)

    @ColumnInfo(name = "date_range_start")
    val dateRangeStart: String? = null,

    @ColumnInfo(name = "date_range_end")
    val dateRangeEnd: String? = null,

    @ColumnInfo(name = "data_snapshot")
    val dataSnapshot: String? = null, // 分析时的数据快照(JSON)

    @ColumnInfo(name = "ai_model")
    val aiModel: String? = null, // 使用的AI模型

    @ColumnInfo(name = "tokens_used")
    val tokensUsed: Int? = null, // 消耗的token数

    @ColumnInfo(name = "confidence_score")
    val confidenceScore: Float? = null, // 置信度

    @ColumnInfo(name = "is_favorite")
    val isFavorite: Boolean = false,

    @ColumnInfo(name = "tags")
    val tags: String? = null, // 分析标签(JSON数组)

    override val createdAt: Instant = Instant.now(),
    override val updatedAt: Instant = Instant.now(),
    override val isDeleted: Boolean = false,
    override val syncStatus: String = BaseEntityDefaults.SYNC_STATUS,
    override val serverVersion: Long = BaseEntityDefaults.SERVER_VERSION
)
