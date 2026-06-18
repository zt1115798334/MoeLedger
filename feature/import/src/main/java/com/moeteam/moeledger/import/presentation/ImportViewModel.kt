package com.moeteam.moeledger.import.presentation

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.common.dispatcher.MoeDispatcher
import com.moeteam.moeledger.import.domain.model.*
import com.moeteam.moeledger.import.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.util.UUID
import javax.inject.Inject

// ==========================================
// ViewModel
// ==========================================

@HiltViewModel
class ImportViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val fullImport: FullImportUseCase,
    private val parseBill: ParseBillUseCase,
    private val parseBillPreview: ParseBillPreviewUseCase,
    private val matchCategories: MatchCategoriesUseCase,
    private val checkDuplicates: CheckDuplicatesUseCase,
    private val getImportHistory: GetImportHistoryUseCase,
    private val getImportById: GetImportByIdUseCase,
    private val getImportTransactions: GetImportTransactionsUseCase,
    private val deleteImport: DeleteImportUseCase,
    private val getImportStatistics: GetImportStatisticsUseCase,
    private val detectSource: DetectSourceUseCase,
    private val checkFileExists: CheckFileExistsUseCase,
    private val getCategoryMappingRules: GetCategoryMappingRulesUseCase,
    private val addCategoryMappingRule: AddCategoryMappingRuleUseCase,
    private val deleteCategoryMappingRule: DeleteCategoryMappingRuleUseCase,
    private val dispatchers: MoeDispatcher
) : ViewModel() {

    // ==========================================
    // 状态
    // ==========================================
    
    private val _mainUiState = MutableStateFlow(ImportMainUiState())
    val mainUiState: StateFlow<ImportMainUiState> = _mainUiState.asStateFlow()

    private val _fileSelectionUiState = MutableStateFlow(FileSelectionUiState())
    val fileSelectionUiState: StateFlow<FileSelectionUiState> = _fileSelectionUiState.asStateFlow()

    private val _previewUiState = MutableStateFlow(PreviewUiState())
    val previewUiState: StateFlow<PreviewUiState> = _previewUiState.asStateFlow()

    private val _configUiState = MutableStateFlow(ImportConfigUiState())
    val configUiState: StateFlow<ImportConfigUiState> = _configUiState.asStateFlow()

    private val _resultUiState = MutableStateFlow(ImportResultUiState())
    val resultUiState: StateFlow<ImportResultUiState> = _resultUiState.asStateFlow()

    private val _historyUiState = MutableStateFlow(ImportHistoryUiState())
    val historyUiState: StateFlow<ImportHistoryUiState> = _historyUiState.asStateFlow()

    private val _categoryMappingUiState = MutableStateFlow(CategoryMappingUiState())
    val categoryMappingUiState: StateFlow<CategoryMappingUiState> = _categoryMappingUiState.asStateFlow()

    // ==========================================
    // 事件
    // ==========================================
    
    private val _events = MutableSharedFlow<ImportEvent>()
    val events: SharedFlow<ImportEvent> = _events.asSharedFlow()

    // ==========================================
    // 当前解析结果
    // ==========================================
    
    private var currentParseResult: ParseResult? = null
    private var currentFileUri: Uri? = null

    // ==========================================
    // 初始化
    // ==========================================
    
    init {
        loadImportHistory()
        loadStatistics()
    }

    // ==========================================
    // 主界面操作
    // ==========================================
    
    private fun loadImportHistory() {
        viewModelScope.launch(dispatchers.io) {
            _historyUiState.update { it.copy(isLoading = true) }
            
            getImportHistory().catch { e ->
                _historyUiState.update { it.copy(isLoading = false, error = e.message) }
            }.onEach { records ->
                _historyUiState.update { it.copy(isLoading = false, records = records) }
                _mainUiState.update { it.copy(recentImports = records.take(5)) }
            }.launchIn(viewModelScope)
        }
    }

    private fun loadStatistics() {
        viewModelScope.launch(dispatchers.io) {
            when (val result = getImportStatistics()) {
                is MoeResult.Success -> {
                    _mainUiState.update { it.copy(statistics = result.data) }
                }
                is MoeResult.Error -> { /* 忽略 */ }
            }
        }
    }

    fun onMainEvent(event: ImportMainEvent) {
        when (event) {
            is ImportMainEvent.SelectSource -> {
                _mainUiState.update { it.copy(selectedSource = event.source) }
                _events.emit(ImportEvent.NavigateToPreview)
            }
            is ImportMainEvent.ImportFromUri -> importFromUri(event.uri, event.fileName)
            is ImportMainEvent.ViewHistory -> _events.emit(ImportEvent.NavigateToHistory)
            is ImportMainEvent.ViewCategoryMapping -> _events.emit(ImportEvent.NavigateToCategoryMapping)
            is ImportMainEvent.Refresh -> {
                loadImportHistory()
                loadStatistics()
            }
        }
    }

    // ==========================================
    // 文件选择操作
    // ==========================================
    
    fun onFileSelectionEvent(event: FileSelectionEvent) {
        when (event) {
            is FileSelectionEvent.FileSelected -> {
                currentFileUri = Uri.parse(event.uri)
                detectFileSource(event.fileName)
            }
            is FileSelectionEvent.ConfirmSelection -> confirmFileSelection()
            is FileSelectionEvent.CancelSelection -> {
                _fileSelectionUiState.value = FileSelectionUiState()
                _events.emit(ImportEvent.FileSelectionCancelled)
            }
        }
    }

    private fun detectFileSource(fileName: String) {
        viewModelScope.launch(dispatchers.io) {
            _fileSelectionUiState.update { it.copy(isDetecting = true) }
            
            val source = detectSource(fileName)
            val mainSource = _mainUiState.value.selectedSource
            
            _fileSelectionUiState.update { state ->
                state.copy(
                    selectedFileName = fileName,
                    selectedFileUri = currentFileUri?.toString(),
                    detectedSource = source ?: mainSource,
                    isDetecting = false
                )
            }
        }
    }

    private fun confirmFileSelection() {
        val state = _fileSelectionUiState.value
        if (state.selectedFileName == null || state.detectedSource == null) {
            _fileSelectionUiState.update { it.copy(error = "请选择文件") }
            return
        }
        
        // 更新配置
        _configUiState.update { it.copy(source = state.detectedSource) }
        
        // 开始预览
        startPreview()
    }

    // ==========================================
    // 预览操作
    // ==========================================
    
    private fun startPreview() {
        val uri = currentFileUri ?: return
        val source = _configUiState.value.source
        
        viewModelScope.launch(dispatchers.io) {
            _previewUiState.update { it.copy(isLoading = true) }
            
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                if (inputStream == null) {
                    _previewUiState.update { it.copy(isLoading = false, error = "无法读取文件") }
                    return@launch
                }
                
                // 解析预览
                val parseResult = parseBillPreview(inputStream, source, 100)
                inputStream.close()
                
                when (parseResult) {
                    is MoeResult.Success -> {
                        val result = parseResult.data
                        currentParseResult = result
                        
                        // 匹配分类
                        val matched = matchCategories(result.transactions)
                        
                        // 检测重复
                        val withDuplicates = when (matched) {
                            is MoeResult.Success -> checkDuplicates(matched.data)
                            else -> matched
                        }
                        
                        val finalTransactions = when (withDuplicates) {
                            is MoeResult.Success -> withDuplicates.data
                            else -> result.transactions
                        }
                        
                        _previewUiState.update { state ->
                            state.copy(
                                isLoading = false,
                                transactions = finalTransactions,
                                totalCount = result.totalCount,
                                duplicateCount = finalTransactions.count { it.isDuplicate },
                                errorCount = result.errors.size,
                                dateRangeStart = result.dateRangeStart,
                                dateRangeEnd = result.dateRangeEnd,
                                errors = result.errors
                            )
                        }
                    }
                    is MoeResult.Error -> {
                        _previewUiState.update { 
                            it.copy(isLoading = false, error = parseResult.message) 
                        }
                    }
                }
            } catch (e: Exception) {
                _previewUiState.update { 
                    it.copy(isLoading = false, error = "文件读取失败: ${e.message}") 
                }
            }
        }
    }

    // ==========================================
    // 配置操作
    // ==========================================
    
    fun onConfigEvent(event: ImportConfigEvent) {
        when (event) {
            is ImportConfigEvent.SetDefaultAccount -> {
                _configUiState.update { state ->
                    state.copy(
                        defaultAccountId = event.accountId,
                        defaultAccountName = event.accountName,
                        showAccountPicker = false
                    )
                }
            }
            is ImportConfigEvent.ShowAccountPicker -> {
                _configUiState.update { it.copy(showAccountPicker = true) }
            }
            is ImportConfigEvent.HideAccountPicker -> {
                _configUiState.update { it.copy(showAccountPicker = false) }
            }
            is ImportConfigEvent.SetAutoCategory -> {
                _configUiState.update { it.copy(autoCategory = event.enabled) }
            }
            is ImportConfigEvent.SetSkipDuplicates -> {
                _configUiState.update { it.copy(skipDuplicates = event.enabled) }
            }
            is ImportConfigEvent.SetDateRange -> {
                _configUiState.update { state ->
                    when (event.target) {
                        DatePickerTarget.START -> state.copy(dateRangeStart = event.date)
                        DatePickerTarget.END -> state.copy(dateRangeEnd = event.date)
                    }.copy(showDatePicker = false)
                }
            }
            is ImportConfigEvent.ShowDatePicker -> {
                _configUiState.update { it.copy(showDatePicker = true, datePickerTarget = event.target) }
            }
            is ImportConfigEvent.HideDatePicker -> {
                _configUiState.update { it.copy(showDatePicker = false) }
            }
            is ImportConfigEvent.SetMinAmount -> {
                _configUiState.update { it.copy(minAmount = event.amount) }
            }
            is ImportConfigEvent.SetMaxAmount -> {
                _configUiState.update { it.copy(maxAmount = event.amount) }
            }
            is ImportConfigEvent.StartImport -> startImport()
        }
    }

    // ==========================================
    // 导入操作
    // ==========================================
    
    private fun startImport() {
        val uri = currentFileUri ?: return
        val config = buildImportConfig()
        val parseResult = currentParseResult ?: return
        
        viewModelScope.launch(dispatchers.io) {
            _resultUiState.update { it.copy(isImporting = true) }
            
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                if (inputStream == null) {
                    _resultUiState.update { it.copy(isImporting = false, error = "无法读取文件") }
                    return@launch
                }
                
                val result = fullImport(
                    inputStream = inputStream,
                    source = config.source,
                    fileName = _fileSelectionUiState.value.selectedFileName ?: "",
                    config = config,
                    onProgress = { progress ->
                        _resultUiState.update { it.copy(progress = progress) }
                    }
                )
                
                inputStream.close()
                
                when (result) {
                    is MoeResult.Success -> {
                        _resultUiState.update { state ->
                            state.copy(
                                isImporting = false,
                                statistics = result.data,
                                isCompleted = true
                            )
                        }
                        _events.emit(ImportEvent.ShowToast("导入成功"))
                        loadImportHistory()
                        loadStatistics()
                    }
                    is MoeResult.Error -> {
                        _resultUiState.update { 
                            it.copy(isImporting = false, error = result.message) 
                        }
                    }
                }
            } catch (e: Exception) {
                _resultUiState.update { 
                    it.copy(isImporting = false, error = "导入失败: ${e.message}") 
                }
            }
        }
    }

    private fun buildImportConfig(): ImportConfig {
        val state = _configUiState.value
        return ImportConfig(
            source = state.source,
            defaultAccountId = state.defaultAccountId ?: "",
            autoCategory = state.autoCategory,
            skipDuplicates = state.skipDuplicates,
            dateRangeStart = state.dateRangeStart,
            dateRangeEnd = state.dateRangeEnd,
            minAmount = state.minAmount.toBigDecimalOrNull(),
            maxAmount = state.maxAmount.toBigDecimalOrNull()
        )
    }

    // ==========================================
    // 历史操作
    // ==========================================
    
    fun onHistoryEvent(event: ImportHistoryEvent) {
        when (event) {
            is ImportHistoryEvent.Refresh -> loadImportHistory()
            is ImportHistoryEvent.ViewDetail -> _events.emit(ImportEvent.NavigateToDetail(event.importId))
            is ImportHistoryEvent.DeleteImport -> deleteImportRecord(event.importId)
        }
    }

    private fun deleteImportRecord(id: String) {
        viewModelScope.launch(dispatchers.io) {
            when (val result = deleteImport(id)) {
                is MoeResult.Success -> {
                    _events.emit(ImportEvent.ShowToast("删除成功"))
                    loadImportHistory()
                    loadStatistics()
                }
                is MoeResult.Error -> {
                    _events.emit(ImportEvent.ShowError(result.message))
                }
            }
        }
    }

    // ==========================================
    // 分类映射规则操作
    // ==========================================
    
    fun onCategoryMappingEvent(event: CategoryMappingEvent) {
        when (event) {
            is CategoryMappingEvent.LoadRules -> loadCategoryMappingRules(event.source)
            is CategoryMappingEvent.ShowAddDialog -> {
                _categoryMappingUiState.update { 
                    it.copy(showAddDialog = true, editingRule = null) 
                }
            }
            is CategoryMappingEvent.HideAddDialog -> {
                _categoryMappingUiState.update { 
                    it.copy(showAddDialog = false, editingRule = null) 
                }
            }
            is CategoryMappingEvent.SetKeyword -> {
                _categoryMappingUiState.update { it.copy(newKeyword = event.keyword) }
            }
            is CategoryMappingEvent.SelectCategory -> {
                _categoryMappingUiState.update { state ->
                    state.copy(
                        newCategoryId = event.categoryId,
                        newCategoryName = event.categoryName
                    )
                }
            }
            is CategoryMappingEvent.AddRule -> addCategoryMappingRule()
            is CategoryMappingEvent.EditRule -> {
                _categoryMappingUiState.update { state ->
                    state.copy(
                        showAddDialog = true,
                        editingRule = event.rule,
                        newKeyword = event.rule.keyword,
                        newCategoryId = event.rule.categoryId,
                        newCategoryName = event.rule.categoryName
                    )
                }
            }
            is CategoryMappingEvent.DeleteRule -> deleteCategoryMappingRuleRecord(event.ruleId)
        }
    }

    private fun loadCategoryMappingRules(source: ImportSource) {
        viewModelScope.launch(dispatchers.io) {
            _categoryMappingUiState.update { it.copy(isLoading = true) }
            
            getCategoryMappingRules(source).catch { e ->
                _categoryMappingUiState.update { it.copy(isLoading = false, error = e.message) }
            }.onEach { rules ->
                _categoryMappingUiState.update { it.copy(isLoading = false, rules = rules) }
            }.launchIn(viewModelScope)
        }
    }

    private fun addCategoryMappingRule() {
        val state = _categoryMappingUiState.value
        if (state.newKeyword.isBlank() || state.newCategoryId == null) {
            _categoryMappingUiState.update { it.copy(error = "请填写关键词和选择分类") }
            return
        }
        
        viewModelScope.launch(dispatchers.io) {
            val rule = CategoryMappingRule(
                id = state.editingRule?.id ?: UUID.randomUUID().toString(),
                source = _configUiState.value.source,
                keyword = state.newKeyword,
                categoryId = state.newCategoryId,
                categoryName = state.newCategoryName ?: ""
            )
            
            when (val result = addCategoryMappingRule(rule)) {
                is MoeResult.Success -> {
                    _categoryMappingUiState.update { 
                        it.copy(showAddDialog = false, editingRule = null) 
                    }
                    loadCategoryMappingRules(_configUiState.value.source)
                }
                is MoeResult.Error -> {
                    _categoryMappingUiState.update { it.copy(error = result.message) }
                }
            }
        }
    }

    private fun deleteCategoryMappingRuleRecord(id: String) {
        viewModelScope.launch(dispatchers.io) {
            when (val result = deleteCategoryMappingRule(id)) {
                is MoeResult.Success -> {
                    loadCategoryMappingRules(_configUiState.value.source)
                }
                is MoeResult.Error -> {
                    _events.emit(ImportEvent.ShowError(result.message))
                }
            }
        }
    }

    // ==========================================
    // 重置状态
    // ==========================================
    
    fun resetAll() {
        _mainUiState.value = ImportMainUiState()
        _fileSelectionUiState.value = FileSelectionUiState()
        _previewUiState.value = PreviewUiState()
        _configUiState.value = ImportConfigUiState()
        _resultUiState.value = ImportResultUiState()
        currentParseResult = null
        currentFileUri = null
    }
}

// ==========================================
// 事件定义
// ==========================================

sealed interface ImportMainEvent {
    data class SelectSource(val source: ImportSource) : ImportMainEvent
    data class ImportFromUri(val uri: String, val fileName: String) : ImportMainEvent
    data object ViewHistory : ImportMainEvent
    data object ViewCategoryMapping : ImportMainEvent
    data object Refresh : ImportMainEvent
}

sealed interface FileSelectionEvent {
    data class FileSelected(val uri: String, val fileName: String) : FileSelectionEvent
    data object ConfirmSelection : FileSelectionEvent
    data object CancelSelection : FileSelectionEvent
}

sealed interface ImportConfigEvent {
    data class SetDefaultAccount(val accountId: String, val accountName: String?) : ImportConfigEvent
    data object ShowAccountPicker : ImportConfigEvent
    data object HideAccountPicker : ImportConfigEvent
    data class SetAutoCategory(val enabled: Boolean) : ImportConfigEvent
    data class SetSkipDuplicates(val enabled: Boolean) : ImportConfigEvent
    data class SetDateRange(val date: java.time.LocalDate, val target: DatePickerTarget) : ImportConfigEvent
    data class ShowDatePicker(val target: DatePickerTarget) : ImportConfigEvent
    data object HideDatePicker : ImportConfigEvent
    data class SetMinAmount(val amount: String) : ImportConfigEvent
    data class SetMaxAmount(val amount: String) : ImportConfigEvent
    data object StartImport : ImportConfigEvent
}

sealed interface ImportHistoryEvent {
    data object Refresh : ImportHistoryEvent
    data class ViewDetail(val importId: String) : ImportHistoryEvent
    data class DeleteImport(val importId: String) : ImportHistoryEvent
}

sealed interface CategoryMappingEvent {
    data class LoadRules(val source: ImportSource) : CategoryMappingEvent
    data object ShowAddDialog : CategoryMappingEvent
    data object HideAddDialog : CategoryMappingEvent
    data class SetKeyword(val keyword: String) : CategoryMappingEvent
    data class SelectCategory(val categoryId: String, val categoryName: String?) : CategoryMappingEvent
    data object AddRule : CategoryMappingEvent
    data class EditRule(val rule: CategoryMappingRule) : CategoryMappingEvent
    data class DeleteRule(val ruleId: String) : CategoryMappingEvent
}
