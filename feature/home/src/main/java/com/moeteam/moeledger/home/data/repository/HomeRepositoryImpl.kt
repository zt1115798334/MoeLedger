package com.moeteam.moeledger.home.data.repository

import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.common.dispatcher.MoeDispatcher
import com.moeteam.moeledger.home.data.local.DashboardCacheDao
import com.moeteam.moeledger.home.data.local.DashboardCacheEntity
import com.moeteam.moeledger.home.data.remote.HomeApi
import com.moeteam.moeledger.home.domain.model.DashboardSummary
import com.moeteam.moeledger.home.domain.model.RecentTransaction
import com.moeteam.moeledger.home.domain.repository.HomeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject

// ==========================================
// Repository Implementation
// ==========================================

class HomeRepositoryImpl @Inject constructor(
    private val api: HomeApi,
    private val cacheDao: DashboardCacheDao,
    private val dispatchers: MoeDispatcher
) : HomeRepository {
    
    override suspend fun getDashboardSummary(): MoeResult<DashboardSummary> =
        withContext(dispatchers.io) {
            try {
                // 尝试从缓存获取
                val today = LocalDate.now()
                val cache = cacheDao.getCacheByDate(today).map { it?.toDomain() }.first()
                
                if (cache != null) {
                    return@withContext MoeResult.Success(cache)
                }
                
                // 从网络获取
                val response = api.getDashboardSummary()
                val summary = response.toDomain()
                
                // 保存到缓存
                cacheDao.insertCache(summary.toCacheEntity())
                
                MoeResult.Success(summary)
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "获取数据失败")
            }
        }
    
    override fun observeDashboardSummary(): Flow<DashboardSummary> {
        return cacheDao.getLatestCache().map { entity ->
            entity?.toDomain() ?: DashboardSummary()
        }
    }
    
    override suspend fun getRecentTransactions(
        limit: Int,
        offset: Int
    ): MoeResult<List<RecentTransaction>> =
        withContext(dispatchers.io) {
            try {
                val response = api.getRecentTransactions(limit, offset)
                MoeResult.Success(response.map { it.toDomain() })
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "获取交易记录失败")
            }
        }
    
    override suspend fun refreshDashboard(): MoeResult<DashboardSummary> =
        withContext(dispatchers.io) {
            try {
                val response = api.getDashboardSummary()
                val summary = response.toDomain()
                
                // 更新缓存
                cacheDao.insertCache(summary.toCacheEntity())
                
                MoeResult.Success(summary)
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "刷新数据失败")
            }
        }
}

// ==========================================
// 扩展函数 - 映射
// ==========================================

private fun DashboardCacheEntity.toDomain(): DashboardSummary {
    return DashboardSummary(
        todayIncome = todayIncome,
        todayExpense = todayExpense,
        monthIncome = monthIncome,
        monthExpense = monthExpense,
        totalAssets = totalAssets,
        totalReceivables = totalReceivables,
        totalPayables = totalPayables,
        budgetUsed = budgetUsed,
        budgetTotal = budgetTotal,
        budgetPercentage = if (budgetTotal > BigDecimal.ZERO) {
            (budgetUsed / budgetTotal * BigDecimal(100)).toFloat()
        } else 0f,
        userName = userName
    )
}

private fun DashboardSummary.toCacheEntity(): DashboardCacheEntity {
    return DashboardCacheEntity(
        date = LocalDate.now(),
        todayIncome = todayIncome,
        todayExpense = todayExpense,
        monthIncome = monthIncome,
        monthExpense = monthExpense,
        totalAssets = totalAssets,
        totalReceivables = totalReceivables,
        totalPayables = totalPayables,
        budgetUsed = budgetUsed,
        budgetTotal = budgetTotal,
        userName = userName,
        updatedAt = Instant.now()
    )
}
