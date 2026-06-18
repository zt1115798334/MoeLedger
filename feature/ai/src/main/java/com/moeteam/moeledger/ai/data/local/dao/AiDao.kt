package com.moeteam.moeledger.ai.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.moeteam.moeledger.ai.data.local.entity.*
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.time.Instant

// ==========================================
// AI 分析记录 DAO
// ==========================================

@Dao
interface AiAnalysisDao {

    @Query("""
        SELECT * FROM ai_analyses 
        WHERE is_deleted = 0 
        ORDER BY created_at DESC
    """)
    fun getAllFlow(): Flow<List<AiAnalysisEntity>>

    @Query("""
        SELECT * FROM ai_analyses 
        WHERE type = :type AND is_deleted = 0 
        ORDER BY created_at DESC
    """)
    fun getByTypeFlow(type: String): Flow<List<AiAnalysisEntity>>

    @Query("""
        SELECT * FROM ai_analyses 
        WHERE is_favorite = 1 AND is_deleted = 0 
        ORDER BY created_at DESC
    """)
    fun getFavoritesFlow(): Flow<List<AiAnalysisEntity>>

    @Query("SELECT * FROM ai_analyses WHERE id = :id AND is_deleted = 0")
    suspend fun getById(id: String): AiAnalysisEntity?

    @Query("SELECT * FROM ai_analyses WHERE id = :id AND is_deleted = 0")
    fun getByIdFlow(id: String): Flow<AiAnalysisEntity?>

    @Query("""
        SELECT * FROM ai_analyses 
        WHERE title LIKE '%' || :query || '%' 
        OR summary LIKE '%' || :query || '%'
        AND is_deleted = 0 
        ORDER BY created_at DESC
    """)
    fun searchFlow(query: String): Flow<List<AiAnalysisEntity>>

    @Query("SELECT COUNT(*) FROM ai_analyses WHERE is_deleted = 0")
    suspend fun getCount(): Int

    @Query("SELECT SUM(tokens_used) FROM ai_analyses WHERE is_deleted = 0")
    suspend fun getTotalTokensUsed(): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(analysis: AiAnalysisEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(analyses: List<AiAnalysisEntity>)

    @Update
    suspend fun update(analysis: AiAnalysisEntity)

    @Query("""
        UPDATE ai_analyses 
        SET is_favorite = :isFavorite 
        WHERE id = :id
    """)
    suspend fun updateFavorite(id: String, isFavorite: Boolean)

    @Query("""
        UPDATE ai_analyses 
        SET is_deleted = 1 
        WHERE id = :id
    """)
    suspend fun softDelete(id: String)

    @Query("DELETE FROM ai_analyses WHERE is_deleted = 1")
    suspend fun permanentlyDeleteSoftDeleted()

    @Query("DELETE FROM ai_analyses")
    suspend fun clearAll()
}

// ==========================================
// AI 配置 DAO
// ==========================================

@Dao
interface AiConfigDao {

    @Query("SELECT * FROM ai_configs WHERE provider = :provider LIMIT 1")
    suspend fun getByProvider(provider: String): AiConfigEntity?

    @Query("SELECT * FROM ai_configs WHERE provider = :provider LIMIT 1")
    fun getByProviderFlow(provider: String): Flow<AiConfigEntity?>

    @Query("SELECT * FROM ai_configs WHERE is_enabled = 1")
    fun getEnabledFlow(): Flow<List<AiConfigEntity>>

    @Query("SELECT * FROM ai_configs WHERE is_enabled = 1")
    suspend fun getEnabled(): List<AiConfigEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(config: AiConfigEntity)

    @Update
    suspend fun update(config: AiConfigEntity)

    @Query("DELETE FROM ai_configs WHERE provider = :provider")
    suspend fun deleteByProvider(provider: String)

    @Query("DELETE FROM ai_configs")
    suspend fun clearAll()
}

// ==========================================
// AI 使用统计 DAO
// ==========================================

@Dao
interface AiUsageStatsDao {

    @Query("""
        SELECT * FROM ai_usage_stats 
        WHERE provider = :provider 
        ORDER BY date DESC
    """)
    fun getByProviderFlow(provider: String): Flow<List<AiUsageStatsEntity>>

    @Query("""
        SELECT * FROM ai_usage_stats 
        WHERE provider = :provider AND date = :date 
        LIMIT 1
    """)
    suspend fun getByProviderAndDate(provider: String, date: String): AiUsageStatsEntity?

    @Query("""
        SELECT SUM(total_tokens) FROM ai_usage_stats 
        WHERE provider = :provider
    """)
    suspend fun getTotalTokensByProvider(provider: String): Int?

    @Query("""
        SELECT SUM(total_cost) FROM ai_usage_stats 
        WHERE provider = :provider
    """)
    suspend fun getTotalCostByProvider(provider: String): BigDecimal?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(stats: AiUsageStatsEntity)

    @Update
    suspend fun update(stats: AiUsageStatsEntity)

    @Query("""
        UPDATE ai_usage_stats 
        SET request_count = request_count + :requestCount,
            total_tokens = total_tokens + :tokens,
            total_cost = total_cost + :cost,
            updated_at = :updatedAt
        WHERE provider = :provider AND date = :date
    """)
    suspend fun updateStats(
        provider: String,
        date: String,
        requestCount: Int,
        tokens: Int,
        cost: BigDecimal,
        updatedAt: Instant
    )

    @Query("DELETE FROM ai_usage_stats")
    suspend fun clearAll()
}
