package com.moeteam.moeledger.ai.domain.repository

import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.ai.domain.model.*
import kotlinx.coroutines.flow.Flow

// ==========================================
// AI Provider 接口
// ==========================================

interface AiProvider {
    
    suspend fun chat(
        messages: List<ChatMessage>,
        config: AiConfig? = null
    ): MoeResult<AiResponse>
    
    suspend fun isAvailable(): Boolean
}

data class ChatMessage(
    val role: String,
    val content: String
)

// ==========================================
// AI Repository 接口
// ==========================================

interface AiRepository {

    // ==========================================
    // 分析操作
    // ==========================================
    
    suspend fun analyze(
        type: AnalysisType,
        params: Map<String, String>,
        provider: AiProvider? = null
    ): MoeResult<AiAnalysis>
    
    suspend fun chat(
        message: String,
        context: String? = null,
        provider: AiProvider? = null
    ): MoeResult<String>

    // ==========================================
    // 记录管理
    // ==========================================
    
    suspend fun getAnalysisHistory(): Flow<List<AiAnalysis>>
    
    suspend fun getAnalysisByType(type: AnalysisType): Flow<List<AiAnalysis>>
    
    suspend fun getFavoriteAnalyses(): Flow<List<AiAnalysis>>
    
    suspend fun getAnalysisById(id: String): MoeResult<AiAnalysis>
    
    suspend fun searchAnalyses(query: String): Flow<List<AiAnalysis>>
    
    suspend fun toggleFavorite(id: String): MoeResult<Unit>
    
    suspend fun deleteAnalysis(id: String): MoeResult<Unit>

    // ==========================================
    // 配置管理
    // ==========================================
    
    suspend fun getAiConfig(provider: AiProvider): AiConfig?
    
    suspend fun saveAiConfig(config: AiConfig): MoeResult<Unit>
    
    suspend fun getEnabledProviders(): Flow<List<AiConfig>>
    
    suspend fun testConnection(provider: AiProvider): MoeResult<Boolean>

    // ==========================================
    // Provider 管理
    // ==========================================
    
    suspend fun getAvailableProviders(): List<AiProvider>
    
    suspend fun setDefaultProvider(provider: AiProvider): MoeResult<Unit>
    
    suspend fun getDefaultProvider(): AiProvider?

    // ==========================================
    // 使用统计
    // ==========================================
    
    suspend fun getUsageStats(provider: AiProvider): Flow<List<Any>>
    
    suspend fun getTotalTokensUsed(): Int
    
    suspend fun getTotalCost(): BigDecimal

    // ==========================================
    // 数据准备
    // ==========================================
    
    suspend fun prepareTransactionsData(
        startDate: String,
        endDate: String
    ): MoeResult<String>
    
    suspend fun prepareIncomeData(
        startDate: String,
        endDate: String
    ): MoeResult<String>
    
    suspend fun prepareBudgetData(): MoeResult<String>
    
    suspend fun prepareDebtData(): MoeResult<String>
    
    suspend fun prepareAssetData(): MoeResult<String>
}
