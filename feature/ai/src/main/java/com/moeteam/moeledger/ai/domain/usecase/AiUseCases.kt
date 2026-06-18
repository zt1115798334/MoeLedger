package com.moeteam.moeledger.ai.domain.usecase

import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.ai.domain.model.*
import com.moeteam.moeledger.ai.domain.repository.AiRepository
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import javax.inject.Inject

// ==========================================
// 分析 UseCases
// ==========================================

class AnalyzeSpendingHabitUseCase @Inject constructor(
    private val repository: AiRepository
) {
    suspend operator fun invoke(
        startDate: String,
        endDate: String,
        provider: AiProvider? = null
    ): MoeResult<AiAnalysis> {
        val transactions = repository.prepareTransactionsData(startDate, endDate)
            .getOrElse { return MoeResult.Error(it) }
        
        return repository.analyze(
            type = AnalysisType.SPENDING_HABIT,
            params = mapOf(
                "transactions" to transactions,
                "period" to "$startDate ~ $endDate"
            ),
            provider = provider
        )
    }
}

class AnalyzeCategoryUseCase @Inject constructor(
    private val repository: AiRepository
) {
    suspend operator fun invoke(
        startDate: String,
        endDate: String,
        provider: AiProvider? = null
    ): MoeResult<AiAnalysis> {
        val transactions = repository.prepareTransactionsData(startDate, endDate)
            .getOrElse { return MoeResult.Error(it) }
        
        return repository.analyze(
            type = AnalysisType.CATEGORY_ANALYSIS,
            params = mapOf(
                "transactions" to transactions,
                "period" to "$startDate ~ $endDate"
            ),
            provider = provider
        )
    }
}

class DetectAbnormalUseCase @Inject constructor(
    private val repository: AiRepository
) {
    suspend operator fun invoke(
        startDate: String,
        endDate: String,
        provider: AiProvider? = null
    ): MoeResult<AiAnalysis> {
        val transactions = repository.prepareTransactionsData(startDate, endDate)
            .getOrElse { return MoeResult.Error(it) }
        
        return repository.analyze(
            type = AnalysisType.ABNORMAL_DETECTION,
            params = mapOf(
                "transactions" to transactions,
                "averageSpending" to "待计算"
            ),
            provider = provider
        )
    }
}

class GenerateMonthlySummaryUseCase @Inject constructor(
    private val repository: AiRepository
) {
    suspend operator fun invoke(
        year: Int,
        month: Int,
        provider: AiProvider? = null
    ): MoeResult<AiAnalysis> {
        val startDate = "$year-${month.toString().padStart(2, '0')}-01"
        val endDate = "$year-${month.toString().padStart(2, '0')}-31"
        
        val transactions = repository.prepareTransactionsData(startDate, endDate)
            .getOrElse { return MoeResult.Error(it) }
        
        val income = repository.prepareIncomeData(startDate, endDate)
            .getOrElse { return MoeResult.Error(it) }
        
        return repository.analyze(
            type = AnalysisType.MONTHLY_SUMMARY,
            params = mapOf(
                "year" to year.toString(),
                "month" to month.toString(),
                "transactions" to transactions,
                "income" to income
            ),
            provider = provider
        )
    }
}

class GenerateYearlySummaryUseCase @Inject constructor(
    private val repository: AiRepository
) {
    suspend operator fun invoke(
        year: Int,
        provider: AiProvider? = null
    ): MoeResult<AiAnalysis> {
        val startDate = "$year-01-01"
        val endDate = "$year-12-31"
        
        val transactions = repository.prepareTransactionsData(startDate, endDate)
            .getOrElse { return MoeResult.Error(it) }
        
        val income = repository.prepareIncomeData(startDate, endDate)
            .getOrElse { return MoeResult.Error(it) }
        
        return repository.analyze(
            type = AnalysisType.YEARLY_SUMMARY,
            params = mapOf(
                "year" to year.toString(),
                "monthlyData" to income,
                "transactions" to transactions
            ),
            provider = provider
        )
    }
}

class GetBudgetSuggestionUseCase @Inject constructor(
    private val repository: AiRepository
) {
    suspend operator fun invoke(
        provider: AiProvider? = null
    ): MoeResult<AiAnalysis> {
        val budgetData = repository.prepareBudgetData()
            .getOrElse { return MoeResult.Error(it) }
        
        val transactions = repository.prepareTransactionsData(
            LocalDate.now().minusMonths(1).toString(),
            LocalDate.now().toString()
        ).getOrElse { return MoeResult.Error(it) }
        
        val income = repository.prepareIncomeData(
            LocalDate.now().minusMonths(1).toString(),
            LocalDate.now().toString()
        ).getOrElse { return MoeResult.Error(it) }
        
        return repository.analyze(
            type = AnalysisType.BUDGET_SUGGESTION,
            params = mapOf(
                "currentBudget" to budgetData,
                "spendingData" to transactions,
                "income" to income
            ),
            provider = provider
        )
    }
}

class AnalyzeDebtRiskUseCase @Inject constructor(
    private val repository: AiRepository
) {
    suspend operator fun invoke(
        provider: AiProvider? = null
    ): MoeResult<AiAnalysis> {
        val debtData = repository.prepareDebtData()
            .getOrElse { return MoeResult.Error(it) }
        
        val income = repository.prepareIncomeData(
            LocalDate.now().minusMonths(1).toString(),
            LocalDate.now().toString()
        ).getOrElse { return MoeResult.Error(it) }
        
        val assetData = repository.prepareAssetData()
            .getOrElse { return MoeResult.Error(it) }
        
        return repository.analyze(
            type = AnalysisType.DEBT_RISK,
            params = mapOf(
                "debts" to debtData,
                "income" to income,
                "assets" to assetData
            ),
            provider = provider
        )
    }
}

class GetAssetHealthScoreUseCase @Inject constructor(
    private val repository: AiRepository
) {
    suspend operator fun invoke(
        provider: AiProvider? = null
    ): MoeResult<AiAnalysis> {
        val assetData = repository.prepareAssetData()
            .getOrElse { return MoeResult.Error(it) }
        
        val debtData = repository.prepareDebtData()
            .getOrElse { return MoeResult.Error(it) }
        
        val income = repository.prepareIncomeData(
            LocalDate.now().minusMonths(1).toString(),
            LocalDate.now().toString()
        ).getOrElse { return MoeResult.Error(it) }
        
        val spending = repository.prepareTransactionsData(
            LocalDate.now().minusMonths(1).toString(),
            LocalDate.now().toString()
        ).getOrElse { return MoeResult.Error(it) }
        
        return repository.analyze(
            type = AnalysisType.ASSET_HEALTH,
            params = mapOf(
                "assets" to assetData,
                "debts" to debtData,
                "income" to income,
                "spending" to spending
            ),
            provider = provider
        )
    }
}

class ChatWithAiUseCase @Inject constructor(
    private val repository: AiRepository
) {
    suspend operator fun invoke(
        message: String,
        context: String? = null,
        provider: AiProvider? = null
    ): MoeResult<String> {
        return repository.chat(message, context, provider)
    }
}

// ==========================================
// 记录管理 UseCases
// ==========================================

class GetAnalysisHistoryUseCase @Inject constructor(
    private val repository: AiRepository
) {
    operator fun invoke(): Flow<List<AiAnalysis>> {
        return repository.getAnalysisHistory()
    }
}

class GetAnalysisByTypeUseCase @Inject constructor(
    private val repository: AiRepository
) {
    operator fun invoke(type: AnalysisType): Flow<List<AiAnalysis>> {
        return repository.getAnalysisByType(type)
    }
}

class GetFavoriteAnalysesUseCase @Inject constructor(
    private val repository: AiRepository
) {
    operator fun invoke(): Flow<List<AiAnalysis>> {
        return repository.getFavoriteAnalyses()
    }
}

class ToggleFavoriteUseCase @Inject constructor(
    private val repository: AiRepository
) {
    suspend operator fun invoke(id: String): MoeResult<Unit> {
        return repository.toggleFavorite(id)
    }
}

class DeleteAnalysisUseCase @Inject constructor(
    private val repository: AiRepository
) {
    suspend operator fun invoke(id: String): MoeResult<Unit> {
        return repository.deleteAnalysis(id)
    }
}

// ==========================================
// 配置管理 UseCases
// ==========================================

class SaveAiConfigUseCase @Inject constructor(
    private val repository: AiRepository
) {
    suspend operator fun invoke(config: AiConfig): MoeResult<Unit> {
        return repository.saveAiConfig(config)
    }
}

class GetAiConfigUseCase @Inject constructor(
    private val repository: AiRepository
) {
    suspend operator fun invoke(provider: AiProvider): AiConfig? {
        return repository.getAiConfig(provider)
    }
}

class TestAiConnectionUseCase @Inject constructor(
    private val repository: AiRepository
) {
    suspend operator fun invoke(provider: AiProvider): MoeResult<Boolean> {
        return repository.testConnection(provider)
    }
}

class SetDefaultProviderUseCase @Inject constructor(
    private val repository: AiRepository
) {
    suspend operator fun invoke(provider: AiProvider): MoeResult<Unit> {
        return repository.setDefaultProvider(provider)
    }
}

class GetDefaultProviderUseCase @Inject constructor(
    private val repository: AiRepository
) {
    suspend operator fun invoke(): AiProvider? {
        return repository.getDefaultProvider()
    }
}
