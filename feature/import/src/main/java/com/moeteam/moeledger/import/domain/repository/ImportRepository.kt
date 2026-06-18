package com.moeteam.moeledger.import.domain.repository

import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.import.domain.model.*
import kotlinx.coroutines.flow.Flow
import java.io.InputStream
import java.math.BigDecimal
import java.time.LocalDate

// ==========================================
// Repository Interface
// ==========================================

interface ImportRepository {

    // ==========================================
    // 解析
    // ==========================================
    
    suspend fun parseBill(
        inputStream: InputStream,
        source: ImportSource,
        fileName: String
    ): MoeResult<ParseResult>
    
    suspend fun parseBillPreview(
        inputStream: InputStream,
        source: ImportSource,
        maxRows: Int = 10
    ): MoeResult<ParseResult>

    // ==========================================
    // 分类匹配
    // ==========================================
    
    suspend fun matchCategory(
        transaction: ParsedTransaction
    ): MoeResult<String?>
    
    suspend fun batchMatchCategories(
        transactions: List<ParsedTransaction>
    ): MoeResult<List<ParsedTransaction>>

    // ==========================================
    // 重复检测
    // ==========================================
    
    suspend fun checkDuplicates(
        transactions: List<ParsedTransaction>
    ): MoeResult<List<ParsedTransaction>>
    
    suspend fun isDuplicate(
        source: ImportSource,
        sourceId: String
    ): MoeResult<Boolean>

    // ==========================================
    // 导入
    // ==========================================
    
    suspend fun importTransactions(
        importId: String,
        transactions: List<ParsedTransaction>,
        config: ImportConfig
    ): MoeResult<ImportStatistics>
    
    suspend fun getImportHistory(): Flow<List<ImportRecord>>
    
    suspend fun getImportById(id: String): MoeResult<ImportRecord>
    
    suspend fun getImportTransactions(importId: String): Flow<List<ParsedTransaction>>
    
    suspend fun deleteImport(id: String): MoeResult<Unit>

    // ==========================================
    // 统计
    // ==========================================
    
    suspend fun getImportStatistics(): MoeResult<ImportStatistics>
    
    suspend fun getSourceStatistics(source: ImportSource): MoeResult<ImportStatistics>

    // ==========================================
    // 分类映射规则
    // ==========================================
    
    suspend fun getCategoryMappingRules(source: ImportSource): Flow<List<CategoryMappingRule>>
    
    suspend fun addCategoryMappingRule(rule: CategoryMappingRule): MoeResult<String>
    
    suspend fun updateCategoryMappingRule(rule: CategoryMappingRule): MoeResult<Unit>
    
    suspend fun deleteCategoryMappingRule(id: String): MoeResult<Unit>

    // ==========================================
    // 工具方法
    // ==========================================
    
    suspend fun detectSource(fileName: String): ImportSource?
    
    suspend fun calculateFileHash(inputStream: InputStream): MoeResult<String>
    
    suspend fun checkFileExists(fileHash: String): MoeResult<Boolean>
}
