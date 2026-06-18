package com.moeteam.moeledger.home.presentation

// ==========================================
// Event
// ==========================================

sealed interface HomeEvent {
    data object Refresh : HomeEvent
    data object LoadMore : HomeEvent
    data class NavigateToTransaction(val id: String) : HomeEvent
    data class NavigateToTransactionList(val type: TransactionType? = null) : HomeEvent
    data object NavigateToAddTransaction : HomeEvent
    data object NavigateToBudget : HomeEvent
    data object NavigateToAssets : HomeEvent
    data object NavigateToReceivables : HomeEvent
    data object NavigateToPayables : HomeEvent
    data object NavigateToAiAnalysis : HomeEvent
    data object NavigateToCategoryReport : HomeEvent
    data class ShowError(val message: String) : HomeEvent
    data class ShowToast(val message: String) : HomeEvent
}
