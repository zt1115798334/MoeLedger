# Import Module - 账单导入模块

## 目录结构

```
feature/import/
├── build.gradle.kts
├── README.md
└── src/main/java/com/moeteam/moeledger/import/
    ├── presentation/                          # 表现层
    │   ├── ImportUiState.kt                  # UI状态定义
    │   ├── ImportViewModel.kt                # ViewModel
    │   └── components/                       # 组件
    │
    ├── domain/                                # 领域层
    │   ├── model/
    │   │   └── ImportModels.kt               # 领域模型
    │   ├── repository/
    │   │   └── ImportRepository.kt           # Repository接口
    │   └── usecase/
    │       └── ImportUseCases.kt             # UseCase
    │
    ├── data/                                  # 数据层
    │   ├── local/
    │   │   ├── entity/
    │   │   │   └── ImportEntities.kt         # Room Entity
    │   │   └── dao/
    │   │       └── ImportDao.kt              # Room DAO
    │   ├── parser/
    │   │   └── BillParsers.kt                # 账单解析器
    │   └── repository/
    │       └── ImportRepositoryImpl.kt       # Repository实现
    │
    ├── di/                                    # 依赖注入
    │   └── ImportModule.kt                   # Hilt Module
    │
    └── navigation/                            # 导航
        └── ImportNavigation.kt               # 导航图
```

## 支持的账单格式

### 微信账单

| 格式 | 扩展名 | 编码 | 解析器 |
|------|--------|------|--------|
| CSV | .csv | GBK | WechatCsvParser |
| Excel | .xlsx | UTF-8 | WechatExcelParser |

### 支付宝账单

| 格式 | 扩展名 | 编码 | 解析器 |
|------|--------|------|--------|
| CSV | .csv | UTF-8 | AlipayCsvParser |
| Excel | .xlsx | UTF-8 | AlipayExcelParser |

## 功能特性

### 1. 自动解析

- 自动检测文件格式
- 支持多种日期格式
- 支持多种金额格式
- 处理特殊字符

### 2. 自动分类

- 基于关键词匹配
- 支持自定义规则
- 支持正则表达式
- 默认分类推断

### 3. 重复检测

- 基于交易ID检测
- 基于金额+时间检测
- 防止重复导入
- 标记重复记录

### 4. 导入预览

- 显示解析结果
- 显示错误记录
- 显示日期范围
- 显示统计信息

### 5. 导入统计

- 总记录数
- 成功导入数
- 跳过记录数
- 失败记录数
- 收入/支出统计

### 6. 错误记录

- 解析错误记录
- 导入错误记录
- 错误详情展示
- 错误导出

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

## 解析器设计

### 解析器接口

```kotlin
interface BillParser {
    suspend fun parse(inputStream: InputStream): ParseResult
    suspend fun parsePreview(inputStream: InputStream, maxRows: Int): ParseResult
}
```

### 解析流程

```
文件输入
    │
    ▼
检测文件格式
    │
    ▼
选择解析器
    │
    ▼
解析文件
    │
    ├── 解析表头
    │
    ├── 解析数据行
    │   ├── 解析时间
    │   ├── 解析金额
    │   ├── 解析分类
    │   └── 解析其他字段
    │
    └── 处理错误
    │
    ▼
返回 ParseResult
```

### 解析结果

```kotlin
data class ParseResult(
    val transactions: List<ParsedTransaction>,
    val errors: List<ImportError>,
    val totalCount: Int,
    val dateRangeStart: LocalDate?,
    val dateRangeEnd: LocalDate?
)
```

## 导入流程

### 完整导入流程

```
选择文件
    │
    ▼
检测格式
    │
    ▼
解析预览
    │
    ▼
配置导入
    │
    ▼
确认导入
    │
    ├── 匹配分类
    │
    ├── 检测重复
    │
    ├── 过滤数据
    │
    └── 导入数据
    │
    ▼
显示结果
```

### 导入配置

```kotlin
data class ImportConfig(
    val source: ImportSource,
    val defaultAccountId: String,
    val autoCategory: Boolean = true,
    val skipDuplicates: Boolean = true,
    val dateRangeStart: LocalDate? = null,
    val dateRangeEnd: LocalDate? = null,
    val minAmount: BigDecimal? = null,
    val maxAmount: BigDecimal? = null
)
```

## 大文件优化

### 1. 流式解析

```kotlin
// 使用 Kotlin 协程流式处理
reader.useLines { lines ->
    lines.forEach { line ->
        coroutineContext.ensureActive()
        // 解析每一行
    }
}
```

### 2. 批量插入

```kotlin
// 批量插入数据库
importTransactionDao.insertAll(entities)
```

### 3. 内存优化

```kotlin
// 限制预览行数
suspend fun parsePreview(
    inputStream: InputStream, 
    maxRows: Int = 10
): ParseResult
```

### 4. 进度回调

```kotlin
// 实时进度回调
onProgress: (ImportProgress) -> Unit = {}
```

## 数据模型

### ParsedTransaction

```kotlin
data class ParsedTransaction(
    val id: String,
    val source: ImportSource,
    val sourceId: String,
    val type: ImportTransactionType,
    val amount: BigDecimal,
    val counterparty: String?,
    val commodity: String?,
    val category: String?,
    val note: String?,
    val transactionTime: LocalDateTime,
    val transactionDate: LocalDate,
    val paymentMethod: String?,
    val transactionStatus: String?,
    val matchedCategoryId: String?,
    val isDuplicate: Boolean,
    val hasError: Boolean,
    val errorMessage: String?
)
```

### ImportRecord

```kotlin
data class ImportRecord(
    val id: String,
    val source: ImportSource,
    val fileName: String,
    val fileSize: Long,
    val fileHash: String,
    val status: ImportStatus,
    val totalRecords: Int,
    val importedRecords: Int,
    val skippedRecords: Int,
    val failedRecords: Int,
    val dateRangeStart: LocalDate?,
    val dateRangeEnd: LocalDate?,
    val totalAmount: BigDecimal,
    val importedAt: Instant?
)
```

## 分类映射规则

### 规则结构

```kotlin
data class CategoryMappingRule(
    val id: String,
    val source: ImportSource,
    val keyword: String,
    val categoryId: String,
    val categoryName: String,
    val priority: Int,
    val isRegex: Boolean,
    val isEnabled: Boolean
)
```

### 匹配优先级

1. 精确匹配关键词
2. 模糊匹配关键词
3. 正则表达式匹配
4. 默认分类规则

## 导航

```kotlin
// 路由定义
object ImportRoutes {
    const val IMPORT_MAIN = "import"
    const val IMPORT_PREVIEW = "import/preview"
    const val IMPORT_CONFIG = "import/config"
    const val IMPORT_RESULT = "import/result"
    const val IMPORT_HISTORY = "import/history"
    const val CATEGORY_MAPPING = "import/category_mapping"
}

// 导航扩展函数
fun NavController.navigateToImport() {
    navigate(ImportRoutes.IMPORT_MAIN)
}

fun NavController.navigateToImportPreview() {
    navigate(ImportRoutes.IMPORT_PREVIEW)
}

fun NavController.navigateToImportConfig() {
    navigate(ImportRoutes.IMPORT_CONFIG)
}
```

## 测试

### 单元测试

```kotlin
class WechatCsvParserTest {
    private lateinit var parser: WechatCsvParser
    
    @Before
    fun setup() {
        parser = WechatCsvParser()
    }
    
    @Test
    fun `parse wechat csv success`() = runTest {
        val csvContent = """
            微信支付账单明细
            交易时间,交易类型,交易对方,商品,收/支,支付方式,当前状态,交易单号
            2024-01-01 12:00:00,商户消费,美团,午餐,支出/,零钱,支付成功,1234567890
        """.trimIndent()
        
        val inputStream = csvContent.byteInputStream()
        val result = parser.parse(inputStream)
        
        assertEquals(1, result.transactions.size)
        assertEquals("美团", result.transactions[0].counterparty)
    }
    
    @Test
    fun `parse wechat csv with errors`() = runTest {
        val csvContent = """
            微信支付账单明细
            交易时间,交易类型,交易对方,商品,收/支,支付方式,当前状态,交易单号
            invalid-date,商户消费,美团,午餐,支出/,零钱,支付成功,1234567890
        """.trimIndent()
        
        val inputStream = csvContent.byteInputStream()
        val result = parser.parse(inputStream)
        
        assertTrue(result.errors.isNotEmpty())
    }
}
```

### 集成测试

```kotlin
class ImportRepositoryTest {
    private lateinit var repository: ImportRepository
    private lateinit var importRecordDao: ImportRecordDao
    private lateinit var importTransactionDao: ImportTransactionDao
    
    @Before
    fun setup() {
        importRecordDao = mock()
        importTransactionDao = mock()
        repository = ImportRepositoryImpl(importRecordDao, importTransactionDao, mock(), mock())
    }
    
    @Test
    fun `import transactions success`() = runTest {
        val transactions = listOf(
            ParsedTransaction(
                id = "1",
                source = ImportSource.WECHAT_CSV,
                sourceId = "123456",
                type = ImportTransactionType.EXPENSE,
                amount = BigDecimal("100"),
                transactionDate = LocalDate.now(),
                transactionTime = LocalDateTime.now()
            )
        )
        
        val config = ImportConfig(
            source = ImportSource.WECHAT_CSV,
            defaultAccountId = "account1"
        )
        
        val result = repository.importTransactions("import1", transactions, config)
        
        assertTrue(result is MoeResult.Success)
    }
}
```

## 注意事项

1. **编码处理**: 微信CSV使用GBK编码，支付宝CSV使用UTF-8编码
2. **大文件**: 使用流式解析避免内存溢出
3. **重复检测**: 使用文件哈希防止重复导入
4. **错误处理**: 记录解析错误，支持错误导出
5. **性能**: 批量插入数据库，使用协程异步处理
6. **兼容性**: 支持多种日期和金额格式
