package com.moeteam.moeledger.home.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moeteam.moeledger.domain.model.DashboardSummary
import com.moeteam.moeledger.domain.model.Transaction
import com.moeteam.moeledger.ui.theme.MoeLedgerTheme
import com.moeteam.moeledger.ui.component.card.MoeCard
import com.moeteam.moeledger.ui.component.loading.MoeProgressIndicator
import com.moeteam.moeledger.ui.component.empty.EmptyState
import com.moeteam.moeledger.ui.component.empty.ErrorState
import java.math.BigDecimal
import java.time.LocalDate

// ==========================================
// Screen
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToTransaction: (String) -> Unit = {},
    onNavigateToTransactionList: (TransactionType?) -> Unit = {},
    onNavigateToAddTransaction: () -> Unit = {},
    onNavigateToBudget: () -> Unit = {},
    onNavigateToAssets: () -> Unit = {},
    onNavigateToReceivables: () -> Unit = {},
    onNavigateToPayables: () -> Unit = {},
    onNavigateToAiAnalysis: () -> Unit = {},
    onNavigateToCategoryReport: () -> Unit = {},
    onShowToast: (String) -> Unit = {},
    onShowSnackbar: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    
    // 处理事件
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is HomeEvent.NavigateToTransaction -> onNavigateToTransaction(event.id)
                is HomeEvent.NavigateToTransactionList -> onNavigateToTransactionList(event.type)
                is HomeEvent.NavigateToAddTransaction -> onNavigateToAddTransaction()
                is HomeEvent.NavigateToBudget -> onNavigateToBudget()
                is HomeEvent.NavigateToAssets -> onNavigateToAssets()
                is HomeEvent.NavigateToReceivables -> onNavigateToReceivables()
                is HomeEvent.NavigateToPayables -> onNavigateToPayables()
                is HomeEvent.NavigateToAiAnalysis -> onNavigateToAiAnalysis()
                is HomeEvent.NavigateToCategoryReport -> onNavigateToCategoryReport()
                is HomeEvent.ShowError -> onShowSnackbar(event.message)
                is HomeEvent.ShowToast -> onShowToast(event.message)
                else -> {}
            }
        }
    }
    
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = "MoeLedger",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.onEvent(HomeEvent.NavigateToAiAnalysis) }) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI分析",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { /* 通知 */ }) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "通知"
                        )
                    }
                },
                scrollBehavior = scrollBehavior
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.onEvent(HomeEvent.NavigateToAddTransaction) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "记账",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.onEvent(HomeEvent.Refresh) },
            modifier = Modifier.padding(paddingValues)
        ) {
            when (val state = uiState) {
                is HomeUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        MoeProgressIndicator()
                    }
                }
                
                is HomeUiState.Success -> {
                    HomeContent(
                        data = state.data,
                        onTransactionClick = { viewModel.onEvent(HomeEvent.NavigateToTransaction(it)) },
                        onViewAllTransactions = { viewModel.onEvent(HomeEvent.NavigateToTransactionList(null)) },
                        onBudgetClick = { viewModel.onEvent(HomeEvent.NavigateToBudget) },
                        onAssetsClick = { viewModel.onEvent(HomeEvent.NavigateToAssets) },
                        onReceivablesClick = { viewModel.onEvent(HomeEvent.NavigateToReceivables) },
                        onPayablesClick = { viewModel.onEvent(HomeEvent.NavigateToPayables) },
                        onAiAnalysisClick = { viewModel.onEvent(HomeEvent.NavigateToAiAnalysis) }
                    )
                }
                
                is HomeUiState.Error -> {
                    ErrorState(
                        message = state.message,
                        onRetry = { viewModel.onEvent(HomeEvent.Refresh) }
                    )
                }
            }
        }
    }
}

// ==========================================
// HomeContent
// ==========================================

@Composable
private fun HomeContent(
    data: HomeData,
    onTransactionClick: (String) -> Unit,
    onViewAllTransactions: () -> Unit,
    onBudgetClick: () -> Unit,
    onAssetsClick: () -> Unit,
    onReceivablesClick: () -> Unit,
    onPayablesClick: () -> Unit,
    onAiAnalysisClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 欢迎语
        item {
            WelcomeSection(userName = data.userName)
        }
        
        // 今日收支
        item {
            TodaySummaryCard(
                income = data.todayIncome,
                expense = data.todayExpense,
                balance = data.todayBalance,
                onClick = { onViewAllTransactions() }
            )
        }
        
        // 本月收支
        item {
            MonthSummaryCard(
                income = data.monthIncome,
                expense = data.monthExpense,
                balance = data.monthBalance,
                onClick = { onViewAllTransactions() }
            )
        }
        
        // 资产/债权/债务
        item {
            AssetOverviewCard(
                totalAssets = data.totalAssets,
                receivables = data.totalReceivables,
                payables = data.totalPayables,
                onAssetsClick = onAssetsClick,
                onReceivablesClick = onReceivablesClick,
                onPayablesClick = onPayablesClick
            )
        }
        
        // 预算进度
        item {
            BudgetProgressCard(
                used = data.budgetUsed,
                total = data.budgetTotal,
                percentage = data.budgetPercentage,
                isAlert = data.budgetAlert,
                onClick = onBudgetClick
            )
        }
        
        // 快捷记账
        item {
            QuickActionsCard()
        }
        
        // AI分析入口
        item {
            AiAnalysisCard(onClick = onAiAnalysisClick)
        }
        
        // 最近交易
        item {
            RecentTransactionsHeader(onViewAll = onViewAllTransactions)
        }
        
        if (data.recentTransactions.isEmpty()) {
            item {
                EmptyTransactionsCard()
            }
        } else {
            items(
                items = data.recentTransactions,
                key = { it.id }
            ) { transaction ->
                TransactionItem(
                    transaction = transaction,
                    onClick = { onTransactionClick(transaction.id) }
                )
            }
        }
        
        // 底部间距
        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

// ==========================================
// 组件
// ==========================================

@Composable
private fun WelcomeSection(userName: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = if (userName.isNotEmpty()) "Hi, $userName 👋" else "Hi, 小可爱 👋",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "今天也要好好记账哦~",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TodaySummaryCard(
    income: BigDecimal,
    expense: BigDecimal,
    balance: BigDecimal,
    onClick: () -> Unit
) {
    MoeCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "今日收支",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // 收入
                Column {
                    Text(
                        text = "收入",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "¥${income.toPlainString()}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
                
                // 支出
                Column {
                    Text(
                        text = "支出",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "¥${expense.toPlainString()}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                
                // 结余
                Column {
                    Text(
                        text = "结余",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "¥${balance.toPlainString()}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (balance >= BigDecimal.ZERO) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthSummaryCard(
    income: BigDecimal,
    expense: BigDecimal,
    balance: BigDecimal,
    onClick: () -> Unit
) {
    MoeCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "本月收支",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // 收入
                Column {
                    Text(
                        text = "收入",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "¥${income.toPlainString()}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
                
                // 支出
                Column {
                    Text(
                        text = "支出",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "¥${expense.toPlainString()}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                
                // 结余
                Column {
                    Text(
                        text = "结余",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "¥${balance.toPlainString()}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (balance >= BigDecimal.ZERO) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AssetOverviewCard(
    totalAssets: BigDecimal,
    receivables: BigDecimal,
    payables: BigDecimal,
    onAssetsClick: () -> Unit,
    onReceivablesClick: () -> Unit,
    onPayablesClick: () -> Unit
) {
    MoeCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "资产概览",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // 资产总额
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onAssetsClick)
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "资产总额",
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "¥${totalAssets.toPlainString()}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            // 分割线
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
            
            // 债权总额
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onReceivablesClick)
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "债权总额",
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "¥${receivables.toPlainString()}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            // 分割线
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
            
            // 债务总额
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onPayablesClick)
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "债务总额",
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "¥${payables.toPlainString()}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun BudgetProgressCard(
    used: BigDecimal,
    total: BigDecimal,
    percentage: Float,
    isAlert: Boolean,
    onClick: () -> Unit
) {
    val animatedPercentage by animateFloatAsState(
        targetValue = percentage / 100f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 200f),
        label = "budget_progress"
    )
    
    MoeCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "预算进度",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
                if (isAlert) {
                    Text(
                        text = "⚠️ 即将超支",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // 进度条
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedPercentage)
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (isAlert) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.primary
                        )
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "已用 ¥${used.toPlainString()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "总额 ¥${total.toPlainString()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = "${String.format("%.1f", percentage)}%",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = if (isAlert) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun QuickActionsCard() {
    MoeCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "快捷记账",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                QuickActionButton(
                    icon = "🍜",
                    label = "餐饮",
                    onClick = { /* TODO */ }
                )
                QuickActionButton(
                    icon = "🚗",
                    label = "交通",
                    onClick = { /* TODO */ }
                )
                QuickActionButton(
                    icon = "🛒",
                    label = "购物",
                    onClick = { /* TODO */ }
                )
                QuickActionButton(
                    icon = "🎮",
                    label = "娱乐",
                    onClick = { /* TODO */ }
                )
                QuickActionButton(
                    icon = "💰",
                    label = "收入",
                    onClick = { /* TODO */ }
                )
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    icon: String,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = icon,
                fontSize = 24.sp
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AiAnalysisCard(onClick: () -> Unit) {
    MoeCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "AI 智能分析",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "让 AI 帮你分析消费习惯",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RecentTransactionsHeader(onViewAll: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onViewAll),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "最近交易",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "查看全部",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun TransactionItem(
    transaction: RecentTransaction,
    onClick: () -> Unit
) {
    MoeCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 分类图标
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = transaction.categoryIcon,
                    fontSize = 24.sp
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // 交易信息
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${transaction.categoryName} · ${transaction.date}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            // 金额
            Text(
                text = when (transaction.type) {
                    TransactionType.INCOME -> "+¥${transaction.amount.toPlainString()}"
                    TransactionType.EXPENSE -> "-¥${transaction.amount.toPlainString()}"
                    TransactionType.TRANSFER -> "¥${transaction.amount.toPlainString()}"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = when (transaction.type) {
                    TransactionType.INCOME -> MaterialTheme.colorScheme.tertiary
                    TransactionType.EXPENSE -> MaterialTheme.colorScheme.error
                    TransactionType.TRANSFER -> MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }
}

@Composable
private fun EmptyTransactionsCard() {
    MoeCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "📝",
                fontSize = 48.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "还没有交易记录",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "点击右下角按钮开始记账吧~",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ==========================================
// Preview
// ==========================================

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    MoeLedgerTheme {
        HomeScreen(
            viewModel = HomeViewModel(
                getDashboard = TODO(),
                getRecentTransactions = TODO(),
                getMonthlyOverview = TODO(),
                dispatchers = TODO()
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeContentPreview() {
    MoeLedgerTheme {
        HomeContent(
            data = HomeData(
                todayIncome = BigDecimal("128.50"),
                todayExpense = BigDecimal("45.80"),
                todayBalance = BigDecimal("82.70"),
                monthIncome = BigDecimal("8500.00"),
                monthExpense = BigDecimal("3200.50"),
                monthBalance = BigDecimal("5299.50"),
                totalAssets = BigDecimal("125000.00"),
                totalReceivables = BigDecimal("5000.00"),
                totalPayables = BigDecimal("2000.00"),
                budgetUsed = BigDecimal("2800.00"),
                budgetTotal = BigDecimal("3500.00"),
                budgetPercentage = 80f,
                budgetAlert = true,
                recentTransactions = listOf(
                    RecentTransaction(
                        id = "1",
                        title = "午餐 - 麦当劳",
                        amount = BigDecimal("35.50"),
                        type = TransactionType.EXPENSE,
                        categoryName = "餐饮",
                        categoryIcon = "🍜",
                        date = LocalDate.now()
                    ),
                    RecentTransaction(
                        id = "2",
                        title = "地铁充值",
                        amount = BigDecimal("100.00"),
                        type = TransactionType.EXPENSE,
                        categoryName = "交通",
                        categoryIcon = "🚗",
                        date = LocalDate.now()
                    ),
                    RecentTransaction(
                        id = "3",
                        title = "工资到账",
                        amount = BigDecimal("8500.00"),
                        type = TransactionType.INCOME,
                        categoryName = "工资",
                        categoryIcon = "💰",
                        date = LocalDate.now().minusDays(1)
                    )
                ),
                userName = "小可爱"
            ),
            onTransactionClick = {},
            onViewAllTransactions = {},
            onBudgetClick = {},
            onAssetsClick = {},
            onReceivablesClick = {},
            onPayablesClick = {},
            onAiAnalysisClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TodaySummaryCardPreview() {
    MoeLedgerTheme {
        TodaySummaryCard(
            income = BigDecimal("128.50"),
            expense = BigDecimal("45.80"),
            balance = BigDecimal("82.70"),
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BudgetProgressCardPreview() {
    MoeLedgerTheme {
        BudgetProgressCard(
            used = BigDecimal("2800.00"),
            total = BigDecimal("3500.00"),
            percentage = 80f,
            isAlert = true,
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun QuickActionsCardPreview() {
    MoeLedgerTheme {
        QuickActionsCard()
    }
}

@Preview(showBackground = true)
@Composable
private fun AiAnalysisCardPreview() {
    MoeLedgerTheme {
        AiAnalysisCard(onClick = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun TransactionItemPreview() {
    MoeLedgerTheme {
        TransactionItem(
            transaction = RecentTransaction(
                id = "1",
                title = "午餐 - 麦当劳",
                amount = BigDecimal("35.50"),
                type = TransactionType.EXPENSE,
                categoryName = "餐饮",
                categoryIcon = "🍜",
                date = LocalDate.now()
            ),
            onClick = {}
        )
    }
}
