package com.moeteam.moeledger.transaction.presentation

import com.moeteam.moeledger.transaction.domain.model.Transaction
import com.moeteam.moeledger.transaction.domain.model.TransactionTemplate
import com.moeteam.moeledger.transaction.domain.model.Category
import com.moeteam.moeledger.transaction.domain.model.Tag
import com.moeteam.moeledger.transaction.domain.model.Account
import com.moeteam.moeledger.transaction.domain.model.Currency
import com.moeteam.moeledger.transaction.domain.model.RecurringRule
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalTime

// ==========================================
// 交易列表 UiState
// ==========================================

sealed interface TransactionListUiState {
    data object Loading : TransactionListUiState
    data class Success(
        val transactions: List<Transaction>,
        val hasMore: Boolean = true
    ) : TransactionListUiState
    data class Error(val message: String?) : TransactionListUiState
}

// ==========================================
// 交易详情 UiState
// ==========================================

sealed interface TransactionDetailUiState {
    data object Loading : TransactionDetailUiState
    data class Success(
        val transaction: Transaction
    ) : TransactionDetailUiState
    data class Error(val message: String?) : TransactionDetailUiState
}

// ==========================================
// 添加/编辑交易 UiState
// ==========================================

data class AddTransactionUiState(
    // 交易类型
    val type: TransactionType = TransactionType.EXPENSE,
    
    // 金额
    val amount: String = "",
    val amountError: String? = null,
    
    // 分类
    val selectedCategoryId: String? = null,
    val selectedCategoryName: String? = null,
    val selectedCategoryIcon: String? = null,
    val categories: List<Category> = emptyList(),
    val showCategoryPicker: Boolean = false,
    
    // 账户
    val selectedAccountId: String? = null,
    val selectedAccountName: String? = null,
    val accounts: List<Account> = emptyList(),
    val showAccountPicker: Boolean = false,
    
    // 转账目标账户
    val toAccountId: String? = null,
    val toAccountName: String? = null,
    
    // 日期时间
    val date: LocalDate = LocalDate.now(),
    val time: LocalTime = LocalTime.now(),
    val showDatePicker: Boolean = false,
    val showTimePicker: Boolean = false,
    
    // 备注
    val note: String = "",
    val noteError: String? = null,
    
    // 标签
    val selectedTags: List<Tag> = emptyList(),
    val availableTags: List<Tag> = emptyList(),
    val showTagPicker: Boolean = false,
    val newTagName: String = "",
    
    // 附件
    val attachments: List<AttachmentUiModel> = emptyList(),
    val showImagePicker: Boolean = false,
    val showCamera: Boolean = false,
    
    // 位置
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationName: String? = null,
    val isLoadingLocation: Boolean = false,
    
    // 货币
    val currency: Currency = Currency.CNY,
    val exchangeRate: BigDecimal = BigDecimal.ONE,
    val showCurrencyPicker: Boolean = false,
    
    // 周期性
    val isRecurring: Boolean = false,
    val recurringRule: RecurringRule? = null,
    val showRecurringPicker: Boolean = false,
    
    // 对方
    val counterparty: String = "",
    
    // 模板
    val isFromTemplate: Boolean = false,
    val templateId: String? = null,
    val templateName: String? = null,
    
    // 语音
    val isFromVoice: Boolean = false,
    val voiceRawText: String? = null,
    
    // 状态
    val isSaving: Boolean = false,
    val isEditing: Boolean = false,
    val editingTransactionId: String? = null,
    
    // 错误
    val error: String? = null
)

// ==========================================
// 模板列表 UiState
// ==========================================

sealed interface TemplateListUiState {
    data object Loading : TemplateListUiState
    data class Success(
        val templates: List<TransactionTemplate>,
        val quickAccessTemplates: List<TransactionTemplate>
    ) : TemplateListUiState
    data class Error(val message: String?) : TemplateListUiState
}

// ==========================================
// 分类选择 UiState
// ==========================================

data class CategoryPickerUiState(
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

// ==========================================
// 账户选择 UiState
// ==========================================

data class AccountPickerUiState(
    val accounts: List<Account> = emptyList(),
    val selectedAccountId: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

// ==========================================
// 附件 UiModel
// ==========================================

data class AttachmentUiModel(
    val id: String,
    val uri: String,
    val type: String,
    val fileName: String,
    val thumbnailUri: String? = null,
    val isUploading: Boolean = false,
    val uploadProgress: Float = 0f
)

// ==========================================
// 交易类型枚举
// ==========================================

enum class TransactionType {
    INCOME, EXPENSE, TRANSFER
}

// ==========================================
// 记账模式
// ==========================================

enum class TransactionMode {
    QUICK,      // 快速记账
    TEMPLATE,   // 模板记账
    RECURRING,  // 周期记账
    VOICE,      // 语音记账
    FULL        // 完整记账
}
