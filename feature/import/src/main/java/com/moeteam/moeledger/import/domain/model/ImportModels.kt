package com.moeteam.moeledger.import.domain.model

import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime

// ==========================================
// 导入来源
// ==========================================

enum class ImportSource {
    WECHAT_CSV,     // 微信 CSV
    WECHAT_EXCEL,   // 微信 Excel
    ALIPAY_CSV,     // 支付宝 CSV
    ALIPAY_EXCEL    // 支付宝 Excel
}

// ==========================================
// 导入状态
// ==========================================

enum class ImportStatus {
    PENDING,        // 待处理
    PARSING,        // 解析中
    PREVIEW,        // 预览中
    IMPORTING,      // 导入中
    COMPLETED,      // 已完成
    FAILED,         // 失败
    PARTIAL         // 部分成功
}

// ==========================================
// 交易类型 (导入用)
// ==========================================

enum class ImportTransactionType {
    INCOME,         // 收入
    EXPENSE,        // 支出
    TRANSFER,       // 转账
    REFUND,         // 退款
    OTHER           // 其他
}

// ==========================================
// 解析后的交易记录
// ==========================================

data class ParsedTransaction(
    val id: String = "",
    val source: ImportSource,
    val sourceId: String,                    // 原始交易ID
    val type: ImportTransactionType,
    val amount: BigDecimal,
    val counterparty: String?,               // 交易对方
    val commodity: String?,                  // 商品名称
    val category: String?,                   // 原始分类
    val note: String?,                       // 备注
    val transactionTime: LocalDateTime,
    val transactionDate: LocalDate,
    val paymentMethod: String?,              // 支付方式
    val transactionStatus: String?,          // 交易状态
    val merchantId: String?,                 // 商户号
    val merchantName: String?,               // 商户名称
    
    // 匹配结果
    val matchedCategoryId: String? = null,
    val matchedCategoryName: String? = null,
    val matchedAccountId: String? = null,
    
    // 状态
    val isDuplicate: Boolean = false,
    val duplicateOfId: String? = null,
    val hasError: Boolean = false,
    val errorMessage: String? = null,
    
    // 原始数据
    val rawData: Map<String, String> = emptyMap()
)

// ==========================================
// 导入记录
// ==========================================

data class ImportRecord(
    val id: String = "",
    val source: ImportSource,
    val fileName: String,
    val fileSize: Long,
    val fileHash: String,                    // 文件哈希，防止重复导入
    val status: ImportStatus,
    val totalRecords: Int = 0,
    val importedRecords: Int = 0,
    val skippedRecords: Int = 0,             // 重复跳过
    val failedRecords: Int = 0,
    val transactions: List<ParsedTransaction> = emptyList(),
    val errors: List<ImportError> = emptyList(),
    val dateRangeStart: LocalDate? = null,
    val dateRangeEnd: LocalDate? = null,
    val totalAmount: BigDecimal = BigDecimal.ZERO,
    val importedAt: Instant? = null,
    val createdAt: Instant = Instant.now()
)

// ==========================================
// 导入错误
// ==========================================

data class ImportError(
    val rowIndex: Int,
    val field: String?,
    val message: String,
    val rawData: Map<String, String> = emptyMap()
)

// ==========================================
// 导入统计
// ==========================================

data class ImportStatistics(
    val totalRecords: Int = 0,
    val importedRecords: Int = 0,
    val skippedRecords: Int = 0,
    val failedRecords: Int = 0,
    val totalIncome: BigDecimal = BigDecimal.ZERO,
    val totalExpense: BigDecimal = BigDecimal.ZERO,
    val totalTransfer: BigDecimal = BigDecimal.ZERO,
    val categoryBreakdown: Map<String, BigDecimal> = emptyMap(),
    val dailyBreakdown: Map<LocalDate, BigDecimal> = emptyMap(),
    val topCounterparties: List<CounterpartyStat> = emptyList()
)

data class CounterpartyStat(
    val name: String,
    val count: Int,
    val totalAmount: BigDecimal
)

// ==========================================
// 导入配置
// ==========================================

data class ImportConfig(
    val source: ImportSource,
    val defaultAccountId: String,
    val autoCategory: Boolean = true,
    val skipDuplicates: Boolean = true,
    val dateRangeStart: LocalDate? = null,
    val dateRangeEnd: LocalDate? = null,
    val minAmount: BigDecimal? = null,
    val maxAmount: BigDecimal? = null
)

// ==========================================
// 分类映射规则
// ==========================================

data class CategoryMappingRule(
    val id: String = "",
    val source: ImportSource,
    val keyword: String,                     // 关键词
    val categoryId: String,                  // 目标分类ID
    val categoryName: String,                // 目标分类名称
    val priority: Int = 0,                   // 优先级
    val isRegex: Boolean = false,            // 是否正则表达式
    val isEnabled: Boolean = true
)

// ==========================================
// 微信账单格式
// ==========================================

data class WechatTransaction(
    val transactionTime: String,
    val transactionType: String,
    val counterparty: String,
    val commodity: String,
    val paymentMethod: String,
    val transactionStatus: String,
    val amount: String,
    val transactionId: String,
    val merchantId: String?,
    val remark: String?
)

// ==========================================
// 支付宝账单格式
// ==========================================

data class AlipayTransaction(
    val transactionTime: String,
    val transactionType: String,
    val counterparty: String,
    val commodity: String,
    val amount: String,
    val transactionStatus: String,
    val transactionId: String,
    val merchantId: String?,
    val tradeNo: String?,
    val remark: String?
)
