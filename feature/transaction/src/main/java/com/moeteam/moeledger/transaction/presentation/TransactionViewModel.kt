package com.moeteam.moeledger.transaction.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.common.dispatcher.MoeDispatcher
import com.moeteam.moeledger.transaction.domain.model.Transaction
import com.moeteam.moeledger.transaction.domain.model.TransactionType
import com.moeteam.moeledger.transaction.domain.model.Tag
import com.moeteam.moeledger.transaction.domain.model.Currency
import com.moeteam.moeledger.transaction.domain.model.RecurringRule
import com.moeteam.moeledger.transaction.domain.usecase.*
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
import java.time.LocalTime
import java.util.UUID
import javax.inject.Inject

// ==========================================
// ViewModel
// ==========================================

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val getTransactions: GetTransactionsUseCase,
    private val getTransaction: GetTransactionUseCase,
    private val createTransaction: CreateTransactionUseCase,
    private val updateTransaction: UpdateTransactionUseCase,
    private val deleteTransaction: DeleteTransactionUseCase,
    private val searchTransactions: SearchTransactionsUseCase,
    private val getRecentTransactions: GetRecentTransactionsUseCase,
    private val getCategories: GetCategoriesUseCase,
    private val getAccounts: GetAccountsUseCase,
    private val getTags: GetTagsUseCase,
    private val getTemplates: GetTemplatesUseCase,
    private val createTemplate: CreateTemplateUseCase,
    private val createFromTemplate: CreateFromTemplateUseCase,
    private val deleteTemplate: DeleteTemplateUseCase,
    private val addAttachment: AddAttachmentUseCase,
    private val deleteAttachment: DeleteAttachmentUseCase,
    private val dispatchers: MoeDispatcher,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    // ==========================================
    // 列表状态
    // ==========================================
    
    private val _listUiState = MutableStateFlow<TransactionListUiState>(TransactionListUiState.Loading)
    val listUiState: StateFlow<TransactionListUiState> = _listUiState.asStateFlow()

    // ==========================================
    // 添加/编辑状态
    // ==========================================
    
    private val _addUiState = MutableStateFlow(AddTransactionUiState())
    val addUiState: StateFlow<AddTransactionUiState> = _addUiState.asStateFlow()

    // ==========================================
    // 模板状态
    // ==========================================
    
    private val _templateUiState = MutableStateFlow<TemplateListUiState>(TemplateListUiState.Loading)
    val templateUiState: StateFlow<TemplateListUiState> = _templateUiState.asStateFlow()

    // ==========================================
    // 事件
    // ==========================================
    
    private val _events = MutableSharedFlow<TransactionEvent>()
    val events: SharedFlow<TransactionEvent> = _events.asSharedFlow()

    // ==========================================
    // 初始化
    // ==========================================
    
    init {
        loadTransactions()
        loadCategories()
        loadAccounts()
        loadTags()
        
        // 检查是否从模板或语音进入
        val templateId = savedStateHandle.get<String>("templateId")
        val voiceText = savedStateHandle.get<String>("voiceText")
        val mode = savedStateHandle.get<String>("mode")
        
        if (templateId != null) {
            loadFromTemplate(templateId)
        } else if (voiceText != null) {
            // 语音记账模式
            _addUiState.update { it.copy(isFromVoice = true, voiceRawText = voiceText) }
        }
    }

    // ==========================================
    // 列表操作
    // ==========================================
    
    private fun loadTransactions() {
        viewModelScope.launch(dispatchers.io) {
            _listUiState.value = TransactionListUiState.Loading
            
            getTransactions().catch { e ->
                _listUiState.value = TransactionListUiState.Error(e.message)
            }.onEach { transactions ->
                _listUiState.value = TransactionListUiState.Success(transactions)
            }.launchIn(viewModelScope)
        }
    }

    fun onListEvent(event: TransactionListEvent) {
        when (event) {
            is TransactionListEvent.Refresh -> loadTransactions()
            is TransactionListEvent.LoadMore -> { /* TODO: 分页加载 */ }
            is TransactionListEvent.FilterByType -> filterTransactions(type = event.type)
            is TransactionListEvent.FilterByCategory -> filterTransactions(categoryId = event.categoryId)
            is TransactionListEvent.FilterByAccount -> filterTransactions(accountId = event.accountId)
            is TransactionListEvent.FilterByDateRange -> filterTransactions(startDate = event.startDate, endDate = event.endDate)
            is TransactionListEvent.Search -> searchTransactions(event.query)
            is TransactionListEvent.NavigateToDetail -> navigateToDetail(event.id)
            is TransactionListEvent.NavigateToAdd -> navigateToAdd()
            is TransactionListEvent.NavigateToAddWithMode -> navigateToAddWithMode(event.mode)
            is TransactionListEvent.DeleteTransaction -> deleteTransaction(event.id)
            is TransactionListEvent.DeleteBatch -> deleteBatchTransactions(event.ids)
            is TransactionListEvent.ToggleSelectionMode -> toggleSelectionMode()
            is TransactionListEvent.ToggleSelection -> toggleSelection(event.id)
        }
    }

    private fun filterTransactions(
        type: String? = null,
        categoryId: String? = null,
        accountId: String? = null,
        startDate: LocalDate? = null,
        endDate: LocalDate? = null
    ) {
        viewModelScope.launch(dispatchers.io) {
            getTransactions(GetTransactionsUseCase.Params(
                type = type,
                categoryId = categoryId,
                accountId = accountId,
                startDate = startDate,
                endDate = endDate
            )).catch { e ->
                _listUiState.value = TransactionListUiState.Error(e.message)
            }.onEach { transactions ->
                _listUiState.value = TransactionListUiState.Success(transactions)
            }.launchIn(viewModelScope)
        }
    }

    private fun searchTransactions(query: String) {
        viewModelScope.launch(dispatchers.io) {
            if (query.isBlank()) {
                loadTransactions()
                return@launch
            }
            
            searchTransactions(query).catch { e ->
                _listUiState.value = TransactionListUiState.Error(e.message)
            }.onEach { transactions ->
                _listUiState.value = TransactionListUiState.Success(transactions)
            }.launchIn(viewModelScope)
        }
    }

    private fun navigateToDetail(id: String) {
        viewModelScope.launch {
            _events.emit(TransactionEvent.NavigateToDetail(id))
        }
    }

    private fun navigateToAdd() {
        viewModelScope.launch {
            _addUiState.value = AddTransactionUiState()
            _events.emit(TransactionEvent.NavigateToAdd)
        }
    }

    private fun navigateToAddWithMode(mode: TransactionMode) {
        viewModelScope.launch {
            _addUiState.value = AddTransactionUiState()
            _events.emit(TransactionEvent.NavigateToAddWithMode(mode))
        }
    }

    private fun deleteTransaction(id: String) {
        viewModelScope.launch(dispatchers.io) {
            when (val result = deleteTransaction(id)) {
                is MoeResult.Success -> {
                    _events.emit(TransactionEvent.ShowToast("删除成功"))
                }
                is MoeResult.Error -> {
                    _events.emit(TransactionEvent.ShowError(result.message ?: "删除失败"))
                }
            }
        }
    }

    private fun deleteBatchTransactions(ids: List<String>) {
        viewModelScope.launch(dispatchers.io) {
            when (val result = deleteTransaction.deleteBatch(ids)) {
                is MoeResult.Success -> {
                    _events.emit(TransactionEvent.ShowToast("批量删除成功"))
                }
                is MoeResult.Error -> {
                    _events.emit(TransactionEvent.ShowError(result.message ?: "批量删除失败"))
                }
            }
        }
    }

    private fun toggleSelectionMode() {
        _listUiState.update { state ->
            when (state) {
                is TransactionListUiState.Success -> state.copy(
                    selectedIds = if (state.selectedIds.isEmpty()) emptySet() else emptySet()
                )
                else -> state
            }
        }
    }

    private fun toggleSelection(id: String) {
        _listUiState.update { state ->
            when (state) {
                is TransactionListUiState.Success -> {
                    val newSelected = state.selectedIds.toMutableSet()
                    if (newSelected.contains(id)) {
                        newSelected.remove(id)
                    } else {
                        newSelected.add(id)
                    }
                    state.copy(selectedIds = newSelected)
                }
                else -> state
            }
        }
    }

    // ==========================================
    // 添加/编辑操作
    // ==========================================
    
    private fun loadCategories() {
        viewModelScope.launch(dispatchers.io) {
            getCategories("EXPENSE").catch { }.onEach { categories ->
                _addUiState.update { it.copy(categories = categories) }
            }.launchIn(viewModelScope)
        }
    }

    private fun loadAccounts() {
        viewModelScope.launch(dispatchers.io) {
            getAccounts().catch { }.onEach { accounts ->
                _addUiState.update { it.copy(accounts = accounts) }
            }.launchIn(viewModelScope)
        }
    }

    private fun loadTags() {
        viewModelScope.launch(dispatchers.io) {
            getTags().catch { }.onEach { tags ->
                _addUiState.update { it.copy(availableTags = tags) }
            }.launchIn(viewModelScope)
        }
    }

    private fun loadFromTemplate(templateId: String) {
        viewModelScope.launch(dispatchers.io) {
            getTemplates().catch { }.onEach { templates ->
                val template = templates.find { it.id == templateId }
                if (template != null) {
                    _addUiState.update { state ->
                        state.copy(
                            isFromTemplate = true,
                            templateId = template.id,
                            templateName = template.name,
                            type = TransactionType.valueOf(template.type?.name() ?: "EXPENSE"),
                            amount = template.amount?.toPlainString() ?: "",
                            selectedCategoryId = template.categoryId,
                            selectedAccountId = template.accountId,
                            note = template.note
                        )
                    }
                }
            }.launchIn(viewModelScope)
        }
    }

    fun onAddEvent(event: AddTransactionEvent) {
        when (event) {
            // 类型
            is AddTransactionEvent.SetType -> {
                _addUiState.update { it.copy(type = event.type) }
                // 重新加载分类
                loadCategoriesForType(event.type)
            }
            
            // 金额
            is AddTransactionEvent.SetAmount -> {
                _addUiState.update { it.copy(amount = event.amount, amountError = null) }
            }
            is AddTransactionEvent.AppendDigit -> {
                _addUiState.update { state ->
                    val newAmount = if (state.amount == "0") event.digit else state.amount + event.digit
                    state.copy(amount = newAmount, amountError = null)
                }
            }
            is AddTransactionEvent.DeleteDigit -> {
                _addUiState.update { state ->
                    val newAmount = if (state.amount.length > 1) {
                        state.amount.dropLast(1)
                    } else {
                        "0"
                    }
                    state.copy(amount = newAmount, amountError = null)
                }
            }
            is AddTransactionEvent.ClearAmount -> {
                _addUiState.update { it.copy(amount = "0", amountError = null) }
            }
            is AddTransactionEvent.ConfirmAmount -> {
                // 确认金额，可以跳转下一步
            }
            
            // 分类
            is AddTransactionEvent.SelectCategory -> {
                val category = _addUiState.value.categories.find { it.id == event.categoryId }
                _addUiState.update { state ->
                    state.copy(
                        selectedCategoryId = event.categoryId,
                        selectedCategoryName = category?.name,
                        selectedCategoryIcon = category?.icon,
                        showCategoryPicker = false
                    )
                }
            }
            is AddTransactionEvent.ShowCategoryPicker -> {
                _addUiState.update { it.copy(showCategoryPicker = true) }
            }
            is AddTransactionEvent.HideCategoryPicker -> {
                _addUiState.update { it.copy(showCategoryPicker = false) }
            }
            
            // 账户
            is AddTransactionEvent.SelectAccount -> {
                val account = _addUiState.value.accounts.find { it.id == event.accountId }
                _addUiState.update { state ->
                    state.copy(
                        selectedAccountId = event.accountId,
                        selectedAccountName = account?.name,
                        showAccountPicker = false
                    )
                }
            }
            is AddTransactionEvent.ShowAccountPicker -> {
                _addUiState.update { it.copy(showAccountPicker = true) }
            }
            is AddTransactionEvent.HideAccountPicker -> {
                _addUiState.update { it.copy(showAccountPicker = false) }
            }
            
            // 转账目标账户
            is AddTransactionEvent.SelectToAccount -> {
                val account = _addUiState.value.accounts.find { it.id == event.accountId }
                _addUiState.update { state ->
                    state.copy(
                        toAccountId = event.accountId,
                        toAccountName = account?.name
                    )
                }
            }
            
            // 日期时间
            is AddTransactionEvent.SetDate -> {
                _addUiState.update { it.copy(date = event.date, showDatePicker = false) }
            }
            is AddTransactionEvent.SetTime -> {
                _addUiState.update { it.copy(time = event.time, showTimePicker = false) }
            }
            is AddTransactionEvent.ShowDatePicker -> {
                _addUiState.update { it.copy(showDatePicker = true) }
            }
            is AddTransactionEvent.HideDatePicker -> {
                _addUiState.update { it.copy(showDatePicker = false) }
            }
            is AddTransactionEvent.ShowTimePicker -> {
                _addUiState.update { it.copy(showTimePicker = true) }
            }
            is AddTransactionEvent.HideTimePicker -> {
                _addUiState.update { it.copy(showTimePicker = false) }
            }
            
            // 备注
            is AddTransactionEvent.SetNote -> {
                _addUiState.update { it.copy(note = event.note, noteError = null) }
            }
            
            // 标签
            is AddTransactionEvent.ToggleTag -> {
                _addUiState.update { state ->
                    val newTags = if (state.selectedTags.any { it.id == event.tag.id }) {
                        state.selectedTags.filter { it.id != event.tag.id }
                    } else {
                        state.selectedTags + event.tag
                    }
                    state.copy(selectedTags = newTags)
                }
            }
            is AddTransactionEvent.ShowTagPicker -> {
                _addUiState.update { it.copy(showTagPicker = true) }
            }
            is AddTransactionEvent.HideTagPicker -> {
                _addUiState.update { it.copy(showTagPicker = false) }
            }
            is AddTransactionEvent.CreateTag -> {
                viewModelScope.launch(dispatchers.io) {
                    val tag = Tag(
                        id = UUID.randomUUID().toString(),
                        name = event.name,
                        color = event.color
                    )
                    getTags.createTag(tag)
                }
            }
            is AddTransactionEvent.SetNewTagName -> {
                _addUiState.update { it.copy(newTagName = event.name) }
            }
            
            // 附件
            is AddTransactionEvent.AddAttachment -> {
                _addUiState.update { state ->
                    state.copy(
                        attachments = state.attachments + AttachmentUiModel(
                            id = UUID.randomUUID().toString(),
                            uri = event.uri,
                            type = event.type,
                            fileName = event.fileName
                        ),
                        showImagePicker = false
                    )
                }
            }
            is AddTransactionEvent.RemoveAttachment -> {
                _addUiState.update { state ->
                    state.copy(
                        attachments = state.attachments.filter { it.id != event.id }
                    )
                }
            }
            is AddTransactionEvent.ShowImagePicker -> {
                _addUiState.update { it.copy(showImagePicker = true) }
            }
            is AddTransactionEvent.HideImagePicker -> {
                _addUiState.update { it.copy(showImagePicker = false) }
            }
            is AddTransactionEvent.ShowCamera -> {
                _addUiState.update { it.copy(showCamera = true) }
            }
            is AddTransactionEvent.HideCamera -> {
                _addUiState.update { it.copy(showCamera = false) }
            }
            
            // 位置
            is AddTransactionEvent.FetchLocation -> {
                _addUiState.update { it.copy(isLoadingLocation = true) }
                // TODO: 获取位置
            }
            is AddTransactionEvent.SetLocation -> {
                _addUiState.update { state ->
                    state.copy(
                        latitude = event.lat,
                        longitude = event.lng,
                        locationName = event.name,
                        isLoadingLocation = false
                    )
                }
            }
            is AddTransactionEvent.ClearLocation -> {
                _addUiState.update { state ->
                    state.copy(
                        latitude = null,
                        longitude = null,
                        locationName = null
                    )
                }
            }
            
            // 货币
            is AddTransactionEvent.SetCurrency -> {
                _addUiState.update { state ->
                    state.copy(
                        currency = Currency.fromCode(event.currencyCode),
                        showCurrencyPicker = false
                    )
                }
            }
            is AddTransactionEvent.SetExchangeRate -> {
                _addUiState.update { it.copy(exchangeRate = event.rate) }
            }
            is AddTransactionEvent.ShowCurrencyPicker -> {
                _addUiState.update { it.copy(showCurrencyPicker = true) }
            }
            is AddTransactionEvent.HideCurrencyPicker -> {
                _addUiState.update { it.copy(showCurrencyPicker = false) }
            }
            
            // 周期性
            is AddTransactionEvent.SetRecurring -> {
                _addUiState.update { it.copy(isRecurring = event.isRecurring) }
            }
            is AddTransactionEvent.SetRecurringRule -> {
                _addUiState.update { state ->
                    state.copy(
                        recurringRule = event.rule,
                        isRecurring = true,
                        showRecurringPicker = false
                    )
                }
            }
            is AddTransactionEvent.ShowRecurringPicker -> {
                _addUiState.update { it.copy(showRecurringPicker = true) }
            }
            is AddTransactionEvent.HideRecurringPicker -> {
                _addUiState.update { it.copy(showRecurringPicker = false) }
            }
            
            // 对方
            is AddTransactionEvent.SetCounterparty -> {
                _addUiState.update { it.copy(counterparty = event.name) }
            }
            
            // 模板
            is AddTransactionEvent.LoadFromTemplate -> {
                loadFromTemplate(event.templateId)
            }
            is AddTransactionEvent.ClearTemplate -> {
                _addUiState.update { state ->
                    state.copy(
                        isFromTemplate = false,
                        templateId = null,
                        templateName = null
                    )
                }
            }
            
            // 语音
            is AddTransactionEvent.LoadFromVoice -> {
                _addUiState.update { state ->
                    state.copy(
                        isFromVoice = true,
                        voiceRawText = event.rawText,
                        amount = event.parsedData.amount?.toPlainString() ?: state.amount,
                        type = when (event.parsedData.type) {
                            "INCOME" -> TransactionType.INCOME
                            "EXPENSE" -> TransactionType.EXPENSE
                            else -> state.type
                        },
                        note = event.parsedData.note ?: state.note
                    )
                }
            }
            
            // 保存
            is AddTransactionEvent.Save -> saveTransaction()
            is AddTransactionEvent.SaveAsTemplate -> saveAsTemplate()
            is AddTransactionEvent.Cancel -> {
                viewModelScope.launch {
                    _events.emit(TransactionEvent.NavigateBack)
                }
            }
            is AddTransactionEvent.ClearError -> {
                _addUiState.update { it.copy(error = null) }
            }
        }
    }

    private fun loadCategoriesForType(type: TransactionType) {
        viewModelScope.launch(dispatchers.io) {
            getCategories(type.name).catch { }.onEach { categories ->
                _addUiState.update { it.copy(categories = categories) }
            }.launchIn(viewModelScope)
        }
    }

    private fun saveTransaction() {
        val state = _addUiState.value
        
        // 校验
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
        
        if (state.type != TransactionType.TRANSFER && state.selectedCategoryId == null) {
            _addUiState.update { it.copy(error = "请选择分类") }
            return
        }
        
        if (state.type == TransactionType.TRANSFER && state.toAccountId == null) {
            _addUiState.update { it.copy(error = "请选择目标账户") }
            return
        }
        
        _addUiState.update { it.copy(isSaving = true) }
        
        viewModelScope.launch(dispatchers.io) {
            val result = createTransaction(CreateTransactionUseCase.Params(
                type = state.type.name,
                amount = amount,
                categoryId = state.selectedCategoryId,
                accountId = state.selectedAccountId,
                toAccountId = state.toAccountId,
                counterparty = state.counterparty,
                date = state.date,
                time = state.time,
                note = state.note,
                tags = state.selectedTags,
                attachments = state.attachments.map { 
                    com.moeteam.moeledger.transaction.domain.model.Attachment(
                        id = it.id,
                        uri = it.uri,
                        type = com.moeteam.moeledger.transaction.domain.model.AttachmentType.valueOf(it.type),
                        fileName = it.fileName
                    )
                },
                latitude = state.latitude,
                longitude = state.longitude,
                locationName = state.locationName,
                currency = state.currency,
                exchangeRate = state.exchangeRate,
                isRecurring = state.isRecurring,
                recurringRule = state.recurringRule,
                templateId = state.templateId,
                voiceRawText = state.voiceRawText,
                isFromVoice = state.isFromVoice
            ))
            
            _addUiState.update { it.copy(isSaving = false) }
            
            when (result) {
                is MoeResult.Success -> {
                    _events.emit(TransactionEvent.ShowToast("保存成功"))
                    _events.emit(TransactionEvent.NavigateBack)
                }
                is MoeResult.Error -> {
                    _addUiState.update { it.copy(error = result.message) }
                }
            }
        }
    }

    private fun saveAsTemplate() {
        val state = _addUiState.value
        
        viewModelScope.launch(dispatchers.io) {
            val template = com.moeteam.moeledger.transaction.domain.model.TransactionTemplate(
                id = UUID.randomUUID().toString(),
                name = state.note.ifBlank { "模板" },
                type = state.type,
                amount = state.amount.toBigDecimalOrNull(),
                categoryId = state.selectedCategoryId,
                accountId = state.selectedAccountId,
                note = state.note,
                tags = state.selectedTags
            )
            
            when (val result = createTemplate(template)) {
                is MoeResult.Success -> {
                    _events.emit(TransactionEvent.ShowToast("模板保存成功"))
                }
                is MoeResult.Error -> {
                    _events.emit(TransactionEvent.ShowError(result.message ?: "保存模板失败"))
                }
            }
        }
    }

    // ==========================================
    // 模板操作
    // ==========================================
    
    fun onTemplateEvent(event: TemplateEvent) {
        when (event) {
            is TemplateEvent.Refresh -> loadTemplates()
            is TemplateEvent.CreateTemplate -> { /* TODO */ }
            is TemplateEvent.DeleteTemplate -> deleteTemplate(event.templateId)
            is TemplateEvent.UseTemplate -> useTemplate(event.templateId, event.amount)
            is TemplateEvent.ToggleQuickAccess -> { /* TODO */ }
        }
    }

    private fun loadTemplates() {
        viewModelScope.launch(dispatchers.io) {
            getTemplates().catch { e ->
                _templateUiState.value = TemplateListUiState.Error(e.message)
            }.onEach { templates ->
                _templateUiState.value = TemplateListUiState.Success(
                    templates = templates,
                    quickAccessTemplates = templates.filter { it.isQuickAccess }
                )
            }.launchIn(viewModelScope)
        }
    }

    private fun deleteTemplate(id: String) {
        viewModelScope.launch(dispatchers.io) {
            when (val result = deleteTemplate(id)) {
                is MoeResult.Success -> {
                    _events.emit(TransactionEvent.ShowToast("模板删除成功"))
                    loadTemplates()
                }
                is MoeResult.Error -> {
                    _events.emit(TransactionEvent.ShowError(result.message ?: "删除失败"))
                }
            }
        }
    }

    private fun useTemplate(templateId: String, amount: BigDecimal?) {
        viewModelScope.launch(dispatchers.io) {
            when (val result = createFromTemplate(templateId, amount)) {
                is MoeResult.Success -> {
                    _events.emit(TransactionEvent.ShowToast("记账成功"))
                    _events.emit(TransactionEvent.NavigateBack)
                }
                is MoeResult.Error -> {
                    _events.emit(TransactionEvent.ShowError(result.message ?: "记账失败"))
                }
            }
        }
    }
}

// ==========================================
// 交易事件
// ==========================================

sealed interface TransactionEvent {
    data object NavigateBack : TransactionEvent
    data class NavigateToDetail(val id: String) : TransactionEvent
    data object NavigateToAdd : TransactionEvent
    data class NavigateToAddWithMode(val mode: TransactionMode) : TransactionEvent
    data class ShowToast(val message: String) : TransactionEvent
    data class ShowError(val message: String) : TransactionEvent
    data class ShowDialog(val title: String, val message: String) : TransactionEvent
}
