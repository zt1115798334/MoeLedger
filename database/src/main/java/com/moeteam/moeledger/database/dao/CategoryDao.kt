package com.moeteam.moeledger.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.moeteam.moeledger.database.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

/**
 * 分类 DAO
 */
@Dao
interface CategoryDao {

    @Query("SELECT * FROM categories WHERE is_deleted = 0 ORDER BY sort_order ASC")
    fun getAllFlow(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE type = :type AND is_deleted = 0 ORDER BY sort_order ASC")
    fun getByTypeFlow(type: String): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE type = :type AND parent_id IS NULL AND is_deleted = 0 ORDER BY sort_order ASC")
    fun getTopLevelByTypeFlow(type: String): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE parent_id = :parentId AND is_deleted = 0 ORDER BY sort_order ASC")
    fun getByParentIdFlow(parentId: String): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE id = :id AND is_deleted = 0")
    suspend fun getById(id: String): CategoryEntity?

    @Query("SELECT * FROM categories WHERE id = :id AND is_deleted = 0")
    fun getByIdFlow(id: String): Flow<CategoryEntity?>

    @Query("SELECT * FROM categories WHERE name LIKE '%' || :query || '%' AND is_deleted = 0")
    fun searchFlow(query: String): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE is_default = 1 AND type = :type AND is_deleted = 0")
    fun getDefaultCategories(type: String): Flow<List<CategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CategoryEntity>)

    @Update
    suspend fun update(category: CategoryEntity)

    @Query("UPDATE categories SET sort_order = :sortOrder, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateSortOrder(id: String, sortOrder: Int, updatedAt: Long)

    @Query("UPDATE categories SET is_visible = :isVisible, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateVisibility(id: String, isVisible: Boolean, updatedAt: Long)

    @Query("UPDATE categories SET is_deleted = 1, updated_at = :updatedAt WHERE id = :id")
    suspend fun softDelete(id: String, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM categories WHERE is_deleted = 0")
    suspend fun getCount(): Int

    @Query("SELECT COUNT(*) FROM categories WHERE parent_id = :parentId AND is_deleted = 0")
    suspend fun getChildCount(parentId: String): Int

    @Query("DELETE FROM categories WHERE is_deleted = 1")
    suspend fun permanentlyDeleteSoftDeleted()

    @Query("DELETE FROM categories")
    suspend fun clearAll()
}
