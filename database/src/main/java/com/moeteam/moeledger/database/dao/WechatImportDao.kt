package com.moeteam.moeledger.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.moeteam.moeledger.database.entity.WechatImportEntity
import kotlinx.coroutines.flow.Flow

/**
 * 微信导入 DAO
 */
@Dao
interface WechatImportDao {

    @Query("SELECT * FROM wechat_imports WHERE is_deleted = 0 ORDER BY created_at DESC")
    fun getAllFlow(): Flow<List<WechatImportEntity>>

    @Query("SELECT * FROM wechat_imports WHERE id = :id AND is_deleted = 0")
    suspend fun getById(id: String): WechatImportEntity?

    @Query("SELECT * FROM wechat_imports WHERE id = :id AND is_deleted = 0")
    fun getByIdFlow(id: String): Flow<WechatImportEntity?>

    @Query("SELECT * FROM wechat_imports WHERE status = :status AND is_deleted = 0 ORDER BY created_at DESC")
    fun getByStatusFlow(status: String): Flow<List<WechatImportEntity>>

    @Query("SELECT * FROM wechat_imports WHERE file_hash = :fileHash AND is_deleted = 0")
    suspend fun getByFileHash(fileHash: String): WechatImportEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(import: WechatImportEntity)

    @Update
    suspend fun update(import: WechatImportEntity)

    @Query("UPDATE wechat_imports SET status = :status, imported_records = :imported, skipped_records = :skipped, failed_records = :failed, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateProgress(id: String, status: String, imported: Int, skipped: Int, failed: Int, updatedAt: Long)

    @Query("UPDATE wechat_imports SET is_deleted = 1, updated_at = :updatedAt WHERE id = :id")
    suspend fun softDelete(id: String, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM wechat_imports WHERE is_deleted = 0")
    suspend fun getCount(): Int

    @Query("DELETE FROM wechat_imports WHERE is_deleted = 1")
    suspend fun permanentlyDeleteSoftDeleted()

    @Query("DELETE FROM wechat_imports")
    suspend fun clearAll()
}
