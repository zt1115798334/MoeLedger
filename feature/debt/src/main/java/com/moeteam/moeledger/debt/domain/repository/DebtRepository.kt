package com.moeteam.moeledger.debt.domain.repository

import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.debt.domain.model.Debt
import com.moeteam.moeledger.debt.domain.model.DebtSummary
import com.moeteam.moeledger.debt.domain.model.Repayment
import com.moeteam.moeledger.debt.domain.model.MonthlyDebtStat
import com.moeteam.moeledger.debt.domain.model.CounterpartyStat
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.time.LocalDate

// ==========================================
// Repository Interface
// ==========================================

interface DebtRepository {

    // ==========================================
    // 借贷记录
    // ==========================================
    
    suspend fun getDebtById(id: String): MoeResult<Debt>
    
    fun observeDebtById(id: String): Flow<Debt?>
    
    fun getAllDebts(): Flow<List<Debt>>
    
    fun getDebtsByType(type: String): Flow<List<Debt>>
    
    fun getDebtsByStatus(status: String): Flow<List<Debt>>
    
    fun getUnsettledDebts(): Flow<List<Debt>>
    
    fun getOverdueDebts(): Flow<List<Debt>>
    
    fun searchDebts(query: String): Flow<List<Debt>>

    // ==========================================
    // 创建/更新/删除
    // ==========================================
    
    suspend fun createDebt(debt: Debt): MoeResult<String>
    
    suspend fun updateDebt(debt: Debt): MoeResult<Unit>
    
    suspend fun deleteDebt(id: String): MoeResult<Unit>

    // ==========================================
    // 还款
    // ==========================================
    
    suspend fun addRepayment(repayment: Repayment): MoeResult<String>
    
    suspend fun getRepayments(debtId: String): MoeResult<List<Repayment>>
    
    fun observeRepayments(debtId: String): Flow<List<Repayment>>
    
    suspend fun deleteRepayment(id: String): MoeResult<Unit>

    // ==========================================
    // 统计
    // ==========================================
    
    suspend fun getDebtSummary(): MoeResult<DebtSummary>
    
    suspend fun getMonthlyStats(
        startDate: LocalDate, 
        endDate: LocalDate
    ): MoeResult<List<MonthlyDebtStat>>
    
    suspend fun getCounterpartyStats(
        counterparty: String
    ): MoeResult<CounterpartyStat>
    
    suspend fun getOverdueCount(): MoeResult<Int>
    
    suspend fun getUpcomingDueCount(days: Int): MoeResult<Int>

    // ==========================================
    // 提醒
    // ==========================================
    
    suspend fun getUpcomingReminders(days: Int): MoeResult<List<Debt>>
    
    suspend fun markReminderSent(debtId: String): MoeResult<Unit>
    
    suspend fun toggleReminder(debtId: String, enabled: Boolean): MoeResult<Unit>
}
