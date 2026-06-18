package com.moeteam.moeledger.import.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

// ==========================================
// 导入记录 Entity
// ==========================================

@Entity(
    tableName = "import_records",
    indices = [
        Index(value = ["file_hash"], unique = true),
        Index(value = ["source"]),
        Index(value = ["status"]),
        Index(value = ["created_at"])
    ]
)
data class ImportRecordEntity(
    @PrimaryKey
    val id: String,
    
    @ColumnInfo(name = "source")
    val source: String,
    
    @ColumnInfo(name = "file_name")
    val fileName: String,
    
    @ColumnInfo(name = "file_size")
    val fileSize: Long,
    
    @ColumnInfo(name = "file_hash")
    val fileHash: String,
    
    @ColumnInfo(name = "status")
    val status: String,
    
    @ColumnInfo(name = "total_records")
    val totalRecords: Int = 0,
    
    @ColumnInfo(name = "imported_records")
    val importedRecords: Int = 0,
    
    @ColumnInfo(name = "skipped_records")
    val skippedRecords: Int = 0,
    
    @ColumnInfo(name = "failed_records")
    val failedRecords: Int = 0,
    
    @ColumnInfo(name = "date_range_start")
    val dateRangeStart: LocalDate?,
    
    @ColumnInfo(name = "date_range_end")
    val dateRangeEnd: LocalDate?,
    
    @ColumnInfo(name = "total_amount")
    val totalAmount: BigDecimal = BigDecimal.ZERO,
    
    @ColumnInfo(name = "total_income")
    val totalIncome: BigDecimal = BigDecimal.ZERO,
    
    @ColumnInfo(name = "total_expense")
    val totalExpense: BigDecimal = BigDecimal.ZERO,
    
    @ColumnInfo(name = "config_json")
    val configJson: String?,
    
    @ColumnInfo(name = "error_count")
    val errorCount: Int = 0,
    
    @ColumnInfo(name = "imported_at")
    val importedAt: Instant?,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Instant,
    
    @ColumnInfo(name = "is_deleted")
    val isDeleted: Boolean = false
)

// ==========================================
// 导入交易 Entity
// ==========================================

@Entity(
    tableName = "import_transactions",
    indices = [
        Index(value = ["import_id"]),
        Index(value = ["source_id"]),
        Index(value = ["is_duplicate"]),
        Index(value = ["status"]),
        Index(value = ["transaction_date"])
    ]
)
data class ImportTransactionEntity(
    @PrimaryKey
    val id: String,
    
    @ColumnInfo(name = "import_id")
    val importId: String,
    
    @ColumnInfo(name = "source")
    val source: String,
    
    @ColumnInfo(name = "source_id")
    val sourceId: String,
    
    @ColumnInfo(name = "type")
    val type: String,
    
    @ColumnInfo(name = "amount")
    val amount: BigDecimal,
    
    @ColumnInfo(name = "counterparty")
    val counterparty: String?,
    
    @ColumnInfo(name = "commodity")
    val commodity: String?,
    
    @ColumnInfo(name = "category")
    val category: String?,
    
    @ColumnInfo(name = "note")
    val note: String?,
    
    @ColumnInfo(name = "transaction_time")
    val transactionTime: Instant,
    
    @ColumnInfo(name = "transaction_date")
    val transactionDate: LocalDate,
    
    @ColumnInfo(name = "payment_method")
    val paymentMethod: String?,
    
    @ColumnInfo(name = "transaction_status")
    val transactionStatus: String?,
    
    @ColumnInfo(name = "merchant_id")
    val merchantId: String?,
    
    @ColumnInfo(name = "merchant_name")
    val merchantName: String?,
    
    @ColumnInfo(name = "matched_category_id")
    val matchedCategoryId: String?,
    
    @ColumnInfo(name = "matched_category_name")
    val matchedCategoryName: String?,
    
    @ColumnInfo(name = "matched_account_id")
    val matchedAccountId: String?,
    
    @ColumnInfo(name = "is_duplicate")
    val isDuplicate: Boolean = false,
    
    @ColumnInfo(name = "duplicate_of_id")
    val duplicateOfId: String?,
    
    @ColumnInfo(name = "status")
    val status: String,
    
    @ColumnInfo(name = "error_message")
    val errorMessage: String?,
    
    @ColumnInfo(name = "raw_data")
    val rawData: String?,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Instant
)

// ==========================================
// 分类映射规则 Entity
// ==========================================

@Entity(
    tableName = "category_mapping_rules",
    indices = [
        Index(value = ["source"]),
        Index(value = ["keyword"]),
        Index(value = ["is_enabled"])
    ]
)
data class CategoryMappingRuleEntity(
    @PrimaryKey
    val id: String,
    
    @ColumnInfo(name = "source")
    val source: String,
    
    @ColumnInfo(name = "keyword")
    val keyword: String,
    
    @ColumnInfo(name = "category_id")
    val categoryId: String,
    
    @ColumnInfo(name = "category_name")
    val categoryName: String,
    
    @ColumnInfo(name = "priority")
    val priority: Int = 0,
    
    @ColumnInfo(name = "is_regex")
    val isRegex: Boolean = false,
    
    @ColumnInfo(name = "is_enabled")
    val isEnabled: Boolean = true,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Instant = Instant.now()
)
