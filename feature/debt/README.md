# Debt Module - 债务管理模块

## 目录结构

```
feature/debt/
├── build.gradle.kts
├── README.md
└── src/main/java/com/moeteam/moeledger/debt/
    ├── presentation/                          # 表现层
    │   ├── DebtUiState.kt                    # UI状态定义
    │   ├── DebtViewModel.kt                  # ViewModel
    │   ├── DebtListScreen.kt                 # 列表Screen
    │   ├── DebtDetailScreen.kt               # 详情Screen
    │   ├── AddDebtScreen.kt                  # 添加/编辑Screen
    │   ├── RepaymentScreen.kt                # 还款Screen
    │   ├── DebtStatsScreen.kt                # 统计Screen
    │   └── components/                       # 组件
    │
    ├── domain/                                # 领域层
    │   ├── model/
    │   │   └── DebtModels.kt                 # 领域模型
    │   ├── repository/
    │   │   └── DebtRepository.kt             # Repository接口
    │   └── usecase/
    │       └── DebtUseCases.kt               # UseCase
    │
    ├── data/                                  # 数据层
    │   ├── local/
    │   │   ├── entity/
    │   │   │   └── DebtEntities.kt           # Room Entity
    │   │   └── dao/
    │   │       └── DebtDao.kt                # Room DAO
    │   └── repository/
    │       └── DebtRepositoryImpl.kt         # Repository实现
    │
    ├── di/                                    # 依赖注入
    │   └── DebtModule.kt                     # Hilt Module
    │
    ├── notification/                          # 通知提醒
    │   └── DebtNotificationManager.kt        # 通知管理器
    │
    └── navigation/                            # 导航
        └── DebtNavigation.kt                 # 导航图
```

## 功能模块

### 1. 借贷类型

| 类型 | 说明 | 图标 |
|------|------|------|
| RECEIVABLE | 债权 - 别人借我钱 | 📥 |
| PAYABLE | 债务 - 我借别人钱 | 📤 |

### 2. 借贷状态

| 状态 | 说明 |
|------|------|
| ACTIVE | 进行中 |
| SETTLED | 已结清 |
| OVERDUE | 逾期 |
| WRITTEN_OFF | 坏账 |

### 3. 利息类型

| 类型 | 说明 | 计算公式 |
|------|------|---------|
| NONE | 无利息 | - |
| FIXED | 固定利息 | 固定金额 |
| SIMPLE | 单利 | P × r × t |
| COMPOUND | 复利 | P × (1 + r)^t - P |

### 4. 支付方式

| 方式 | 说明 |
|------|------|
| CASH | 现金 |
| BANK_TRANSFER | 银行转账 |
| ALIPAY | 支付宝 |
| WECHAT | 微信 |
| CHECK | 支票 |
| OTHER | 其他 |

## 功能特性

### 1. 记录别人借我钱 (债权)

- 记录对方姓名、联系方式
- 记录借款金额、日期
- 设置到期日期
- 添加备注
- 上传收据图片

### 2. 记录我借别人钱 (债务)

- 记录对方姓名、联系方式
- 记录借款金额、日期
- 设置到期日期
- 添加备注
- 上传借条图片

### 3. 部分还款

- 输入还款金额
- 选择支付方式
- 选择还款账户
- 记录还款日期
- 自动计算剩余金额

### 4. 全部还款

- 一键结清
- 自动标记为已结清
- 记录结清日期

### 5. 逾期提醒

- 自动检测逾期借贷
- 推送逾期通知
- 显示逾期天数
- 可配置提前提醒天数

### 6. 利息记录

- 支持多种利息类型
- 自动计算应计利息
- 利息和本金分开记录

### 7. 借款历史

- 完整的借贷记录列表
- 支持按类型筛选
- 支持按状态筛选
- 支持搜索

### 8. 还款历史

- 每笔借贷的还款记录
- 还款金额统计
- 还款时间线

### 9. 统计分析

- 总债权/债务统计
- 进行中/逾期统计
- 月度趋势分析
- 对方统计分析

## 架构设计

### MVVM + Clean Architecture

```
┌─────────────────────────────────────────────┐
│                 Presentation Layer           │
│  ┌──────────┐    ┌──────────────┐          │
│  │   UI     │◄───│  ViewModel   │          │
│  │ (Compose)│    │  (StateFlow) │          │
│  └──────────┘    └──────┬───────┘          │
│                         │                   │
├─────────────────────────┼───────────────────┤
│                 Domain Layer                │
│  ┌──────────────┐    ┌──────────────┐      │
│  │   UseCase    │◄───│   Model      │      │
│  └──────┬───────┘    └──────────────┘      │
│         │                                   │
├─────────┼───────────────────────────────────┤
│                 Data Layer                   │
│  ┌──────────────┐    ┌──────────────┐      │
│  │ Repository   │───►│ Local/Remote │      │
│  │  Impl        │    │ DataSource   │      │
│  └──────────────┘    └──────────────┘      │
└─────────────────────────────────────────────┘
```

## 数据模型

### Debt
```kotlin
data class Debt(
    val id: String,
    val type: DebtType,
    val counterparty: String,
    val amount: BigDecimal,
    val settledAmount: BigDecimal,
    val remainingAmount: BigDecimal,
    val accountId: String,
    val startDate: LocalDate,
    val dueDate: LocalDate?,
    val status: DebtStatus,
    val interestType: InterestType,
    val interestRate: BigDecimal,
    val interestAmount: BigDecimal,
    val note: String,
    val reminderEnabled: Boolean,
    val reminderDaysBefore: Int
)
```

### Repayment
```kotlin
data class Repayment(
    val id: String,
    val debtId: String,
    val amount: BigDecimal,
    val principal: BigDecimal,
    val interest: BigDecimal,
    val paymentMethod: PaymentMethod,
    val accountId: String,
    val date: LocalDate,
    val note: String
)
```

### DebtSummary
```kotlin
data class DebtSummary(
    val totalReceivable: BigDecimal,
    val totalPayable: BigDecimal,
    val activeReceivable: BigDecimal,
    val activePayable: BigDecimal,
    val overdueReceivable: BigDecimal,
    val overduePayable: BigDecimal,
    val settledAmount: BigDecimal,
    val totalInterest: BigDecimal,
    val receivableCount: Int,
    val payableCount: Int,
    val overdueCount: Int
)
```

## 通知提醒

### 通知渠道

| 渠道 | 说明 | 重要性 |
|------|------|--------|
| debt_overdue | 逾期提醒 | 高 |
| debt_due_soon | 即将到期 | 默认 |
| debt_repayment | 还款提醒 | 低 |

### 通知类型

1. **逾期通知** - 借贷逾期时推送
2. **即将到期通知** - 到期前N天推送
3. **还款成功通知** - 还款操作后推送

### 定时检查

使用 WorkManager 每日检查：
- 检测逾期借贷
- 检测即将到期借贷
- 推送相应通知

## 导航

```kotlin
// 路由定义
object DebtRoutes {
    const val DEBT_LIST = "debts"
    const val DEBT_DETAIL = "debt/{debtId}"
    const val ADD_DEBT = "add_debt"
    const val REPAYMENT = "repayment/{debtId}"
    const val DEBT_STATS = "debt_stats"
}

// 导航扩展函数
fun NavController.navigateToDebtList() {
    navigate(DebtRoutes.DEBT_LIST)
}

fun NavController.navigateToDebtDetail(debtId: String) {
    navigate(DebtRoutes.debtDetail(debtId))
}

fun NavController.navigateToAddDebt() {
    navigate(DebtRoutes.ADD_DEBT)
}

fun NavController.navigateToRepayment(debtId: String) {
    navigate(DebtRoutes.repayment(debtId))
}

fun NavController.navigateToDebtStats() {
    navigate(DebtRoutes.DEBT_STATS)
}
```

## 预览

```kotlin
@Preview(showBackground = true)
@Composable
private fun DebtSummaryCardPreview() {
    MoeLedgerTheme {
        DebtSummaryCard(
            summary = DebtSummary(
                totalReceivable = BigDecimal("5000"),
                totalPayable = BigDecimal("3000"),
                activeReceivable = BigDecimal("2000"),
                activePayable = BigDecimal("1000"),
                overdueReceivable = BigDecimal("500"),
                overduePayable = BigDecimal("0")
            ),
            onReceivablesClick = {},
            onPayablesClick = {}
        )
    }
}
```

## 测试

### 单元测试

```kotlin
class CreateDebtUseCaseTest : TestCase() {
    private lateinit var useCase: CreateDebtUseCase
    private lateinit var repository: DebtRepository
    
    @Before
    fun setup() {
        repository = mock()
        useCase = CreateDebtUseCase(repository)
    }
    
    @Test
    fun `create debt success`() = runTest {
        val params = CreateDebtUseCase.Params(
            type = DebtType.PAYABLE,
            counterparty = "张三",
            amount = BigDecimal("1000"),
            accountId = "cash"
        )
        whenever(repository.createDebt(any())).thenReturn(MoeResult.Success("id"))
        
        val result = useCase(params)
        
        assertTrue(result is MoeResult.Success)
    }
    
    @Test
    fun `create debt with invalid amount fails`() = runTest {
        val params = CreateDebtUseCase.Params(
            type = DebtType.PAYABLE,
            counterparty = "张三",
            amount = BigDecimal("-100"),
            accountId = "cash"
        )
        
        val result = useCase(params)
        
        assertTrue(result is MoeResult.Error)
    }
}
```

### 通知测试

```kotlin
class DebtNotificationManagerTest {
    private lateinit var manager: DebtNotificationManager
    private lateinit var context: Context
    
    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        manager = DebtNotificationManager(context)
    }
    
    @Test
    fun `show overdue notification`() {
        val debts = listOf(
            Debt(
                id = "1",
                type = DebtType.PAYABLE,
                counterparty = "张三",
                amount = BigDecimal("1000"),
                remainingAmount = BigDecimal("500"),
                dueDate = LocalDate.now().minusDays(5)
            )
        )
        
        manager.showOverdueNotification(debts)
        // 验证通知已创建
    }
}
```

## 注意事项

1. **权限**: 需要通知权限才能显示通知
2. **时区**: 日期计算需要考虑时区
3. **精度**: 金额使用 BigDecimal 避免精度问题
4. **并发**: 还款操作需要处理并发冲突
5. **备份**: 借贷数据支持导出备份
6. **隐私**: 对方联系方式需要加密存储

## 扩展功能

### 未来可扩展

1. **联系人集成** - 从通讯录选择对方
2. **短信提醒** - 发送短信提醒对方
3. **借条生成** - 自动生成借条图片
4. **法律提醒** - 逾期法律风险提示
5. **多币种** - 支持不同货币借贷
6. **分期还款** - 支持分期还款计划
7. **利息计算器** - 可视化利息计算
8. **数据导出** - Excel/PDF 导出
