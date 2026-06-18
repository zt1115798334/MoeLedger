package com.moeteam.moeledger.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant

/**
 * 分类实体 - 支持二级分类
 * 功能: 管理收入/支出分类，支持用户自定义分类
 */
@Entity(
    tableName = "categories",
    indices = [
        Index(value = ["parent_id"]),
        Index(value = ["type"]),
        Index(value = ["sort_order"]),
        Index(value = ["is_deleted"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["parent_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class CategoryEntity(
    @PrimaryKey
    override val id: String,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "type")
    val type: String, // INCOME, EXPENSE, TRANSFER

    @ColumnInfo(name = "icon_id")
    val iconId: String, // 关联图标库

    @ColumnInfo(name = "color")
    val color: String,

    @ColumnInfo(name = "parent_id")
    val parentId: String? = null, // 父分类ID，null为顶级分类

    @ColumnInfo(name = "sort_order")
    val sortOrder: Int = 0,

    @ColumnInfo(name = "is_default")
    val isDefault: Boolean = false, // 系统预设分类

    @ColumnInfo(name = "is_visible")
    val isVisible: Boolean = true,

    @ColumnInfo(name = "budget_amount")
    val budgetAmount: String? = null, // 默认预算金额(JSON)

    override val createdAt: Instant = Instant.now(),
    override val updatedAt: Instant = Instant.now(),
    override val isDeleted: Boolean = false,
    override val syncStatus: String = BaseEntityDefaults.SYNC_STATUS,
    override val serverVersion: Long = BaseEntityDefaults.SERVER_VERSION
)
