package com.moeteam.moeledger.debt.data.repository

import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.common.dispatcher.MoeDispatcher
import com.moeteam.moeledger.debt.data.local.dao.DebtDao
import com.moeteam.moeledger.debt.data.local.dao.RepaymentDao
import com.moeteam.moeledger.debt.data.local.dao.DebtReminderDao
import com.moeteam.moeledger.debt.data.local.entity.DebtEntity
import com.moeteam.moeledger.debt.data.local.entity.RepaymentEntity
import com.moeteam.moeledger.debt.data.local.entity.DebtReminderEntity
import com.moeteam.moeledger.debt.domain.model.Debt
import com.moeteam.moeledger.debt.domain.model.DebtType
import com.moeteam.moeledger.debt.domain.model.DebtStatus
import com.moeteam.moeledger.debt.domain.model.InterestType
import com.moeteam.moeledger.debt.domain.model.Repayment
import com.moeteam.moeledger.debt.domain.model.PaymentMethod
import com.moeteam.moeledger.debt.domain.model.DebtSummary
import com.moeteam.moeledger.debt.domain.model.MonthlyDebtStat
import com.moeteam.moeledger.debt.domain.model.CounterpartyStat
import com.moeteam.moeledger.debt.domain.repository.DebtRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

// ==========================================
// Repository Implementation
// ==========================================

class DebtRepositoryImpl @Inject constructor(
    private val debtDao: DebtDao,
    private val repaymentDao: RepaymentDao,
    private val reminderDao: DebtReminderDao,
    private val dispatchers: MoeDispatcher
) : DebtRepository {

    // ==========================================
    // 借贷记录
    // ==========================================
    
    override suspend fun getDebtById(id: String): MoeResult<Debt> =
        withContext(dispatchers.io) {
            try {
                val entity = debtDao.getById(id) ?: return@withContext MoeResult.Error("借贷记录不存在")
                MoeResult.Success(entity.toDomain())
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "获取借贷记录失败")
            }
        }

    override fun observeDebtById(id: String): Flow<Debt?> {
        return debtDao.getByIdFlow(id).map { it?.toDomain() }
    }

    override fun getAllDebts(): Flow<List<Debt>> {
        return debtDao.getAllFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getDebtsByType(type: String): Flow<List<Debt>> {
        return debtDao.getByTypeFlow(type).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getDebtsByStatus(status: String): Flow<List<Debt>> {
        return debtDao.getByStatusFlow(status).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getUnsettledDebts(): Flow<List<Debt>> {
        return debtDao.getUnsettledFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getOverdueDebts(): Flow<List<Debt>> {
        return debtDao.getOverdueFlow(LocalDate.now()).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun searchDebts(query: String): Flow<List<Debt>> {
        return debtDao.getByCounterpartyFlow(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    // ==========================================
    // 创建/更新/删除
    // ==========================================
    
    override suspend fun createDebt(debt: Debt): MoeResult<String> =
        withContext(dispatchers.io) {
            try {
                val id = UUID.randomUUID().toString()
                val entity = debt.copy(id = id).toEntity()
                debtDao.insert(entity)
                MoeResult.Success(id)
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "创建借贷失败")
            }
        }

    override suspend fun updateDebt(debt: Debt): MoeResult<Unit> =
        withContext(dispatchers.io) {
            try {
                debtDao.update(debt.toEntity())
                MoeResult.Success(Unit)
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "更新借贷失败")
            }
        }

    override suspend fun deleteDebt(id: String): MoeResult<Unit> =
        withContext(dispatchers.io) {
            try {
                debtDao.softDelete(id, Instant.now())
                MoeResult.Success(Unit)
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "删除借贷失败")
            }
        }

    // ==========================================
    // 还款
    // ==========================================
    
    override suspend fun addRepayment(repayment: Repayment): MoeResult<String> =
        withContext(dispatchers.io) {
            try {
                val id = UUID.randomUUID().toString()
                val entity = repayment.copy(id = id).toEntity()
                repaymentDao.insert(entity)
                
                // 更新借贷记录
                val debt = debtDao.getById(repayment.debtId)
                if (debt != null) {
                    val newSettledAmount = debt.settledAmount + repayment.amount
                    val newRemainingAmount = debt.amount - newSettledAmount
                    
                    debtDao.updateSettledAmount(
                        id = debt.id,
                        settledAmount = newSettledAmount,
                        remainingAmount = newRemainingAmount.max(BigDecimal.ZERO),
                        updatedAt = Instant.now()
                    )
                    
                    // 如果已结清，更新状态
                    if (newRemainingAmount <= BigDecimal.ZERO) {
                        debtDao.updateStatus(
                            id = debt.id,
                            status = "SETTLED",
                            settledDate = LocalDate.now(),
                            updatedAt = Instant.now()
                        )
                    }
                }
                
                MoeResult.Success(id)
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "还款失败")
            }
        }

    override suspend fun getRepayments(debtId: String): MoeResult<List<Repayment>> =
        withContext(dispatchers.io) {
            try {
                val entities = repaymentDao.getByDebtId(debtId)
                MoeResult.Success(entities.map { it.toDomain() })
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "获取还款记录失败")
            }
        }

    override fun observeRepayments(debtId: String): Flow<List<Repayment>> {
        return repaymentDao.getByDebtIdFlow(debtId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun deleteRepayment(id: String): MoeResult<Unit> =
        withContext(dispatchers.io) {
            try {
                repaymentDao.softDelete(id)
                MoeResult.Success(Unit)
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "删除还款记录失败")
            }
        }

    // ==========================================
    // 统计
    // ==========================================
    
    override suspend fun getDebtSummary(): MoeResult<DebtSummary> =
        withContext(dispatchers.io) {
            try {
                val totalReceivable = debtDao.getTotalByType("RECEIVABLE") ?: BigDecimal.ZERO
                val totalPayable = debtDao.getTotalByType("PAYABLE") ?: BigDecimal.ZERO
                val activeReceivable = debtDao.getActiveTotalByType("RECEIVABLE") ?: BigDecimal.ZERO
                val activePayable = debtDao.getActiveTotalByType("PAYABLE") ?: BigDecimal.ZERO
                val overdueReceivable = debtDao.getOverdueTotalByType("RECEIVABLE", LocalDate.now()) ?: BigDecimal.ZERO
                val overduePayable = debtDao.getOverdueTotalByType("PAYABLE", LocalDate.now()) ?: BigDecimal.ZERO
                val totalInterest = debtDao.getTotalInterest() ?: BigDecimal.ZERO
                
                val totalCount = debtDao.getCount()
                val receivableCount = debtDao.getCountByType("RECEIVABLE")
                val payableCount = debtDao.getCountByType("PAYABLE")
                val unsettledCount = debtDao.getUnsettledCount()
                val overdueCount = debtDao.getOverdueCount(LocalDate.now())
                
                MoeResult.Success(DebtSummary(
                    totalReceivable = totalReceivable,
                    totalPayable = totalPayable,
                    activeReceivable = activeReceivable,
                    activePayable = activePayable,
                    overdueReceivable = overdueReceivable,
                    overduePayable = overduePayable,
                    settledAmount = totalReceivable + totalPayable - activeReceivable - activePayable,
                    totalInterest = totalInterest,
                    receivableCount = receivableCount,
                    payableCount = payableCount,
                    overdueCount = overdueCount
                ))
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "获取统计失败")
            }
        }

    override suspend fun getMonthlyStats(
        startDate: LocalDate,
        endDate: LocalDate
    ): MoeResult<List<MonthlyDebtStat>> =
        withContext(dispatchers.io) {
            try {
                // TODO: 实现月度统计
                MoeResult.Success(emptyList())
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "获取月度统计失败")
            }
        }

    override suspend fun getCounterpartyStats(
        counterparty: String
    ): MoeResult<CounterpartyStat> =
        withContext(dispatchers.io) {
            try {
                val stats = debtDao.getCounterpartyStats(counterparty)
                if (stats != null) {
                    MoeResult.Success(CounterpartyStat(
                        name = stats.counterparty,
                        totalAmount = stats.total,
                        settledAmount = stats.settled,
                        remainingAmount = stats.remaining,
                        debtCount = stats.count
                    ))
                } else {
                    MoeResult.Success(CounterpartyStat(name = counterparty))
                }
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "获取对方统计失败")
            }
        }

    override suspend fun getOverdueCount(): MoeResult<Int> =
        withContext(dispatchers.io) {
            try {
                MoeResult.Success(debtDao.getOverdueCount(LocalDate.now()))
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "获取逾期数量失败")
            }
        }

    override suspend fun getUpcomingDueCount(days: Int): MoeResult<Int> =
        withContext(dispatchers.io) {
            try {
                val endDate = LocalDate.now().plusDays(days.toLong())
                val debts = debtDao.getDueSoon(LocalDate.now(), endDate)
                MoeResult.Success(debts.size)
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "获取即将到期数量失败")
            }
        }

    // ==========================================
    // 提醒
    // ==========================================
    
    override suspend fun getUpcomingReminders(days: Int): MoeResult<List<Debt>> =
        withContext(dispatchers.io) {
            try {
                val debts = debtDao.getUpcomingReminders(days)
                MoeResult.Success(debts.map { it.toDomain() })
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "获取提醒失败")
            }
        }

    override suspend fun markReminderSent(debtId: String): MoeResult<Unit> =
        withContext(dispatchers.io) {
            try {
                // TODO: 标记提醒已发送
                MoeResult.Success(Unit)
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "标记提醒失败")
            }
        }

    override suspend fun toggleReminder(debtId: String, enabled: Boolean): MoeResult<Unit> =
        withContext(dispatchers.io) {
            try {
                val debt = debtDao.getById(debtId)
                if (debt != null) {
                    debtDao.update(debt.copy(reminderEnabled = enabled))
                }
                MoeResult.Success(Unit)
            } catch (e: Exception) {
                MoeResult.Error(e.message ?: "更新提醒设置失败")
            }
        }
}

// ==========================================
// 扩展函数 - 映射
// ==========================================

private fun DebtEntity.toDomain(): Debt {
    return Debt(
        id = id,
        type = DebtType.valueOf(type),
        counterparty = counterparty,
        counterpartyPhone = counterpartyPhone,
        counterpartyAvatar = counterpartyAvatar,
        amount = amount,
        settledAmount = settledAmount,
        remainingAmount = remainingAmount,
        accountId = accountId,
        startDate = startDate,
        dueDate = dueDate,
        settledDate = settledDate,
        status = DebtStatus.valueOf(status),
        interestType = InterestType.valueOf(interestType),
        interestRate = interestRate,
        interestAmount = interestAmount,
        note = note,
        contactId = contactId,
        isRecurring = isRecurring,
        reminderEnabled = reminderEnabled,
        reminderDaysBefore = reminderDaysBefore,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

private fun Debt.toEntity(): DebtEntity {
    return DebtEntity(
        id = id,
        type = type.name,
        counterparty = counterparty,
        counterpartyPhone = counterpartyPhone,
        counterpartyAvatar = counterpartyAvatar,
        amount = amount,
        settledAmount = settledAmount,
        remainingAmount = remainingAmount,
        accountId = accountId,
        startDate = startDate,
        dueDate = dueDate,
        settledDate = settledDate,
        status = status.name,
        interestType = interestType.name,
        interestRate = interestRate,
        interestAmount = interestAmount,
        note = note,
        contactId = contactId,
        isRecurring = isRecurring,
        reminderEnabled = reminderEnabled,
        reminderDaysBefore = reminderDaysBefore,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

private fun RepaymentEntity.toDomain(): Repayment {
    return Repayment(
        id = id,
        debtId = debtId,
        amount = amount,
        principal = principal,
        interest = interest,
        paymentMethod = PaymentMethod.valueOf(paymentMethod),
        accountId = accountId,
        date = date,
        note = note,
        receiptUri = receiptUri,
        createdAt = createdAt
    )
}

private fun Repayment.toEntity(): RepaymentEntity {
    return RepaymentEntity(
        id = id,
        debtId = debtId,
        amount = amount,
        principal = principal,
        interest = interest,
        paymentMethod = paymentMethod.name,
        accountId = accountId,
        date = date,
        note = note,
        receiptUri = receiptUri,
        createdAt = createdAt
    )
}
