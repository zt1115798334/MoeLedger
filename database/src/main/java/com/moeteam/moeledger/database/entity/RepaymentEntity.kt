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
 * 还款记录实体
 * 功能: 记录每次还款的详细信息
 */
@Entity(
    tableName = "repayments",
    indices = [
        Index(value = ["loan_id"]),
        Index(value = ["account_id"]),
        Index(value = ["date"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = LoanEntity::class,
            parentColumns = ["id"],
            childColumns = ["loan_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["account_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class RepaymentEntity(
    @PrimaryKey
    override val id: String,

    @ColumnInfo(name = "loan_id")
    val loanId: String,

    @ColumnInfo(name = "account_id")
    val accountId: String,

    @ColumnInfo(name = "amount")
    val amount: BigDecimal,

    @ColumnInfo(name = "date")
    val date: LocalDate,

    @ColumnInfo(name = "principal")
    val principal: BigDecimal = BigDecimal.ZERO, // 本金

    @ColumnInfo(name = "interest")
    val interest: BigDecimal = BigDecimal.ZERO, // 利息

    @ColumnInfo(name = "note")
    val note: String = "",

    override val createdAt: Instant = Instant.now(),
    override val updatedAt: Instant = Instant.now(),
    override val isDeleted: Boolean = false,
    override val syncStatus: String = BaseEntityDefaults.SYNC_STATUS,
    override val serverVersion: Long = BaseEntityDefaults.SERVER_VERSION
)
