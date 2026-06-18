package com.moeteam.moeledger.home.domain.usecase

import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.home.domain.model.DashboardSummary
import com.moeteam.moeledger.home.domain.repository.HomeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

// ==========================================
// UseCases
// ==========================================

/**
 * 获取仪表盘数据
 */
class GetDashboardUseCase @Inject constructor(
    private val repository: HomeRepository
) {
    suspend operator fun invoke(): MoeResult<DashboardSummary> {
        return repository.getDashboardSummary()
    }
    
    fun observe(): Flow<DashboardSummary> {
        return repository.observeDashboardSummary()
    }
}

/**
 * 获取最近交易
 */
class GetRecentTransactionsUseCase @Inject constructor(
    private val repository: HomeRepository
) {
    suspend operator fun invoke(
        params: Params = Params()
    ): MoeResult<List<com.moeteam.moeledger.home.domain.model.RecentTransaction>> {
        return repository.getRecentTransactions(
            limit = params.limit,
            offset = params.offset
        )
    }
    
    data class Params(
        val limit: Int = 10,
        val offset: Int = 0
    )
}

/**
 * 刷新仪表盘
 */
class RefreshDashboardUseCase @Inject constructor(
    private val repository: HomeRepository
) {
    suspend operator fun invoke(): MoeResult<DashboardSummary> {
        return repository.refreshDashboard()
    }
}
