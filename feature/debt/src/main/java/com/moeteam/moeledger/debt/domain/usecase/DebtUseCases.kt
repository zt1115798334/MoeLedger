package com.moeteam.moeledger.debt.domain.usecase

import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.debt.domain.model.Debt
import com.moeteam.moeledger.debt.domain.model.DebtSummary
import com.moeteam.moeledger.debt.domain.model.Repayment
import com.moeteam.moeledger.debt.domain.model.MonthlyDebtStat
import com.moeteam.moeledger.debt.domain.model.CounterpartyStat
import com.moeteam.moeledger.debt.domain.model.DebtType
import com.moeteam.moeledger.debt.domain.model.DebtStatus
import com.moeteam.moeledger.debt.domain.model.InterestType
import com.moeteam.moeledger.debt.domain.model.PaymentMethod
import com.moeteam.moeledger.debt.domain.repository.DebtRepository
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

// ==========================================
// 获取借贷记录 UseCase
// ==========================================

class GetDebtUseCase @Inject constructor(
    private val repository: DebtRepository
) {
    suspend operator fun invoke(id: String): MoeResult<Debt> {
        return repository.getDebtById(id)
    }
    
    fun observe(id: String): Flow<Debt?> {
        return repository.observeDebtById(id)
    }
}

// ==========================================
// 获取借贷列表 UseCase
// ==========================================

class GetDebtsUseCase @Inject constructor(
    private val repository: DebtRepository
) {
    operator fun invoke(type: String? = null): Flow<List<Debt>> {
        return when (type) {
            null -> repository.getAllDebts()
            else -> repository.getDebtsByType(type)
        }
    }
    
    fun getUnsettled(): Flow<List<Debt>> {
        return repository.getUnsettledDebts()
    }
    
    fun getOverdue(): Flow<List<Debt>> {
        return repository.getOverdueDebts()
    }
    
    fun search(query: String): Flow<List<Debt>> {
        return repository.searchDebts(query)
    }
}

// ==========================================
// 创建借贷 UseCase
// ==========================================

class CreateDebtUseCase @Inject constructor(
    private val repository: DebtRepository
) {
    suspend operator fun invoke(params: Params): MoeResult<String> {
        // 业务校验
        if (params.amount <= BigDecimal.ZERO) {
            return MoeResult.Error("金额必须大于0")
        }
        
        if (params.counterparty.isBlank()) {
            return MoeResult.Error("请输入对方姓名")
        }
        
        if (params.accountId.isBlank()) {
            return MoeResult.Error("请选择账户")
        }
        
        if (params.interestType != InterestType.NONE && params.interestRate < BigDecimal.ZERO) {
            return MoeResult.Error("利率不能为负数")
        }
        
        val debt = Debt(
            id = UUID.randomUUID().toString(),
            type = params.type,
            counterparty = params.counterparty,
            counterpartyPhone = params.counterpartyPhone,
            amount = params.amount,
            remainingAmount = params.amount,
            accountId = params.accountId,
            startDate = params.startDate,
            dueDate = params.dueDate,
            interestType = params.interestType,
            interestRate = params.interestRate,
            interestAmount = params.interestAmount,
            note = params.note,
            reminderEnabled = params.reminderEnabled,
            reminderDaysBefore = params.reminderDaysBefore
        )
        
        return repository.createDebt(debt)
    }
    
    data class Params(
        val type: DebtType,
        val counterparty: String,
        val counterpartyPhone: String? = null,
        val amount: BigDecimal,
        val accountId: String,
        val startDate: LocalDate = LocalDate.now(),
        val dueDate: LocalDate? = null,
        val interestType: InterestType = InterestType.NONE,
        val interestRate: BigDecimal = BigDecimal.ZERO,
        val interestAmount: BigDecimal = BigDecimal.ZERO,
        val note: String = "",
        val reminderEnabled: Boolean = true,
        val reminderDaysBefore: Int = 3
    )
}

// ==========================================
// 更新借贷 UseCase
// ==========================================

class UpdateDebtUseCase @Inject constructor(
    private val repository: DebtRepository
) {
    suspend operator fun invoke(debt: Debt): MoeResult<Unit> {
        if (debt.amount <= BigDecimal.ZERO) {
            return MoeResult.Error("金额必须大于0")
        }
        
        return repository.updateDebt(debt)
    }
}

// ==========================================
// 删除借贷 UseCase
// ==========================================

class DeleteDebtUseCase @Inject constructor(
    private val repository: DebtRepository
) {
    suspend operator fun invoke(id: String): MoeResult<Unit> {
        return repository.deleteDebt(id)
    }
}

// ==========================================
// 还款 UseCase
// ==========================================

class AddRepaymentUseCase @Inject constructor(
    private val repository: DebtRepository
) {
    suspend operator fun invoke(params: Params): MoeResult<String> {
        // 业务校验
        if (params.amount <= BigDecimal.ZERO) {
            return MoeResult.Error("还款金额必须大于0")
        }
        
        // 获取借贷记录
        val debtResult = repository.getDebtById(params.debtId)
        if (debtResult is MoeResult.Error) {
            return MoeResult.Error("借贷记录不存在")
        }
        
        val debt = (debtResult as MoeResult.Success).data
        
        // 检查是否已结清
        if (debt.status == DebtStatus.SETTLED) {
            return MoeResult.Error("该借贷已结清")
        }
        
        // 检查还款金额是否超过剩余金额
        if (params.amount > debt.remainingAmount) {
            return MoeResult.Error("还款金额不能超过剩余金额 ¥${debt.remainingAmount}")
        }
        
        // 计算本金和利息
        var principal = params.amount
        var interest = BigDecimal.ZERO
        
        if (debt.interestType != InterestType.NONE && debt.interestRate > BigDecimal.ZERO) {
            val accruedInterest = debt.calculateInterest()
            if (accruedInterest > BigDecimal.ZERO) {
                interest = params.amount.min(accruedInterest)
                principal = params.amount - interest
            }
        }
        
        val repayment = Repayment(
            id = UUID.randomUUID().toString(),
            debtId = params.debtId,
            amount = params.amount,
            principal = principal,
            interest = interest,
            paymentMethod = params.paymentMethod,
            accountId = params.accountId,
            date = params.date,
            note = params.note
        )
        
        return repository.addRepayment(repayment)
    }
    
    data class Params(
        val debtId: String,
        val amount: BigDecimal,
        val paymentMethod: PaymentMethod = PaymentMethod.CASH,
        val accountId: String,
        val date: LocalDate = LocalDate.now(),
        val note: String = ""
    )
}

// ==========================================
// 获取还款记录 UseCase
// ==========================================

class GetRepaymentsUseCase @Inject constructor(
    private val repository: DebtRepository
) {
    suspend operator fun invoke(debtId: String): MoeResult<List<Repayment>> {
        return repository.getRepayments(debtId)
    }
    
    fun observe(debtId: String): Flow<List<Repayment>> {
        return repository.observeRepayments(debtId)
    }
}

// ==========================================
// 删除还款记录 UseCase
// ==========================================

class DeleteRepaymentUseCase @Inject constructor(
    private val repository: DebtRepository
) {
    suspend operator fun invoke(id: String): MoeResult<Unit> {
        return repository.deleteRepayment(id)
    }
}

// ==========================================
// 获取统计 UseCase
// ==========================================

class GetDebtSummaryUseCase @Inject constructor(
    private val repository: DebtRepository
) {
    suspend operator fun invoke(): MoeResult<DebtSummary> {
        return repository.getDebtSummary()
    }
}

class GetMonthlyStatsUseCase @Inject constructor(
    private val repository: DebtRepository
) {
    suspend operator fun invoke(
        startDate: LocalDate,
        endDate: LocalDate
    ): MoeResult<List<MonthlyDebtStat>> {
        return repository.getMonthlyStats(startDate, endDate)
    }
}

class GetCounterpartyStatsUseCase @Inject constructor(
    private val repository: DebtRepository
) {
    suspend operator fun invoke(counterparty: String): MoeResult<CounterpartyStat> {
        return repository.getCounterpartyStats(counterparty)
    }
}

class GetOverdueCountUseCase @Inject constructor(
    private val repository: DebtRepository
) {
    suspend operator fun invoke(): MoeResult<Int> {
        return repository.getOverdueCount()
    }
}

// ==========================================
// 提醒相关 UseCase
// ==========================================

class GetUpcomingRemindersUseCase @Inject constructor(
    private val repository: DebtRepository
) {
    suspend operator fun invoke(days: Int = 7): MoeResult<List<Debt>> {
        return repository.getUpcomingReminders(days)
    }
}

class MarkReminderSentUseCase @Inject constructor(
    private val repository: DebtRepository
) {
    suspend operator fun invoke(debtId: String): MoeResult<Unit> {
        return repository.markReminderSent(debtId)
    }
}

class ToggleReminderUseCase @Inject constructor(
    private val repository: DebtRepository
) {
    suspend operator fun invoke(debtId: String, enabled: Boolean): MoeResult<Unit> {
        return repository.toggleReminder(debtId, enabled)
    }
}
