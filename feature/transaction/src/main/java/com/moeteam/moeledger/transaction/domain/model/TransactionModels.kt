package com.moeteam.moeledger.transaction.domain.model

import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

// ==========================================
// 交易类型
// ==========================================

enum class TransactionType {
    INCOME,      // 收入
    EXPENSE,     // 支出
    TRANSFER     // 转账
}

// ==========================================
// 交易记录
// ==========================================

data class Transaction(
    val id: String = "",
    val type: TransactionType,
    val amount: BigDecimal,
    val categoryId: String? = null,
    val categoryName: String? = null,
    val categoryIcon: String? = null,
    val subCategoryId: String? = null,
    val accountId: String,
    val accountName: String? = null,
    val toAccountId: String? = null,        // 转账目标账户
    val toAccountName: String? = null,
    val counterparty: String? = null,        // 交易对方
    val date: LocalDate,
    val time: LocalTime = LocalTime.now(),
    val note: String = "",
    val tags: List<Tag> = emptyList(),
    val attachments: List<Attachment> = emptyList(),
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationName: String? = null,
    val currency: Currency = Currency.CNY,
    val exchangeRate: BigDecimal = BigDecimal.ONE,
    val isRecurring: Boolean = false,
    val recurringRule: RecurringRule? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)

// ==========================================
// 标签
// ==========================================

data class Tag(
    val id: String,
    val name: String,
    val color: String,
    val icon: String? = null
)

// ==========================================
// 附件
// ==========================================

data class Attachment(
    val id: String,
    val uri: String,
    val type: AttachmentType,
    val fileName: String,
    val fileSize: Long = 0,
    val mimeType: String? = null,
    val thumbnailUri: String? = null
)

enum class AttachmentType {
    IMAGE, PDF, INVOICE, RECEIPT, OTHER
}

// ==========================================
// 货币
// ==========================================

data class Currency(
    val code: String,
    val symbol: String,
    val name: String
) {
    companion object {
        val CNY = Currency("CNY", "¥", "人民币")
        val USD = Currency("USD", "$", "美元")
        val EUR = Currency("EUR", "€", "欧元")
        val GBP = Currency("GBP", "£", "英镑")
        val JPY = Currency("JPY", "¥", "日元")
        val KRW = Currency("KRW", "₩", "韩元")
        val HKD = Currency("HKD", "HK$", "港币")
        val TWD = Currency("TWD", "NT$", "新台币")
        
        fun getAll(): List<Currency> = listOf(CNY, USD, EUR, GBP, JPY, KRW, HKD, TWD)
        
        fun fromCode(code: String): Currency = 
            getAll().find { it.code == code } ?: CNY
    }
}

// ==========================================
// 周期性规则
// ==========================================

data class RecurringRule(
    val frequency: RecurringFrequency,
    val interval: Int = 1,
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
    val dayOfMonth: Int? = null,
    val dayOfWeek: Int? = null,
    val monthOfYear: Int? = null
)

enum class RecurringFrequency {
    DAILY,      // 每天
    WEEKLY,     // 每周
    MONTHLY,    // 每月
    YEARLY      // 每年
}

// ==========================================
// 交易模板
// ==========================================

data class TransactionTemplate(
    val id: String = "",
    val name: String,
    val type: TransactionType,
    val amount: BigDecimal? = null,
    val categoryId: String? = null,
    val categoryName: String? = null,
    val categoryIcon: String? = null,
    val accountId: String? = null,
    val accountName: String? = null,
    val note: String = "",
    val tags: List<Tag> = emptyList(),
    val isQuickAccess: Boolean = false,
    val sort: Int = 0,
    val createdAt: Instant = Instant.now()
)

// ==========================================
// 分类
// ==========================================

data class Category(
    val id: String,
    val name: String,
    val type: TransactionType,
    val icon: String,
    val color: String,
    val parentId: String? = null,
    val subCategories: List<Category> = emptyList(),
    val sortOrder: Int = 0,
    val isDefault: Boolean = false
)

// ==========================================
// 账户
// ==========================================

data class Account(
    val id: String,
    val name: String,
    val type: AccountType,
    val icon: String,
    val color: String,
    val balance: BigDecimal = BigDecimal.ZERO,
    val currency: Currency = Currency.CNY,
    val includeInTotal: Boolean = true
)

enum class AccountType {
    CASH,           // 现金
    BANK,           // 银行卡
    CREDIT_CARD,    // 信用卡
    ALIPAY,         // 支付宝
    WECHAT,         // 微信
    INVESTMENT,     // 投资账户
    OTHER           // 其他
}

// ==========================================
// 语音记账接口
// ==========================================

interface VoiceTransactionParser {
    /**
     * 解析语音输入为交易数据
     * @param voiceInput 语音识别的文本
     * @return 解析结果，可能包含金额、分类、备注等
     */
    suspend fun parse(voiceInput: String): VoiceParseResult
}

data class VoiceParseResult(
    val amount: BigDecimal? = null,
    val type: TransactionType? = null,
    val categoryName: String? = null,
    val note: String? = null,
    val confidence: Float = 0f,
    val rawText: String
)
