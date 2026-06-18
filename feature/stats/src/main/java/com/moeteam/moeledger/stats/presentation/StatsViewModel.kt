package com.moeteam.moeledger.stats.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.common.dispatcher.MoeDispatcher
import com.moeteam.moeledger.stats.domain.model.*
import com.moeteam.moeledger.stats.domain.usecase.*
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
import java.time.YearMonth
import javax.inject.Inject

// ==========================================
// ViewModel
// ==========================================

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val getDailyStats: GetDailyStatsUseCase,
    private val getWeeklyStats: GetWeeklyStatsUseCase,
    private val getMonthlyStats: GetMonthlyStatsUseCase,
    private val getQuarterlyStats: GetQuarterlyStatsUseCase,
    private val getYearlyStats: GetYearlyStatsUseCase,
    private val getCategoryStats: GetCategoryStatsUseCase,
    private val getTagStats: GetTagStatsUseCase,
    private val getDebtStats: GetDebtStatsUseCase,
    private val getBudgetStats: GetBudgetStatsUseCase,
    private val getAssetTrend: GetAssetTrendUseCase,
    private val getCashFlowStats: GetCashFlowStatsUseCase,
    private val getChartData: GetChartDataUseCase,
    private val getDashboardStats: GetDashboardStatsUseCase,
    private val dispatchers: MoeDispatcher
) : ViewModel() {

    // ==========================================
    // 状态
    // ==========================================
    
    private val _mainUiState = MutableStateFlow(StatsMainUiState())
    val mainUiState: StateFlow<StatsMainUiState> = _mainUiState.asStateFlow()

    private val _datePickerUiState = MutableStateFlow(DatePickerUiState())
    val datePickerUiState: StateFlow<DatePickerUiState> = _datePickerUiState.asStateFlow()

    private val _overviewUiState = MutableStateFlow(OverviewUiState())
    val overviewUiState: StateFlow<OverviewUiState> = _overviewUiState.asStateFlow()

    private val _categoryStatsUiState = MutableStateFlow(CategoryStatsUiState())
    val categoryStatsUiState: StateFlow<CategoryStatsUiState> = _categoryStatsUiState.asStateFlow()

    private val _debtStatsUiState = MutableStateFlow(DebtStatsUiState())
    val debtStatsUiState: StateFlow<DebtStatsUiState> = _debtStatsUiState.asStateFlow()

    private val _budgetStatsUiState = MutableStateFlow(BudgetStatsUiState())
    val budgetStatsUiState: StateFlow<BudgetStatsUiState> = _budgetStatsUiState.asStateFlow()

    private val _assetTrendUiState = MutableStateFlow(AssetTrendUiState())
    val assetTrendUiState: StateFlow<AssetTrendUiState> = _assetTrendUiState.asStateFlow()

    private val _cashFlowUiState = MutableStateFlow(CashFlowUiState())
    val cashFlowUiState: StateFlow<CashFlowUiState> = _cashFlowUiState.asStateFlow()

    private val _chartUiState = MutableStateFlow(ChartUiState())
    val chartUiState: StateFlow<ChartUiState> = _chartUiState.asStateFlow()

    private val _exportUiState = MutableStateFlow(ExportUiState())
    val exportUiState: StateFlow<ExportUiState> = _exportUiState.asStateFlow()

    // ==========================================
    // 事件
    // ==========================================
    
    private val _events = MutableSharedFlow<StatsEvent>()
    val events: SharedFlow<StatsEvent> = _events.asSharedFlow()

    // ==========================================
    // 初始化
    // ==========================================
    
    init {
        loadOverview()
    }

    // ==========================================
    // 主界面操作
    // ==========================================
    
    fun onMainEvent(event: StatsMainEvent) {
        when (event) {
            is StatsMainEvent.SelectTab -> {
                _mainUiState.update { it.copy(selectedTab = event.tab) }
                loadTabData(event.tab)
            }
            is StatsMainEvent.Refresh -> refreshCurrentTab()
        }
    }

    private fun loadTabData(tab: StatsTab) {
        when (tab) {
            StatsTab.OVERVIEW -> loadOverview()
            StatsTab.CATEGORY -> loadCategoryStats()
            StatsTab.TREND -> loadTrendStats()
            StatsTab.DEBT -> loadDebtStats()
            StatsTab.BUDGET -> loadBudgetStats()
            StatsTab.CASH_FLOW -> loadCashFlowStats()
        }
    }

    private fun refreshCurrentTab() {
        loadTabData(_mainUiState.value.selectedTab)
    }

    // ==========================================
    // 日期选择操作
    // ==========================================
    
    fun onDatePickerEvent(event: DatePickerEvent) {
        when (event) {
            is DatePickerEvent.SetPeriod -> {
                _datePickerUiState.update { it.copy(period = event.period) }
                loadStatsForPeriod(event.period)
            }
            is DatePickerEvent.SetYear -> {
                _datePickerUiState.update { it.copy(selectedYear = event.year) }
                loadStatsForPeriod(_datePickerUiState.value.period)
            }
            is DatePickerEvent.SetMonth -> {
                _datePickerUiState.update { it.copy(selectedMonth = event.month) }
                loadStatsForPeriod(_datePickerUiState.value.period)
            }
            is DatePickerEvent.SetQuarter -> {
                _datePickerUiState.update { it.copy(selectedQuarter = event.quarter) }
                loadStatsForPeriod(_datePickerUiState.value.period)
            }
            is DatePickerEvent.SetDateRange -> {
                _datePickerUiState.update { 
                    it.copy(startDate = event.startDate, endDate = event.endDate) 
                }
                loadStatsForPeriod(StatsPeriod.CUSTOM)
            }
        }
    }

    private fun loadStatsForPeriod(period: StatsPeriod) {
        when (period) {
            StatsPeriod.DAILY -> loadDailyStats()
            StatsPeriod.WEEKLY -> loadWeeklyStats()
            StatsPeriod.MONTHLY -> loadMonthlyStats()
            StatsPeriod.QUARTERLY -> loadQuarterlyStats()
            StatsPeriod.YEARLY -> loadYearlyStats()
            StatsPeriod.CUSTOM -> loadCustomStats()
        }
    }

    // ==========================================
    // 概览操作
    // ==========================================
    
    private fun loadOverview() {
        viewModelScope.launch(dispatchers.io) {
            _overviewUiState.update { it.copy(isLoading = true) }
            
            when (val result = getDashboardStats()) {
                is MoeResult.Success -> {
                    val stats = result.data
                    _overviewUiState.update { state ->
                        state.copy(
                            isLoading = false,
                            monthlyStats = stats.monthlyStats,
                            topCategories = stats.categoryStats ?: emptyList()
                        )
                    }
                }
                is MoeResult.Error -> {
                    _overviewUiState.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }

    // ==========================================
    // 日统计
    // ==========================================
    
    private fun loadDailyStats() {
        viewModelScope.launch(dispatchers.io) {
            val year = _datePickerUiState.value.selectedYear
            val month = _datePickerUiState.value.selectedMonth
            val startDate = LocalDate.of(year, month, 1)
            val endDate = startDate.withDayOfMonth(startDate.lengthOfMonth())
            
            _chartUiState.update { it.copy(isLoading = true) }
            
            when (val result = getDailyStats.getRange(startDate, endDate)) {
                is MoeResult.Success -> {
                    _chartUiState.update { state ->
                        state.copy(
                            isLoading = false,
                            chartData = ChartData(
                                labels = result.data.map { it.date.dayOfMonth.toString() },
                                datasets = listOf(
                                    ChartDataset(
                                        label = "支出",
                                        values = result.data.map { it.expense.toFloat() },
                                        color = "#FF6B6B",
                                        type = ChartType.BAR
                                    ),
                                    ChartDataset(
                                        label = "收入",
                                        values = result.data.map { it.income.toFloat() },
                                        color = "#4ECDC4",
                                        type = ChartType.BAR
                                    )
                                )
                            )
                        )
                    }
                }
                is MoeResult.Error -> {
                    _chartUiState.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }

    // ==========================================
    // 周统计
    // ==========================================
    
    private fun loadWeeklyStats() {
        viewModelScope.launch(dispatchers.io) {
            val year = _datePickerUiState.value.selectedYear
            val startDate = LocalDate.ofYearDay(year, 1)
            val endDate = LocalDate.ofYearDay(year, 365)
            
            _chartUiState.update { it.copy(isLoading = true) }
            
            when (val result = getWeeklyStats.getRange(startDate, endDate)) {
                is MoeResult.Success -> {
                    _chartUiState.update { state ->
                        state.copy(
                            isLoading = false,
                            chartData = ChartData(
                                labels = result.data.map { "第${result.data.indexOf(it) + 1}周" },
                                datasets = listOf(
                                    ChartDataset(
                                        label = "支出",
                                        values = result.data.map { it.totalExpense.toFloat() },
                                        color = "#FF6B6B",
                                        type = ChartType.BAR
                                    )
                                )
                            )
                        )
                    }
                }
                is MoeResult.Error -> {
                    _chartUiState.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }

    // ==========================================
    // 月统计
    // ==========================================
    
    private fun loadMonthlyStats() {
        viewModelScope.launch(dispatchers.io) {
            val year = _datePickerUiState.value.selectedYear
            
            _chartUiState.update { it.copy(isLoading = true) }
            
            when (val result = getMonthlyStats.getRange(year, 1, year, 12)) {
                is MoeResult.Success -> {
                    _chartUiState.update { state ->
                        state.copy(
                            isLoading = false,
                            chartData = ChartData(
                                labels = result.data.map { "${it.month}月" },
                                datasets = listOf(
                                    ChartDataset(
                                        label = "支出",
                                        values = result.data.map { it.totalExpense.toFloat() },
                                        color = "#FF6B6B",
                                        type = ChartType.BAR
                                    ),
                                    ChartDataset(
                                        label = "收入",
                                        values = result.data.map { it.totalIncome.toFloat() },
                                        color = "#4ECDC4",
                                        type = ChartType.BAR
                                    )
                                )
                            )
                        )
                    }
                }
                is MoeResult.Error -> {
                    _chartUiState.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }

    // ==========================================
    // 季度统计
    // ==========================================
    
    private fun loadQuarterlyStats() {
        viewModelScope.launch(dispatchers.io) {
            val year = _datePickerUiState.value.selectedYear
            val quarter = _datePickerUiState.value.selectedQuarter
            
            _chartUiState.update { it.copy(isLoading = true) }
            
            when (val result = getQuarterlyStats(year, quarter)) {
                is MoeResult.Success -> {
                    val stats = result.data
                    _chartUiState.update { state ->
                        state.copy(
                            isLoading = false,
                            chartData = ChartData(
                                labels = stats.monthlyStats.map { "${it.month}月" },
                                datasets = listOf(
                                    ChartDataset(
                                        label = "支出",
                                        values = stats.monthlyStats.map { it.totalExpense.toFloat() },
                                        color = "#FF6B6B",
                                        type = ChartType.BAR
                                    ),
                                    ChartDataset(
                                        label = "收入",
                                        values = stats.monthlyStats.map { it.totalIncome.toFloat() },
                                        color = "#4ECDC4",
                                        type = ChartType.BAR
                                    )
                                )
                            )
                        )
                    }
                }
                is MoeResult.Error -> {
                    _chartUiState.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }

    // ==========================================
    // 年统计
    // ==========================================
    
    private fun loadYearlyStats() {
        viewModelScope.launch(dispatchers.io) {
            val year = _datePickerUiState.value.selectedYear
            
            _chartUiState.update { it.copy(isLoading = true) }
            
            when (val result = getYearlyStats(year)) {
                is MoeResult.Success -> {
                    val stats = result.data
                    _chartUiState.update { state ->
                        state.copy(
                            isLoading = false,
                            chartData = ChartData(
                                labels = stats.monthlyStats.map { "${it.month}月" },
                                datasets = listOf(
                                    ChartDataset(
                                        label = "支出",
                                        values = stats.monthlyStats.map { it.totalExpense.toFloat() },
                                        color = "#FF6B6B",
                                        type = ChartType.AREA
                                    ),
                                    ChartDataset(
                                        label = "收入",
                                        values = stats.monthlyStats.map { it.totalIncome.toFloat() },
                                        color = "#4ECDC4",
                                        type = ChartType.AREA
                                    )
                                )
                            )
                        )
                    }
                }
                is MoeResult.Error -> {
                    _chartUiState.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }

    // ==========================================
    // 自定义时间统计
    // ==========================================
    
    private fun loadCustomStats() {
        viewModelScope.launch(dispatchers.io) {
            val startDate = LocalDate.parse(_datePickerUiState.value.startDate)
            val endDate = LocalDate.parse(_datePickerUiState.value.endDate)
            
            _chartUiState.update { it.copy(isLoading = true) }
            
            when (val result = getDailyStats.getRange(startDate, endDate)) {
                is MoeResult.Success -> {
                    _chartUiState.update { state ->
                        state.copy(
                            isLoading = false,
                            chartData = ChartData(
                                labels = result.data.map { it.date.toString() },
                                datasets = listOf(
                                    ChartDataset(
                                        label = "支出",
                                        values = result.data.map { it.expense.toFloat() },
                                        color = "#FF6B6B",
                                        type = ChartType.LINE
                                    )
                                )
                            )
                        )
                    }
                }
                is MoeResult.Error -> {
                    _chartUiState.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }

    // ==========================================
    // 分类统计
    // ==========================================
    
    private fun loadCategoryStats() {
        viewModelScope.launch(dispatchers.io) {
            val state = _datePickerUiState.value
            val startDate = if (state.startDate.isNotEmpty()) {
                LocalDate.parse(state.startDate)
            } else {
                LocalDate.of(state.selectedYear, state.selectedMonth, 1)
            }
            val endDate = if (state.endDate.isNotEmpty()) {
                LocalDate.parse(state.endDate)
            } else {
                startDate.withDayOfMonth(startDate.lengthOfMonth())
            }
            
            _categoryStatsUiState.update { it.copy(isLoading = true) }
            
            when (val result = getCategoryStats(startDate, endDate)) {
                is MoeResult.Success -> {
                    val totalAmount = result.data.sumOf { it.totalAmount }
                    _categoryStatsUiState.update { state ->
                        state.copy(
                            isLoading = false,
                            stats = result.data,
                            totalAmount = totalAmount
                        )
                    }
                }
                is MoeResult.Error -> {
                    _categoryStatsUiState.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }

    // ==========================================
    // 趋势统计
    // ==========================================
    
    private fun loadTrendStats() {
        viewModelScope.launch(dispatchers.io) {
            val year = _datePickerUiState.value.selectedYear
            
            _chartUiState.update { it.copy(isLoading = true) }
            
            when (val result = getMonthlyStats.getRange(year, 1, year, 12)) {
                is MoeResult.Success -> {
                    _chartUiState.update { state ->
                        state.copy(
                            isLoading = false,
                            chartData = ChartData(
                                labels = result.data.map { "${it.month}月" },
                                datasets = listOf(
                                    ChartDataset(
                                        label = "支出趋势",
                                        values = result.data.map { it.totalExpense.toFloat() },
                                        color = "#FF6B6B",
                                        type = ChartType.LINE
                                    ),
                                    ChartDataset(
                                        label = "收入趋势",
                                        values = result.data.map { it.totalIncome.toFloat() },
                                        color = "#4ECDC4",
                                        type = ChartType.LINE
                                    )
                                )
                            )
                        )
                    }
                }
                is MoeResult.Error -> {
                    _chartUiState.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }

    // ==========================================
    // 借贷统计
    // ==========================================
    
    private fun loadDebtStats() {
        viewModelScope.launch(dispatchers.io) {
            _debtStatsUiState.update { it.copy(isLoading = true) }
            
            when (val result = getDebtStats()) {
                is MoeResult.Success -> {
                    _debtStatsUiState.update { state ->
                        state.copy(isLoading = false, stats = result.data)
                    }
                }
                is MoeResult.Error -> {
                    _debtStatsUiState.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }

    // ==========================================
    // 预算统计
    // ==========================================
    
    private fun loadBudgetStats() {
        viewModelScope.launch(dispatchers.io) {
            _budgetStatsUiState.update { it.copy(isLoading = true) }
            
            when (val result = getBudgetStats.getCurrent()) {
                is MoeResult.Success -> {
                    _budgetStatsUiState.update { state ->
                        state.copy(isLoading = false, stats = result.data)
                    }
                }
                is MoeResult.Error -> {
                    _budgetStatsUiState.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }

    // ==========================================
    // 资产趋势
    // ==========================================
    
    fun loadAssetTrend(period: AssetTrendPeriod = AssetTrendPeriod.MONTH_6) {
        viewModelScope.launch(dispatchers.io) {
            _assetTrendUiState.update { it.copy(isLoading = true, selectedPeriod = period) }
            
            val result = when (period) {
                AssetTrendPeriod.MONTH_3 -> getAssetTrend.getLast6Months()
                AssetTrendPeriod.MONTH_6 -> getAssetTrend.getLast6Months()
                AssetTrendPeriod.MONTH_12 -> getAssetTrend.getLast12Months()
                AssetTrendPeriod.YEAR_3 -> getAssetTrend.getLast12Months() // TODO: 3年
            }
            
            when (result) {
                is MoeResult.Success -> {
                    _assetTrendUiState.update { state ->
                        state.copy(isLoading = false, stats = result.data)
                    }
                }
                is MoeResult.Error -> {
                    _assetTrendUiState.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }

    // ==========================================
    // 现金流统计
    // ==========================================
    
    private fun loadCashFlowStats() {
        viewModelScope.launch(dispatchers.io) {
            _cashFlowUiState.update { it.copy(isLoading = true) }
            
            when (val result = getCashFlowStats.getCurrentMonth()) {
                is MoeResult.Success -> {
                    _cashFlowUiState.update { state ->
                        state.copy(isLoading = false, stats = result.data)
                    }
                }
                is MoeResult.Error -> {
                    _cashFlowUiState.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }

    // ==========================================
    // 图表交互
    // ==========================================
    
    fun onDataPointSelected(dataPoint: DataPoint) {
        _chartUiState.update { it.copy(selectedDataPoint = dataPoint) }
        viewModelScope.launch {
            _events.emit(StatsEvent.DataPointSelected(dataPoint))
        }
    }

    fun onDataPointCleared() {
        _chartUiState.update { it.copy(selectedDataPoint = null) }
        viewModelScope.launch {
            _events.emit(StatsEvent.DataPointCleared)
        }
    }

    fun onChartTypeChanged(chartType: ChartType) {
        _chartUiState.update { it.copy(chartType = chartType) }
    }

    // ==========================================
    // 导出操作
    // ==========================================
    
    fun exportChart(filePath: String) {
        viewModelScope.launch(dispatchers.io) {
            _exportUiState.update { it.copy(isExporting = true, progress = 0f) }
            
            // TODO: 实现图表导出
            // 1. 获取图表数据
            // 2. 生成图表图片
            // 3. 保存到文件
            
            _exportUiState.update { state ->
                state.copy(
                    isExporting = false,
                    progress = 1f,
                    exportedFilePath = filePath
                )
            }
            
            viewModelScope.launch {
                _events.emit(StatsEvent.ExportCompleted(filePath))
            }
        }
    }
}

// ==========================================
// 事件定义
// ==========================================

sealed interface StatsMainEvent {
    data class SelectTab(val tab: StatsTab) : StatsMainEvent
    data object Refresh : StatsMainEvent
}

sealed interface DatePickerEvent {
    data class SetPeriod(val period: StatsPeriod) : DatePickerEvent
    data class SetYear(val year: Int) : DatePickerEvent
    data class SetMonth(val month: Int) : DatePickerEvent
    data class SetQuarter(val quarter: Int) : DatePickerEvent
    data class SetDateRange(val startDate: String, val endDate: String) : DatePickerEvent
}
