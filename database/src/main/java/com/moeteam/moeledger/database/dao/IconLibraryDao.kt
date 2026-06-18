package com.moeteam.moeledger.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.moeteam.moeledger.database.entity.IconLibraryEntity
import kotlinx.coroutines.flow.Flow

/**
 * 图标库 DAO
 */
@Dao
interface IconLibraryDao {

    @Query("SELECT * FROM icon_library WHERE is_deleted = 0 ORDER BY category, name")
    fun getAllFlow(): Flow<List<IconLibraryEntity>>

    @Query("SELECT * FROM icon_library WHERE category = :category AND is_deleted = 0 ORDER BY name")
    fun getByCategoryFlow(category: String): Flow<List<IconLibraryEntity>>

    @Query("SELECT * FROM icon_library WHERE id = :id AND is_deleted = 0")
    suspend fun getById(id: String): IconLibraryEntity?

    @Query("SELECT * FROM icon_library WHERE icon_type = :iconType AND is_deleted = 0")
    fun getByIconTypeFlow(iconType: String): Flow<List<IconLibraryEntity>>

    @Query("SELECT * FROM icon_library WHERE name LIKE '%' || :query || '%' AND is_deleted = 0")
    fun searchFlow(query: String): Flow<List<IconLibraryEntity>>

    @Query("SELECT * FROM icon_library WHERE is_system = 1 AND is_deleted = 0")
    fun getSystemIcons(): Flow<List<IconLibraryEntity>>

    @Query("SELECT * FROM icon_library WHERE is_system = 0 AND is_deleted = 0")
    fun getCustomIcons(): Flow<List<IconLibraryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(icon: IconLibraryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(icons: List<IconLibraryEntity>)

    @Update
    suspend fun update(icon: IconLibraryEntity)

    @Query("UPDATE icon_library SET is_visible = :isVisible, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateVisibility(id: String, isVisible: Boolean, updatedAt: Long)

    @Query("UPDATE icon_library SET is_deleted = 1, updated_at = :updatedAt WHERE id = :id")
    suspend fun softDelete(id: String, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM icon_library WHERE is_deleted = 0")
    suspend fun getCount(): Int

    @Query("DELETE FROM icon_library WHERE is_deleted = 1")
    suspend fun permanentlyDeleteSoftDeleted()

    @Query("DELETE FROM icon_library")
    suspend fun clearAll()
}
