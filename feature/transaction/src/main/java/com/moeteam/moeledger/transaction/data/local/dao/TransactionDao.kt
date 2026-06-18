package com.moeteam.moeledger.transaction.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.moeteam.moeledger.transaction.data.local.entity.TransactionEntity
import com.moeteam.moeledger.transaction.data.local.entity.TransactionTagEntity
import com.moeteam.moeledger.transaction.data.local.entity.TransactionAttachmentEntity
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.time.LocalDate

// ==========================================
// 交易 DAO
// ==========================================

@Dao
interface TransactionDao {

    // ==========================================
    // 查询
    // ==========================================
    
    @Query("SELECT * FROM transactions WHERE id = :id AND is_deleted = 0")
    suspend fun getById(id: String): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE id = :id AND is_deleted = 0")
    fun getByIdFlow(id: String): Flow<TransactionEntity?>

    @Query("""
        SELECT * FROM transactions 
        WHERE is_deleted = 0 
        ORDER BY date DESC, time DESC
    """)
    fun getAllFlow(): Flow<List<TransactionEntity>>

    @Query("""
        SELECT * FROM transactions 
        WHERE is_deleted = 0 
        ORDER BY date DESC, time DESC
    """)
    fun getAllPaging(): androidx.paging.PagingSource<Int, TransactionEntity>

    @Query("""
        SELECT * FROM transactions 
        WHERE type = :type AND is_deleted = 0 
        ORDER BY date DESC, time DESC
    """)
    fun getByTypeFlow(type: String): Flow<List<TransactionEntity>>

    @Query("""
        SELECT * FROM transactions 
        WHERE type = :type AND is_deleted = 0 
        ORDER BY date DESC, time DESC
    """)
    fun getByTypePaging(type: String): androidx.paging.PagingSource<Int, TransactionEntity>

    @Query("""
        SELECT * FROM transactions 
        WHERE account_id = :accountId AND is_deleted = 0 
        ORDER BY date DESC, time DESC
    """)
    fun getByAccountFlow(accountId: String): Flow<List<TransactionEntity>>

    @Query("""
        SELECT * FROM transactions 
        WHERE category_id = :categoryId AND is_deleted = 0 
        ORDER BY date DESC, time DESC
    """)
    fun getByCategoryFlow(categoryId: String): Flow<List<TransactionEntity>>

    @Query("""
        SELECT * FROM transactions 
        WHERE date BETWEEN :startDate AND :endDate AND is_deleted = 0 
        ORDER BY date DESC, time DESC
    """)
    fun getByDateRangeFlow(startDate: LocalDate, endDate: LocalDate): Flow<List<TransactionEntity>>

    @Query("""
        SELECT * FROM transactions 
        WHERE date BETWEEN :startDate AND :endDate AND is_deleted = 0 
        ORDER BY date DESC, time DESC
    """)
    fun getByDateRangePaging(startDate: LocalDate, endDate: LocalDate): androidx.paging.PagingSource<Int, TransactionEntity>

    @Query("""
        SELECT * FROM transactions 
        WHERE (note LIKE '%' || :query || '%' 
               OR counterparty LIKE '%' || :query || '%') 
        AND is_deleted = 0 
        ORDER BY date DESC
    """)
    fun searchFlow(query: String): Flow<List<TransactionEntity>>

    @Query("""
        SELECT * FROM transactions 
        WHERE is_recurring = 1 AND is_deleted = 0 
        ORDER BY date DESC
    """)
    fun getRecurringFlow(): Flow<List<TransactionEntity>>

    @Query("""
        SELECT * FROM transactions 
        WHERE template_id = :templateId AND is_deleted = 0 
        ORDER BY date DESC
    """)
    fun getByTemplateFlow(templateId: String): Flow<List<TransactionEntity>>

    // ==========================================
    // 统计查询
    // ==========================================
    
    @Query("""
        SELECT SUM(amount) FROM transactions 
        WHERE type = :type AND date BETWEEN :startDate AND :endDate AND is_deleted = 0
    """)
    suspend fun getSumByType(type: String, startDate: LocalDate, endDate: LocalDate): BigDecimal?

    @Query("""
        SELECT SUM(amount) FROM transactions 
        WHERE type = :type AND account_id = :accountId 
        AND date BETWEEN :startDate AND :endDate AND is_deleted = 0
    """)
    suspend fun getSumByTypeAndAccount(
        type: String, 
        accountId: String, 
        startDate: LocalDate, 
        endDate: LocalDate
    ): BigDecimal?

    @Query("""
        SELECT category_id, SUM(amount) as total 
        FROM transactions 
        WHERE type = :type AND date BETWEEN :startDate AND :endDate AND is_deleted = 0 
        GROUP BY category_id 
        ORDER BY total DESC
    """)
    suspend fun getCategorySummary(
        type: String, 
        startDate: LocalDate, 
        endDate: LocalDate
    ): List<CategorySummaryTuple>

    @Query("""
        SELECT date, SUM(amount) as total 
        FROM transactions 
        WHERE type = :type AND date BETWEEN :startDate AND :endDate AND is_deleted = 0 
        GROUP BY date 
        ORDER BY date ASC
    """)
    suspend fun getDailySummary(
        type: String, 
        startDate: LocalDate, 
        endDate: LocalDate
    ): List<DailySummaryTuple>

    // ==========================================
    // 最近交易
    // ==========================================
    
    @Query("""
        SELECT * FROM transactions 
        WHERE is_deleted = 0 
        ORDER BY date DESC, time DESC 
        LIMIT :limit
    """)
    fun getRecentFlow(limit: Int = 10): Flow<List<TransactionEntity>>

    @Query("""
        SELECT * FROM transactions 
        WHERE is_deleted = 0 
        ORDER BY date DESC, time DESC 
        LIMIT :limit OFFSET :offset
    """)
    suspend fun getRecent(limit: Int = 10, offset: Int = 0): List<TransactionEntity>

    // ==========================================
    // 写入
    // ==========================================
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transactions: List<TransactionEntity>)

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Query("""
        UPDATE transactions 
        SET is_deleted = 1, updated_at = :updatedAt 
        WHERE id = :id
    """)
    suspend fun softDelete(id: String, updatedAt: Long)

    @Query("""
        UPDATE transactions 
        SET sync_status = :status 
        WHERE id = :id
    """)
    suspend fun updateSyncStatus(id: String, status: String)

    // ==========================================
    // 统计
    // ==========================================
    
    @Query("SELECT COUNT(*) FROM transactions WHERE is_deleted = 0")
    suspend fun getCount(): Int

    @Query("""
        SELECT COUNT(*) FROM transactions 
        WHERE is_deleted = 0 AND date BETWEEN :startDate AND :endDate
    """)
    suspend fun getCountByDateRange(startDate: LocalDate, endDate: LocalDate): Int

    // ==========================================
    // 清理
    // ==========================================
    
    @Query("DELETE FROM transactions WHERE is_deleted = 1")
    suspend fun permanentlyDeleteSoftDeleted()

    @Query("DELETE FROM transactions")
    suspend fun clearAll()
}

// 统计结果数据类
data class CategorySummaryTuple(
    @ColumnInfo(name = "category_id") val categoryId: String,
    val total: BigDecimal
)

data class DailySummaryTuple(
    val date: LocalDate,
    val total: BigDecimal
)

// ==========================================
// 标签关联 DAO
// ==========================================

@Dao
interface TransactionTagDao {
    
    @Query("SELECT * FROM transaction_tags WHERE transaction_id = :transactionId")
    suspend fun getByTransactionId(transactionId: String): List<TransactionTagEntity>

    @Query("SELECT tag_id FROM transaction_tags WHERE transaction_id = :transactionId")
    suspend fun getTagIdsByTransactionId(transactionId: String): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(relation: TransactionTagEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(relations: List<TransactionTagEntity>)

    @Query("DELETE FROM transaction_tags WHERE transaction_id = :transactionId")
    suspend fun deleteByTransactionId(transactionId: String)

    @Query("DELETE FROM transaction_tags WHERE transaction_id = :transactionId AND tag_id = :tagId")
    suspend fun delete(transactionId: String, tagId: String)
}

// ==========================================
// 附件 DAO
// ==========================================

@Dao
interface TransactionAttachmentDao {
    
    @Query("SELECT * FROM transaction_attachments WHERE transaction_id = :transactionId")
    suspend fun getByTransactionId(transactionId: String): List<TransactionAttachmentEntity>

    @Query("SELECT * FROM transaction_attachments WHERE transaction_id = :transactionId")
    fun getByTransactionIdFlow(transactionId: String): Flow<List<TransactionAttachmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(attachment: TransactionAttachmentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(attachments: List<TransactionAttachmentEntity>)

    @Query("DELETE FROM transaction_attachments WHERE transaction_id = :transactionId")
    suspend fun deleteByTransactionId(transactionId: String)

    @Query("DELETE FROM transaction_attachments WHERE id = :id")
    suspend fun deleteById(id: String)
}

// ==========================================
// 标签 DAO
// ==========================================

@Dao
interface TagDao {
    
    @Query("SELECT * FROM tags ORDER BY sort ASC")
    fun getAllFlow(): Flow<List<TagEntity>>

    @Query("SELECT * FROM tags WHERE id = :id")
    suspend fun getById(id: String): TagEntity?

    @Query("SELECT * FROM tags WHERE name LIKE '%' || :query || '%'")
    fun searchFlow(query: String): Flow<List<TagEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tag: TagEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tags: List<TagEntity>)

    @Update
    suspend fun update(tag: TagEntity)

    @Query("DELETE FROM tags WHERE id = :id")
    suspend fun deleteById(id: String)
}

// ==========================================
// 分类 DAO
// ==========================================

@Dao
interface CategoryDao {
    
    @Query("SELECT * FROM categories WHERE type = :type AND is_visible = 1 ORDER BY sort ASC")
    fun getByTypeFlow(type: String): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE type = :type AND parent_id IS NULL AND is_visible = 1 ORDER BY sort ASC")
    fun getTopLevelByTypeFlow(type: String): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE parent_id = :parentId AND is_visible = 1 ORDER BY sort ASC")
    fun getByParentIdFlow(parentId: String): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getById(id: String): CategoryEntity?

    @Query("SELECT * FROM categories WHERE name LIKE '%' || :query || '%'")
    fun searchFlow(query: String): Flow<List<CategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CategoryEntity>)

    @Update
    suspend fun update(category: CategoryEntity)
}
