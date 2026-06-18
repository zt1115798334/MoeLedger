package com.moeteam.moeledger.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

/**
 * 图标库实体
 * 功能: 存储系统图标和用户自定义图标
 */
@Entity(tableName = "icon_library")
data class IconLibraryEntity(
    @PrimaryKey
    override val id: String,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "icon_type")
    val iconType: String, // MATERIAL, EMOJI, CUSTOM, VECTOR

    @ColumnInfo(name = "icon_value")
    val iconValue: String, // 图标值 (Material图标名、Emoji字符、SVG路径等)

    @ColumnInfo(name = "category")
    val category: String, // 用途分类: ACCOUNT, CATEGORY, TAG, GENERAL

    @ColumnInfo(name = "color")
    val color: String? = null,

    @ColumnInfo(name = "is_system")
    val isSystem: Boolean = true, // 系统预设

    @ColumnInfo(name = "is_visible")
    val isVisible: Boolean = true,

    override val createdAt: Instant = Instant.now(),
    override val updatedAt: Instant = Instant.now(),
    override val isDeleted: Boolean = false,
    override val syncStatus: String = BaseEntityDefaults.SYNC_STATUS,
    override val serverVersion: Long = BaseEntityDefaults.SERVER_VERSION
)
