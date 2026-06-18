package com.moeteam.moeledger.report.pdf

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.os.Environment
import com.moeteam.moeledger.report.domain.model.*
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

// ==========================================
// PDF 生成器
// ==========================================

@Singleton
class PdfGenerator @Inject constructor(
    @ApplicationContext private val context: Context
) {
    // A4 尺寸 (像素)
    private val pageWidth = 595  // 210mm
    private val pageHeight = 842 // 297mm
    
    // 页边距
    private val marginLeft = 50f
    private val marginRight = 50f
    private val marginTop = 60f
    private val marginBottom = 60f
    
    // 画笔
    private val titlePaint = Paint().apply {
        textSize = 24f
        typeface = Typeface.DEFAULT_BOLD
        color = Color.BLACK
        isAntiAlias = true
    }
    
    private val subtitlePaint = Paint().apply {
        textSize = 18f
        typeface = Typeface.DEFAULT_BOLD
        color = Color.DKGRAY
        isAntiAlias = true
    }
    
    private val headerPaint = Paint().apply {
        textSize = 16f
        typeface = Typeface.DEFAULT_BOLD
        color = Color.BLACK
        isAntiAlias = true
    }
    
    private val bodyPaint = Paint().apply {
        textSize = 12f
        color = Color.DKGRAY
        isAntiAlias = true
    }
    
    private val smallPaint = Paint().apply {
        textSize = 10f
        color = Color.GRAY
        isAntiAlias = true
    }
    
    private val linePaint = Paint().apply {
        color = Color.LTGRAY
        strokeWidth = 1f
    }
    
    private val accentPaint = Paint().apply {
        color = Color.parseColor("#FF85A2")
        textSize = 14f
        typeface = Typeface.DEFAULT_BOLD
        isAntiAlias = true
    }
    
    /**
     * 生成 PDF 报告
     */
    fun generatePdf(
        report: FinancialReport,
        outputPath: String? = null
    ): String? {
        return try {
            val document = PdfDocument()
            
            // 生成封面
            val coverPage = generateCoverPage(report)
            document.startPage(coverPage.page)
            document.finishPage(coverPage.page)
            
            // 生成目录
            val tocPage = generateTocPage(report)
            document.startPage(tocPage.page)
            document.finishPage(tocPage.page)
            
            // 生成资产分析
            val assetPage = generateAssetAnalysisPage(report)
            document.startPage(assetPage.page)
            document.finishPage(assetPage.page)
            
            // 生成收入分析
            val incomePage = generateIncomeAnalysisPage(report)
            document.startPage(incomePage.page)
            document.finishPage(incomePage.page)
            
            // 生成支出分析
            val expensePage = generateExpenseAnalysisPage(report)
            document.startPage(expensePage.page)
            document.finishPage(expensePage.page)
            
            // 生成预算分析
            val budgetPage = generateBudgetAnalysisPage(report)
            document.startPage(budgetPage.page)
            document.finishPage(budgetPage.page)
            
            // 生成借贷分析
            val debtPage = generateDebtAnalysisPage(report)
            document.startPage(debtPage.page)
            document.finishPage(debtPage.page)
            
            // 生成 AI 点评
            val aiPage = generateAiCommentaryPage(report)
            document.startPage(aiPage.page)
            document.finishPage(aiPage.page)
            
            // 生成总结
            val summaryPage = generateSummaryPage(report)
            document.startPage(summaryPage.page)
            document.finishPage(summaryPage.page)
            
            // 保存文件
            val file = savePdf(document, outputPath)
            document.close()
            
            file?.absolutePath
        } catch (e: Exception) {
            null
        }
    }
    
    // ==========================================
    // 封面页
    // ==========================================
    
    private fun generateCoverPage(report: FinancialReport): PdfPage {
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas
        
        // 背景色
        canvas.drawColor(Color.WHITE)
        
        // 顶部装饰条
        val headerPaint = Paint().apply {
            color = Color.parseColor("#FF85A2")
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 150f, headerPaint)
        
        // 标题
        val titlePaint = Paint().apply {
            textSize = 36f
            typeface = Typeface.DEFAULT_BOLD
            color = Color.WHITE
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(report.cover.title, pageWidth / 2f, 100f, titlePaint)
        
        // 副标题
        if (report.cover.subtitle.isNotEmpty()) {
            val subtitlePaint = Paint().apply {
                textSize = 18f
                color = Color.WHITE
                isAntiAlias = true
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(report.cover.subtitle, pageWidth / 2f, 130f, subtitlePaint)
        }
        
        // 报告周期
        val periodPaint = Paint().apply {
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
            color = Color.BLACK
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(report.period, pageWidth / 2f, 300f, periodPaint)
        
        // 生成日期
        val datePaint = Paint().apply {
            textSize = 14f
            color = Color.GRAY
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        val dateFormat = SimpleDateFormat("yyyy年MM月dd日", Locale.CHINA)
        canvas.drawText(
            "生成日期: ${dateFormat.format(Date())}",
            pageWidth / 2f,
            350f,
            datePaint
        )
        
        // 底部装饰
        val bottomPaint = Paint().apply {
            color = Color.parseColor("#FF85A2")
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, pageHeight - 100f, pageWidth.toFloat(), pageHeight.toFloat(), bottomPaint)
        
        // 页脚文字
        val footerPaint = Paint().apply {
            textSize = 12f
            color = Color.WHITE
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("MoeLedger - 智能记账", pageWidth / 2f, pageHeight - 50f, footerPaint)
        
        return PdfPage(page, 1)
    }
    
    // ==========================================
    // 目录页
    // ==========================================
    
    private fun generateTocPage(report: FinancialReport): PdfPage {
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 2).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas
        
        canvas.drawColor(Color.WHITE)
        
        // 标题
        canvas.drawText("目 录", marginLeft, marginTop + 30f, titlePaint)
        
        // 分割线
        canvas.drawLine(marginLeft, marginTop + 50f, pageWidth - marginRight, marginTop + 50f, linePaint)
        
        // 目录项
        var y = marginTop + 80f
        val items = listOf(
            TocItem("1", "资产分析", 3),
            TocItem("2", "收入分析", 4),
            TocItem("3", "支出分析", 5),
            TocItem("4", "预算分析", 6),
            TocItem("5", "借贷分析", 7),
            TocItem("6", "AI 点评", 8),
            TocItem("7", "总结与建议", 9)
        )
        
        items.forEach { item ->
            val indent = if (item.level > 1) 20f else 0f
            
            // 章节号
            canvas.drawText(
                "${item.number}.",
                marginLeft + indent,
                y,
                headerPaint
            )
            
            // 章节标题
            canvas.drawText(
                item.title,
                marginLeft + indent + 30f,
                y,
                bodyPaint
            )
            
            // 页码
            canvas.drawText(
                "${item.page}",
                pageWidth - marginRight - 30f,
                y,
                bodyPaint
            )
            
            // 点线
            val textWidth = bodyPaint.measureText(item.title)
            val startX = marginLeft + indent + 30f + textWidth + 10f
            val endX = pageWidth - marginRight - 50f
            
            for (x in startX.toInt()..endX.toInt() step 10) {
                canvas.drawPoint(x.toFloat(), y, linePaint)
            }
            
            y += 35f
        }
        
        // 页脚
        drawFooter(canvas, 2)
        
        return PdfPage(page, 2)
    }
    
    // ==========================================
    // 资产分析页
    // ==========================================
    
    private fun generateAssetAnalysisPage(report: FinancialReport): PdfPage {
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 3).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas
        
        canvas.drawColor(Color.WHITE)
        
        var y = drawSectionHeader(canvas, "1. 资产分析", marginTop)
        
        // 资产概览
        y += 20f
        canvas.drawText("资产概览", marginLeft, y, subtitlePaint)
        y += 25f
        
        val asset = report.assetAnalysis
        drawKeyValue(canvas, "总资产", formatMoney(asset.totalAssets), marginLeft, y)
        y += 20f
        drawKeyValue(canvas, "总负债", formatMoney(asset.totalLiabilities), marginLeft, y)
        y += 20f
        drawKeyValue(canvas, "净资产", formatMoney(asset.netWorth), marginLeft, y)
        y += 20f
        drawKeyValue(canvas, "净资产变化", "${asset.netWorthChangePercentage}%", marginLeft, y)
        y += 35f
        
        // 资产分布
        canvas.drawText("资产分布", marginLeft, y, subtitlePaint)
        y += 25f
        
        asset.assetBreakdown.forEach { item ->
            drawBarChart(canvas, item.name, item.percentage, marginLeft, y, pageWidth - marginRight)
            y += 25f
        }
        
        y += 20f
        
        // 负债明细
        if (asset.liabilitiesBreakdown.isNotEmpty()) {
            canvas.drawText("负债明细", marginLeft, y, subtitlePaint)
            y += 25f
            
            asset.liabilitiesBreakdown.forEach { item ->
                drawKeyValue(canvas, item.name, formatMoney(item.amount), marginLeft, y)
                y += 20f
            }
        }
        
        drawFooter(canvas, 3)
        
        return PdfPage(page, 3)
    }
    
    // ==========================================
    // 收入分析页
    // ==========================================
    
    private fun generateIncomeAnalysisPage(report: FinancialReport): PdfPage {
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 4).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas
        
        canvas.drawColor(Color.WHITE)
        
        var y = drawSectionHeader(canvas, "2. 收入分析", marginTop)
        
        val income = report.incomeAnalysis
        
        y += 20f
        canvas.drawText("收入概览", marginLeft, y, subtitlePaint)
        y += 25f
        
        drawKeyValue(canvas, "总收入", formatMoney(income.totalIncome), marginLeft, y)
        y += 20f
        drawKeyValue(canvas, "月均收入", formatMoney(income.averageMonthlyIncome), marginLeft, y)
        y += 20f
        drawKeyValue(canvas, "同比增长", "${income.yearOverYearChange}%", marginLeft, y)
        y += 35f
        
        // 收入来源
        canvas.drawText("收入来源", marginLeft, y, subtitlePaint)
        y += 25f
        
        income.incomeSources.forEach { source ->
            drawKeyValue(canvas, "${source.name} (${source.percentage}%)", 
                formatMoney(source.amount), marginLeft, y)
            y += 20f
        }
        
        y += 20f
        
        // 月度趋势
        canvas.drawText("月度收入趋势", marginLeft, y, subtitlePaint)
        y += 25f
        
        if (income.monthlyTrend.isNotEmpty()) {
            drawLineChart(canvas, income.monthlyTrend.map { it.amount.toFloat() }, 
                marginLeft, y, pageWidth - marginRight, 150f)
            y += 170f
        }
        
        drawFooter(canvas, 4)
        
        return PdfPage(page, 4)
    }
    
    // ==========================================
    // 支出分析页
    // ==========================================
    
    private fun generateExpenseAnalysisPage(report: FinancialReport): PdfPage {
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 5).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas
        
        canvas.drawColor(Color.WHITE)
        
        var y = drawSectionHeader(canvas, "3. 支出分析", marginTop)
        
        val expense = report.expenseAnalysis
        
        y += 20f
        canvas.drawText("支出概览", marginLeft, y, subtitlePaint)
        y += 25f
        
        drawKeyValue(canvas, "总支出", formatMoney(expense.totalExpense), marginLeft, y)
        y += 20f
        drawKeyValue(canvas, "日均支出", formatMoney(expense.averageDailyExpense), marginLeft, y)
        y += 20f
        drawKeyValue(canvas, "支出增长率", "${expense.expenseGrowthRate}%", marginLeft, y)
        y += 35f
        
        // 分类支出
        canvas.drawText("分类支出", marginLeft, y, subtitlePaint)
        y += 25f
        
        expense.categoryBreakdown.forEach { category ->
            drawBarChart(canvas, "${category.name} (${category.percentage}%)", 
                category.percentage, marginLeft, y, pageWidth - marginRight)
            y += 25f
        }
        
        y += 20f
        
        // 最大支出
        if (expense.topExpenses.isNotEmpty()) {
            canvas.drawText("最大支出", marginLeft, y, subtitlePaint)
            y += 25f
            
            expense.topExpenses.take(5).forEach { topExpense ->
                drawKeyValue(canvas, topExpense.description, 
                    formatMoney(topExpense.amount), marginLeft, y)
                y += 20f
            }
        }
        
        drawFooter(canvas, 5)
        
        return PdfPage(page, 5)
    }
    
    // ==========================================
    // 预算分析页
    // ==========================================
    
    private fun generateBudgetAnalysisPage(report: FinancialReport): PdfPage {
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 6).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas
        
        canvas.drawColor(Color.WHITE)
        
        var y = drawSectionHeader(canvas, "4. 预算分析", marginTop)
        
        val budget = report.budgetAnalysis
        
        y += 20f
        canvas.drawText("预算执行概览", marginLeft, y, subtitlePaint)
        y += 25f
        
        drawKeyValue(canvas, "总预算", formatMoney(budget.totalBudget), marginLeft, y)
        y += 20f
        drawKeyValue(canvas, "已使用", formatMoney(budget.totalSpent), marginLeft, y)
        y += 20f
        drawKeyValue(canvas, "剩余", formatMoney(budget.budgetSavings), marginLeft, y)
        y += 20f
        drawKeyValue(canvas, "执行率", "${budget.budgetUsage}%", marginLeft, y)
        y += 35f
        
        // 分类预算
        canvas.drawText("分类预算执行", marginLeft, y, subtitlePaint)
        y += 25f
        
        budget.categoryBudgets.forEach { category ->
            val statusText = when (category.status) {
                "ON_TRACK" -> "正常"
                "NEAR_LIMIT" -> "接近上限"
                "OVER_BUDGET" -> "超支"
                else -> ""
            }
            drawKeyValue(canvas, 
                "${category.categoryName} ($statusText)", 
                "${formatMoney(category.spent)} / ${formatMoney(category.budget)}", 
                marginLeft, y)
            y += 20f
        }
        
        drawFooter(canvas, 6)
        
        return PdfPage(page, 6)
    }
    
    // ==========================================
    // 借贷分析页
    // ==========================================
    
    private fun generateDebtAnalysisPage(report: FinancialReport): PdfPage {
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 7).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas
        
        canvas.drawColor(Color.WHITE)
        
        var y = drawSectionHeader(canvas, "5. 借贷分析", marginTop)
        
        val debt = report.debtAnalysis
        
        y += 20f
        canvas.drawText("借贷概览", marginLeft, y, subtitlePaint)
        y += 25f
        
        drawKeyValue(canvas, "应收款项", formatMoney(debt.totalReceivable), marginLeft, y)
        y += 20f
        drawKeyValue(canvas, "应付款项", formatMoney(debt.totalPayable), marginLeft, y)
        y += 20f
        drawKeyValue(canvas, "净负债", formatMoney(debt.netDebt), marginLeft, y)
        y += 20f
        drawKeyValue(canvas, "债务收入比", "${debt.debtToIncomeRatio}%", marginLeft, y)
        y += 35f
        
        // 应收明细
        if (debt.receivableDetails.isNotEmpty()) {
            canvas.drawText("应收明细", marginLeft, y, subtitlePaint)
            y += 25f
            
            debt.receivableDetails.forEach { detail ->
                drawKeyValue(canvas, detail.counterparty, 
                    formatMoney(detail.amount), marginLeft, y)
                y += 20f
            }
            y += 15f
        }
        
        // 应付明细
        if (debt.payableDetails.isNotEmpty()) {
            canvas.drawText("应付明细", marginLeft, y, subtitlePaint)
            y += 25f
            
            debt.payableDetails.forEach { detail ->
                drawKeyValue(canvas, detail.counterparty, 
                    formatMoney(detail.amount), marginLeft, y)
                y += 20f
            }
        }
        
        drawFooter(canvas, 7)
        
        return PdfPage(page, 7)
    }
    
    // ==========================================
    // AI 点评页
    // ==========================================
    
    private fun generateAiCommentaryPage(report: FinancialReport): PdfPage {
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 8).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas
        
        canvas.drawColor(Color.WHITE)
        
        var y = drawSectionHeader(canvas, "6. AI 智能点评", marginTop)
        
        val ai = report.aiCommentary
        
        // 综合评分
        y += 30f
        val scorePaint = Paint().apply {
            textSize = 48f
            typeface = Typeface.DEFAULT_BOLD
            color = Color.parseColor("#FF85A2")
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("${ai.score}", pageWidth / 2f, y, scorePaint)
        
        val scoreLabelPaint = Paint().apply {
            textSize = 14f
            color = Color.GRAY
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("综合财务健康评分", pageWidth / 2f, y + 25f, scoreLabelPaint)
        y += 60f
        
        // 总体评估
        canvas.drawText("总体评估", marginLeft, y, subtitlePaint)
        y += 25f
        y = drawWrappedText(canvas, ai.overallAssessment, marginLeft, y, pageWidth - marginLeft - marginRight)
        y += 20f
        
        // 优点
        if (ai.strengths.isNotEmpty()) {
            canvas.drawText("优点", marginLeft, y, subtitlePaint)
            y += 25f
            
            ai.strengths.forEach { strength ->
                canvas.drawText("• $strength", marginLeft + 10f, y, bodyPaint)
                y += 20f
            }
            y += 15f
        }
        
        // 待改进
        if (ai.weaknesses.isNotEmpty()) {
            canvas.drawText("待改进", marginLeft, y, subtitlePaint)
            y += 25f
            
            ai.weaknesses.forEach { weakness ->
                canvas.drawText("• $weakness", marginLeft + 10f, y, bodyPaint)
                y += 20f
            }
            y += 15f
        }
        
        // 建议
        if (ai.recommendations.isNotEmpty()) {
            canvas.drawText("建议", marginLeft, y, subtitlePaint)
            y += 25f
            
            ai.recommendations.forEach { recommendation ->
                y = drawWrappedText(canvas, "• $recommendation", marginLeft + 10f, y, 
                    pageWidth - marginLeft - marginRight - 10f)
                y += 10f
            }
        }
        
        drawFooter(canvas, 8)
        
        return PdfPage(page, 8)
    }
    
    // ==========================================
    // 总结页
    // ==========================================
    
    private fun generateSummaryPage(report: FinancialReport): PdfPage {
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 9).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas
        
        canvas.drawColor(Color.WHITE)
        
        var y = drawSectionHeader(canvas, "7. 总结与建议", marginTop)
        
        val summary = report.summary
        
        // 关键指标
        y += 20f
        canvas.drawText("关键指标", marginLeft, y, subtitlePaint)
        y += 25f
        
        summary.keyMetrics.forEach { metric ->
            val changeText = metric.change?.let { " ($it)" } ?: ""
            drawKeyValue(canvas, metric.name, "${metric.value}$changeText", marginLeft, y)
            y += 20f
        }
        y += 20f
        
        // 成就
        if (summary.achievements.isNotEmpty()) {
            canvas.drawText("成就", marginLeft, y, subtitlePaint)
            y += 25f
            
            summary.achievements.forEach { achievement ->
                canvas.drawText("✓ $achievement", marginLeft + 10f, y, bodyPaint)
                y += 20f
            }
            y += 15f
        }
        
        // 待改进
        if (summary.areasForImprovement.isNotEmpty()) {
            canvas.drawText("待改进领域", marginLeft, y, subtitlePaint)
            y += 25f
            
            summary.areasForImprovement.forEach { area ->
                canvas.drawText("△ $area", marginLeft + 10f, y, bodyPaint)
                y += 20f
            }
            y += 15f
        }
        
        // 下期目标
        if (summary.nextPeriodGoals.isNotEmpty()) {
            canvas.drawText("下期目标", marginLeft, y, subtitlePaint)
            y += 25f
            
            summary.nextPeriodGoals.forEach { goal ->
                canvas.drawText("→ $goal", marginLeft + 10f, y, bodyPaint)
                y += 20f
            }
        }
        
        // 免责声明
        y = pageHeight - marginBottom - 80f
        val disclaimerPaint = Paint().apply {
            textSize = 8f
            color = Color.GRAY
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "本报告由 MoeLedger 自动生成，仅供参考。",
            pageWidth / 2f,
            y,
            disclaimerPaint
        )
        canvas.drawText(
            "财务决策请结合实际情况谨慎判断。",
            pageWidth / 2f,
            y + 12f,
            disclaimerPaint
        )
        
        drawFooter(canvas, 9)
        
        return PdfPage(page, 9)
    }
    
    // ==========================================
    // 辅助方法
    // ==========================================
    
    private fun drawSectionHeader(canvas: Canvas, title: String, y: Float): Float {
        // 标题背景
        val bgPaint = Paint().apply {
            color = Color.parseColor("#FFF0F3")
            style = Paint.Style.FILL
        }
        canvas.drawRect(marginLeft - 10f, y - 5f, pageWidth - marginRight + 10f, y + 35f, bgPaint)
        
        // 标题
        canvas.drawText(title, marginLeft, y + 25f, titlePaint)
        
        // 分割线
        val linePaint = Paint().apply {
            color = Color.parseColor("#FF85A2")
            strokeWidth = 2f
        }
        canvas.drawLine(marginLeft, y + 40f, pageWidth - marginRight, y + 40f, linePaint)
        
        return y + 55f
    }
    
    private fun drawKeyValue(canvas: Canvas, key: String, value: String, x: Float, y: Float) {
        canvas.drawText(key, x, y, bodyPaint)
        canvas.drawText(value, pageWidth - marginRight - 10f, y, 
            Paint().apply { 
                textSize = 12f
                color = Color.BLACK
                typeface = Typeface.DEFAULT_BOLD
                isAntiAlias = true
                textAlign = Paint.Align.RIGHT
            })
    }
    
    private fun drawBarChart(canvas: Canvas, label: String, percentage: Float, 
        x: Float, y: Float, maxWidth: Float) {
        canvas.drawText(label, x, y, smallPaint)
        
        val barY = y + 15f
        val barHeight = 12f
        val barWidth = (maxWidth - x - 60f) * (percentage / 100f)
        
        // 背景条
        val bgPaint = Paint().apply {
            color = Color.parseColor("#F0F0F0")
            style = Paint.Style.FILL
        }
        canvas.drawRect(x, barY, maxWidth - 50f, barY + barHeight, bgPaint)
        
        // 数据条
        val dataPaint = Paint().apply {
            color = Color.parseColor("#FF85A2")
            style = Paint.Style.FILL
        }
        canvas.drawRect(x, barY, x + barWidth, barY + barHeight, dataPaint)
        
        // 百分比
        canvas.drawText("${percentage.toInt()}%", maxWidth - 45f, y, smallPaint)
    }
    
    private fun drawLineChart(canvas: Canvas, values: List<Float>, 
        x: Float, y: Float, width: Float, height: Float) {
        if (values.isEmpty()) return
        
        val maxValue = values.maxOrNull() ?: 1f
        val stepX = width / (values.size - 1).coerceAtLeast(1)
        
        val linePaint = Paint().apply {
            color = Color.parseColor("#FF85A2")
            strokeWidth = 2f
            style = Paint.Style.STROKE
            isAntiAlias = true
        }
        
        val pointPaint = Paint().apply {
            color = Color.parseColor("#FF85A2")
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        
        val path = Path()
        
        values.forEachIndexed { index, value ->
            val pointX = x + index * stepX
            val pointY = y + height - (value / maxValue) * height
            
            if (index == 0) {
                path.moveTo(pointX, pointY)
            } else {
                path.lineTo(pointX, pointY)
            }
            
            canvas.drawCircle(pointX, pointY, 4f, pointPaint)
        }
        
        canvas.drawPath(path, linePaint)
    }
    
    private fun drawWrappedText(canvas: Canvas, text: String, x: Float, y: Float, maxWidth: Float): Float {
        val words = text.toCharArray()
        var currentLine = ""
        var currentY = y
        val lineHeight = 18f
        
        for (char in words) {
            val testLine = currentLine + char
            val textWidth = bodyPaint.measureText(testLine)
            
            if (textWidth > maxWidth) {
                canvas.drawText(currentLine, x, currentY, bodyPaint)
                currentLine = char.toString()
                currentY += lineHeight
            } else {
                currentLine = testLine
            }
        }
        
        if (currentLine.isNotEmpty()) {
            canvas.drawText(currentLine, x, currentY, bodyPaint)
            currentY += lineHeight
        }
        
        return currentY
    }
    
    private fun drawFooter(canvas: Canvas, pageNumber: Int) {
        val footerY = pageHeight - 30f
        
        // 分割线
        canvas.drawLine(marginLeft, footerY - 15f, pageWidth - marginRight, footerY - 15f, linePaint)
        
        // 页码
        canvas.drawText("第 $pageNumber 页", marginLeft, footerY, smallPaint)
        
        // 页脚
        canvas.drawText("MoeLedger", pageWidth - marginRight - 50f, footerY, smallPaint)
    }
    
    private fun formatMoney(amount: BigDecimal): String {
        return "¥${amount.toPlainString()}"
    }
    
    private fun savePdf(document: PdfDocument, outputPath: String?): File? {
        return try {
            val directory = File(
                context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),
                "reports"
            )
            if (!directory.exists()) {
                directory.mkdirs()
            }
            
            val file = if (outputPath != null) {
                File(outputPath)
            } else {
                val dateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                File(directory, "report_${dateFormat.format(Date())}.pdf")
            }
            
            FileOutputStream(file).use { out ->
                document.writeTo(out)
            }
            
            file
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * 获取报告文件目录
     */
    fun getReportDirectory(): File {
        val directory = File(
            context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),
            "reports"
        )
        if (!directory.exists()) {
            directory.mkdirs()
        }
        return directory
    }
    
    /**
     * 删除旧报告文件
     */
    fun cleanupOldReports(maxAgeDays: Int = 30) {
        val directory = getReportDirectory()
        val cutoffTime = System.currentTimeMillis() - maxAgeDays * 24 * 60 * 60 * 1000L
        
        directory.listFiles()?.forEach { file ->
            if (file.name.endsWith(".pdf") && file.lastModified() < cutoffTime) {
                file.delete()
            }
        }
    }
}

// ==========================================
// PDF 页面数据类
// ==========================================

data class PdfPage(
    val page: PdfDocument.Page,
    val pageNumber: Int
)
