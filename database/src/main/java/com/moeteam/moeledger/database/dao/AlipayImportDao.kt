package com.moeteam.moeledger.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.moeteam.moeledger.database.entity.AlipayImportEntity
import kotlinx.coroutines.flow.Flow

/**
 * 支付宝导入 DAO
 */
@Dao
interface AlipayImportDao {

    @Query("SELECT * FROM alipay_imports WHERE is_deleted = 0 ORDER BY created_at DESC")
    fun getAllFlow(): Flow<List<AlipayImportEntity>>

    @Query("SELECT * FROM alipay_imports WHERE id = :id AND is_deleted = 0")
    suspend fun getById(id: String): AlipayImportEntity?

    @Query("SELECT * FROM alipay_imports WHERE id = :id AND is_deleted = 0")
    fun getByIdFlow(id: String): Flow<AlipayImportEntity?>

    @Query("SELECT * FROM alipay_imports WHERE status = :status AND is_deleted = 0 ORDER BY created_at DESC")
    fun getByStatusFlow(status: String): Flow<List<AlipayImportEntity>>

    @Query("SELECT * FROM alipay_imports WHERE file_hash = :fileHash AND is_deleted = 0")
    suspend fun getByFileHash(fileHash: String): AlipayImportEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(import: AlipayImportEntity)

    @Update
    suspend fun update(import: AlipayImportEntity)

    @Query("UPDATE alipay_imports SET status = :status, imported_records = :imported, skipped_records = :skipped, failed_records = :failed, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateProgress(id: String, status: String, imported: Int, skipped: Int, failed: Int, updatedAt: Long)

    @Query("UPDATE alipay_imports SET is_deleted = 1, updated_at = :updatedAt WHERE id = :id")
    suspend fun softDelete(id: String, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM alipay_imports WHERE is_deleted = 0")
    suspend fun getCount(): Int

    @Query("DELETE FROM alipay_imports WHERE is_deleted = 1")
    suspend fun permanentlyDeleteSoftDeleted()

    @Query("DELETE FROM alipay_imports")
    suspend fun clearAll()
}
