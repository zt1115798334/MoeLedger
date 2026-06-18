# MoeLedger 项目文件清单

## 项目根目录

| 文件 | 说明 |
|------|------|
| README.md | 项目说明文档 |
| .gitignore | Git 忽略配置 |
| build.gradle.kts | 项目级构建配置 |
| settings.gradle.kts | 模块配置 |
| gradle.properties | Gradle 配置 |
| gradle/libs.versions.toml | 依赖版本目录 |

## app 模块

| 文件 | 说明 |
|------|------|
| app/build.gradle.kts | 应用模块构建配置 |
| app/proguard-rules.pro | ProGuard 混淆规则 |
| app/src/main/java/.../MoeLedgerApp.kt | Application 类 |
| app/src/main/java/.../MainActivity.kt | 主 Activity |
| app/src/main/java/.../navigation/MoeNavHost.kt | 导航图 |
| app/src/main/java/.../ui/theme/Theme.kt | 主题配置 |
| app/src/main/java/.../ui/theme/Color.kt | 颜色定义 |
| app/src/main/java/.../ui/theme/Type.kt | 字体配置 |
| app/src/main/java/.../ui/theme/Shape.kt | 形状配置 |

## core 模块

### core/common
| 文件 | 说明 |
|------|------|
| MoeResult.kt | 统一 Result 封装 |
| MoeDispatcher.kt | 协程调度器 |
| FlowExtensions.kt | Flow 扩展函数 |

### core/domain
| 文件 | 说明 |
|------|------|
| BaseEntity.kt | 基础实体 |
| BaseUseCase.kt | UseCase 基类 |
| BaseRepository.kt | Repository 基础接口 |

### core/database
| 文件 | 说明 |
|------|------|
| MoeDatabase.kt | Room Database 定义 |
| Converters.kt | TypeConverters |
| Migrations.kt | 数据库迁移 |

### core/network
| 文件 | 说明 |
|------|------|
| MoeApiClient.kt | Retrofit 客户端 |
| NetworkModule.kt | Hilt 网络模块 |
| AuthInterceptor.kt | 认证拦截器 |

### core/ui
| 文件 | 说明 |
|------|------|
| MoeCard.kt | 卡片组件 |
| MoeButton.kt | 按钮组件 |
| MoeTextField.kt | 输入框组件 |
| MoeProgressIndicator.kt | 加载指示器 |

## feature 模块

### feature/home
| 文件 | 说明 |
|------|------|
| HomeViewModel.kt | 首页 ViewModel |
| HomeScreen.kt | 首页 Screen |
| HomeUiState.kt | 首页状态 |

### feature/transaction
| 文件 | 说明 |
|------|------|
| TransactionViewModel.kt | 交易 ViewModel |
| AddTransactionScreen.kt | 添加交易 Screen |
| TransactionUiState.kt | 交易状态 |
| TransactionModels.kt | 交易模型 |
| TransactionDao.kt | 交易 DAO |

### feature/category
| 文件 | 说明 |
|------|------|
| CategoryViewModel.kt | 分类 ViewModel |
| CategoryModels.kt | 分类模型 |
| IconDatabase.kt | 图标数据库 (300+) |
| CategoryDao.kt | 分类 DAO |

### feature/debt
| 文件 | 说明 |
|------|------|
| DebtViewModel.kt | 债务 ViewModel |
| DebtModels.kt | 债务模型 |
| DebtNotificationManager.kt | 通知管理器 |

### feature/import
| 文件 | 说明 |
|------|------|
| BillParsers.kt | 账单解析器 |
| ImportViewModel.kt | 导入 ViewModel |
| ImportModels.kt | 导入模型 |

### feature/backup
| 文件 | 说明 |
|------|------|
| BackupViewModel.kt | 备份 ViewModel |
| BackupModels.kt | 备份模型 |
| EncryptionUtils.kt | 加密工具 |

### feature/ai
| 文件 | 说明 |
|------|------|
| AiViewModel.kt | AI ViewModel |
| AiModels.kt | AI 模型 |
| AiProviders.kt | AI Provider 实现 |
| PromptTemplates.kt | Prompt 模板 |

### feature/stats
| 文件 | 说明 |
|------|------|
| StatsViewModel.kt | 统计 ViewModel |
| StatsModels.kt | 统计模型 |
| Charts.kt | 图表组件 |
| ChartExporter.kt | 图表导出 |

### feature/report
| 文件 | 说明 |
|------|------|
| ReportViewModel.kt | 报告 ViewModel |
| ReportModels.kt | 报告模型 |
| PdfGenerator.kt | PDF 生成器 |

## CI/CD

| 文件 | 说明 |
|------|------|
| .github/workflows/android.yml | GitHub Actions 配置 |

## 测试

| 文件 | 说明 |
|------|------|
| app/src/test/.../ExampleUnitTest.kt | 单元测试示例 |
| app/src/androidTest/.../ExampleInstrumentedTest.kt | 仪器化测试示例 |
| app/src/androidTest/.../HiltTestRunner.kt | Hilt 测试运行器 |

---

## 模块依赖关系

```
app
├── core:common
├── core:data
├── core:domain
├── core:database
├── core:network
├── core:ui
├── core:plugin
├── feature:auth
├── feature:home
├── feature:transaction
├── feature:category
├── feature:account
├── feature:budget
├── feature:debt
├── feature:report
├── feature:stats
├── feature:ai
├── feature:export
├── feature:settings
├── feature:sync
└── plugin-registry
```

## 功能覆盖

| 功能 | 模块 | 状态 |
|------|------|------|
| 收入/支出/转账 | feature:transaction | ✅ |
| 多账户管理 | feature:account | ✅ |
| 分类管理 (300+图标) | feature:category | ✅ |
| 标签系统 | feature:transaction | ✅ |
| 预算管理 | feature:budget | ✅ |
| 债务管理 | feature:debt | ✅ |
| 财务统计 | feature:stats | ✅ |
| AI 分析 | feature:ai | ✅ |
| 财务报告 | feature:report | ✅ |
| 账单导入 | feature:export | ✅ |
| 云备份 | feature:backup | ✅ |
| 设置管理 | feature:settings | ✅ |
| 多主题支持 | core:ui | ✅ |
| 插件化架构 | core:plugin | ✅ |
