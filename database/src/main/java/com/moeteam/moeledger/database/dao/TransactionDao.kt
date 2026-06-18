package com.moeteam.moeledger.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Transaction
import com.moeteam.moeledger.database.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.time.LocalDate

/**
 * 交易记录 DAO - 核心 DAO
 */
@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions WHERE id = :id AND is_deleted = 0")
    suspend fun getById(id: String): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE id = :id AND is_deleted = 0")
    fun getByIdFlow(id: String): Flow<TransactionEntity?>

    @Query("SELECT * FROM transactions WHERE is_deleted = 0 ORDER BY date DESC, created_at DESC")
    fun getAllFlow(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE is_deleted = 0 ORDER BY date DESC, created_at DESC")
    fun getAllPaging(): androidx.paging.PagingSource<Int, TransactionEntity>

    @Query("SELECT * FROM transactions WHERE type = :type AND is_deleted = 0 ORDER BY date DESC")
    fun getByTypeFlow(type: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE type = :type AND is_deleted = 0 ORDER BY date DESC")
    fun getByTypePaging(type: String): androidx.paging.PagingSource<Int, TransactionEntity>

    @Query("SELECT * FROM transactions WHERE account_id = :accountId AND is_deleted = 0 ORDER BY date DESC")
    fun getByAccountFlow(accountId: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE category_id = :categoryId AND is_deleted = 0 ORDER BY date DESC")
    fun getByCategoryFlow(categoryId: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE date BETWEEN :startDate AND :endDate AND is_deleted = 0 ORDER BY date DESC")
    fun getByDateRangeFlow(startDate: LocalDate, endDate: LocalDate): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE date BETWEEN :startDate AND :endDate AND is_deleted = 0 ORDER BY date DESC")
    fun getByDateRangePaging(startDate: LocalDate, endDate: LocalDate): androidx.paging.PagingSource<Int, TransactionEntity>

    @Query("SELECT * FROM transactions WHERE (note LIKE '%' || :query || '%') AND is_deleted = 0 ORDER BY date DESC")
    fun searchFlow(query: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE loan_id = :loanId AND is_deleted = 0 ORDER BY date DESC")
    fun getByLoanIdFlow(loanId: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE counterparty LIKE '%' || :counterparty || '%' AND is_deleted = 0 ORDER BY date DESC")
    fun getByCounterpartyFlow(counterparty: String): Flow<List<TransactionEntity>>

    // 统计查询
    @Query("SELECT SUM(amount) FROM transactions WHERE type = :type AND date BETWEEN :startDate AND :endDate AND is_deleted = 0")
    suspend fun getSumByType(type: String, startDate: LocalDate, endDate: LocalDate): BigDecimal?

    @Query("SELECT SUM(amount) FROM transactions WHERE type = :type AND category_id = :categoryId AND date BETWEEN :startDate AND :endDate AND is_deleted = 0")
    suspend fun getSumByTypeAndCategory(type: String, categoryId: String, startDate: LocalDate, endDate: LocalDate): BigDecimal?

    @Query("SELECT SUM(amount) FROM transactions WHERE type = :type AND account_id = :accountId AND date BETWEEN :startDate AND :endDate AND is_deleted = 0")
    suspend fun getSumByTypeAndAccount(type: String, accountId: String, startDate: LocalDate, endDate: LocalDate): BigDecimal?

    @Query("SELECT category_id, SUM(amount) as total FROM transactions WHERE type = :type AND date BETWEEN :startDate AND :endDate AND is_deleted = 0 GROUP BY category_id ORDER BY total DESC")
    suspend fun getCategorySummary(type: String, startDate: LocalDate, endDate: LocalDate): List<CategorySummaryTuple>

    @Query("SELECT account_id, SUM(amount) as total FROM transactions WHERE type = :type AND date BETWEEN :startDate AND :endDate AND is_deleted = 0 GROUP BY account_id")
    suspend fun getAccountSummary(type: String, startDate: LocalDate, endDate: LocalDate): List<AccountSummaryTuple>

    @Query("SELECT * FROM transactions WHERE type IN ('INCOME', 'EXPENSE') AND date BETWEEN :startDate AND :endDate AND is_deleted = 0 ORDER BY date DESC")
    fun getDailyTransactions(startDate: LocalDate, endDate: LocalDate): Flow<List<TransactionEntity>>

    // 同步相关
    @Query("SELECT * FROM transactions WHERE sync_status != 'SYNCED' AND is_deleted = 0")
    suspend fun getUnsynced(): List<TransactionEntity>

    @Query("SELECT MAX(updated_at) FROM transactions WHERE sync_status = 'SYNCED' AND is_deleted = 0")
    suspend fun getLastSyncTimestamp(): Long?

    @Query("UPDATE transactions SET sync_status = :status WHERE id = :id")
    suspend fun updateSyncStatus(id: String, status: String)

    @Query("UPDATE transactions SET sync_status = 'SYNCED', server_version = :version WHERE id = :id")
    suspend fun markSynced(id: String, version: Long)

    // 写入
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transactions: List<TransactionEntity>)

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Query("UPDATE transactions SET is_deleted = 1, updated_at = :updatedAt WHERE id = :id")
    suspend fun softDelete(id: String, updatedAt: Long)

    @Query("UPDATE transactions SET is_deleted = 1, updated_at = :updatedAt WHERE id IN (:ids)")
    suspend fun softDeleteBatch(ids: List<String>, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM transactions WHERE is_deleted = 0")
    suspend fun getCount(): Int

    @Query("SELECT COUNT(*) FROM transactions WHERE is_deleted = 0 AND date BETWEEN :startDate AND :endDate")
    suspend fun getCountByDateRange(startDate: LocalDate, endDate: LocalDate): Int

    @Query("DELETE FROM transactions WHERE is_deleted = 1")
    suspend fun permanentlyDeleteSoftDeleted()

    @Query("DELETE FROM transactions")
    suspend fun clearAll()
}

// 统计结果数据类
data class CategorySummaryTuple(
    @androidx.room.ColumnInfo(name = "category_id") val categoryId: String,
    val total: BigDecimal
)

data class AccountSummaryTuple(
    @androidx.room.ColumnInfo(name = "account_id") val accountId: String,
    val total: BigDecimal
)
