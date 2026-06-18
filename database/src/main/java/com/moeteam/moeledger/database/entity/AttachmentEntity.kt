package com.moeteam.moeledger.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant

/**
 * 账单附件实体
 * 功能: 管理交易记录的附件(图片、PDF、发票等)
 */
@Entity(
    tableName = "attachments",
    indices = [
        Index(value = ["transaction_id"]),
        Index(value = ["file_type"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = TransactionEntity::class,
            parentColumns = ["id"],
            childColumns = ["transaction_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class AttachmentEntity(
    @PrimaryKey
    override val id: String,

    @ColumnInfo(name = "transaction_id")
    val transactionId: String,

    @ColumnInfo(name = "file_name")
    val fileName: String,

    @ColumnInfo(name = "file_path")
    val filePath: String, // 本地文件路径或远程URL

    @ColumnInfo(name = "file_type")
    val fileType: String, // IMAGE, PDF, INVOICE, RECEIPT, OTHER

    @ColumnInfo(name = "mime_type")
    val mimeType: String? = null,

    @ColumnInfo(name = "file_size")
    val fileSize: Long = 0, // 文件大小(字节)

    @ColumnInfo(name = "thumbnail_path")
    val thumbnailPath: String? = null, // 缩略图路径

    @ColumnInfo(name = "is_remote")
    val isRemote: Boolean = false, // 是否为远程文件

    @ColumnInfo(name = "remote_url")
    val remoteUrl: String? = null, // 远程URL

    @ColumnInfo(name = "md5_hash")
    val md5Hash: String? = null, // 文件校验

    @ColumnInfo(name = "note")
    val note: String? = null,

    override val createdAt: Instant = Instant.now(),
    override val updatedAt: Instant = Instant.now(),
    override val isDeleted: Boolean = false,
    override val syncStatus: String = BaseEntityDefaults.SYNC_STATUS,
    override val serverVersion: Long = BaseEntityDefaults.SERVER_VERSION
)
