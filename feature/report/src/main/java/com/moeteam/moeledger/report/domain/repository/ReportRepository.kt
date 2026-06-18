package com.moeteam.moeledger.report.domain.repository

import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.report.domain.model.*

// ==========================================
// Repository Interface
// ==========================================

interface ReportRepository {

    // ==========================================
    // 报告生成
    // ==========================================
    
    suspend fun generateReportData(config: ReportConfig): MoeResult<FinancialReport>

    // ==========================================
    // 报告管理
    // ==========================================
    
    suspend fun getReportHistory(type: ReportType? = null): MoeResult<List<FinancialReport>>
    
    suspend fun getReport(id: String): MoeResult<FinancialReport>
    
    suspend fun saveReport(report: FinancialReport): MoeResult<Unit>
    
    suspend fun deleteReport(id: String): MoeResult<Unit>

    // ==========================================
    // 数据获取
    // ==========================================
    
    suspend fun getAssetData(year: Int, month: Int? = null): MoeResult<AssetAnalysis>
    
    suspend fun getIncomeData(year: Int, month: Int? = null): MoeResult<IncomeAnalysis>
    
    suspend fun getExpenseData(year: Int, month: Int? = null): MoeResult<ExpenseAnalysis>
    
    suspend fun getBudgetData(year: Int, month: Int? = null): MoeResult<BudgetAnalysis>
    
    suspend fun getDebtData(): MoeResult<DebtAnalysis>
    
    suspend fun getAiCommentary(report: FinancialReport): MoeResult<AiCommentary>
}
