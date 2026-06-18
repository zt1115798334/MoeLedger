package com.moeteam.moeledger.report.domain.model

import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

// ==========================================
// 报告类型
// ==========================================

enum class ReportType {
    MONTHLY,    // 月度报告
    QUARTERLY,  // 季度报告
    YEARLY      // 年度报告
}

// ==========================================
// 报告状态
// ==========================================

enum class ReportStatus {
    GENERATING, // 生成中
    COMPLETED,  // 已完成
    FAILED      // 失败
}

// ==========================================
// 财务报告
// ==========================================

data class FinancialReport(
    val id: String = "",
    val type: ReportType,
    val title: String,
    val period: String,
    val generatedAt: Instant = Instant.now(),
    val status: ReportStatus = ReportStatus.GENERATING,
    val filePath: String? = null,
    val fileSize: Long = 0,
    val error: String? = null,
    
    // 封面信息
    val cover: ReportCover = ReportCover(),
    
    // 目录
    val tableOfContents: List<TocItem> = emptyList(),
    
    // 各章节数据
    val assetAnalysis: AssetAnalysis = AssetAnalysis(),
    val incomeAnalysis: IncomeAnalysis = IncomeAnalysis(),
    val expenseAnalysis: ExpenseAnalysis = ExpenseAnalysis(),
    val budgetAnalysis: BudgetAnalysis = BudgetAnalysis(),
    val debtAnalysis: DebtAnalysis = DebtAnalysis(),
    val aiCommentary: AiCommentary = AiCommentary(),
    val summary: ReportSummary = ReportSummary()
)

// ==========================================
// 封面
// ==========================================

data class ReportCover(
    val title: String = "财务报告",
    val subtitle: String = "",
    val period: String = "",
    val generatedDate: String = "",
    val companyName: String = "",
    val logo: String? = null
)

// ==========================================
// 目录
// ==========================================

data class TocItem(
    val number: String,
    val title: String,
    val page: Int,
    val level: Int = 1
)

// ==========================================
// 资产分析
// ==========================================

data class AssetAnalysis(
    val totalAssets: BigDecimal = BigDecimal.ZERO,
    val totalLiabilities: BigDecimal = BigDecimal.ZERO,
    val netWorth: BigDecimal = BigDecimal.ZERO,
    val assetBreakdown: List<AssetItem> = emptyList(),
    val liabilitiesBreakdown: List<LiabilityItem> = emptyList(),
    val netWorthChange: BigDecimal = BigDecimal.ZERO,
    val netWorthChangePercentage: Float = 0f,
    val assetAllocation: List<AssetAllocation> = emptyList()
)

data class AssetItem(
    val name: String,
    val amount: BigDecimal,
    val percentage: Float,
    val change: BigDecimal = BigDecimal.ZERO
)

data class LiabilityItem(
    val name: String,
    val amount: BigDecimal,
    val interestRate: Float = 0f,
    val dueDate: String? = null
)

data class AssetAllocation(
    val category: String,
    val percentage: Float,
    val color: String
)

// ==========================================
// 收入分析
// ==========================================

data class IncomeAnalysis(
    val totalIncome: BigDecimal = BigDecimal.ZERO,
    val incomeSources: List<IncomeSource> = emptyList(),
    val monthlyTrend: List<MonthlyAmount> = emptyList(),
    val yearOverYearChange: Float = 0f,
    val averageMonthlyIncome: BigDecimal = BigDecimal.ZERO,
    val highestIncomeMonth: String = "",
    val incomeStability: Float = 0f // 收入稳定性评分
)

data class IncomeSource(
    val name: String,
    val amount: BigDecimal,
    val percentage: Float,
    val frequency: String
)

data class MonthlyAmount(
    val month: String,
    val amount: BigDecimal
)

// ==========================================
// 支出分析
// ==========================================

data class ExpenseAnalysis(
    val totalExpense: BigDecimal = BigDecimal.ZERO,
    val categoryBreakdown: List<ExpenseCategory> = emptyList(),
    val monthlyTrend: List<MonthlyAmount> = emptyList(),
    val topExpenses: List<TopExpense> = emptyList(),
    val averageDailyExpense: BigDecimal = BigDecimal.ZERO,
    val highestExpenseDay: String = "",
    val expenseGrowthRate: Float = 0f
)

data class ExpenseCategory(
    val name: String,
    val amount: BigDecimal,
    val percentage: Float,
    val change: Float = 0f
)

data class TopExpense(
    val description: String,
    val amount: BigDecimal,
    val date: String,
    val category: String
)

// ==========================================
// 预算分析
// ==========================================

data class BudgetAnalysis(
    val totalBudget: BigDecimal = BigDecimal.ZERO,
    val totalSpent: BigDecimal = BigDecimal.ZERO,
    val budgetUsage: Float = 0f,
    val categoryBudgets: List<CategoryBudgetAnalysis> = emptyList(),
    val onTrackCategories: Int = 0,
    val overBudgetCategories: Int = 0,
    val budgetSavings: BigDecimal = BigDecimal.ZERO
)

data class CategoryBudgetAnalysis(
    val categoryName: String,
    val budget: BigDecimal,
    val spent: BigDecimal,
    val remaining: BigDecimal,
    val usage: Float,
    val status: String // "ON_TRACK", "NEAR_LIMIT", "OVER_BUDGET"
)

// ==========================================
// 借贷分析
// ==========================================

data class DebtAnalysis(
    val totalReceivable: BigDecimal = BigDecimal.ZERO,
    val totalPayable: BigDecimal = BigDecimal.ZERO,
    val netDebt: BigDecimal = BigDecimal.ZERO,
    val receivableDetails: List<DebtDetail> = emptyList(),
    val payableDetails: List<DebtDetail> = emptyList(),
    val overdueAmount: BigDecimal = BigDecimal.ZERO,
    val debtToIncomeRatio: Float = 0f,
    val interestPaid: BigDecimal = BigDecimal.ZERO
)

data class DebtDetail(
    val counterparty: String,
    val amount: BigDecimal,
    val dueDate: String? = null,
    val status: String,
    val interestRate: Float = 0f
)

// ==========================================
// AI 点评
// ==========================================

data class AiCommentary(
    val overallAssessment: String = "",
    val strengths: List<String> = emptyList(),
    val weaknesses: List<String> = emptyList(),
    val recommendations: List<String> = emptyList(),
    val score: Int = 0, // 0-100
    val highlights: List<String> = emptyList()
)

// ==========================================
// 报告摘要
// ==========================================

data class ReportSummary(
    val keyMetrics: List<KeyMetric> = emptyList(),
    val achievements: List<String> = emptyList(),
    val areasForImprovement: List<String> = emptyList(),
    val nextPeriodGoals: List<String> = emptyList()
)

data class KeyMetric(
    val name: String,
    val value: String,
    val change: String? = null,
    val isPositive: Boolean = true
)

// ==========================================
// 报告配置
// ==========================================

data class ReportConfig(
    val type: ReportType,
    val year: Int,
    val month: Int? = null,
    val quarter: Int? = null,
    val includeAiCommentary: Boolean = true,
    val includeCharts: Boolean = true,
    val includeDetails: Boolean = true,
    val language: String = "zh"
)

// ==========================================
// 分享配置
// ==========================================

data class ShareConfig(
    val filePath: String,
    val title: String,
    val mimeType: String = "application/pdf"
)
