package com.moeteam.moeledger.ai.presentation

import com.moeteam.moeledger.ai.domain.model.*

// ==========================================
// 主界面 UiState
// ==========================================

data class AiMainUiState(
    val isLoading: Boolean = false,
    val currentProvider: AiProvider? = null,
    val recentAnalyses: List<AiAnalysis> = emptyList(),
    val statistics: AiStatistics? = null,
    val error: String? = null
)

data class AiStatistics(
    val totalAnalyses: Int = 0,
    val totalTokensUsed: Int = 0,
    val favoriteCount: Int = 0
)

// ==========================================
// 分析选择 UiState
// ==========================================

data class AnalysisSelectionUiState(
    val selectedType: AnalysisType? = null,
    val startDate: String = "",
    val endDate: String = "",
    val isAnalyzing: Boolean = false,
    val progress: Float = 0f,
    val progressMessage: String? = null,
    val error: String? = null
)

// ==========================================
// 分析结果 UiState
// ==========================================

data class AnalysisResultUiState(
    val isLoading: Boolean = false,
    val analysis: AiAnalysis? = null,
    val error: String? = null
)

// ==========================================
// 对话 UiState
// ==========================================

data class ChatUiState(
    val messages: List<ChatMessageUi> = emptyList(),
    val isTyping: Boolean = false,
    val inputText: String = "",
    val error: String? = null
)

data class ChatMessageUi(
    val id: String,
    val role: String, // "user", "assistant"
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

// ==========================================
// 历史记录 UiState
// ==========================================

data class HistoryUiState(
    val isLoading: Boolean = false,
    val analyses: List<AiAnalysis> = emptyList(),
    val selectedType: AnalysisType? = null,
    val showOnlyFavorites: Boolean = false,
    val error: String? = null
)

// ==========================================
// 设置 UiState
// ==========================================

data class SettingsUiState(
    val selectedProvider: AiProvider = AiProvider.OPENAI,
    val configs: Map<AiProvider, AiConfig> = emptyMap(),
    val isTesting: Boolean = false,
    val testResult: Boolean? = null,
    val error: String? = null
)

// ==========================================
// 事件
// ==========================================

sealed interface AiEvent {
    // 导航
    data object NavigateBack : AiEvent
    data object NavigateToAnalysis : AiEvent
    data object NavigateToResult : AiEvent
    data object NavigateToChat : AiEvent
    data object NavigateToHistory : AiEvent
    data object NavigateToSettings : AiEvent
    
    // 操作
    data class ShowToast(val message: String) : AiEvent
    data class ShowError(val message: String) : AiEvent
    data class ShowConfirmDialog(
        val title: String,
        val message: String,
        val onConfirm: () -> Unit
    ) : AiEvent
    
    // 分析
    data class AnalysisComplete(val analysis: AiAnalysis) : AiEvent
    data class AnalysisFailed(val error: String) : AiEvent
    
    // 进度
    data class UpdateProgress(val progress: Float, val message: String?) : AiEvent
}
