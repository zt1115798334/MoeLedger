package com.moeteam.moeledger.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.moeteam.moeledger.database.entity.AttachmentEntity
import kotlinx.coroutines.flow.Flow

/**
 * 附件 DAO
 */
@Dao
interface AttachmentDao {

    @Query("SELECT * FROM attachments WHERE transaction_id = :transactionId AND is_deleted = 0 ORDER BY created_at ASC")
    fun getByTransactionIdFlow(transactionId: String): Flow<List<AttachmentEntity>>

    @Query("SELECT * FROM attachments WHERE id = :id AND is_deleted = 0")
    suspend fun getById(id: String): AttachmentEntity?

    @Query("SELECT * FROM attachments WHERE id = :id AND is_deleted = 0")
    fun getByIdFlow(id: String): Flow<AttachmentEntity?>

    @Query("SELECT * FROM attachments WHERE file_type = :fileType AND is_deleted = 0 ORDER BY created_at DESC")
    fun getByFileTypeFlow(fileType: String): Flow<List<AttachmentEntity>>

    @Query("SELECT * FROM attachments WHERE is_deleted = 0 ORDER BY created_at DESC")
    fun getAllFlow(): Flow<List<AttachmentEntity>>

    @Query("SELECT * FROM attachments WHERE file_name LIKE '%' || :query || '%' AND is_deleted = 0")
    fun searchFlow(query: String): Flow<List<AttachmentEntity>>

    @Query("SELECT SUM(file_size) FROM attachments WHERE is_deleted = 0")
    suspend fun getTotalFileSize(): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(attachment: AttachmentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(attachments: List<AttachmentEntity>)

    @Update
    suspend fun update(attachment: AttachmentEntity)

    @Query("UPDATE attachments SET is_deleted = 1, updated_at = :updatedAt WHERE id = :id")
    suspend fun softDelete(id: String, updatedAt: Long)

    @Query("UPDATE attachments SET is_deleted = 1, updated_at = :updatedAt WHERE transaction_id = :transactionId")
    suspend fun softDeleteByTransactionId(transactionId: String, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM attachments WHERE is_deleted = 0")
    suspend fun getCount(): Int

    @Query("DELETE FROM attachments WHERE is_deleted = 1")
    suspend fun permanentlyDeleteSoftDeleted()

    @Query("DELETE FROM attachments")
    suspend fun clearAll()
}
