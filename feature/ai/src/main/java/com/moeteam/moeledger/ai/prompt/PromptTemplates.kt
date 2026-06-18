package com.moeteam.moeledger.ai.prompt

import com.moeteam.moeledger.ai.domain.model.AnalysisType
import java.math.BigDecimal

// ==========================================
// Prompt 模板管理器
// ==========================================

object PromptTemplates {

    // ==========================================
    // 系统提示
    // ==========================================
    
    const val SYSTEM_PROMPT = """
你是一个专业的个人财务分析AI助手。你的任务是帮助用户分析消费习惯、提供财务建议、识别异常消费等。

请遵循以下原则：
1. 使用简洁、易懂的语言
2. 提供具体、可操作的建议
3. 用数据支撑你的分析
4. 保持客观、专业的态度
5. 注意保护用户隐私

回复格式要求：
- 使用结构化的格式
- 包含关键数据和百分比
- 提供具体的改进建议
- 使用适当的图表描述（文字描述）
"""

    // ==========================================
    // 消费习惯分析
    // ==========================================
    
    fun spendingHabitPrompt(
        transactions: String,
        period: String
    ): String {
        return """
请分析以下${period}的消费数据，提供消费习惯分析报告。

消费数据：
$transactions

请从以下维度进行分析：
1. 消费概览（总支出、日均支出、周均支出）
2. 消费模式（工作日vs周末、消费高峰时段）
3. 固定支出vs可变支出
4. 消费趋势（上升/下降/稳定）
5. 主要消费类别分析
6. 消费建议

请以JSON格式返回，包含以下字段：
{
    "totalSpent": 总支出金额,
    "averageDaily": 日均支出,
    "averageWeekly": 周均支出,
    "averageMonthly": 月均支出,
    "spendingPattern": {
        "peakDay": "消费高峰日",
        "peakHour": "消费高峰时段",
        "weekdayVsWeekend": 工作日消费占比,
        "regularExpenses": ["固定支出列表"],
        "irregularExpenses": ["不固定支出列表"]
    },
    "insights": [
        {
            "category": "分类",
            "title": "洞察标题",
            "description": "详细描述",
            "impact": "HIGH/MEDIUM/LOW"
        }
    ],
    "recommendations": [
        {
            "category": "分类",
            "title": "建议标题",
            "description": "详细描述",
            "priority": "HIGH/MEDIUM/LOW",
            "potentialSaving": 节省金额
        }
    ]
}
"""
    }

    // ==========================================
    // 分类分析
    // ==========================================
    
    fun categoryAnalysisPrompt(
        transactions: String,
        period: String
    ): String {
        return """
请分析以下${period}的消费分类数据。

消费数据：
$transactions

请从以下维度进行分析：
1. 各分类支出占比
2. 分类支出趋势
3. 与上期对比
4. 主要消费商户
5. 分类消费建议

请以JSON格式返回：
{
    "categories": [
        {
            "categoryName": "分类名称",
            "totalSpent": 总支出,
            "percentage": 占比百分比,
            "transactionCount": 交易次数,
            "averagePerDay": 日均支出,
            "topMerchants": [
                {
                    "merchantName": "商户名",
                    "amount": 金额,
                    "count": 次数
                }
            ],
            "comparison": {
                "previousPeriod": 上期金额,
                "change": 变化金额,
                "changePercentage": 变化百分比
            }
        }
    ],
    "insights": [...],
    "recommendations": [...]
}
"""
    }

    // ==========================================
    // 异常消费检测
    // ==========================================
    
    fun abnormalDetectionPrompt(
        transactions: String,
        averageSpending: String
    ): String {
        return """
请分析以下消费数据，检测是否存在异常消费。

消费数据：
$transactions

平均消费水平：
$averageSpending

请检测以下类型的异常：
1. 大额消费（超过平均值2倍以上）
2. 异常时间消费（深夜、凌晨等）
3. 异常频率消费（短时间内多次消费）
4. 新商户消费（首次出现的商户）
5. 分类突增（某分类消费突然增加）

请以JSON格式返回：
{
    "anomalies": [
        {
            "type": "LARGE_AMOUNT/UNUSUAL_TIME/UNUSUAL_FREQUENCY/NEW_MERCHANT/CATEGORY_SPIKE",
            "description": "异常描述",
            "amount": 异常金额,
            "expectedAmount": 预期金额,
            "deviation": 偏差百分比,
            "date": "日期",
            "merchant": "商户名",
            "severity": "HIGH/MEDIUM/LOW"
        }
    ],
    "riskScore": 风险评分0-100,
    "insights": [...]
}
"""
    }

    // ==========================================
    // 月度总结
    // ==========================================
    
    fun monthlySummaryPrompt(
        year: Int,
        month: Int,
        transactions: String,
        income: String,
        previousMonthData: String? = null
    ): String {
        return """
请生成${year}年${month}月的财务月度总结报告。

本月交易数据：
$transactions

本月收入：
$income

${if (previousMonthData != null) "上月数据：\n$previousMonthData" else ""}

请从以下维度进行总结：
1. 收支概览（总收入、总支出、净储蓄）
2. 储蓄率分析
3. 各分类支出分析
4. 每日消费趋势
5. 与上月对比
6. 本月亮点和问题
7. 下月建议
8. 综合评分（0-100）

请以JSON格式返回：
{
    "totalIncome": 总收入,
    "totalExpense": 总支出,
    "netSavings": 净储蓄,
    "savingsRate": 储蓄率,
    "categoryBreakdown": [...],
    "dailyTrend": [...],
    "highlights": ["亮点列表"],
    "insights": [...],
    "recommendations": [...],
    "score": 综合评分
}
"""
    }

    // ==========================================
    // 年度总结
    // ==========================================
    
    fun yearlySummaryPrompt(
        year: Int,
        monthlyData: String,
        transactions: String
    ): String {
        return """
请生成${year}年的财务年度总结报告。

月度汇总数据：
$monthlyData

年度交易数据：
$transactions

请从以下维度进行总结：
1. 年度收支概览
2. 月度趋势分析
3. 各分类年度支出
4. 年度大额支出
5. 年度成就（如储蓄目标达成等）
6. 年度问题和不足
7. 下一年度建议
8. 综合评分

请以JSON格式返回：
{
    "totalIncome": 年度总收入,
    "totalExpense": 年度总支出,
    "totalSavings": 年度总储蓄,
    "savingsRate": 储蓄率,
    "monthlyTrends": [...],
    "categoryBreakdown": [...],
    "topExpenses": [...],
    "achievements": [...],
    "insights": [...],
    "recommendations": [...],
    "score": 综合评分
}
"""
    }

    // ==========================================
    // 预算建议
    // ==========================================
    
    fun budgetSuggestionPrompt(
        currentBudget: String,
        spendingData: String,
        income: String
    ): String {
        return """
请根据用户的消费数据和收入情况，提供预算建议。

当前预算设置：
$currentBudget

消费数据：
$spendingData

收入情况：
$income

请从以下维度提供建议：
1. 总预算建议
2. 各分类预算建议
3. 预算调整理由
4. 节省潜力分析
5. 预算执行建议

请以JSON格式返回：
{
    "totalBudget": 建议总预算,
    "currentSpending": 当前支出,
    "remaining": 剩余预算,
    "suggestions": [
        {
            "categoryName": "分类名称",
            "suggestedAmount": 建议金额,
            "currentAmount": 当前金额,
            "reason": "建议理由",
            "priority": "HIGH/MEDIUM/LOW"
        }
    ],
    "insights": [...],
    "recommendations": [...]
}
"""
    }

    // ==========================================
    // 债务风险分析
    // ==========================================
    
    fun debtRiskPrompt(
        debts: String,
        income: String,
        assets: String
    ): String {
        return """
请分析用户的债务风险状况。

债务数据：
$debts

收入情况：
$income

资产数据：
$assets

请从以下维度进行分析：
1. 债务收入比
2. 各债务风险评估
3. 利息支出分析
4. 还款能力评估
5. 债务优化建议
6. 整体风险评分

请以JSON格式返回：
{
    "overallRisk": "LOW/MEDIUM/HIGH/CRITICAL",
    "riskScore": 风险评分0-100,
    "totalDebt": 总债务,
    "monthlyIncome": 月收入,
    "debtToIncomeRatio": 债务收入比,
    "debtDetails": [
        {
            "type": "债务类型",
            "amount": 金额,
            "interestRate": 利率,
            "monthlyPayment": 月还款额,
            "riskLevel": "LOW/MEDIUM/HIGH/CRITICAL",
            "suggestion": "建议"
        }
    ],
    "insights": [...],
    "recommendations": [...]
}
"""
    }

    // ==========================================
    // 资产健康评分
    // ==========================================
    
    fun assetHealthPrompt(
        assets: String,
        debts: String,
        income: String,
        spending: String
    ): String {
        return """
请评估用户的资产健康状况。

资产数据：
$assets

债务数据：
$debts

收入情况：
$income

消费数据：
$spending

请从以下维度进行评估：
1. 流动性（现金及等价物）
2. 分散度（资产配置多样性）
3. 增长性（资产增值潜力）
4. 稳定性（资产波动性）
5. 整体健康评分

请以JSON格式返回：
{
    "overallScore": 综合评分0-100,
    "liquidityScore": 流动性评分,
    "diversificationScore": 分散度评分,
    "growthScore": 增长性评分,
    "stabilityScore": 稳定性评分,
    "totalAssets": 总资产,
    "netWorth": 净资产,
    "assetBreakdown": [
        {
            "type": "资产类型",
            "amount": 金额,
            "percentage": 占比,
            "trend": "UP/DOWN/STABLE"
        }
    ],
    "insights": [...],
    "recommendations": [...]
}
"""
    }

    // ==========================================
    // 通用建议
    // ==========================================
    
    fun generalAdvicePrompt(
        userData: String,
        question: String
    ): String {
        return """
用户数据：
$userData

用户问题：
$question

请基于用户的财务数据，提供专业的回答和建议。
"""
    }

    // ==========================================
    // 获取 Prompt
    // ==========================================
    
    fun getPrompt(
        type: AnalysisType,
        params: Map<String, String>
    ): String {
        return when (type) {
            AnalysisType.SPENDING_HABIT -> spendingHabitPrompt(
                transactions = params["transactions"] ?: "",
                period = params["period"] ?: "本月"
            )
            AnalysisType.CATEGORY_ANALYSIS -> categoryAnalysisPrompt(
                transactions = params["transactions"] ?: "",
                period = params["period"] ?: "本月"
            )
            AnalysisType.ABNORMAL_DETECTION -> abnormalDetectionPrompt(
                transactions = params["transactions"] ?: "",
                averageSpending = params["averageSpending"] ?: "无数据"
            )
            AnalysisType.MONTHLY_SUMMARY -> monthlySummaryPrompt(
                year = params["year"]?.toIntOrNull() ?: 2024,
                month = params["month"]?.toIntOrNull() ?: 1,
                transactions = params["transactions"] ?: "",
                income = params["income"] ?: "无数据",
                previousMonthData = params["previousMonthData"]
            )
            AnalysisType.YEARLY_SUMMARY -> yearlySummaryPrompt(
                year = params["year"]?.toIntOrNull() ?: 2024,
                monthlyData = params["monthlyData"] ?: "",
                transactions = params["transactions"] ?: ""
            )
            AnalysisType.BUDGET_SUGGESTION -> budgetSuggestionPrompt(
                currentBudget = params["currentBudget"] ?: "无预算设置",
                spendingData = params["spendingData"] ?: "",
                income = params["income"] ?: "无数据"
            )
            AnalysisType.DEBT_RISK -> debtRiskPrompt(
                debts = params["debts"] ?: "无债务",
                income = params["income"] ?: "无数据",
                assets = params["assets"] ?: "无数据"
            )
            AnalysisType.ASSET_HEALTH -> assetHealthPrompt(
                assets = params["assets"] ?: "无数据",
                debts = params["debts"] ?: "无债务",
                income = params["income"] ?: "无数据",
                spending = params["spending"] ?: "无数据"
            )
            AnalysisType.GENERAL_ADVICE -> generalAdvicePrompt(
                userData = params["userData"] ?: "",
                question = params["question"] ?: ""
            )
        }
    }
}
