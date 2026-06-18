package com.moeteam.moeledger.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.moeteam.moeledger.database.entity.AiAnalysisEntity
import kotlinx.coroutines.flow.Flow

/**
 * AI分析记录 DAO
 */
@Dao
interface AiAnalysisDao {

    @Query("SELECT * FROM ai_analysis_records WHERE is_deleted = 0 ORDER BY created_at DESC")
    fun getAllFlow(): Flow<List<AiAnalysisEntity>>

    @Query("SELECT * FROM ai_analysis_records WHERE id = :id AND is_deleted = 0")
    suspend fun getById(id: String): AiAnalysisEntity?

    @Query("SELECT * FROM ai_analysis_records WHERE id = :id AND is_deleted = 0")
    fun getByIdFlow(id: String): Flow<AiAnalysisEntity?>

    @Query("SELECT * FROM ai_analysis_records WHERE analysis_type = :type AND is_deleted = 0 ORDER BY created_at DESC")
    fun getByTypeFlow(type: String): Flow<List<AiAnalysisEntity>>

    @Query("SELECT * FROM ai_analysis_records WHERE is_favorite = 1 AND is_deleted = 0 ORDER BY created_at DESC")
    fun getFavoritesFlow(): Flow<List<AiAnalysisEntity>>

    @Query("SELECT * FROM ai_analysis_records WHERE title LIKE '%' || :query || '%' AND is_deleted = 0 ORDER BY created_at DESC")
    fun searchFlow(query: String): Flow<List<AiAnalysisEntity>>

    @Query("SELECT * FROM ai_analysis_records WHERE date_range_start >= :startDate AND date_range_end <= :endDate AND is_deleted = 0 ORDER BY created_at DESC")
    fun getByDateRangeFlow(startDate: String, endDate: String): Flow<List<AiAnalysisEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(analysis: AiAnalysisEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(analyses: List<AiAnalysisEntity>)

    @Update
    suspend fun update(analysis: AiAnalysisEntity)

    @Query("UPDATE ai_analysis_records SET is_favorite = :isFavorite, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateFavorite(id: String, isFavorite: Boolean, updatedAt: Long)

    @Query("UPDATE ai_analysis_records SET is_deleted = 1, updated_at = :updatedAt WHERE id = :id")
    suspend fun softDelete(id: String, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM ai_analysis_records WHERE is_deleted = 0")
    suspend fun getCount(): Int

    @Query("DELETE FROM ai_analysis_records WHERE is_deleted = 1")
    suspend fun permanentlyDeleteSoftDeleted()

    @Query("DELETE FROM ai_analysis_records")
    suspend fun clearAll()
}
