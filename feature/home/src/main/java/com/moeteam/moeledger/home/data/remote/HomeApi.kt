package com.moeteam.moeledger.home.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

// ==========================================
// Retrofit API
// ==========================================

interface HomeApi {
    
    @GET("api/v1/dashboard/summary")
    suspend fun getDashboardSummary(): DashboardSummaryResponse
    
    @GET("api/v1/dashboard/recent-transactions")
    suspend fun getRecentTransactions(
        @Query("limit") limit: Int = 10,
        @Query("offset") offset: Int = 0
    ): List<RecentTransactionResponse>
}

// ==========================================
// Response DTOs
// ==========================================

data class DashboardSummaryResponse(
    val todayIncome: String = "0",
    val todayExpense: String = "0",
    val monthIncome: String = "0",
    val monthExpense: String = "0",
    val totalAssets: String = "0",
    val totalReceivables: String = "0",
    val totalPayables: String = "0",
    val budgetUsed: String = "0",
    val budgetTotal: String = "0",
    val userName: String = ""
) {
    fun toDomain(): com.moeteam.moeledger.home.domain.model.DashboardSummary {
        return com.moeteam.moeledger.home.domain.model.DashboardSummary(
            todayIncome = todayIncome.toBigDecimalOrNull() ?: BigDecimal.ZERO,
            todayExpense = todayExpense.toBigDecimalOrNull() ?: BigDecimal.ZERO,
            monthIncome = monthIncome.toBigDecimalOrNull() ?: BigDecimal.ZERO,
            monthExpense = monthExpense.toBigDecimalOrNull() ?: BigDecimal.ZERO,
            totalAssets = totalAssets.toBigDecimalOrNull() ?: BigDecimal.ZERO,
            totalReceivables = totalReceivables.toBigDecimalOrNull() ?: BigDecimal.ZERO,
            totalPayables = totalPayables.toBigDecimalOrNull() ?: BigDecimal.ZERO,
            budgetUsed = budgetUsed.toBigDecimalOrNull() ?: BigDecimal.ZERO,
            budgetTotal = budgetTotal.toBigDecimalOrNull() ?: BigDecimal.ZERO,
            userName = userName
        )
    }
}

data class RecentTransactionResponse(
    val id: String,
    val title: String,
    val amount: String,
    val type: String,
    val categoryName: String,
    val categoryIcon: String,
    val date: String,
    val note: String? = null
) {
    fun toDomain(): com.moeteam.moeledger.home.domain.model.RecentTransaction {
        return com.moeteam.moeledger.home.domain.model.RecentTransaction(
            id = id,
            title = title,
            amount = amount.toBigDecimalOrNull() ?: BigDecimal.ZERO,
            type = when (type) {
                "INCOME" -> com.moeteam.moeledger.home.domain.model.TransactionType.INCOME
                "EXPENSE" -> com.moeteam.moeledger.home.domain.model.TransactionType.EXPENSE
                "TRANSFER" -> com.moeteam.moeledger.home.domain.model.TransactionType.TRANSFER
                else -> com.moeteam.moeledger.home.domain.model.TransactionType.EXPENSE
            },
            categoryName = categoryName,
            categoryIcon = categoryIcon,
            date = LocalDate.parse(date),
            note = note
        )
    }
}
