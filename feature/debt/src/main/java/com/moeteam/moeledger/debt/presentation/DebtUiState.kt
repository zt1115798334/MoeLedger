package com.moeteam.moeledger.debt.presentation

import com.moeteam.moeledger.debt.domain.model.Debt
import com.moeteam.moeledger.debt.domain.model.DebtSummary
import com.moeteam.moeledger.debt.domain.model.Repayment
import com.moeteam.moeledger.debt.domain.model.MonthlyDebtStat
import com.moeteam.moeledger.debt.domain.model.CounterpartyStat
import com.moeteam.moeledger.debt.domain.model.DebtType
import com.moeteam.moeledger.debt.domain.model.DebtStatus
import com.moeteam.moeledger.debt.domain.model.InterestType
import com.moeteam.moeledger.debt.domain.model.PaymentMethod
import java.math.BigDecimal
import java.time.LocalDate

// ==========================================
// 借贷列表 UiState
// ==========================================

sealed interface DebtListUiState {
    data object Loading : DebtListUiState
    data class Success(
        val debts: List<Debt>,
        val summary: DebtSummary = DebtSummary()
    ) : DebtListUiState
    data class Error(val message: String?) : DebtListUiState
}

// ==========================================
// 借贷详情 UiState
// ==========================================

sealed interface DebtDetailUiState {
    data object Loading : DebtDetailUiState
    data class Success(
        val debt: Debt,
        val repayments: List<Repayment> = emptyList(),
        val interestAccrued: BigDecimal = BigDecimal.ZERO
    ) : DebtDetailUiState
    data class Error(val message: String?) : DebtDetailUiState
}

// ==========================================
// 添加/编辑借贷 UiState
// ==========================================

data class AddDebtUiState(
    // 借贷类型
    val type: DebtType = DebtType.PAYABLE,
    
    // 对方信息
    val counterparty: String = "",
    val counterpartyPhone: String = "",
    val counterpartyError: String? = null,
    
    // 金额
    val amount: String = "",
    val amountError: String? = null,
    
    // 账户
    val selectedAccountId: String? = null,
    val selectedAccountName: String? = null,
    val showAccountPicker: Boolean = false,
    
    // 日期
    val startDate: LocalDate = LocalDate.now(),
    val dueDate: LocalDate? = null,
    val showDatePicker: Boolean = false,
    val datePickerTarget: DatePickerTarget = DatePickerTarget.START,
    
    // 利息
    val interestType: InterestType = InterestType.NONE,
    val interestRate: String = "",
    val interestAmount: String = "",
    val showInterestPicker: Boolean = false,
    
    // 备注
    val note: String = "",
    
    // 提醒
    val reminderEnabled: Boolean = true,
    val reminderDaysBefore: Int = 3,
    
    // 操作
    val isSaving: Boolean = false,
    val isEditing: Boolean = false,
    val editingDebtId: String? = null,
    
    // 错误
    val error: String? = null
)

enum class DatePickerTarget {
    START, DUE
}

// ==========================================
// 还款 UiState
// ==========================================

data class RepaymentUiState(
    // 金额
    val amount: String = "",
    val amountError: String? = null,
    
    // 支付方式
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val showPaymentMethodPicker: Boolean = false,
    
    // 账户
    val selectedAccountId: String? = null,
    val selectedAccountName: String? = null,
    val showAccountPicker: Boolean = false,
    
    // 日期
    val date: LocalDate = LocalDate.now(),
    val showDatePicker: Boolean = false,
    
    // 备注
    val note: String = "",
    
    // 操作
    val isSaving: Boolean = false,
    
    // 错误
    val error: String? = null
)

// ==========================================
// 统计 UiState
// ==========================================

sealed interface DebtStatsUiState {
    data object Loading : DebtStatsUiState
    data class Success(
        val summary: DebtSummary,
        val monthlyStats: List<MonthlyDebtStat> = emptyList(),
        val topDebtors: List<CounterpartyStat> = emptyList(),
        val topCreditors: List<CounterpartyStat> = emptyList()
    ) : DebtStatsUiState
    data class Error(val message: String?) : DebtStatsUiState
}

// ==========================================
// 事件
// ==========================================

sealed interface DebtEvent {
    // 导航
    data object NavigateBack : DebtEvent
    data class NavigateToDetail(val id: String) : DebtEvent
    data object NavigateToAdd : DebtEvent
    data class NavigateToAddWithType(val type: DebtType) : DebtEvent
    data class NavigateToRepayment(val debtId: String) : DebtEvent
    data object NavigateToStats : DebtEvent
    
    // 操作
    data class ShowToast(val message: String) : DebtEvent
    data class ShowError(val message: String) : DebtEvent
    data class ShowConfirmDialog(
        val title: String,
        val message: String,
        val onConfirm: () -> Unit
    ) : DebtEvent
    
    // 通知
    data class ShowOverdueNotification(val count: Int) : DebtEvent
    data class ShowDueSoonNotification(val debts: List<Debt>) : DebtEvent
}
