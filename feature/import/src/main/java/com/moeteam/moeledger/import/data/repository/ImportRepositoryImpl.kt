package com.moeteam.moeledger.import.data.repository

import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.common.dispatcher.MoeDispatcher
import com.moeteam.moeledger.import.data.local.dao.ImportRecordDao
import com.moeteam.moeledger.import.data.local.dao.ImportTransactionDao
import com.moeteam.moeledger.import.data.local.dao.CategoryMappingRuleDao
import com.moeteam.moeledger.import.data.local.entity.ImportRecordEntity
import com.moeteam.moeledger.import.data.local.entity.ImportTransactionEntity
import com.moeteam.moeledger.import.data.local.entity.CategoryMappingRuleEntity
import com.moeteam.moeledger.import.data.parser.BillParserFactory
import com.moeteam.moeledger.import.domain.model.*
import com.moeteam.moeledger.import.domain.repository.ImportRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.math.BigDecimal
import java.security.MessageDigest
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID
import javax.inject.Inject

// ==========================================
// Repository Implementation
// ==========================================

class ImportRepositoryImpl @Inject constructor(
    private val importRecordDao: ImportRecordDao,
    private val importTransactionDao: ImportTransactionDao,
    private val categoryMappingRuleDao: CategoryMappingRuleDao,
    private val dispatchers: MoeDispatcher
) : ImportRepository {

    // ==========================================
    // 解析
    // ==========================================
    
    override suspend fun parseBill(
        inputStream: InputStream,
        source: ImportSource,
        fileName: String
    ): MoeResult<ParseResult> =
        withContext(dispatchers.io) {
            try {
                val parser = BillParserFactory.createParser(source)
                val result = parser.parse(inputStream)
                MoeResult.Success(result)
            } catch (e: Exception) {
                MoeResult.Error("解析失败: ${e.message}")
            }
        }

    override suspend fun parseBillPreview(
        inputStream: InputStream,
        source: ImportSource,
        maxRows: Int
    ): MoeResult<ParseResult> =
        withContext(dispatchers.io) {
            try {
                val parser = BillParserFactory.createParser(source)
                val result = parser.parsePreview(inputStream, maxRows)
                MoeResult.Success(result)
            } catch (e: Exception) {
                MoeResult.Error("预览解析失败: ${e.message}")
            }
        }

    // ==========================================
    // 分类匹配
    // ==========================================
    
    override suspend fun matchCategory(
        transaction: ParsedTransaction
    ): MoeResult<String?> =
        withContext(dispatchers.io) {
            try {
                val category = findMatchingCategory(transaction)
                MoeResult.Success(category)
            } catch (e: Exception) {
                MoeResult.Error("分类匹配失败: ${e.message}")
            }
        }

    override suspend fun batchMatchCategories(
        transactions: List<ParsedTransaction>
    ): MoeResult<List<ParsedTransaction>> =
        withContext(dispatchers.io) {
            try {
                val matched = transactions.map { transaction ->
                    val categoryId = findMatchingCategory(transaction)
                    transaction.copy(
                        matchedCategoryId = categoryId,
                        matchedCategoryName = null // TODO: 获取分类名称
                    )
                }
                MoeResult.Success(matched)
            } catch (e: Exception) {
                MoeResult.Error("批量分类匹配失败: ${e.message}")
            }
        }

    private suspend fun findMatchingCategory(transaction: ParsedTransaction): String? {
        // 1. 尝试通过关键词匹配
        val keywords = listOfNotNull(
            transaction.counterparty,
            transaction.commodity,
            transaction.category
        )
        
        for (keyword in keywords) {
            val rule = categoryMappingRuleDao.findMatchingRule(
                source = transaction.source.name,
                keyword = keyword
            )
            if (rule != null) {
                return rule.categoryId
            }
        }
        
        // 2. 使用默认分类规则
        return getDefaultCategory(transaction)
    }

    private fun getDefaultCategory(transaction: ParsedTransaction): String? {
        // 根据交易对方和商品名称推断分类
        val text = "${transaction.counterparty.orEmpty()} ${transaction.commodity.orEmpty()}".lowercase()
        
        return when {
            text.contains("餐") || text.contains("食") || text.contains("美团") || 
            text.contains("饿了么") || text.contains("麦当劳") || text.contains("肯德基") -> "food"
            
            text.contains("交通") || text.contains("地铁") || text.contains("公交") ||
            text.contains("滴滴") || text.contains("打车") -> "transport"
            
            text.contains("淘宝") || text.contains("京东") || text.contains("拼多多") ||
            text.contains("购物") -> "shopping"
            
            text.contains("电影") || text.contains("游戏") || text.contains("娱乐") ||
            text.contains("KTV") -> "entertainment"
            
            text.contains("房租") || text.contains("水电") || text.contains("物业") -> "housing"
            
            text.contains("医") || text.contains("药") || text.contains("医院") -> "medical"
            
            text.contains("学") || text.contains("教育") || text.contains("培训") -> "education"
            
            else -> null
        }
    }

    // ==========================================
    // 重复检测
    // ==========================================
    
    override suspend fun checkDuplicates(
        transactions: List<ParsedTransaction>
    ): MoeResult<List<ParsedTransaction>> =
        withContext(dispatchers.io) {
            try {
                val checked = transactions.map { transaction ->
                    val isDuplicate = importTransactionDao.findBySourceId(
                        source = transaction.source.name,
                        sourceId = transaction.sourceId
                    ) != null
                    
                    transaction.copy(isDuplicate = isDuplicate)
                }
                MoeResult.Success(checked)
            } catch (e: Exception) {
                MoeResult.Error("重复检测失败: ${e.message}")
            }
        }

    override suspend fun isDuplicate(
        source: ImportSource,
        sourceId: String
    ): MoeResult<Boolean> =
        withContext(dispatchers.io) {
            try {
                val existing = importTransactionDao.findBySourceId(source.name, sourceId)
                MoeResult.Success(existing != null)
            } catch (e: Exception) {
                MoeResult.Error("重复检测失败: ${e.message}")
            }
        }

    // ==========================================
    // 导入
    // ==========================================
    
    override suspend fun importTransactions(
        importId: String,
        transactions: List<ParsedTransaction>,
        config: ImportConfig
    ): MoeResult<ImportStatistics> =
        withContext(dispatchers.io) {
            try {
                var importedCount = 0
                var skippedCount = 0
                var failedCount = 0
                var totalIncome = BigDecimal.ZERO
                var totalExpense = BigDecimal.ZERO
                var totalTransfer = BigDecimal.ZERO
                
                val entities = transactions.mapNotNull { transaction ->
                    try {
                        // 检查是否跳过重复
                        if (config.skipDuplicates && transaction.isDuplicate) {
                            skippedCount++
                            return@mapNotNull null
                        }
                        
                        // 日期范围过滤
                        if (config.dateRangeStart != null && transaction.transactionDate.isBefore(config.dateRangeStart)) {
                            skippedCount++
                            return@mapNotNull null
                        }
                        if (config.dateRangeEnd != null && transaction.transactionDate.isAfter(config.dateRangeEnd)) {
                            skippedCount++
                            return@mapNotNull null
                        }
                        
                        // 金额过滤
                        if (config.minAmount != null && transaction.amount < config.minAmount) {
                            skippedCount++
                            return@mapNotNull null
                        }
                        if (config.maxAmount != null && transaction.amount > config.maxAmount) {
                            skippedCount++
                            return@mapNotNull null
                        }
                        
                        // 统计
                        when (transaction.type) {
                            ImportTransactionType.INCOME -> totalIncome += transaction.amount
                            ImportTransactionType.EXPENSE -> totalExpense += transaction.amount
                            ImportTransactionType.TRANSFER -> totalTransfer += transaction.amount
                            else -> {}
                        }
                        
                        importedCount++
                        
                        ImportTransactionEntity(
                            id = UUID.randomUUID().toString(),
                            importId = importId,
                            source = transaction.source.name,
                            sourceId = transaction.sourceId,
                            type = transaction.type.name,
                            amount = transaction.amount,
                            counterparty = transaction.counterparty,
                            commodity = transaction.commodity,
                            category = transaction.category,
                            note = transaction.note,
                            transactionTime = transaction.transactionTime.atZone(ZoneId.systemDefault()).toInstant(),
                            transactionDate = transaction.transactionDate,
                            paymentMethod = transaction.paymentMethod,
                            transactionStatus = transaction.transactionStatus,
                            merchantId = transaction.merchantId,
                            merchantName = transaction.merchantName,
                            matchedCategoryId = transaction.matchedCategoryId,
                            matchedCategoryName = transaction.matchedCategoryName,
                            matchedAccountId = config.defaultAccountId,
                            isDuplicate = transaction.isDuplicate,
                            duplicateOfId = transaction.duplicateOfId,
                            status = "IMPORTED",
                            errorMessage = null,
                            createdAt = Instant.now()
                        )
                    } catch (e: Exception) {
                        failedCount++
                        null
                    }
                }
                
                // 批量插入
                importTransactionDao.insertAll(entities)
                
                // 保存导入记录
                val totalAmount = totalIncome + totalExpense + totalTransfer
                val record = ImportRecordEntity(
                    id = importId,
                    source = config.source.name,
                    fileName = "", // TODO: 从参数获取
                    fileSize = 0, // TODO: 从参数获取
                    fileHash = "", // TODO: 从参数获取
                    status = "COMPLETED",
                    totalRecords = importedCount + skippedCount + failedCount,
                    importedRecords = importedCount,
                    skippedRecords = skippedCount,
                    failedRecords = failedCount,
                    dateRangeStart = transactions.minOfOrNull { it.transactionDate },
                    dateRangeEnd = transactions.maxOfOrNull { it.transactionDate },
                    totalAmount = totalAmount,
                    totalIncome = totalIncome,
                    totalExpense = totalExpense,
                    configJson = null,
                    errorCount = failedCount,
                    importedAt = Instant.now(),
                    createdAt = Instant.now()
                )
                
                importRecordDao.insert(record)
                
                MoeResult.Success(ImportStatistics(
                    totalRecords = importedCount + skippedCount + failedCount,
                    importedRecords = importedCount,
                    skippedRecords = skippedCount,
                    failedRecords = failedCount,
                    totalIncome = totalIncome,
                    totalExpense = totalExpense,
                    totalTransfer = totalTransfer
                ))
            } catch (e: Exception) {
                MoeResult.Error("导入失败: ${e.message}")
            }
        }

    override suspend fun getImportHistory(): Flow<List<ImportRecord>> {
        return importRecordDao.getAllFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getImportById(id: String): MoeResult<ImportRecord> =
        withContext(dispatchers.io) {
            try {
                val entity = importRecordDao.getById(id) ?: return@withContext MoeResult.Error("导入记录不存在")
                MoeResult.Success(entity.toDomain())
            } catch (e: Exception) {
                MoeResult.Error("获取导入记录失败: ${e.message}")
            }
        }

    override suspend fun getImportTransactions(importId: String): Flow<List<ParsedTransaction>> {
        return importTransactionDao.getByImportIdFlow(importId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun deleteImport(id: String): MoeResult<Unit> =
        withContext(dispatchers.io) {
            try {
                importRecordDao.softDelete(id)
                importTransactionDao.deleteByImportId(id)
                MoeResult.Success(Unit)
            } catch (e: Exception) {
                MoeResult.Error("删除导入记录失败: ${e.message}")
            }
        }

    // ==========================================
    // 统计
    // ==========================================
    
    override suspend fun getImportStatistics(): MoeResult<ImportStatistics> =
        withContext(dispatchers.io) {
            try {
                val totalIncome = importRecordDao.getTotalIncome() ?: BigDecimal.ZERO
                val totalExpense = importRecordDao.getTotalExpense() ?: BigDecimal.ZERO
                val totalCount = importRecordDao.getCount()
                
                MoeResult.Success(ImportStatistics(
                    totalRecords = totalCount,
                    totalIncome = totalIncome,
                    totalExpense = totalExpense
                ))
            } catch (e: Exception) {
                MoeResult.Error("获取统计失败: ${e.message}")
            }
        }

    override suspend fun getSourceStatistics(source: ImportSource): MoeResult<ImportStatistics> =
        withContext(dispatchers.io) {
            try {
                val count = importRecordDao.getCountBySource(source.name)
                MoeResult.Success(ImportStatistics(totalRecords = count))
            } catch (e: Exception) {
                MoeResult.Error("获取来源统计失败: ${e.message}")
            }
        }

    // ==========================================
    // 分类映射规则
    // ==========================================
    
    override suspend fun getCategoryMappingRules(source: ImportSource): Flow<List<CategoryMappingRule>> {
        return categoryMappingRuleDao.getBySourceFlow(source.name).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun addCategoryMappingRule(rule: CategoryMappingRule): MoeResult<String> =
        withContext(dispatchers.io) {
            try {
                val id = UUID.randomUUID().toString()
                categoryMappingRuleDao.insert(rule.copy(id = id).toEntity())
                MoeResult.Success(id)
            } catch (e: Exception) {
                MoeResult.Error("添加规则失败: ${e.message}")
            }
        }

    override suspend fun updateCategoryMappingRule(rule: CategoryMappingRule): MoeResult<Unit> =
        withContext(dispatchers.io) {
            try {
                categoryMappingRuleDao.update(rule.toEntity())
                MoeResult.Success(Unit)
            } catch (e: Exception) {
                MoeResult.Error("更新规则失败: ${e.message}")
            }
        }

    override suspend fun deleteCategoryMappingRule(id: String): MoeResult<Unit> =
        withContext(dispatchers.io) {
            try {
                categoryMappingRuleDao.deleteById(id)
                MoeResult.Success(Unit)
            } catch (e: Exception) {
                MoeResult.Error("删除规则失败: ${e.message}")
            }
        }

    // ==========================================
    // 工具方法
    // ==========================================
    
    override suspend fun detectSource(fileName: String): ImportSource? {
        return BillParserFactory.detectSource(fileName)
    }

    override suspend fun calculateFileHash(inputStream: InputStream): MoeResult<String> =
        withContext(Dispatchers.IO) {
            try {
                val digest = MessageDigest.getInstance("SHA-256")
                val buffer = ByteArray(8192)
                var bytesRead: Int
                
                while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                    digest.update(buffer, 0, bytesRead)
                }
                
                val hash = digest.digest().joinToString("") { "%02x".format(it) }
                MoeResult.Success(hash)
            } catch (e: Exception) {
                MoeResult.Error("计算文件哈希失败: ${e.message}")
            }
        }

    override suspend fun checkFileExists(fileHash: String): MoeResult<Boolean> =
        withContext(dispatchers.io) {
            try {
                val existing = importRecordDao.getByFileHash(fileHash)
                MoeResult.Success(existing != null)
            } catch (e: Exception) {
                MoeResult.Error("检查文件失败: ${e.message}")
            }
        }
}

// ==========================================
// 扩展函数 - 映射
// ==========================================

private fun ImportRecordEntity.toDomain(): ImportRecord {
    return ImportRecord(
        id = id,
        source = ImportSource.valueOf(source),
        fileName = fileName,
        fileSize = fileSize,
        fileHash = fileHash,
        status = ImportStatus.valueOf(status),
        totalRecords = totalRecords,
        importedRecords = importedRecords,
        skippedRecords = skippedRecords,
        failedRecords = failedRecords,
        dateRangeStart = dateRangeStart,
        dateRangeEnd = dateRangeEnd,
        totalAmount = totalAmount,
        importedAt = importedAt,
        createdAt = createdAt
    )
}

private fun ImportTransactionEntity.toDomain(): ParsedTransaction {
    return ParsedTransaction(
        id = id,
        source = ImportSource.valueOf(source),
        sourceId = sourceId,
        type = ImportTransactionType.valueOf(type),
        amount = amount,
        counterparty = counterparty,
        commodity = commodity,
        category = category,
        note = note,
        transactionTime = java.time.LocalDateTime.ofInstant(transactionTime, java.time.ZoneId.systemDefault()),
        transactionDate = transactionDate,
        paymentMethod = paymentMethod,
        transactionStatus = transactionStatus,
        merchantId = merchantId,
        merchantName = merchantName,
        matchedCategoryId = matchedCategoryId,
        matchedCategoryName = matchedCategoryName,
        matchedAccountId = matchedAccountId,
        isDuplicate = isDuplicate,
        duplicateOfId = duplicateOfId,
        hasError = status == "FAILED",
        errorMessage = errorMessage
    )
}

private fun CategoryMappingRuleEntity.toDomain(): CategoryMappingRule {
    return CategoryMappingRule(
        id = id,
        source = ImportSource.valueOf(source),
        keyword = keyword,
        categoryId = categoryId,
        categoryName = categoryName,
        priority = priority,
        isRegex = isRegex,
        isEnabled = isEnabled
    )
}

private fun CategoryMappingRule.toEntity(): CategoryMappingRuleEntity {
    return CategoryMappingRuleEntity(
        id = id,
        source = source.name,
        keyword = keyword,
        categoryId = categoryId,
        categoryName = categoryName,
        priority = priority,
        isRegex = isRegex,
        isEnabled = isEnabled
    )
}
