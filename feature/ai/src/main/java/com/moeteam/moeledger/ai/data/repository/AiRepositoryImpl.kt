package com.moeteam.moeledger.ai.data.repository

import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.common.dispatcher.MoeDispatcher
import com.moeteam.moeledger.ai.data.local.dao.AiAnalysisDao
import com.moeteam.moeledger.ai.data.local.dao.AiConfigDao
import com.moeteam.moeledger.ai.data.local.entity.AiAnalysisEntity
import com.moeteam.moeledger.ai.data.local.entity.AiConfigEntity
import com.moeteam.moeledger.ai.domain.model.*
import com.moeteam.moeledger.ai.domain.repository.*
import com.moeteam.moeledger.ai.prompt.PromptTemplates
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject

// ==========================================
// Repository Implementation
// ==========================================

class AiRepositoryImpl @Inject constructor(
    private val analysisDao: AiAnalysisDao,
    private val configDao: AiConfigDao,
    private val openAiApi: com.moeteam.moeledger.ai.data.remote.api.OpenAiApi,
    private val deepSeekApi: com.moeteam.moeledger.ai.data.remote.api.DeepSeekApi,
    private val claudeApi: com.moeteam.moeledger.ai.data.remote.api.ClaudeApi,
    private val geminiApi: com.moeteam.moeledger.ai.data.remote.api.GeminiApi,
    private val json: Json,
    private val dispatchers: MoeDispatcher
) : AiRepository {

    private val providers = mutableMapOf<AiProvider, com.moeteam.moeledger.ai.domain.repository.AiProvider>()
    private var defaultProvider: AiProvider = AiProvider.OPENAI

    init {
        // 初始化 Providers
        providers[AiProvider.OPENAI] = OpenAiProvider(openAiApi)
        providers[AiProvider.DEEPSEEK] = DeepSeekProvider(deepSeekApi)
        providers[AiProvider.CLAUDE] = ClaudeProvider(claudeApi)
        providers[AiProvider.GEMINI] = GeminiProvider(geminiApi)
    }

    // ==========================================
    // 分析操作
    // ==========================================
    
    override suspend fun analyze(
        type: AnalysisType,
        params: Map<String, String>,
        provider: AiProvider?
    ): MoeResult<AiAnalysis> =
        withContext(dispatchers.io) {
            try {
                val selectedProvider = provider ?: defaultProvider
                val aiProvider = providers[selectedProvider]
                    ?: return@withContext MoeResult.Error("AI Provider不可用")
                
                val config = getAiConfig(selectedProvider)
                val systemMessage = PromptTemplates.SYSTEM_PROMPT
                val userPrompt = PromptTemplates.getPrompt(type, params)
                
                val messages = listOf(
                    ChatMessage("system", systemMessage),
                    ChatMessage("user", userPrompt)
                )
                
                val response = aiProvider.chat(messages, config)
                
                when (response) {
                    is MoeResult.Success -> {
                        val aiResponse = response.data
                        val analysis = parseAnalysisResponse(type, selectedProvider, aiResponse)
                        
                        // 保存分析记录
                        analysisDao.insert(analysis.toEntity())
                        
                        MoeResult.Success(analysis)
                    }
                    is MoeResult.Error -> {
                        MoeResult.Error(response.message)
                    }
                }
            } catch (e: Exception) {
                MoeResult.Error("分析失败: ${e.message}")
            }
        }

    override suspend fun chat(
        message: String,
        context: String?,
        provider: AiProvider?
    ): MoeResult<String> =
        withContext(dispatchers.io) {
            try {
                val selectedProvider = provider ?: defaultProvider
                val aiProvider = providers[selectedProvider]
                    ?: return@withContext MoeResult.Error("AI Provider不可用")
                
                val config = getAiConfig(selectedProvider)
                
                val systemMessage = PromptTemplates.SYSTEM_PROMPT + 
                    if (context != null) "\n\n用户财务数据上下文：\n$context" else ""
                
                val messages = listOf(
                    ChatMessage("system", systemMessage),
                    ChatMessage("user", message)
                )
                
                val response = aiProvider.chat(messages, config)
                
                when (response) {
                    is MoeResult.Success -> MoeResult.Success(response.data.content)
                    is MoeResult.Error -> MoeResult.Error(response.message)
                }
            } catch (e: Exception) {
                MoeResult.Error("对话失败: ${e.message}")
            }
        }

    private fun parseAnalysisResponse(
        type: AnalysisType,
        provider: AiProvider,
        response: AiResponse
    ): AiAnalysis {
        // 尝试解析 JSON 响应
        val parsedData = try {
            json.decodeFromString<Map<String, Any>>(response.content)
        } catch (e: Exception) {
            mapOf("rawContent" to response.content)
        }
        
        return AiAnalysis(
            id = UUID.randomUUID().toString(),
            type = type,
            provider = provider,
            title = getAnalysisTitle(type),
            summary = extractSummary(response.content),
            insights = extractInsights(parsedData),
            recommendations = extractRecommendations(parsedData),
            score = extractScore(parsedData),
            confidence = 0.85f,
            model = response.model,
            tokensUsed = response.tokensUsed,
            rawData = response.content
        )
    }

    private fun getAnalysisTitle(type: AnalysisType): String {
        return when (type) {
            AnalysisType.SPENDING_HABIT -> "消费习惯分析"
            AnalysisType.CATEGORY_ANALYSIS -> "分类消费分析"
            AnalysisType.ABNORMAL_DETECTION -> "异常消费检测"
            AnalysisType.MONTHLY_SUMMARY -> "月度财务总结"
            AnalysisType.YEARLY_SUMMARY -> "年度财务总结"
            AnalysisType.BUDGET_SUGGESTION -> "预算优化建议"
            AnalysisType.DEBT_RISK -> "债务风险分析"
            AnalysisType.ASSET_HEALTH -> "资产健康评分"
            AnalysisType.GENERAL_ADVICE -> "财务建议"
        }
    }

    private fun extractSummary(content: String): String {
        // 提取前200字符作为摘要
        return if (content.length > 200) {
            content.take(200) + "..."
        } else {
            content
        }
    }

    private fun extractInsights(data: Map<String, Any>): List<Insight> {
        val insightsJson = data["insights"] as? List<*> ?: return emptyList()
        
        return insightsJson.mapNotNull { item ->
            val map = item as? Map<*, *> ?: return@mapNotNull null
            Insight(
                category = map["category"] as? String ?: "",
                title = map["title"] as? String ?: "",
                description = map["description"] as? String ?: "",
                impact = when (map["impact"] as? String) {
                    "HIGH" -> InsightImpact.HIGH
                    "LOW" -> InsightImpact.LOW
                    else -> InsightImpact.MEDIUM
                }
            )
        }
    }

    private fun extractRecommendations(data: Map<String, Any>): List<Recommendation> {
        val recommendationsJson = data["recommendations"] as? List<*> ?: return emptyList()
        
        return recommendationsJson.mapNotNull { item ->
            val map = item as? Map<*, *> ?: return@mapNotNull null
            Recommendation(
                category = map["category"] as? String ?: "",
                title = map["title"] as? String ?: "",
                description = map["description"] as? String ?: "",
                priority = when (map["priority"] as? String) {
                    "HIGH" -> RecommendationPriority.HIGH
                    "LOW" -> RecommendationPriority.LOW
                    else -> RecommendationPriority.MEDIUM
                },
                potentialSaving = (map["potentialSaving"] as? Number)?.toBigDecimal()
            )
        }
    }

    private fun extractScore(data: Map<String, Any>): Float? {
        return (data["score"] as? Number)?.toFloat()
    }

    // ==========================================
    // 记录管理
    // ==========================================
    
    override suspend fun getAnalysisHistory(): Flow<List<AiAnalysis>> {
        return analysisDao.getAllFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getAnalysisByType(type: AnalysisType): Flow<List<AiAnalysis>> {
        return analysisDao.getByTypeFlow(type.name).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getFavoriteAnalyses(): Flow<List<AiAnalysis>> {
        return analysisDao.getFavoritesFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getAnalysisById(id: String): MoeResult<AiAnalysis> =
        withContext(dispatchers.io) {
            try {
                val entity = analysisDao.getById(id)
                    ?: return@withContext MoeResult.Error("分析记录不存在")
                MoeResult.Success(entity.toDomain())
            } catch (e: Exception) {
                MoeResult.Error("获取分析记录失败: ${e.message}")
            }
        }

    override suspend fun searchAnalyses(query: String): Flow<List<AiAnalysis>> {
        return analysisDao.searchFlow(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun toggleFavorite(id: String): MoeResult<Unit> =
        withContext(dispatchers.io) {
            try {
                val entity = analysisDao.getById(id) ?: return@withContext MoeResult.Error("记录不存在")
                analysisDao.updateFavorite(id, !entity.isFavorite)
                MoeResult.Success(Unit)
            } catch (e: Exception) {
                MoeResult.Error("更新收藏失败: ${e.message}")
            }
        }

    override suspend fun deleteAnalysis(id: String): MoeResult<Unit> =
        withContext(dispatchers.io) {
            try {
                analysisDao.softDelete(id)
                MoeResult.Success(Unit)
            } catch (e: Exception) {
                MoeResult.Error("删除分析记录失败: ${e.message}")
            }
        }

    // ==========================================
    // 配置管理
    // ==========================================
    
    override suspend fun getAiConfig(provider: AiProvider): AiConfig? =
        withContext(dispatchers.io) {
            val entity = configDao.getByProvider(provider.name) ?: return@withContext null
            AiConfig(
                provider = AiProvider.valueOf(entity.provider),
                apiKey = entity.apiKey,
                baseUrl = entity.baseUrl,
                model = entity.model,
                maxTokens = entity.maxTokens,
                temperature = entity.temperature
            )
        }

    override suspend fun saveAiConfig(config: AiConfig): MoeResult<Unit> =
        withContext(dispatchers.io) {
            try {
                val entity = AiConfigEntity(
                    id = UUID.randomUUID().toString(),
                    provider = config.provider.name,
                    apiKey = config.apiKey,
                    baseUrl = config.baseUrl,
                    model = config.model,
                    maxTokens = config.maxTokens,
                    temperature = config.temperature,
                    createdAt = Instant.now(),
                    updatedAt = Instant.now()
                )
                configDao.insert(entity)
                MoeResult.Success(Unit)
            } catch (e: Exception) {
                MoeResult.Error("保存配置失败: ${e.message}")
            }
        }

    override suspend fun getEnabledProviders(): Flow<List<AiConfig>> {
        return configDao.getEnabledFlow().map { entities ->
            entities.map { entity ->
                AiConfig(
                    provider = AiProvider.valueOf(entity.provider),
                    apiKey = entity.apiKey,
                    baseUrl = entity.baseUrl,
                    model = entity.model,
                    maxTokens = entity.maxTokens,
                    temperature = entity.temperature
                )
            }
        }
    }

    override suspend fun testConnection(provider: AiProvider): MoeResult<Boolean> =
        withContext(dispatchers.io) {
            try {
                val aiProvider = providers[provider] ?: return@withContext MoeResult.Error("Provider不可用")
                val config = getAiConfig(provider)
                val result = aiProvider.chat(
                    messages = listOf(ChatMessage("user", "Hello")),
                    config = config
                )
                MoeResult.Success(result is MoeResult.Success)
            } catch (e: Exception) {
                MoeResult.Error("连接测试失败: ${e.message}")
            }
        }

    // ==========================================
    // Provider 管理
    // ==========================================
    
    override suspend fun getAvailableProviders(): List<AiProvider> {
        return providers.keys.toList()
    }

    override suspend fun setDefaultProvider(provider: AiProvider): MoeResult<Unit> {
        defaultProvider = provider
        return MoeResult.Success(Unit)
    }

    override suspend fun getDefaultProvider(): AiProvider? {
        return defaultProvider
    }

    // ==========================================
    // 使用统计
    // ==========================================
    
    override suspend fun getUsageStats(provider: AiProvider): Flow<List<Any>> {
        // TODO: 实现使用统计
        return kotlinx.coroutines.flow.flowOf(emptyList())
    }

    override suspend fun getTotalTokensUsed(): Int {
        return analysisDao.getTotalTokensUsed() ?: 0
    }

    override suspend fun getTotalCost(): BigDecimal {
        // TODO: 计算总成本
        return BigDecimal.ZERO
    }

    // ==========================================
    // 数据准备
    // ==========================================
    
    override suspend fun prepareTransactionsData(
        startDate: String,
        endDate: String
    ): MoeResult<String> =
        withContext(dispatchers.io) {
            try {
                // TODO: 从 TransactionRepository 获取数据
                val sampleData = """
日期,类型,金额,分类,商户,备注
2024-01-01,支出,35.50,餐饮,麦当劳,午餐
2024-01-01,支出,15.00,交通,地铁,通勤
2024-01-02,收入,8500.00,工资,公司,1月工资
2024-01-02,支出,2000.00,住房,房东,房租
2024-01-03,支出,150.00,购物,淘宝,日用品
""".trimIndent()
                MoeResult.Success(sampleData)
            } catch (e: Exception) {
                MoeResult.Error("准备交易数据失败: ${e.message}")
            }
        }

    override suspend fun prepareIncomeData(
        startDate: String,
        endDate: String
    ): MoeResult<String> =
        withContext(dispatchers.io) {
            try {
                val sampleData = """
日期,类型,金额,来源
2024-01-05,工资,8500.00,公司
2024-01-15,奖金,2000.00,公司
2024-01-20,兼职,500.00,自由职业
""".trimIndent()
                MoeResult.Success(sampleData)
            } catch (e: Exception) {
                MoeResult.Error("准备收入数据失败: ${e.message}")
            }
        }

    override suspend fun prepareBudgetData(): MoeResult<String> =
        withContext(dispatchers.io) {
            try {
                val sampleData = """
分类,预算金额,已使用,使用率
餐饮,2000.00,1500.00,75%
交通,500.00,300.00,60%
购物,1000.00,800.00,80%
娱乐,500.00,200.00,40%
""".trimIndent()
                MoeResult.Success(sampleData)
            } catch (e: Exception) {
                MoeResult.Error("准备预算数据失败: ${e.message}")
            }
        }

    override suspend fun prepareDebtData(): MoeResult<String> =
        withContext(dispatchers.io) {
            try {
                val sampleData = """
类型,对方,金额,利率,月还款
借款,张三,5000.00,0%,500.00
信用卡,银行,3000.00,18%,300.00
""".trimIndent()
                MoeResult.Success(sampleData)
            } catch (e: Exception) {
                MoeResult.Error("准备债务数据失败: ${e.message}")
            }
        }

    override suspend fun prepareAssetData(): MoeResult<String> =
        withContext(dispatchers.io) {
            try {
                val sampleData = """
类型,金额,说明
现金,5000.00,钱包+零钱
银行存款,50000.00,储蓄账户
支付宝,3000.00,余额宝
微信,1000.00,零钱
""".trimIndent()
                MoeResult.Success(sampleData)
            } catch (e: Exception) {
                MoeResult.Error("准备资产数据失败: ${e.message}")
            }
        }
}

// ==========================================
// 扩展函数 - 映射
// ==========================================

private fun AiAnalysisEntity.toDomain(): AiAnalysis {
    val insights = try {
        json.decodeFromString<List<Insight>>(insightsJson)
    } catch (e: Exception) {
        emptyList()
    }
    
    val recommendations = try {
        json.decodeFromString<List<Recommendation>>(recommendationsJson)
    } catch (e: Exception) {
        emptyList()
    }
    
    return AiAnalysis(
        id = id,
        type = AnalysisType.valueOf(type),
        provider = AiProvider.valueOf(provider),
        title = title,
        summary = summary,
        insights = insights,
        recommendations = recommendations,
        score = score,
        confidence = confidence,
        model = model,
        tokensUsed = tokensUsed,
        rawData = rawData,
        createdAt = createdAt,
        isFavorite = isFavorite
    )
}

private fun AiAnalysis.toEntity(): AiAnalysisEntity {
    return AiAnalysisEntity(
        id = id,
        type = type.name,
        provider = provider.name,
        title = title,
        summary = summary,
        insightsJson = json.encodeToString(insights),
        recommendationsJson = json.encodeToString(recommendations),
        score = score,
        confidence = confidence,
        model = model,
        tokensUsed = tokensUsed,
        rawData = rawData,
        isFavorite = isFavorite,
        createdAt = createdAt
    )
}
