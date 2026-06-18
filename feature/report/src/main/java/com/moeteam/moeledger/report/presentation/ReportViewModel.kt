package com.moeteam.moeledger.report.presentation

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.common.dispatcher.MoeDispatcher
import com.moeteam.moeledger.report.domain.model.*
import com.moeteam.moeledger.report.domain.usecase.*
import com.moeteam.moeledger.report.pdf.PdfGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

// ==========================================
// ViewModel
// ==========================================

@HiltViewModel
class ReportViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val generateReport: GenerateReportUseCase,
    private val getReportHistory: GetReportHistoryUseCase,
    private val getReport: GetReportUseCase,
    private val deleteReport: DeleteReportUseCase,
    private val shareReport: ShareReportUseCase,
    private val printReport: PrintReportUseCase,
    private val pdfGenerator: PdfGenerator,
    private val dispatchers: MoeDispatcher
) : ViewModel() {

    // ==========================================
    // 状态
    // ==========================================
    
    private val _mainUiState = MutableStateFlow(ReportMainUiState())
    val mainUiState: StateFlow<ReportMainUiState> = _mainUiState.asStateFlow()

    private val _generateUiState = MutableStateFlow(GenerateReportUiState())
    val generateUiState: StateFlow<GenerateReportUiState> = _generateUiState.asStateFlow()

    private val _previewUiState = MutableStateFlow(ReportPreviewUiState())
    val previewUiState: StateFlow<ReportPreviewUiState> = _previewUiState.asStateFlow()

    private val _historyUiState = MutableStateFlow(ReportHistoryUiState())
    val historyUiState: StateFlow<ReportHistoryUiState> = _historyUiState.asStateFlow()

    private val _sharePrintUiState = MutableStateFlow(SharePrintUiState())
    val sharePrintUiState: StateFlow<SharePrintUiState> = _sharePrintUiState.asStateFlow()

    // ==========================================
    // 事件
    // ==========================================
    
    private val _events = MutableSharedFlow<ReportEvent>()
    val events: SharedFlow<ReportEvent> = _events.asSharedFlow()

    // ==========================================
    // 初始化
    // ==========================================
    
    init {
        loadRecentReports()
    }

    private fun loadRecentReports() {
        viewModelScope.launch(dispatchers.io) {
            when (val result = getReportHistory()) {
                is MoeResult.Success -> {
                    _mainUiState.update { it.copy(recentReports = result.data.take(5)) }
                }
                is MoeResult.Error -> { /* 忽略 */ }
            }
        }
    }

    // ==========================================
    // 主界面操作
    // ==========================================
    
    fun onMainEvent(event: ReportMainEvent) {
        when (event) {
            is ReportMainEvent.GenerateReport -> _events.emit(ReportEvent.NavigateToGenerate)
            is ReportMainEvent.ViewHistory -> _events.emit(ReportEvent.NavigateToHistory)
            is ReportMainEvent.Refresh -> loadRecentReports()
        }
    }

    // ==========================================
    // 生成报告操作
    // ==========================================
    
    fun onGenerateEvent(event: GenerateReportEvent) {
        when (event) {
            is GenerateReportEvent.SetType -> {
                _generateUiState.update { state ->
                    state.copy(config = state.config.copy(type = event.type))
                }
            }
            is GenerateReportEvent.SetYear -> {
                _generateUiState.update { state ->
                    state.copy(config = state.config.copy(year = event.year))
                }
            }
            is GenerateReportEvent.SetMonth -> {
                _generateUiState.update { state ->
                    state.copy(config = state.config.copy(month = event.month))
                }
            }
            is GenerateReportEvent.SetQuarter -> {
                _generateUiState.update { state ->
                    state.copy(config = state.config.copy(quarter = event.quarter))
                }
            }
            is GenerateReportEvent.ToggleAiCommentary -> {
                _generateUiState.update { state ->
                    state.copy(config = state.config.copy(includeAiCommentary = !state.config.includeAiCommentary))
                }
            }
            is GenerateReportEvent.Generate -> generateReport()
        }
    }

    private fun generateReport() {
        val config = _generateUiState.value.config
        
        viewModelScope.launch(dispatchers.io) {
            _generateUiState.update { it.copy(isLoading = true, progress = 0f) }
            
            try {
                _generateUiState.update { it.copy(progress = 0.1f, progressMessage = "准备数据...") }
                
                val result = generateReport(config)
                
                _generateUiState.update { it.copy(progress = 0.8f, progressMessage = "生成PDF...") }
                
                when (result) {
                    is MoeResult.Success -> {
                        _generateUiState.update { state ->
                            state.copy(
                                isLoading = false,
                                progress = 1f,
                                progressMessage = "完成",
                                generatedReport = result.data
                            )
                        }
                        _events.emit(ReportEvent.ShowToast("报告生成成功"))
                        loadRecentReports()
                    }
                    is MoeResult.Error -> {
                        _generateUiState.update { state ->
                            state.copy(isLoading = false, error = result.message)
                        }
                        _events.emit(ReportEvent.ShowError(result.message))
                    }
                }
            } catch (e: Exception) {
                _generateUiState.update { state ->
                    state.copy(isLoading = false, error = e.message)
                }
                _events.emit(ReportEvent.ShowError(e.message ?: "生成报告失败"))
            }
        }
    }

    // ==========================================
    // 报告预览操作
    // ==========================================
    
    fun loadReport(reportId: String) {
        viewModelScope.launch(dispatchers.io) {
            _previewUiState.update { it.copy(isLoading = true) }
            
            when (val result = getReport(reportId)) {
                is MoeResult.Success -> {
                    _previewUiState.update { state ->
                        state.copy(isLoading = false, report = result.data)
                    }
                }
                is MoeResult.Error -> {
                    _previewUiState.update { state ->
                        state.copy(isLoading = false, error = result.message)
                    }
                    _events.emit(ReportEvent.ShowError(result.message))
                }
            }
        }
    }

    // ==========================================
    // 报告历史操作
    // ==========================================
    
    fun onHistoryEvent(event: ReportHistoryEvent) {
        when (event) {
            is ReportHistoryEvent.LoadHistory -> loadHistory()
            is ReportHistoryEvent.FilterByType -> filterHistory(event.type)
            is ReportHistoryEvent.DeleteReport -> deleteReportRecord(event.reportId)
            is ReportHistoryEvent.ViewReport -> _events.emit(ReportEvent.NavigateToPreview(event.reportId))
        }
    }

    private fun loadHistory() {
        viewModelScope.launch(dispatchers.io) {
            _historyUiState.update { it.copy(isLoading = true) }
            
            when (val result = getReportHistory()) {
                is MoeResult.Success -> {
                    _historyUiState.update { state ->
                        state.copy(isLoading = false, reports = result.data)
                    }
                }
                is MoeResult.Error -> {
                    _historyUiState.update { state ->
                        state.copy(isLoading = false, error = result.message)
                    }
                }
            }
        }
    }

    private fun filterHistory(type: ReportType?) {
        viewModelScope.launch(dispatchers.io) {
            _historyUiState.update { it.copy(isLoading = true, selectedType = type) }
            
            when (val result = getReportHistory(type)) {
                is MoeResult.Success -> {
                    _historyUiState.update { state ->
                        state.copy(isLoading = false, reports = result.data)
                    }
                }
                is MoeResult.Error -> {
                    _historyUiState.update { state ->
                        state.copy(isLoading = false, error = result.message)
                    }
                }
            }
        }
    }

    private fun deleteReportRecord(id: String) {
        viewModelScope.launch(dispatchers.io) {
            when (val result = deleteReport(id)) {
                is MoeResult.Success -> {
                    _events.emit(ReportEvent.ShowToast("删除成功"))
                    loadHistory()
                }
                is MoeResult.Error -> {
                    _events.emit(ReportEvent.ShowError(result.message))
                }
            }
        }
    }

    // ==========================================
    // 分享/打印操作
    // ==========================================
    
    fun shareReport(report: FinancialReport) {
        viewModelScope.launch(dispatchers.io) {
            _sharePrintUiState.update { it.copy(isSharing = true) }
            
            when (val result = shareReport(report)) {
                is MoeResult.Success -> {
                    _sharePrintUiState.update { it.copy(isSharing = false) }
                    _events.emit(ReportEvent.ShareFile(
                        filePath = result.data.filePath,
                        title = result.data.title
                    ))
                }
                is MoeResult.Error -> {
                    _sharePrintUiState.update { it.copy(isSharing = false) }
                    _events.emit(ReportEvent.ShowError(result.message))
                }
            }
        }
    }

    fun printReport(report: FinancialReport) {
        viewModelScope.launch(dispatchers.io) {
            _sharePrintUiState.update { it.copy(isPrinting = true) }
            
            when (val result = printReport(report)) {
                is MoeResult.Success -> {
                    _sharePrintUiState.update { it.copy(isPrinting = false) }
                    _events.emit(ReportEvent.PrintFile(result.data))
                }
                is MoeResult.Error -> {
                    _sharePrintUiState.update { it.copy(isPrinting = false) }
                    _events.emit(ReportEvent.ShowError(result.message))
                }
            }
        }
    }

    /**
     * 创建分享 Intent
     */
    fun createShareIntent(filePath: String, title: String): Intent {
        val file = File(filePath)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        
        return Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    /**
     * 创建打印 Intent
     */
    fun createPrintIntent(filePath: String): Intent {
        val file = File(filePath)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}

// ==========================================
// 事件定义
// ==========================================

sealed interface ReportMainEvent {
    data object GenerateReport : ReportMainEvent
    data object ViewHistory : ReportMainEvent
    data object Refresh : ReportMainEvent
}

sealed interface GenerateReportEvent {
    data class SetType(val type: ReportType) : GenerateReportEvent
    data class SetYear(val year: Int) : GenerateReportEvent
    data class SetMonth(val month: Int) : GenerateReportEvent
    data class SetQuarter(val quarter: Int) : GenerateReportEvent
    data object ToggleAiCommentary : GenerateReportEvent
    data object Generate : GenerateReportEvent
}

sealed interface ReportHistoryEvent {
    data object LoadHistory : ReportHistoryEvent
    data class FilterByType(val type: ReportType?) : ReportHistoryEvent
    data class DeleteReport(val reportId: String) : ReportHistoryEvent
    data class ViewReport(val reportId: String) : ReportHistoryEvent
}
