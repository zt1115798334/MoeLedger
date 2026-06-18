package com.moeteam.moeledger.debt.domain.model

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.LocalDate
import java.time.temporal.ChronoUnit

// ==========================================
// 借贷类型
// ==========================================

enum class DebtType {
    RECEIVABLE,  // 债权 - 别人借我钱
    PAYABLE      // 债务 - 我借别人钱
}

// ==========================================
// 借贷状态
// ==========================================

enum class DebtStatus {
    ACTIVE,      // 进行中
    SETTLED,     // 已结清
    OVERDUE,     // 逾期
    WRITTEN_OFF  // 坏账
}

// ==========================================
// 利息类型
// ==========================================

enum class InterestType {
    NONE,        // 无利息
    FIXED,       // 固定利息
    SIMPLE,      // 单利
    COMPOUND     // 复利
}

// ==========================================
// 借贷记录
// ==========================================

data class Debt(
    val id: String = "",
    val type: DebtType,
    val counterparty: String,           // 交易对方
    val counterpartyPhone: String? = null,
    val counterpartyAvatar: String? = null,
    val amount: BigDecimal,             // 借贷总额
    val settledAmount: BigDecimal = BigDecimal.ZERO,  // 已还金额
    val remainingAmount: BigDecimal,    // 剩余金额
    val accountId: String,              // 关联账户
    val accountName: String? = null,
    val startDate: LocalDate,           // 借款日期
    val dueDate: LocalDate? = null,     // 到期日期
    val settledDate: LocalDate? = null, // 结清日期
    val status: DebtStatus = DebtStatus.ACTUAL,
    val interestType: InterestType = InterestType.NONE,
    val interestRate: BigDecimal = BigDecimal.ZERO,  // 年利率
    val interestAmount: BigDecimal = BigDecimal.ZERO, // 利息总额
    val note: String = "",
    val contactId: String? = null,      // 关联联系人
    val isRecurring: Boolean = false,
    val reminderEnabled: Boolean = true,
    val reminderDaysBefore: Int = 3,    // 提前几天提醒
    val tags: List<String> = emptyList(),
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
) {
    // 计算逾期天数
    fun getOverdueDays(): Long {
        val due = dueDate ?: return 0
        val today = LocalDate.now()
        return if (today.isAfter(due)) {
            ChronoUnit.DAYS.between(due, today)
        } else 0
    }
    
    // 是否逾期
    fun isOverdue(): Boolean = getOverdueDays() > 0
    
    // 计算进度百分比
    fun getProgress(): Float {
        if (amount == BigDecimal.ZERO) return 0f
        return (settledAmount / amount * BigDecimal(100)).toFloat()
    }
    
    // 计算剩余天数
    fun getRemainingDays(): Long {
        val due = dueDate ?: return -1
        val today = LocalDate.now()
        return if (today.isBefore(due)) {
            ChronoUnit.DAYS.between(today, due)
        } else 0
    }
    
    // 计算应计利息 (基于简单利息)
    fun calculateInterest(): BigDecimal {
        if (interestType == InterestType.NONE || interestRate == BigDecimal.ZERO) {
            return BigDecimal.ZERO
        }
        
        val days = ChronoUnit.DAYS.between(startDate, LocalDate.now())
        val years = BigDecimal(days).divide(BigDecimal(365), 10, RoundingMode.HALF_UP)
        
        return when (interestType) {
            InterestType.FIXED -> interestAmount
            InterestType.SIMPLE -> remainingAmount * interestRate / BigDecimal(100) * years
            InterestType.COMPOUND -> {
                // 复利计算: A = P(1 + r)^t
                val rate = interestRate.divide(BigDecimal(100), 10, RoundingMode.HALF_UP)
                val amount = remainingAmount * (BigDecimal.ONE + rate).pow(days / 365)
                amount - remainingAmount
            }
            else -> BigDecimal.ZERO
        }.setScale(2, RoundingMode.HALF_UP)
    }
}

// ==========================================
// 还款记录
// ==========================================

data class Repayment(
    val id: String = "",
    val debtId: String,                 // 关联借贷记录
    val amount: BigDecimal,             // 还款金额
    val principal: BigDecimal = BigDecimal.ZERO,  // 本金部分
    val interest: BigDecimal = BigDecimal.ZERO,   // 利息部分
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val accountId: String,              // 还款账户
    val accountName: String? = null,
    val date: LocalDate,
    val note: String = "",
    val receiptUri: String? = null,     // 收据图片
    val createdAt: Instant = Instant.now()
)

// ==========================================
// 支付方式
// ==========================================

enum class PaymentMethod {
    CASH,           // 现金
    BANK_TRANSFER,  // 银行转账
    ALIPAY,         // 支付宝
    WECHAT,         // 微信
    CHECK,          // 支票
    OTHER           // 其他
}

// ==========================================
// 借贷统计
// ==========================================

data class DebtSummary(
    val totalReceivable: BigDecimal = BigDecimal.ZERO,   // 总债权
    val totalPayable: BigDecimal = BigDecimal.ZERO,      // 总债务
    val activeReceivable: BigDecimal = BigDecimal.ZERO,  // 进行中债权
    val activePayable: BigDecimal = BigDecimal.ZERO,     // 进行中债务
    val overdueReceivable: BigDecimal = BigDecimal.ZERO, // 逾期债权
    val overduePayable: BigDecimal = BigDecimal.ZERO,    // 逾期债务
    val settledAmount: BigDecimal = BigDecimal.ZERO,     // 已结清金额
    val totalInterest: BigDecimal = BigDecimal.ZERO,     // 利息总额
    val receivableCount: Int = 0,
    val payableCount: Int = 0,
    val overdueCount: Int = 0
)

// ==========================================
// 月度统计
// ==========================================

data class MonthlyDebtStat(
    val month: String,                  // 月份 (YYYY-MM)
    val newReceivable: BigDecimal = BigDecimal.ZERO,
    val newPayable: BigDecimal = BigDecimal.ZERO,
    val collectedReceivable: BigDecimal = BigDecimal.ZERO,
    val repaidPayable: BigDecimal = BigDecimal.ZERO
)

// ==========================================
// 对方统计
// ==========================================

data class CounterpartyStat(
    val name: String,
    val phone: String? = null,
    val totalAmount: BigDecimal = BigDecimal.ZERO,
    val settledAmount: BigDecimal = BigDecimal.ZERO,
    val remainingAmount: BigDecimal = BigDecimal.ZERO,
    val debtCount: Int = 0,
    val lastActivityDate: LocalDate? = null
)
