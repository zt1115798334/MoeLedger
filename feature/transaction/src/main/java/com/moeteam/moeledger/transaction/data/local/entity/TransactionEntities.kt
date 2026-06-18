package com.moeteam.moeledger.transaction.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

// ==========================================
// 交易记录 Entity
// ==========================================

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["account_id"]),
        Index(value = ["to_account_id"]),
        Index(value = ["category_id"]),
        Index(value = ["type"]),
        Index(value = ["date"]),
        Index(value = ["created_at"]),
        Index(value = ["is_recurring"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = com.moeteam.moeledger.database.entity.AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["account_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = com.moeteam.moeledger.database.entity.AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["to_account_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = com.moeteam.moeledger.database.entity.CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ]
)
data class TransactionEntity(
    @PrimaryKey
    val id: String,
    
    @ColumnInfo(name = "type")
    val type: String, // INCOME, EXPENSE, TRANSFER
    
    @ColumnInfo(name = "amount")
    val amount: BigDecimal,
    
    @ColumnInfo(name = "category_id")
    val categoryId: String?,
    
    @ColumnInfo(name = "sub_category_id")
    val subCategoryId: String?,
    
    @ColumnInfo(name = "account_id")
    val accountId: String,
    
    @ColumnInfo(name = "to_account_id")
    val toAccountId: String?,
    
    @ColumnInfo(name = "counterparty")
    val counterparty: String?,
    
    @ColumnInfo(name = "date")
    val date: LocalDate,
    
    @ColumnInfo(name = "time")
    val time: String, // HH:mm
    
    @ColumnInfo(name = "note")
    val note: String = "",
    
    @ColumnInfo(name = "latitude")
    val latitude: Double?,
    
    @ColumnInfo(name = "longitude")
    val longitude: Double?,
    
    @ColumnInfo(name = "location_name")
    val locationName: String?,
    
    @ColumnInfo(name = "currency_code")
    val currencyCode: String = "CNY",
    
    @ColumnInfo(name = "exchange_rate")
    val exchangeRate: BigDecimal = BigDecimal.ONE,
    
    @ColumnInfo(name = "is_recurring")
    val isRecurring: Boolean = false,
    
    @ColumnInfo(name = "recurring_rule")
    val recurringRule: String?, // JSON
    
    @ColumnInfo(name = "template_id")
    val templateId: String?,
    
    @ColumnInfo(name = "voice_raw_text")
    val voiceRawText: String?, // 语音原始文本
    
    @ColumnInfo(name = "is_from_voice")
    val isFromVoice: Boolean = false,
    
    @ColumnInfo(name = "sync_status")
    val syncStatus: String = "LOCAL_ONLY",
    
    @ColumnInfo(name = "server_version")
    val serverVersion: Long = 0,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Instant,
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Instant,
    
    @ColumnInfo(name = "is_deleted")
    val isDeleted: Boolean = false
)

// ==========================================
// 交易标签关联 Entity
// ==========================================

@Entity(
    tableName = "transaction_tags",
    primaryKeys = ["transaction_id", "tag_id"]
)
data class TransactionTagEntity(
    @ColumnInfo(name = "transaction_id")
    val transactionId: String,
    
    @ColumnInfo(name = "tag_id")
    val tagId: String,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Instant = Instant.now()
)

// ==========================================
// 交易附件 Entity
// ==========================================

@Entity(
    tableName = "transaction_attachments",
    indices = [
        Index(value = ["transaction_id"])
    ]
)
data class TransactionAttachmentEntity(
    @PrimaryKey
    val id: String,
    
    @ColumnInfo(name = "transaction_id")
    val transactionId: String,
    
    @ColumnInfo(name = "uri")
    val uri: String,
    
    @ColumnInfo(name = "type")
    val type: String, // IMAGE, PDF, INVOICE, RECEIPT, OTHER
    
    @ColumnInfo(name = "file_name")
    val fileName: String,
    
    @ColumnInfo(name = "file_size")
    val fileSize: Long = 0,
    
    @ColumnInfo(name = "mime_type")
    val mimeType: String?,
    
    @ColumnInfo(name = "thumbnail_uri")
    val thumbnailUri: String?,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Instant = Instant.now()
)

// ==========================================
// 交易模板 Entity
// ==========================================

@Entity(
    tableName = "transaction_templates",
    indices = [
        Index(value = ["is_quick_access"]),
        Index(value = ["sort"])
    ]
)
data class TransactionTemplateEntity(
    @PrimaryKey
    val id: String,
    
    @ColumnInfo(name = "name")
    val name: String,
    
    @ColumnInfo(name = "type")
    val type: String,
    
    @ColumnInfo(name = "amount")
    val amount: BigDecimal?,
    
    @ColumnInfo(name = "category_id")
    val categoryId: String?,
    
    @ColumnInfo(name = "account_id")
    val accountId: String?,
    
    @ColumnInfo(name = "note")
    val note: String = "",
    
    @ColumnInfo(name = "tags_json")
    val tagsJson: String?, // JSON array of tag IDs
    
    @ColumnInfo(name = "is_quick_access")
    val isQuickAccess: Boolean = false,
    
    @ColumnInfo(name = "use_count")
    val useCount: Int = 0,
    
    @ColumnInfo(name = "sort")
    val sort: Int = 0,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Instant = Instant.now(),
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Instant = Instant.now()
)

// ==========================================
// 标签 Entity
// ==========================================

@Entity(tableName = "tags")
data class TagEntity(
    @PrimaryKey
    val id: String,
    
    @ColumnInfo(name = "name")
    val name: String,
    
    @ColumnInfo(name = "color")
    val color: String,
    
    @ColumnInfo(name = "icon")
    val icon: String?,
    
    @ColumnInfo(name = "sort")
    val sort: Int = 0,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Instant = Instant.now()
)

// ==========================================
// 分类 Entity
// ==========================================

@Entity(
    tableName = "categories",
    indices = [
        Index(value = ["type"]),
        Index(value = ["parent_id"])
    ]
)
data class CategoryEntity(
    @PrimaryKey
    val id: String,
    
    @ColumnInfo(name = "name")
    val name: String,
    
    @ColumnInfo(name = "type")
    val type: String, // INCOME, EXPENSE, TRANSFER
    
    @ColumnInfo(name = "icon")
    val icon: String,
    
    @ColumnInfo(name = "color")
    val color: String,
    
    @ColumnInfo(name = "parent_id")
    val parentId: String?,
    
    @ColumnInfo(name = "sort")
    val sort: Int = 0,
    
    @ColumnInfo(name = "is_default")
    val isDefault: Boolean = false,
    
    @ColumnInfo(name = "is_visible")
    val isVisible: Boolean = true,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Instant = Instant.now()
)
