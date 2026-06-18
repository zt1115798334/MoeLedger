package com.moeteam.moeledger.transaction.domain.usecase

import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.transaction.domain.model.Transaction
import com.moeteam.moeledger.transaction.domain.model.TransactionTemplate
import com.moeteam.moeledger.transaction.domain.model.Tag
import com.moeteam.moeledger.transaction.domain.model.Category
import com.moeteam.moeledger.transaction.domain.model.Account
import com.moeteam.moeledger.transaction.domain.model.Attachment
import com.moeteam.moeledger.transaction.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.time.LocalDate
import javax.inject.Inject

// ==========================================
// 获取交易 UseCase
// ==========================================

class GetTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(id: String): MoeResult<Transaction> {
        return repository.getTransactionById(id)
    }
    
    fun observe(id: String): Flow<Transaction?> {
        return repository.observeTransactionById(id)
    }
}

// ==========================================
// 获取交易列表 UseCase
// ==========================================

class GetTransactionsUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    operator fun invoke(
        params: Params = Params()
    ): Flow<List<Transaction>> {
        return repository.getTransactionsFlow(
            type = params.type,
            categoryId = params.categoryId,
            accountId = params.accountId,
            startDate = params.startDate,
            endDate = params.endDate,
            query = params.query
        )
    }
    
    data class Params(
        val type: String? = null,
        val categoryId: String? = null,
        val accountId: String? = null,
        val startDate: LocalDate? = null,
        val endDate: LocalDate? = null,
        val query: String? = null
    )
}

// ==========================================
// 创建交易 UseCase
// ==========================================

class CreateTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(
        params: Params
    ): MoeResult<String> {
        // 业务校验
        if (params.amount <= BigDecimal.ZERO) {
            return MoeResult.Error("金额必须大于0")
        }
        
        if (params.accountId.isBlank()) {
            return MoeResult.Error("请选择账户")
        }
        
        if (params.type != "TRANSFER" && params.categoryId.isNullOrBlank()) {
            return MoeResult.Error("请选择分类")
        }
        
        if (params.type == "TRANSFER" && params.toAccountId.isNullOrBlank()) {
            return MoeResult.Error("请选择目标账户")
        }
        
        val transaction = Transaction(
            id = "", // 由 Repository 生成
            type = com.moeteam.moeledger.transaction.domain.model.TransactionType.valueOf(params.type),
            amount = params.amount,
            categoryId = params.categoryId,
            accountId = params.accountId,
            toAccountId = params.toAccountId,
            counterparty = params.counterparty,
            date = params.date,
            time = params.time,
            note = params.note,
            tags = params.tags,
            attachments = params.attachments,
            latitude = params.latitude,
            longitude = params.longitude,
            locationName = params.locationName,
            currency = params.currency,
            exchangeRate = params.exchangeRate,
            isRecurring = params.isRecurring,
            recurringRule = params.recurringRule,
            templateId = params.templateId,
            voiceRawText = params.voiceRawText,
            isFromVoice = params.isFromVoice
        )
        
        return repository.createTransaction(transaction)
    }
    
    data class Params(
        val type: String,
        val amount: BigDecimal,
        val categoryId: String? = null,
        val accountId: String,
        val toAccountId: String? = null,
        val counterparty: String? = null,
        val date: LocalDate = LocalDate.now(),
        val time: java.time.LocalTime = java.time.LocalTime.now(),
        val note: String = "",
        val tags: List<Tag> = emptyList(),
        val attachments: List<Attachment> = emptyList(),
        val latitude: Double? = null,
        val longitude: Double? = null,
        val locationName: String? = null,
        val currency: com.moeteam.moeledger.transaction.domain.model.Currency = com.moeteam.moeledger.transaction.domain.model.Currency.CNY,
        val exchangeRate: BigDecimal = BigDecimal.ONE,
        val isRecurring: Boolean = false,
        val recurringRule: com.moeteam.moeledger.transaction.domain.model.RecurringRule? = null,
        val templateId: String? = null,
        val voiceRawText: String? = null,
        val isFromVoice: Boolean = false
    )
}

// ==========================================
// 更新交易 UseCase
// ==========================================

class UpdateTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(transaction: Transaction): MoeResult<Unit> {
        if (transaction.amount <= BigDecimal.ZERO) {
            return MoeResult.Error("金额必须大于0")
        }
        
        return repository.updateTransaction(transaction)
    }
}

// ==========================================
// 删除交易 UseCase
// ==========================================

class DeleteTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(id: String): MoeResult<Unit> {
        return repository.deleteTransaction(id)
    }
    
    suspend fun deleteBatch(ids: List<String>): MoeResult<Unit> {
        return repository.deleteTransactions(ids)
    }
}

// ==========================================
// 搜索交易 UseCase
// ==========================================

class SearchTransactionsUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    operator fun invoke(query: String): Flow<List<Transaction>> {
        return repository.searchTransactions(query)
    }
}

// ==========================================
// 获取最近交易 UseCase
// ==========================================

class GetRecentTransactionsUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    operator fun invoke(limit: Int = 10): Flow<List<Transaction>> {
        return repository.getRecentTransactions(limit)
    }
}

// ==========================================
// 获取分类 UseCase
// ==========================================

class GetCategoriesUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    operator fun invoke(type: String): Flow<List<Category>> {
        return repository.getCategories(type)
    }
    
    fun getSubCategories(parentId: String): Flow<List<Category>> {
        return repository.getSubCategories(parentId)
    }
}

// ==========================================
// 获取账户 UseCase
// ==========================================

class GetAccountsUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    operator fun invoke(): Flow<List<Account>> {
        return repository.getAllAccounts()
    }
    
    suspend fun getBalance(accountId: String): MoeResult<BigDecimal> {
        return repository.getAccountBalance(accountId)
    }
}

// ==========================================
// 获取标签 UseCase
// ==========================================

class GetTagsUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    operator fun invoke(): Flow<List<Tag>> {
        return repository.getAllTags()
    }
    
    suspend fun createTag(tag: Tag): MoeResult<String> {
        return repository.createTag(tag)
    }
}

// ==========================================
// 模板相关 UseCase
// ==========================================

class GetTemplatesUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    operator fun invoke(): Flow<List<TransactionTemplate>> {
        return repository.getAllTemplates()
    }
    
    fun getQuickAccess(): Flow<List<TransactionTemplate>> {
        return repository.getQuickAccessTemplates()
    }
}

class CreateTemplateUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(template: TransactionTemplate): MoeResult<String> {
        return repository.createTemplate(template)
    }
}

class CreateFromTemplateUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(
        templateId: String,
        amount: BigDecimal? = null
    ): MoeResult<String> {
        return repository.createFromTemplate(templateId, amount)
    }
}

class DeleteTemplateUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(id: String): MoeResult<Unit> {
        return repository.deleteTemplate(id)
    }
}

// ==========================================
// 附件相关 UseCase
// ==========================================

class AddAttachmentUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(
        transactionId: String,
        attachment: Attachment
    ): MoeResult<Unit> {
        return repository.addAttachment(transactionId, attachment)
    }
}

class DeleteAttachmentUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(attachmentId: String): MoeResult<Unit> {
        return repository.deleteAttachment(attachmentId)
    }
}

class GetAttachmentsUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(transactionId: String): MoeResult<List<Attachment>> {
        return repository.getAttachments(transactionId)
    }
}

// ==========================================
// 统计 UseCase
// ==========================================

class GetCategorySummaryUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(
        type: String,
        startDate: LocalDate,
        endDate: LocalDate
    ): MoeResult<Map<String, BigDecimal>> {
        return repository.getCategorySummary(type, startDate, endDate)
    }
}

class GetDailySummaryUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(
        type: String,
        startDate: LocalDate,
        endDate: LocalDate
    ): MoeResult<Map<LocalDate, BigDecimal>> {
        return repository.getDailySummary(type, startDate, endDate)
    }
}
