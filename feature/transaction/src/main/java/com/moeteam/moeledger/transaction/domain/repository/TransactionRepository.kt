package com.moeteam.moeledger.transaction.domain.repository

import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.transaction.domain.model.Transaction
import com.moeteam.moeledger.transaction.domain.model.TransactionTemplate
import com.moeteam.moeledger.transaction.domain.model.Category
import com.moeteam.moeledger.transaction.domain.model.Tag
import com.moeteam.moeledger.transaction.domain.model.Account
import com.moeteam.moeledger.transaction.domain.model.Attachment
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.time.LocalDate

// ==========================================
// Repository Interface
// ==========================================

interface TransactionRepository {

    // ==========================================
    // 交易记录
    // ==========================================

    /**
     * 获取交易记录
     */
    suspend fun getTransactionById(id: String): MoeResult<Transaction>

    /**
     * 观察交易记录
     */
    fun observeTransactionById(id: String): Flow<Transaction?>

    /**
     * 获取交易列表 (Flow)
     */
    fun getTransactionsFlow(
        type: String? = null,
        categoryId: String? = null,
        accountId: String? = null,
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        query: String? = null
    ): Flow<List<Transaction>>

    /**
     * 获取交易列表 (分页)
     */
    fun getTransactionsPaging(
        type: String? = null,
        categoryId: String? = null,
        accountId: String? = null,
        startDate: LocalDate? = null,
        endDate: LocalDate? = null
    ): Flow<androidx.paging.PagingData<Transaction>>

    /**
     * 获取最近交易
     */
    fun getRecentTransactions(limit: Int = 10): Flow<List<Transaction>>

    /**
     * 搜索交易
     */
    fun searchTransactions(query: String): Flow<List<Transaction>>

    // ==========================================
    // 创建/更新/删除
    // ==========================================

    /**
     * 创建交易
     */
    suspend fun createTransaction(transaction: Transaction): MoeResult<String>

    /**
     * 更新交易
     */
    suspend fun updateTransaction(transaction: Transaction): MoeResult<Unit>

    /**
     * 删除交易
     */
    suspend fun deleteTransaction(id: String): MoeResult<Unit>

    /**
     * 批量删除
     */
    suspend fun deleteTransactions(ids: List<String>): MoeResult<Unit>

    // ==========================================
    // 附件
    // ==========================================

    /**
     * 添加附件
     */
    suspend fun addAttachment(
        transactionId: String, 
        attachment: Attachment
    ): MoeResult<Unit>

    /**
     * 删除附件
     */
    suspend fun deleteAttachment(attachmentId: String): MoeResult<Unit>

    /**
     * 获取交易附件
     */
    suspend fun getAttachments(transactionId: String): MoeResult<List<Attachment>>

    // ==========================================
    // 标签
    // ==========================================

    /**
     * 获取所有标签
     */
    fun getAllTags(): Flow<List<Tag>>

    /**
     * 创建标签
     */
    suspend fun createTag(tag: Tag): MoeResult<String>

    /**
     * 更新交易标签
     */
    suspend fun updateTransactionTags(
        transactionId: String, 
        tagIds: List<String>
    ): MoeResult<Unit>

    // ==========================================
    // 分类
    // ==========================================

    /**
     * 获取分类列表
     */
    fun getCategories(type: String): Flow<List<Category>>

    /**
     * 获取子分类
     */
    fun getSubCategories(parentId: String): Flow<List<Category>>

    // ==========================================
    // 账户
    // ==========================================

    /**
     * 获取所有账户
     */
    fun getAllAccounts(): Flow<List<Account>>

    /**
     * 获取账户余额
     */
    suspend fun getAccountBalance(accountId: String): MoeResult<BigDecimal>

    // ==========================================
    // 模板
    // ==========================================

    /**
     * 获取所有模板
     */
    fun getAllTemplates(): Flow<List<TransactionTemplate>>

    /**
     * 获取快捷模板
     */
    fun getQuickAccessTemplates(): Flow<List<TransactionTemplate>>

    /**
     * 创建模板
     */
    suspend fun createTemplate(template: TransactionTemplate): MoeResult<String>

    /**
     * 更新模板
     */
    suspend fun updateTemplate(template: TransactionTemplate): MoeResult<Unit>

    /**
     * 删除模板
     */
    suspend fun deleteTemplate(id: String): MoeResult<Unit>

    /**
     * 从模板创建交易
     */
    suspend fun createFromTemplate(
        templateId: String, 
        amount: BigDecimal? = null
    ): MoeResult<String>

    // ==========================================
    // 统计
    // ==========================================

    /**
     * 获取分类统计
     */
    suspend fun getCategorySummary(
        type: String,
        startDate: LocalDate,
        endDate: LocalDate
    ): MoeResult<Map<String, BigDecimal>>

    /**
     * 获取日统计
     */
    suspend fun getDailySummary(
        type: String,
        startDate: LocalDate,
        endDate: LocalDate
    ): MoeResult<Map<LocalDate, BigDecimal>>

    /**
     * 获取账户统计
     */
    suspend fun getAccountSummary(
        type: String,
        startDate: LocalDate,
        endDate: LocalDate
    ): MoeResult<Map<String, BigDecimal>>
}
