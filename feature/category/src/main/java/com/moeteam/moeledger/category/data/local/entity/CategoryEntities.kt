package com.moeteam.moeledger.category.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant

// ==========================================
// 分类 Entity
// ==========================================

@Entity(
    tableName = "categories",
    indices = [
        Index(value = ["type"]),
        Index(value = ["parent_id"]),
        Index(value = ["sort_order"]),
        Index(value = ["is_default"]),
        Index(value = ["is_hidden"])
    ]
)
data class CategoryEntity(
    @PrimaryKey
    val id: String,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "type")
    val type: String, // INCOME, EXPENSE, TRANSFER

    @ColumnInfo(name = "icon_id")
    val iconId: String,

    @ColumnInfo(name = "icon_name")
    val iconName: String,

    @ColumnInfo(name = "icon_type")
    val iconType: String, // MATERIAL, EMOJI, CUSTOM

    @ColumnInfo(name = "color")
    val color: String,

    @ColumnInfo(name = "parent_id")
    val parentId: String? = null,

    @ColumnInfo(name = "sort_order")
    val sortOrder: Int = 0,

    @ColumnInfo(name = "is_default")
    val isDefault: Boolean = false,

    @ColumnInfo(name = "is_hidden")
    val isHidden: Boolean = false,

    @ColumnInfo(name = "usage_count")
    val usageCount: Int = 0,

    @ColumnInfo(name = "last_used_at")
    val lastUsedAt: Instant? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: Instant,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Instant,

    @ColumnInfo(name = "is_deleted")
    val isDeleted: Boolean = false
)

// ==========================================
// 图标收藏 Entity
// ==========================================

@Entity(
    tableName = "icon_favorites",
    indices = [
        Index(value = ["icon_id"], unique = true),
        Index(value = ["sort_order"])
    ]
)
data class IconFavoriteEntity(
    @PrimaryKey
    val id: String,

    @ColumnInfo(name = "icon_id")
    val iconId: String,

    @ColumnInfo(name = "sort_order")
    val sortOrder: Int = 0,

    @ColumnInfo(name = "created_at")
    val createdAt: Instant
)

// ==========================================
// 图标使用记录 Entity
// ==========================================

@Entity(
    tableName = "icon_usage_records",
    indices = [
        Index(value = ["icon_id"]),
        Index(value = ["used_at"])
    ]
)
data class IconUsageRecordEntity(
    @PrimaryKey
    val id: String,

    @ColumnInfo(name = "icon_id")
    val iconId: String,

    @ColumnInfo(name = "category_id")
    val categoryId: String? = null,

    @ColumnInfo(name = "used_at")
    val usedAt: Instant
)

// ==========================================
// 热门分类 Entity
// ==========================================

@Entity(
    tableName = "popular_categories",
    indices = [
        Index(value = ["usage_count"]),
        Index(value = ["type"])
    ]
)
data class PopularCategoryEntity(
    @PrimaryKey
    val id: String,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "icon_id")
    val iconId: String,

    @ColumnInfo(name = "icon_name")
    val iconName: String,

    @ColumnInfo(name = "color")
    val color: String,

    @ColumnInfo(name = "type")
    val type: String,

    @ColumnInfo(name = "usage_count")
    val usageCount: Int = 0,

    @ColumnInfo(name = "created_at")
    val createdAt: Instant
)
