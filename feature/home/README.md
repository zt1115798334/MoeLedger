# Home Module - 首页模块

## 目录结构

```
feature/home/
├── build.gradle.kts
├── src/main/java/com/moeteam/moeledger/home/
│   ├── presentation/                    # 表现层
│   │   ├── HomeUiState.kt              # UI状态定义
│   │   ├── HomeEvent.kt                # UI事件定义
│   │   ├── HomeViewModel.kt            # ViewModel
│   │   ├── HomeScreen.kt               # Screen Composable
│   │   └── components/                 # 组件 (可选)
│   │
│   ├── domain/                          # 领域层
│   │   ├── model/
│   │   │   └── HomeDomainModels.kt     # 领域模型
│   │   ├── repository/
│   │   │   └── HomeRepository.kt       # Repository接口
│   │   └── usecase/
│   │       └── HomeUseCases.kt         # UseCase
│   │
│   ├── data/                            # 数据层
│   │   ├── local/
│   │   │   └── DashboardCache.kt       # 本地缓存
│   │   ├── remote/
│   │   │   └── HomeApi.kt              # 网络API
│   │   └── repository/
│   │       └── HomeRepositoryImpl.kt   # Repository实现
│   │
│   ├── di/                              # 依赖注入
│   │   └── HomeModule.kt               # Hilt Module
│   │
│   └── navigation/                      # 导航
│       └── HomeNavigation.kt           # 导航图
```

## 功能模块

### 1. 今日收支
- 显示今日收入、支出、结余
- 点击可跳转到交易列表

### 2. 本月收支
- 显示本月收入、支出、结余
- 点击可跳转到交易列表

### 3. 资产总额
- 显示总资产
- 点击可跳转到资产管理

### 4. 债权总额
- 显示待收回款项
- 点击可跳转到债权管理

### 5. 债务总额
- 显示待还欠款
- 点击可跳转到债务管理

### 6. 预算进度
- 显示预算使用百分比
- 超过80%显示预警
- 点击可跳转到预算详情

### 7. 最近交易
- 显示最近10条交易记录
- 支持下拉刷新
- 点击可查看交易详情
- 点击"查看全部"跳转到交易列表

### 8. 快捷记账
- 提供常用分类快捷入口
- 点击可快速添加交易

### 9. AI分析入口
- 显示AI分析卡片
- 点击可跳转到AI分析页面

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
sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(val data: HomeData) : HomeUiState
    data class Error(val message: String?) : HomeUiState
}

// Event
sealed interface HomeEvent {
    data object Refresh : HomeEvent
    data class NavigateToTransaction(val id: String) : HomeEvent
    // ...
}

// ViewModel
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getDashboard: GetDashboardUseCase,
    private val getRecentTransactions: GetRecentTransactionsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    private val _events = MutableSharedFlow<HomeEvent>()
    val events: SharedFlow<HomeEvent> = _events.asSharedFlow()
}
```

## 依赖注入

```kotlin
@Module
@InstallIn(SingletonComponent::class)
abstract class HomeModule {
    @Binds
    @Singleton
    abstract fun bindHomeRepository(
        impl: HomeRepositoryImpl
    ): HomeRepository
}
```

## 导航

```kotlin
// 路由定义
object HomeRoutes {
    const val HOME = "home"
    const val TRANSACTION_DETAIL = "transaction/{transactionId}"
    // ...
}

// 导航扩展函数
fun NavController.navigateToHome() {
    navigate(HomeRoutes.HOME)
}

// NavGraph
fun NavGraphBuilder.homeGraph(navController: NavController) {
    composable(HomeRoutes.HOME) {
        HomeScreen(viewModel = hiltViewModel())
    }
}
```

## 使用示例

### 在主应用中使用

```kotlin
@Composable
fun MainScreen() {
    val navController = rememberNavController()
    
    Scaffold(
        bottomBar = { BottomNavigationBar(navController) }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = HomeRoutes.HOME,
            modifier = Modifier.padding(padding)
        ) {
            homeGraph(navController = navController)
            // 其他模块...
        }
    }
}
```

### 在ViewModel中处理事件

```kotlin
viewModel.events.collect { event ->
    when (event) {
        is HomeEvent.NavigateToTransaction -> {
            navController.navigateToTransactionDetail(event.id)
        }
        is HomeEvent.ShowError -> {
            snackbarHostState.showSnackbar(event.message)
        }
        // ...
    }
}
```

## 预览

```kotlin
@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    MoeLedgerTheme {
        HomeScreen(viewModel = hiltViewModel())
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
                // ...
            ),
            onTransactionClick = {},
            // ...
        )
    }
}
```

## 测试

### 单元测试

```kotlin
class HomeViewModelTest : TestCase() {
    private lateinit var viewModel: HomeViewModel
    private lateinit var getDashboard: GetDashboardUseCase
    private lateinit var getRecentTransactions: GetRecentTransactionsUseCase
    
    @Before
    fun setup() {
        getDashboard = mock()
        getRecentTransactions = mock()
        viewModel = HomeViewModel(getDashboard, getRecentTransactions)
    }
    
    @Test
    fun `load data success`() = runTest {
        // Given
        val summary = DashboardSummary(...)
        whenever(getDashboard()).thenReturn(MoeResult.Success(summary))
        
        // When
        viewModel.onEvent(HomeEvent.Refresh)
        
        // Then
        val state = viewModel.uiState.value
        assertTrue(state is HomeUiState.Success)
    }
}
```

### UI测试

```kotlin
class HomeScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Test
    fun displayLoadingState() {
        composeTestRule.setContent {
            MoeLedgerTheme {
                HomeScreen(viewModel = ...)
            }
        }
        
        composeTestRule.onNodeWithText("加载中...").assertIsDisplayed()
    }
}
```

## 注意事项

1. **状态管理**: 使用 `StateFlow` 管理UI状态，使用 `SharedFlow` 处理一次性事件
2. **依赖注入**: 使用 Hilt 进行依赖注入，确保模块独立性
3. **导航**: 使用 Navigation Compose 进行页面导航，支持类型安全
4. **预览**: 所有组件都应提供 `@Preview` 注解，便于开发调试
5. **测试**: 编写单元测试和UI测试，确保代码质量
