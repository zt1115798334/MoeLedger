package com.moeteam.moeledger.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

/**
 * 交易-标签 多对多关联表
 */
@Entity(
    tableName = "transaction_tags",
    primaryKeys = ["transaction_id", "tag_id"]
)
data class TransactionTagEntity(
    @ColumnInfo(name = "transaction_id")
    val transactionId: String,

    @ColumnInfo(name = "tag_id")
    val tagId: String,

    @ColumnInfo(name = "created_at")
    val createdAt: Instant = Instant.now()
)
