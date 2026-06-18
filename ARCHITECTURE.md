# MoeLedger 企业级个人财务管理APP 架构设计文档

> 版本: 1.0.0  
> 技术栈: Kotlin 2.x + Jetpack Compose + Clean Architecture  
> 设计日期: 2026-06-12

---

## 1. 项目目录结构

```
MoeLedger/
├── app/                              # 壳模块 (Application Shell)
│   ├── src/main/
│   │   ├── java/com/moeteam/moeledger/
│   │   │   ├── MoeLedgerApp.kt                    # Application 入口
│   │   │   ├── MainActivity.kt                    # 单 Activity
│   │   │   ├── navigation/
│   │   │   │   ├── MoeNavHost.kt                  # 全局导航图
│   │   │   │   ├── Screen.kt                      # 路由枚举定义
│   │   │   │   └── DeepLink.kt                    # Deep Link 定义
│   │   │   └── di/
│   │   │       └── AppModule.kt                   # 全局 Hilt Module
│   │   └── res/
│   │       └── ...
│   ├── build.gradle.kts
│   └── proguard-rules.pro
│
├── core/                             # 核心层 (无业务逻辑)
│   ├── common/                       # 通用工具
│   │   └── src/main/java/.../
│   │       ├── result/
│   │       │   ├── MoeResult.kt                   # 统一 Result 封装
│   │       │   └── MoeError.kt                    # 错误码枚举
│   │       ├── dispatcher/
│   │       │   └── MoeDispatcher.kt               # CoroutineDispatcher 注入
│   │       ├── extension/
│   │       │   ├── FlowExtensions.kt              # Flow 操作符扩展
│   │       │   ├── DateExtensions.kt              # 日期处理扩展
│   │       │   └── ContextExtensions.kt
│   │       ├── di/
│   │       │   └── CommonModule.kt
│   │       └── util/
│   │           ├── MoneyFormatter.kt              # 金额格式化
│   │           ├── PercentageCalculator.kt
│   │           └── UUIDGenerator.kt
│   │
│   ├── data/                        # 数据层公共组件
│   │   └── src/main/java/.../
│   │       ├── datasource/
│   │       │   ├── LocalDataSource.kt             # 本地数据源接口
│   │       │   └── RemoteDataSource.kt            # 远程数据源接口
│   │       ├── datastore/
│   │       │   ├── PreferencesManager.kt          # DataStore 封装
│   │       │   └── UserPreferences.kt
│   │       └── offline/
│   │           ├── NetworkMonitor.kt              # 网络状态监听
│   │           └── OfflineQueue.kt                # 离线操作队列
│   │
│   ├── domain/                       # 领域层公共组件
│   │   └── src/main/java/.../
│   │       ├── model/
│   │       │   ├── BaseEntity.kt                  # 基础实体 (id, createdAt, updatedAt)
│   │       │   ├── BaseDomainModel.kt             # 领域模型基类
│   │       │   └── SyncStatus.kt                 # 同步状态枚举
│   │       ├── repository/
│   │       │   └── BaseRepository.kt              # Repository 基础接口
│   │       ├── usecase/
│   │       │   ├── BaseUseCase.kt                 # UseCase 基类
│   │       │   ├── FlowUseCase.kt                 # 返回 Flow 的 UseCase
│   │       │   └── OneShotUseCase.kt              # 单次结果 UseCase
│   │       └── mapper/
│   │           └── DomainMapper.kt                # 领域模型映射接口
│   │
│   ├── database/                     # Room 数据库
│   │   └── src/main/java/.../
│   │       ├── MoeDatabase.kt                     # @Database 定义
│   │       ├── converter/
│   │       │   ├── DateConverter.kt
│   │       │   ├── BigDecimalConverter.kt
│   │       │   └── EnumConverter.kt
│   │       ├── migration/
│   │       │   ├── Migrations.kt                  # Migration 策略
│   │       │   └── AutoMigrationConfig.kt
│   │       ├── dao/                               # DAO 接口 (由 feature 模块提供实现)
│   │       │   └── (各 feature 提供自己的 DAO)
│   │       └── callback/
│   │           └── DatabaseCallback.kt            # 数据库初始化钩子
│   │
│   ├── network/                      # 网络层
│   │   └── src/main/java/.../
│   │       ├── MoeApiClient.kt                    # Retrofit 封装
│   │       ├── interceptor/
│   │       │   ├── AuthInterceptor.kt             # Token 自动附加
│   │       │   ├── HeaderInterceptor.kt           # 公共请求头
│   │       │   ├── LogInterceptor.kt              # 日志拦截器
│   │       │   └── OfflineInterceptor.kt          # 离线降级
│   │       ├── serializer/
│   │       │   └── MoeKotlinxSerializer.kt        # Kotlinx Serialization 配置
│   │       ├── di/
│   │       │   └── NetworkModule.kt               # Hilt 网络注入
│   │       ├── response/
│   │       │   ├── ApiResponse.kt                 # 统一响应包装
│   │       │   ├── PagedResponse.kt               # 分页响应
│   │       │   └── ErrorResponse.kt               # 错误响应体
│   │       └── interceptor/
│   │           └── CacheInterceptor.kt            # OkHttp 缓存策略
│   │
│   ├── ui/                           # UI 公共组件
│   │   └── src/main/java/.../
│   │       ├── theme/
│   │       │   ├── MoeTheme.kt                    # 主题定义
│   │       │   ├── Color.kt
│   │       │   ├── Type.kt
│   │       │   └── Shape.kt
│   │       ├── component/                         # 可复用 Compose 组件
│   │       │   ├── button/
│   │       │   │   ├── MoeButton.kt
│   │       │   │   ├── MoeOutlinedButton.kt
│   │       │   │   └── MoeTextButton.kt
│   │       │   ├── input/
│   │       │   │   ├── MoeTextField.kt
│   │       │   │   ├── MoeDropdownField.kt
│   │       │   │   └── AmountInput.kt
│   │       │   ├── card/
│   │       │   │   ├── MoeCard.kt
│   │       │   │   ├── SummaryCard.kt
│   │       │   │   └── AccountCard.kt
│   │       │   ├── chart/
│   │       │   │   ├── PieChartView.kt            # MPAndroidChart Compose 包装
│   │       │   │   ├── BarChartView.kt
│   │       │   │   ├── LineChartView.kt
│   │       │   │   └── chart/
│   │       │   │       └── ChartDataMapper.kt
│   │       │   ├── list/
│   │       │   │   ├── MoeLazyColumn.kt
│   │       │   │   ├── LoadMoreList.kt
│   │       │   │   └── SwipeActionList.kt
│   │       │   ├── loading/
│   │       │   │   ├── ShimmerLoading.kt
│   │       │   │   └── MoeProgressIndicator.kt
│   │       │   ├── dialog/
│   │       │   │   ├── MoeDialog.kt
│   │       │   │   └── ConfirmDialog.kt
│   │       │   └── empty/
│   │       │       ├── EmptyState.kt
│   │       │       └── ErrorState.kt
│   │       ├── screen/
│   │       │   └── BaseScreen.kt                  # 基础 Screen 脚手架
│   │       └── preview/
│   │           └── PreviewData.kt                 # 预览数据
│   │
│   └── plugin/                       # 插件化核心
│       └── src/main/java/.../
│           ├── PluginManager.kt                   # 插件管理器
│           ├── PluginRegistry.kt                  # 插件注册中心
│           ├── PluginLoader.kt                    # 动态加载器
│           ├── PluginConfig.kt                    # 插件配置
│           └── PluginLifecycle.kt                 # 插件生命周期
│
├── feature/                          # 功能模块 (各自独立)
│   ├── auth/                         # 认证模块
│   │   ├── build.gradle.kts
│   │   └── src/main/java/.../auth/
│   │       ├── data/
│   │       │   ├── remote/
│   │       │   │   ├── AuthApi.kt                 # Retrofit 接口
│   │       │   │   └── AuthDataSource.kt
│   │       │   └── repository/
│   │       │       └── AuthRepositoryImpl.kt
│   │       ├── domain/
│   │       │   ├── model/
│   │       │   │   ├── User.kt
│   │       │   │   ├── LoginRequest.kt
│   │       │   │   └── AuthToken.kt
│   │       │   ├── repository/
│   │       │   │   └── AuthRepository.kt
│   │       │   └── usecase/
│   │       │       ├── LoginUseCase.kt
│   │       │       ├── RegisterUseCase.kt
│   │       │       ├── RefreshTokenUseCase.kt
│   │       │       └── LogoutUseCase.kt
│   │       ├── presentation/
│   │       │   ├── LoginScreen.kt
│   │       │   ├── RegisterScreen.kt
│   │       │   ├── AuthViewModel.kt
│   │       │   └── AuthUiState.kt
│   │       └── di/
│   │           └── AuthModule.kt
│   │
│   ├── home/                         # 首页/仪表盘
│   │   └── src/main/java/.../home/
│   │       ├── data/
│   │       │   ├── local/
│   │       │   │   ├── HomeDao.kt
│   │       │   │   └── HomeLocalDataSource.kt
│   │       │   └── repository/
│   │       │       └── HomeRepositoryImpl.kt
│   │       ├── domain/
│   │       │   ├── model/
│   │       │   │   ├── DashboardSummary.kt
│   │       │   │   ├── RecentTransaction.kt
│   │       │   │   └── MonthlyOverview.kt
│   │       │   ├── repository/
│   │       │   │   └── HomeRepository.kt
│   │       │   └── usecase/
│   │       │       ├── GetDashboardUseCase.kt
│   │       │       ├── GetRecentTransactionsUseCase.kt
│   │       │       └── GetMonthlyOverviewUseCase.kt
│   │       ├── presentation/
│   │       │   ├── HomeScreen.kt
│   │       │   ├── HomeViewModel.kt
│   │       │   ├── HomeUiState.kt
│   │       │   └── components/
│   │       │       ├── BalanceCard.kt
│   │       │       ├── QuickActions.kt
│   │       │       └── TransactionSummary.kt
│   │       └── di/
│   │           └── HomeModule.kt
│   │
│   ├── transaction/                  # 交易记录
│   │   └── src/main/java/.../transaction/
│   │       ├── data/
│   │       │   ├── local/
│   │       │   │   ├── TransactionDao.kt
│   │       │   │   ├── TransactionLocalDataSource.kt
│   │       │   │   └── entity/
│   │       │   │       ├── TransactionEntity.kt
│   │       │   │       └── TagEntity.kt
│   │       │   ├── remote/
│   │       │   │   ├── TransactionApi.kt
│   │       │   │   ├── TransactionRemoteDataSource.kt
│   │       │   │   └── dto/
│   │       │   │       ├── TransactionDto.kt
│   │       │   │       └── TransactionListResponse.kt
│   │       │   └── repository/
│   │       │       └── TransactionRepositoryImpl.kt
│   │       ├── domain/
│   │       │   ├── model/
│   │       │   │   ├── Transaction.kt
│   │       │   │   ├── TransactionFilter.kt
│   │       │   │   ├── TransactionSummary.kt
│   │       │   │   └── TransactionGroup.kt
│   │       │   ├── repository/
│   │       │   │   └── TransactionRepository.kt
│   │       │   └── usecase/
│   │       │       ├── GetTransactionsUseCase.kt
│   │       │       ├── GetTransactionDetailUseCase.kt
│   │       │       ├── AddTransactionUseCase.kt
│   │       │       ├── UpdateTransactionUseCase.kt
│   │       │       ├── DeleteTransactionUseCase.kt
│   │       │       ├── SearchTransactionsUseCase.kt
│   │       │       └── GetTransactionStatsUseCase.kt
│   │       ├── presentation/
│   │       │   ├── TransactionListScreen.kt
│   │       │   ├── TransactionDetailScreen.kt
│   │       │   ├── AddTransactionScreen.kt
│   │       │   ├── EditTransactionScreen.kt
│   │       │   ├── TransactionViewModel.kt
│   │       │   ├── TransactionListUiState.kt
│   │       │   └── components/
│   │       │       ├── TransactionItem.kt
│   │       │       ├── TransactionFilters.kt
│   │       │       └── TransactionDateHeader.kt
│   │       └── di/
│   │           └── TransactionModule.kt
│   │
│   ├── category/                     # 分类管理
│   │   └── src/main/java/.../category/
│   │       ├── data/
│   │       │   ├── local/
│   │       │   │   ├── CategoryDao.kt
│   │       │   │   └── entity/
│   │       │   │       ├── CategoryEntity.kt
│   │       │   │       └── SubCategoryEntity.kt
│   │       │   ├── remote/
│   │       │   │   └── CategoryApi.kt
│   │       │   └── repository/
│   │       │       └── CategoryRepositoryImpl.kt
│   │       ├── domain/
│   │       │   ├── model/
│   │       │   │   ├── Category.kt
│   │       │   │   ├── SubCategory.kt
│   │       │   │   └── CategoryType.kt
│   │       │   ├── repository/
│   │       │   │   └── CategoryRepository.kt
│   │       │   └── usecase/
│   │       │       ├── GetCategoriesUseCase.kt
│   │       │       ├── AddCategoryUseCase.kt
│   │       │       ├── UpdateCategoryUseCase.kt
│   │       │       └── DeleteCategoryUseCase.kt
│   │       ├── presentation/
│   │       │   ├── CategoryScreen.kt
│   │       │   ├── CategoryViewModel.kt
│   │       │   └── components/
│   │       │       ├── CategoryChip.kt
│   │       │       └── CategoryGrid.kt
│   │       └── di/
│   │           └── CategoryModule.kt
│   │
│   ├── account/                      # 账户管理
│   │   └── src/main/java/.../account/
│   │       ├── data/
│   │       │   ├── local/
│   │       │   │   ├── AccountDao.kt
│   │       │   │   └── entity/
│   │       │   │       └── AccountEntity.kt
│   │       │   ├── remote/
│   │       │   │   └── AccountApi.kt
│   │       │   └── repository/
│   │       │       └── AccountRepositoryImpl.kt
│   │       ├── domain/
│   │       │   ├── model/
│   │       │   │   ├── Account.kt
│   │       │   │   ├── AccountType.kt
│   │       │   │   └── AccountBalance.kt
│   │       │   ├── repository/
│   │       │   │   └── AccountRepository.kt
│   │       │   └── usecase/
│   │       │       ├── GetAccountsUseCase.kt
│   │       │       ├── AddAccountUseCase.kt
│   │       │       ├── UpdateAccountUseCase.kt
│   │       │       ├── DeleteAccountUseCase.kt
│   │       │       └── GetAccountBalanceUseCase.kt
│   │       ├── presentation/
│   │       │   ├── AccountListScreen.kt
│   │       │   ├── AccountDetailScreen.kt
│   │       │   ├── AccountViewModel.kt
│   │       │   └── components/
│   │       │       ├── AccountCard.kt
│   │       │       └── BalanceOverview.kt
│   │       └── di/
│   │           └── AccountModule.kt
│   │
│   ├── budget/                       # 预算管理
│   │   └── src/main/java/.../budget/
│   │       ├── data/
│   │       │   ├── local/
│   │       │   │   ├── BudgetDao.kt
│   │       │   │   └── entity/
│   │       │   │       └── BudgetEntity.kt
│   │       │   ├── remote/
│   │       │   │   └── BudgetApi.kt
│   │       │   └── repository/
│   │       │       └── BudgetRepositoryImpl.kt
│   │       ├── domain/
│   │       │   ├── model/
│   │       │   │   ├── Budget.kt
│   │       │   │   ├── BudgetPeriod.kt
│   │       │   │   └── BudgetProgress.kt
│   │       │   ├── repository/
│   │       │   │   └── BudgetRepository.kt
│   │       │   └── usecase/
│   │       │       ├── GetBudgetsUseCase.kt
│   │       │       ├── AddBudgetUseCase.kt
│   │       │       ├── UpdateBudgetUseCase.kt
│   │       │       ├── DeleteBudgetUseCase.kt
│   │       │       └── GetBudgetProgressUseCase.kt
│   │       ├── presentation/
│   │       │   ├── BudgetScreen.kt
│   │       │   ├── BudgetDetailScreen.kt
│   │       │   ├── BudgetViewModel.kt
│   │       │   └── components/
│   │       │       ├── BudgetProgressBar.kt
│   │       │       └── BudgetChart.kt
│   │       └── di/
│   │           └── BudgetModule.kt
│   │
│   ├── report/                       # 报表分析
│   │   └── src/main/java/.../report/
│   │       ├── data/
│   │       │   ├── local/
│   │       │   │   ├── ReportDao.kt
│   │       │   │   └── ReportLocalDataSource.kt
│   │       │   ├── remote/
│   │       │   │   ├── ReportApi.kt
│   │       │   │   └── AiAnalysisApi.kt            # OpenAI 兼容接口
│   │       │   └── repository/
│   │       │       ├── ReportRepositoryImpl.kt
│   │       │       └── AiAnalysisRepositoryImpl.kt
│   │       ├── domain/
│   │       │   ├── model/
│   │       │   │   ├── MonthlyReport.kt
│   │       │   │   ├── CategoryReport.kt
│   │       │   │   ├── TrendReport.kt
│   │       │   │   └── AiInsight.kt
│   │       │   ├── repository/
│   │       │   │   ├── ReportRepository.kt
│   │       │   │   └── AiAnalysisRepository.kt
│   │       │   └── usecase/
│   │       │       ├── GetMonthlyReportUseCase.kt
│   │       │       ├── GetCategoryReportUseCase.kt
│   │       │       ├── GetTrendReportUseCase.kt
│   │       │       └── GetAiInsightUseCase.kt
│   │       ├── presentation/
│   │       │   ├── ReportScreen.kt
│   │       │   ├── MonthlyReportScreen.kt
│   │       │   ├── CategoryReportScreen.kt
│   │       │   ├── TrendReportScreen.kt
│   │       │   ├── AiInsightScreen.kt
│   │       │   ├── ReportViewModel.kt
│   │       │   └── components/
│   │       │       ├── ReportChart.kt
│   │       │       ├── InsightCard.kt
│   │       │       └── ReportExporter.kt          # PDF/Excel 导出
│   │       └── di/
│   │           └── ReportModule.kt
│   │
│   ├── export/                       # 导入导出
│   │   └── src/main/java/.../export/
│   │       ├── data/
│   │       │   ├── repository/
│   │       │   │   └── ExportRepositoryImpl.kt
│   │       │   └── parser/
│   │       │       ├── CsvParser.kt
│   │       │       ├── ExcelParser.kt             # Apache POI
│   │       │       └── PdfExporter.kt             # Android PdfDocument
│   │       ├── domain/
│   │       │   ├── model/
│   │       │   │   ├── ExportConfig.kt
│   │       │   │   └── ImportResult.kt
│   │       │   ├── repository/
│   │       │   │   └── ExportRepository.kt
│   │       │   └── usecase/
│   │       │       ├── ExportToExcelUseCase.kt
│   │       │       ├── ExportToPdfUseCase.kt
│   │       │       ├── ImportFromExcelUseCase.kt
│   │       │       └── ImportFromCsvUseCase.kt
│   │       └── presentation/
│   │           ├── ExportScreen.kt
│   │           ├── ImportScreen.kt
│   │           ├── ExportViewModel.kt
│   │           └── components/
│   │               ├── ExportOptions.kt
│   │               └── ImportProgress.kt
│   │
│   ├── settings/                     # 设置模块
│   │   └── src/main/java/.../settings/
│   │       ├── data/
│   │       │   ├── repository/
│   │       │   │   └── SettingsRepositoryImpl.kt
│   │       │   └── PreferencesKeys.kt
│   │       ├── domain/
│   │       │   ├── model/
│   │       │   │   ├── AppSettings.kt
│   │       │   │   └── UserSettings.kt
│   │       │   ├── repository/
│   │       │   │   └── SettingsRepository.kt
│   │       │   └── usecase/
│   │       │       ├── GetSettingsUseCase.kt
│   │       │       └── UpdateSettingsUseCase.kt
│   │       ├── presentation/
│   │       │   ├── SettingsScreen.kt
│   │       │   ├── SettingsViewModel.kt
│   │       │   ├── AboutScreen.kt
│   │       │   └── components/
│   │       │       ├── SettingsItem.kt
│   │       │       └── SettingsGroup.kt
│   │       └── di/
│   │           └── SettingsModule.kt
│   │
│   └── sync/                         # 云同步模块
│       └── src/main/java/.../sync/
│           ├── data/
│           │   ├── remote/
│           │   │   ├── SyncApi.kt
│           │   │   └── SyncRemoteDataSource.kt
│           │   ├── local/
│           │   │   ├── SyncQueueDao.kt
│           │   │   └── entity/
│           │   │       └── SyncQueueEntity.kt
│           │   └── repository/
│           │       └── SyncRepositoryImpl.kt
│           ├── domain/
│           │   ├── model/
│           │   │   ├── SyncConflict.kt
│           │   │   └── SyncState.kt
│           │   ├── repository/
│           │   │   └── SyncRepository.kt
│           │   └── usecase/
│           │       ├── SyncDataUseCase.kt
│           │       ├── ResolveConflictUseCase.kt
│           │       └── GetSyncStateUseCase.kt
│           ├── presentation/
│           │   ├── SyncSettingsScreen.kt
│           │   └── SyncViewModel.kt
│           └── di/
│               └── SyncModule.kt
│
├── plugin-registry/                  # 插件注册表
│   └── src/main/java/.../plugin/
│       ├── PluginDescriptor.kt                      # 插件描述符
│       ├── PluginEntry.kt                           # 插件入口
│       ├── PluginRegistry.kt                        # 注册中心
│       └── builtins/
│           ├── CurrencyPlugin.kt                    # 内置: 多币种插件
│           ├── RecurringPlugin.kt                   # 内置: 周期性交易
│           └── NotificationPlugin.kt                # 内置: 通知提醒
│
├── buildSrc/                         # 构建配置
│   └── src/main/kotlin/
│       ├── AndroidSdk.kt                           # SDK 版本常量
│       ├── Dependencies.kt                         # 依赖版本集中管理
│       └── Plugins.kt                              # Gradle 插件
│
├── gradle/
│   ├── libs.versions.toml                           # Version Catalog
│   └── convention/                                  # 自定义 Gradle Convention 插件
│       └── build.gradle.kts
│
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
└── local.properties
```

---

## 2. 模块划分

### 2.1 模块依赖关系图

```
                    ┌─────────────────────────────────────────────┐
                    │                  app (壳模块)                 │
                    │  - Application 入口                         │
                    │  - MainActivity                             │
                    │  - 全局导航图                                │
                    └──────────────────────┬──────────────────────┘
                                           │
           ┌───────────┬───────────┬───────┴───────┬───────────┬───────────┐
           │           │           │               │           │           │
      ┌────▼────┐ ┌────▼────┐ ┌───▼────┐  ┌───────▼──────┐ ┌──▼───┐ ┌───▼────┐
      │  auth   │ │  home   │ │transact│  │   report     │ │export│ │settings│
      └────┬────┘ └────┬────┘ └───┬────┘  └───────┬──────┘ └──┬───┘ └───┬────┘
           │           │         │               │           │          │
           └───────────┴─────────┴───────┬───────┴───────────┴──────────┘
                                         │
                    ┌────────────────────┼─────────────────────┐
                    │                    │                     │
              ┌─────▼─────┐       ┌─────▼──────┐       ┌─────▼──────┐
              │   core/   │       │   core/    │       │   core/    │
              │  database │       │   network  │       │   domain   │
              └───────────┘       └────────────┘       └────────────┘
                                         │
                                  ┌──────▼──────┐
                                  │  core/common│
                                  └─────────────┘
```

### 2.2 模块职责

| 模块 | 类型 | 职责 | 可独立开发 |
|------|------|------|-----------|
| `app` | Shell | Application、Activity、全局导航、DI 入口 | 否 |
| `core:common` | Library | 工具类、扩展函数、Result 封装、Dispatcher | 是 |
| `core:data` | Library | 数据源接口、DataStore、离线队列 | 是 |
| `core:domain` | Library | BaseUseCase、BaseRepository、领域模型基类 | 是 |
| `core:database` | Library | Room Database 定义、Migration、Converter | 是 |
| `core:network` | Library | Retrofit/OkHttp 配置、拦截器、序列化 | 是 |
| `core:ui` | Library | Theme、公共 Compose 组件、Chart 封装 | 是 |
| `core:plugin` | Library | 插件化框架 | 是 |
| `feature:auth` | Dynamic | 登录/注册/Token 管理 | 是 |
| `feature:home` | Dynamic | 仪表盘、概览统计 | 是 |
| `feature:transaction` | Dynamic | 交易记录 CRUD、搜索、过滤 | 是 |
| `feature:category` | Dynamic | 分类管理 | 是 |
| `feature:account` | Dynamic | 多账户管理 | 是 |
| `feature:budget` | Dynamic | 预算设置与跟踪 | 是 |
| `feature:report` | Dynamic | 报表分析、AI 洞察 | 是 |
| `feature:export` | Dynamic | PDF/Excel/CSV 导入导出 | 是 |
| `feature:settings` | Dynamic | 应用设置 | 是 |
| `feature:sync` | Dynamic | 云同步 | 是 |
| `plugin-registry` | Library | 内置插件注册 | 是 |

### 2.3 Gradle 模块配置 (settings.gradle.kts)

```kotlin
pluginManagement {
    includeBuild("buildSrc")
    includeBuild("gradle/convention")
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "MoeLedger"

// Core modules
include(":core:common")
include(":core:data")
include(":core:domain")
include(":core:database")
include(":core:network")
include(":core:ui")
include(":core:plugin")

// Feature modules
include(":feature:auth")
include(":feature:home")
include(":feature:transaction")
include(":feature:category")
include(":feature:account")
include(":feature:budget")
include(":feature:report")
include(":feature:export")
include(":feature:settings")
include(":feature:sync")

// Plugin
include(":plugin-registry")

// Shell
include(":app")
```

---

## 3. 数据流设计

### 3.1 单向数据流架构

```
┌──────────────────────────────────────────────────────────────────┐
│                         Presentation Layer                        │
│  ┌──────────┐    ┌──────────────┐    ┌──────────────────────┐    │
│  │   UI     │◄───│  ViewModel   │◄───│  UiState (StateFlow) │    │
│  │ (Compose)│    │  (Mutable)   │    │  sealed interface     │    │
│  └────┬─────┘    └──────┬───────┘    └──────────────────────┘    │
│       │                 │                                         │
│  events│            use │ invocations                             │
│       │                 │                                         │
├───────┼─────────────────┼─────────────────────────────────────────┤
│       ▼                 ▼        Domain Layer                     │
│  ┌──────────┐    ┌──────────────┐                                 │
│  │  Intent  │───►│   UseCase    │                                 │
│  │ (sealed) │    │  (suspend +  │                                 │
│  └──────────┘    │   Flow<T>)   │                                 │
│                  └──────┬───────┘                                 │
│                         │                                         │
├─────────────────────────┼─────────────────────────────────────────┤
│                         ▼        Data Layer                       │
│                  ┌──────────────┐                                 │
│                  │  Repository  │◄─── (Cache + Remote 协调)        │
│                  │  Impl        │                                 │
│                  └──────┬───────┘                                 │
│                    ┌────┴─────┐                                    │
│                    ▼          ▼                                    │
│             ┌──────────┐ ┌──────────┐                             │
│             │ Room DAO │ │ Retrofit │                             │
│             │ (Local)  │ │ (Remote) │                             │
│             └──────────┘ └──────────┘                             │
└──────────────────────────────────────────────────────────────────┘
```

### 3.2 数据流向细节

```
用户操作 (点击/滑动/输入)
    │
    ▼
Screen (Compose)
    │  调用 ViewModel 方法 (如 vm.onTransactionClick(id))
    ▼
ViewModel
    │  1. 调用 UseCase
    │  2. UseCase 内部调用 Repository
    │  3. Repository 协调 Local + Remote 数据源
    │  4. 数据通过 Flow 逐层回传
    │  5. ViewModel 将 Domain Model 转换为 UiState
    ▼
UiState (StateFlow<UiState>)
    │  Compose 自动重组
    ▼
UI 更新
```

### 3.3 详细数据流示例 (交易列表)

```kotlin
// 1. 用户滑动列表 → LazyColumn 通过 LazyPagingItems 触发加载
// 2. TransactionListScreen 调用 ViewModel
viewModel.loadTransactions(filter)

// 3. ViewModel 调用 UseCase
class GetTransactionsUseCase(
    private val repository: TransactionRepository
) : FlowUseCase<GetTransactionsUseCase.Params, PagingData<Transaction>>() {
    
    override fun invoke(params: Params): Flow<PagingData<Transaction>> {
        return repository.getTransactionsFlow(params.filter)
            .map { pagingData ->
                pagingData.map { it.toDomain() }
            }
    }
}

// 4. Repository 协调数据源
class TransactionRepositoryImpl(
    private val localDataSource: TransactionLocalDataSource,
    private val remoteDataSource: TransactionRemoteDataSource
) : TransactionRepository {
    
    override fun getTransactionsFlow(
        filter: TransactionFilter
    ): Flow<PagingData<Transaction>> {
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            remoteMediator = TransactionRemoteMediator(
                localDataSource = localDataSource,
                remoteDataSource = remoteDataSource,
                filter = filter
            ),
            pagingSourceFactory = { localDataSource.getTransactionsPaging(filter) }
        ).flow
    }
}

// 5. ViewModel 管理 UI 状态
class TransactionViewModel(
    private val getTransactions: GetTransactionsUseCase
) : MoeViewModel() {
    
    private val _uiState = MutableStateFlow<TransactionListUiState>(
        TransactionListUiState.Loading
    )
    val uiState: StateFlow<TransactionListUiState> = _uiState.asStateFlow()
    
    private val _events = Channel<TransactionEvent>(Channel.BUFFERED)
    val events: Flow<TransactionEvent> = _events.receiveAsFlow()
    
    fun loadTransactions(filter: TransactionFilter) {
        viewModelScope.launch {
            getTransactions(GetTransactionsUseCase.Params(filter))
                .catch { e -> 
                    _uiState.value = TransactionListUiState.Error(e.message)
                }
                .collect { pagingData ->
                    _uiState.value = TransactionListUiState.Success(pagingData)
                }
        }
    }
}

// 6. UiState 定义
sealed interface TransactionListUiState {
    data object Loading : TransactionListUiState
    data class Success(
        val transactions: PagingData<Transaction>
    ) : TransactionListUiState
    data class Error(val message: String?) : TransactionListUiState
}

// 7. Screen 订阅状态
@Composable
fun TransactionListScreen(
    viewModel: TransactionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    when (val state = uiState) {
        is TransactionListUiState.Loading -> {
            MoeProgressIndicator()
        }
        is TransactionListUiState.Success -> {
            TransactionList(
                transactions = state.transactions,
                onItemClick = viewModel::onTransactionClick
            )
        }
        is TransactionListUiState.Error -> {
            ErrorState(
                message = state.message,
                onRetry = viewModel::retry
            )
        }
    }
}
```

---

## 4. Repository 设计

### 4.1 Repository 基础架构

```kotlin
// core:domain - Repository 基础接口
interface BaseRepository {
    // 所有 Repository 共享的基础能力
}

// core:data - 数据源接口
interface LocalDataSource {
    // 本地数据源的基础能力 (如: 数据清理、缓存管理)
}

interface RemoteDataSource {
    // 远程数据源的基础能力 (如: 网络状态检查)
}
```

### 4.2 Repository 实现模式

```kotlin
// 交易 Repository 接口 (domain 层)
interface TransactionRepository {
    // 单次查询 ( suspend )
    suspend fun getTransactionById(id: String): MoeResult<Transaction>
    suspend fun getTransactions(filter: TransactionFilter): List<Transaction>
    
    // 持续观察 ( Flow )
    fun getTransactionsFlow(filter: TransactionFilter): Flow<List<Transaction>>
    fun getTransactionByIdFlow(id: String): Flow<Transaction?>
    fun getRecentTransactionsFlow(limit: Int): Flow<List<Transaction>>
    
    // 分页
    fun getTransactionsPaging(filter: TransactionFilter): Flow<PagingData<Transaction>>
    
    // 写入
    suspend fun addTransaction(transaction: Transaction): MoeResult<String>
    suspend fun updateTransaction(transaction: Transaction): MoeResult<Unit>
    suspend fun deleteTransaction(id: String): MoeResult<Unit>
    
    // 批量操作
    suspend fun deleteTransactions(ids: List<String>): MoeResult<Unit>
    suspend fun importTransactions(transactions: List<Transaction>): MoeResult<ImportResult>
    
    // 统计
    suspend fun getTransactionStats(
        startDate: LocalDate, 
        endDate: LocalDate
    ): MoeResult<TransactionStats>
}

// Repository 实现 (data 层)
class TransactionRepositoryImpl @Inject constructor(
    private val localDataSource: TransactionLocalDataSource,
    private val remoteDataSource: TransactionRemoteDataSource,
    private val networkMonitor: NetworkMonitor,
    private val dispatcher: CoroutineDispatcher
) : TransactionRepository {

    override suspend fun getTransactionById(id: String): MoeResult<Transaction> =
        withContext(dispatcher) {
            // 策略: 本地优先，网络可用时尝试同步
            val local = localDataSource.getTransactionById(id)
            if (local != null) {
                return@withContext MoeResult.Success(local.toDomain())
            }
            
            // 本地没有，从远程获取
            if (!networkMonitor.isConnected.value) {
                return@withContext MoeResult.Error(MoeError.NETWORK_UNAVAILABLE)
            }
            
            try {
                val remote = remoteDataSource.getTransaction(id)
                localDataSource.insertTransaction(remote.toEntity())
                MoeResult.Success(remote.toDomain())
            } catch (e: Exception) {
                MoeResult.Error(MoeError.fromException(e))
            }
        }

    override fun getTransactionsFlow(
        filter: TransactionFilter
    ): Flow<List<Transaction>> =
        localDataSource.getTransactionsFlow(filter)
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(dispatcher)

    override suspend fun addTransaction(
        transaction: Transaction
    ): MoeResult<String> = withContext(dispatcher) {
        try {
            val id = UUID.randomUUID().toString()
            val entity = transaction.copy(id = id).toEntity()
            localDataSource.insertTransaction(entity)
            
            // 异步同步到远程 (不阻塞主流程)
            if (networkMonitor.isConnected.value) {
                remoteDataSource.syncTransaction(entity.toDto())
            }
            
            MoeResult.Success(id)
        } catch (e: Exception) {
            MoeResult.Error(MoeError.fromException(e))
        }
    }

    override fun getTransactionsPaging(
        filter: TransactionFilter
    ): Flow<PagingData<Transaction>> =
        Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            remoteMediator = TransactionRemoteMediator(
                localDataSource = localDataSource,
                remoteDataSource = remoteDataSource,
                networkMonitor = networkMonitor
            ),
            pagingSourceFactory = { localDataSource.getTransactionsPaging(filter) }
        ).flow.map { pagingData ->
            pagingData.map { it.toDomain() }
        }.flowOn(dispatcher)
}
```

### 4.3 Repository 分类

| Repository | 数据源策略 | 主要方法 |
|-----------|-----------|---------|
| `TransactionRepository` | Local-first + Remote Sync | CRUD, 搜索, 统计 |
| `CategoryRepository` | Local-first + Remote Cache | CRUD, 分类树 |
| `AccountRepository` | Local-first + Remote Sync | CRUD, 余额计算 |
| `BudgetRepository` | Local-first + Remote Sync | CRUD, 进度跟踪 |
| `ReportRepository` | Remote-first + Local Cache | 报表生成, AI 分析 |
| `AuthRepository` | Remote-first | 登录, Token 管理 |
| `SettingsRepository` | Local-only (DataStore) | 设置读写 |
| `ExportRepository` | Local (生成文件) | PDF, Excel, CSV |
| `SyncRepository` | Remote + Local Queue | 同步, 冲突解决 |
| `HomeRepository` | Local-first + Remote Sync | 仪表盘聚合数据 |

### 4.4 RemoteMediator 设计

```kotlin
@OptIn(ExperimentalPagingApi::class)
class TransactionRemoteMediator(
    private val localDataSource: TransactionLocalDataSource,
    private val remoteDataSource: TransactionRemoteDataSource,
    private val networkMonitor: NetworkMonitor
) : RemoteMediator<Int, TransactionEntity>() {

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, TransactionEntity>
    ): MediatorResult {
        return try {
            val page = when (loadType) {
                LoadType.REFRESH -> 1
                LoadType.PREPEND -> return MediatorResult.Success(endOfPaginationReached = true)
                LoadType.APPEND -> {
                    val lastItem = state.lastItemOrNull()
                    if (lastItem == null) 1
                    else calculatePage(lastItem)
                }
            }
            
            val response = remoteDataSource.getTransactions(
                page = page,
                pageSize = state.config.pageSize,
                lastSyncAt = localDataSource.getLastSyncTimestamp()
            )
            
            localDataSource.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    localDataSource.clearAll()
                }
                localDataSource.insertAll(response.data.map { it.toEntity() })
            }
            
            MediatorResult.Success(
                endOfPaginationReached = response.data.size < state.config.pageSize
            )
        } catch (e: Exception) {
            MediatorResult.Error(e)
        }
    }

    override suspend fun initialize(): InitializeAction {
        return if (networkMonitor.isConnected.value) {
            InitializeAction.LAUNCH_INITIAL_REFRESH
        } else {
            InitializeAction.SKIP_INITIAL_REFRESH
        }
    }
}
```

---

## 5. UseCase 设计

### 5.1 UseCase 基类

```kotlin
// core:domain - UseCase 基类

/**
 * 返回 Flow 的 UseCase (持续观察)
 */
abstract class FlowUseCase<in P, R> : CoroutineUseCase() {
    abstract operator fun invoke(params: P): Flow<R>
    
    operator fun invoke(): Flow<R> = invoke(defaultParams())
    protected open fun defaultParams(): P = throw IllegalStateException("Must provide params")
}

/**
 * 返回单次结果的 UseCase (一次性操作)
 */
abstract class OneShotUseCase<in P, R> : CoroutineUseCase() {
    abstract suspend operator fun invoke(params: P): MoeResult<R>
    
    suspend operator fun invoke(): MoeResult<R> = invoke(defaultParams())
    protected open fun defaultParams(): P = throw IllegalStateException("Must provide params")
}

/**
 * UseCase 基类，提供协程上下文
 */
abstract class CoroutineUseCase {
    @Inject
    lateinit var dispatchers: MoeDispatcher
    
    protected fun <T> Flow<T>.flowOnMain(): Flow<T> = flowOn(dispatchers.main)
    protected fun <T> Flow<T>.flowOnIO(): Flow<T> = flowOn(dispatchers.io)
    protected fun <T> Flow<T>.flowOnDefault(): Flow<T> = flowOn(dispatchers.default)
}
```

### 5.2 UseCase 实现示例

```kotlin
// 1. 获取交易列表 (Flow)
class GetTransactionsUseCase @Inject constructor(
    private val repository: TransactionRepository
) : FlowUseCase<GetTransactionsUseCase.Params, PagingData<Transaction>>() {

    override fun invoke(params: Params): Flow<PagingData<Transaction>> =
        repository.getTransactionsPaging(params.filter)

    data class Params(
        val filter: TransactionFilter = TransactionFilter()
    )
}

// 2. 添加交易 (单次)
class AddTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository
) : OneShotUseCase<AddTransactionUseCase.Params, String>() {

    override suspend fun invoke(params: Params): MoeResult<String> {
        // 业务校验
        if (params.amount <= BigDecimal.ZERO) {
            return MoeResult.Error(MoeError.INVALID_AMOUNT)
        }
        if (params.categoryId.isBlank()) {
            return MoeResult.Error(MoeError.CATEGORY_REQUIRED)
        }
        
        return repository.addTransaction(
            Transaction(
                id = "", // 由 Repository 生成
                amount = params.amount,
                type = params.type,
                categoryId = params.categoryId,
                accountId = params.accountId,
                note = params.note,
                date = params.date,
                tags = params.tags,
                createdAt = Instant.now(),
                updatedAt = Instant.now()
            )
        )
    }

    data class Params(
        val amount: BigDecimal,
        val type: TransactionType,
        val categoryId: String,
        val accountId: String,
        val note: String = "",
        val date: LocalDate = LocalDate.now(),
        val tags: List<String> = emptyList()
    )
}

// 3. 获取月度报表 (混合)
class GetMonthlyReportUseCase @Inject constructor(
    private val reportRepository: ReportRepository,
    private val transactionRepository: TransactionRepository
) : FlowUseCase<GetMonthlyReportUseCase.Params, MonthlyReport>() {

    override fun invoke(params: Params): Flow<MonthlyReport> = combine(
        transactionRepository.getMonthlyTransactions(params.year, params.month),
        reportRepository.getCategorySummary(params.year, params.month),
        reportRepository.getTrendData(params.year, params.month)
    ) { transactions, categorySummary, trend ->
        MonthlyReport(
            year = params.year,
            month = params.month,
            totalIncome = transactions.filter { it.type == TransactionType.INCOME }
                .sumOf { it.amount },
            totalExpense = transactions.filter { it.type == TransactionType.EXPENSE }
                .sumOf { it.amount },
            categoryBreakdown = categorySummary,
            trend = trend,
            transactionCount = transactions.size
        )
    }

    data class Params(
        val year: Int,
        val month: Int
    )
}

// 4. AI 洞察分析
class GetAiInsightUseCase @Inject constructor(
    private val aiAnalysisRepository: AiAnalysisRepository,
    private val reportRepository: ReportRepository
) : OneShotUseCase<GetAiInsightUseCase.Params, AiInsight>() {

    override suspend fun invoke(params: Params): MoeResult<AiInsight> {
        // 1. 获取报表数据
        val report = reportRepository.getMonthlyReport(params.year, params.month)
            .getOrElse { return MoeResult.Error(it) }
        
        // 2. 调用 AI 分析
        return aiAnalysisRepository.analyzeSpendingPatterns(report)
    }

    data class Params(
        val year: Int,
        val month: Int
    )
}
```

### 5.3 UseCase 设计规范

| 规范 | 说明 |
|------|------|
| 单一职责 | 一个 UseCase 只做一件事 |
| 参数化 | 通过 `Params` data class 传参 |
| 依赖注入 | UseCase 通过构造函数注入 Repository |
| 不持有状态 | UseCase 是无状态的函数式组件 |
| 错误处理 | 返回 `MoeResult<T>` 或通过 Flow 传播异常 |
| 协程上下文 | 通过 `flowOn` 指定线程，不在 UseCase 层切换 |
| 可测试性 | 依赖接口，便于单元测试 Mock |
| 可组合性 | UseCase 之间可以组合 (如 `combine`) |

---

## 6. 数据库设计方案

### 6.1 Entity 设计

```kotlin
// ==========================================
// 交易记录
// ==========================================
@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["account_id"]),
        Index(value = ["category_id"]),
        Index(value = ["date"]),
        Index(value = ["type"]),
        Index(value = ["created_at"]),
        Index(value = ["sync_status"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["account_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ]
)
data class TransactionEntity(
    @PrimaryKey
    val id: String,
    val amount: BigDecimal,
    @ColumnInfo(name = "type")
    val type: String, // "INCOME" | "EXPENSE" | "TRANSFER"
    @ColumnInfo(name = "category_id")
    val categoryId: String?,
    @ColumnInfo(name = "sub_category_id")
    val subCategoryId: String?,
    @ColumnInfo(name = "account_id")
    val accountId: String,
    @ColumnInfo(name = "to_account_id")
    val toAccountId: String?, // 仅转账时使用
    val note: String,
    val date: LocalDate,
    @ColumnInfo(name = "image_uri")
    val imageUri: String?,
    @ColumnInfo(name = "is_recurring")
    val isRecurring: Boolean = false,
    @ColumnInfo(name = "recurring_rule")
    val recurringRule: String?, // JSON: {"frequency":"MONTHLY","interval":1}
    @ColumnInfo(name = "sync_status")
    val syncStatus: String = "SYNCED", // "SYNCED" | "PENDING" | "CONFLICT"
    @ColumnInfo(name = "server_version")
    val serverVersion: Long = 0,
    @ColumnInfo(name = "created_at")
    val createdAt: Instant,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Instant,
    @ColumnInfo(name = "deleted_at")
    val deletedAt: Instant? = null // 软删除
)

// ==========================================
// 交易标签 (多对多)
// ==========================================
@Entity(
    tableName = "transaction_tags",
    primaryKeys = ["transaction_id", "tag_id"],
    foreignKeys = [
        ForeignKey(
            entity = TransactionEntity::class,
            parentColumns = ["id"],
            childColumns = ["transaction_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TagEntity::class,
            parentColumns = ["id"],
            childColumns = ["tag_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class TransactionTagCrossRef(
    @ColumnInfo(name = "transaction_id")
    val transactionId: String,
    @ColumnInfo(name = "tag_id")
    val tagId: String
)

@Entity(tableName = "tags")
data class TagEntity(
    @PrimaryKey val id: String,
    val name: String,
    val color: String,
    @ColumnInfo(name = "created_at") val createdAt: Instant
)

// ==========================================
// 分类
// ==========================================
@Entity(
    tableName = "categories",
    indices = [Index(value = ["parent_id"])],
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["parent_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    @ColumnInfo(name = "icon_name")
    val iconName: String,
    val color: String,
    val type: String, // "INCOME" | "EXPENSE"
    @ColumnInfo(name = "parent_id")
    val parentId: String? = null,
    val sort: Int = 0,
    @ColumnInfo(name = "is_default")
    val isDefault: Boolean = false,
    @ColumnInfo(name = "sync_status")
    val syncStatus: String = "SYNCED",
    @ColumnInfo(name = "created_at") val createdAt: Instant,
    @ColumnInfo(name = "updated_at") val updatedAt: Instant
)

// ==========================================
// 账户
// ==========================================
@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String, // "CASH" | "BANK" | "CREDIT_CARD" | "INVESTMENT" | "ALIPAY" | "WECHAT"
    val icon: String,
    val color: String,
    val currency: String = "CNY",
    @ColumnInfo(name = "initial_balance")
    val initialBalance: BigDecimal = BigDecimal.ZERO,
    @ColumnInfo(name = "current_balance")
    val currentBalance: BigDecimal = BigDecimal.ZERO,
    @ColumnInfo(name = "include_in_total")
    val includeInTotal: Boolean = true,
    val sort: Int = 0,
    @ColumnInfo(name = "is_archived")
    val isArchived: Boolean = false,
    @ColumnInfo(name = "sync_status")
    val syncStatus: String = "SYNCED",
    @ColumnInfo(name = "created_at") val createdAt: Instant,
    @ColumnInfo(name = "updated_at") val updatedAt: Instant
)

// ==========================================
// 预算
// ==========================================
@Entity(
    tableName = "budgets",
    indices = [Index(value = ["category_id"])],
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class BudgetEntity(
    @PrimaryKey val id: String,
    val name: String,
    @ColumnInfo(name = "category_id")
    val categoryId: String?,
    val amount: BigDecimal,
    val period: String, // "WEEKLY" | "MONTHLY" | "YEARLY" | "CUSTOM"
    @ColumnInfo(name = "start_date")
    val startDate: LocalDate,
    @ColumnInfo(name = "end_date")
    val endDate: LocalDate?,
    @ColumnInfo(name = "alert_threshold")
    val alertThreshold: Float = 0.8f, // 80% 预警
    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true,
    @ColumnInfo(name = "sync_status")
    val syncStatus: String = "SYNCED",
    @ColumnInfo(name = "created_at") val createdAt: Instant,
    @ColumnInfo(name = "updated_at") val updatedAt: Instant
)

// ==========================================
// 同步队列
// ==========================================
@Entity(tableName = "sync_queue")
data class SyncQueueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val table: String,
    val recordId: String,
    val operation: String, // "INSERT" | "UPDATE" | "DELETE"
    val payload: String, // JSON
    @ColumnInfo(name = "created_at") val createdAt: Instant,
    @ColumnInfo(name = "retry_count") val retryCount: Int = 0,
    @ColumnInfo(name = "last_error") val lastError: String? = null
)

// ==========================================
// 插件注册表
// ==========================================
@Entity(tableName = "plugins")
data class PluginEntity(
    @PrimaryKey val id: String,
    val name: String,
    val version: String,
    val description: String,
    @ColumnInfo(name = "is_enabled")
    val isEnabled: Boolean = true,
    @ColumnInfo(name = "config_json")
    val configJson: String?,
    @ColumnInfo(name = "installed_at") val installedAt: Instant
)
```

### 6.2 DAO 设计

```kotlin
@Dao
abstract class TransactionDao {

    // ==========================================
    // 查询
    // ==========================================
    
    @Query("SELECT * FROM transactions WHERE id = :id AND deleted_at IS NULL")
    abstract suspend fun getById(id: String): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE id = :id AND deleted_at IS NULL")
    abstract fun getByIdFlow(id: String): Flow<TransactionEntity?>

    @Query("""
        SELECT * FROM transactions 
        WHERE deleted_at IS NULL
        ORDER BY date DESC, created_at DESC
    """)
    abstract fun getAllFlow(): Flow<List<TransactionEntity>>

    @Query("""
        SELECT * FROM transactions 
        WHERE deleted_at IS NULL
        ORDER BY date DESC, created_at DESC
    """)
    abstract fun getPagingSource(): PagingSource<Int, TransactionEntity>

    @Query("""
        SELECT * FROM transactions 
        WHERE type = :type 
        AND deleted_at IS NULL
        ORDER BY date DESC
    """)
    abstract fun getByTypeFlow(type: String): Flow<List<TransactionEntity>>

    @Query("""
        SELECT * FROM transactions 
        WHERE date BETWEEN :startDate AND :endDate 
        AND deleted_at IS NULL
        ORDER BY date DESC
    """)
    abstract fun getByDateRangeFlow(
        startDate: LocalDate, 
        endDate: LocalDate
    ): Flow<List<TransactionEntity>>

    @Query("""
        SELECT * FROM transactions 
        WHERE category_id = :categoryId 
        AND deleted_at IS NULL
        ORDER BY date DESC
    """)
    abstract fun getByCategoryFlow(categoryId: String): Flow<List<TransactionEntity>>

    @Query("""
        SELECT * FROM transactions 
        WHERE account_id = :accountId 
        AND deleted_at IS NULL
        ORDER BY date DESC
    """)
    abstract fun getByAccountFlow(accountId: String): Flow<List<TransactionEntity>>

    // 搜索
    @Query("""
        SELECT * FROM transactions 
        WHERE (note LIKE '%' || :query || '%' 
               OR EXISTS (
                   SELECT 1 FROM transaction_tags tt 
                   JOIN tags t ON tt.tag_id = t.id 
                   WHERE tt.transaction_id = transactions.id 
                   AND t.name LIKE '%' || :query || '%'
               ))
        AND deleted_at IS NULL
        ORDER BY date DESC
    """)
    abstract fun searchFlow(query: String): Flow<List<TransactionEntity>>

    // 统计
    @Query("""
        SELECT SUM(amount) FROM transactions 
        WHERE type = :type 
        AND date BETWEEN :startDate AND :endDate 
        AND deleted_at IS NULL
    """)
    abstract suspend fun getSumByType(
        type: String, 
        startDate: LocalDate, 
        endDate: LocalDate
    ): BigDecimal?

    @Query("""
        SELECT category_id, SUM(amount) as total 
        FROM transactions 
        WHERE type = :type 
        AND date BETWEEN :startDate AND :endDate 
        AND deleted_at IS NULL
        GROUP BY category_id
    """)
    abstract suspend fun getCategorySummary(
        type: String, 
        startDate: LocalDate, 
        endDate: LocalDate
    ): List<CategorySummaryTuple>

    // 同步相关
    @Query("SELECT * FROM transactions WHERE sync_status != 'SYNCED'")
    abstract suspend fun getUnsynced(): List<TransactionEntity>

    @Query("""
        SELECT MAX(updated_at) FROM transactions 
        WHERE sync_status = 'SYNCED'
    """)
    abstract suspend fun getLastSyncTimestamp(): Instant?

    // ==========================================
    // 写入
    // ==========================================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insert(transaction: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertAll(transactions: List<TransactionEntity>)

    @Update
    abstract suspend fun update(transaction: TransactionEntity)

    @Query("""
        UPDATE transactions 
        SET deleted_at = :deletedAt, sync_status = 'PENDING', updated_at = :updatedAt
        WHERE id = :id
    """)
    abstract suspend fun softDelete(
        id: String, 
        deletedAt: Instant, 
        updatedAt: Instant
    )

    @Query("""
        UPDATE transactions 
        SET sync_status = :status 
        WHERE id = :id
    """)
    abstract suspend fun updateSyncStatus(id: String, status: String)

    @Query("""
        UPDATE transactions 
        SET sync_status = 'SYNCED', server_version = :version
        WHERE id = :id
    """)
    abstract suspend fun markSynced(id: String, version: Long)

    // ==========================================
    // 事务
    // ==========================================

    @Transaction
    open suspend fun withTransaction(block: suspend () -> Unit) {
        block()
    }

    // 数据清理
    @Query("DELETE FROM transactions WHERE deleted_at IS NOT NULL")
    abstract suspend fun permanentlyDeleteSoftDeleted()

    @Query("DELETE FROM transactions")
    abstract suspend fun clearAll()
}

// ==========================================
// 辅助查询结果类
// ==========================================
data class CategorySummaryTuple(
    @ColumnInfo(name = "category_id") val categoryId: String,
    val total: BigDecimal
)
```

### 6.3 Database 定义

```kotlin
@Database(
    entities = [
        TransactionEntity::class,
        TransactionTagCrossRef::class,
        TagEntity::class,
        CategoryEntity::class,
        AccountEntity::class,
        BudgetEntity::class,
        SyncQueueEntity::class,
        PluginEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(
    DateConverter::class,
    BigDecimalConverter::class,
    InstantConverter::class
)
abstract class MoeDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun accountDao(): AccountDao
    abstract fun budgetDao(): BudgetDao
    abstract fun syncQueueDao(): SyncQueueDao
    abstract fun pluginDao(): PluginDao
}

// Type Converters
class DateConverter {
    @TypeConverter
    fun fromLocalDate(date: LocalDate): String = date.toString()
    
    @TypeConverter
    fun toLocalDate(value: String): LocalDate = LocalDate.parse(value)
}

class BigDecimalConverter {
    @TypeConverter
    fun fromBigDecimal(value: BigDecimal): String = value.toPlainString()
    
    @TypeConverter
    fun toBigDecimal(value: String): BigDecimal = value.toBigDecimal()
}

class InstantConverter {
    @TypeConverter
    fun fromInstant(instant: Instant): Long = instant.toEpochMilli()
    
    @TypeConverter
    fun toInstant(value: Long): Instant = Instant.ofEpochMilli(value)
}
```

### 6.4 Migration 策略

```kotlin
object Migrations {
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // 增量迁移脚本
            db.execSQL("""
                ALTER TABLE transactions 
                ADD COLUMN is_recurring INTEGER NOT NULL DEFAULT 0
            """)
            db.execSQL("""
                ALTER TABLE transactions 
                ADD COLUMN recurring_rule TEXT DEFAULT NULL
            """)
        }
    }

    // Auto Migration (Room 2.4+)
    // 在 @Database 中配置
    // autoMigrations = [AutoMigration(from = 2, to = 3)]
}

// 数据库回调 (初始化默认数据)
class DatabaseCallback @Inject constructor(
    private val scope: CoroutineScope
) : RoomDatabase.Callback() {
    
    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        scope.launch {
            // 插入默认分类
            insertDefaultCategories(db)
            // 插入默认账户
            insertDefaultAccount(db)
        }
    }
}
```

---

## 7. 网络架构设计

### 7.1 网络层架构

```
┌─────────────────────────────────────────────────────┐
│                   Retrofit API                      │
│  ┌──────────┐  ┌──────────┐  ┌──────────────────┐  │
│  │ AuthApi  │  │TransApi  │  │ SyncApi          │  │
│  └────┬─────┘  └────┬─────┘  └────────┬─────────┘  │
│       │              │                 │            │
│       └──────────────┼─────────────────┘            │
│                      │                              │
│              ┌───────▼────────┐                     │
│              │ MoeApiClient   │                     │
│              │ (统一配置)      │                     │
│              └───────┬────────┘                     │
│                      │                              │
│              ┌───────▼────────┐                     │
│              │ OkHttp Client  │                     │
│              │ ┌────────────┐ │                     │
│              │ │AuthIntercept│ │                     │
│              │ ├────────────┤ │                     │
│              │ │HeaderInter.│ │                     │
│              │ ├────────────┤ │                     │
│              │ │CacheInter. │ │                     │
│              │ ├────────────┤ │                     │
│              │ │LogInter.   │ │                     │
│              │ └────────────┘ │                     │
│              └───────┬────────┘                     │
│                      │                              │
│              ┌───────▼────────┐                     │
│              │  ConnectionPool │                     │
│              └────────────────┘                     │
└─────────────────────────────────────────────────────┘
```

### 7.2 网络模块实现

```kotlin
// ==========================================
// 统一 API 响应
// ==========================================
@Serializable
data class ApiResponse<T>(
    val code: Int,
    val message: String,
    val data: T?,
    val timestamp: Long = System.currentTimeMillis()
) {
    val isSuccess: Boolean get() = code == 200
    
    fun getOrThrow(): T {
        if (!isSuccess) throw MoeApiException(code, message)
        return data ?: throw MoeApiException(code, "Data is null")
    }
}

@Serializable
data class PagedResponse<T>(
    val items: List<T>,
    val total: Long,
    val page: Int,
    val pageSize: Int,
    val hasMore: Boolean
)

// ==========================================
// Retrofit API 定义
// ==========================================
interface TransactionApi {
    
    @GET("api/v1/transactions")
    suspend fun getTransactions(
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int,
        @Query("type") type: String? = null,
        @Query("categoryId") categoryId: String? = null,
        @Query("accountId") accountId: String? = null,
        @Query("startDate") startDate: String? = null,
        @Query("endDate") endDate: String? = null,
        @Query("query") query: String? = null,
        @Query("sortBy") sortBy: String = "date",
        @Query("sortOrder") sortOrder: String = "desc"
    ): ApiResponse<PagedResponse<TransactionDto>>

    @GET("api/v1/transactions/{id}")
    suspend fun getTransaction(
        @Path("id") id: String
    ): ApiResponse<TransactionDto>

    @POST("api/v1/transactions")
    suspend fun createTransaction(
        @Body request: CreateTransactionRequest
    ): ApiResponse<TransactionDto>

    @PUT("api/v1/transactions/{id}")
    suspend fun updateTransaction(
        @Path("id") id: String,
        @Body request: UpdateTransactionRequest
    ): ApiResponse<TransactionDto>

    @DELETE("api/v1/transactions/{id}")
    suspend fun deleteTransaction(
        @Path("id") id: String
    ): ApiResponse<Unit>

    @POST("api/v1/transactions/sync")
    suspend fun syncTransactions(
        @Body request: SyncRequest
    ): ApiResponse<SyncResponse>
}

// ==========================================
// 远程数据源
// ==========================================
class TransactionRemoteDataSource @Inject constructor(
    private val api: TransactionApi
) {
    suspend fun getTransactions(
        page: Int,
        pageSize: Int,
        filter: TransactionFilter? = null,
        lastSyncAt: Instant? = null
    ): PagedResponse<TransactionDto> {
        return api.getTransactions(
            page = page,
            pageSize = pageSize,
            type = filter?.type?.name,
            categoryId = filter?.categoryId,
            accountId = filter?.accountId,
            startDate = filter?.startDate?.toString(),
            endDate = filter?.endDate?.toString(),
            query = filter?.query
        ).getOrThrow()
    }

    suspend fun getTransaction(id: String): TransactionDto {
        return api.getTransaction(id).getOrThrow()
    }

    suspend fun syncTransaction(dto: TransactionDto) {
        // 批量同步逻辑
    }
}

// ==========================================
// 拦截器
// ==========================================
class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) : Interceptor {
    
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokenManager.getAccessToken() ?: return chain.proceed(chain.request())
        
        val request = chain.request().newBuilder()
            .addHeader("Authorization", "Bearer $token")
            .build()
        
        val response = chain.proceed(request)
        
        // Token 过期处理
        if (response.code == 401) {
            response.close()
            val newToken = runBlocking { tokenManager.refreshToken() }
            if (newToken != null) {
                val newRequest = chain.request().newBuilder()
                    .addHeader("Authorization", "Bearer $newToken")
                    .build()
                return chain.proceed(newRequest)
            }
        }
        
        return response
    }
}

class CacheInterceptor @Inject constructor(
    private val networkMonitor: NetworkMonitor
) : Interceptor {
    
    override fun intercept(chain: Interceptor.Chain): Response {
        var request = chain.request()
        
        if (!networkMonitor.isConnected.value) {
            // 无网络时使用缓存 (最多 7 天)
            request = request.newBuilder()
                .cacheControl(
                    CacheControl.Builder()
                        .maxStale(7, TimeUnit.DAYS)
                        .build()
                )
                .build()
        }
        
        return chain.proceed(request)
    }
}

class HeaderInterceptor @Inject constructor(
    private val deviceInfoProvider: DeviceInfoProvider
) : Interceptor {
    
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .addHeader("X-App-Version", deviceInfoProvider.appVersion)
            .addHeader("X-Device-Id", deviceInfoProvider.deviceId)
            .addHeader("X-Platform", "android")
            .addHeader("Accept-Language", Locale.getDefault().language)
            .build()
        
        return chain.proceed(request)
    }
}

// ==========================================
// 网络模块 Hilt 配置
// ==========================================
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor,
        headerInterceptor: HeaderInterceptor,
        cacheInterceptor: CacheInterceptor,
        @ApplicationContext context: Context
    ): OkHttpClient {
        val cacheSize = 50L * 1024 * 1024 // 50MB
        
        return OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(headerInterceptor)
            .addInterceptor(authInterceptor)
            .addNetworkInterceptor(cacheInterceptor)
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BODY
                } else {
                    HttpLoggingInterceptor.Level.NONE
                }
            })
            .cache(Cache(context.cacheDir, cacheSize))
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        kotlinxConverterFactory: KotlinSerializationConverterFactory
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(kotlinxConverterFactory)
            .build()
    }

    @Provides
    @Singleton
    fun provideKotlinSerializationConverterFactory(): KotlinSerializationConverterFactory {
        return KotlinSerializationConverterFactory.create(
            Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
                encodeDefaults = true
            }
        )
    }

    @Provides
    @Singleton
    fun provideTransactionApi(retrofit: Retrofit): TransactionApi {
        return retrofit.create(TransactionApi::class.java)
    }
    
    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi {
        return retrofit.create(AuthApi::class.java)
    }
    
    // ... 其他 API
}
```

---

## 8. 状态管理方案

### 8.1 整体状态架构

```
┌─────────────────────────────────────────────────────────┐
│                    Global State                         │
│  ┌─────────────────────────────────────────────────┐    │
│  │  AuthState (SharedFlow)                        │    │
│  │  - isLogin: Boolean                            │    │
│  │  - user: User?                                 │    │
│  │  - token: AuthToken?                           │    │
│  └─────────────────────────────────────────────────┘    │
│  ┌─────────────────────────────────────────────────┐    │
│  │  AppState (StateFlow)                          │    │
│  │  - isOnline: Boolean                           │    │
│  │  - theme: AppTheme                             │    │
│  │  - language: Language                          │    │
│  │  - currency: Currency                          │    │
│  └─────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│                 Screen State (per Screen)               │
│  ┌─────────────────────────────────────────────────┐    │
│  │  UiState<T> (sealed interface)                 │    │
│  │  - Loading                                     │    │
│  │  - Success(data: T)                            │    │
│  │  - Error(message: String?)                     │    │
│  └─────────────────────────────────────────────────┘    │
│  ┌─────────────────────────────────────────────────┐    │
│  │  ScreenEvent (Channel)                         │    │
│  │  - 导航事件                                    │    │
│  │  - Toast/Snackbar                              │    │
│  │  - Dialog                                      │    │
│  └─────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│                  Component State                       │
│  ┌─────────────────────────────────────────────────┐    │
│  │  TextFieldState (mutableStateOf)               │    │
│  │  - value: String                               │    │
│  │  - error: String?                              │    │
│  │  - isFocused: Boolean                          │    │
│  └─────────────────────────────────────────────────┘    │
│  ┌─────────────────────────────────────────────────┐    │
│  │  ListState (mutableStateListOf)                │    │
│  │  - items: SnapshotStateList<T>                 │    │
│  │  - selectedItems: SnapshotStateSet<T>          │    │
│  └─────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────┘
```

### 8.2 ViewModel 状态管理

```kotlin
// ==========================================
// ViewModel 基类
// ==========================================
@HiltViewModel
abstract class MoeViewModel : ViewModel() {

    // 统一错误处理
    protected val _uiEvent = Channel<UiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<UiEvent> = _uiEvent.receiveAsFlow()

    // 加载状态
    protected val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    protected fun launch(
        onError: ((Throwable) -> Unit)? = null,
        block: suspend CoroutineScope.() -> Unit
    ) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onError?.invoke(e) ?: handleError(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    protected open fun handleError(e: Throwable) {
        viewModelScope.launch {
            _uiEvent.send(UiEvent.ShowError(e.toUserMessage()))
        }
    }

    override fun onCleared() {
        super.onCleared()
        _uiEvent.close()
    }
}

// ==========================================
// UiEvent 定义
// ==========================================
sealed interface UiEvent {
    data class ShowToast(val message: String) : UiEvent
    data class ShowSnackbar(
        val message: String,
        val action: SnackbarAction? = null
    ) : UiEvent
    data class Navigate(val route: String) : UiEvent
    data class NavigateBack(val result: Any? = null) : UiEvent
    data class ShowDialog(val dialog: DialogConfig) : UiEvent
    data class RequestPermission(val permission: String) : UiEvent
    data class LaunchUrl(val url: String) : UiEvent
    data object Finish : UiEvent
}

// ==========================================
// 具体 ViewModel 示例
// ==========================================
@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val getTransactions: GetTransactionsUseCase,
    private val deleteTransaction: DeleteTransactionUseCase,
    savedStateHandle: SavedStateHandle
) : MoeViewModel() {

    // UI 状态
    private val _uiState = MutableStateFlow<TransactionListUiState>(
        TransactionListUiState.Loading
    )
    val uiState: StateFlow<TransactionListUiState> = _uiState.asStateFlow()

    // 筛选状态
    private val _filter = MutableStateFlow(TransactionFilter())
    val filter: StateFlow<TransactionFilter> = _filter.asStateFlow()

    // 搜索状态
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // 批量选择模式
    private val _isSelectionMode = MutableStateFlow(false)
    val isSelectionMode: StateFlow<Boolean> = _isSelectionMode.asStateFlow()

    private val _selectedIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedIds: StateFlow<Set<String>> = _selectedIds.asStateFlow()

    init {
        // 初始加载
        loadTransactions()
        
        // 监听筛选变化，自动重新加载
        viewModelScope.launch {
            _filter.collectLatest {
                loadTransactions()
            }
        }
    }

    fun loadTransactions() {
        viewModelScope.launch {
            _uiState.value = TransactionListUiState.Loading
            
            getTransactions(GetTransactionsUseCase.Params(_filter.value))
                .catch { e ->
                    _uiState.value = TransactionListUiState.Error(e.message)
                }
                .collect { pagingData ->
                    _uiState.value = TransactionListUiState.Success(pagingData)
                }
        }
    }

    fun onFilterChanged(filter: TransactionFilter) {
        _filter.value = filter
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        // 防抖搜索
        viewModelScope.launch {
            delay(300) // 300ms 防抖
            _filter.value = _filter.value.copy(query = query)
        }
    }

    fun onTransactionClick(id: String) {
        viewModelScope.launch {
            _uiEvent.send(UiEvent.Navigate(Screen.TransactionDetail.createRoute(id)))
        }
    }

    fun onDeleteTransaction(id: String) {
        viewModelScope.launch {
            _uiEvent.send(UiEvent.ShowDialog(
                DialogConfig(
                    title = "确认删除",
                    message = "确定要删除这条交易记录吗？",
                    confirmText = "删除",
                    dismissText = "取消",
                    onConfirm = { confirmDeleteTransaction(id) }
                )
            ))
        }
    }

    private fun confirmDeleteTransaction(id: String) {
        launch {
            deleteTransaction(DeleteTransactionUseCase.Params(id))
                .onSuccess {
                    _uiEvent.send(UiEvent.ShowToast("已删除"))
                }
                .onFailure { e ->
                    _uiEvent.send(UiEvent.ShowError(e.message))
                }
        }
    }

    // 批量选择
    fun onSelectionToggle(id: String) {
        val current = _selectedIds.value.toMutableSet()
        if (current.contains(id)) {
            current.remove(id)
        } else {
            current.add(id)
        }
        _selectedIds.value = current
        
        if (current.isEmpty()) {
            _isSelectionMode.value = false
        }
    }

    fun onSelectionModeToggle() {
        _isSelectionMode.value = !_isSelectionMode.value
        if (!_isSelectionMode.value) {
            _selectedIds.value = emptySet()
        }
    }

    fun onDeleteSelected() {
        viewModelScope.launch {
            _uiEvent.send(UiEvent.ShowDialog(
                DialogConfig(
                    title = "批量删除",
                    message = "确定要删除选中的 ${_selectedIds.value.size} 条记录吗？",
                    confirmText = "删除",
                    dismissText = "取消",
                    onConfirm = {
                        _selectedIds.value.forEach { id ->
                            deleteTransaction(DeleteTransactionUseCase.Params(id))
                        }
                        _selectedIds.value = emptySet()
                        _isSelectionMode.value = false
                        _uiEvent.send(UiEvent.ShowToast("已删除"))
                    }
                )
            ))
        }
    }
}

// ==========================================
// UiState 定义
// ==========================================
sealed interface TransactionListUiState {
    data object Loading : TransactionListUiState
    data class Success(
        val transactions: PagingData<Transaction>
    ) : TransactionListUiState
    data class Error(
        val message: String?,
        val canRetry: Boolean = true
    ) : TransactionListUiState
}

// ==========================================
// Screen 状态订阅
// ==========================================
@Composable
fun TransactionListScreen(
    viewModel: TransactionViewModel = hiltViewModel(),
    onNavigateToDetail: (String) -> Unit,
    onNavigateToAdd: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val filter by viewModel.filter.collectAsStateWithLifecycle()
    val isSelectionMode by viewModel.isSelectionMode.collectAsStateWithLifecycle()
    val selectedIds by viewModel.selectedIds.collectAsStateWithLifecycle()
    
    // 处理事件
    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is UiEvent.Navigate -> onNavigateToDetail(/* extract id */)
                is UiEvent.ShowToast -> { /* show toast */ }
                is UiEvent.ShowDialog -> { /* show dialog */ }
                else -> { /* handle other events */ }
            }
        }
    }

    Scaffold(
        topBar = {
            TransactionTopBar(
                isSelectionMode = isSelectionMode,
                selectedCount = selectedIds.size,
                onBackClick = { viewModel.onSelectionModeToggle() },
                onDeleteClick = { viewModel.onDeleteSelected() }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToAdd) {
                Icon(Icons.Default.Add, contentDescription = "添加交易")
            }
        }
    ) { padding ->
        when (val state = uiState) {
            is TransactionListUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    MoeProgressIndicator()
                }
            }
            is TransactionListUiState.Success -> {
                TransactionList(
                    transactions = state.transactions,
                    isSelectionMode = isSelectionMode,
                    selectedIds = selectedIds,
                    onItemClick = viewModel::onTransactionClick,
                    onItemLongClick = { viewModel.onSelectionModeToggle() },
                    onSelectionToggle = viewModel::onSelectionToggle,
                    modifier = Modifier.padding(padding)
                )
            }
            is TransactionListUiState.Error -> {
                ErrorState(
                    message = state.message,
                    canRetry = state.canRetry,
                    onRetry = viewModel::loadTransactions,
                    modifier = Modifier.padding(padding)
                )
            }
        }
    }
}
```

### 8.3 全局状态管理

```kotlin
// ==========================================
// AppStateManager (全局状态)
// ==========================================
@Singleton
class AppStateManager @Inject constructor(
    private val preferencesManager: PreferencesManager,
    private val networkMonitor: NetworkMonitor
) {
    private val _appState = MutableStateFlow(AppState())
    val appState: StateFlow<AppState> = _appState.asStateFlow()

    init {
        // 监听网络状态
        viewModelScope.launch {
            networkMonitor.isConnected.collect { isOnline ->
                _appState.update { it.copy(isOnline = isOnline) }
            }
        }
        
        // 监听设置变化
        viewModelScope.launch {
            preferencesManager.appSettings.collect { settings ->
                _appState.update { it.copy(settings = settings) }
            }
        }
    }

    fun updateTheme(theme: AppTheme) {
        viewModelScope.launch {
            preferencesManager.updateTheme(theme)
        }
    }

    fun updateLanguage(language: Language) {
        viewModelScope.launch {
            preferencesManager.updateLanguage(language)
        }
    }
}

data class AppState(
    val isOnline: Boolean = true,
    val settings: AppSettings = AppSettings(),
    val isSyncing: Boolean = false,
    val lastSyncTime: Instant? = null
)

// ==========================================
// AuthStateManager (认证状态)
// ==========================================
@Singleton
class AuthStateManager @Inject constructor(
    private val tokenManager: TokenManager,
    private val authApi: AuthApi
) {
    private val _authState = MutableStateFlow<AuthState>(AuthState.Unknown)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        // 检查本地 Token
        viewModelScope.launch {
            val token = tokenManager.getAccessToken()
            if (token != null && !tokenManager.isTokenExpired()) {
                _authState.value = AuthState.Authenticated(tokenManager.getUser()!!)
            } else {
                _authState.value = AuthState.Unauthenticated
            }
        }
    }

    suspend fun login(email: String, password: String): MoeResult<User> {
        return try {
            val response = authApi.login(LoginRequest(email, password))
            val authData = response.getOrThrow()
            
            tokenManager.saveTokens(authData.accessToken, authData.refreshToken)
            tokenManager.saveUser(authData.user)
            
            _authState.value = AuthState.Authenticated(authData.user)
            MoeResult.Success(authData.user)
        } catch (e: Exception) {
            MoeResult.Error(MoeError.fromException(e))
        }
    }

    suspend fun logout() {
        tokenManager.clearTokens()
        _authState.value = AuthState.Unauthenticated
    }
}

sealed interface AuthState {
    data object Unknown : AuthState
    data object Unauthenticated : AuthState
    data class Authenticated(val user: User) : AuthState
}
```

---

## 9. UI 状态管理方案

### 9.1 Compose 状态管理策略

```kotlin
// ==========================================
// 状态提升原则
// ==========================================

// 1. Screen 层: 接收 ViewModel 的状态
@Composable
fun TransactionListScreen(
    viewModel: TransactionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val filter by viewModel.filter.collectAsStateWithLifecycle()
    
    // 状态向下传递，事件向上传递
    TransactionListContent(
        uiState = uiState,
        filter = filter,
        onTransactionClick = viewModel::onTransactionClick,
        onFilterChanged = viewModel::onFilterChanged,
        onDeleteClick = viewModel::onDeleteTransaction
    )
}

// 2. Content 层: 无状态 Composable
@Composable
fun TransactionListContent(
    uiState: TransactionListUiState,
    filter: TransactionFilter,
    onTransactionClick: (String) -> Unit,
    onFilterChanged: (TransactionFilter) -> Unit,
    onDeleteClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Content 只关心渲染，不关心状态来源
}

// 3. Component 层: 完全无状态
@Composable
fun TransactionItem(
    transaction: Transaction,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onSelectionToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 组件完全由参数控制
}

// ==========================================
// 状态持有者 (复杂组件)
// ==========================================

// 对于复杂组件，使用状态持有者封装
@Stable
class AmountInputState(
    initialValue: BigDecimal = BigDecimal.ZERO,
    private val currency: Currency = Currency.CNY
) {
    var value by mutableStateOf(initialValue)
        private set
    
    var error by mutableStateOf<String?>(null)
        private set
    
    var isFocused by mutableStateOf(false)
        private set
    
    val displayValue: String
        @Composable get() = remember(value, currency) {
            MoneyFormatter.format(value, currency)
        }
    
    fun onValueChange(newValue: String) {
        error = null
        value = try {
            newValue.toBigDecimalOrNull() ?: BigDecimal.ZERO
        } catch (e: Exception) {
            BigDecimal.ZERO
        }
    }
    
    fun onFocusChanged(focused: Boolean) {
        isFocused = focused
    }
    
    fun validate(): Boolean {
        return when {
            value <= BigDecimal.ZERO -> {
                error = "金额必须大于 0"
                false
            }
            value > BigDecimal("99999999.99") -> {
                error = "金额超出范围"
                false
            }
            else -> true
        }
    }
}

// 创建状态的 Composable 函数
@Composable
fun rememberAmountInputState(
    initialValue: BigDecimal = BigDecimal.ZERO,
    currency: Currency = Currency.CNY
): AmountInputState {
    return remember(initialValue, currency) {
        AmountInputState(initialValue, currency)
    }
}

// ==========================================
// Paging 状态管理
// ==========================================

@Composable
fun TransactionList(
    transactions: LazyPagingItems<Transaction>,
    isSelectionMode: Boolean,
    selectedIds: Set<String>,
    onItemClick: (String) -> Unit,
    onItemLongClick: () -> Unit,
    onSelectionToggle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        items(
            count = transactions.itemCount,
            key = transactions.itemKey { it.id }
        ) { index ->
            val transaction = transactions[index] ?: return@items
            
            TransactionItem(
                transaction = transaction,
                isSelected = selectedIds.contains(transaction.id),
                isSelectionMode = isSelectionMode,
                onClick = {
                    if (isSelectionMode) {
                        onSelectionToggle(transaction.id)
                    } else {
                        onItemClick(transaction.id)
                    }
                },
                onLongClick = {
                    if (!isSelectionMode) {
                        onItemLongClick()
                    }
                    onSelectionToggle(transaction.id)
                }
            )
        }
        
        // 加载状态
        when (transactions.loadState.append) {
            is LoadState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
            is LoadState.Error -> {
                item {
                    RetryItem(
                        onRetry = { transactions.retry() }
                    )
                }
            }
            is LoadState.NotLoading -> {}
        }
        
        // 初始加载
        when (transactions.loadState.refresh) {
            is LoadState.Loading -> {
                items(10) {
                    TransactionItemShimmer()
                }
            }
            is LoadState.Error -> {
                item {
                    ErrorState(
                        message = (transactions.loadState.refresh as LoadState.Error).error.message,
                        onRetry = { transactions.retry() }
                    )
                }
            }
            is LoadState.NotLoading -> {}
        }
    }
}
```

### 9.2 状态管理最佳实践

```kotlin
// ==========================================
// 使用 derivedStateOf 优化重组
// ==========================================

@Composable
fun TransactionSummary(transactions: List<Transaction>) {
    // 避免每次重组都重新计算
    val totalIncome by remember(transactions) {
        derivedStateOf {
            transactions
                .filter { it.type == TransactionType.INCOME }
                .sumOf { it.amount }
        }
    }
    
    val totalExpense by remember(transactions) {
        derivedStateOf {
            transactions
                .filter { it.type == TransactionType.EXPENSE }
                .sumOf { it.amount }
        }
    }
    
    val balance by remember(totalIncome, totalExpense) {
        derivedStateOf { totalIncome - totalExpense }
    }
    
    SummaryCard(
        income = totalIncome,
        expense = totalExpense,
        balance = balance
    )
}

// ==========================================
// 使用 snapshotFlow 响应状态变化
// ==========================================

@Composable
fun AutoSaveEditor(
    viewModel: TransactionViewModel
) {
    val textState = remember { mutableStateOf("") }
    
    // 自动保存 (防抖)
    LaunchedEffect(Unit) {
        snapshotFlow { textState.value }
            .debounce(500)
            .distinctUntilChanged()
            .collect { text ->
                viewModel.onNoteChanged(text)
            }
    }
    
    MoeTextField(
        value = textState.value,
        onValueChange = { textState.value = it }
    )
}

// ==========================================
// 使用 collectAsStateWithLifecycle
// ==========================================

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel()
) {
    // 推荐使用 collectAsStateWithLifecycle (自动取消订阅)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    // 对于一次性事件，使用 LaunchedEffect
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is DashboardEvent.NavigateToTransaction -> {
                    // 导航
                }
                is DashboardEvent.ShowBudgetAlert -> {
                    // 显示警告
                }
            }
        }
    }
}

// ==========================================
// 状态持久化 (屏幕旋转等配置变更)
// ==========================================

@HiltViewModel
class TransactionDetailViewModel @Inject constructor(
    private val getTransaction: GetTransactionDetailUseCase,
    savedStateHandle: SavedStateHandle
) : MoeViewModel() {

    // SavedStateHandle 自动持久化
    private val transactionId: String = savedStateHandle["transactionId"]!!

    // 编辑状态也持久化
    private val _editState = savedStateHandle.getStateFlow<TransactionEditState>(
        "editState",
        TransactionEditState()
    )
    val editState: StateFlow<TransactionEditState> = _editState.asStateFlow()
    
    // 滚动位置
    private val scrollState = savedStateHandle.getStateFlow("scrollPosition", 0)

    init {
        loadTransaction()
    }

    private fun loadTransaction() {
        launch {
            getTransaction(GetTransactionDetailUseCase.Params(transactionId))
                .collect { transaction ->
                    _uiState.value = TransactionDetailUiState.Success(transaction)
                }
        }
    }
}
```

### 9.3 Compose 性能优化

```kotlin
// ==========================================
// 使用 @Stable 和 @Immutable 优化
// ==========================================

@Immutable
data class Transaction(
    val id: String,
    val amount: BigDecimal,
    val type: TransactionType,
    val category: Category,
    val account: Account,
    val note: String,
    val date: LocalDate,
    val tags: List<Tag>
)

@Stable
class TransactionFilterState {
    var type by mutableStateOf<TransactionType?>(null)
    var categoryId by mutableStateOf<String?>(null)
    var dateRange by mutableStateOf<LocalDateRange?>(null)
    var sortBy by mutableStateOf(SortBy.DATE)
    var sortOrder by mutableStateOf(SortOrder.DESC)
    
    fun toFilter(): TransactionFilter {
        return TransactionFilter(
            type = type,
            categoryId = categoryId,
            startDate = dateRange?.start,
            endDate = dateRange?.endInclusive,
            sortBy = sortBy,
            sortOrder = sortOrder
        )
    }
}

// ==========================================
// 使用 key 优化 LazyColumn
// ==========================================

LazyColumn {
    items(
        count = items.size,
        key = { index -> items[index].id } // 提供稳定的 key
    ) { index ->
        TransactionItem(transaction = items[index])
    }
}

// ==========================================
// 使用 ContentLambda 避免不必要的重组
// ==========================================

@Composable
fun TransactionItem(
    transaction: Transaction,
    onClick: () -> Unit
) {
    // 避免每次重组都创建新的 lambda
    val clickHandler = remember(transaction.id) {
        { onClick() }
    }
    
    Card(onClick = clickHandler) {
        // ...
    }
}
```

---

## 10. 企业级扩展方案

### 10.1 插件化架构

```kotlin
// ==========================================
// 插件接口定义
// ==========================================

interface Plugin {
    val id: String
    val name: String
    val version: String
    val description: String
    
    // 生命周期
    suspend fun onCreate(context: PluginContext)
    suspend fun onStart()
    suspend fun onStop()
    suspend fun onDestroy()
    
    // 功能扩展点
    fun getTransactionProcessors(): List<TransactionProcessor>
    fun getReportGenerators(): List<ReportGenerator>
    fun getExportFormats(): List<ExportFormat>
    fun getSettingsScreens(): List<SettingsScreen>
    fun getMenuItems(): List<MenuItem>
}

interface PluginContext {
    val database: MoeDatabase
    val networkClient: OkHttpClient
    val preferences: PreferencesManager
    val pluginManager: PluginManager
}

// ==========================================
// 内置插件示例
// ==========================================

class RecurringPlugin : Plugin {
    override val id = "builtin.recurring"
    override val name = "周期性交易"
    override val version = "1.0.0"
    override val description = "支持周期性交易的自动创建"

    override suspend fun onCreate(context: PluginContext) {
        // 初始化插件资源
    }

    override fun getTransactionProcessors(): List<TransactionProcessor> {
        return listOf(RecurringTransactionProcessor())
    }

    override fun getMenuItems(): List<MenuItem> {
        return listOf(
            MenuItem(
                id = "recurring_transactions",
                title = "周期性交易",
                icon = "ic_recurring",
                route = "plugin/recurring/transactions"
            )
        )
    }
}

class CurrencyPlugin : Plugin {
    override val id = "builtin.currency"
    override val name = "多币种支持"
    override val version = "1.0.0"
    override val description = "支持多种货币的汇率转换"

    override fun getTransactionProcessors(): List<TransactionProcessor> {
        return listOf(CurrencyConversionProcessor())
    }

    override fun getReportGenerators(): List<ReportGenerator> {
        return listOf(MultiCurrencyReportGenerator())
    }
}

// ==========================================
// 插件管理器
// ==========================================

@Singleton
class PluginManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: MoeDatabase,
    private val networkClient: OkHttpClient,
    private val preferences: PreferencesManager
) {
    private val _plugins = MutableStateFlow<List<Plugin>>(emptyList())
    val plugins: StateFlow<List<Plugin>> = _plugins.asStateFlow()
    
    private val pluginRegistry = mutableMapOf<String, Plugin>()
    
    // 注册内置插件
    fun registerBuiltinPlugins() {
        registerPlugin(RecurringPlugin())
        registerPlugin(CurrencyPlugin())
        registerPlugin(NotificationPlugin())
    }
    
    // 动态加载插件
    suspend fun loadPlugin(pluginPath: String) {
        // 从 APK 动态加载 (未来扩展)
        val plugin = loadPluginFromApk(pluginPath)
        registerPlugin(plugin)
    }
    
    private fun registerPlugin(plugin: Plugin) {
        pluginRegistry[plugin.id] = plugin
        pluginRegistry.values.toList().let {
            _plugins.value = it
        }
    }
    
    suspend fun enablePlugin(pluginId: String) {
        pluginRegistry[pluginId]?.onStart()
    }
    
    suspend fun disablePlugin(pluginId: String) {
        pluginRegistry[pluginId]?.onStop()
    }
    
    // 获取所有交易处理器
    fun getAllTransactionProcessors(): List<TransactionProcessor> {
        return pluginRegistry.values.flatMap { it.getTransactionProcessors() }
    }
    
    // 获取所有报表生成器
    fun getAllReportGenerators(): List<ReportGenerator> {
        return pluginRegistry.values.flatMap { it.getReportGenerators() }
    }
    
    // 获取所有导出格式
    fun getAllExportFormats(): List<ExportFormat> {
        return pluginRegistry.values.flatMap { it.getExportFormats() }
    }
    
    // 获取所有菜单项
    fun getAllMenuItems(): List<MenuItem> {
        return pluginRegistry.values.flatMap { it.getMenuItems() }
    }
}

// ==========================================
// 交易处理器 (插件扩展点)
// ==========================================

interface TransactionProcessor {
    // 处理交易 (可以在交易创建/更新前后添加逻辑)
    suspend fun process(transaction: Transaction): Transaction
    
    // 优先级 (越小越先执行)
    val priority: Int get() = 100
}

// 多币种处理器
class CurrencyConversionProcessor : TransactionProcessor {
    override val priority: Int = 50
    
    override suspend fun process(transaction: Transaction): Transaction {
        if (transaction.currency != Currency.CNY) {
            // 自动转换为默认货币
            val converted = CurrencyConverter.convert(
                amount = transaction.amount,
                from = transaction.currency,
                to = Currency.CNY
            )
            return transaction.copy(
                amount = converted,
                originalAmount = transaction.amount,
                originalCurrency = transaction.currency
            )
        }
        return transaction
    }
}

// ==========================================
// 插件化路由 (Navigation)
// ==========================================

@Composable
fun PluginNavGraph(
    navController: NavHostController,
    pluginManager: PluginManager
) {
    // 动态注册插件路由
    val menuItems by pluginManager.plugins.collectAsStateWithLifecycle()
    
    menuItems.flatMap { plugin ->
        plugin.getMenuItems()
    }.forEach { menuItem ->
        // 动态添加导航路由
        navController.graph.addDestination(
            createNavDestination(menuItem.route, menuItem)
        )
    }
}
```

### 10.2 云同步架构

```kotlin
// ==========================================
// 同步管理器
// ==========================================

@Singleton
class SyncManager @Inject constructor(
    private val syncRepository: SyncRepository,
    private val networkMonitor: NetworkMonitor,
    private val syncQueueDao: SyncQueueDao,
    private val conflictResolver: ConflictResolver
) {
    private val _syncState = MutableStateFlow<SyncState>(SyncState.Idle)
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    // 自动同步 (网络可用时)
    fun startAutoSync(interval: Duration = 5.minutes) {
        CoroutineScope(Dispatchers.IO).launch {
            while (true) {
                delay(interval)
                if (networkMonitor.isConnected.value) {
                    sync()
                }
            }
        }
    }

    // 手动同步
    suspend fun sync(): MoeResult<SyncResult> {
        if (!networkMonitor.isConnected.value) {
            return MoeResult.Error(MoeError.NETWORK_UNAVAILABLE)
        }

        return try {
            _syncState.value = SyncState.Syncing
            
            // 1. 上传本地变更
            val localChanges = syncQueueDao.getUnsynced()
            val uploadResult = syncRepository.uploadChanges(localChanges)
            
            // 2. 下载远程变更
            val lastSyncTime = syncRepository.getLastSyncTime()
            val downloadResult = syncRepository.downloadChanges(lastSyncTime)
            
            // 3. 解决冲突
            val conflicts = downloadResult.conflicts
            val resolved = conflictResolver.resolveAll(conflicts)
            
            // 4. 应用变更
            syncRepository.applyChanges(resolved)
            
            // 5. 标记同步完成
            syncQueueDao.markAllSynced()
            
            _syncState.value = SyncState.Success(SyncResult(
                uploaded = localChanges.size,
                downloaded = downloadResult.changes.size,
                conflicts = conflicts.size
            ))
            
            MoeResult.Success(SyncResult(
                uploaded = localChanges.size,
                downloaded = downloadResult.changes.size,
                conflicts = conflicts.size
            ))
        } catch (e: Exception) {
            _syncState.value = SyncState.Error(e.message)
            MoeResult.Error(MoeError.fromException(e))
        }
    }

    // 冲突解决策略
    suspend fun resolveConflict(
        conflict: SyncConflict,
        strategy: ConflictStrategy
    ): MoeResult<Unit> {
        return when (strategy) {
            ConflictStrategy.USE_LOCAL -> {
                syncRepository.pushLocal(conflict.localVersion)
            }
            ConflictStrategy.USE_REMOTE -> {
                syncRepository.applyRemote(conflict.remoteVersion)
            }
            ConflictStrategy.MERGE -> {
                val merged = conflictResolver.merge(
                    conflict.localVersion,
                    conflict.remoteVersion
                )
                syncRepository.pushMerged(merged)
            }
        }
    }
}

// ==========================================
// 冲突解决器
// ==========================================

class ConflictResolver @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository
) {
    suspend fun resolveAll(
        conflicts: List<SyncConflict>
    ): List<SyncConflict> {
        return conflicts.map { conflict ->
            resolve(conflict)
        }
    }

    private suspend fun resolve(conflict: SyncConflict): SyncConflict {
        return when (conflict.entityType) {
            "Transaction" -> resolveTransactionConflict(conflict)
            "Category" -> resolveCategoryConflict(conflict)
            "Account" -> resolveAccountConflict(conflict)
            else -> conflict
        }
    }

    private suspend fun resolveTransactionConflict(
        conflict: SyncConflict
    ): SyncConflict {
        val local = conflict.localVersion as Transaction
        val remote = conflict.remoteVersion as Transaction
        
        // 三路合并策略
        return if (local.updatedAt > remote.updatedAt) {
            // 本地更新，使用本地版本
            conflict.copy(resolvedVersion = local)
        } else if (remote.updatedAt > local.updatedAt) {
            // 远程更新，使用远程版本
            conflict.copy(resolvedVersion = remote)
        } else {
            // 同时更新，尝试自动合并
            val merged = mergeTransaction(local, remote)
            conflict.copy(resolvedVersion = merged)
        }
    }

    private fun mergeTransaction(
        local: Transaction,
        remote: Transaction
    ): Transaction {
        return Transaction(
            id = local.id,
            // 金额: 取较新的
            amount = if (local.updatedAt > remote.updatedAt) local.amount else remote.amount,
            // 备注: 合并
            note = mergeStrings(local.note, remote.note),
            // 分类: 取较新的
            categoryId = if (local.updatedAt > remote.updatedAt) local.categoryId else remote.categoryId,
            // 标签: 合并去重
            tags = (local.tags + remote.tags).distinct(),
            // 其他字段: 取较新的
            updatedAt = maxOf(local.updatedAt, remote.updatedAt),
            // 服务器版本
            serverVersion = maxOf(local.serverVersion, remote.serverVersion)
        )
    }
}

sealed interface SyncState {
    data object Idle : SyncState
    data object Syncing : SyncState
    data class Success(val result: SyncResult) : SyncState
    data class Error(val message: String?) : SyncState
}

data class SyncResult(
    val uploaded: Int,
    val downloaded: Int,
    val conflicts: Int
)
```

### 10.3 多人协作架构

```kotlin
// ==========================================
// 多用户协作设计
// ==========================================

// 1. 共享账本
@Entity(tableName = "shared_ledgers")
data class SharedLedgerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val ownerId: String,
    val type: String, // "PERSONAL" | "FAMILY" | "GROUP"
    @ColumnInfo(name = "invite_code")
    val inviteCode: String,
    val permissions: String, // JSON: {"read":true,"write":true,"admin":false}
    @ColumnInfo(name = "created_at") val createdAt: Instant
)

@Entity(tableName = "ledger_members")
data class LedgerMemberEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "ledger_id") val ledgerId: String,
    @ColumnInfo(name = "user_id") val userId: String,
    val role: String, // "OWNER" | "ADMIN" | "MEMBER" | "VIEWER"
    @ColumnInfo(name = "joined_at") val joinedAt: Instant
)

// 2. 操作审计日志
@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "ledger_id") val ledgerId: String,
    @ColumnInfo(name = "user_id") val userId: String,
    val action: String, // "CREATE" | "UPDATE" | "DELETE"
    val entityType: String,
    @ColumnInfo(name = "entity_id") val entityId: String,
    val changes: String, // JSON: {"field":"amount","old":100,"new":200}
    @ColumnInfo(name = "created_at") val createdAt: Instant
)

// 3. 实时协作 WebSocket
interface CollaborationService {
    fun joinLedger(ledgerId: String): Flow<CollaborationEvent>
    fun broadcastEdit(event: CollaborationEvent)
    fun leaveLedger(ledgerId: String)
}

sealed interface CollaborationEvent {
    data class TransactionCreated(val transaction: Transaction) : CollaborationEvent
    data class TransactionUpdated(val transaction: Transaction) : CollaborationEvent
    data class TransactionDeleted(val transactionId: String) : CollaborationEvent
    data class MemberJoined(val member: LedgerMember) : CollaborationEvent
    data class MemberLeft(val memberId: String) : CollaborationEvent
    data class ConflictDetected(val conflict: SyncConflict) : CollaborationEvent
}

// 4. 权限管理
class PermissionManager @Inject constructor(
    private val ledgerMemberDao: LedgerMemberDao
) {
    suspend fun canPerformAction(
        ledgerId: String,
        userId: String,
        action: PermissionAction
    ): Boolean {
        val member = ledgerMemberDao.getMember(ledgerId, userId)
            ?: return false
        
        return when (action) {
            PermissionAction.READ -> true
            PermissionAction.WRITE -> member.role in listOf("OWNER", "ADMIN", "MEMBER")
            PermissionAction.DELETE -> member.role in listOf("OWNER", "ADMIN")
            PermissionAction.MANAGE_MEMBERS -> member.role in listOf("OWNER", "ADMIN")
            PermissionAction.DELETE_LEDGER -> member.role == "OWNER"
            PermissionAction.EXPORT -> member.role in listOf("OWNER", "ADMIN", "MEMBER")
        }
    }
}

enum class PermissionAction {
    READ, WRITE, DELETE, MANAGE_MEMBERS, DELETE_LEDGER, EXPORT
}
```

### 10.4 监控与埋点

```kotlin
// ==========================================
// 性能监控
// ==========================================

@Singleton
class PerformanceMonitor @Inject constructor(
    @ApplicationContext private val context: Context
) {
    // 启动时间监控
    fun monitorAppStartup(block: suspend () -> Unit) {
        val startTime = SystemClock.elapsedRealtime()
        CoroutineScope(Dispatchers.Main).launch {
            block()
            val endTime = SystemClock.elapsedRealtime()
            val duration = endTime - startTime
            Analytics.trackEvent("app_startup", mapOf("duration_ms" to duration))
        }
    }

    // 页面加载时间
    fun monitorScreenLoad(screenName: String, block: suspend () -> Unit) {
        val startTime = SystemClock.elapsedRealtime()
        CoroutineScope(Dispatchers.Main).launch {
            block()
            val duration = SystemClock.elapsedRealtime() - startTime
            Analytics.trackEvent("screen_load", mapOf(
                "screen" to screenName,
                "duration_ms" to duration
            ))
        }
    }
}

// ==========================================
// 埋点接口
// ==========================================

object Analytics {
    private val trackers = mutableListOf<AnalyticsTracker>()
    
    fun addTracker(tracker: AnalyticsTracker) {
        trackers.add(tracker)
    }
    
    fun trackEvent(event: String, properties: Map<String, Any> = emptyMap()) {
        trackers.forEach { it.track(event, properties) }
    }
    
    fun trackScreen(screenName: String) {
        trackers.forEach { it.trackScreen(screenName) }
    }
    
    fun trackError(error: Throwable, context: String? = null) {
        trackers.forEach { it.trackError(error, context) }
    }
}

interface AnalyticsTracker {
    fun track(event: String, properties: Map<String, Any>)
    fun trackScreen(screenName: String)
    fun trackError(error: Throwable, context: String?)
}

// Firebase Analytics 实现
class FirebaseAnalyticsTracker @Inject constructor(
    @ApplicationContext private val context: Context
) : AnalyticsTracker {
    
    private val analytics = FirebaseAnalytics.getInstance(context)
    
    override fun track(event: String, properties: Map<String, Any>) {
        val bundle = Bundle().apply {
            properties.forEach { (key, value) ->
                when (value) {
                    is String -> putString(key, value)
                    is Int -> putInt(key, value)
                    is Long -> putLong(key, value)
                    is Double -> putDouble(key, value)
                    is Boolean -> putBoolean(key, value)
                }
            }
        }
        analytics.logEvent(event, bundle)
    }

    override fun trackScreen(screenName: String) {
        analytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, Bundle().apply {
            putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
        })
    }

    override fun trackError(error: Throwable, context: String?) {
        analytics.logEvent("app_error", Bundle().apply {
            putString("error_type", error.javaClass.simpleName)
            putString("error_message", error.message)
            putString("context", context)
        })
    }
}
```

### 10.5 CI/CD 配置

```yaml
# .github/workflows/android.yml
name: Android CI

on:
  push:
    branches: [ main, develop ]
  pull_request:
    branches: [ main ]

jobs:
  build:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v4
    
    - name: Set up JDK 21
      uses: actions/setup-java@v4
      with:
        java-version: '21'
        distribution: 'temurin'
    
    - name: Setup Gradle
      uses: gradle/actions/setup-gradle@v3
    
    - name: Grant execute permission for gradlew
      run: chmod +x gradlew
    
    - name: Run Lint
      run: ./gradlew lintDebug
    
    - name: Run Unit Tests
      run: ./gradlew testDebugUnitTest
    
    - name: Run Android Lint
      run: ./gradlew lintDebug --no-build-cache
    
    - name: Build Debug APK
      run: ./gradlew assembleDebug
    
    - name: Run Instrumented Tests
      uses: reactivecircus/android-emulator-runner@v2
      with:
        api-level: 34
        script: ./gradlew connectedDebugAndroidTest

  release:
    needs: build
    if: github.ref == 'refs/heads/main'
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v4
    
    - name: Build Release APK
      run: ./gradlew assembleRelease
    
    - name: Upload to Play Store
      uses: r0adkll/upload-google-play@v1
      with:
        serviceAccountJsonPlainText: ${{ secrets.SERVICE_ACCOUNT_JSON }}
        packageName: com.moeteam.moeledger
        releaseFiles: app/build/outputs/apk/release/*.apk
        track: internal
```

---

## 附录

### A. build.gradle.kts (app 模块)

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.dagger.hilt.android")
    id("com.google.devtools.ksp")
    id("androidx.navigation.safeargs.kotlin")
    id("com.google.android.gms.google-services")
}

android {
    namespace = "com.moeteam.moeledger"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.moeteam.moeledger"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
        
        testInstrumentationRunner = "com.moeteam.moeledger.HiltTestRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    kotlinOptions {
        jvmTarget = "21"
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    // Core modules
    implementation(project(":core:common"))
    implementation(project(":core:data"))
    implementation(project(":core:domain"))
    implementation(project(":core:database"))
    implementation(project(":core:network"))
    implementation(project(":core:ui"))
    implementation(project(":core:plugin"))
    
    // Feature modules
    implementation(project(":feature:auth"))
    implementation(project(":feature:home"))
    implementation(project(":feature:transaction"))
    implementation(project(":feature:category"))
    implementation(project(":feature:account"))
    implementation(project(":feature:budget"))
    implementation(project(":feature:report"))
    implementation(project(":feature:export"))
    implementation(project(":feature:settings"))
    implementation(project(":feature:sync"))
    
    // Plugin
    implementation(project(":plugin-registry"))
    
    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)
    
    // Navigation
    implementation(libs.navigation.compose)
    implementation(libs.navigation.runtime.ktx)
    
    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
```

### B. 版本目录 (gradle/libs.versions.toml)

```toml
[versions]
kotlin = "2.0.21"
compose-bom = "2024.12.01"
hilt = "2.53.1"
room = "2.7.0"
retrofit = "2.11.0"
okhttp = "4.12.0"
kotlinx-serialization = "1.7.3"
coroutines = "1.9.0"
coil = "2.7.0"
mpandroidchart = "3.1.0"
poi = "5.2.5"
navigation = "2.8.5"
lifecycle = "2.8.7"
datastore = "1.1.1"
paging = "3.3.4"

[libraries]
# Compose
compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "compose-bom" }
compose-ui = { group = "androidx.compose.ui", name = "ui" }
compose-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
compose-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
compose-material3 = { group = "androidx.compose.material3", name = "material3" }
compose-material-icons = { group = "androidx.compose.material", name = "material-icons-extended" }

# Hilt
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-compiler = { group = "com.google.dagger", name = "hilt-android-compiler", version.ref = "hilt" }
hilt-navigation-compose = { group = "androidx.hilt", name = "hilt-navigation-compose", version = "1.2.0" }

# Room
room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "room" }
room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }
room-paging = { group = "androidx.room", name = "room-paging", version.ref = "room" }

# Network
retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
retrofit-kotlinx-serialization = { group = "com.squareup.retrofit2", name = "converter-kotlinx-serialization", version.ref = "retrofit" }
okhttp = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }
okhttp-logging = { group = "com.squareup.okhttp3", name = "logging-interceptor", version.ref = "okhttp" }
okhttp-okhttp = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }

# Serialization
kotlinx-serialization-json = { group = "org.jetbrains.kotlinx", name = "kotlinx-serialization-json", version.ref = "kotlinx-serialization" }

# Coroutines
coroutines-core = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-core", version.ref = "coroutines" }
coroutines-android = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-android", version.ref = "coroutines" }
coroutines-test = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-test", version.ref = "coroutines" }

# Navigation
navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigation" }
navigation-runtime-ktx = { group = "androidx.navigation", name = "navigation-runtime-ktx", version.ref = "navigation" }

# Lifecycle
lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version.ref = "lifecycle" }
lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version.ref = "lifecycle" }
lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycle" }

# Paging
paging-runtime = { group = "androidx.paging", name = "paging-runtime", version.ref = "paging" }
paging-compose = { group = "androidx.paging", name = "paging-compose", version.ref = "paging" }

# DataStore
datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastore" }

# Coil
coil-compose = { group = "io.coil-kt", name = "coil-compose", version.ref = "coil" }

# Charts (MPAndroidChart Compose wrapper)
mpandroidchart = { group = "com.github.PhilJay", name = "MPAndroidChart", version.ref = "mpandroidchart" }

# Excel
poi-ooxml = { group = "org.apache.poi", name = "poi-ooxml", version.ref = "poi" }

# Testing
junit = { group = "junit", name = "junit", version = "4.13.2" }
turbine = { group = "app.cash.turbine", name = "turbine", version = "1.2.0" }

[plugins]
android-application = { id = "com.android.application", version = "8.7.3" }
android-library = { id = "com.android.library", version = "8.7.3" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
hilt = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
ksp = { id = "com.google.devtools.ksp", version = "2.0.21-1.0.28" }
navigation-safeargs = { id = "androidx.navigation.safeargs.kotlin", version.ref = "navigation" }
```

---

> **文档完成** — MoeLedger 企业级个人财务管理APP 架构设计 v1.0.0
