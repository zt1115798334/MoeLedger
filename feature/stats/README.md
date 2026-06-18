# Stats Module - 财务统计中心模块

## 目录结构

```
feature/stats/
├── build.gradle.kts
├── README.md
└── src/main/java/com/moeteam/moeledger/stats/
    ├── presentation/                          # 表现层
    │   ├── StatsUiState.kt                   # UI状态定义
    │   ├── StatsViewModel.kt                 # ViewModel
    │   └── components/                       # 组件
    │       └── Charts.kt                     # 图表组件
    │
    ├── domain/                                # 领域层
    │   ├── model/
    │   │   └── StatsModels.kt                # 领域模型
    │   ├── repository/
    │   │   └── StatsRepository.kt            # Repository接口
    │   └── usecase/
    │       └── StatsUseCases.kt              # UseCase
    │
    ├── data/                                  # 数据层
    │   ├── repository/
    │   │   └── StatsRepositoryImpl.kt        # Repository实现
    │   └── dao/
    │       └── StatsDao.kt                   # DAO (预留)
    │
    ├── export/                                # 导出功能
    │   └── ChartExporter.kt                  # 图表导出工具
    │
    ├── di/                                    # 依赖注入
    │   └── StatsModule.kt                    # Hilt Module
    │
    └── navigation/                            # 导航
        └── StatsNavigation.kt                # 导航图
```

## 功能模块

### 1. 日统计

- 每日收入/支出
- 每日交易笔数
- 日均消费

### 2. 周统计

- 每周收入/支出
- 工作日vs周末消费
- 周消费趋势

### 3. 月统计

- 月度收入/支出
- 储蓄率
- 最高/最低消费日
- 月度消费趋势

### 4. 季度统计

- 季度收入/支出
- 季度环比变化
- 月度对比

### 5. 年统计

- 年度收入/支出
- 年度储蓄
- 月度趋势
- 年同比变化

### 6. 分类统计

- 各分类支出占比
- 分类消费趋势
- 主要消费商户
- 分类对比分析

### 7. 标签统计

- 标签使用频率
- 标签消费金额
- 标签关联分类

### 8. 借贷统计

- 总债权/债务
- 逾期统计
- 月度借贷趋势
- 主要债务人/债权人

### 9. 预算统计

- 预算执行情况
- 各分类预算使用率
- 预算预警

### 10. 资产趋势

- 资产净值变化
- 资产配置比例
- 资产增长趋势

### 11. 现金流分析

- 经营现金流
- 投资现金流
- 筹资现金流
- 现金流趋势

## 图表组件

### 支持的图表类型

| 类型 | 说明 | 适用场景 |
|------|------|---------|
| BAR | 条形图 | 分类对比、月度对比 |
| LINE | 折线图 | 趋势分析 |
| AREA | 面积图 | 累计趋势 |
| PIE | 饼图 | 占比分析 |

### 图表特性

- 动画效果
- 交互点击
- 自适应大小
- 自定义颜色
- 图例显示
- 网格线

### 图表导出

- PNG 格式导出
- 自定义分辨率
- 高清输出

## 架构设计

### 数据流

```
数据库查询
    │
    ▼
Repository 聚合
    │
    ▼
UseCase 处理
    │
    ▼
ViewModel 状态管理
    │
    ▼
Compose UI 渲染
    │
    ▼
图表组件展示
```

### 图表数据模型

```kotlin
data class ChartData(
    val labels: List<String>,
    val datasets: List<ChartDataset>
)

data class ChartDataset(
    val label: String,
    val values: List<Float>,
    val color: String,
    val type: ChartType
)
```

## 导出功能

### PNG 导出

```kotlin
class ChartExporter @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun exportToPng(
        chartData: ChartData,
        chartType: ChartType,
        title: String,
        width: Int = 1920,
        height: Int = 1080
    ): String? {
        // 1. 创建 Bitmap
        // 2. 绘制图表
        // 3. 保存到文件
        // 4. 返回文件路径
    }
}
```

### 导出配置

```kotlin
data class ExportConfig(
    val format: ExportFormat,
    val title: String,
    val dateRange: DateRange,
    val includeCharts: Boolean = true,
    val includeDetails: Boolean = true
)

enum class ExportFormat {
    PNG,
    PDF,
    EXCEL
}
```

## 导航

```kotlin
// 路由定义
object StatsRoutes {
    const val STATS_MAIN = "stats"
    const val STATS_OVERVIEW = "stats/overview"
    const val STATS_CATEGORY = "stats/category"
    const val STATS_TREND = "stats/trend"
    const val STATS_DEBT = "stats/debt"
    const val STATS_BUDGET = "stats/budget"
    const val STATS_CASH_FLOW = "stats/cash_flow"
    const val STATS_EXPORT = "stats/export"
}

// 导航扩展函数
fun NavController.navigateToStats() {
    navigate(StatsRoutes.STATS_MAIN)
}

fun NavController.navigateToStatsOverview() {
    navigate(StatsRoutes.STATS_OVERVIEW)
}
```

## 预览

```kotlin
@Preview(showBackground = true)
@Composable
private fun BarChartPreview() {
    MoeLedgerTheme {
        ChartContainer(
            title = "月度支出",
            chartData = ChartData(
                labels = listOf("1月", "2月", "3月", "4月", "5月", "6月"),
                datasets = listOf(
                    ChartDataset(
                        label = "支出",
                        values = listOf(3000f, 2500f, 4000f, 3500f, 2800f, 3200f),
                        color = "#FF6B6B",
                        type = ChartType.BAR
                    )
                )
            ),
            chartType = ChartType.BAR
        )
    }
}
```

## 注意事项

1. **性能**: 大数据量时使用分页加载
2. **缓存**: 缓存统计结果避免重复计算
3. **更新**: 数据变化时自动刷新统计
4. **导出**: 大图表导出时注意内存使用
5. **交互**: 图表点击支持数据钻取
