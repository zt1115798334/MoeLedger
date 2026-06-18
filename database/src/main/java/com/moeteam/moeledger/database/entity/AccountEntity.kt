package com.moeteam.moeledger.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.time.Instant

/**
 * 账户实体
 * 功能: 管理用户的各类账户(银行卡、支付宝、微信、现金等)
 */
@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey
    override val id: String,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "type")
    val type: String, // CASH, BANK, CREDIT_CARD, ALIPAY, WECHAT, INVESTMENT, OTHER

    @ColumnInfo(name = "icon_id")
    val iconId: String, // 关联图标库

    @ColumnInfo(name = "color")
    val color: String, // 账户主题色

    @ColumnInfo(name = "currency")
    val currency: String = "CNY",

    @ColumnInfo(name = "initial_balance")
    val initialBalance: BigDecimal = BigDecimal.ZERO,

    @ColumnInfo(name = "current_balance")
    val currentBalance: BigDecimal = BigDecimal.ZERO,

    @ColumnInfo(name = "credit_limit")
    val creditLimit: BigDecimal? = null, // 信用卡额度

    @ColumnInfo(name = "billing_day")
    val billingDay: Int? = null, // 信用卡账单日

    @ColumnInfo(name = "due_day")
    val dueDay: Int? = null, // 信用卡还款日

    @ColumnInfo(name = "include_in_total")
    val includeInTotal: Boolean = true,

    @ColumnInfo(name = "sort_order")
    val sortOrder: Int = 0,

    @ColumnInfo(name = "is_archived")
    val isArchived: Boolean = false,

    @ColumnInfo(name = "note")
    val note: String? = null,

    override val createdAt: Instant = Instant.now(),
    override val updatedAt: Instant = Instant.now(),
    override val isDeleted: Boolean = false,
    override val syncStatus: String = BaseEntityDefaults.SYNC_STATUS,
    override val serverVersion: Long = BaseEntityDefaults.SERVER_VERSION
)
