package com.moeteam.moeledger.debt.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

// ==========================================
// 借贷记录 Entity
// ==========================================

@Entity(
    tableName = "debts",
    indices = [
        Index(value = ["type"]),
        Index(value = ["status"]),
        Index(value = ["counterparty"]),
        Index(value = ["account_id"]),
        Index(value = ["start_date"]),
        Index(value = ["due_date"]),
        Index(value = ["is_settled"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = com.moeteam.moeledger.database.entity.AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["account_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class DebtEntity(
    @PrimaryKey
    val id: String,
    
    @ColumnInfo(name = "type")
    val type: String, // RECEIVABLE, PAYABLE
    
    @ColumnInfo(name = "counterparty")
    val counterparty: String,
    
    @ColumnInfo(name = "counterparty_phone")
    val counterpartyPhone: String?,
    
    @ColumnInfo(name = "counterparty_avatar")
    val counterpartyAvatar: String?,
    
    @ColumnInfo(name = "amount")
    val amount: BigDecimal,
    
    @ColumnInfo(name = "settled_amount")
    val settledAmount: BigDecimal = BigDecimal.ZERO,
    
    @ColumnInfo(name = "remaining_amount")
    val remainingAmount: BigDecimal,
    
    @ColumnInfo(name = "account_id")
    val accountId: String,
    
    @ColumnInfo(name = "start_date")
    val startDate: LocalDate,
    
    @ColumnInfo(name = "due_date")
    val dueDate: LocalDate?,
    
    @ColumnInfo(name = "settled_date")
    val settledDate: LocalDate?,
    
    @ColumnInfo(name = "status")
    val status: String = "ACTIVE",
    
    @ColumnInfo(name = "interest_type")
    val interestType: String = "NONE",
    
    @ColumnInfo(name = "interest_rate")
    val interestRate: BigDecimal = BigDecimal.ZERO,
    
    @ColumnInfo(name = "interest_amount")
    val interestAmount: BigDecimal = BigDecimal.ZERO,
    
    @ColumnInfo(name = "note")
    val note: String = "",
    
    @ColumnInfo(name = "contact_id")
    val contactId: String?,
    
    @ColumnInfo(name = "is_recurring")
    val isRecurring: Boolean = false,
    
    @ColumnInfo(name = "reminder_enabled")
    val reminderEnabled: Boolean = true,
    
    @ColumnInfo(name = "reminder_days_before")
    val reminderDaysBefore: Int = 3,
    
    @ColumnInfo(name = "tags")
    val tags: String?, // JSON array
    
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
// 还款记录 Entity
// ==========================================

@Entity(
    tableName = "repayments",
    indices = [
        Index(value = ["debt_id"]),
        Index(value = ["date"]),
        Index(value = ["account_id"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = DebtEntity::class,
            parentColumns = ["id"],
            childColumns = ["debt_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = com.moeteam.moeledger.database.entity.AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["account_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class RepaymentEntity(
    @PrimaryKey
    val id: String,
    
    @ColumnInfo(name = "debt_id")
    val debtId: String,
    
    @ColumnInfo(name = "amount")
    val amount: BigDecimal,
    
    @ColumnInfo(name = "principal")
    val principal: BigDecimal = BigDecimal.ZERO,
    
    @ColumnInfo(name = "interest")
    val interest: BigDecimal = BigDecimal.ZERO,
    
    @ColumnInfo(name = "payment_method")
    val paymentMethod: String = "CASH",
    
    @ColumnInfo(name = "account_id")
    val accountId: String,
    
    @ColumnInfo(name = "date")
    val date: LocalDate,
    
    @ColumnInfo(name = "note")
    val note: String = "",
    
    @ColumnInfo(name = "receipt_uri")
    val receiptUri: String?,
    
    @ColumnInfo(name = "sync_status")
    val syncStatus: String = "LOCAL_ONLY",
    
    @ColumnInfo(name = "created_at")
    val createdAt: Instant,
    
    @ColumnInfo(name = "is_deleted")
    val isDeleted: Boolean = false
)

// ==========================================
// 借贷提醒 Entity
// ==========================================

@Entity(
    tableName = "debt_reminders",
    indices = [
        Index(value = ["debt_id"]),
        Index(value = ["reminder_date"]),
        Index(value = ["is_sent"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = DebtEntity::class,
            parentColumns = ["id"],
            childColumns = ["debt_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class DebtReminderEntity(
    @PrimaryKey
    val id: String,
    
    @ColumnInfo(name = "debt_id")
    val debtId: String,
    
    @ColumnInfo(name = "reminder_date")
    val reminderDate: LocalDate,
    
    @ColumnInfo(name = "reminder_type")
    val reminderType: String, // DUE_DATE, OVERDUE, CUSTOM
    
    @ColumnInfo(name = "message")
    val message: String,
    
    @ColumnInfo(name = "is_sent")
    val isSent: Boolean = false,
    
    @ColumnInfo(name = "sent_at")
    val sentAt: Instant?,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Instant = Instant.now()
)
