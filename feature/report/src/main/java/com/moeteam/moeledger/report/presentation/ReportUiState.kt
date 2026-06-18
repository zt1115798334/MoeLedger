package com.moeteam.moeledger.report.presentation

import com.moeteam.moeledger.report.domain.model.*

// ==========================================
// 主界面 UiState
// ==========================================

data class ReportMainUiState(
    val isLoading: Boolean = false,
    val recentReports: List<FinancialReport> = emptyList(),
    val error: String? = null
)

// ==========================================
// 生成报告 UiState
// ==========================================

data class GenerateReportUiState(
    val isLoading: Boolean = false,
    val progress: Float = 0f,
    val progressMessage: String? = null,
    val config: ReportConfig = ReportConfig(
        type = ReportType.MONTHLY,
        year = java.time.Year.now().value,
        month = java.time.YearMonth.now().monthValue
    ),
    val generatedReport: FinancialReport? = null,
    val error: String? = null
)

// ==========================================
// 报告预览 UiState
// ==========================================

data class ReportPreviewUiState(
    val isLoading: Boolean = false,
    val report: FinancialReport? = null,
    val error: String? = null
)

// ==========================================
// 报告历史 UiState
// ==========================================

data class ReportHistoryUiState(
    val isLoading: Boolean = false,
    val reports: List<FinancialReport> = emptyList(),
    val selectedType: ReportType? = null,
    val error: String? = null
)

// ==========================================
// 分享/打印 UiState
// ==========================================

data class SharePrintUiState(
    val isSharing: Boolean = false,
    val isPrinting: Boolean = false,
    val shareConfig: ShareConfig? = null,
    val error: String? = null
)

// ==========================================
// 事件
// ==========================================

sealed interface ReportEvent {
    // 导航
    data object NavigateBack : ReportEvent
    data object NavigateToGenerate : ReportEvent
    data class NavigateToPreview(val reportId: String) : ReportEvent
    data object NavigateToHistory : ReportEvent
    
    // 操作
    data class ShowToast(val message: String) : ReportEvent
    data class ShowError(val message: String) : ReportEvent
    
    // 分享/打印
    data class ShareFile(val filePath: String, val title: String) : ReportEvent
    data class PrintFile(val filePath: String) : ReportEvent
    
    // 进度
    data class UpdateProgress(val progress: Float, val message: String?) : ReportEvent
}
