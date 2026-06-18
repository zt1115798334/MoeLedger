package com.moeteam.moeledger.transaction.presentation

import com.moeteam.moeledger.transaction.domain.model.Tag
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalTime

// ==========================================
// 交易列表 Event
// ==========================================

sealed interface TransactionListEvent {
    data object Refresh : TransactionListEvent
    data object LoadMore : TransactionListEvent
    data class FilterByType(val type: String?) : TransactionListEvent
    data class FilterByCategory(val categoryId: String?) : TransactionListEvent
    data class FilterByAccount(val accountId: String?) : TransactionListEvent
    data class FilterByDateRange(val startDate: LocalDate?, val endDate: LocalDate?) : TransactionListEvent
    data class Search(val query: String) : TransactionListEvent
    data class NavigateToDetail(val id: String) : TransactionListEvent
    data object NavigateToAdd : TransactionListEvent
    data class NavigateToAddWithMode(val mode: TransactionMode) : TransactionListEvent
    data class DeleteTransaction(val id: String) : TransactionListEvent
    data class DeleteBatch(val ids: List<String>) : TransactionListEvent
    data object ToggleSelectionMode : TransactionListEvent
    data class ToggleSelection(val id: String) : TransactionListEvent
}

// ==========================================
// 添加/编辑交易 Event
// ==========================================

sealed interface AddTransactionEvent {
    // 类型
    data class SetType(val type: TransactionType) : AddTransactionEvent
    
    // 金额
    data class SetAmount(val amount: String) : AddTransactionEvent
    data class AppendDigit(val digit: String) : AddTransactionEvent
    data object DeleteDigit : AddTransactionEvent
    data object ClearAmount : AddTransactionEvent
    data object ConfirmAmount : AddTransactionEvent
    
    // 分类
    data class SelectCategory(val categoryId: String) : AddTransactionEvent
    data object ShowCategoryPicker : AddTransactionEvent
    data object HideCategoryPicker : AddTransactionEvent
    
    // 账户
    data class SelectAccount(val accountId: String) : AddTransactionEvent
    data object ShowAccountPicker : AddTransactionEvent
    data object HideAccountPicker : AddTransactionEvent
    
    // 转账目标账户
    data class SelectToAccount(val accountId: String) : AddTransactionEvent
    
    // 日期时间
    data class SetDate(val date: LocalDate) : AddTransactionEvent
    data class SetTime(val time: LocalTime) : AddTransactionEvent
    data object ShowDatePicker : AddTransactionEvent
    data object HideDatePicker : AddTransactionEvent
    data object ShowTimePicker : AddTransactionEvent
    data object HideTimePicker : AddTransactionEvent
    
    // 备注
    data class SetNote(val note: String) : AddTransactionEvent
    
    // 标签
    data class ToggleTag(val tag: Tag) : AddTransactionEvent
    data object ShowTagPicker : AddTransactionEvent
    data object HideTagPicker : AddTransactionEvent
    data class CreateTag(val name: String, val color: String) : AddTransactionEvent
    data class SetNewTagName(val name: String) : AddTransactionEvent
    
    // 附件
    data class AddAttachment(val uri: String, val type: String, val fileName: String) : AddTransactionEvent
    data class RemoveAttachment(val id: String) : AddTransactionEvent
    data object ShowImagePicker : AddTransactionEvent
    data object HideImagePicker : AddTransactionEvent
    data object ShowCamera : AddTransactionEvent
    data object HideCamera : AddTransactionEvent
    
    // 位置
    data object FetchLocation : AddTransactionEvent
    data class SetLocation(val lat: Double, val lng: Double, val name: String?) : AddTransactionEvent
    data object ClearLocation : AddTransactionEvent
    
    // 货币
    data class SetCurrency(val currencyCode: String) : AddTransactionEvent
    data class SetExchangeRate(val rate: BigDecimal) : AddTransactionEvent
    data object ShowCurrencyPicker : AddTransactionEvent
    data object HideCurrencyPicker : AddTransactionEvent
    
    // 周期性
    data class SetRecurring(val isRecurring: Boolean) : AddTransactionEvent
    data class SetRecurringRule(val rule: com.moeteam.moeledger.transaction.domain.model.RecurringRule) : AddTransactionEvent
    data object ShowRecurringPicker : AddTransactionEvent
    data object HideRecurringPicker : AddTransactionEvent
    
    // 对方
    data class SetCounterparty(val name: String) : AddTransactionEvent
    
    // 模板
    data class LoadFromTemplate(val templateId: String) : AddTransactionEvent
    data object ClearTemplate : AddTransactionEvent
    
    // 语音
    data class LoadFromVoice(val rawText: String, val parsedData: VoiceParseResult) : AddTransactionEvent
    
    // 操作
    data object Save : AddTransactionEvent
    data object SaveAsTemplate : AddTransactionEvent
    data object Cancel : AddTransactionEvent
    data object ClearError : AddTransactionEvent
}

// ==========================================
// 语音解析结果
// ==========================================

data class VoiceParseResult(
    val amount: BigDecimal? = null,
    val type: String? = null,
    val categoryName: String? = null,
    val note: String? = null,
    val confidence: Float = 0f,
    val rawText: String
)

// ==========================================
// 模板 Event
// ==========================================

sealed interface TemplateEvent {
    data object Refresh : TemplateEvent
    data class CreateTemplate(
        val name: String,
        val type: TransactionType,
        val amount: BigDecimal?,
        val categoryId: String?,
        val accountId: String?,
        val note: String,
        val tags: List<Tag>,
        val isQuickAccess: Boolean
    ) : TemplateEvent
    data class DeleteTemplate(val id: String) : TemplateEvent
    data class UseTemplate(val templateId: String, val amount: BigDecimal?) : TemplateEvent
    data class ToggleQuickAccess(val templateId: String) : TemplateEvent
}

// ==========================================
// 分类选择 Event
// ==========================================

sealed interface CategoryPickerEvent {
    data object Load : CategoryPickerEvent
    data class Search(val query: String) : CategoryPickerEvent
    data class Select(val categoryId: String) : CategoryPickerEvent
    data object Dismiss : CategoryPickerEvent
}

// ==========================================
// 账户选择 Event
// ==========================================

sealed interface AccountPickerEvent {
    data object Load : AccountPickerEvent
    data class Select(val accountId: String) : AccountPickerEvent
    data object Dismiss : AccountPickerEvent
}
