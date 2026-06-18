# Report Module - 财务报告系统模块

## 目录结构

```
feature/report/
├── build.gradle.kts
├── README.md
└── src/main/java/com/moeteam/moeledger/report/
    ├── presentation/                          # 表现层
    │   ├── ReportUiState.kt                  # UI状态定义
    │   ├── ReportViewModel.kt                # ViewModel
    │   └── components/                       # 组件
    │
    ├── domain/                                # 领域层
    │   ├── model/
    │   │   └── ReportModels.kt               # 领域模型
    │   ├── repository/
    │   │   └── ReportRepository.kt           # Repository接口
    │   └── usecase/
    │       └── ReportUseCases.kt             # UseCase
    │
    ├── data/                                  # 数据层
    │   └── repository/
    │       └── ReportRepositoryImpl.kt       # Repository实现
    │
    ├── pdf/                                   # PDF生成
    │   └── PdfGenerator.kt                   # PDF生成器
    │
    ├── di/                                    # 依赖注入
    │   └── ReportModule.kt                   # Hilt Module
    │
    └── navigation/                            # 导航
        └── ReportNavigation.kt               # 导航图
```

## 功能模块

### 1. 报告类型

| 类型 | 说明 | 包含内容 |
|------|------|---------|
| MONTHLY | 月度报告 | 当月详细分析 |
| QUARTERLY | 季度报告 | 季度汇总分析 |
| YEARLY | 年度报告 | 年度综合分析 |

### 2. 报告内容

| 章节 | 说明 |
|------|------|
| 封面 | 报告标题、周期、日期 |
| 目录 | 章节列表、页码 |
| 资产分析 | 资产、负债、净资产 |
| 收入分析 | 收入来源、趋势 |
| 支出分析 | 分类支出、趋势 |
| 预算分析 | 预算执行情况 |
| 借贷分析 | 债权债务情况 |
| AI 点评 | 智能分析建议 |
| 总结 | 关键指标、建议 |

### 3. PDF 特性

- A4 尺寸支持
- 专业排版
- 图表可视化
- 页眉页脚
- 目录导航

### 4. 分享/打印

- PDF 文件分享
- 系统打印支持
- 文件管理

## PDF 生成

### 使用 PdfDocument API

```kotlin
class PdfGenerator @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun generatePdf(report: FinancialReport): String? {
        val document = PdfDocument()
        
        // 1. 生成封面
        val coverPage = generateCoverPage(report)
        document.startPage(coverPage.page)
        document.finishPage(coverPage.page)
        
        // 2. 生成目录
        // 3. 生成各章节
        // 4. 保存文件
        
        document.close()
        return filePath
    }
}
```

### A4 尺寸

```kotlin
// A4 尺寸 (像素)
private val pageWidth = 595  // 210mm
private val pageHeight = 842 // 297mm

// 页边距
private val marginLeft = 50f
private val marginRight = 50f
private val marginTop = 60f
private val marginBottom = 60f
```

### 排版设计

```kotlin
// 画笔配置
private val titlePaint = Paint().apply {
    textSize = 24f
    typeface = Typeface.DEFAULT_BOLD
    color = Color.BLACK
}

private val subtitlePaint = Paint().apply {
    textSize = 18f
    typeface = Typeface.DEFAULT_BOLD
    color = Color.DKGRAY
}

private val bodyPaint = Paint().apply {
    textSize = 12f
    color = Color.DKGRAY
}
```

## 分享/打印

### 分享 Intent

```kotlin
fun createShareIntent(filePath: String, title: String): Intent {
    val file = File(filePath)
    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
    
    return Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, title)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
}
```

### 打印 Intent

```kotlin
fun createPrintIntent(filePath: String): Intent {
    val file = File(filePath)
    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
    
    return Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "application/pdf")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
}
```

### FileProvider 配置

```xml
<!-- AndroidManifest.xml -->
<provider
    android:name="androidx.core.content.FileProvider"
    android:authorities="${applicationId}.fileprovider"
    android:exported="false"
    android:grantUriPermissions="true">
    <meta-data
        android:name="android.support.FILE_PROVIDER_PATHS"
        android:resource="@xml/file_paths" />
</provider>

<!-- res/xml/file_paths.xml -->
<paths>
    <external-files-path
        name="reports"
        path="Documents/reports/" />
</paths>
```

## 导航

```kotlin
// 路由定义
object ReportRoutes {
    const val REPORT_MAIN = "report"
    const val REPORT_GENERATE = "report/generate"
    const val REPORT_PREVIEW = "report/preview/{reportId}"
    const val REPORT_HISTORY = "report/history"
    
    fun reportPreview(reportId: String) = "report/preview/$reportId"
}

// 导航扩展函数
fun NavController.navigateToReport() {
    navigate(ReportRoutes.REPORT_MAIN)
}

fun NavController.navigateToReportPreview(reportId: String) {
    navigate(ReportRoutes.reportPreview(reportId))
}
```

## 预览

```kotlin
@Preview(showBackground = true)
@Composable
private fun ReportPreview() {
    MoeLedgerTheme {
        ReportCard(
            report = FinancialReport(
                id = "1",
                type = ReportType.MONTHLY,
                title = "2024年1月财务报告",
                period = "2024年1月",
                status = ReportStatus.COMPLETED
            ),
            onClick = {},
            onShare = {},
            onPrint = {},
            onDelete = {}
        )
    }
}
```

## 注意事项

1. **文件权限**: 需要存储权限才能保存 PDF 文件
2. **内存使用**: 大报告生成时注意内存管理
3. **兼容性**: 确保 PDF 在不同设备上显示正常
4. **性能**: 异步生成报告，避免阻塞 UI
5. **安全**: 分享时注意隐私保护
