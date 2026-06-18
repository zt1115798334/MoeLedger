package com.moeteam.moeledger.stats.domain.repository

import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.stats.domain.model.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

// ==========================================
// Repository Interface
// ==========================================

interface StatsRepository {

    // ==========================================
    // 基础统计
    // ==========================================
    
    suspend fun getBasicStats(
        startDate: LocalDate,
        endDate: LocalDate
    ): MoeResult<BasicStats>

    // ==========================================
    // 日统计
    // ==========================================
    
    suspend fun getDailyStats(
        date: LocalDate
    ): MoeResult<DailyStats>
    
    suspend fun getDailyStatsRange(
        startDate: LocalDate,
        endDate: LocalDate
    ): MoeResult<List<DailyStats>>

    // ==========================================
    // 周统计
    // ==========================================
    
    suspend fun getWeeklyStats(
        year: Int,
        weekOfYear: Int
    ): MoeResult<WeeklyStats>
    
    suspend fun getWeeklyStatsRange(
        startDate: LocalDate,
        endDate: LocalDate
    ): MoeResult<List<WeeklyStats>>

    // ==========================================
    // 月统计
    // ==========================================
    
    suspend fun getMonthlyStats(
        year: Int,
        month: Int
    ): MoeResult<MonthlyStats>
    
    suspend fun getMonthlyStatsRange(
        startYear: Int,
        startMonth: Int,
        endYear: Int,
        endMonth: Int
    ): MoeResult<List<MonthlyStats>>

    // ==========================================
    // 季度统计
    // ==========================================
    
    suspend fun getQuarterlyStats(
        year: Int,
        quarter: Int
    ): MoeResult<QuarterlyStats>

    // ==========================================
    // 年统计
    // ==========================================
    
    suspend fun getYearlyStats(
        year: Int
    ): MoeResult<YearlyStats>
    
    suspend fun getYearlyStatsRange(
        startYear: Int,
        endYear: Int
    ): MoeResult<List<YearlyStats>>

    // ==========================================
    // 分类统计
    // ==========================================
    
    suspend fun getCategoryStats(
        startDate: LocalDate,
        endDate: LocalDate,
        type: StatsType = StatsType.EXPENSE
    ): MoeResult<List<CategoryStats>>
    
    fun getCategoryStatsFlow(
        startDate: LocalDate,
        endDate: LocalDate,
        type: StatsType = StatsType.EXPENSE
    ): Flow<List<CategoryStats>>

    // ==========================================
    // 标签统计
    // ==========================================
    
    suspend fun getTagStats(
        startDate: LocalDate,
        endDate: LocalDate
    ): MoeResult<List<TagStats>>
    
    fun getTagStatsFlow(
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<TagStats>>

    // ==========================================
    // 借贷统计
    // ==========================================
    
    suspend fun getDebtStats(): MoeResult<DebtStats>

    // ==========================================
    // 预算统计
    // ==========================================
    
    suspend fun getBudgetStats(
        year: Int,
        month: Int
    ): MoeResult<BudgetStats>

    // ==========================================
    // 资产趋势
    // ==========================================
    
    suspend fun getAssetTrend(
        startDate: LocalDate,
        endDate: LocalDate
    ): MoeResult<AssetTrendStats>

    // ==========================================
    // 现金流分析
    // ==========================================
    
    suspend fun getCashFlowStats(
        startDate: LocalDate,
        endDate: LocalDate
    ): MoeResult<CashFlowStats>

    // ==========================================
    // 图表数据
    // ==========================================
    
    suspend fun getChartData(
        type: StatsType,
        startDate: LocalDate,
        endDate: LocalDate,
        groupBy: String = "day"
    ): MoeResult<ChartData>
}
