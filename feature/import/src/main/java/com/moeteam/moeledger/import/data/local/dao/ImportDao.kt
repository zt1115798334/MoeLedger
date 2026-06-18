package com.moeteam.moeledger.import.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.moeteam.moeledger.import.data.local.entity.ImportRecordEntity
import com.moeteam.moeledger.import.data.local.entity.ImportTransactionEntity
import com.moeteam.moeledger.import.data.local.entity.CategoryMappingRuleEntity
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

// ==========================================
// 导入记录 DAO
// ==========================================

@Dao
interface ImportRecordDao {

    @Query("SELECT * FROM import_records WHERE id = :id AND is_deleted = 0")
    suspend fun getById(id: String): ImportRecordEntity?

    @Query("SELECT * FROM import_records WHERE id = :id AND is_deleted = 0")
    fun getByIdFlow(id: String): Flow<ImportRecordEntity?>

    @Query("""
        SELECT * FROM import_records 
        WHERE is_deleted = 0 
        ORDER BY created_at DESC
    """)
    fun getAllFlow(): Flow<List<ImportRecordEntity>>

    @Query("""
        SELECT * FROM import_records 
        WHERE source = :source AND is_deleted = 0 
        ORDER BY created_at DESC
    """)
    fun getBySourceFlow(source: String): Flow<List<ImportRecordEntity>>

    @Query("""
        SELECT * FROM import_records 
        WHERE status = :status AND is_deleted = 0 
        ORDER BY created_at DESC
    """)
    fun getByStatusFlow(status: String): Flow<List<ImportRecordEntity>>

    @Query("""
        SELECT * FROM import_records 
        WHERE file_hash = :fileHash AND is_deleted = 0 
        LIMIT 1
    """)
    suspend fun getByFileHash(fileHash: String): ImportRecordEntity?

    @Query("""
        SELECT * FROM import_records 
        WHERE file_hash = :fileHash AND is_deleted = 0 
        LIMIT 1
    """)
    fun getByFileHashFlow(fileHash: String): Flow<ImportRecordEntity?>

    @Query("""
        SELECT SUM(total_income) FROM import_records 
        WHERE is_deleted = 0
    """)
    suspend fun getTotalIncome(): BigDecimal?

    @Query("""
        SELECT SUM(total_expense) FROM import_records 
        WHERE is_deleted = 0
    """)
    suspend fun getTotalExpense(): BigDecimal?

    @Query("SELECT COUNT(*) FROM import_records WHERE is_deleted = 0")
    suspend fun getCount(): Int

    @Query("""
        SELECT COUNT(*) FROM import_records 
        WHERE source = :source AND is_deleted = 0
    """)
    suspend fun getCountBySource(source: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: ImportRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<ImportRecordEntity>)

    @Update
    suspend fun update(record: ImportRecordEntity)

    @Query("""
        UPDATE import_records 
        SET status = :status, 
            imported_records = :importedRecords,
            skipped_records = :skippedRecords,
            failed_records = :failedRecords,
            imported_at = :importedAt
        WHERE id = :id
    """)
    suspend fun updateProgress(
        id: String,
        status: String,
        importedRecords: Int,
        skippedRecords: Int,
        failedRecords: Int,
        importedAt: Instant?
    )

    @Query("""
        UPDATE import_records 
        SET is_deleted = 1 
        WHERE id = :id
    """)
    suspend fun softDelete(id: String)

    @Query("DELETE FROM import_records WHERE is_deleted = 1")
    suspend fun permanentlyDeleteSoftDeleted()

    @Query("DELETE FROM import_records")
    suspend fun clearAll()
}

// ==========================================
// 导入交易 DAO
// ==========================================

@Dao
interface ImportTransactionDao {

    @Query("""
        SELECT * FROM import_transactions 
        WHERE import_id = :importId 
        ORDER BY transaction_time ASC
    """)
    fun getByImportIdFlow(importId: String): Flow<List<ImportTransactionEntity>>

    @Query("""
        SELECT * FROM import_transactions 
        WHERE import_id = :importId 
        ORDER BY transaction_time ASC
    """)
    suspend fun getByImportId(importId: String): List<ImportTransactionEntity>

    @Query("""
        SELECT * FROM import_transactions 
        WHERE import_id = :importId AND status = :status
    """)
    suspend fun getByImportIdAndStatus(importId: String, status: String): List<ImportTransactionEntity>

    @Query("""
        SELECT * FROM import_transactions 
        WHERE source = :source AND source_id = :sourceId AND is_duplicate = 0
    """)
    suspend fun findBySourceId(source: String, sourceId: String): ImportTransactionEntity?

    @Query("""
        SELECT * FROM import_transactions 
        WHERE source = :source 
        AND transaction_date BETWEEN :startDate AND :endDate
        AND is_duplicate = 0
    """)
    suspend fun findBySourceAndDateRange(
        source: String,
        startDate: LocalDate,
        endDate: LocalDate
    ): List<ImportTransactionEntity>

    @Query("""
        SELECT * FROM import_transactions 
        WHERE import_id = :importId AND is_duplicate = 1
    """)
    suspend fun getDuplicates(importId: String): List<ImportTransactionEntity>

    @Query("""
        SELECT COUNT(*) FROM import_transactions 
        WHERE import_id = :importId
    """)
    suspend fun getCountByImportId(importId: String): Int

    @Query("""
        SELECT COUNT(*) FROM import_transactions 
        WHERE import_id = :importId AND status = :status
    """)
    suspend fun getCountByImportIdAndStatus(importId: String, status: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: ImportTransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transactions: List<ImportTransactionEntity>)

    @Update
    suspend fun update(transaction: ImportTransactionEntity)

    @Query("""
        UPDATE import_transactions 
        SET status = :status, 
            matched_category_id = :categoryId,
            matched_category_name = :categoryName,
            matched_account_id = :accountId
        WHERE id = :id
    """)
    suspend fun updateMatchingResult(
        id: String,
        status: String,
        categoryId: String?,
        categoryName: String?,
        accountId: String?
    )

    @Query("""
        UPDATE import_transactions 
        SET is_duplicate = 1, 
            duplicate_of_id = :duplicateOfId
        WHERE id = :id
    """)
    suspend fun markAsDuplicate(id: String, duplicateOfId: String)

    @Query("""
        UPDATE import_transactions 
        SET status = :status, 
            error_message = :errorMessage
        WHERE id = :id
    """)
    suspend fun updateStatus(id: String, status: String, errorMessage: String?)

    @Query("DELETE FROM import_transactions WHERE import_id = :importId")
    suspend fun deleteByImportId(importId: String)

    @Query("DELETE FROM import_transactions")
    suspend fun clearAll()
}

// ==========================================
// 分类映射规则 DAO
// ==========================================

@Dao
interface CategoryMappingRuleDao {

    @Query("""
        SELECT * FROM category_mapping_rules 
        WHERE is_enabled = 1 
        ORDER BY priority DESC
    """)
    fun getAllEnabledFlow(): Flow<List<CategoryMappingRuleEntity>>

    @Query("""
        SELECT * FROM category_mapping_rules 
        WHERE source = :source AND is_enabled = 1 
        ORDER BY priority DESC
    """)
    fun getBySourceFlow(source: String): Flow<List<CategoryMappingRuleEntity>>

    @Query("""
        SELECT * FROM category_mapping_rules 
        WHERE source = :source 
        AND (keyword LIKE '%' || :keyword || '%' OR (is_regex = 1 AND keyword LIKE '%regex%'))
        AND is_enabled = 1 
        ORDER BY priority DESC 
        LIMIT 1
    """)
    suspend fun findMatchingRule(source: String, keyword: String): CategoryMappingRuleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(rule: CategoryMappingRuleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rules: List<CategoryMappingRuleEntity>)

    @Update
    suspend fun update(rule: CategoryMappingRuleEntity)

    @Query("DELETE FROM category_mapping_rules WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM category_mapping_rules")
    suspend fun clearAll()
}
