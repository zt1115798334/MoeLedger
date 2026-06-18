package com.moeteam.moeledger.stats.domain.usecase

import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.stats.domain.model.*
import com.moeteam.moeledger.stats.domain.repository.StatsRepository
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

// ==========================================
// 日统计 UseCase
// ==========================================

class GetDailyStatsUseCase @Inject constructor(
    private val repository: StatsRepository
) {
    suspend operator fun invoke(date: LocalDate): MoeResult<DailyStats> {
        return repository.getDailyStats(date)
    }
    
    suspend fun getRange(startDate: LocalDate, endDate: LocalDate): MoeResult<List<DailyStats>> {
        return repository.getDailyStatsRange(startDate, endDate)
    }
}

// ==========================================
// 周统计 UseCase
// ==========================================

class GetWeeklyStatsUseCase @Inject constructor(
    private val repository: StatsRepository
) {
    suspend operator fun invoke(year: Int, weekOfYear: Int): MoeResult<WeeklyStats> {
        return repository.getWeeklyStats(year, weekOfYear)
    }
    
    suspend fun getRange(startDate: LocalDate, endDate: LocalDate): MoeResult<List<WeeklyStats>> {
        return repository.getWeeklyStatsRange(startDate, endDate)
    }
}

// ==========================================
// 月统计 UseCase
// ==========================================

class GetMonthlyStatsUseCase @Inject constructor(
    private val repository: StatsRepository
) {
    suspend operator fun invoke(year: Int, month: Int): MoeResult<MonthlyStats> {
        return repository.getMonthlyStats(year, month)
    }
    
    suspend fun getCurrent(): MoeResult<MonthlyStats> {
        val now = YearMonth.now()
        return repository.getMonthlyStats(now.year, now.monthValue)
    }
    
    suspend fun getRange(
        startYear: Int, startMonth: Int,
        endYear: Int, endMonth: Int
    ): MoeResult<List<MonthlyStats>> {
        return repository.getMonthlyStatsRange(startYear, startMonth, endYear, endMonth)
    }
}

// ==========================================
// 季度统计 UseCase
// ==========================================

class GetQuarterlyStatsUseCase @Inject constructor(
    private val repository: StatsRepository
) {
    suspend operator fun invoke(year: Int, quarter: Int): MoeResult<QuarterlyStats> {
        return repository.getQuarterlyStats(year, quarter)
    }
    
    suspend fun getCurrent(): MoeResult<QuarterlyStats> {
        val now = YearMonth.now()
        val quarter = (now.monthValue - 1) / 3 + 1
        return repository.getQuarterlyStats(now.year, quarter)
    }
}

// ==========================================
// 年统计 UseCase
// ==========================================

class GetYearlyStatsUseCase @Inject constructor(
    private val repository: StatsRepository
) {
    suspend operator fun invoke(year: Int): MoeResult<YearlyStats> {
        return repository.getYearlyStats(year)
    }
    
    suspend fun getCurrent(): MoeResult<YearlyStats> {
        return repository.getYearlyStats(Year.now().value)
    }
    
    suspend fun getRange(startYear: Int, endYear: Int): MoeResult<List<YearlyStats>> {
        return repository.getYearlyStatsRange(startYear, endYear)
    }
}

// ==========================================
// 分类统计 UseCase
// ==========================================

class GetCategoryStatsUseCase @Inject constructor(
    private val repository: StatsRepository
) {
    suspend operator fun invoke(
        startDate: LocalDate,
        endDate: LocalDate,
        type: StatsType = StatsType.EXPENSE
    ): MoeResult<List<CategoryStats>> {
        return repository.getCategoryStats(startDate, endDate, type)
    }
}

// ==========================================
// 标签统计 UseCase
// ==========================================

class GetTagStatsUseCase @Inject constructor(
    private val repository: StatsRepository
) {
    suspend operator fun invoke(
        startDate: LocalDate,
        endDate: LocalDate
    ): MoeResult<List<TagStats>> {
        return repository.getTagStats(startDate, endDate)
    }
}

// ==========================================
// 借贷统计 UseCase
// ==========================================

class GetDebtStatsUseCase @Inject constructor(
    private val repository: StatsRepository
) {
    suspend operator fun invoke(): MoeResult<DebtStats> {
        return repository.getDebtStats()
    }
}

// ==========================================
// 预算统计 UseCase
// ==========================================

class GetBudgetStatsUseCase @Inject constructor(
    private val repository: StatsRepository
) {
    suspend operator fun invoke(year: Int, month: Int): MoeResult<BudgetStats> {
        return repository.getBudgetStats(year, month)
    }
    
    suspend fun getCurrent(): MoeResult<BudgetStats> {
        val now = YearMonth.now()
        return repository.getBudgetStats(now.year, now.monthValue)
    }
}

// ==========================================
// 资产趋势 UseCase
// ==========================================

class GetAssetTrendUseCase @Inject constructor(
    private val repository: StatsRepository
) {
    suspend operator fun invoke(
        startDate: LocalDate,
        endDate: LocalDate
    ): MoeResult<AssetTrendStats> {
        return repository.getAssetTrend(startDate, endDate)
    }
    
    suspend fun getLast6Months(): MoeResult<AssetTrendStats> {
        val endDate = LocalDate.now()
        val startDate = endDate.minusMonths(6)
        return repository.getAssetTrend(startDate, endDate)
    }
    
    suspend fun getLast12Months(): MoeResult<AssetTrendStats> {
        val endDate = LocalDate.now()
        val startDate = endDate.minusMonths(12)
        return repository.getAssetTrend(startDate, endDate)
    }
}

// ==========================================
// 现金流分析 UseCase
// ==========================================

class GetCashFlowStatsUseCase @Inject constructor(
    private val repository: StatsRepository
) {
    suspend operator fun invoke(
        startDate: LocalDate,
        endDate: LocalDate
    ): MoeResult<CashFlowStats> {
        return repository.getCashFlowStats(startDate, endDate)
    }
    
    suspend fun getCurrentMonth(): MoeResult<CashFlowStats> {
        val now = YearMonth.now()
        val startDate = now.atDay(1)
        val endDate = now.atEndOfMonth()
        return repository.getCashFlowStats(startDate, endDate)
    }
    
    suspend fun getCurrentYear(): MoeResult<CashFlowStats> {
        val now = YearMonth.now()
        val startDate = now.withDayOfYear(1).atDay(1)
        val endDate = now.atEndOfMonth()
        return repository.getCashFlowStats(startDate, endDate)
    }
}

// ==========================================
// 图表数据 UseCase
// ==========================================

class GetChartDataUseCase @Inject constructor(
    private val repository: StatsRepository
) {
    suspend operator fun invoke(
        type: StatsType,
        startDate: LocalDate,
        endDate: LocalDate,
        groupBy: String = "day"
    ): MoeResult<ChartData> {
        return repository.getChartData(type, startDate, endDate, groupBy)
    }
}

// ==========================================
// 综合统计 UseCase
// ==========================================

class GetDashboardStatsUseCase @Inject constructor(
    private val getMonthlyStats: GetMonthlyStatsUseCase,
    private val getCategoryStats: GetCategoryStatsUseCase,
    private val getBudgetStats: GetBudgetStatsUseCase,
    private val getDebtStats: GetDebtStatsUseCase
) {
    suspend operator fun invoke(): MoeResult<DashboardStats> {
        val now = YearMonth.now()
        val startDate = now.atDay(1)
        val endDate = now.atEndOfMonth()
        
        val monthlyStats = getMonthlyStats.getCurrent().getOrNull()
        val categoryStats = getCategoryStats(startDate, endDate).getOrNull()
        val budgetStats = getBudgetStats.getCurrent().getOrNull()
        val debtStats = getDebtStats().getOrNull()
        
        return MoeResult.Success(DashboardStats(
            monthlyStats = monthlyStats,
            categoryStats = categoryStats?.take(5),
            budgetStats = budgetStats,
            debtStats = debtStats
        ))
    }
}

data class DashboardStats(
    val monthlyStats: MonthlyStats? = null,
    val categoryStats: List<CategoryStats>? = null,
    val budgetStats: BudgetStats? = null,
    val debtStats: DebtStats? = null
)
