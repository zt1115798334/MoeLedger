package com.moeteam.moeledger.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

/**
 * 标签实体
 * 功能: 为交易记录添加自定义标签，便于分类筛选
 */
@Entity(tableName = "tags")
data class TagEntity(
    @PrimaryKey
    override val id: String,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "color")
    val color: String,

    @ColumnInfo(name = "icon")
    val icon: String? = null,

    @ColumnInfo(name = "sort_order")
    val sortOrder: Int = 0,

    override val createdAt: Instant = Instant.now(),
    override val updatedAt: Instant = Instant.now(),
    override val isDeleted: Boolean = false,
    override val syncStatus: String = BaseEntityDefaults.SYNC_STATUS,
    override val serverVersion: Long = BaseEntityDefaults.SERVER_VERSION
)
