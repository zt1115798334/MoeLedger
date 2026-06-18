package com.moeteam.moeledger.report.domain.usecase

import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.report.domain.model.*
import com.moeteam.moeledger.report.domain.repository.ReportRepository
import com.moeteam.moeledger.report.pdf.PdfGenerator
import javax.inject.Inject

// ==========================================
// 生成报告 UseCase
// ==========================================

class GenerateReportUseCase @Inject constructor(
    private val repository: ReportRepository,
    private val pdfGenerator: PdfGenerator
) {
    suspend operator fun invoke(config: ReportConfig): MoeResult<FinancialReport> {
        // 1. 获取报告数据
        val report = repository.generateReportData(config)
        if (report is MoeResult.Error) {
            return MoeResult.Error(report.message)
        }
        
        val reportData = (report as MoeResult.Success).data
        
        // 2. 生成 PDF
        val pdfPath = pdfGenerator.generatePdf(reportData)
        
        // 3. 返回完整报告
        return MoeResult.Success(
            reportData.copy(
                status = ReportStatus.COMPLETED,
                filePath = pdfPath
            )
        )
    }
}

// ==========================================
// 获取报告历史 UseCase
// ==========================================

class GetReportHistoryUseCase @Inject constructor(
    private val repository: ReportRepository
) {
    suspend operator fun invoke(type: ReportType? = null): MoeResult<List<FinancialReport>> {
        return repository.getReportHistory(type)
    }
}

// ==========================================
// 获取报告详情 UseCase
// ==========================================

class GetReportUseCase @Inject constructor(
    private val repository: ReportRepository
) {
    suspend operator fun invoke(id: String): MoeResult<FinancialReport> {
        return repository.getReport(id)
    }
}

// ==========================================
// 删除报告 UseCase
// ==========================================

class DeleteReportUseCase @Inject constructor(
    private val repository: ReportRepository
) {
    suspend operator fun invoke(id: String): MoeResult<Unit> {
        return repository.deleteReport(id)
    }
}

// ==========================================
// 分享报告 UseCase
// ==========================================

class ShareReportUseCase @Inject constructor(
    private val repository: ReportRepository
) {
    suspend operator fun invoke(report: FinancialReport): MoeResult<ShareConfig> {
        val filePath = report.filePath ?: return MoeResult.Error("报告文件不存在")
        return MoeResult.Success(ShareConfig(
            filePath = filePath,
            title = "${report.title} - ${report.period}"
        ))
    }
}

// ==========================================
// 打印报告 UseCase
// ==========================================

class PrintReportUseCase @Inject constructor(
    private val repository: ReportRepository
) {
    suspend operator fun invoke(report: FinancialReport): MoeResult<String> {
        val filePath = report.filePath ?: return MoeResult.Error("报告文件不存在")
        return MoeResult.Success(filePath)
    }
}
