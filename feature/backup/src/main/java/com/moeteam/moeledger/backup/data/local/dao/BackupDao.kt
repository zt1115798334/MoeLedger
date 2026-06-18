package com.moeteam.moeledger.backup.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.moeteam.moeledger.backup.data.local.entity.*
import kotlinx.coroutines.flow.Flow
import java.time.Instant

// ==========================================
// OAuth Token DAO
// ==========================================

@Dao
interface OAuthTokenDao {
    
    @Query("SELECT * FROM oauth_tokens WHERE provider = :provider LIMIT 1")
    suspend fun getByProvider(provider: String): OAuthTokenEntity?
    
    @Query("SELECT * FROM oauth_tokens WHERE provider = :provider LIMIT 1")
    fun getByProviderFlow(provider: String): Flow<OAuthTokenEntity?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(token: OAuthTokenEntity)
    
    @Update
    suspend fun update(token: OAuthTokenEntity)
    
    @Query("DELETE FROM oauth_tokens WHERE provider = :provider")
    suspend fun deleteByProvider(provider: String)
    
    @Query("DELETE FROM oauth_tokens")
    suspend fun clearAll()
}

// ==========================================
// 云用户 DAO
// ==========================================

@Dao
interface CloudUserDao {
    
    @Query("SELECT * FROM cloud_users WHERE provider = :provider LIMIT 1")
    suspend fun getByProvider(provider: String): CloudUserEntity?
    
    @Query("SELECT * FROM cloud_users WHERE provider = :provider LIMIT 1")
    fun getByProviderFlow(provider: String): Flow<CloudUserEntity?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: CloudUserEntity)
    
    @Update
    suspend fun update(user: CloudUserEntity)
    
    @Query("DELETE FROM cloud_users WHERE provider = :provider")
    suspend fun deleteByProvider(provider: String)
    
    @Query("DELETE FROM cloud_users")
    suspend fun clearAll()
}

// ==========================================
// 仓库 DAO
// ==========================================

@Dao
interface RepositoryDao {
    
    @Query("SELECT * FROM cloud_repositories WHERE provider = :provider ORDER BY updated_at DESC")
    fun getByProviderFlow(provider: String): Flow<List<RepositoryEntity>>
    
    @Query("SELECT * FROM cloud_repositories WHERE provider = :provider ORDER BY updated_at DESC")
    suspend fun getByProvider(provider: String): List<RepositoryEntity>
    
    @Query("SELECT * FROM cloud_repositories WHERE provider = :provider AND name = :name LIMIT 1")
    suspend fun getByProviderAndName(provider: String, name: String): RepositoryEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(repository: RepositoryEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(repositories: List<RepositoryEntity>)
    
    @Update
    suspend fun update(repository: RepositoryEntity)
    
    @Query("DELETE FROM cloud_repositories WHERE provider = :provider")
    suspend fun deleteByProvider(provider: String)
    
    @Query("DELETE FROM cloud_repositories")
    suspend fun clearAll()
}

// ==========================================
// 备份记录 DAO
// ==========================================

@Dao
interface BackupRecordDao {
    
    @Query("""
        SELECT * FROM backup_records 
        ORDER BY created_at DESC
    """)
    fun getAllFlow(): Flow<List<BackupRecordEntity>>
    
    @Query("""
        SELECT * FROM backup_records 
        WHERE provider = :provider 
        ORDER BY created_at DESC
    """)
    fun getByProviderFlow(provider: String): Flow<List<BackupRecordEntity>>
    
    @Query("""
        SELECT * FROM backup_records 
        WHERE status = :status 
        ORDER BY created_at DESC
    """)
    fun getByStatusFlow(status: String): Flow<List<BackupRecordEntity>>
    
    @Query("SELECT * FROM backup_records WHERE id = :id")
    suspend fun getById(id: String): BackupRecordEntity?
    
    @Query("SELECT * FROM backup_records WHERE id = :id")
    fun getByIdFlow(id: String): Flow<BackupRecordEntity?>
    
    @Query("""
        SELECT * FROM backup_records 
        ORDER BY created_at DESC 
        LIMIT 1
    """)
    suspend fun getLatest(): BackupRecordEntity?
    
    @Query("""
        SELECT * FROM backup_records 
        WHERE provider = :provider 
        ORDER BY created_at DESC 
        LIMIT 1
    """)
    suspend fun getLatestByProvider(provider: String): BackupRecordEntity?
    
    @Query("SELECT COUNT(*) FROM backup_records")
    suspend fun getCount(): Int
    
    @Query("SELECT SUM(file_size) FROM backup_records WHERE status = 'COMPLETED'")
    suspend fun getTotalSize(): Long?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: BackupRecordEntity)
    
    @Update
    suspend fun update(record: BackupRecordEntity)
    
    @Query("""
        UPDATE backup_records 
        SET status = :status, 
            progress = :progress,
            updated_at = :updatedAt
        WHERE id = :id
    """)
    suspend fun updateProgress(id: String, status: String, progress: Float, updatedAt: Instant)
    
    @Query("DELETE FROM backup_records WHERE id = :id")
    suspend fun deleteById(id: String)
    
    @Query("""
        DELETE FROM backup_records 
        WHERE id NOT IN (
            SELECT id FROM backup_records 
            ORDER BY created_at DESC 
            LIMIT :keepCount
        )
    """)
    suspend fun keepLatest(keepCount: Int)
    
    @Query("DELETE FROM backup_records")
    suspend fun clearAll()
}

// ==========================================
// 备份配置 DAO
// ==========================================

@Dao
interface BackupConfigDao {
    
    @Query("SELECT * FROM backup_configs WHERE provider = :provider LIMIT 1")
    suspend fun getByProvider(provider: String): BackupConfigEntity?
    
    @Query("SELECT * FROM backup_configs WHERE provider = :provider LIMIT 1")
    fun getByProviderFlow(provider: String): Flow<BackupConfigEntity?>
    
    @Query("SELECT * FROM backup_configs WHERE auto_backup = 1")
    suspend fun getAutoBackupConfigs(): List<BackupConfigEntity>
    
    @Query("SELECT * FROM backup_configs WHERE auto_backup = 1")
    fun getAutoBackupConfigsFlow(): Flow<List<BackupConfigEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(config: BackupConfigEntity)
    
    @Update
    suspend fun update(config: BackupConfigEntity)
    
    @Query("DELETE FROM backup_configs WHERE provider = :provider")
    suspend fun deleteByProvider(provider: String)
    
    @Query("DELETE FROM backup_configs")
    suspend fun clearAll()
}

// ==========================================
// 同步状态 DAO
// ==========================================

@Dao
interface SyncStateDao {
    
    @Query("SELECT * FROM sync_states WHERE id = 'current' LIMIT 1")
    suspend fun get(): SyncStateEntity?
    
    @Query("SELECT * FROM sync_states WHERE id = 'current' LIMIT 1")
    fun getFlow(): Flow<SyncStateEntity?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(state: SyncStateEntity)
    
    @Update
    suspend fun update(state: SyncStateEntity)
    
    @Query("""
        UPDATE sync_states 
        SET status = :status, 
            progress = :progress,
            message = :message,
            updated_at = :updatedAt
        WHERE id = 'current'
    """)
    suspend fun updateProgress(status: String, progress: Float, message: String?, updatedAt: Instant)
    
    @Query("DELETE FROM sync_states")
    suspend fun clearAll()
}
