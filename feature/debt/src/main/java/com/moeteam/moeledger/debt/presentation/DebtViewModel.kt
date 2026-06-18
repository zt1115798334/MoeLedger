package com.moeteam.moeledger.debt.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.common.dispatcher.MoeDispatcher
import com.moeteam.moeledger.debt.domain.model.Debt
import com.moeteam.moeledger.debt.domain.model.DebtType
import com.moeteam.moeledger.debt.domain.model.DebtStatus
import com.moeteam.moeledger.debt.domain.model.DebtSummary
import com.moeteam.moeledger.debt.domain.model.Repayment
import com.moeteam.moeledger.debt.domain.model.InterestType
import com.moeteam.moeledger.debt.domain.model.PaymentMethod
import com.moeteam.moeledger.debt.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

// ==========================================
// ViewModel
// ==========================================

@HiltViewModel
class DebtViewModel @Inject constructor(
    private val getDebts: GetDebtsUseCase,
    private val getDebt: GetDebtUseCase,
    private val createDebt: CreateDebtUseCase,
    private val updateDebt: UpdateDebtUseCase,
    private val deleteDebt: DeleteDebtUseCase,
    private val addRepayment: AddRepaymentUseCase,
    private val getRepayments: GetRepaymentsUseCase,
    private val deleteRepayment: DeleteRepaymentUseCase,
    private val getDebtSummary: GetDebtSummaryUseCase,
    private val getMonthlyStats: GetMonthlyStatsUseCase,
    private val getCounterpartyStats: GetCounterpartyStatsUseCase,
    private val getOverdueCount: GetOverdueCountUseCase,
    private val getUpcomingReminders: GetUpcomingRemindersUseCase,
    private val toggleReminder: ToggleReminderUseCase,
    private val dispatchers: MoeDispatcher
) : ViewModel() {

    // ==========================================
    // 列表状态
    // ==========================================
    
    private val _listUiState = MutableStateFlow<DebtListUiState>(DebtListUiState.Loading)
    val listUiState: StateFlow<DebtListUiState> = _listUiState.asStateFlow()

    // ==========================================
    // 详情状态
    // ==========================================
    
    private val _detailUiState = MutableStateFlow<DebtDetailUiState>(DebtDetailUiState.Loading)
    val detailUiState: StateFlow<DebtDetailUiState> = _detailUiState.asStateFlow()

    // ==========================================
    // 添加/编辑状态
    // ==========================================
    
    private val _addUiState = MutableStateFlow(AddDebtUiState())
    val addUiState: StateFlow<AddDebtUiState> = _addUiState.asStateFlow()

    // ==========================================
    // 还款状态
    // ==========================================
    
    private val _repaymentUiState = MutableStateFlow(RepaymentUiState())
    val repaymentUiState: StateFlow<RepaymentUiState> = _repaymentUiState.asStateFlow()

    // ==========================================
    // 统计状态
    // ==========================================
    
    private val _statsUiState = MutableStateFlow<DebtStatsUiState>(DebtStatsUiState.Loading)
    val statsUiState: StateFlow<DebtStatsUiState> = _statsUiState.asStateFlow()

    // ==========================================
    // 事件
    // ==========================================
    
    private val _events = MutableSharedFlow<DebtEvent>()
    val events: SharedFlow<DebtEvent> = _events.asSharedFlow()

    // ==========================================
    // 当前查看的借贷ID
    // ==========================================
    
    private var currentDebtId: String? = null

    // ==========================================
    // 初始化
    // ==========================================
    
    init {
        loadDebts()
        checkOverdueDebts()
    }

    // ==========================================
    // 列表操作
    // ==========================================
    
    private fun loadDebts(type: String? = null) {
        viewModelScope.launch(dispatchers.io) {
            _listUiState.value = DebtListUiState.Loading
            
            val summaryResult = getDebtSummary()
            
            getDebts(type).catch { e ->
                _listUiState.value = DebtListUiState.Error(e.message)
            }.onEach { debts ->
                val summary = if (summaryResult is MoeResult.Success) {
                    summaryResult.data
                } else DebtSummary()
                
                _listUiState.value = DebtListUiState.Success(
                    debts = debts,
                    summary = summary
                )
            }.launchIn(viewModelScope)
        }
    }

    fun onListEvent(event: DebtListEvent) {
        when (event) {
            is DebtListEvent.Refresh -> loadDebts()
            is DebtListEvent.FilterByType -> loadDebts(event.type)
            is DebtListEvent.FilterByStatus -> filterByStatus(event.status)
            is DebtListEvent.Search -> searchDebts(event.query)
            is DebtListEvent.NavigateToDetail -> navigateToDetail(event.id)
            is DebtListEvent.NavigateToAdd -> navigateToAdd()
            is DebtListEvent.NavigateToAddWithType -> navigateToAddWithType(event.type)
            is DebtListEvent.NavigateToStats -> navigateToStats()
            is DebtListEvent.DeleteDebt -> deleteDebtRecord(event.id)
        }
    }

    private fun filterByStatus(status: DebtStatus?) {
        viewModelScope.launch(dispatchers.io) {
            val flow = when (status) {
                null -> getDebts()
                DebtStatus.OVERDUE -> getDebts.getOverdue()
                else -> getDebts.getUnsettled()
            }
            
            flow.catch { e ->
                _listUiState.value = DebtListUiState.Error(e.message)
            }.onEach { debts ->
                _listUiState.update { state ->
                    when (state) {
                        is DebtListUiState.Success -> state.copy(debts = debts)
                        else -> DebtListUiState.Success(debts = debts)
                    }
                }
            }.launchIn(viewModelScope)
        }
    }

    private fun searchDebts(query: String) {
        viewModelScope.launch(dispatchers.io) {
            if (query.isBlank()) {
                loadDebts()
                return@launch
            }
            
            getDebts.search(query).catch { e ->
                _listUiState.value = DebtListUiState.Error(e.message)
            }.onEach { debts ->
                _listUiState.value = DebtListUiState.Success(debts = debts)
            }.launchIn(viewModelScope)
        }
    }

    private fun navigateToDetail(id: String) {
        viewModelScope.launch {
            _events.emit(DebtEvent.NavigateToDetail(id))
        }
    }

    private fun navigateToAdd() {
        viewModelScope.launch {
            _addUiState.value = AddDebtUiState()
            _events.emit(DebtEvent.NavigateToAdd)
        }
    }

    private fun navigateToAddWithType(type: DebtType) {
        viewModelScope.launch {
            _addUiState.value = AddDebtUiState(type = type)
            _events.emit(DebtEvent.NavigateToAddWithType(type))
        }
    }

    private fun navigateToStats() {
        viewModelScope.launch {
            _events.emit(DebtEvent.NavigateToStats)
        }
    }

    private fun deleteDebtRecord(id: String) {
        viewModelScope.launch(dispatchers.io) {
            when (val result = deleteDebt(id)) {
                is MoeResult.Success -> {
                    _events.emit(DebtEvent.ShowToast("删除成功"))
                }
                is MoeResult.Error -> {
                    _events.emit(DebtEvent.ShowError(result.message ?: "删除失败"))
                }
            }
        }
    }

    // ==========================================
    // 详情操作
    // ==========================================
    
    fun loadDebtDetail(id: String) {
        currentDebtId = id
        viewModelScope.launch(dispatchers.io) {
            _detailUiState.value = DebtDetailUiState.Loading
            
            when (val debtResult = getDebt(id)) {
                is MoeResult.Success -> {
                    val debt = debtResult.data
                    val interestAccrued = debt.calculateInterest()
                    
                    getRepayments(id).catch { e ->
                        _detailUiState.value = DebtDetailUiState.Error(e.message)
                    }.onEach { repayments ->
                        _detailUiState.value = DebtDetailUiState.Success(
                            debt = debt,
                            repayments = repayments,
                            interestAccrued = interestAccrued
                        )
                    }.launchIn(viewModelScope)
                }
                is MoeResult.Error -> {
                    _detailUiState.value = DebtDetailUiState.Error(debtResult.message)
                }
            }
        }
    }

    fun onDetailEvent(event: DebtDetailEvent) {
        when (event) {
            is DebtDetailEvent.Refresh -> currentDebtId?.let { loadDebtDetail(it) }
            is DebtDetailEvent.NavigateToRepayment -> navigateToRepayment(event.debtId)
            is DebtDetailEvent.NavigateToEdit -> navigateToEdit(event.debtId)
            is DebtDetailEvent.DeleteDebt -> deleteDebtRecord(event.debtId)
            is DebtDetailEvent.ToggleReminder -> toggleReminderEnabled(event.debtId, event.enabled)
            is DebtDetailEvent.MarkSettled -> markSettled(event.debtId)
            is DebtDetailEvent.DeleteRepayment -> deleteRepaymentRecord(event.repaymentId)
        }
    }

    private fun navigateToRepayment(debtId: String) {
        viewModelScope.launch {
            _repaymentUiState.value = RepaymentUiState()
            _events.emit(DebtEvent.NavigateToRepayment(debtId))
        }
    }

    private fun navigateToEdit(debtId: String) {
        viewModelScope.launch {
            // 加载借贷数据到编辑状态
            when (val result = getDebt(debtId)) {
                is MoeResult.Success -> {
                    val debt = result.data
                    _addUiState.value = AddDebtUiState(
                        isEditing = true,
                        editingDebtId = debt.id,
                        type = debt.type,
                        counterparty = debt.counterparty,
                        counterpartyPhone = debt.counterpartyPhone ?: "",
                        amount = debt.amount.toPlainString(),
                        selectedAccountId = debt.accountId,
                        selectedAccountName = debt.accountName,
                        startDate = debt.startDate,
                        dueDate = debt.dueDate,
                        interestType = debt.interestType,
                        interestRate = debt.interestRate.toPlainString(),
                        interestAmount = debt.interestAmount.toPlainString(),
                        note = debt.note,
                        reminderEnabled = debt.reminderEnabled,
                        reminderDaysBefore = debt.reminderDaysBefore
                    )
                    _events.emit(DebtEvent.NavigateToAdd)
                }
                is MoeResult.Error -> {
                    _events.emit(DebtEvent.ShowError(result.message))
                }
            }
        }
    }

    private fun toggleReminderEnabled(debtId: String, enabled: Boolean) {
        viewModelScope.launch(dispatchers.io) {
            when (val result = toggleReminder(debtId, enabled)) {
                is MoeResult.Success -> {
                    _events.emit(DebtEvent.ShowToast(if (enabled) "提醒已开启" else "提醒已关闭"))
                    loadDebtDetail(debtId)
                }
                is MoeResult.Error -> {
                    _events.emit(DebtEvent.ShowError(result.message))
                }
            }
        }
    }

    private fun markSettled(debtId: String) {
        viewModelScope.launch(dispatchers.io) {
            when (val debtResult = getDebt(debtId)) {
                is MoeResult.Success -> {
                    val debt = debtResult.data
                    val updatedDebt = debt.copy(
                        status = DebtStatus.SETTLED,
                        settledDate = LocalDate.now(),
                        settledAmount = debt.amount,
                        remainingAmount = BigDecimal.ZERO
                    )
                    
                    when (val result = updateDebt(updatedDebt)) {
                        is MoeResult.Success -> {
                            _events.emit(DebtEvent.ShowToast("已标记为结清"))
                            loadDebtDetail(debtId)
                        }
                        is MoeResult.Error -> {
                            _events.emit(DebtEvent.ShowError(result.message))
                        }
                    }
                }
                is MoeResult.Error -> {
                    _events.emit(DebtEvent.ShowError(debtResult.message))
                }
            }
        }
    }

    private fun deleteRepaymentRecord(id: String) {
        viewModelScope.launch(dispatchers.io) {
            when (val result = deleteRepayment(id)) {
                is MoeResult.Success -> {
                    _events.emit(DebtEvent.ShowToast("还款记录已删除"))
                    currentDebtId?.let { loadDebtDetail(it) }
                }
                is MoeResult.Error -> {
                    _events.emit(DebtEvent.ShowError(result.message))
                }
            }
        }
    }

    // ==========================================
    // 添加/编辑操作
    // ==========================================
    
    fun onAddEvent(event: AddDebtEvent) {
        when (event) {
            is AddDebtEvent.SetType -> {
                _addUiState.update { it.copy(type = event.type) }
            }
            is AddDebtEvent.SetCounterparty -> {
                _addUiState.update { it.copy(counterparty = event.name, counterpartyError = null) }
            }
            is AddDebtEvent.SetCounterpartyPhone -> {
                _addUiState.update { it.copy(counterpartyPhone = event.phone) }
            }
            is AddDebtEvent.SetAmount -> {
                _addUiState.update { it.copy(amount = event.amount, amountError = null) }
            }
            is AddDebtEvent.SelectAccount -> {
                _addUiState.update { state ->
                    state.copy(
                        selectedAccountId = event.accountId,
                        selectedAccountName = event.accountName,
                        showAccountPicker = false
                    )
                }
            }
            is AddDebtEvent.ShowAccountPicker -> {
                _addUiState.update { it.copy(showAccountPicker = true) }
            }
            is AddDebtEvent.HideAccountPicker -> {
                _addUiState.update { it.copy(showAccountPicker = false) }
            }
            is AddDebtEvent.SetStartDate -> {
                _addUiState.update { it.copy(startDate = event.date, showDatePicker = false) }
            }
            is AddDebtEvent.SetDueDate -> {
                _addUiState.update { it.copy(dueDate = event.date, showDatePicker = false) }
            }
            is AddDebtEvent.ShowDatePicker -> {
                _addUiState.update { it.copy(showDatePicker = true, datePickerTarget = event.target) }
            }
            is AddDebtEvent.HideDatePicker -> {
                _addUiState.update { it.copy(showDatePicker = false) }
            }
            is AddDebtEvent.SetInterestType -> {
                _addUiState.update { it.copy(interestType = event.type) }
            }
            is AddDebtEvent.SetInterestRate -> {
                _addUiState.update { it.copy(interestRate = event.rate) }
            }
            is AddDebtEvent.SetInterestAmount -> {
                _addUiState.update { it.copy(interestAmount = event.amount) }
            }
            is AddDebtEvent.ShowInterestPicker -> {
                _addUiState.update { it.copy(showInterestPicker = true) }
            }
            is AddDebtEvent.HideInterestPicker -> {
                _addUiState.update { it.copy(showInterestPicker = false) }
            }
            is AddDebtEvent.SetNote -> {
                _addUiState.update { it.copy(note = event.note) }
            }
            is AddDebtEvent.SetReminderEnabled -> {
                _addUiState.update { it.copy(reminderEnabled = event.enabled) }
            }
            is AddDebtEvent.SetReminderDays -> {
                _addUiState.update { it.copy(reminderDaysBefore = event.days) }
            }
            is AddDebtEvent.Save -> saveDebt()
            is AddDebtEvent.Cancel -> {
                viewModelScope.launch {
                    _events.emit(DebtEvent.NavigateBack)
                }
            }
            is AddDebtEvent.ClearError -> {
                _addUiState.update { it.copy(error = null) }
            }
        }
    }

    private fun saveDebt() {
        val state = _addUiState.value
        
        // 校验
        if (state.counterparty.isBlank()) {
            _addUiState.update { it.copy(counterpartyError = "请输入对方姓名") }
            return
        }
        
        if (state.amount.isBlank() || state.amount.toBigDecimalOrNull() == null) {
            _addUiState.update { it.copy(amountError = "请输入有效金额") }
            return
        }
        
        val amount = state.amount.toBigDecimalOrNull() ?: BigDecimal.ZERO
        if (amount <= BigDecimal.ZERO) {
            _addUiState.update { it.copy(amountError = "金额必须大于0") }
            return
        }
        
        if (state.selectedAccountId == null) {
            _addUiState.update { it.copy(error = "请选择账户") }
            return
        }
        
        _addUiState.update { it.copy(isSaving = true) }
        
        viewModelScope.launch(dispatchers.io) {
            if (state.isEditing && state.editingDebtId != null) {
                // 更新
                when (val debtResult = getDebt(state.editingDebtId)) {
                    is MoeResult.Success -> {
                        val updatedDebt = debtResult.data.copy(
                            counterparty = state.counterparty,
                            counterpartyPhone = state.counterpartyPhone.ifBlank { null },
                            amount = amount,
                            accountId = state.selectedAccountId,
                            accountName = state.selectedAccountName,
                            startDate = state.startDate,
                            dueDate = state.dueDate,
                            interestType = state.interestType,
                            interestRate = state.interestRate.toBigDecimalOrNull() ?: BigDecimal.ZERO,
                            interestAmount = state.interestAmount.toBigDecimalOrNull() ?: BigDecimal.ZERO,
                            note = state.note,
                            reminderEnabled = state.reminderEnabled,
                            reminderDaysBefore = state.reminderDaysBefore
                        )
                        
                        when (val result = updateDebt(updatedDebt)) {
                            is MoeResult.Success -> {
                                _events.emit(DebtEvent.ShowToast("更新成功"))
                                _events.emit(DebtEvent.NavigateBack)
                            }
                            is MoeResult.Error -> {
                                _addUiState.update { it.copy(error = result.message, isSaving = false) }
                            }
                        }
                    }
                    is MoeResult.Error -> {
                        _addUiState.update { it.copy(error = debtResult.message, isSaving = false) }
                    }
                }
            } else {
                // 创建
                when (val result = createDebt(CreateDebtUseCase.Params(
                    type = state.type,
                    counterparty = state.counterparty,
                    counterpartyPhone = state.counterpartyPhone.ifBlank { null },
                    amount = amount,
                    accountId = state.selectedAccountId,
                    startDate = state.startDate,
                    dueDate = state.dueDate,
                    interestType = state.interestType,
                    interestRate = state.interestRate.toBigDecimalOrNull() ?: BigDecimal.ZERO,
                    interestAmount = state.interestAmount.toBigDecimalOrNull() ?: BigDecimal.ZERO,
                    note = state.note,
                    reminderEnabled = state.reminderEnabled,
                    reminderDaysBefore = state.reminderDaysBefore
                ))) {
                    is MoeResult.Success -> {
                        _events.emit(DebtEvent.ShowToast("创建成功"))
                        _events.emit(DebtEvent.NavigateBack)
                    }
                    is MoeResult.Error -> {
                        _addUiState.update { it.copy(error = result.message, isSaving = false) }
                    }
                }
            }
        }
    }

    // ==========================================
    // 还款操作
    // ==========================================
    
    fun onRepaymentEvent(event: RepaymentEvent) {
        when (event) {
            is RepaymentEvent.SetAmount -> {
                _repaymentUiState.update { it.copy(amount = event.amount, amountError = null) }
            }
            is RepaymentEvent.SetPaymentMethod -> {
                _repaymentUiState.update { it.copy(paymentMethod = event.method, showPaymentMethodPicker = false) }
            }
            is RepaymentEvent.ShowPaymentMethodPicker -> {
                _repaymentUiState.update { it.copy(showPaymentMethodPicker = true) }
            }
            is RepaymentEvent.HidePaymentMethodPicker -> {
                _repaymentUiState.update { it.copy(showPaymentMethodPicker = false) }
            }
            is RepaymentEvent.SelectAccount -> {
                _repaymentUiState.update { state ->
                    state.copy(
                        selectedAccountId = event.accountId,
                        selectedAccountName = event.accountName,
                        showAccountPicker = false
                    )
                }
            }
            is RepaymentEvent.ShowAccountPicker -> {
                _repaymentUiState.update { it.copy(showAccountPicker = true) }
            }
            is RepaymentEvent.HideAccountPicker -> {
                _repaymentUiState.update { it.copy(showAccountPicker = false) }
            }
            is RepaymentEvent.SetDate -> {
                _repaymentUiState.update { it.copy(date = event.date, showDatePicker = false) }
            }
            is RepaymentEvent.ShowDatePicker -> {
                _repaymentUiState.update { it.copy(showDatePicker = true) }
            }
            is RepaymentEvent.HideDatePicker -> {
                _repaymentUiState.update { it.copy(showDatePicker = false) }
            }
            is RepaymentEvent.SetNote -> {
                _repaymentUiState.update { it.copy(note = event.note) }
            }
            is RepaymentEvent.Save -> saveRepayment(event.debtId)
            is RepaymentEvent.Cancel -> {
                viewModelScope.launch {
                    _events.emit(DebtEvent.NavigateBack)
                }
            }
        }
    }

    private fun saveRepayment(debtId: String) {
        val state = _repaymentUiState.value
        
        if (state.amount.isBlank() || state.amount.toBigDecimalOrNull() == null) {
            _repaymentUiState.update { it.copy(amountError = "请输入有效金额") }
            return
        }
        
        val amount = state.amount.toBigDecimalOrNull() ?: BigDecimal.ZERO
        if (amount <= BigDecimal.ZERO) {
            _repaymentUiState.update { it.copy(amountError = "金额必须大于0") }
            return
        }
        
        if (state.selectedAccountId == null) {
            _repaymentUiState.update { it.copy(error = "请选择账户") }
            return
        }
        
        _repaymentUiState.update { it.copy(isSaving = true) }
        
        viewModelScope.launch(dispatchers.io) {
            when (val result = addRepayment(AddRepaymentUseCase.Params(
                debtId = debtId,
                amount = amount,
                paymentMethod = state.paymentMethod,
                accountId = state.selectedAccountId,
                date = state.date,
                note = state.note
            ))) {
                is MoeResult.Success -> {
                    _events.emit(DebtEvent.ShowToast("还款成功"))
                    _events.emit(DebtEvent.NavigateBack)
                }
                is MoeResult.Error -> {
                    _repaymentUiState.update { it.copy(error = result.message, isSaving = false) }
                }
            }
        }
    }

    // ==========================================
    // 统计操作
    // ==========================================
    
    fun loadStats() {
        viewModelScope.launch(dispatchers.io) {
            _statsUiState.value = DebtStatsUiState.Loading
            
            when (val summaryResult = getDebtSummary()) {
                is MoeResult.Success -> {
                    _statsUiState.value = DebtStatsUiState.Success(
                        summary = summaryResult.data
                    )
                }
                is MoeResult.Error -> {
                    _statsUiState.value = DebtStatsUiState.Error(summaryResult.message)
                }
            }
        }
    }

    // ==========================================
    // 逾期检查
    // ==========================================
    
    private fun checkOverdueDebts() {
        viewModelScope.launch(dispatchers.io) {
            when (val result = getOverdueCount()) {
                is MoeResult.Success -> {
                    if (result.data > 0) {
                        _events.emit(DebtEvent.ShowOverdueNotification(result.data))
                    }
                }
                is MoeResult.Error -> { /* 忽略 */ }
            }
            
            when (val result = getUpcomingReminders(7)) {
                is MoeResult.Success -> {
                    if (result.data.isNotEmpty()) {
                        _events.emit(DebtEvent.ShowDueSoonNotification(result.data))
                    }
                }
                is MoeResult.Error -> { /* 忽略 */ }
            }
        }
    }
}

// ==========================================
// 列表事件
// ==========================================

sealed interface DebtListEvent {
    data object Refresh : DebtListEvent
    data class FilterByType(val type: String?) : DebtListEvent
    data class FilterByStatus(val status: DebtStatus?) : DebtListEvent
    data class Search(val query: String) : DebtListEvent
    data class NavigateToDetail(val id: String) : DebtListEvent
    data object NavigateToAdd : DebtListEvent
    data class NavigateToAddWithType(val type: DebtType) : DebtListEvent
    data object NavigateToStats : DebtListEvent
    data class DeleteDebt(val id: String) : DebtListEvent
}

// ==========================================
// 详情事件
// ==========================================

sealed interface DebtDetailEvent {
    data object Refresh : DebtDetailEvent
    data class NavigateToRepayment(val debtId: String) : DebtDetailEvent
    data class NavigateToEdit(val debtId: String) : DebtDetailEvent
    data class DeleteDebt(val debtId: String) : DebtDetailEvent
    data class ToggleReminder(val debtId: String, val enabled: Boolean) : DebtDetailEvent
    data class MarkSettled(val debtId: String) : DebtDetailEvent
    data class DeleteRepayment(val repaymentId: String) : DebtDetailEvent
}

// ==========================================
// 添加事件
// ==========================================

sealed interface AddDebtEvent {
    data class SetType(val type: DebtType) : AddDebtEvent
    data class SetCounterparty(val name: String) : AddDebtEvent
    data class SetCounterpartyPhone(val phone: String) : AddDebtEvent
    data class SetAmount(val amount: String) : AddDebtEvent
    data class SelectAccount(val accountId: String, val accountName: String?) : AddDebtEvent
    data object ShowAccountPicker : AddDebtEvent
    data object HideAccountPicker : AddDebtEvent
    data class SetStartDate(val date: LocalDate) : AddDebtEvent
    data class SetDueDate(val date: LocalDate) : AddDebtEvent
    data class ShowDatePicker(val target: DatePickerTarget) : AddDebtEvent
    data object HideDatePicker : AddDebtEvent
    data class SetInterestType(val type: InterestType) : AddDebtEvent
    data class SetInterestRate(val rate: String) : AddDebtEvent
    data class SetInterestAmount(val amount: String) : AddDebtEvent
    data object ShowInterestPicker : AddDebtEvent
    data object HideInterestPicker : AddDebtEvent
    data class SetNote(val note: String) : AddDebtEvent
    data class SetReminderEnabled(val enabled: Boolean) : AddDebtEvent
    data class SetReminderDays(val days: Int) : AddDebtEvent
    data object Save : AddDebtEvent
    data object Cancel : AddDebtEvent
    data object ClearError : AddDebtEvent
}

// ==========================================
// 还款事件
// ==========================================

sealed interface RepaymentEvent {
    data class SetAmount(val amount: String) : RepaymentEvent
    data class SetPaymentMethod(val method: PaymentMethod) : RepaymentEvent
    data object ShowPaymentMethodPicker : RepaymentEvent
    data object HidePaymentMethodPicker : RepaymentEvent
    data class SelectAccount(val accountId: String, val accountName: String?) : RepaymentEvent
    data object ShowAccountPicker : RepaymentEvent
    data object HideAccountPicker : RepaymentEvent
    data class SetDate(val date: LocalDate) : RepaymentEvent
    data object ShowDatePicker : RepaymentEvent
    data object HideDatePicker : RepaymentEvent
    data class SetNote(val note: String) : RepaymentEvent
    data class Save(val debtId: String) : RepaymentEvent
    data object Cancel : RepaymentEvent
}
