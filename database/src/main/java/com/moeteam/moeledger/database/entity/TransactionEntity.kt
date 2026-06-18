package com.moeteam.moeledger.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

/**
 * 交易记录实体 - 核心实体
 * 覆盖: 收入、支出、转账、借款、还款、债权、债务
 */
@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["account_id"]),
        Index(value = ["to_account_id"]),
        Index(value = ["category_id"]),
        Index(value = ["type"]),
        Index(value = ["date"]),
        Index(value = ["created_at"]),
        Index(value = ["is_deleted"]),
        Index(value = ["sync_status"]),
        Index(value = ["loan_id"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["account_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["to_account_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = LoanEntity::class,
            parentColumns = ["id"],
            childColumns = ["loan_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ]
)
data class TransactionEntity(
    @PrimaryKey
    override val id: String,

    @ColumnInfo(name = "type")
    val type: String, // INCOME, EXPENSE, TRANSFER, LOAN_OUT, LOAN_IN, REPAY_OUT, REPAY_IN, RECEIVABLE, PAYABLE

    @ColumnInfo(name = "amount")
    val amount: BigDecimal,

    @ColumnInfo(name = "account_id")
    val accountId: String,

    @ColumnInfo(name = "to_account_id")
    val toAccountId: String? = null, // 转账目标账户

    @ColumnInfo(name = "category_id")
    val categoryId: String? = null,

    @ColumnInfo(name = "sub_category_id")
    val subCategoryId: String? = null,

    @ColumnInfo(name = "loan_id")
    val loanId: String? = null, // 关联借贷记录

    @ColumnInfo(name = "counterparty")
    val counterparty: String? = null, // 交易对方 (借贷场景)

    @ColumnInfo(name = "date")
    val date: LocalDate,

    @ColumnInfo(name = "note")
    val note: String = "",

    @ColumnInfo(name = "image_uri")
    val imageUri: String? = null,

    @ColumnInfo(name = "is_recurring")
    val isRecurring: Boolean = false,

    @ColumnInfo(name = "recurring_rule")
    val recurringRule: String? = null, // JSON

    @ColumnInfo(name = "latitude")
    val latitude: Double? = null,

    @ColumnInfo(name = "longitude")
    val longitude: Double? = null,

    @ColumnInfo(name = "location_name")
    val locationName: String? = null,

    override val createdAt: Instant = Instant.now(),
    override val updatedAt: Instant = Instant.now(),
    override val isDeleted: Boolean = false,
    override val syncStatus: String = BaseEntityDefaults.SYNC_STATUS,
    override val serverVersion: Long = BaseEntityDefaults.SERVER_VERSION
)
