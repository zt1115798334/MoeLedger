# Transaction Module - 记账模块

## 目录结构

```
feature/transaction/
├── build.gradle.kts
├── README.md
└── src/main/java/com/moeteam/moeledger/transaction/
    ├── presentation/                          # 表现层
    │   ├── TransactionUiState.kt             # UI状态定义
    │   ├── TransactionEvent.kt               # UI事件定义
    │   ├── TransactionViewModel.kt           # ViewModel
    │   ├── AddTransactionScreen.kt           # 添加/编辑交易Screen
    │   └── components/                       # 组件
    │
    ├── domain/                                # 领域层
    │   ├── model/
    │   │   └── TransactionModels.kt          # 领域模型
    │   ├── repository/
    │   │   └── TransactionRepository.kt      # Repository接口
    │   └── usecase/
    │       └── TransactionUseCases.kt        # UseCase
    │
    ├── data/                                  # 数据层
    │   ├── local/
    │   │   ├── entity/
    │   │   │   └── TransactionEntities.kt    # Room Entity
    │   │   └── dao/
    │   │       └── TransactionDao.kt         # Room DAO
    │   ├── remote/
    │   │   └── dto/
    │   │       └── TransactionDto.kt         # 网络DTO
    │   └── repository/
    │       └── TransactionRepositoryImpl.kt  # Repository实现
    │
    ├── di/                                    # 依赖注入
    │   └── TransactionModule.kt              # Hilt Module
    │
    └── navigation/                            # 导航
        └── TransactionNavigation.kt          # 导航图
```

## 功能模块

### 1. 支持的交易类型

| 类型 | 说明 | 必填字段 |
|------|------|---------|
| INCOME | 收入 | 金额、分类、账户 |
| EXPENSE | 支出 | 金额、分类、账户 |
| TRANSFER | 转账 | 金额、源账户、目标账户 |

### 2. 支持的功能

#### 2.1 基础功能
- ✅ 收入/支出/转账
- ✅ 分类选择 (支持二级分类)
- ✅ 标签管理
- ✅ 备注
- ✅ 图片附件
- ✅ 定位信息
- ✅ 多账户支持
- ✅ 多货币支持

#### 2.2 特殊模式
- ✅ **快速记账** - 简化流程，快速记录
- ✅ **模板记账** - 从模板创建交易
- ✅ **周期记账** - 支持每日/每周/每月/每年
- ✅ **语音记账** - 预留接口，支持语音识别

### 3. 界面功能

#### 3.1 金额输入
- 自定义数字键盘
- 支持小数点
- 实时金额校验
- 多货币切换

#### 3.2 分类选择
- 二级分类支持
- 分类图标
- 分类搜索
- 最近使用分类

#### 3.3 标签管理
- 多选标签
- 创建新标签
- 标签颜色自定义
- 标签搜索

#### 3.4 附件管理
- 图片选择
- 拍照添加
- 附件预览
- 附件删除

#### 3.5 位置信息
- 自动获取位置
- 位置名称显示
- 手动清除位置

#### 3.6 周期性记账
- 每日/每周/每月/每年
- 自定义间隔
- 开始/结束日期
- 循环规则预览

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

### 状态管理

```kotlin
// UiState
data class AddTransactionUiState(
    val type: TransactionType,
    val amount: String,
    val selectedCategoryId: String?,
    val selectedAccountId: String?,
    val date: LocalDate,
    val time: LocalTime,
    val note: String,
    val selectedTags: List<Tag>,
    val attachments: List<Attachment>,
    val isRecurring: Boolean,
    val recurringRule: RecurringRule?,
    // ...
)

// Event
sealed interface AddTransactionEvent {
    data class SetType(val type: TransactionType) : AddTransactionEvent
    data class SetAmount(val amount: String) : AddTransactionEvent
    data class SelectCategory(val categoryId: String) : AddTransactionEvent
    data object Save : AddTransactionEvent
    // ...
}

// ViewModel
@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val createTransaction: CreateTransactionUseCase,
    private val getCategories: GetCategoriesUseCase,
    // ...
) : ViewModel() {
    private val _uiState = MutableStateFlow(AddTransactionUiState())
    val uiState: StateFlow<AddTransactionUiState> = _uiState.asStateFlow()
    
    fun onEvent(event: AddTransactionEvent) {
        when (event) {
            is AddTransactionEvent.SetType -> { /* ... */ }
            is AddTransactionEvent.SetAmount -> { /* ... */ }
            // ...
        }
    }
}
```

## 数据模型

### Transaction
```kotlin
data class Transaction(
    val id: String,
    val type: TransactionType,
    val amount: BigDecimal,
    val categoryId: String?,
    val accountId: String,
    val toAccountId: String?,
    val date: LocalDate,
    val time: LocalTime,
    val note: String,
    val tags: List<Tag>,
    val attachments: List<Attachment>,
    val latitude: Double?,
    val longitude: Double?,
    val locationName: String?,
    val currency: Currency,
    val isRecurring: Boolean,
    val recurringRule: RecurringRule?,
    val createdAt: Instant,
    val updatedAt: Instant
)
```

### Tag
```kotlin
data class Tag(
    val id: String,
    val name: String,
    val color: String,
    val icon: String?
)
```

### Attachment
```kotlin
data class Attachment(
    val id: String,
    val uri: String,
    val type: AttachmentType,
    val fileName: String,
    val fileSize: Long,
    val mimeType: String?,
    val thumbnailUri: String?
)
```

### Currency
```kotlin
data class Currency(
    val code: String,
    val symbol: String,
    val name: String
) {
    companion object {
        val CNY = Currency("CNY", "¥", "人民币")
        val USD = Currency("USD", "$", "美元")
        // ...
    }
}
```

### RecurringRule
```kotlin
data class RecurringRule(
    val frequency: RecurringFrequency,
    val interval: Int,
    val startDate: LocalDate,
    val endDate: LocalDate?,
    val dayOfMonth: Int?,
    val dayOfWeek: Int?,
    val monthOfYear: Int?
)

enum class RecurringFrequency {
    DAILY, WEEKLY, MONTHLY, YEARLY
}
```

## 语音记账接口

```kotlin
interface VoiceTransactionParser {
    suspend fun parse(voiceInput: String): VoiceParseResult
}

data class VoiceParseResult(
    val amount: BigDecimal?,
    val type: TransactionType?,
    val categoryName: String?,
    val note: String?,
    val confidence: Float,
    val rawText: String
)
```

### 使用示例

```kotlin
// 集成语音识别
class VoiceTransactionParserImpl @Inject constructor(
    private val speechRecognizer: SpeechRecognizer
) : VoiceTransactionParser {
    
    override suspend fun parse(voiceInput: String): VoiceParseResult {
        // 1. 识别金额
        val amount = extractAmount(voiceInput)
        
        // 2. 识别类型
        val type = when {
            voiceInput.contains("收入") || voiceInput.contains("收到") -> TransactionType.INCOME
            voiceInput.contains("转账") -> TransactionType.TRANSFER
            else -> TransactionType.EXPENSE
        }
        
        // 3. 识别分类
        val category = matchCategory(voiceInput)
        
        // 4. 提取备注
        val note = extractNote(voiceInput)
        
        return VoiceParseResult(
            amount = amount,
            type = type,
            categoryName = category,
            note = note,
            confidence = 0.85f,
            rawText = voiceInput
        )
    }
}
```

## 导航

```kotlin
// 路由定义
object TransactionRoutes {
    const val ADD_TRANSACTION = "add_transaction"
    const val EDIT_TRANSACTION = "edit_transaction/{transactionId}"
    const val QUICK_ADD = "quick_add"
    const val TEMPLATE_ADD = "template_add/{templateId}"
    const val VOICE_ADD = "voice_add"
}

// 导航扩展函数
fun NavController.navigateToAddTransaction() {
    navigate(TransactionRoutes.ADD_TRANSACTION)
}

fun NavController.navigateToQuickAdd() {
    navigate(TransactionRoutes.QUICK_ADD)
}

fun NavController.navigateToTemplateAdd(templateId: String) {
    navigate(TransactionRoutes.templateAdd(templateId))
}

fun NavController.navigateToVoiceAdd() {
    navigate(TransactionRoutes.VOICE_ADD)
}

// NavGraph
fun NavGraphBuilder.transactionGraph(navController: NavController) {
    composable(TransactionRoutes.ADD_TRANSACTION) {
        AddTransactionScreen(viewModel = hiltViewModel())
    }
    // ...
}
```

## 预览

```kotlin
@Preview(showBackground = true)
@Composable
private fun AddTransactionScreenPreview() {
    MoeLedgerTheme {
        AddTransactionScreen(viewModel = TODO())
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
```

## 测试

### 单元测试

```kotlin
class CreateTransactionUseCaseTest : TestCase() {
    private lateinit var useCase: CreateTransactionUseCase
    private lateinit var repository: TransactionRepository
    
    @Before
    fun setup() {
        repository = mock()
        useCase = CreateTransactionUseCase(repository)
    }
    
    @Test
    fun `create transaction success`() = runTest {
        // Given
        val params = CreateTransactionUseCase.Params(
            type = "EXPENSE",
            amount = BigDecimal("100"),
            categoryId = "food",
            accountId = "cash",
            date = LocalDate.now()
        )
        whenever(repository.createTransaction(any())).thenReturn(MoeResult.Success("id"))
        
        // When
        val result = useCase(params)
        
        // Then
        assertTrue(result is MoeResult.Success)
    }
    
    @Test
    fun `create transaction with invalid amount fails`() = runTest {
        val params = CreateTransactionUseCase.Params(
            type = "EXPENSE",
            amount = BigDecimal("-100"),
            categoryId = "food",
            accountId = "cash"
        )
        
        val result = useCase(params)
        
        assertTrue(result is MoeResult.Error)
    }
}
```

### UI测试

```kotlin
class AddTransactionScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Test
    fun displayAmountInput() {
        composeTestRule.setContent {
            MoeLedgerTheme {
                AmountInputSection(
                    amount = "100",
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
        
        composeTestRule.onNodeWithText("¥100").assertIsDisplayed()
    }
    
    @Test
    fun clickNumberButtonUpdatesAmount() {
        var amount = ""
        composeTestRule.setContent {
            MoeLedgerTheme {
                AmountInputSection(
                    amount = amount,
                    amountError = null,
                    currency = Currency.CNY,
                    onAmountChange = { amount = it },
                    onAppendDigit = { amount += it },
                    onDeleteDigit = { amount = amount.dropLast(1) },
                    onClearAmount = { amount = "" },
                    onCurrencyClick = {}
                )
            }
        }
        
        composeTestRule.onNodeWithText("1").performClick()
        assert(amount == "1")
    }
}
```

## 注意事项

1. **状态管理**: 使用 `StateFlow` 管理UI状态，使用 `SharedFlow` 处理一次性事件
2. **依赖注入**: 使用 Hilt 进行依赖注入，确保模块独立性
3. **导航**: 使用 Navigation Compose 进行页面导航，支持类型安全
4. **预览**: 所有组件都应提供 `@Preview` 注解，便于开发调试
5. **测试**: 编写单元测试和UI测试，确保代码质量
6. **语音记账**: 预留接口，支持后续集成语音识别功能
7. **多货币**: 支持多种货币，汇率可配置
8. **周期记账**: 支持多种周期规则，灵活配置
