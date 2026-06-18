package com.moeteam.moeledger.stats.presentation

import com.moeteam.moeledger.stats.domain.model.*

// ==========================================
// 统计主页 UiState
// ==========================================

data class StatsMainUiState(
    val selectedTab: StatsTab = StatsTab.OVERVIEW,
    val isLoading: Boolean = false,
    val error: String? = null
)

enum class StatsTab {
    OVERVIEW,       // 概览
    CATEGORY,       // 分类
    TREND,          // 趋势
    DEBT,           // 借贷
    BUDGET,         // 预算
    CASH_FLOW       // 现金流
}

// ==========================================
// 概览 UiState
// ==========================================

data class OverviewUiState(
    val isLoading: Boolean = false,
    val basicStats: BasicStats? = null,
    val monthlyStats: MonthlyStats? = null,
    val recentDailyStats: List<DailyStats> = emptyList(),
    val topCategories: List<CategoryStats> = emptyList(),
    val error: String? = null
)

// ==========================================
// 时间选择器 UiState
// ==========================================

data class DatePickerUiState(
    val period: StatsPeriod = StatsPeriod.MONTHLY,
    val selectedYear: Int = java.time.Year.now().value,
    val selectedMonth: Int = java.time.YearMonth.now().monthValue,
    val selectedQuarter: Int = (java.time.YearMonth.now().monthValue - 1) / 3 + 1,
    val startDate: String = "",
    val endDate: String = "",
    val showDatePicker: Boolean = false,
    val datePickerTarget: DatePickerTarget = DatePickerTarget.START
)

enum class DatePickerTarget {
    START, END
}

// ==========================================
// 图表 UiState
// ==========================================

data class ChartUiState(
    val isLoading: Boolean = false,
    val chartData: ChartData? = null,
    val chartType: ChartType = ChartType.BAR,
    val selectedDataPoint: DataPoint? = null,
    val error: String? = null
)

data class DataPoint(
    val label: String,
    val value: Float,
    val details: Map<String, Any> = emptyMap()
)

// ==========================================
// 分类统计 UiState
// ==========================================

data class CategoryStatsUiState(
    val isLoading: Boolean = false,
    val stats: List<CategoryStats> = emptyList(),
    val totalAmount: BigDecimal = BigDecimal.ZERO,
    val selectedCategory: CategoryStats? = null,
    val error: String? = null
)

// ==========================================
// 借贷统计 UiState
// ==========================================

data class DebtStatsUiState(
    val isLoading: Boolean = false,
    val stats: DebtStats? = null,
    val error: String? = null
)

// ==========================================
// 预算统计 UiState
// ==========================================

data class BudgetStatsUiState(
    val isLoading: Boolean = false,
    val stats: BudgetStats? = null,
    val error: String? = null
)

// ==========================================
// 资产趋势 UiState
// ==========================================

data class AssetTrendUiState(
    val isLoading: Boolean = false,
    val stats: AssetTrendStats? = null,
    val selectedPeriod: AssetTrendPeriod = AssetTrendPeriod.MONTH_6,
    val error: String? = null
)

enum class AssetTrendPeriod {
    MONTH_3,
    MONTH_6,
    MONTH_12,
    YEAR_3
}

// ==========================================
// 现金流 UiState
// ==========================================

data class CashFlowUiState(
    val isLoading: Boolean = false,
    val stats: CashFlowStats? = null,
    val selectedPeriod: CashFlowPeriod = CashFlowPeriod.MONTH,
    val error: String? = null
)

enum class CashFlowPeriod {
    MONTH,
    QUARTER,
    YEAR
}

// ==========================================
// 导出 UiState
// ==========================================

data class ExportUiState(
    val isExporting: Boolean = false,
    val progress: Float = 0f,
    val exportedFilePath: String? = null,
    val error: String? = null
)

// ==========================================
// 事件
// ==========================================

sealed interface StatsEvent {
    // 导航
    data object NavigateBack : StatsEvent
    data class NavigateToDetail(val type: String, val params: Map<String, String>) : StatsEvent
    
    // 操作
    data class ShowToast(val message: String) : StatsEvent
    data class ShowError(val message: String) : StatsEvent
    
    // 图表交互
    data class DataPointSelected(val dataPoint: DataPoint) : StatsEvent
    data object DataPointCleared : StatsEvent
    
    // 导出
    data class ExportCompleted(val filePath: String) : StatsEvent
    data class ExportFailed(val error: String) : StatsEvent
}
