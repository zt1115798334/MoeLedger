package com.moeteam.moeledger.stats.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Environment
import androidx.compose.ui.graphics.toArgb
import com.moeteam.moeledger.stats.domain.model.ChartData
import com.moeteam.moeledger.stats.domain.model.ChartDataset
import com.moeteam.moeledger.stats.domain.model.ChartType
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

// ==========================================
// 图表导出工具
// ==========================================

@Singleton
class ChartExporter @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    /**
     * 导出图表为PNG图片
     */
    fun exportToPng(
        chartData: ChartData,
        chartType: ChartType,
        title: String,
        width: Int = 1920,
        height: Int = 1080
    ): String? {
        return try {
            val bitmap = createChartBitmap(chartData, chartType, title, width, height)
            val file = saveBitmapToFile(bitmap, "chart_${System.currentTimeMillis()}.png")
            bitmap.recycle()
            file?.absolutePath
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * 创建图表位图
     */
    private fun createChartBitmap(
        chartData: ChartData,
        chartType: ChartType,
        title: String,
        width: Int,
        height: Int
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        
        // 背景
        canvas.drawColor(Color.WHITE)
        
        // 画笔
        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = 48f
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }
        
        val labelPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = 32f
            isAntiAlias = true
        }
        
        val linePaint = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 2f
            style = Paint.Style.STROKE
        }
        
        // 绘制标题
        canvas.drawText(title, 50f, 80f, titlePaint)
        
        // 绘制图表区域
        val chartLeft = 100f
        val chartTop = 150f
        val chartRight = width - 50f
        val chartBottom = height - 150f
        val chartWidth = chartRight - chartLeft
        val chartHeight = chartBottom - chartTop
        
        // 绘制网格线
        for (i in 0..5) {
            val y = chartTop + (chartHeight * i / 5)
            canvas.drawLine(chartLeft, y, chartRight, y, linePaint)
        }
        
        // 计算最大值
        val maxValue = chartData.datasets.flatMap { it.values }.maxOrNull() ?: 1f
        
        // 绘制数据
        when (chartType) {
            ChartType.BAR -> drawBarChart(canvas, chartData, chartLeft, chartTop, chartWidth, chartHeight, maxValue)
            ChartType.LINE -> drawLineChart(canvas, chartData, chartLeft, chartTop, chartWidth, chartHeight, maxValue)
            ChartType.AREA -> drawAreaChart(canvas, chartData, chartLeft, chartTop, chartWidth, chartHeight, maxValue)
            ChartType.PIE -> drawPieChart(canvas, chartData, chartLeft, chartTop, chartWidth, chartHeight)
        }
        
        // 绘制X轴标签
        val labelWidth = chartWidth / chartData.labels.size
        chartData.labels.forEachIndexed { index, label ->
            val x = chartLeft + index * labelWidth + labelWidth / 2
            canvas.drawText(label, x - 20, chartBottom + 50f, labelPaint)
        }
        
        return bitmap
    }
    
    private fun drawBarChart(
        canvas: Canvas,
        chartData: ChartData,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        maxValue: Float
    ) {
        val barPaint = Paint().apply {
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        
        val barGroupWidth = width / chartData.labels.size
        val barWidth = barGroupWidth * 0.6f / chartData.datasets.size
        
        chartData.labels.forEachIndexed { labelIndex, _ ->
            chartData.datasets.forEachIndexed { datasetIndex, dataset ->
                val value = dataset.values.getOrElse(labelIndex) { 0f }
                val barHeight = (value / maxValue) * height
                
                val x = left + labelIndex * barGroupWidth + 
                        (barGroupWidth - barWidth * chartData.datasets.size) / 2 +
                        datasetIndex * barWidth
                
                barPaint.color = Color(android.graphics.Color.parseColor(dataset.color))
                
                canvas.drawRect(
                    x,
                    top + height - barHeight,
                    x + barWidth - 4f,
                    top + height,
                    barPaint
                )
            }
        }
    }
    
    private fun drawLineChart(
        canvas: Canvas,
        chartData: ChartData,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        maxValue: Float
    ) {
        val linePaint = Paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            isAntiAlias = true
        }
        
        val pointPaint = Paint().apply {
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        
        val stepX = width / (chartData.labels.size - 1).coerceAtLeast(1)
        
        chartData.datasets.forEach { dataset ->
            val color = Color(android.graphics.Color.parseColor(dataset.color))
            linePaint.color = color
            pointPaint.color = color
            
            val path = Path()
            
            dataset.values.forEachIndexed { index, value ->
                val x = left + index * stepX
                val y = top + height - (value / maxValue) * height
                
                if (index == 0) {
                    path.moveTo(x, y)
                } else {
                    path.lineTo(x, y)
                }
                
                // 绘制数据点
                canvas.drawCircle(x, y, 8f, pointPaint)
            }
            
            // 绘制线条
            canvas.drawPath(path, linePaint)
        }
    }
    
    private fun drawAreaChart(
        canvas: Canvas,
        chartData: ChartData,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        maxValue: Float
    ) {
        val fillPaint = Paint().apply {
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        
        val linePaint = Paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            isAntiAlias = true
        }
        
        val stepX = width / (chartData.labels.size - 1).coerceAtLeast(1)
        
        chartData.datasets.forEach { dataset ->
            val color = Color(android.graphics.Color.parseColor(dataset.color))
            fillPaint.color = Color.argb(76, Color.red(color), Color.green(color), Color.blue(color))
            linePaint.color = color
            
            val linePath = Path()
            val areaPath = Path()
            
            areaPath.moveTo(left, top + height)
            
            dataset.values.forEachIndexed { index, value ->
                val x = left + index * stepX
                val y = top + height - (value / maxValue) * height
                
                if (index == 0) {
                    linePath.moveTo(x, y)
                    areaPath.lineTo(x, y)
                } else {
                    linePath.lineTo(x, y)
                    areaPath.lineTo(x, y)
                }
            }
            
            areaPath.lineTo(left + width, top + height)
            areaPath.close()
            
            canvas.drawPath(areaPath, fillPaint)
            canvas.drawPath(linePath, linePaint)
        }
    }
    
    private fun drawPieChart(
        canvas: Canvas,
        chartData: ChartData,
        left: Float,
        top: Float,
        width: Float,
        height: Float
    ) {
        val piePaint = Paint().apply {
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        
        val centerX = left + width / 2
        val centerY = top + height / 2
        val radius = minOf(width, height) / 2 - 20f
        
        val dataset = chartData.datasets.firstOrNull() ?: return
        val total = dataset.values.sum()
        
        var startAngle = -90f
        
        val colors = listOf(
            Color(0xFFFF6B6B),
            Color(0xFF4ECDC4),
            Color(0xFFFFE66D),
            Color(0xFF95E1D3),
            Color(0xFFAA96DA),
            Color(0xFFFCADAD),
            Color(0xFF45B7D1),
            Color(0xFFF7DC6F)
        )
        
        dataset.values.forEachIndexed { index, value ->
            val sweepAngle = (value / total) * 360f
            piePaint.color = colors[index % colors.size]
            
            canvas.drawArc(
                left, top, left + width, top + height,
                startAngle, sweepAngle, true, piePaint
            )
            
            startAngle += sweepAngle
        }
    }
    
    /**
     * 保存位图到文件
     */
    private fun saveBitmapToFile(bitmap: Bitmap, fileName: String): File? {
        return try {
            val directory = File(
                context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                "charts"
            )
            if (!directory.exists()) {
                directory.mkdirs()
            }
            
            val file = File(directory, fileName)
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            file
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * 获取图表文件目录
     */
    fun getChartDirectory(): File {
        val directory = File(
            context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
            "charts"
        )
        if (!directory.exists()) {
            directory.mkdirs()
        }
        return directory
    }
    
    /**
     * 删除旧图表文件
     */
    fun cleanupOldFiles(maxAgeDays: Int = 30) {
        val directory = getChartDirectory()
        val cutoffTime = System.currentTimeMillis() - maxAgeDays * 24 * 60 * 60 * 1000L
        
        directory.listFiles()?.forEach { file ->
            if (file.lastModified() < cutoffTime) {
                file.delete()
            }
        }
    }
}
