package com.moeteam.moeledger.transaction.data.repository

import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.common.dispatcher.MoeDispatcher
import com.moeteam.moeledger.transaction.data.local.dao.TransactionDao
import com.moeteam.moeledger.transaction.data.local.dao.TransactionTagDao
import com.moeteam.moeledger.transaction.data.local.dao.TransactionAttachmentDao
import com.moeteam.moeledger.transaction.data.local.dao.TagDao
import com.moeteam.moeledger.transaction.data.local.dao.CategoryDao
import com.moeteam.moeledger.transaction.data.local.entity.TransactionEntity
import com.moeteam.moeledger.transaction.data.local.entity.TransactionTagEntity
import com.moeteam.moeledger.transaction.data.local.entity.TransactionAttachmentEntity
import com.moeteam.moeledger.transaction.data.local.entity.TagEntity
import com.moeteam.moeledger.transaction.data.local.entity.CategoryEntity
import com.moeteam.moeledger.transaction.domain.model.Transaction
import com.moeteam.moeledger.transaction.domain.model.TransactionType
import com.moeteam.moeledger.transaction.domain.model.Tag
import com.moeteam.moeledger.transaction.domain.model.Category
import com.moeteam.moeledger.transaction.domain.model.Account
import com.moeteam.moeledger.transaction.domain.model.Attachment
import com.moeteam.moeledger.transaction.domain.model.AttachmentType
import com.moeteam.moeledger.transaction.domain.model.TransactionTemplate
import com.moeteam.moeledger.transaction.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID
import javax.inject.Inject

// ==========================================
// Repository Implementation
// ==========================================

class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
    private val transactionTagDao: TransactionTagDao,
    private val attachmentDao: TransactionAttachmentDao,
    private val tagDao: TagDao,
    private val categoryDao: CategoryDao,
    private val dispatchers: MoeDispatcher
) : TransactionRepository {

    // ==========================================
    // 交易记录
    // ==========================================
    
    override suspend fun getTransactionById(id: String): MoeResult<Transaction> =
        withContext(dispatchers.io) {
            try {
                val entity = transactionDao.getById(id) ?: return@withContext MoeResult.Error("交易记录不存在")
                val tagIds = transactionTagDao.getTagIdsByTransactionId(id)
                val tags = tagIds.mapNotNull { tagDao.getById(it)?.toDomain() }
                val attachments = attachmentDao.getByTransactionId(id).map { it.toDomain() }
                
                MoeResult.Success(entity.toDomain(tags, attachments))
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "获取交易记录失败")
            }
        }

    override fun observeTransactionById(id: String): Flow<Transaction?> {
        return transactionDao.getByIdFlow(id).map { entity ->
            entity?.let {
                val tagIds = transactionTagDao.getTagIdsByTransactionId(id)
                val tags = tagIds.mapNotNull { tagDao.getById(it)?.toDomain() }
                val attachments = attachmentDao.getByTransactionId(id).map { att -> att.toDomain() }
                it.toDomain(tags, attachments)
            }
        }
    }

    override fun getTransactionsFlow(
        type: String?,
        categoryId: String?,
        accountId: String?,
        startDate: LocalDate?,
        endDate: LocalDate?,
        query: String?
    ): Flow<List<Transaction>> {
        val flow = when {
            query != null -> transactionDao.searchFlow(query)
            type != null && categoryId != null -> transactionDao.getByTypeFlow(type)
            type != null -> transactionDao.getByTypeFlow(type)
            accountId != null -> transactionDao.getByAccountFlow(accountId)
            startDate != null && endDate != null -> transactionDao.getByDateRangeFlow(startDate, endDate)
            else -> transactionDao.getAllFlow()
        }
        
        return flow.map { entities ->
            entities.map { entity ->
                val tagIds = transactionTagDao.getTagIdsByTransactionId(entity.id)
                val tags = tagIds.mapNotNull { tagDao.getById(it)?.toDomain() }
                val attachments = attachmentDao.getByTransactionId(entity.id).map { it.toDomain() }
                entity.toDomain(tags, attachments)
            }
        }
    }

    override fun getTransactionsPaging(
        type: String?,
        categoryId: String?,
        accountId: String?,
        startDate: LocalDate?,
        endDate: LocalDate?
    ): Flow<androidx.paging.PagingData<Transaction>> {
        // TODO: 实现 Paging
        return kotlinx.coroutines.flow.flowOf(emptyList())
    }

    override fun getRecentTransactions(limit: Int): Flow<List<Transaction>> {
        return transactionDao.getRecentFlow(limit).map { entities ->
            entities.map { entity ->
                val tagIds = transactionTagDao.getTagIdsByTransactionId(entity.id)
                val tags = tagIds.mapNotNull { tagDao.getById(it)?.toDomain() }
                val attachments = attachmentDao.getByTransactionId(entity.id).map { it.toDomain() }
                entity.toDomain(tags, attachments)
            }
        }
    }

    override fun searchTransactions(query: String): Flow<List<Transaction>> {
        return transactionDao.searchFlow(query).map { entities ->
            entities.map { entity ->
                val tagIds = transactionTagDao.getTagIdsByTransactionId(entity.id)
                val tags = tagIds.mapNotNull { tagDao.getById(it)?.toDomain() }
                val attachments = attachmentDao.getByTransactionId(entity.id).map { it.toDomain() }
                entity.toDomain(tags, attachments)
            }
        }
    }

    // ==========================================
    // 创建/更新/删除
    // ==========================================
    
    override suspend fun createTransaction(transaction: Transaction): MoeResult<String> =
        withContext(dispatchers.io) {
            try {
                val id = UUID.randomUUID().toString()
                val entity = transaction.copy(id = id).toEntity()
                
                transactionDao.insert(entity)
                
                // 插入标签关联
                transaction.tags.forEach { tag ->
                    transactionTagDao.insert(
                        TransactionTagEntity(
                            transactionId = id,
                            tagId = tag.id
                        )
                    )
                }
                
                // 插入附件
                transaction.attachments.forEach { attachment ->
                    attachmentDao.insert(attachment.copy(id = UUID.randomUUID().toString()).toEntity(id))
                }
                
                MoeResult.Success(id)
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "创建交易失败")
            }
        }

    override suspend fun updateTransaction(transaction: Transaction): MoeResult<Unit> =
        withContext(dispatchers.io) {
            try {
                val entity = transaction.toEntity()
                transactionDao.update(entity)
                
                // 更新标签关联
                transactionTagDao.deleteByTransactionId(transaction.id)
                transaction.tags.forEach { tag ->
                    transactionTagDao.insert(
                        TransactionTagEntity(
                            transactionId = transaction.id,
                            tagId = tag.id
                        )
                    )
                }
                
                // 更新附件
                attachmentDao.deleteByTransactionId(transaction.id)
                transaction.attachments.forEach { attachment ->
                    attachmentDao.insert(attachment.toEntity(transaction.id))
                }
                
                MoeResult.Success(Unit)
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "更新交易失败")
            }
        }

    override suspend fun deleteTransaction(id: String): MoeResult<Unit> =
        withContext(dispatchers.io) {
            try {
                transactionDao.softDelete(id, Instant.now().toEpochMilli())
                MoeResult.Success(Unit)
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "删除交易失败")
            }
        }

    override suspend fun deleteTransactions(ids: List<String>): MoeResult<Unit> =
        withContext(dispatchers.io) {
            try {
                val now = Instant.now().toEpochMilli()
                ids.forEach { id ->
                    transactionDao.softDelete(id, now)
                }
                MoeResult.Success(Unit)
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "批量删除失败")
            }
        }

    // ==========================================
    // 附件
    // ==========================================
    
    override suspend fun addAttachment(
        transactionId: String,
        attachment: Attachment
    ): MoeResult<Unit> =
        withContext(dispatchers.io) {
            try {
                attachmentDao.insert(attachment.toEntity(transactionId))
                MoeResult.Success(Unit)
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "添加附件失败")
            }
        }

    override suspend fun deleteAttachment(attachmentId: String): MoeResult<Unit> =
        withContext(dispatchers.io) {
            try {
                attachmentDao.deleteById(attachmentId)
                MoeResult.Success(Unit)
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "删除附件失败")
            }
        }

    override suspend fun getAttachments(transactionId: String): MoeResult<List<Attachment>> =
        withContext(dispatchers.io) {
            try {
                val attachments = attachmentDao.getByTransactionId(transactionId).map { it.toDomain() }
                MoeResult.Success(attachments)
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "获取附件失败")
            }
        }

    // ==========================================
    // 标签
    // ==========================================
    
    override fun getAllTags(): Flow<List<Tag>> {
        return tagDao.getAllFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun createTag(tag: Tag): MoeResult<String> =
        withContext(dispatchers.io) {
            try {
                val id = UUID.randomUUID().toString()
                tagDao.insert(tag.copy(id = id).toEntity())
                MoeResult.Success(id)
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "创建标签失败")
            }
        }

    override suspend fun updateTransactionTags(
        transactionId: String,
        tagIds: List<String>
    ): MoeResult<Unit> =
        withContext(dispatchers.io) {
            try {
                transactionTagDao.deleteByTransactionId(transactionId)
                tagIds.forEach { tagId ->
                    transactionTagDao.insert(
                        TransactionTagEntity(
                            transactionId = transactionId,
                            tagId = tagId
                        )
                    )
                }
                MoeResult.Success(Unit)
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "更新标签失败")
            }
        }

    // ==========================================
    // 分类
    // ==========================================
    
    override fun getCategories(type: String): Flow<List<Category>> {
        return categoryDao.getByTypeFlow(type).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getSubCategories(parentId: String): Flow<List<Category>> {
        return categoryDao.getByParentIdFlow(parentId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    // ==========================================
    // 账户
    // ==========================================
    
    override fun getAllAccounts(): Flow<List<Account>> {
        // TODO: 从 AccountDao 获取
        return kotlinx.coroutines.flow.flowOf(emptyList())
    }

    override suspend fun getAccountBalance(accountId: String): MoeResult<BigDecimal> =
        withContext(dispatchers.io) {
            try {
                // TODO: 从 AccountDao 获取余额
                MoeResult.Success(BigDecimal.ZERO)
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "获取余额失败")
            }
        }

    // ==========================================
    // 模板
    // ==========================================
    
    override fun getAllTemplates(): Flow<List<TransactionTemplate>> {
        // TODO: 从 TemplateDao 获取
        return kotlinx.coroutines.flow.flowOf(emptyList())
    }

    override fun getQuickAccessTemplates(): Flow<List<TransactionTemplate>> {
        // TODO: 从 TemplateDao 获取
        return kotlinx.coroutines.flow.flowOf(emptyList())
    }

    override suspend fun createTemplate(template: TransactionTemplate): MoeResult<String> =
        withContext(dispatchers.io) {
            try {
                val id = UUID.randomUUID().toString()
                // TODO: 保存模板
                MoeResult.Success(id)
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "创建模板失败")
            }
        }

    override suspend fun updateTemplate(template: TransactionTemplate): MoeResult<Unit> =
        withContext(dispatchers.io) {
            try {
                // TODO: 更新模板
                MoeResult.Success(Unit)
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "更新模板失败")
            }
        }

    override suspend fun deleteTemplate(id: String): MoeResult<Unit> =
        withContext(dispatchers.io) {
            try {
                // TODO: 删除模板
                MoeResult.Success(Unit)
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "删除模板失败")
            }
        }

    override suspend fun createFromTemplate(
        templateId: String,
        amount: BigDecimal?
    ): MoeResult<String> =
        withContext(dispatchers.io) {
            try {
                // TODO: 从模板创建交易
                MoeResult.Success(UUID.randomUUID().toString())
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "从模板创建失败")
            }
        }

    // ==========================================
    // 统计
    // ==========================================
    
    override suspend fun getCategorySummary(
        type: String,
        startDate: LocalDate,
        endDate: LocalDate
    ): MoeResult<Map<String, BigDecimal>> =
        withContext(dispatchers.io) {
            try {
                val summary = transactionDao.getCategorySummary(type, startDate, endDate)
                MoeResult.Success(summary.associate { it.categoryId to it.total })
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "获取分类统计失败")
            }
        }

    override suspend fun getDailySummary(
        type: String,
        startDate: LocalDate,
        endDate: LocalDate
    ): MoeResult<Map<LocalDate, BigDecimal>> =
        withContext(dispatchers.io) {
            try {
                val summary = transactionDao.getDailySummary(type, startDate, endDate)
                MoeResult.Success(summary.associate { it.date to it.total })
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "获取日统计失败")
            }
        }

    override suspend fun getAccountSummary(
        type: String,
        startDate: LocalDate,
        endDate: LocalDate
    ): MoeResult<Map<String, BigDecimal>> =
        withContext(dispatchers.io) {
            try {
                // TODO: 实现账户统计
                MoeResult.Success(emptyMap())
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "获取账户统计失败")
            }
        }
}

// ==========================================
// 扩展函数 - 映射
// ==========================================

private fun TransactionEntity.toDomain(
    tags: List<Tag> = emptyList(),
    attachments: List<Attachment> = emptyList()
): Transaction {
    return Transaction(
        id = id,
        type = TransactionType.valueOf(type),
        amount = amount,
        categoryId = categoryId,
        accountId = accountId,
        toAccountId = toAccountId,
        counterparty = counterparty,
        date = date,
        time = LocalTime.parse(time),
        note = note,
        tags = tags,
        attachments = attachments,
        latitude = latitude,
        longitude = longitude,
        locationName = locationName,
        isRecurring = isRecurring,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

private fun Transaction.toEntity(): TransactionEntity {
    return TransactionEntity(
        id = id,
        type = type.name,
        amount = amount,
        categoryId = categoryId,
        subCategoryId = null,
        accountId = accountId,
        toAccountId = toAccountId,
        counterparty = counterparty,
        date = date,
        time = time.toString(),
        note = note,
        latitude = latitude,
        longitude = longitude,
        locationName = locationName,
        currencyCode = currency.code,
        exchangeRate = exchangeRate,
        isRecurring = isRecurring,
        recurringRule = null, // TODO: 序列化
        templateId = templateId,
        voiceRawText = voiceRawText,
        isFromVoice = isFromVoice,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

private fun TagEntity.toDomain(): Tag {
    return Tag(
        id = id,
        name = name,
        color = color,
        icon = icon
    )
}

private fun Tag.toEntity(): TagEntity {
    return TagEntity(
        id = id,
        name = name,
        color = color,
        icon = icon
    )
}

private fun CategoryEntity.toDomain(): Category {
    return Category(
        id = id,
        name = name,
        type = TransactionType.valueOf(type),
        icon = icon,
        color = color,
        parentId = parentId,
        sortOrder = sort,
        isDefault = isDefault
    )
}

private fun TransactionAttachmentEntity.toDomain(): Attachment {
    return Attachment(
        id = id,
        uri = uri,
        type = AttachmentType.valueOf(type),
        fileName = fileName,
        fileSize = fileSize,
        mimeType = mimeType,
        thumbnailUri = thumbnailUri
    )
}

private fun Attachment.toEntity(transactionId: String): TransactionAttachmentEntity {
    return TransactionAttachmentEntity(
        id = id,
        transactionId = transactionId,
        uri = uri,
        type = type.name,
        fileName = fileName,
        fileSize = fileSize,
        mimeType = mimeType,
        thumbnailUri = thumbnailUri
    )
}
