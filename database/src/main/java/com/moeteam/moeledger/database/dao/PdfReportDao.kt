package com.moeteam.moeledger.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.moeteam.moeledger.database.entity.PdfReportEntity
import kotlinx.coroutines.flow.Flow

/**
 * PDF报告 DAO
 */
@Dao
interface PdfReportDao {

    @Query("SELECT * FROM pdf_reports WHERE is_deleted = 0 ORDER BY created_at DESC")
    fun getAllFlow(): Flow<List<PdfReportEntity>>

    @Query("SELECT * FROM pdf_reports WHERE id = :id AND is_deleted = 0")
    suspend fun getById(id: String): PdfReportEntity?

    @Query("SELECT * FROM pdf_reports WHERE id = :id AND is_deleted = 0")
    fun getByIdFlow(id: String): Flow<PdfReportEntity?>

    @Query("SELECT * FROM pdf_reports WHERE report_type = :type AND is_deleted = 0 ORDER BY created_at DESC")
    fun getByTypeFlow(type: String): Flow<List<PdfReportEntity>>

    @Query("SELECT * FROM pdf_reports WHERE status = :status AND is_deleted = 0 ORDER BY created_at DESC")
    fun getByStatusFlow(status: String): Flow<List<PdfReportEntity>>

    @Query("SELECT * FROM pdf_reports WHERE title LIKE '%' || :query || '%' AND is_deleted = 0 ORDER BY created_at DESC")
    fun searchFlow(query: String): Flow<List<PdfReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(report: PdfReportEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(reports: List<PdfReportEntity>)

    @Update
    suspend fun update(report: PdfReportEntity)

    @Query("UPDATE pdf_reports SET status = :status, error_message = :errorMessage, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateStatus(id: String, status: String, errorMessage: String?, updatedAt: Long)

    @Query("UPDATE pdf_reports SET is_shared = :isShared, share_url = :shareUrl, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateShareStatus(id: String, isShared: Boolean, shareUrl: String?, updatedAt: Long)

    @Query("UPDATE pdf_reports SET is_deleted = 1, updated_at = :updatedAt WHERE id = :id")
    suspend fun softDelete(id: String, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM pdf_reports WHERE is_deleted = 0")
    suspend fun getCount(): Int

    @Query("DELETE FROM pdf_reports WHERE is_deleted = 1")
    suspend fun permanentlyDeleteSoftDeleted()

    @Query("DELETE FROM pdf_reports")
    suspend fun clearAll()
}
