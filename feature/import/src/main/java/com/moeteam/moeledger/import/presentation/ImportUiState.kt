package com.moeteam.moeledger.import.presentation

import com.moeteam.moeledger.import.domain.model.*
import java.io.InputStream
import java.math.BigDecimal
import java.time.LocalDate

// ==========================================
// 导入主界面 UiState
// ==========================================

data class ImportMainUiState(
    val isProcessing: Boolean = false,
    val progress: ImportProgress? = null,
    val selectedSource: ImportSource? = null,
    val recentImports: List<ImportRecord> = emptyList(),
    val statistics: ImportStatistics? = null,
    val error: String? = null
)

// ==========================================
// 文件选择 UiState
// ==========================================

data class FileSelectionUiState(
    val selectedFileName: String? = null,
    val selectedFileUri: String? = null,
    val detectedSource: ImportSource? = null,
    val isDetecting: Boolean = false,
    val error: String? = null
)

// ==========================================
// 预览 UiState
// ==========================================

data class PreviewUiState(
    val isLoading: Boolean = false,
    val transactions: List<ParsedTransaction> = emptyList(),
    val totalCount: Int = 0,
    val duplicateCount: Int = 0,
    val errorCount: Int = 0,
    val dateRangeStart: LocalDate? = null,
    val dateRangeEnd: LocalDate? = null,
    val errors: List<ImportError> = emptyList(),
    val error: String? = null
)

// ==========================================
// 导入配置 UiState
// ==========================================

data class ImportConfigUiState(
    val source: ImportSource = ImportSource.WECHAT_CSV,
    val defaultAccountId: String? = null,
    val defaultAccountName: String? = null,
    val autoCategory: Boolean = true,
    val skipDuplicates: Boolean = true,
    val dateRangeStart: LocalDate? = null,
    val dateRangeEnd: LocalDate? = null,
    val minAmount: String = "",
    val maxAmount: String = "",
    val showAccountPicker: Boolean = false,
    val showDatePicker: Boolean = false,
    val datePickerTarget: DatePickerTarget = DatePickerTarget.START
)

enum class DatePickerTarget {
    START, END
}

// ==========================================
// 导入结果 UiState
// ==========================================

data class ImportResultUiState(
    val isImporting: Boolean = false,
    val progress: ImportProgress? = null,
    val statistics: ImportStatistics? = null,
    val isCompleted: Boolean = false,
    val error: String? = null
)

// ==========================================
// 导入历史 UiState
// ==========================================

data class ImportHistoryUiState(
    val isLoading: Boolean = false,
    val records: List<ImportRecord> = emptyList(),
    val error: String? = null
)

// ==========================================
// 分类映射规则 UiState
// ==========================================

data class CategoryMappingUiState(
    val isLoading: Boolean = false,
    val rules: List<CategoryMappingRule> = emptyList(),
    val showAddDialog: Boolean = false,
    val editingRule: CategoryMappingRule? = null,
    val newKeyword: String = "",
    val newCategoryId: String? = null,
    val newCategoryName: String? = null,
    val error: String? = null
)

// ==========================================
// 事件
// ==========================================

sealed interface ImportEvent {
    // 导航
    data object NavigateBack : ImportEvent
    data object NavigateToPreview : ImportEvent
    data object NavigateToConfig : ImportEvent
    data object NavigateToResult : ImportEvent
    data class NavigateToDetail(val importId: String) : ImportEvent
    data object NavigateToHistory : ImportEvent
    data object NavigateToCategoryMapping : ImportEvent
    
    // 文件操作
    data class FileSelected(val uri: String, val fileName: String) : ImportEvent
    data object FileSelectionCancelled : ImportEvent
    
    // 操作
    data class ShowToast(val message: String) : ImportEvent
    data class ShowError(val message: String) : ImportEvent
    data class ShowConfirmDialog(
        val title: String,
        val message: String,
        val onConfirm: () -> Unit
    ) : ImportEvent
    
    // 进度
    data class UpdateProgress(val progress: ImportProgress) : ImportEvent
}

// ==========================================
// 导入进度
// ==========================================

data class ImportProgress(
    val message: String,
    val progress: Float,
    val details: String? = null
)
