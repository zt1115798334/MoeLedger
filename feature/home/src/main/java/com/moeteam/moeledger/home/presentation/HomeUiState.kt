package com.moeteam.moeledger.home.presentation

import java.math.BigDecimal
import java.time.LocalDate

// ==========================================
// UiState
// ==========================================

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(val data: HomeData) : HomeUiState
    data class Error(val message: String?) : HomeUiState
}

data class HomeData(
    // 今日收支
    val todayIncome: BigDecimal = BigDecimal.ZERO,
    val todayExpense: BigDecimal = BigDecimal.ZERO,
    val todayBalance: BigDecimal = BigDecimal.ZERO,

    // 本月收支
    val monthIncome: BigDecimal = BigDecimal.ZERO,
    val monthExpense: BigDecimal = BigDecimal.ZERO,
    val monthBalance: BigDecimal = BigDecimal.ZERO,

    // 资产总额
    val totalAssets: BigDecimal = BigDecimal.ZERO,

    // 债权总额
    val totalReceivables: BigDecimal = BigDecimal.ZERO,

    // 债务总额
    val totalPayables: BigDecimal = BigDecimal.ZERO,

    // 预算进度
    val budgetUsed: BigDecimal = BigDecimal.ZERO,
    val budgetTotal: BigDecimal = BigDecimal.ZERO,
    val budgetPercentage: Float = 0f,
    val budgetAlert: Boolean = false,

    // 最近交易
    val recentTransactions: List<RecentTransaction> = emptyList(),

    // 用户名称
    val userName: String = ""
)

data class RecentTransaction(
    val id: String,
    val title: String,
    val amount: BigDecimal,
    val type: TransactionType,
    val categoryName: String,
    val categoryIcon: String,
    val date: LocalDate,
    val note: String? = null
)

enum class TransactionType {
    INCOME, EXPENSE, TRANSFER
}
