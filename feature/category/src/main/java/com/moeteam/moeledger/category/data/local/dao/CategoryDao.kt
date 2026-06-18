package com.moeteam.moeledger.category.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.moeteam.moeledger.category.data.local.entity.*
import kotlinx.coroutines.flow.Flow
import java.time.Instant

// ==========================================
// 分类 DAO
// ==========================================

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
    fun getDefaultByTypeFlow(type: String): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE is_hidden = 0 AND is_deleted = 0 ORDER BY sort_order ASC")
    fun getVisibleFlow(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE usage_count > 0 AND is_deleted = 0 ORDER BY usage_count DESC LIMIT :limit")
    fun getMostUsedFlow(limit: Int = 10): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE last_used_at IS NOT NULL AND is_deleted = 0 ORDER BY last_used_at DESC LIMIT :limit")
    fun getRecentlyUsedFlow(limit: Int = 10): Flow<List<CategoryEntity>>

    @Query("SELECT COUNT(*) FROM categories WHERE is_deleted = 0")
    suspend fun getCount(): Int

    @Query("SELECT COUNT(*) FROM categories WHERE type = :type AND is_deleted = 0")
    suspend fun getCountByType(type: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CategoryEntity>)

    @Update
    suspend fun update(category: CategoryEntity)

    @Query("UPDATE categories SET usage_count = usage_count + 1, last_used_at = :usedAt, updated_at = :updatedAt WHERE id = :id")
    suspend fun incrementUsage(id: String, usedAt: Instant, updatedAt: Instant)

    @Query("UPDATE categories SET is_hidden = :isHidden, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateVisibility(id: String, isHidden: Boolean, updatedAt: Instant)

    @Query("UPDATE categories SET sort_order = :sortOrder, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateSortOrder(id: String, sortOrder: Int, updatedAt: Instant)

    @Query("UPDATE categories SET icon_id = :iconId, icon_name = :iconName, icon_type = :iconType, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateIcon(id: String, iconId: String, iconName: String, iconType: String, updatedAt: Instant)

    @Query("UPDATE categories SET color = :color, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateColor(id: String, color: String, updatedAt: Instant)

    @Query("UPDATE categories SET is_deleted = 1, updated_at = :updatedAt WHERE id = :id")
    suspend fun softDelete(id: String, updatedAt: Instant)

    @Query("DELETE FROM categories WHERE is_deleted = 1")
    suspend fun permanentlyDeleteSoftDeleted()

    @Query("DELETE FROM categories")
    suspend fun clearAll()
}

// ==========================================
// 图标收藏 DAO
// ==========================================

@Dao
interface IconFavoriteDao {

    @Query("SELECT * FROM icon_favorites ORDER BY sort_order ASC")
    fun getAllFlow(): Flow<List<IconFavoriteEntity>>

    @Query("SELECT * FROM icon_favorites WHERE icon_id = :iconId LIMIT 1")
    suspend fun getByIconId(iconId: String): IconFavoriteEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM icon_favorites WHERE icon_id = :iconId)")
    suspend fun isFavorite(iconId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: IconFavoriteEntity)

    @Query("DELETE FROM icon_favorites WHERE icon_id = :iconId")
    suspend fun deleteByIconId(iconId: String)

    @Query("DELETE FROM icon_favorites")
    suspend fun clearAll()
}

// ==========================================
// 图标使用记录 DAO
// ==========================================

@Dao
interface IconUsageRecordDao {

    @Query("SELECT * FROM icon_usage_records ORDER BY used_at DESC LIMIT :limit")
    fun getRecentFlow(limit: Int = 20): Flow<List<IconUsageRecordEntity>>

    @Query("SELECT icon_id, COUNT(*) as count FROM icon_usage_records GROUP BY icon_id ORDER BY count DESC LIMIT :limit")
    fun getMostUsedFlow(limit: Int = 20): Flow<List<IconUsageCountTuple>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: IconUsageRecordEntity)

    @Query("DELETE FROM icon_usage_records")
    suspend fun clearAll()
}

data class IconUsageCountTuple(
    @ColumnInfo(name = "icon_id") val iconId: String,
    val count: Int
)

// ==========================================
// 热门分类 DAO
// ==========================================

@Dao
interface PopularCategoryDao {

    @Query("SELECT * FROM popular_categories ORDER BY usage_count DESC LIMIT :limit")
    fun getPopularFlow(limit: Int = 20): Flow<List<PopularCategoryEntity>>

    @Query("SELECT * FROM popular_categories WHERE type = :type ORDER BY usage_count DESC")
    fun getByTypeFlow(type: String): Flow<List<PopularCategoryEntity>>

    @Query("SELECT * FROM popular_categories WHERE id = :id")
    suspend fun getById(id: String): PopularCategoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: PopularCategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<PopularCategoryEntity>)

    @Update
    suspend fun update(category: PopularCategoryEntity)

    @Query("UPDATE popular_categories SET usage_count = usage_count + 1 WHERE id = :id")
    suspend fun incrementUsage(id: String)

    @Query("DELETE FROM popular_categories WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM popular_categories")
    suspend fun clearAll()
}
