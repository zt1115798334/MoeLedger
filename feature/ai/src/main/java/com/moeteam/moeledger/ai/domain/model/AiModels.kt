package com.moeteam.moeledger.ai.domain.model

import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

// ==========================================
// AI 分析类型
// ==========================================

enum class AnalysisType {
    SPENDING_HABIT,         // 消费习惯分析
    CATEGORY_ANALYSIS,      // 分类分析
    ABNORMAL_DETECTION,     // 异常消费检测
    MONTHLY_SUMMARY,        // 月度总结
    YEARLY_SUMMARY,         // 年度总结
    BUDGET_SUGGESTION,      // 预算建议
    DEBT_RISK,              // 债务风险分析
    ASSET_HEALTH,           // 资产健康评分
    GENERAL_ADVICE          // 通用建议
}

// ==========================================
// AI Provider
// ==========================================

enum class AiProvider {
    OPENAI,
    DEEPSEEK,
    CLAUDE,
    GEMINI
}

// ==========================================
// AI 分析结果
// ==========================================

data class AiAnalysis(
    val id: String = "",
    val type: AnalysisType,
    val provider: AiProvider,
    val title: String,
    val summary: String,
    val insights: List<Insight>,
    val recommendations: List<Recommendation>,
    val score: Float? = null,           // 0-100 评分
    val confidence: Float? = null,      // 置信度
    val model: String? = null,          // 使用的模型
    val tokensUsed: Int? = null,        // 消耗的token数
    val rawData: String? = null,        // 原始响应
    val createdAt: Instant = Instant.now(),
    val isFavorite: Boolean = false
)

// ==========================================
// 洞察
// ==========================================

data class Insight(
    val id: String = "",
    val category: String,
    val title: String,
    val description: String,
    val impact: InsightImpact = InsightImpact.MEDIUM,
    val icon: String? = null,
    val data: Map<String, Any> = emptyMap()
)

enum class InsightImpact {
    HIGH,
    MEDIUM,
    LOW
}

// ==========================================
// 建议
// ==========================================

data class Recommendation(
    val id: String = "",
    val category: String,
    val title: String,
    val description: String,
    val priority: RecommendationPriority = RecommendationPriority.MEDIUM,
    val potentialSaving: BigDecimal? = null,
    val icon: String? = null,
    val actionUrl: String? = null
)

enum class RecommendationPriority {
    HIGH,
    MEDIUM,
    LOW
}

// ==========================================
// 消费习惯分析
// ==========================================

data class SpendingHabitAnalysis(
    val period: String,
    val totalSpent: BigDecimal,
    val averageDaily: BigDecimal,
    val averageWeekly: BigDecimal,
    val averageMonthly: BigDecimal,
    val topCategories: List<CategorySpending>,
    val spendingPattern: SpendingPattern,
    val trends: List<Trend>,
    val insights: List<Insight>,
    val recommendations: List<Recommendation>
)

data class CategorySpending(
    val categoryId: String,
    val categoryName: String,
    val amount: BigDecimal,
    val percentage: Float,
    val transactionCount: Int,
    val averagePerTransaction: BigDecimal,
    val trend: TrendDirection
)

data class SpendingPattern(
    val peakDay: String,
    val peakHour: String,
    val weekdayVsWeekend: Float,        // 工作日/周末 比例
    val regularExpenses: List<String>,   // 固定支出
    val irregularExpenses: List<String>  // 不固定支出
)

data class Trend(
    val period: String,
    val amount: BigDecimal,
    val change: BigDecimal,
    val changePercentage: Float,
    val direction: TrendDirection
)

enum class TrendDirection {
    UP,
    DOWN,
    STABLE
}

// ==========================================
// 分类分析
// ==========================================

data class CategoryAnalysis(
    val period: String,
    val categories: List<CategoryDetail>,
    val insights: List<Insight>
)

data class CategoryDetail(
    val categoryId: String,
    val categoryName: String,
    val totalSpent: BigDecimal,
    val percentage: Float,
    val transactionCount: Int,
    val averagePerDay: BigDecimal,
    val topMerchants: List<MerchantSpending>,
    val trends: List<Trend>,
    val comparison: CategoryComparison
)

data class MerchantSpending(
    val merchantName: String,
    val amount: BigDecimal,
    val count: Int
)

data class CategoryComparison(
    val previousPeriod: BigDecimal,
    val change: BigDecimal,
    val changePercentage: Float
)

// ==========================================
// 异常消费检测
// ==========================================

data class AbnormalDetection(
    val period: String,
    val anomalies: List<Anomaly>,
    val riskScore: Float,
    val insights: List<Insight>
)

data class Anomaly(
    val id: String,
    val type: AnomalyType,
    val description: String,
    val amount: BigDecimal,
    val expectedAmount: BigDecimal?,
    val deviation: Float,
    val date: LocalDate,
    val merchant: String?,
    val severity: AnomalySeverity
)

enum class AnomalyType {
    LARGE_AMOUNT,           // 大额消费
    UNUSUAL_TIME,           // 异常时间
    UNUSUAL_FREQUENCY,      // 异常频率
    NEW_MERCHANT,           // 新商户
    CATEGORY_SPIKE,         // 分类突增
    REPEATED_PATTERN        // 重复模式
}

enum class AnomalySeverity {
    HIGH,
    MEDIUM,
    LOW
}

// ==========================================
// 月度总结
// ==========================================

data class MonthlySummary(
    val year: Int,
    val month: Int,
    val totalIncome: BigDecimal,
    val totalExpense: BigDecimal,
    val netSavings: BigDecimal,
    val savingsRate: Float,
    val categoryBreakdown: List<CategorySpending>,
    val dailyTrend: List<DailyTrend>,
    val highlights: List<String>,
    val insights: List<Insight>,
    val recommendations: List<Recommendation>,
    val score: Float                     // 综合评分 0-100
)

data class DailyTrend(
    val date: LocalDate,
    val amount: BigDecimal,
    val isWeekend: Boolean
)

// ==========================================
// 年度总结
// ==========================================

data class YearlySummary(
    val year: Int,
    val totalIncome: BigDecimal,
    val totalExpense: BigDecimal,
    val totalSavings: BigDecimal,
    val savingsRate: Float,
    val monthlyTrends: List<MonthlyTrend>,
    val categoryBreakdown: List<CategorySpending>,
    val topExpenses: List<TopExpense>,
    val achievements: List<Achievement>,
    val insights: List<Insight>,
    val recommendations: List<Recommendation>,
    val score: Float
)

data class MonthlyTrend(
    val month: Int,
    val income: BigDecimal,
    val expense: BigDecimal,
    val savings: BigDecimal
)

data class TopExpense(
    val description: String,
    val amount: BigDecimal,
    val date: LocalDate,
    val category: String
)

data class Achievement(
    val title: String,
    val description: String,
    val icon: String
)

// ==========================================
// 预算建议
// ==========================================

data class BudgetSuggestion(
    val totalBudget: BigDecimal,
    val currentSpending: BigDecimal,
    val remaining: BigDecimal,
    val suggestions: List<BudgetItem>,
    val insights: List<Insight>,
    val recommendations: List<Recommendation>
)

data class BudgetItem(
    val categoryName: String,
    val suggestedAmount: BigDecimal,
    val currentAmount: BigDecimal,
    val reason: String,
    val priority: RecommendationPriority
)

// ==========================================
// 债务风险分析
// ==========================================

data class DebtRiskAnalysis(
    val overallRisk: DebtRiskLevel,
    val riskScore: Float,
    val totalDebt: BigDecimal,
    val monthlyIncome: BigDecimal,
    val debtToIncomeRatio: Float,
    val debtDetails: List<DebtDetail>,
    val insights: List<Insight>,
    val recommendations: List<Recommendation>
)

data class DebtDetail(
    val type: String,
    val amount: BigDecimal,
    val interestRate: Float,
    val monthlyPayment: BigDecimal,
    val riskLevel: DebtRiskLevel,
    val suggestion: String
)

enum class DebtRiskLevel {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}

// ==========================================
// 资产健康评分
// ==========================================

data class AssetHealthScore(
    val overallScore: Float,            // 0-100
    val liquidityScore: Float,          // 流动性评分
    val diversificationScore: Float,    // 分散度评分
    val growthScore: Float,             // 增长性评分
    val stabilityScore: Float,          // 稳定性评分
    val totalAssets: BigDecimal,
    val netWorth: BigDecimal,
    val assetBreakdown: List<AssetDetail>,
    val insights: List<Insight>,
    val recommendations: List<Recommendation>
)

data class AssetDetail(
    val type: String,
    val amount: BigDecimal,
    val percentage: Float,
    val trend: TrendDirection
)

// ==========================================
// AI 配置
// ==========================================

data class AiConfig(
    val provider: AiProvider,
    val apiKey: String,
    val baseUrl: String? = null,
    val model: String? = null,
    val maxTokens: Int = 2000,
    val temperature: Float = 0.7f
)

// ==========================================
// AI 请求
// ==========================================

data class AiRequest(
    val type: AnalysisType,
    val prompt: String,
    val context: Map<String, Any> = emptyMap(),
    val userData: String? = null
)

// ==========================================
// AI 响应
// ==========================================

data class AiResponse(
    val content: String,
    val model: String? = null,
    val tokensUsed: Int? = null,
    val finishReason: String? = null
)
