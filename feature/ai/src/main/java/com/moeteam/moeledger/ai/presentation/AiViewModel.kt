package com.moeteam.moeledger.ai.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.common.dispatcher.MoeDispatcher
import com.moeteam.moeledger.ai.domain.model.*
import com.moeteam.moeledger.ai.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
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
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

// ==========================================
// ViewModel
// ==========================================

@HiltViewModel
class AiViewModel @Inject constructor(
    private val analyzeSpendingHabit: AnalyzeSpendingHabitUseCase,
    private val analyzeCategory: AnalyzeCategoryUseCase,
    private val detectAbnormal: DetectAbnormalUseCase,
    private val generateMonthlySummary: GenerateMonthlySummaryUseCase,
    private val generateYearlySummary: GenerateYearlySummaryUseCase,
    private val getBudgetSuggestion: GetBudgetSuggestionUseCase,
    private val analyzeDebtRisk: AnalyzeDebtRiskUseCase,
    private val getAssetHealthScore: GetAssetHealthScoreUseCase,
    private val chatWithAi: ChatWithAiUseCase,
    private val getAnalysisHistory: GetAnalysisHistoryUseCase,
    private val getAnalysisByType: GetAnalysisByTypeUseCase,
    private val getFavoriteAnalyses: GetFavoriteAnalysesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val deleteAnalysis: DeleteAnalysisUseCase,
    private val saveAiConfig: SaveAiConfigUseCase,
    private val getAiConfig: GetAiConfigUseCase,
    private val testAiConnection: TestAiConnectionUseCase,
    private val setDefaultProvider: SetDefaultProviderUseCase,
    private val getDefaultProvider: GetDefaultProviderUseCase,
    private val dispatchers: MoeDispatcher
) : ViewModel() {

    // ==========================================
    // 状态
    // ==========================================
    
    private val _mainUiState = MutableStateFlow(AiMainUiState())
    val mainUiState: StateFlow<AiMainUiState> = _mainUiState.asStateFlow()

    private val _selectionUiState = MutableStateFlow(AnalysisSelectionUiState())
    val selectionUiState: StateFlow<AnalysisSelectionUiState> = _selectionUiState.asStateFlow()

    private val _resultUiState = MutableStateFlow(AnalysisResultUiState())
    val resultUiState: StateFlow<AnalysisResultUiState> = _resultUiState.asStateFlow()

    private val _chatUiState = MutableStateFlow(ChatUiState())
    val chatUiState: StateFlow<ChatUiState> = _chatUiState.asStateFlow()

    private val _historyUiState = MutableStateFlow(HistoryUiState())
    val historyUiState: StateFlow<HistoryUiState> = _historyUiState.asStateFlow()

    private val _settingsUiState = MutableStateFlow(SettingsUiState())
    val settingsUiState: StateFlow<SettingsUiState> = _settingsUiState.asStateFlow()

    // ==========================================
    // 事件
    // ==========================================
    
    private val _events = MutableSharedFlow<AiEvent>()
    val events: SharedFlow<AiEvent> = _events.asSharedFlow()

    // ==========================================
    // 初始化
    // ==========================================
    
    init {
        loadDefaultProvider()
        loadRecentAnalyses()
        loadHistory()
    }

    private fun loadDefaultProvider() {
        viewModelScope.launch(dispatchers.io) {
            val provider = getDefaultProvider()
            _mainUiState.update { it.copy(currentProvider = provider) }
        }
    }

    private fun loadRecentAnalyses() {
        viewModelScope.launch(dispatchers.io) {
            getAnalysisHistory().catch { }.onEach { analyses ->
                _mainUiState.update { it.copy(recentAnalyses = analyses.take(5)) }
            }.launchIn(viewModelScope)
        }
    }

    private fun loadHistory() {
        viewModelScope.launch(dispatchers.io) {
            _historyUiState.update { it.copy(isLoading = true) }
            
            getAnalysisHistory().catch { e ->
                _historyUiState.update { it.copy(isLoading = false, error = e.message) }
            }.onEach { analyses ->
                _historyUiState.update { it.copy(isLoading = false, analyses = analyses) }
            }.launchIn(viewModelScope)
        }
    }

    // ==========================================
    // 主界面操作
    // ==========================================
    
    fun onMainEvent(event: AiMainEvent) {
        when (event) {
            is AiMainEvent.SelectAnalysisType -> {
                _selectionUiState.update { it.copy(selectedType = event.type) }
                _events.emit(AiEvent.NavigateToAnalysis)
            }
            is AiMainEvent.StartChat -> _events.emit(AiEvent.NavigateToChat)
            is AiMainEvent.ViewHistory -> _events.emit(AiEvent.NavigateToHistory)
            is AiMainEvent.ViewSettings -> _events.emit(AiEvent.NavigateToSettings)
            is AiMainEvent.Refresh -> {
                loadRecentAnalyses()
                loadHistory()
            }
        }
    }

    // ==========================================
    // 分析选择操作
    // ==========================================
    
    fun onSelectionEvent(event: AnalysisSelectionEvent) {
        when (event) {
            is AnalysisSelectionEvent.SetType -> {
                _selectionUiState.update { it.copy(selectedType = event.type) }
            }
            is AnalysisSelectionEvent.SetDateRange -> {
                _selectionUiState.update { 
                    it.copy(startDate = event.startDate, endDate = event.endDate) 
                }
            }
            is AnalysisSelectionEvent.StartAnalysis -> startAnalysis()
            is AnalysisSelectionEvent.Cancel -> {
                _selectionUiState.update { AnalysisSelectionUiState() }
                _events.emit(AiEvent.NavigateBack)
            }
        }
    }

    private fun startAnalysis() {
        val state = _selectionUiState.value
        val type = state.selectedType ?: return
        val provider = _mainUiState.value.currentProvider
        
        viewModelScope.launch(dispatchers.io) {
            _selectionUiState.update { it.copy(isAnalyzing = true, progress = 0f) }
            _resultUiState.update { it.copy(isLoading = true) }
            
            try {
                _selectionUiState.update { it.copy(progress = 0.1f, progressMessage = "准备数据...") }
                
                val result = when (type) {
                    AnalysisType.SPENDING_HABIT -> {
                        analyzeSpendingHabit(state.startDate, state.endDate, provider)
                    }
                    AnalysisType.CATEGORY_ANALYSIS -> {
                        analyzeCategory(state.startDate, state.endDate, provider)
                    }
                    AnalysisType.ABNORMAL_DETECTION -> {
                        detectAbnormal(state.startDate, state.endDate, provider)
                    }
                    AnalysisType.MONTHLY_SUMMARY -> {
                        val date = LocalDate.parse(state.startDate)
                        generateMonthlySummary(date.year, date.monthValue, provider)
                    }
                    AnalysisType.YEARLY_SUMMARY -> {
                        val date = LocalDate.parse(state.startDate)
                        generateYearlySummary(date.year, provider)
                    }
                    AnalysisType.BUDGET_SUGGESTION -> {
                        getBudgetSuggestion(provider)
                    }
                    AnalysisType.DEBT_RISK -> {
                        analyzeDebtRisk(provider)
                    }
                    AnalysisType.ASSET_HEALTH -> {
                        getAssetHealthScore(provider)
                    }
                    AnalysisType.GENERAL_ADVICE -> {
                        // TODO: 实现通用建议
                        MoeResult.Error("未实现")
                    }
                }
                
                _selectionUiState.update { it.copy(progress = 0.8f, progressMessage = "生成报告...") }
                
                when (result) {
                    is MoeResult.Success -> {
                        _selectionUiState.update { it.copy(progress = 1f, progressMessage = "完成") }
                        _resultUiState.update { it.copy(isLoading = false, analysis = result.data) }
                        _events.emit(AiEvent.AnalysisComplete(result.data))
                        loadRecentAnalyses()
                        loadHistory()
                    }
                    is MoeResult.Error -> {
                        _resultUiState.update { it.copy(isLoading = false, error = result.message) }
                        _events.emit(AiEvent.AnalysisFailed(result.message))
                    }
                }
            } catch (e: Exception) {
                _selectionUiState.update { it.copy(isAnalyzing = false) }
                _resultUiState.update { it.copy(isLoading = false, error = e.message) }
                _events.emit(AiEvent.AnalysisFailed(e.message ?: "分析失败"))
            }
            
            _selectionUiState.update { it.copy(isAnalyzing = false) }
        }
    }

    // ==========================================
    // 对话操作
    // ==========================================
    
    fun onChatEvent(event: ChatEvent) {
        when (event) {
            is ChatEvent.SendMessage -> sendMessage(event.message)
            is ChatEvent.UpdateInput -> {
                _chatUiState.update { it.copy(inputText = event.text) }
            }
            is ChatEvent.ClearChat -> {
                _chatUiState.update { ChatUiState() }
            }
        }
    }

    private fun sendMessage(message: String) {
        if (message.isBlank()) return
        
        val userMessage = ChatMessageUi(
            id = UUID.randomUUID().toString(),
            role = "user",
            content = message
        )
        
        _chatUiState.update { state ->
            state.copy(
                messages = state.messages + userMessage,
                inputText = "",
                isTyping = true
            )
        }
        
        viewModelScope.launch(dispatchers.io) {
            when (val result = chatWithAi(message)) {
                is MoeResult.Success -> {
                    val assistantMessage = ChatMessageUi(
                        id = UUID.randomUUID().toString(),
                        role = "assistant",
                        content = result.data
                    )
                    _chatUiState.update { state ->
                        state.copy(
                            messages = state.messages + assistantMessage,
                            isTyping = false
                        )
                    }
                }
                is MoeResult.Error -> {
                    _chatUiState.update { it.copy(isTyping = false, error = result.message) }
                    _events.emit(AiEvent.ShowError(result.message))
                }
            }
        }
    }

    // ==========================================
    // 历史记录操作
    // ==========================================
    
    fun onHistoryEvent(event: HistoryEvent) {
        when (event) {
            is HistoryEvent.FilterByType -> {
                _historyUiState.update { it.copy(selectedType = event.type) }
                loadFilteredHistory()
            }
            is HistoryEvent.ToggleFavorites -> {
                _historyUiState.update { it.copy(showOnlyFavorites = !it.showOnlyFavorites) }
                loadFilteredHistory()
            }
            is HistoryEvent.ToggleFavorite -> toggleFavoriteRecord(event.id)
            is HistoryEvent.DeleteAnalysis -> deleteAnalysisRecord(event.id)
            is HistoryEvent.Refresh -> loadHistory()
        }
    }

    private fun loadFilteredHistory() {
        val state = _historyUiState.value
        
        viewModelScope.launch(dispatchers.io) {
            val flow = when {
                state.showOnlyFavorites -> getFavoriteAnalyses()
                state.selectedType != null -> getAnalysisByType(state.selectedType)
                else -> getAnalysisHistory()
            }
            
            flow.catch { e ->
                _historyUiState.update { it.copy(error = e.message) }
            }.onEach { analyses ->
                _historyUiState.update { it.copy(analyses = analyses) }
            }.launchIn(viewModelScope)
        }
    }

    private fun toggleFavoriteRecord(id: String) {
        viewModelScope.launch(dispatchers.io) {
            when (val result = toggleFavorite(id)) {
                is MoeResult.Success -> loadHistory()
                is MoeResult.Error -> _events.emit(AiEvent.ShowError(result.message))
            }
        }
    }

    private fun deleteAnalysisRecord(id: String) {
        viewModelScope.launch(dispatchers.io) {
            when (val result = deleteAnalysis(id)) {
                is MoeResult.Success -> {
                    _events.emit(AiEvent.ShowToast("删除成功"))
                    loadHistory()
                }
                is MoeResult.Error -> _events.emit(AiEvent.ShowError(result.message))
            }
        }
    }

    // ==========================================
    // 设置操作
    // ==========================================
    
    fun onSettingsEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.SelectProvider -> selectProvider(event.provider)
            is SettingsEvent.UpdateApiKey -> updateApiKey(event.provider, event.apiKey)
            is SettingsEvent.UpdateModel -> updateModel(event.provider, event.model)
            is SettingsEvent.TestConnection -> testConnection(event.provider)
            is SettingsEvent.SaveConfig -> saveConfig(event.provider)
        }
    }

    private fun selectProvider(provider: AiProvider) {
        _settingsUiState.update { it.copy(selectedProvider = provider) }
        viewModelScope.launch(dispatchers.io) {
            val config = getAiConfig(provider)
            if (config != null) {
                _settingsUiState.update { state ->
                    state.copy(configs = state.configs + (provider to config))
                }
            }
        }
    }

    private fun updateApiKey(provider: AiProvider, apiKey: String) {
        _settingsUiState.update { state ->
            val currentConfig = state.configs[provider] ?: AiConfig(provider = provider, apiKey = "")
            state.copy(configs = state.configs + (provider to currentConfig.copy(apiKey = apiKey)))
        }
    }

    private fun updateModel(provider: AiProvider, model: String) {
        _settingsUiState.update { state ->
            val currentConfig = state.configs[provider] ?: AiConfig(provider = provider, apiKey = "")
            state.copy(configs = state.configs + (provider to currentConfig.copy(model = model)))
        }
    }

    private fun testConnection(provider: AiProvider) {
        viewModelScope.launch(dispatchers.io) {
            _settingsUiState.update { it.copy(isTesting = true) }
            
            when (val result = testAiConnection(provider)) {
                is MoeResult.Success -> {
                    _settingsUiState.update { it.copy(isTesting = false, testResult = result.data) }
                    _events.emit(AiEvent.ShowToast(
                        if (result.data) "连接成功" else "连接失败"
                    ))
                }
                is MoeResult.Error -> {
                    _settingsUiState.update { it.copy(isTesting = false, testResult = false) }
                    _events.emit(AiEvent.ShowError(result.message))
                }
            }
        }
    }

    private fun saveConfig(provider: AiProvider) {
        val config = _settingsUiState.value.configs[provider] ?: return
        
        viewModelScope.launch(dispatchers.io) {
            when (val result = saveAiConfig(config)) {
                is MoeResult.Success -> {
                    _events.emit(AiEvent.ShowToast("配置保存成功"))
                    setDefaultProvider(provider)
                    _mainUiState.update { it.copy(currentProvider = provider) }
                }
                is MoeResult.Error -> _events.emit(AiEvent.ShowError(result.message))
            }
        }
    }
}

// ==========================================
// 事件定义
// ==========================================

sealed interface AiMainEvent {
    data class SelectAnalysisType(val type: AnalysisType) : AiMainEvent
    data object StartChat : AiMainEvent
    data object ViewHistory : AiMainEvent
    data object ViewSettings : AiMainEvent
    data object Refresh : AiMainEvent
}

sealed interface AnalysisSelectionEvent {
    data class SetType(val type: AnalysisType) : AnalysisSelectionEvent
    data class SetDateRange(val startDate: String, val endDate: String) : AnalysisSelectionEvent
    data object StartAnalysis : AnalysisSelectionEvent
    data object Cancel : AnalysisSelectionEvent
}

sealed interface ChatEvent {
    data class SendMessage(val message: String) : ChatEvent
    data class UpdateInput(val text: String) : ChatEvent
    data object ClearChat : ChatEvent
}

sealed interface HistoryEvent {
    data class FilterByType(val type: AnalysisType?) : HistoryEvent
    data object ToggleFavorites : HistoryEvent
    data class ToggleFavorite(val id: String) : HistoryEvent
    data class DeleteAnalysis(val id: String) : HistoryEvent
    data object Refresh : HistoryEvent
}

sealed interface SettingsEvent {
    data class SelectProvider(val provider: AiProvider) : SettingsEvent
    data class UpdateApiKey(val provider: AiProvider, val apiKey: String) : SettingsEvent
    data class UpdateModel(val provider: AiProvider, val model: String) : SettingsEvent
    data class TestConnection(val provider: AiProvider) : SettingsEvent
    data class SaveConfig(val provider: AiProvider) : SettingsEvent
}
