package com.moeteam.moeledger.home.domain.model

import java.math.BigDecimal
import java.time.LocalDate

// ==========================================
// Domain Models
// ==========================================

data class DashboardSummary(
    // 今日收支
    val todayIncome: BigDecimal = BigDecimal.ZERO,
    val todayExpense: BigDecimal = BigDecimal.ZERO,
    
    // 本月收支
    val monthIncome: BigDecimal = BigDecimal.ZERO,
    val monthExpense: BigDecimal = BigDecimal.ZERO,
    
    // 资产总额
    val totalAssets: BigDecimal = BigDecimal.ZERO,
    
    // 债权总额
    val totalReceivables: BigDecimal = BigDecimal.ZERO,
    
    // 债务总额
    val totalPayables: BigDecimal = BigDecimal.ZERO,
    
    // 预算
    val budgetUsed: BigDecimal = BigDecimal.ZERO,
    val budgetTotal: BigDecimal = BigDecimal.ZERO,
    val budgetPercentage: Float = 0f,
    
    // 用户
    val userName: String = "",
    
    // 最近交易
    val recentTransactions: List<RecentTransaction> = emptyList()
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
