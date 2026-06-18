package com.moeteam.moeledger.home.domain.repository

import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.home.domain.model.DashboardSummary
import com.moeteam.moeledger.home.domain.model.RecentTransaction
import kotlinx.coroutines.flow.Flow

// ==========================================
// Repository Interface
// ==========================================

interface HomeRepository {
    
    /**
     * 获取仪表盘摘要数据
     */
    suspend fun getDashboardSummary(): MoeResult<DashboardSummary>
    
    /**
     * 观察仪表盘数据变化
     */
    fun observeDashboardSummary(): Flow<DashboardSummary>
    
    /**
     * 获取最近交易
     */
    suspend fun getRecentTransactions(
        limit: Int = 10,
        offset: Int = 0
    ): MoeResult<List<RecentTransaction>>
    
    /**
     * 刷新数据
     */
    suspend fun refreshDashboard(): MoeResult<DashboardSummary>
}
