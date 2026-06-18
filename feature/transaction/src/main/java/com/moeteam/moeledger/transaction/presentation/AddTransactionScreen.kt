package com.moeteam.moeledger.transaction.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moeteam.moeledger.transaction.domain.model.Category
import com.moeteam.moeledger.transaction.domain.model.Currency
import com.moeteam.moeledger.transaction.domain.model.Tag
import com.moeteam.moeledger.transaction.domain.model.Account
import com.moeteam.moeledger.transaction.domain.model.RecurringRule
import com.moeteam.moeledger.transaction.domain.model.RecurringFrequency
import com.moeteam.moeledger.ui.theme.MoeLedgerTheme
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

// ==========================================
// 添加交易 Screen
// ==========================================

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddTransactionScreen(
    viewModel: TransactionViewModel,
    onNavigateBack: () -> Unit = {},
    onShowToast: (String) -> Unit = {}
) {
    val uiState by viewModel.addUiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    
    // 处理事件
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is TransactionEvent.NavigateBack -> onNavigateBack()
                is TransactionEvent.ShowToast -> onShowToast(event.message)
                is TransactionEvent.ShowError -> {
                    snackbarHostState.showSnackbar(event.message)
                }
                else -> {}
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (uiState.isEditing) "编辑交易" else "记一笔",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.onAddEvent(AddTransactionEvent.Cancel) }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    // 保存为模板
                    IconButton(onClick = { viewModel.onAddEvent(AddTransactionEvent.SaveAsTemplate) }) {
                        Icon(Icons.Default.Save, contentDescription = "保存模板")
                    }
                    // 保存
                    IconButton(
                        onClick = { viewModel.onAddEvent(AddTransactionEvent.Save) },
                        enabled = !uiState.isSaving
                    ) {
                        Icon(
                            Icons.Default.Check, 
                            contentDescription = "保存",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .imePadding(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 交易类型选择
            item {
                TransactionTypeTabs(
                    selectedType = uiState.type,
                    onTypeSelected = { viewModel.onAddEvent(AddTransactionEvent.SetType(it)) }
                )
            }
            
            // 金额输入
            item {
                AmountInputSection(
                    amount = uiState.amount,
                    amountError = uiState.amountError,
                    currency = uiState.currency,
                    onAmountChange = { viewModel.onAddEvent(AddTransactionEvent.SetAmount(it)) },
                    onAppendDigit = { viewModel.onAddEvent(AddTransactionEvent.AppendDigit(it)) },
                    onDeleteDigit = { viewModel.onAddEvent(AddTransactionEvent.DeleteDigit) },
                    onClearAmount = { viewModel.onAddEvent(AddTransactionEvent.ClearAmount) },
                    onCurrencyClick = { viewModel.onAddEvent(AddTransactionEvent.ShowCurrencyPicker) }
                )
            }
            
            // 分类选择 (非转账时显示)
            if (uiState.type != TransactionType.TRANSFER) {
                item {
                    CategorySection(
                        selectedCategoryId = uiState.selectedCategoryId,
                        selectedCategoryName = uiState.selectedCategoryName,
                        selectedCategoryIcon = uiState.selectedCategoryIcon,
                        categories = uiState.categories,
                        onCategoryClick = { viewModel.onAddEvent(AddTransactionEvent.ShowCategoryPicker) }
                    )
                }
            }
            
            // 账户选择
            item {
                AccountSection(
                    selectedAccountId = uiState.selectedAccountId,
                    selectedAccountName = uiState.selectedAccountName,
                    accounts = uiState.accounts,
                    onAccountClick = { viewModel.onAddEvent(AddTransactionEvent.ShowAccountPicker) }
                )
            }
            
            // 转账目标账户 (仅转账时显示)
            if (uiState.type == TransactionType.TRANSFER) {
                item {
                    AccountSection(
                        label = "转入账户",
                        selectedAccountId = uiState.toAccountId,
                        selectedAccountName = uiState.toAccountName,
                        accounts = uiState.accounts,
                        onAccountClick = { viewModel.onAddEvent(AddTransactionEvent.ShowAccountPicker) }
                    )
                }
            }
            
            // 日期时间
            item {
                DateTimeSection(
                    date = uiState.date,
                    time = uiState.time,
                    onDateClick = { viewModel.onAddEvent(AddTransactionEvent.ShowDatePicker) },
                    onTimeClick = { viewModel.onAddEvent(AddTransactionEvent.ShowTimePicker) }
                )
            }
            
            // 备注
            item {
                NoteSection(
                    note = uiState.note,
                    noteError = uiState.noteError,
                    onNoteChange = { viewModel.onAddEvent(AddTransactionEvent.SetNote(it)) }
                )
            }
            
            // 标签
            item {
                TagSection(
                    selectedTags = uiState.selectedTags,
                    availableTags = uiState.availableTags,
                    onTagToggle = { viewModel.onAddEvent(AddTransactionEvent.ToggleTag(it)) },
                    onAddTag = { viewModel.onAddEvent(AddTransactionEvent.ShowTagPicker) }
                )
            }
            
            // 附件
            item {
                AttachmentSection(
                    attachments = uiState.attachments,
                    onAddImage = { viewModel.onAddEvent(AddTransactionEvent.ShowImagePicker) },
                    onAddCamera = { viewModel.onAddEvent(AddTransactionEvent.ShowCamera) },
                    onRemove = { viewModel.onAddEvent(AddTransactionEvent.RemoveAttachment(it)) }
                )
            }
            
            // 位置
            item {
                LocationSection(
                    locationName = uiState.locationName,
                    isLoading = uiState.isLoadingLocation,
                    onFetchLocation = { viewModel.onAddEvent(AddTransactionEvent.FetchLocation) },
                    onClearLocation = { viewModel.onAddEvent(AddTransactionEvent.ClearLocation) }
                )
            }
            
            // 对方 (非转账时显示)
            if (uiState.type != TransactionType.TRANSFER) {
                item {
                    CounterpartySection(
                        counterparty = uiState.counterparty,
                        onCounterpartyChange = { viewModel.onAddEvent(AddTransactionEvent.SetCounterparty(it)) }
                    )
                }
            }
            
            // 周期性
            item {
                RecurringSection(
                    isRecurring = uiState.isRecurring,
                    recurringRule = uiState.recurringRule,
                    onToggle = { viewModel.onAddEvent(AddTransactionEvent.SetRecurring(it)) },
                    onRuleClick = { viewModel.onAddEvent(AddTransactionEvent.ShowRecurringPicker) }
                )
            }
            
            // 模板信息
            if (uiState.isFromTemplate) {
                item {
                    TemplateInfoSection(
                        templateName = uiState.templateName,
                        onClear = { viewModel.onAddEvent(AddTransactionEvent.ClearTemplate) }
                    )
                }
            }
            
            // 语音信息
            if (uiState.isFromVoice) {
                item {
                    VoiceInfoSection(
                        rawText = uiState.voiceRawText
                    )
                }
            }
            
            // 底部间距
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

// ==========================================
// 交易类型选项卡
// ==========================================

@Composable
private fun TransactionTypeTabs(
    selectedType: TransactionType,
    onTypeSelected: (TransactionType) -> Unit
) {
    val tabs = listOf(
        TransactionType.EXPENSE to "支出",
        TransactionType.INCOME to "收入",
        TransactionType.TRANSFER to "转账"
    )
    
    TabRow(
        selectedTabIndex = tabs.indexOfFirst { it.first == selectedType },
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.primary,
        modifier = Modifier.clip(RoundedCornerShape(12.dp))
    ) {
        tabs.forEach { (type, label) ->
            Tab(
                selected = selectedType == type,
                onClick = { onTypeSelected(type) },
                text = { 
                    Text(
                        text = label,
                        fontWeight = if (selectedType == type) FontWeight.Bold else FontWeight.Normal
                    ) 
                }
            )
        }
    }
}

// ==========================================
// 金额输入区域
// ==========================================

@Composable
private fun AmountInputSection(
    amount: String,
    amountError: String?,
    currency: Currency,
    onAmountChange: (String) -> Unit,
    onAppendDigit: (String) -> Unit,
    onDeleteDigit: () -> Unit,
    onClearAmount: () -> Unit,
    onCurrencyClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp)
    ) {
        // 货币选择
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onCurrencyClick)
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = currency.symbol,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = currency.code,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // 金额显示
        Text(
            text = "${currency.symbol}${amount.ifBlank { "0" }}",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = if (amountError != null) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurface
        )
        
        if (amountError != null) {
            Text(
                text = amountError,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 数字键盘
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf("1", "2", "3").forEach { digit ->
                NumberButton(digit = digit, onClick = { onAppendDigit(digit) })
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf("4", "5", "6").forEach { digit ->
                NumberButton(digit = digit, onClick = { onAppendDigit(digit) })
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf("7", "8", "9").forEach { digit ->
                NumberButton(digit = digit, onClick = { onAppendDigit(digit) })
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            NumberButton(digit = ".", onClick = { onAppendDigit(".") })
            NumberButton(digit = "0", onClick = { onAppendDigit("0") })
            NumberButton(
                digit = "⌫", 
                onClick = onDeleteDigit,
                isSpecial = true
            )
        }
    }
}

@Composable
private fun NumberButton(
    digit: String,
    onClick: () -> Unit,
    isSpecial: Boolean = false
) {
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSpecial) MaterialTheme.colorScheme.errorContainer
                else MaterialTheme.colorScheme.surface
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = digit,
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium,
            color = if (isSpecial) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurface
        )
    }
}

// ==========================================
// 分类选择区域
// ==========================================

@Composable
private fun CategorySection(
    selectedCategoryId: String?,
    selectedCategoryName: String?,
    selectedCategoryIcon: String?,
    categories: List<Category>,
    onCategoryClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onCategoryClick)
            .padding(16.dp)
    ) {
        Text(
            text = "分类",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        if (selectedCategoryId != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = selectedCategoryIcon ?: "📁",
                        fontSize = 20.sp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = selectedCategoryName ?: "",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            Text(
                text = "请选择分类",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ==========================================
// 账户选择区域
// ==========================================

@Composable
private fun AccountSection(
    label: String = "账户",
    selectedAccountId: String?,
    selectedAccountName: String?,
    accounts: List<Account>,
    onAccountClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onAccountClick)
            .padding(16.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        if (selectedAccountId != null) {
            Text(
                text = selectedAccountName ?: "",
                style = MaterialTheme.typography.bodyLarge
            )
        } else {
            Text(
                text = "请选择账户",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ==========================================
// 日期时间区域
// ==========================================

@Composable
private fun DateTimeSection(
    date: LocalDate,
    time: LocalTime,
    onDateClick: () -> Unit,
    onTimeClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.clickable(onClick = onDateClick),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.CalendarToday,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = date.toString(),
                style = MaterialTheme.typography.bodyLarge
            )
        }
        
        Row(
            modifier = Modifier.clickable(onClick = onTimeClick),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Repeat,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = time.toString().substring(0, 5),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

// ==========================================
// 备注区域
// ==========================================

@Composable
private fun NoteSection(
    note: String,
    noteError: String?,
    onNoteChange: (String) -> Unit
) {
    OutlinedTextField(
        value = note,
        onValueChange = onNoteChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("备注") },
        placeholder = { Text("添加备注...") },
        isError = noteError != null,
        supportingText = noteError?.let { { Text(it) } },
        shape = RoundedCornerShape(12.dp),
        maxLines = 3
    )
}

// ==========================================
// 标签区域
// ==========================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagSection(
    selectedTags: List<Tag>,
    availableTags: List<Tag>,
    onTagToggle: (Tag) -> Unit,
    onAddTag: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "标签",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
            IconButton(onClick = onAddTag, modifier = Modifier.size(24.dp)) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "添加标签",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            availableTags.forEach { tag ->
                val isSelected = selectedTags.any { it.id == tag.id }
                FilterChip(
                    selected = isSelected,
                    onClick = { onTagToggle(tag) },
                    label = { Text(tag.name) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }
        }
    }
}

// ==========================================
// 附件区域
// ==========================================

@Composable
private fun AttachmentSection(
    attachments: List<AttachmentUiModel>,
    onAddImage: () -> Unit,
    onAddCamera: () -> Unit,
    onRemove: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp)
    ) {
        Text(
            text = "附件",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 添加图片按钮
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable(onClick = onAddImage),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "添加图片",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            
            // 拍照按钮
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable(onClick = onAddCamera),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.CameraAlt,
                    contentDescription = "拍照",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            
            // 已添加的附件
            attachments.forEach { attachment ->
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    // TODO: 显示附件缩略图
                    IconButton(
                        onClick = { onRemove(attachment.id) },
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "删除",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 位置区域
// ==========================================

@Composable
private fun LocationSection(
    locationName: String?,
    isLoading: Boolean,
    onFetchLocation: () -> Unit,
    onClearLocation: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = if (locationName == null) onFetchLocation else onClearLocation)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.LocationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = locationName ?: "添加位置",
                style = MaterialTheme.typography.bodyLarge
            )
        }
        
        if (isLoading) {
            androidx.compose.material3.CircularProgressIndicator(
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// ==========================================
// 对方区域
// ==========================================

@Composable
private fun CounterpartySection(
    counterparty: String,
    onCounterpartyChange: (String) -> Unit
) {
    OutlinedTextField(
        value = counterparty,
        onValueChange = onCounterpartyChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("交易对方") },
        placeholder = { Text("请输入交易对方") },
        shape = RoundedCornerShape(12.dp)
    )
}

// ==========================================
// 周期性区域
// ==========================================

@Composable
private fun RecurringSection(
    isRecurring: Boolean,
    recurringRule: RecurringRule?,
    onToggle: (Boolean) -> Unit,
    onRuleClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.Repeat,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "周期性记账",
                    style = MaterialTheme.typography.bodyLarge
                )
                if (recurringRule != null) {
                    Text(
                        text = recurringRule.frequency.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        
        Switch(
            checked = isRecurring,
            onCheckedChange = {
                onToggle(it)
                if (it) onRuleClick()
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.primary,
                checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
            )
        )
    }
}

// ==========================================
// 模板信息区域
// ==========================================

@Composable
private fun TemplateInfoSection(
    templateName: String?,
    onClear: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.tertiaryContainer)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "📋",
                fontSize = 20.sp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "模板: ${templateName ?: "未命名"}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
        
        IconButton(onClick = onClear, modifier = Modifier.size(24.dp)) {
            Icon(
                Icons.Default.Close,
                contentDescription = "清除模板",
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }
}

// ==========================================
// 语音信息区域
// ==========================================

@Composable
private fun VoiceInfoSection(
    rawText: String?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Default.Mic,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = "语音识别",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            if (rawText != null) {
                Text(
                    text = "\"$rawText\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

// ==========================================
// Preview
// ==========================================

@Preview(showBackground = true)
@Composable
private fun AddTransactionScreenPreview() {
    MoeLedgerTheme {
        AddTransactionScreen(
            viewModel = TODO()
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AmountInputSectionPreview() {
    MoeLedgerTheme {
        AmountInputSection(
            amount = "128.50",
            amountError = null,
            currency = Currency.CNY,
            onAmountChange = {},
            onAppendDigit = {},
            onDeleteDigit = {},
            onClearAmount = {},
            onCurrencyClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CategorySectionPreview() {
    MoeLedgerTheme {
        CategorySection(
            selectedCategoryId = "1",
            selectedCategoryName = "餐饮",
            selectedCategoryIcon = "🍜",
            categories = emptyList(),
            onCategoryClick = {}
        )
    }
}
