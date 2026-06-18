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
 * 预算实体
 * 功能: 管理用户预算，支持按分类、总预算等多种方式
 */
@Entity(
    tableName = "budgets",
    indices = [
        Index(value = ["category_id"]),
        Index(value = ["period"]),
        Index(value = ["is_active"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class BudgetEntity(
    @PrimaryKey
    override val id: String,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "category_id")
    val categoryId: String? = null, // null表示总预算

    @ColumnInfo(name = "amount")
    val amount: BigDecimal,

    @ColumnInfo(name = "spent_amount")
    val spentAmount: BigDecimal = BigDecimal.ZERO,

    @ColumnInfo(name = "period")
    val period: String, // WEEKLY, MONTHLY, YEARLY, CUSTOM

    @ColumnInfo(name = "start_date")
    val startDate: LocalDate,

    @ColumnInfo(name = "end_date")
    val endDate: LocalDate? = null,

    @ColumnInfo(name = "alert_threshold")
    val alertThreshold: Float = 0.8f, // 预警阈值(80%)

    @ColumnInfo(name = "alert_enabled")
    val alertEnabled: Boolean = true,

    @ColumnInfo(name = "rollover_enabled")
    val rolloverEnabled: Boolean = false, // 结转到下期

    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true,

    @ColumnInfo(name = "color")
    val color: String = "#4CAF50",

    @ColumnInfo(name = "note")
    val note: String? = null,

    override val createdAt: Instant = Instant.now(),
    override val updatedAt: Instant = Instant.now(),
    override val isDeleted: Boolean = false,
    override val syncStatus: String = BaseEntityDefaults.SYNC_STATUS,
    override val serverVersion: Long = BaseEntityDefaults.SERVER_VERSION
)
