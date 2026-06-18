package com.moeteam.moeledger.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.moeteam.moeledger.database.entity.GithubSyncEntity
import kotlinx.coroutines.flow.Flow

/**
 * GitHub同步记录 DAO
 */
@Dao
interface GithubSyncDao {

    @Query("SELECT * FROM github_sync_records WHERE is_deleted = 0 ORDER BY created_at DESC")
    fun getAllFlow(): Flow<List<GithubSyncEntity>>

    @Query("SELECT * FROM github_sync_records WHERE id = :id AND is_deleted = 0")
    suspend fun getById(id: String): GithubSyncEntity?

    @Query("SELECT * FROM github_sync_records WHERE id = :id AND is_deleted = 0")
    fun getByIdFlow(id: String): Flow<GithubSyncEntity?>

    @Query("SELECT * FROM github_sync_records WHERE status = :status AND is_deleted = 0 ORDER BY created_at DESC")
    fun getByStatusFlow(status: String): Flow<List<GithubSyncEntity>>

    @Query("SELECT * FROM github_sync_records WHERE repo_owner = :owner AND repo_name = :repo AND is_deleted = 0")
    suspend fun getByRepo(owner: String, repo: String): GithubSyncEntity?

    @Query("SELECT * FROM github_sync_records WHERE auto_sync_enabled = 1 AND is_deleted = 0")
    fun getAutoSyncEnabledFlow(): Flow<List<GithubSyncEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(sync: GithubSyncEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(syncs: List<GithubSyncEntity>)

    @Update
    suspend fun update(sync: GithubSyncEntity)

    @Query("UPDATE github_sync_records SET status = :status, commit_sha = :commitSha, commit_message = :commitMessage, records_synced = :recordsSynced, last_sync_time = :lastSyncTime, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateSyncProgress(id: String, status: String, commitSha: String?, commitMessage: String?, recordsSynced: Int, lastSyncTime: Long, updatedAt: Long)

    @Query("UPDATE github_sync_records SET auto_sync_enabled = :enabled, sync_interval_minutes = :interval, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateAutoSync(id: String, enabled: Boolean, interval: Int, updatedAt: Long)

    @Query("UPDATE github_sync_records SET is_deleted = 1, updated_at = :updatedAt WHERE id = :id")
    suspend fun softDelete(id: String, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM github_sync_records WHERE is_deleted = 0")
    suspend fun getCount(): Int

    @Query("DELETE FROM github_sync_records WHERE is_deleted = 1")
    suspend fun permanentlyDeleteSoftDeleted()

    @Query("DELETE FROM github_sync_records")
    suspend fun clearAll()
}
