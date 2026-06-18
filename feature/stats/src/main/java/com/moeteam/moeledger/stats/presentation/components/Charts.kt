package com.moeteam.moeledger.stats.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moeteam.moeledger.stats.domain.model.ChartData
import com.moeteam.moeledger.stats.domain.model.ChartDataset
import com.moeteam.moeledger.stats.domain.model.ChartType
import com.moeteam.moeledger.ui.theme.MoeLedgerTheme

// ==========================================
// 条形图组件
// ==========================================

@Composable
fun BarChart(
    chartData: ChartData,
    modifier: Modifier = Modifier,
    onBarClick: (Int, ChartDataset) -> Unit = { _, _ -> },
    barWidth: Float = 0.6f,
    animationDuration: Int = 1000
) {
    var animationProgress by remember { mutableFloatStateOf(0f) }
    
    LaunchedEffect(chartData) {
        animationProgress = 0f
        animationProgress = 1f
    }
    
    val animatedProgress by animateFloatAsState(
        targetValue = animationProgress,
        animationSpec = tween(durationMillis = animationDuration),
        label = "bar_animation"
    )
    
    val maxValue = chartData.datasets.flatMap { it.values }.maxOrNull() ?: 1f
    
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(16.dp)
    ) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val barGroupWidth = canvasWidth / chartData.labels.size
        val barWidth = barGroupWidth * barWidth / chartData.datasets.size
        
        chartData.labels.forEachIndexed { labelIndex, label ->
            chartData.datasets.forEachIndexed { datasetIndex, dataset ->
                val value = dataset.values.getOrElse(labelIndex) { 0f }
                val barHeight = (value / maxValue) * canvasHeight * animatedProgress
                
                val x = labelIndex * barGroupWidth + 
                        (barGroupWidth - barWidth * chartData.datasets.size) / 2 +
                        datasetIndex * barWidth
                
                val color = Color(android.graphics.Color.parseColor(dataset.color))
                
                drawRect(
                    color = color,
                    topLeft = Offset(x, canvasHeight - barHeight),
                    size = Size(barWidth - 4.dp.toPx(), barHeight)
                )
            }
        }
    }
}

// ==========================================
// 折线图组件
// ==========================================

@Composable
fun LineChart(
    chartData: ChartData,
    modifier: Modifier = Modifier,
    onPointClick: (Int, ChartDataset) -> Unit = { _, _ -> },
    lineWidth: Float = 3f,
    animationDuration: Int = 1000
) {
    var animationProgress by remember { mutableFloatStateOf(0f) }
    
    LaunchedEffect(chartData) {
        animationProgress = 0f
        animationProgress = 1f
    }
    
    val animatedProgress by animateFloatAsState(
        targetValue = animationProgress,
        animationSpec = tween(durationMillis = animationDuration),
        label = "line_animation"
    )
    
    val maxValue = chartData.datasets.flatMap { it.values }.maxOrNull() ?: 1f
    
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(16.dp)
    ) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val stepX = canvasWidth / (chartData.labels.size - 1).coerceAtLeast(1)
        
        chartData.datasets.forEach { dataset ->
            val color = Color(android.graphics.Color.parseColor(dataset.color))
            val path = Path()
            
            dataset.values.forEachIndexed { index, value ->
                val x = index * stepX
                val y = canvasHeight - (value / maxValue) * canvasHeight * animatedProgress
                
                if (index == 0) {
                    path.moveTo(x, y)
                } else {
                    path.lineTo(x, y)
                }
                
                // 绘制数据点
                drawCircle(
                    color = color,
                    radius = 6.dp.toPx(),
                    center = Offset(x, y)
                )
            }
            
            // 绘制线条
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = lineWidth.dp.toPx())
            )
        }
    }
}

// ==========================================
// 饼图组件
// ==========================================

@Composable
fun PieChart(
    data: List<Pair<String, Float>>,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    onSliceClick: (Int) -> Unit = {},
    animationDuration: Int = 1000
) {
    var animationProgress by remember { mutableFloatStateOf(0f) }
    
    LaunchedEffect(data) {
        animationProgress = 0f
        animationProgress = 1f
    }
    
    val animatedProgress by animateFloatAsState(
        targetValue = animationProgress,
        animationSpec = tween(durationMillis = animationDuration),
        label = "pie_animation"
    )
    
    val total = data.sumOf { it.second.toDouble() }.toFloat()
    
    Canvas(
        modifier = modifier
            .size(200.dp)
            .padding(16.dp)
    ) {
        val canvasSize = size.minDimension
        val radius = canvasSize / 2
        val center = Offset(canvasSize / 2, canvasSize / 2)
        
        var startAngle = -90f
        
        data.forEachIndexed { index, (label, value) ->
            val sweepAngle = (value / total) * 360f * animatedProgress
            val color = colors.getOrElse(index) { Color.Gray }
            
            drawArc(
                color = color,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = true,
                topLeft = Offset.Zero,
                size = Size(canvasSize, canvasSize)
            )
            
            startAngle += sweepAngle
        }
    }
}

// ==========================================
// 面积图组件
// ==========================================

@Composable
fun AreaChart(
    chartData: ChartData,
    modifier: Modifier = Modifier,
    animationDuration: Int = 1000
) {
    var animationProgress by remember { mutableFloatStateOf(0f) }
    
    LaunchedEffect(chartData) {
        animationProgress = 0f
        animationProgress = 1f
    }
    
    val animatedProgress by animateFloatAsState(
        targetValue = animationProgress,
        animationSpec = tween(durationMillis = animationDuration),
        label = "area_animation"
    )
    
    val maxValue = chartData.datasets.flatMap { it.values }.maxOrNull() ?: 1f
    
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(16.dp)
    ) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val stepX = canvasWidth / (chartData.labels.size - 1).coerceAtLeast(1)
        
        chartData.datasets.forEach { dataset ->
            val color = Color(android.graphics.Color.parseColor(dataset.color))
            val path = Path()
            val areaPath = Path()
            
            // 绘制面积
            areaPath.moveTo(0f, canvasHeight)
            
            dataset.values.forEachIndexed { index, value ->
                val x = index * stepX
                val y = canvasHeight - (value / maxValue) * canvasHeight * animatedProgress
                
                if (index == 0) {
                    path.moveTo(x, y)
                    areaPath.lineTo(x, y)
                } else {
                    path.lineTo(x, y)
                    areaPath.lineTo(x, y)
                }
            }
            
            areaPath.lineTo(canvasWidth, canvasHeight)
            areaPath.close()
            
            // 绘制填充区域
            drawPath(
                path = areaPath,
                color = color.copy(alpha = 0.3f)
            )
            
            // 绘制线条
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}

// ==========================================
// 图表容器组件
// ==========================================

@Composable
fun ChartContainer(
    title: String,
    chartData: ChartData?,
    chartType: ChartType,
    isLoading: Boolean = false,
    modifier: Modifier = Modifier,
    onChartTypeChanged: (ChartType) -> Unit = {},
    onBarClick: (Int, ChartDataset) -> Unit = { _, _ -> },
    onPointClick: (Int, ChartDataset) -> Unit = { _, _ -> }
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // 标题和图表类型切换
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
                
                // 图表类型切换按钮
                Row {
                    ChartTypeButton(
                        type = ChartType.BAR,
                        isSelected = chartType == ChartType.BAR,
                        onClick = { onChartTypeChanged(ChartType.BAR) }
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    ChartTypeButton(
                        type = ChartType.LINE,
                        isSelected = chartType == ChartType.LINE,
                        onClick = { onChartTypeChanged(ChartType.LINE) }
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    ChartTypeButton(
                        type = ChartType.AREA,
                        isSelected = chartType == ChartType.AREA,
                        onClick = { onChartTypeChanged(ChartType.AREA) }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 图表内容
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (chartData == null || chartData.datasets.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "暂无数据",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                when (chartType) {
                    ChartType.BAR -> BarChart(
                        chartData = chartData,
                        modifier = Modifier.fillMaxWidth(),
                        onBarClick = onBarClick
                    )
                    ChartType.LINE -> LineChart(
                        chartData = chartData,
                        modifier = Modifier.fillMaxWidth(),
                        onPointClick = onPointClick
                    )
                    ChartType.AREA -> AreaChart(
                        chartData = chartData,
                        modifier = Modifier.fillMaxWidth()
                    )
                    ChartType.PIE -> {
                        // 饼图需要不同的数据格式
                    }
                }
            }
            
            // 图例
            if (chartData != null && chartData.datasets.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                ChartLegend(datasets = chartData.datasets)
            }
        }
    }
}

@Composable
private fun ChartTypeButton(
    type: ChartType,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val icon = when (type) {
        ChartType.BAR -> "📊"
        ChartType.LINE -> "📈"
        ChartType.AREA -> "📉"
        ChartType.PIE -> "🥧"
    }
    
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = icon,
            fontSize = 16.sp
        )
    }
}

@Composable
private fun ChartLegend(datasets: List<ChartDataset>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        datasets.forEach { dataset ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(android.graphics.Color.parseColor(dataset.color)))
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = dataset.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ==========================================
// 预览
// ==========================================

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

@Preview(showBackground = true)
@Composable
private fun LineChartPreview() {
    MoeLedgerTheme {
        ChartContainer(
            title = "收入趋势",
            chartData = ChartData(
                labels = listOf("1月", "2月", "3月", "4月", "5月", "6月"),
                datasets = listOf(
                    ChartDataset(
                        label = "收入",
                        values = listOf(8000f, 8500f, 9000f, 8800f, 9500f, 10000f),
                        color = "#4ECDC4",
                        type = ChartType.LINE
                    )
                )
            ),
            chartType = ChartType.LINE
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PieChartPreview() {
    MoeLedgerTheme {
        PieChart(
            data = listOf(
                "餐饮" to 30f,
                "交通" to 15f,
                "购物" to 25f,
                "娱乐" to 10f,
                "其他" to 20f
            ),
            colors = listOf(
                Color(0xFFFF6B6B),
                Color(0xFF4ECDC4),
                Color(0xFFFFE66D),
                Color(0xFF95E1D3),
                Color(0xFFAA96DA)
            )
        )
    }
}
