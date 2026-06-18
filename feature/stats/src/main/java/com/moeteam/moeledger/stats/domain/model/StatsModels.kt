package com.moeteam.moeledger.stats.domain.model

import java.math.BigDecimal
import java.time.LocalDate

// ==========================================
// 统计时间范围
// ==========================================

enum class StatsPeriod {
    DAILY,
    WEEKLY,
    MONTHLY,
    QUARTERLY,
    YEARLY,
    CUSTOM
}

data class DateRange(
    val startDate: LocalDate,
    val endDate: LocalDate
)

// ==========================================
// 统计类型
// ==========================================

enum class StatsType {
    INCOME,         // 收入
    EXPENSE,        // 支出
    TRANSFER,       // 转账
    ALL             // 全部
}

// ==========================================
// 基础统计
// ==========================================

data class BasicStats(
    val period: StatsPeriod,
    val dateRange: DateRange,
    val totalIncome: BigDecimal = BigDecimal.ZERO,
    val totalExpense: BigDecimal = BigDecimal.ZERO,
    val netIncome: BigDecimal = BigDecimal.ZERO,
    val transactionCount: Int = 0,
    val averagePerDay: BigDecimal = BigDecimal.ZERO,
    val averagePerTransaction: BigDecimal = BigDecimal.ZERO,
    val maxTransaction: BigDecimal = BigDecimal.ZERO,
    val minTransaction: BigDecimal = BigDecimal.ZERO
)

// ==========================================
// 日统计
// ==========================================

data class DailyStats(
    val date: LocalDate,
    val income: BigDecimal = BigDecimal.ZERO,
    val expense: BigDecimal = BigDecimal.ZERO,
    val net: BigDecimal = BigDecimal.ZERO,
    val transactionCount: Int = 0
)

// ==========================================
// 周统计
// ==========================================

data class WeeklyStats(
    val weekStart: LocalDate,
    val weekEnd: LocalDate,
    val dailyStats: List<DailyStats> = emptyList(),
    val totalIncome: BigDecimal = BigDecimal.ZERO,
    val totalExpense: BigDecimal = BigDecimal.ZERO,
    val weekdayExpense: BigDecimal = BigDecimal.ZERO,
    val weekendExpense: BigDecimal = BigDecimal.ZERO,
    val weekdayRatio: Float = 0f,
    val weekendRatio: Float = 0f
)

// ==========================================
// 月统计
// ==========================================

data class MonthlyStats(
    val year: Int,
    val month: Int,
    val daysInMonth: Int,
    val totalIncome: BigDecimal = BigDecimal.ZERO,
    val totalExpense: BigDecimal = BigDecimal.ZERO,
    val netIncome: BigDecimal = BigDecimal.ZERO,
    val dailyStats: List<DailyStats> = emptyList(),
    val weeklyStats: List<WeeklyStats> = emptyList(),
    val averageDailyExpense: BigDecimal = BigDecimal.ZERO,
    val highestDay: DailyStats? = null,
    val lowestDay: DailyStats? = null,
    val savingsRate: Float = 0f
)

// ==========================================
// 季度统计
// ==========================================

data class QuarterlyStats(
    val year: Int,
    val quarter: Int, // 1-4
    val monthlyStats: List<MonthlyStats> = emptyList(),
    val totalIncome: BigDecimal = BigDecimal.ZERO,
    val totalExpense: BigDecimal = BigDecimal.ZERO,
    val netIncome: BigDecimal = BigDecimal.ZERO,
    val quarterOverQuarterChange: Float = 0f,
    val monthWithHighestExpense: Int = 0,
    val monthWithLowestExpense: Int = 0
)

// ==========================================
// 年统计
// ==========================================

data class YearlyStats(
    val year: Int,
    val monthlyStats: List<MonthlyStats> = emptyList(),
    val totalIncome: BigDecimal = BigDecimal.ZERO,
    val totalExpense: BigDecimal = BigDecimal.ZERO,
    val totalSavings: BigDecimal = BigDecimal.ZERO,
    val savingsRate: Float = 0f,
    val monthWithHighestIncome: Int = 0,
    val monthWithHighestExpense: Int = 0,
    val monthWithLowestExpense: Int = 0,
    val yearOverYearChange: Float = 0f,
    val averageMonthlyExpense: BigDecimal = BigDecimal.ZERO,
    val averageMonthlyIncome: BigDecimal = BigDecimal.ZERO
)

// ==========================================
// 分类统计
// ==========================================

data class CategoryStats(
    val categoryId: String,
    val categoryName: String,
    val categoryIcon: String,
    val categoryColor: String,
    val totalAmount: BigDecimal = BigDecimal.ZERO,
    val percentage: Float = 0f,
    val transactionCount: Int = 0,
    val averagePerTransaction: BigDecimal = BigDecimal.ZERO,
    val averagePerDay: BigDecimal = BigDecimal.ZERO,
    val trend: TrendDirection = TrendDirection.STABLE,
    val previousPeriodAmount: BigDecimal = BigDecimal.ZERO,
    val changePercentage: Float = 0f,
    val topMerchants: List<MerchantStats> = emptyList()
)

data class MerchantStats(
    val merchantName: String,
    val amount: BigDecimal,
    val count: Int
)

// ==========================================
// 标签统计
// ==========================================

data class TagStats(
    val tagId: String,
    val tagName: String,
    val tagColor: String,
    val totalAmount: BigDecimal = BigDecimal.ZERO,
    val percentage: Float = 0f,
    val transactionCount: Int = 0,
    val relatedCategories: List<String> = emptyList(),
    val trend: TrendDirection = TrendDirection.STABLE
)

// ==========================================
// 借贷统计
// ==========================================

data class DebtStats(
    val totalReceivable: BigDecimal = BigDecimal.ZERO,
    val totalPayable: BigDecimal = BigDecimal.ZERO,
    val netDebt: BigDecimal = BigDecimal.ZERO,
    val activeReceivable: BigDecimal = BigDecimal.ZERO,
    val activePayable: BigDecimal = BigDecimal.ZERO,
    val overdueAmount: BigDecimal = BigDecimal.ZERO,
    val overdueCount: Int = 0,
    val settledThisMonth: BigDecimal = BigDecimal.ZERO,
    val newDebtThisMonth: BigDecimal = BigDecimal.ZERO,
    val monthlyTrend: List<MonthlyDebtTrend> = emptyList(),
    val topDebtors: List<DebtPersonStats> = emptyList(),
    val topCreditors: List<DebtPersonStats> = emptyList()
)

data class MonthlyDebtTrend(
    val month: String,
    val receivable: BigDecimal,
    val payable: BigDecimal
)

data class DebtPersonStats(
    val name: String,
    val amount: BigDecimal,
    val isOverdue: Boolean,
    val daysOverdue: Int = 0
)

// ==========================================
// 预算统计
// ==========================================

data class BudgetStats(
    val totalBudget: BigDecimal = BigDecimal.ZERO,
    val totalSpent: BigDecimal = BigDecimal.ZERO,
    val totalRemaining: BigDecimal = BigDecimal.ZERO,
    val overallUsage: Float = 0f,
    val categoryStats: List<BudgetCategoryStats> = emptyList(),
    val onTrackCount: Int = 0,
    val overBudgetCount: Int = 0,
    val nearBudgetCount: Int = 0
)

data class BudgetCategoryStats(
    val categoryId: String,
    val categoryName: String,
    val budgetAmount: BigDecimal,
    val spentAmount: BigDecimal,
    val remainingAmount: BigDecimal,
    val usage: Float,
    val status: BudgetStatus,
    val dailyAverage: BigDecimal,
    val projectedTotal: BigDecimal,
    val daysRemaining: Int
)

enum class BudgetStatus {
    ON_TRACK,
    NEAR_LIMIT,
    OVER_BUDGET
}

// ==========================================
// 资产趋势
// ==========================================

data class AssetTrend(
    val date: LocalDate,
    val totalAssets: BigDecimal,
    val totalDebts: BigDecimal,
    val netWorth: BigDecimal,
    val change: BigDecimal,
    val changePercentage: Float
)

data class AssetTrendStats(
    val currentNetWorth: BigDecimal,
    val previousNetWorth: BigDecimal,
    val totalChange: BigDecimal,
    val totalChangePercentage: Float,
    val trends: List<AssetTrend> = emptyList(),
    val assetBreakdown: List<AssetCategory> = emptyList()
)

data class AssetCategory(
    val name: String,
    val amount: BigDecimal,
    val percentage: Float,
    val color: String,
    val trend: TrendDirection
)

// ==========================================
// 现金流分析
// ==========================================

data class CashFlowStats(
    val period: DateRange,
    val operatingCashFlow: BigDecimal = BigDecimal.ZERO,  // 经营现金流
    val investingCashFlow: BigDecimal = BigDecimal.ZERO,  // 投资现金流
    val financingCashFlow: BigDecimal = BigDecimal.ZERO,  // 筹资现金流
    val netCashFlow: BigDecimal = BigDecimal.ZERO,
    val cashFlowTrend: List<CashFlowTrend> = emptyList(),
    val inflowBreakdown: List<CashFlowItem> = emptyList(),
    val outflowBreakdown: List<CashFlowItem> = emptyList()
)

data class CashFlowTrend(
    val period: String,
    val inflow: BigDecimal,
    val outflow: BigDecimal,
    val net: BigDecimal
)

data class CashFlowItem(
    val category: String,
    val amount: BigDecimal,
    val percentage: Float
)

// ==========================================
// 趋势方向
// ==========================================

enum class TrendDirection {
    UP,
    DOWN,
    STABLE
}

// ==========================================
// 图表数据
// ==========================================

data class ChartData(
    val labels: List<String>,
    val datasets: List<ChartDataset>
)

data class ChartDataset(
    val label: String,
    val values: List<Float>,
    val color: String,
    val type: ChartType = ChartType.LINE
)

enum class ChartType {
    LINE,
    BAR,
    PIE,
    AREA
}

// ==========================================
// 统计导出配置
// ==========================================

data class ExportConfig(
    val format: ExportFormat,
    val title: String,
    val dateRange: DateRange,
    val includeCharts: Boolean = true,
    val includeDetails: Boolean = true
)

enum class ExportFormat {
    PNG,
    PDF,
    EXCEL
}
