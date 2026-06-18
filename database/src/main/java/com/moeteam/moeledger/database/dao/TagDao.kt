package com.moeteam.moeledger.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.moeteam.moeledger.database.entity.TagEntity
import kotlinx.coroutines.flow.Flow

/**
 * 标签 DAO
 */
@Dao
interface TagDao {

    @Query("SELECT * FROM tags WHERE is_deleted = 0 ORDER BY sort_order ASC")
    fun getAllFlow(): Flow<List<TagEntity>>

    @Query("SELECT * FROM tags WHERE id = :id AND is_deleted = 0")
    suspend fun getById(id: String): TagEntity?

    @Query("SELECT * FROM tags WHERE id = :id AND is_deleted = 0")
    fun getByIdFlow(id: String): Flow<TagEntity?>

    @Query("SELECT * FROM tags WHERE name LIKE '%' || :query || '%' AND is_deleted = 0")
    fun searchFlow(query: String): Flow<List<TagEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tag: TagEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tags: List<TagEntity>)

    @Update
    suspend fun update(tag: TagEntity)

    @Query("UPDATE tags SET sort_order = :sortOrder, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateSortOrder(id: String, sortOrder: Int, updatedAt: Long)

    @Query("UPDATE tags SET is_deleted = 1, updated_at = :updatedAt WHERE id = :id")
    suspend fun softDelete(id: String, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM tags WHERE is_deleted = 0")
    suspend fun getCount(): Int

    @Query("DELETE FROM tags WHERE is_deleted = 1")
    suspend fun permanentlyDeleteSoftDeleted()

    @Query("DELETE FROM tags")
    suspend fun clearAll()
}
