package com.moeteam.moeledger.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Transaction
import com.moeteam.moeledger.database.entity.AccountEntity
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal

/**
 * 账户 DAO
 */
@Dao
interface AccountDao {

    @Query("SELECT * FROM accounts WHERE is_deleted = 0 ORDER BY sort_order ASC")
    fun getAllAccounts(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts WHERE is_deleted = 0 AND is_archived = 0 ORDER BY sort_order ASC")
    fun getActiveAccounts(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts WHERE id = :id AND is_deleted = 0")
    suspend fun getById(id: String): AccountEntity?

    @Query("SELECT * FROM accounts WHERE id = :id AND is_deleted = 0")
    fun getByIdFlow(id: String): Flow<AccountEntity?>

    @Query("SELECT * FROM accounts WHERE type = :type AND is_deleted = 0 ORDER BY sort_order ASC")
    fun getByType(type: String): Flow<List<AccountEntity>>

    @Query("SELECT SUM(current_balance) FROM accounts WHERE include_in_total = 1 AND is_deleted = 0")
    fun getTotalBalance(): Flow<BigDecimal?>

    @Query("SELECT * FROM accounts WHERE name LIKE '%' || :query || '%' AND is_deleted = 0")
    fun search(query: String): Flow<List<AccountEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(account: AccountEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(accounts: List<AccountEntity>)

    @Update
    suspend fun update(account: AccountEntity)

    @Query("UPDATE accounts SET current_balance = :balance, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateBalance(id: String, balance: BigDecimal, updatedAt: Long)

    @Query("UPDATE accounts SET is_archived = :isArchived, updated_at = :updatedAt WHERE id = :id")
    suspend fun archive(id: String, isArchived: Boolean, updatedAt: Long)

    @Query("UPDATE accounts SET is_deleted = 1, updated_at = :updatedAt WHERE id = :id")
    suspend fun softDelete(id: String, updatedAt: Long)

    @Query("UPDATE accounts SET sort_order = :sortOrder, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateSortOrder(id: String, sortOrder: Int, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM accounts WHERE is_deleted = 0")
    suspend fun getCount(): Int

    @Query("DELETE FROM accounts WHERE is_deleted = 1")
    suspend fun permanentlyDeleteSoftDeleted()

    @Query("DELETE FROM accounts")
    suspend fun clearAll()
}
