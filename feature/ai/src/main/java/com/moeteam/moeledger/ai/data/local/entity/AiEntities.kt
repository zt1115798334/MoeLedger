package com.moeteam.moeledger.ai.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.time.Instant

// ==========================================
// AI 分析记录 Entity
// ==========================================

@Entity(
    tableName = "ai_analyses",
    indices = [
        Index(value = ["type"]),
        Index(value = ["provider"]),
        Index(value = ["created_at"]),
        Index(value = ["is_favorite"])
    ]
)
data class AiAnalysisEntity(
    @PrimaryKey
    val id: String,
    
    @ColumnInfo(name = "type")
    val type: String,
    
    @ColumnInfo(name = "provider")
    val provider: String,
    
    @ColumnInfo(name = "title")
    val title: String,
    
    @ColumnInfo(name = "summary")
    val summary: String,
    
    @ColumnInfo(name = "insights_json")
    val insightsJson: String,
    
    @ColumnInfo(name = "recommendations_json")
    val recommendationsJson: String,
    
    @ColumnInfo(name = "score")
    val score: Float?,
    
    @ColumnInfo(name = "confidence")
    val confidence: Float?,
    
    @ColumnInfo(name = "model")
    val model: String?,
    
    @ColumnInfo(name = "tokens_used")
    val tokensUsed: Int?,
    
    @ColumnInfo(name = "raw_data")
    val rawData: String?,
    
    @ColumnInfo(name = "is_favorite")
    val isFavorite: Boolean = false,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Instant,
    
    @ColumnInfo(name = "is_deleted")
    val isDeleted: Boolean = false
)

// ==========================================
// AI 配置 Entity
// ==========================================

@Entity(
    tableName = "ai_configs",
    indices = [
        Index(value = ["provider"], unique = true)
    ]
)
data class AiConfigEntity(
    @PrimaryKey
    val id: String,
    
    @ColumnInfo(name = "provider")
    val provider: String,
    
    @ColumnInfo(name = "api_key")
    val apiKey: String,
    
    @ColumnInfo(name = "base_url")
    val baseUrl: String?,
    
    @ColumnInfo(name = "model")
    val model: String?,
    
    @ColumnInfo(name = "max_tokens")
    val maxTokens: Int = 2000,
    
    @ColumnInfo(name = "temperature")
    val temperature: Float = 0.7f,
    
    @ColumnInfo(name = "is_enabled")
    val isEnabled: Boolean = true,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Instant,
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Instant
)

// ==========================================
// AI 使用统计 Entity
// ==========================================

@Entity(
    tableName = "ai_usage_stats",
    indices = [
        Index(value = ["provider"]),
        Index(value = ["date"])
    ]
)
data class AiUsageStatsEntity(
    @PrimaryKey
    val id: String,
    
    @ColumnInfo(name = "provider")
    val provider: String,
    
    @ColumnInfo(name = "date")
    val date: String, // YYYY-MM-DD
    
    @ColumnInfo(name = "request_count")
    val requestCount: Int = 0,
    
    @ColumnInfo(name = "total_tokens")
    val totalTokens: Int = 0,
    
    @ColumnInfo(name = "total_cost")
    val totalCost: BigDecimal = BigDecimal.ZERO,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Instant,
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Instant
)
