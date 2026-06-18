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
 * 借贷记录实体
 * 功能: 管理借款、还款、债权、债务的生命周期
 */
@Entity(
    tableName = "loans",
    indices = [
        Index(value = ["account_id"]),
        Index(value = ["type"]),
        Index(value = ["counterparty"]),
        Index(value = ["due_date"]),
        Index(value = ["is_settled"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["account_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class LoanEntity(
    @PrimaryKey
    override val id: String,

    @ColumnInfo(name = "type")
    val type: String, // LOAN_OUT (借出), LOAN_IN (借入)

    @ColumnInfo(name = "counterparty")
    val counterparty: String, // 交易对方

    @ColumnInfo(name = "account_id")
    val accountId: String, // 关联账户

    @ColumnInfo(name = "amount")
    val amount: BigDecimal, // 借贷总额

    @ColumnInfo(name = "settled_amount")
    val settledAmount: BigDecimal = BigDecimal.ZERO, // 已还金额

    @ColumnInfo(name = "remaining_amount")
    val remainingAmount: BigDecimal, // 剩余金额

    @ColumnInfo(name = "interest_rate")
    val interestRate: BigDecimal? = null, // 年利率

    @ColumnInfo(name = "interest_amount")
    val interestAmount: BigDecimal? = null, // 利息总额

    @ColumnInfo(name = "start_date")
    val startDate: LocalDate,

    @ColumnInfo(name = "due_date")
    val dueDate: LocalDate? = null, // 到期日

    @ColumnInfo(name = "is_settled")
    val isSettled: Boolean = false,

    @ColumnInfo(name = "settled_date")
    val settledDate: LocalDate? = null,

    @ColumnInfo(name = "note")
    val note: String = "",

    @ColumnInfo(name = "contact_phone")
    val contactPhone: String? = null,

    @ColumnInfo(name = "contact_id")
    val contactId: String? = null, // 关联联系人

    override val createdAt: Instant = Instant.now(),
    override val updatedAt: Instant = Instant.now(),
    override val isDeleted: Boolean = false,
    override val syncStatus: String = BaseEntityDefaults.SYNC_STATUS,
    override val serverVersion: Long = BaseEntityDefaults.SERVER_VERSION
)
