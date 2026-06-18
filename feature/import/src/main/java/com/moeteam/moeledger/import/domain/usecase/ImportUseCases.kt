package com.moeteam.moeledger.import.domain.usecase

import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.import.domain.model.*
import com.moeteam.moeledger.import.domain.repository.ImportRepository
import kotlinx.coroutines.flow.Flow
import java.io.InputStream
import javax.inject.Inject

// ==========================================
// 解析账单 UseCase
// ==========================================

class ParseBillUseCase @Inject constructor(
    private val repository: ImportRepository
) {
    suspend operator fun invoke(
        inputStream: InputStream,
        source: ImportSource,
        fileName: String
    ): MoeResult<ParseResult> {
        return repository.parseBill(inputStream, source, fileName)
    }
}

class ParseBillPreviewUseCase @Inject constructor(
    private val repository: ImportRepository
) {
    suspend operator fun invoke(
        inputStream: InputStream,
        source: ImportSource,
        maxRows: Int = 10
    ): MoeResult<ParseResult> {
        return repository.parseBillPreview(inputStream, source, maxRows)
    }
}

// ==========================================
// 分类匹配 UseCase
// ==========================================

class MatchCategoriesUseCase @Inject constructor(
    private val repository: ImportRepository
) {
    suspend operator fun invoke(
        transactions: List<ParsedTransaction>
    ): MoeResult<List<ParsedTransaction>> {
        return repository.batchMatchCategories(transactions)
    }
}

// ==========================================
// 重复检测 UseCase
// ==========================================

class CheckDuplicatesUseCase @Inject constructor(
    private val repository: ImportRepository
) {
    suspend operator fun invoke(
        transactions: List<ParsedTransaction>
    ): MoeResult<List<ParsedTransaction>> {
        return repository.checkDuplicates(transactions)
    }
}

// ==========================================
// 导入交易 UseCase
// ==========================================

class ImportTransactionsUseCase @Inject constructor(
    private val repository: ImportRepository
) {
    suspend operator fun invoke(
        importId: String,
        transactions: List<ParsedTransaction>,
        config: ImportConfig
    ): MoeResult<ImportStatistics> {
        // 过滤掉重复和错误的交易
        val validTransactions = transactions.filter {
            !it.isDuplicate && !it.hasError
        }
        
        return repository.importTransactions(importId, validTransactions, config)
    }
}

// ==========================================
// 获取导入历史 UseCase
// ==========================================

class GetImportHistoryUseCase @Inject constructor(
    private val repository: ImportRepository
) {
    operator fun invoke(): Flow<List<ImportRecord>> {
        return repository.getImportHistory()
    }
}

class GetImportByIdUseCase @Inject constructor(
    private val repository: ImportRepository
) {
    suspend operator fun invoke(id: String): MoeResult<ImportRecord> {
        return repository.getImportById(id)
    }
}

class GetImportTransactionsUseCase @Inject constructor(
    private val repository: ImportRepository
) {
    operator fun invoke(importId: String): Flow<List<ParsedTransaction>> {
        return repository.getImportTransactions(importId)
    }
}

// ==========================================
// 删除导入 UseCase
// ==========================================

class DeleteImportUseCase @Inject constructor(
    private val repository: ImportRepository
) {
    suspend operator fun invoke(id: String): MoeResult<Unit> {
        return repository.deleteImport(id)
    }
}

// ==========================================
// 获取统计 UseCase
// ==========================================

class GetImportStatisticsUseCase @Inject constructor(
    private val repository: ImportRepository
) {
    suspend operator fun invoke(): MoeResult<ImportStatistics> {
        return repository.getImportStatistics()
    }
}

class GetSourceStatisticsUseCase @Inject constructor(
    private val repository: ImportRepository
) {
    suspend operator fun invoke(source: ImportSource): MoeResult<ImportStatistics> {
        return repository.getSourceStatistics(source)
    }
}

// ==========================================
// 分类映射规则 UseCase
// ==========================================

class GetCategoryMappingRulesUseCase @Inject constructor(
    private val repository: ImportRepository
) {
    operator fun invoke(source: ImportSource): Flow<List<CategoryMappingRule>> {
        return repository.getCategoryMappingRules(source)
    }
}

class AddCategoryMappingRuleUseCase @Inject constructor(
    private val repository: ImportRepository
) {
    suspend operator fun invoke(rule: CategoryMappingRule): MoeResult<String> {
        return repository.addCategoryMappingRule(rule)
    }
}

class UpdateCategoryMappingRuleUseCase @Inject constructor(
    private val repository: ImportRepository
) {
    suspend operator fun invoke(rule: CategoryMappingRule): MoeResult<Unit> {
        return repository.updateCategoryMappingRule(rule)
    }
}

class DeleteCategoryMappingRuleUseCase @Inject constructor(
    private val repository: ImportRepository
) {
    suspend operator fun invoke(id: String): MoeResult<Unit> {
        return repository.deleteCategoryMappingRule(id)
    }
}

// ==========================================
// 工具方法 UseCase
// ==========================================

class DetectSourceUseCase @Inject constructor(
    private val repository: ImportRepository
) {
    suspend operator fun invoke(fileName: String): ImportSource? {
        return repository.detectSource(fileName)
    }
}

class CalculateFileHashUseCase @Inject constructor(
    private val repository: ImportRepository
) {
    suspend operator fun invoke(inputStream: InputStream): MoeResult<String> {
        return repository.calculateFileHash(inputStream)
    }
}

class CheckFileExistsUseCase @Inject constructor(
    private val repository: ImportRepository
) {
    suspend operator fun invoke(fileHash: String): MoeResult<Boolean> {
        return repository.checkFileExists(fileHash)
    }
}

// ==========================================
// 完整导入流程 UseCase
// ==========================================

class FullImportUseCase @Inject constructor(
    private val parseBill: ParseBillUseCase,
    private val matchCategories: MatchCategoriesUseCase,
    private val checkDuplicates: CheckDuplicatesUseCase,
    private val importTransactions: ImportTransactionsUseCase,
    private val checkFileExists: CheckFileExistsUseCase,
    private val calculateFileHash: CalculateFileHashUseCase,
    private val repository: ImportRepository
) {
    suspend operator fun invoke(
        inputStream: InputStream,
        source: ImportSource,
        fileName: String,
        config: ImportConfig,
        onProgress: (ImportProgress) -> Unit = {}
    ): MoeResult<ImportStatistics> {
        // 1. 计算文件哈希
        onProgress(ImportProgress("计算文件哈希...", 0f))
        val hashResult = calculateFileHash(inputStream)
        if (hashResult is MoeResult.Error) {
            return MoeResult.Error("文件读取失败: ${hashResult.message}")
        }
        val fileHash = (hashResult as MoeResult.Success).data
        
        // 2. 检查文件是否已导入
        onProgress(ImportProgress("检查重复文件...", 0.1f))
        val existsResult = checkFileExists(fileHash)
        if (existsResult is MoeResult.Success && existsResult.data) {
            return MoeResult.Error("该文件已经导入过")
        }
        
        // 3. 解析账单
        onProgress(ImportProgress("解析账单文件...", 0.2f))
        val parseResult = parseBill(inputStream, source, fileName)
        if (parseResult is MoeResult.Error) {
            return MoeResult.Error("解析失败: ${parseResult.message}")
        }
        val parsed = (parseResult as MoeResult.Success).data
        
        if (parsed.transactions.isEmpty()) {
            return MoeResult.Error("未找到有效的交易记录")
        }
        
        // 4. 匹配分类
        onProgress(ImportProgress("匹配分类...", 0.5f))
        val matchedResult = matchCategories(parsed.transactions)
        if (matchedResult is MoeResult.Error) {
            return MoeResult.Error("分类匹配失败: ${matchedResult.message}")
        }
        val matched = (matchedResult as MoeResult.Success).data
        
        // 5. 检测重复
        onProgress(ImportProgress("检测重复记录...", 0.7f))
        val duplicateResult = checkDuplicates(matched)
        if (duplicateResult is MoeResult.Error) {
            return MoeResult.Error("重复检测失败: ${duplicateResult.message}")
        }
        val withDuplicates = (duplicateResult as MoeResult.Success).data
        
        // 6. 导入
        onProgress(ImportProgress("导入数据...", 0.9f))
        val importResult = importTransactions(
            importId = java.util.UUID.randomUUID().toString(),
            transactions = withDuplicates,
            config = config
        )
        
        if (importResult is MoeResult.Error) {
            return MoeResult.Error("导入失败: ${importResult.message}")
        }
        
        onProgress(ImportProgress("导入完成", 1f))
        return importResult
    }
}

data class ImportProgress(
    val message: String,
    val progress: Float
)
