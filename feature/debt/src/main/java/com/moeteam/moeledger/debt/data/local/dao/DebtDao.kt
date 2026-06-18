package com.moeteam.moeledger.debt.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.moeteam.moeledger.debt.data.local.entity.DebtEntity
import com.moeteam.moeledger.debt.data.local.entity.RepaymentEntity
import com.moeteam.moeledger.debt.data.local.entity.DebtReminderEntity
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.time.LocalDate

// ==========================================
// 借贷 DAO
// ==========================================

@Dao
interface DebtDao {

    // ==========================================
    // 查询
    // ==========================================
    
    @Query("SELECT * FROM debts WHERE id = :id AND is_deleted = 0")
    suspend fun getById(id: String): DebtEntity?

    @Query("SELECT * FROM debts WHERE id = :id AND is_deleted = 0")
    fun getByIdFlow(id: String): Flow<DebtEntity?>

    @Query("""
        SELECT * FROM debts 
        WHERE is_deleted = 0 
        ORDER BY created_at DESC
    """)
    fun getAllFlow(): Flow<List<DebtEntity>>

    @Query("""
        SELECT * FROM debts 
        WHERE type = :type AND is_deleted = 0 
        ORDER BY created_at DESC
    """)
    fun getByTypeFlow(type: String): Flow<List<DebtEntity>>

    @Query("""
        SELECT * FROM debts 
        WHERE status = :status AND is_deleted = 0 
        ORDER BY created_at DESC
    """)
    fun getByStatusFlow(status: String): Flow<List<DebtEntity>>

    @Query("""
        SELECT * FROM debts 
        WHERE counterparty LIKE '%' || :counterparty || '%' 
        AND is_deleted = 0 
        ORDER BY created_at DESC
    """)
    fun getByCounterpartyFlow(counterparty: String): Flow<List<DebtEntity>>

    @Query("""
        SELECT * FROM debts 
        WHERE is_settled = 0 AND is_deleted = 0 
        ORDER BY due_date ASC
    """)
    fun getUnsettledFlow(): Flow<List<DebtEntity>>

    @Query("""
        SELECT * FROM debts 
        WHERE is_settled = 0 AND is_deleted = 0 
        ORDER BY due_date ASC
    """)
    fun getUnsettled(): List<DebtEntity>

    @Query("""
        SELECT * FROM debts 
        WHERE is_settled = 0 
        AND due_date IS NOT NULL 
        AND due_date <= :date 
        AND is_deleted = 0 
        ORDER BY due_date ASC
    """)
    fun getOverdueFlow(date: LocalDate): Flow<List<DebtEntity>>

    @Query("""
        SELECT * FROM debts 
        WHERE is_settled = 0 
        AND due_date IS NOT NULL 
        AND due_date <= :date 
        AND is_deleted = 0 
        ORDER BY due_date ASC
    """)
    fun getOverdue(date: LocalDate): List<DebtEntity>

    @Query("""
        SELECT * FROM debts 
        WHERE is_settled = 0 
        AND due_date IS NOT NULL 
        AND due_date BETWEEN :startDate AND :endDate 
        AND is_deleted = 0 
        ORDER BY due_date ASC
    """)
    fun getDueSoon(startDate: LocalDate, endDate: LocalDate): List<DebtEntity>

    // ==========================================
    // 统计查询
    // ==========================================
    
    @Query("""
        SELECT SUM(amount) FROM debts 
        WHERE type = :type AND is_deleted = 0
    """)
    suspend fun getTotalByType(type: String): BigDecimal?

    @Query("""
        SELECT SUM(remaining_amount) FROM debts 
        WHERE type = :type AND is_settled = 0 AND is_deleted = 0
    """)
    suspend fun getActiveTotalByType(type: String): BigDecimal?

    @Query("""
        SELECT SUM(amount) FROM debts 
        WHERE type = :type AND is_settled = 0 
        AND due_date IS NOT NULL AND due_date <= :date 
        AND is_deleted = 0
    """)
    suspend fun getOverdueTotalByType(type: String, date: LocalDate): BigDecimal?

    @Query("""
        SELECT SUM(interest_amount) FROM debts 
        WHERE is_deleted = 0
    """)
    suspend fun getTotalInterest(): BigDecimal?

    @Query("SELECT COUNT(*) FROM debts WHERE is_deleted = 0")
    suspend fun getCount(): Int

    @Query("""
        SELECT COUNT(*) FROM debts 
        WHERE type = :type AND is_deleted = 0
    """)
    suspend fun getCountByType(type: String): Int

    @Query("""
        SELECT COUNT(*) FROM debts 
        WHERE is_settled = 0 AND is_deleted = 0
    """)
    suspend fun getUnsettledCount(): Int

    @Query("""
        SELECT COUNT(*) FROM debts 
        WHERE is_settled = 0 
        AND due_date IS NOT NULL 
        AND due_date <= :date 
        AND is_deleted = 0
    """)
    suspend fun getOverdueCount(date: LocalDate): Int

    @Query("""
        SELECT counterparty, SUM(amount) as total, 
               SUM(settled_amount) as settled, 
               SUM(remaining_amount) as remaining,
               COUNT(*) as count
        FROM debts 
        WHERE counterparty = :counterparty AND is_deleted = 0
        GROUP BY counterparty
    """)
    suspend fun getCounterpartyStats(counterparty: String): CounterpartyStatsTuple?

    @Query("""
        SELECT * FROM debts 
        WHERE is_settled = 0 
        AND due_date IS NOT NULL 
        AND due_date <= date('now', '+' || :days || ' days') 
        AND due_date >= date('now')
        AND is_deleted = 0
        AND reminder_enabled = 1
    """)
    suspend fun getUpcomingReminders(days: Int): List<DebtEntity>

    // ==========================================
    // 写入
    // ==========================================
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(debt: DebtEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(debts: List<DebtEntity>)

    @Update
    suspend fun update(debt: DebtEntity)

    @Query("""
        UPDATE debts 
        SET settled_amount = :settledAmount, 
            remaining_amount = :remainingAmount,
            updated_at = :updatedAt
        WHERE id = :id
    """)
    suspend fun updateSettledAmount(
        id: String, 
        settledAmount: BigDecimal, 
        remainingAmount: BigDecimal,
        updatedAt: Instant
    )

    @Query("""
        UPDATE debts 
        SET status = :status, 
            settled_date = :settledDate,
            updated_at = :updatedAt
        WHERE id = :id
    """)
    suspend fun updateStatus(
        id: String, 
        status: String, 
        settledDate: LocalDate?,
        updatedAt: Instant
    )

    @Query("""
        UPDATE debts 
        SET is_deleted = 1, 
            updated_at = :updatedAt
        WHERE id = :id
    """)
    suspend fun softDelete(id: String, updatedAt: Instant)

    // ==========================================
    // 清理
    // ==========================================
    
    @Query("DELETE FROM debts WHERE is_deleted = 1")
    suspend fun permanentlyDeleteSoftDeleted()

    @Query("DELETE FROM debts")
    suspend fun clearAll()
}

// 统计结果数据类
data class CounterpartyStatsTuple(
    val counterparty: String,
    val total: BigDecimal,
    val settled: BigDecimal,
    val remaining: BigDecimal,
    val count: Int
)

// ==========================================
// 还款 DAO
// ==========================================

@Dao
interface RepaymentDao {

    @Query("""
        SELECT * FROM repayments 
        WHERE debt_id = :debtId AND is_deleted = 0 
        ORDER BY date DESC
    """)
    fun getByDebtIdFlow(debtId: String): Flow<List<RepaymentEntity>>

    @Query("""
        SELECT * FROM repayments 
        WHERE debt_id = :debtId AND is_deleted = 0 
        ORDER BY date DESC
    """)
    suspend fun getByDebtId(debtId: String): List<RepaymentEntity>

    @Query("""
        SELECT * FROM repayments 
        WHERE id = :id AND is_deleted = 0
    """)
    suspend fun getById(id: String): RepaymentEntity?

    @Query("""
        SELECT * FROM repayments 
        WHERE is_deleted = 0 
        ORDER BY date DESC
    """)
    fun getAllFlow(): Flow<List<RepaymentEntity>>

    @Query("""
        SELECT * FROM repayments 
        WHERE date BETWEEN :startDate AND :endDate 
        AND is_deleted = 0 
        ORDER BY date DESC
    """)
    fun getByDateRangeFlow(startDate: LocalDate, endDate: LocalDate): Flow<List<RepaymentEntity>>

    @Query("""
        SELECT SUM(amount) FROM repayments 
        WHERE debt_id = :debtId AND is_deleted = 0
    """)
    suspend fun getTotalByDebtId(debtId: String): BigDecimal?

    @Query("""
        SELECT SUM(principal) FROM repayments 
        WHERE debt_id = :debtId AND is_deleted = 0
    """)
    suspend fun getTotalPrincipalByDebtId(debtId: String): BigDecimal?

    @Query("""
        SELECT SUM(interest) FROM repayments 
        WHERE debt_id = :debtId AND is_deleted = 0
    """)
    suspend fun getTotalInterestByDebtId(debtId: String): BigDecimal?

    @Query("""
        SELECT SUM(amount) FROM repayments 
        WHERE date BETWEEN :startDate AND :endDate 
        AND is_deleted = 0
    """)
    suspend fun getTotalByDateRange(startDate: LocalDate, endDate: LocalDate): BigDecimal?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(repayment: RepaymentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(repayments: List<RepaymentEntity>)

    @Update
    suspend fun update(repayment: RepaymentEntity)

    @Query("""
        UPDATE repayments 
        SET is_deleted = 1 
        WHERE id = :id
    """)
    suspend fun softDelete(id: String)

    @Query("SELECT COUNT(*) FROM repayments WHERE is_deleted = 0")
    suspend fun getCount(): Int

    @Query("DELETE FROM repayments WHERE is_deleted = 1")
    suspend fun permanentlyDeleteSoftDeleted()

    @Query("DELETE FROM repayments")
    suspend fun clearAll()
}

// ==========================================
// 提醒 DAO
// ==========================================

@Dao
interface DebtReminderDao {

    @Query("""
        SELECT * FROM debt_reminders 
        WHERE debt_id = :debtId 
        ORDER BY reminder_date DESC
    """)
    fun getByDebtIdFlow(debtId: String): Flow<List<DebtReminderEntity>>

    @Query("""
        SELECT * FROM debt_reminders 
        WHERE is_sent = 0 AND reminder_date <= :date 
        ORDER BY reminder_date ASC
    """)
    suspend fun getPendingReminders(date: LocalDate): List<DebtReminderEntity>

    @Query("""
        SELECT * FROM debt_reminders 
        WHERE is_sent = 0 AND reminder_date <= :date 
        ORDER BY reminder_date ASC
    """)
    fun getPendingRemindersFlow(date: LocalDate): Flow<List<DebtReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reminder: DebtReminderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(reminders: List<DebtReminderEntity>)

    @Query("""
        UPDATE debt_reminders 
        SET is_sent = 1, sent_at = :sentAt 
        WHERE id = :id
    """)
    suspend fun markAsSent(id: String, sentAt: Instant)

    @Query("""
        DELETE FROM debt_reminders 
        WHERE debt_id = :debtId
    """)
    suspend fun deleteByDebtId(debtId: String)

    @Query("DELETE FROM debt_reminders")
    suspend fun clearAll()
}
