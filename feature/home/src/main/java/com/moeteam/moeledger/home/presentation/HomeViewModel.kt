package com.moeteam.moeledger.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moeteam.moeledger.domain.usecase.GetDashboardUseCase
import com.moeteam.moeledger.domain.usecase.GetRecentTransactionsUseCase
import com.moeteam.moeledger.domain.usecase.GetMonthlyOverviewUseCase
import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.common.dispatcher.MoeDispatcher
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// ==========================================
// ViewModel
// ==========================================

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getDashboard: GetDashboardUseCase,
    private val getRecentTransactions: GetRecentTransactionsUseCase,
    private val getMonthlyOverview: GetMonthlyOverviewUseCase,
    private val dispatchers: MoeDispatcher
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<HomeEvent>()
    val events: SharedFlow<HomeEvent> = _events.asSharedFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init {
        loadData()
        observeData()
    }

    fun onEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.Refresh -> refresh()
            is HomeEvent.LoadMore -> loadMore()
            is HomeEvent.NavigateToTransaction -> navigateToTransaction(event.id)
            is HomeEvent.NavigateToTransactionList -> navigateToTransactionList(event.type)
            is HomeEvent.NavigateToAddTransaction -> navigateToAddTransaction()
            is HomeEvent.NavigateToBudget -> navigateToBudget()
            is HomeEvent.NavigateToAssets -> navigateToAssets()
            is HomeEvent.NavigateToReceivables -> navigateToReceivables()
            is HomeEvent.NavigateToPayables -> navigateToPayables()
            is HomeEvent.NavigateToAiAnalysis -> navigateToAiAnalysis()
            is HomeEvent.NavigateToCategoryReport -> navigateToCategoryReport()
            is HomeEvent.ShowError -> showError(event.message)
            is HomeEvent.ShowToast -> showToast(event.message)
        }
    }

    private fun loadData() {
        viewModelScope.launch(dispatchers.io) {
            _uiState.value = HomeUiState.Loading
            
            try {
                val dashboardResult = getDashboard()
                val recentResult = getRecentTransactions(GetRecentTransactionsUseCase.Params(limit = 10))
                
                when {
                    dashboardResult is MoeResult.Success && recentResult is MoeResult.Success -> {
                        _uiState.value = HomeUiState.Success(
                            data = HomeData(
                                todayIncome = dashboardResult.data.todayIncome,
                                todayExpense = dashboardResult.data.todayExpense,
                                todayBalance = dashboardResult.data.todayIncome - dashboardResult.data.todayExpense,
                                monthIncome = dashboardResult.data.monthIncome,
                                monthExpense = dashboardResult.data.monthExpense,
                                monthBalance = dashboardResult.data.monthIncome - dashboardResult.data.monthExpense,
                                totalAssets = dashboardResult.data.totalAssets,
                                totalReceivables = dashboardResult.data.totalReceivables,
                                totalPayables = dashboardResult.data.totalPayables,
                                budgetUsed = dashboardResult.data.budgetUsed,
                                budgetTotal = dashboardResult.data.budgetTotal,
                                budgetPercentage = if (dashboardResult.data.budgetTotal > BigDecimal.ZERO) {
                                    (dashboardResult.data.budgetUsed / dashboardResult.data.budgetTotal * BigDecimal(100)).toFloat()
                                } else 0f,
                                budgetAlert = dashboardResult.data.budgetPercentage >= 80f,
                                recentTransactions = recentResult.data,
                                userName = dashboardResult.data.userName
                            )
                        )
                    }
                    dashboardResult is MoeResult.Error -> {
                        _uiState.value = HomeUiState.Error(dashboardResult.message)
                    }
                    recentResult is MoeResult.Error -> {
                        _uiState.value = HomeUiState.Error(recentResult.message)
                    }
                }
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(e.message)
            }
        }
    }

    private fun observeData() {
        combine(
            getDashboard.observe(),
            getRecentTransactions.observe()
        ) { dashboard, recent ->
            // 更新 UI 状态
        }.catch { e ->
            _events.emit(HomeEvent.ShowError(e.message ?: "数据加载失败"))
        }.launchIn(viewModelScope)
    }

    private fun refresh() {
        _isRefreshing.value = true
        viewModelScope.launch(dispatchers.io) {
            loadData()
            _isRefreshing.value = false
        }
    }

    private fun loadMore() {
        viewModelScope.launch(dispatchers.io) {
            val currentData = (_uiState.value as? HomeUiState.Success)?.data ?: return@launch
            
            getRecentTransactions(GetRecentTransactionsUseCase.Params(
                limit = 10,
                offset = currentData.recentTransactions.size
            )).onEach { result ->
                when (result) {
                    is MoeResult.Success -> {
                        _uiState.update { state ->
                            (state as? HomeUiState.Success)?.copy(
                                data = state.data.copy(
                                    recentTransactions = state.data.recentTransactions + result.data
                                )
                            ) ?: state
                        }
                    }
                    is MoeResult.Error -> {
                        _events.emit(HomeEvent.ShowError(result.message))
                    }
                }
            }.launchIn(viewModelScope)
        }
    }

    private fun navigateToTransaction(id: String) {
        viewModelScope.launch {
            _events.emit(HomeEvent.NavigateToTransaction(id))
        }
    }

    private fun navigateToTransactionList(type: TransactionType?) {
        viewModelScope.launch {
            _events.emit(HomeEvent.NavigateToTransactionList(type))
        }
    }

    private fun navigateToAddTransaction() {
        viewModelScope.launch {
            _events.emit(HomeEvent.NavigateToAddTransaction)
        }
    }

    private fun navigateToBudget() {
        viewModelScope.launch {
            _events.emit(HomeEvent.NavigateToBudget)
        }
    }

    private fun navigateToAssets() {
        viewModelScope.launch {
            _events.emit(HomeEvent.NavigateToAssets)
        }
    }

    private fun navigateToReceivables() {
        viewModelScope.launch {
            _events.emit(HomeEvent.NavigateToReceivables)
        }
    }

    private fun navigateToPayables() {
        viewModelScope.launch {
            _events.emit(HomeEvent.NavigateToPayables)
        }
    }

    private fun navigateToAiAnalysis() {
        viewModelScope.launch {
            _events.emit(HomeEvent.NavigateToAiAnalysis)
        }
    }

    private fun navigateToCategoryReport() {
        viewModelScope.launch {
            _events.emit(HomeEvent.NavigateToCategoryReport)
        }
    }

    private fun showError(message: String) {
        viewModelScope.launch {
            _events.emit(HomeEvent.ShowError(message))
        }
    }

    private fun showToast(message: String) {
        viewModelScope.launch {
            _events.emit(HomeEvent.ShowToast(message))
        }
    }
}
