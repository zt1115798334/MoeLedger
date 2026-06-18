package com.moeteam.moeledger.import.data.parser

import com.moeteam.moeledger.import.domain.model.*
import com.opencsv.CSVReaderBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.apache.poi.ss.usermodel.*
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.math.BigDecimal
import java.nio.charset.Charset
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlin.coroutines.coroutineContext

// ==========================================
// 账单解析器接口
// ==========================================

interface BillParser {
    suspend fun parse(inputStream: InputStream): ParseResult
    suspend fun parsePreview(inputStream: InputStream, maxRows: Int = 10): ParseResult
}

data class ParseResult(
    val transactions: List<ParsedTransaction>,
    val errors: List<ImportError>,
    val totalCount: Int,
    val dateRangeStart: LocalDate?,
    val dateRangeEnd: LocalDate?
)

// ==========================================
// 微信 CSV 解析器
// ==========================================

class WechatCsvParser : BillParser {
    
    private val dateFormats = listOf(
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
        DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"),
        DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm")
    )
    
    override suspend fun parse(inputStream: InputStream): ParseResult {
        return parseWithLimit(inputStream, Int.MAX_VALUE)
    }
    
    override suspend fun parsePreview(inputStream: InputStream, maxRows: Int): ParseResult {
        return parseWithLimit(inputStream, maxRows)
    }
    
    private suspend fun parseWithLimit(inputStream: InputStream, maxRows: Int): ParseResult {
        return withContext(Dispatchers.IO) {
            val transactions = mutableListOf<ParsedTransaction>()
            val errors = mutableListOf<ImportError>()
            var rowIndex = 0
            var dateRangeStart: LocalDate? = null
            var dateRangeEnd: LocalDate? = null
            
            try {
                // 微信账单CSV通常使用GBK编码
                val reader = BufferedReader(
                    InputStreamReader(inputStream, Charset.forName("GBK"))
                )
                
                // 跳过前几行描述信息
                var headerFound = false
                var headerLine = ""
                
                reader.useLines { lines ->
                    lines.forEach { line ->
                        coroutineContext.ensureActive()
                        
                        if (rowIndex >= maxRows) return@forEach
                        
                        // 跳过空行和描述行
                        if (line.isBlank() || line.startsWith("微信") || line.startsWith("交易")) {
                            if (line.contains("交易时间") && line.contains("交易类型")) {
                                headerFound = true
                                headerLine = line
                            }
                            return@forEach
                        }
                        
                        if (!headerFound) return@forEach
                        
                        try {
                            val columns = parseCsvLine(line)
                            if (columns.size < 8) {
                                errors.add(ImportError(
                                    rowIndex = rowIndex,
                                    field = null,
                                    message = "列数不足: ${columns.size}",
                                    rawData = mapOf("line" to line)
                                ))
                                return@forEach
                            }
                            
                            val transaction = parseWechatRow(columns, rowIndex)
                            if (transaction != null) {
                                // 更新日期范围
                                val date = transaction.transactionDate
                                if (dateRangeStart == null || date.isBefore(dateRangeStart)) {
                                    dateRangeStart = date
                                }
                                if (dateRangeEnd == null || date.isAfter(dateRangeEnd)) {
                                    dateRangeEnd = date
                                }
                                
                                transactions.add(transaction)
                            }
                            
                            rowIndex++
                        } catch (e: Exception) {
                            errors.add(ImportError(
                                rowIndex = rowIndex,
                                field = null,
                                message = "解析失败: ${e.message}",
                                rawData = mapOf("line" to line)
                            ))
                            rowIndex++
                        }
                    }
                }
                
                ParseResult(
                    transactions = transactions,
                    errors = errors,
                    totalCount = transactions.size + errors.size,
                    dateRangeStart = dateRangeStart,
                    dateRangeEnd = dateRangeEnd
                )
            } catch (e: Exception) {
                ParseResult(
                    transactions = emptyList(),
                    errors = listOf(ImportError(
                        rowIndex = -1,
                        field = null,
                        message = "文件解析失败: ${e.message}"
                    )),
                    totalCount = 0,
                    dateRangeStart = null,
                    dateRangeEnd = null
                )
            }
        }
    }
    
    private fun parseWechatRow(columns: Array<String>, rowIndex: Int): ParsedTransaction? {
        // 微信CSV列顺序:
        // 交易时间,交易类型,交易对方,商品,收/支,支付方式,当前状态,交易单号,商户单号,备注
        val transactionTime = columns[0].trim()
        val transactionType = columns[1].trim()
        val counterparty = columns[2].trim()
        val commodity = columns[3].trim()
        val paymentDirection = columns[4].trim() // 收入/支出/
        val paymentMethod = columns[5].trim()
        val status = columns[6].trim()
        val transactionId = columns[7].trim()
        val merchantId = if (columns.size > 8) columns[8].trim() else null
        val remark = if (columns.size > 9) columns[9].trim() else null
        
        // 跳过已退款的交易
        if (status.contains("已退款") || status.contains("已关闭")) {
            return null
        }
        
        // 解析金额
        val amountStr = columns.getOrNull(5)?.trim()?.replace("¥", "")?.replace(",", "") ?: return null
        val amount = try {
            amountStr.toBigDecimal()
        } catch (e: Exception) {
            throw IllegalArgumentException("金额格式错误: $amountStr")
        }
        
        // 解析时间
        val dateTime = parseDateTime(transactionTime)
        
        // 确定交易类型
        val type = when {
            paymentDirection.contains("收入") -> ImportTransactionType.INCOME
            paymentDirection.contains("支出") -> ImportTransactionType.EXPENSE
            transactionType.contains("转账") -> ImportTransactionType.TRANSFER
            else -> ImportTransactionType.EXPENSE
        }
        
        return ParsedTransaction(
            id = UUID.randomUUID().toString(),
            source = ImportSource.WECHAT_CSV,
            sourceId = transactionId,
            type = type,
            amount = amount,
            counterparty = counterparty,
            commodity = commodity.ifBlank { null },
            category = transactionType,
            note = remark?.ifBlank { null },
            transactionTime = dateTime,
            transactionDate = dateTime.toLocalDate(),
            paymentMethod = paymentMethod,
            transactionStatus = status,
            merchantId = merchantId,
            merchantName = counterparty,
            rawData = columns.mapIndexed { index, value -> "col_$index" to value }.toMap()
        )
    }
    
    private fun parseDateTime(dateTimeStr: String): LocalDateTime {
        for (format in dateFormats) {
            try {
                return LocalDateTime.parse(dateTimeStr, format)
            } catch (e: Exception) {
                // 继续尝试下一个格式
            }
        }
        throw IllegalArgumentException("无法解析时间: $dateTimeStr")
    }
    
    private fun parseCsvLine(line: String): Array<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        
        for (char in line) {
            when {
                char == '"' -> inQuotes = !inQuotes
                char == ',' && !inQuotes -> {
                    result.add(current.toString())
                    current.clear()
                }
                else -> current.append(char)
            }
        }
        result.add(current.toString())
        
        return result.toTypedArray()
    }
}

// ==========================================
// 微信 Excel 解析器
// ==========================================

class WechatExcelParser : BillParser {
    
    private val dateFormats = listOf(
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
        DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"),
        DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm")
    )
    
    override suspend fun parse(inputStream: InputStream): ParseResult {
        return parseWithLimit(inputStream, Int.MAX_VALUE)
    }
    
    override suspend fun parsePreview(inputStream: InputStream, maxRows: Int): ParseResult {
        return parseWithLimit(inputStream, maxRows)
    }
    
    private suspend fun parseWithLimit(inputStream: InputStream, maxRows: Int): ParseResult {
        return withContext(Dispatchers.IO) {
            val transactions = mutableListOf<ParsedTransaction>()
            val errors = mutableListOf<ImportError>()
            var dateRangeStart: LocalDate? = null
            var dateRangeEnd: LocalDate? = null
            
            try {
                val workbook = XSSFWorkbook(inputStream)
                val sheet = workbook.getSheetAt(0)
                
                // 找到表头行
                var headerRowIndex = -1
                var headerColumns = emptyMap<Int, String>()
                
                for (i in 0..minOf(10, sheet.lastRowNum)) {
                    val row = sheet.getRow(i) ?: continue
                    val firstCell = row.getCell(0)?.toString() ?: ""
                    if (firstCell.contains("交易时间") || firstCell.contains("交易时间")) {
                        headerRowIndex = i
                        headerColumns = parseHeaderRow(row)
                        break
                    }
                }
                
                if (headerRowIndex == -1) {
                    return@withContext ParseResult(
                        transactions = emptyList(),
                        errors = listOf(ImportError(
                            rowIndex = -1,
                            field = null,
                            message = "未找到表头行"
                        )),
                        totalCount = 0,
                        dateRangeStart = null,
                        dateRangeEnd = null
                    )
                }
                
                // 解析数据行
                var rowIndex = 0
                for (i in (headerRowIndex + 1)..sheet.lastRowNum) {
                    if (rowIndex >= maxRows) break
                    
                    val row = sheet.getRow(i) ?: continue
                    
                    try {
                        val transaction = parseExcelRow(row, headerColumns, rowIndex)
                        if (transaction != null) {
                            val date = transaction.transactionDate
                            if (dateRangeStart == null || date.isBefore(dateRangeStart)) {
                                dateRangeStart = date
                            }
                            if (dateRangeEnd == null || date.isAfter(dateRangeEnd)) {
                                dateRangeEnd = date
                            }
                            
                            transactions.add(transaction)
                        }
                        
                        rowIndex++
                    } catch (e: Exception) {
                        errors.add(ImportError(
                            rowIndex = rowIndex,
                            field = null,
                            message = "解析失败: ${e.message}",
                            rawData = emptyMap()
                        ))
                        rowIndex++
                    }
                }
                
                workbook.close()
                
                ParseResult(
                    transactions = transactions,
                    errors = errors,
                    totalCount = transactions.size + errors.size,
                    dateRangeStart = dateRangeStart,
                    dateRangeEnd = dateRangeEnd
                )
            } catch (e: Exception) {
                ParseResult(
                    transactions = emptyList(),
                    errors = listOf(ImportError(
                        rowIndex = -1,
                        field = null,
                        message = "Excel文件解析失败: ${e.message}"
                    )),
                    totalCount = 0,
                    dateRangeStart = null,
                    dateRangeEnd = null
                )
            }
        }
    }
    
    private fun parseHeaderRow(row: Row): Map<Int, String> {
        val headers = mutableMapOf<Int, String>()
        for (i in 0 until row.lastCellNum) {
            val cell = row.getCell(i)
            val value = getCellValue(cell).trim()
            if (value.isNotBlank()) {
                headers[i] = value
            }
        }
        return headers
    }
    
    private fun parseExcelRow(
        row: Row, 
        headerColumns: Map<Int, String>,
        rowIndex: Int
    ): ParsedTransaction? {
        val data = mutableMapOf<String, String>()
        
        for ((colIndex, header) in headerColumns) {
            val cell = row.getCell(colIndex)
            data[header] = getCellValue(cell)
        }
        
        val transactionTime = data["交易时间"] ?: return null
        val transactionType = data["交易类型"] ?: ""
        val counterparty = data["交易对方"] ?: ""
        val commodity = data["商品"] ?: ""
        val paymentDirection = data["收/支"] ?: ""
        val status = data["当前状态"] ?: ""
        val transactionId = data["交易单号"] ?: return null
        
        // 跳过已退款的交易
        if (status.contains("已退款") || status.contains("已关闭")) {
            return null
        }
        
        // 解析金额
        val amountStr = data["金额(元)"]?.replace("¥", "")?.replace(",", "") ?: return null
        val amount = try {
            amountStr.toBigDecimal()
        } catch (e: Exception) {
            throw IllegalArgumentException("金额格式错误: $amountStr")
        }
        
        // 解析时间
        val dateTime = parseDateTime(transactionTime)
        
        // 确定交易类型
        val type = when {
            paymentDirection.contains("收入") -> ImportTransactionType.INCOME
            paymentDirection.contains("支出") -> ImportTransactionType.EXPENSE
            transactionType.contains("转账") -> ImportTransactionType.TRANSFER
            else -> ImportTransactionType.EXPENSE
        }
        
        return ParsedTransaction(
            id = UUID.randomUUID().toString(),
            source = ImportSource.WECHAT_EXCEL,
            sourceId = transactionId,
            type = type,
            amount = amount,
            counterparty = counterparty,
            commodity = commodity.ifBlank { null },
            category = transactionType,
            note = data["备注"]?.ifBlank { null },
            transactionTime = dateTime,
            transactionDate = dateTime.toLocalDate(),
            paymentMethod = data["支付方式"],
            transactionStatus = status,
            merchantId = data["商户单号"],
            merchantName = counterparty,
            rawData = data
        )
    }
    
    private fun getCellValue(cell: Cell?): String {
        if (cell == null) return ""
        
        return when (cell.cellType) {
            CellType.STRING -> cell.stringCellValue
            CellType.NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    cell.localDateTimeCellValue.toString()
                } else {
                    cell.numericCellValue.toString()
                }
            }
            CellType.BOOLEAN -> cell.booleanCellValue.toString()
            CellType.FORMULA -> try {
                cell.stringCellValue
            } catch (e: Exception) {
                try {
                    cell.numericCellValue.toString()
                } catch (e2: Exception) {
                    ""
                }
            }
            else -> ""
        }
    }
    
    private fun parseDateTime(dateTimeStr: String): LocalDateTime {
        for (format in dateFormats) {
            try {
                return LocalDateTime.parse(dateTimeStr, format)
            } catch (e: Exception) {
                // 继续尝试下一个格式
            }
        }
        throw IllegalArgumentException("无法解析时间: $dateTimeStr")
    }
}

// ==========================================
// 支付宝 CSV 解析器
// ==========================================

class AlipayCsvParser : BillParser {
    
    private val dateFormats = listOf(
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
        DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
    )
    
    override suspend fun parse(inputStream: InputStream): ParseResult {
        return parseWithLimit(inputStream, Int.MAX_VALUE)
    }
    
    override suspend fun parsePreview(inputStream: InputStream, maxRows: Int): ParseResult {
        return parseWithLimit(inputStream, maxRows)
    }
    
    private suspend fun parseWithLimit(inputStream: InputStream, maxRows: Int): ParseResult {
        return withContext(Dispatchers.IO) {
            val transactions = mutableListOf<ParsedTransaction>()
            val errors = mutableListOf<ImportError>()
            var rowIndex = 0
            var dateRangeStart: LocalDate? = null
            var dateRangeEnd: LocalDate? = null
            
            try {
                // 支付宝账单CSV通常使用UTF-8编码
                val reader = BufferedReader(
                    InputStreamReader(inputStream, Charsets.UTF_8)
                )
                
                var headerFound = false
                var headerColumns = emptyMap<Int, String>()
                
                reader.useLines { lines ->
                    lines.forEach { line ->
                        coroutineContext.ensureActive()
                        
                        if (rowIndex >= maxRows) return@forEach
                        
                        // 跳过前几行描述信息
                        if (line.isBlank() || line.startsWith("支付宝") || line.startsWith("---")) {
                            return@forEach
                        }
                        
                        // 检测表头
                        if (line.contains("交易时间") && line.contains("交易对方")) {
                            headerFound = true
                            headerColumns = parseHeaderLine(line)
                            return@forEach
                        }
                        
                        if (!headerFound) return@forEach
                        
                        try {
                            val columns = parseCsvLine(line)
                            if (columns.size < 6) {
                                errors.add(ImportError(
                                    rowIndex = rowIndex,
                                    field = null,
                                    message = "列数不足: ${columns.size}",
                                    rawData = mapOf("line" to line)
                                ))
                                return@forEach
                            }
                            
                            val transaction = parseAlipayRow(columns, headerColumns, rowIndex)
                            if (transaction != null) {
                                val date = transaction.transactionDate
                                if (dateRangeStart == null || date.isBefore(dateRangeStart)) {
                                    dateRangeStart = date
                                }
                                if (dateRangeEnd == null || date.isAfter(dateRangeEnd)) {
                                    dateRangeEnd = date
                                }
                                
                                transactions.add(transaction)
                            }
                            
                            rowIndex++
                        } catch (e: Exception) {
                            errors.add(ImportError(
                                rowIndex = rowIndex,
                                field = null,
                                message = "解析失败: ${e.message}",
                                rawData = mapOf("line" to line)
                            ))
                            rowIndex++
                        }
                    }
                }
                
                ParseResult(
                    transactions = transactions,
                    errors = errors,
                    totalCount = transactions.size + errors.size,
                    dateRangeStart = dateRangeStart,
                    dateRangeEnd = dateRangeEnd
                )
            } catch (e: Exception) {
                ParseResult(
                    transactions = emptyList(),
                    errors = listOf(ImportError(
                        rowIndex = -1,
                        field = null,
                        message = "文件解析失败: ${e.message}"
                    )),
                    totalCount = 0,
                    dateRangeStart = null,
                    dateRangeEnd = null
                )
            }
        }
    }
    
    private fun parseHeaderLine(line: String): Map<Int, String> {
        val headers = mutableMapOf<Int, String>()
        val columns = parseCsvLine(line)
        columns.forEachIndexed { index, value ->
            val trimmed = value.trim()
            if (trimmed.isNotBlank()) {
                headers[index] = trimmed
            }
        }
        return headers
    }
    
    private fun parseAlipayRow(
        columns: Array<String>,
        headerColumns: Map<Int, String>,
        rowIndex: Int
    ): ParsedTransaction? {
        val data = mutableMapOf<String, String>()
        
        for ((colIndex, header) in headerColumns) {
            if (colIndex < columns.size) {
                data[header] = columns[colIndex].trim()
            }
        }
        
        val transactionTime = data["交易时间"] ?: return null
        val transactionType = data["交易分类"] ?: data["类型"] ?: ""
        val counterparty = data["交易对方"] ?: ""
        const commodity = data["商品说明"] ?: data["商品名称"] ?: data["商品"] ?: ""
        const amountStr = data["金额"]?.replace("¥", "")?.replace(",", "")?.replace("元", "") ?: return null
        const status = data["交易状态"] ?: ""
        const transactionId = data["交易订单号"] ?: data["交易号"] ?: return null
        
        // 跳过已关闭的交易
        if (status.contains("已关闭") || status.contains("已退款")) {
            return null
        }
        
        // 解析金额
        val amount = try {
            amountStr.toBigDecimal()
        } catch (e: Exception) {
            throw IllegalArgumentException("金额格式错误: $amountStr")
        }
        
        // 解析时间
        val dateTime = parseDateTime(transactionTime)
        
        // 确定交易类型
        val type = when {
            transactionType.contains("收入") || transactionType.contains("退款") -> ImportTransactionType.INCOME
            transactionType.contains("支出") -> ImportTransactionType.EXPENSE
            transactionType.contains("转账") -> ImportTransactionType.TRANSFER
            status.contains("退款") -> ImportTransactionType.REFUND
            else -> ImportTransactionType.EXPENSE
        }
        
        return ParsedTransaction(
            id = UUID.randomUUID().toString(),
            source = ImportSource.ALIPAY_CSV,
            sourceId = transactionId,
            type = type,
            amount = amount,
            counterparty = counterparty,
            commodity = commodity.ifBlank { null },
            category = transactionType,
            note = data["备注"]?.ifBlank { null },
            transactionTime = dateTime,
            transactionDate = dateTime.toLocalDate(),
            paymentMethod = data["收/付款方式"],
            transactionStatus = status,
            merchantId = data["商家订单号"],
            merchantName = counterparty,
            rawData = data
        )
    }
    
    private fun parseDateTime(dateTimeStr: String): LocalDateTime {
        for (format in dateFormats) {
            try {
                return LocalDateTime.parse(dateTimeStr, format)
            } catch (e: Exception) {
                // 继续尝试下一个格式
            }
        }
        throw IllegalArgumentException("无法解析时间: $dateTimeStr")
    }
    
    private fun parseCsvLine(line: String): Array<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        
        for (char in line) {
            when {
                char == '"' -> inQuotes = !inQuotes
                char == ',' && !inQuotes -> {
                    result.add(current.toString())
                    current.clear()
                }
                else -> current.append(char)
            }
        }
        result.add(current.toString())
        
        return result.toTypedArray()
    }
}

// ==========================================
// 支付宝 Excel 解析器
// ==========================================

class AlipayExcelParser : BillParser {
    
    private val dateFormats = listOf(
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
        DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
    )
    
    override suspend fun parse(inputStream: InputStream): ParseResult {
        return parseWithLimit(inputStream, Int.MAX_VALUE)
    }
    
    override suspend fun parsePreview(inputStream: InputStream, maxRows: Int): ParseResult {
        return parseWithLimit(inputStream, maxRows)
    }
    
    private suspend fun parseWithLimit(inputStream: InputStream, maxRows: Int): ParseResult {
        return withContext(Dispatchers.IO) {
            val transactions = mutableListOf<ParsedTransaction>()
            val errors = mutableListOf<ImportError>()
            var dateRangeStart: LocalDate? = null
            var dateRangeEnd: LocalDate? = null
            
            try {
                val workbook = XSSFWorkbook(inputStream)
                val sheet = workbook.getSheetAt(0)
                
                // 找到表头行
                var headerRowIndex = -1
                var headerColumns = emptyMap<Int, String>()
                
                for (i in 0..minOf(10, sheet.lastRowNum)) {
                    val row = sheet.getRow(i) ?: continue
                    val firstCell = row.getCell(0)?.toString() ?: ""
                    if (firstCell.contains("交易时间") || firstCell.contains("交易号")) {
                        headerRowIndex = i
                        headerColumns = parseHeaderRow(row)
                        break
                    }
                }
                
                if (headerRowIndex == -1) {
                    return@withContext ParseResult(
                        transactions = emptyList(),
                        errors = listOf(ImportError(
                            rowIndex = -1,
                            field = null,
                            message = "未找到表头行"
                        )),
                        totalCount = 0,
                        dateRangeStart = null,
                        dateRangeEnd = null
                    )
                }
                
                // 解析数据行
                var rowIndex = 0
                for (i in (headerRowIndex + 1)..sheet.lastRowNum) {
                    if (rowIndex >= maxRows) break
                    
                    val row = sheet.getRow(i) ?: continue
                    
                    try {
                        val transaction = parseExcelRow(row, headerColumns, rowIndex)
                        if (transaction != null) {
                            val date = transaction.transactionDate
                            if (dateRangeStart == null || date.isBefore(dateRangeStart)) {
                                dateRangeStart = date
                            }
                            if (dateRangeEnd == null || date.isAfter(dateRangeEnd)) {
                                dateRangeEnd = date
                            }
                            
                            transactions.add(transaction)
                        }
                        
                        rowIndex++
                    } catch (e: Exception) {
                        errors.add(ImportError(
                            rowIndex = rowIndex,
                            field = null,
                            message = "解析失败: ${e.message}",
                            rawData = emptyMap()
                        ))
                        rowIndex++
                    }
                }
                
                workbook.close()
                
                ParseResult(
                    transactions = transactions,
                    errors = errors,
                    totalCount = transactions.size + errors.size,
                    dateRangeStart = dateRangeStart,
                    dateRangeEnd = dateRangeEnd
                )
            } catch (e: Exception) {
                ParseResult(
                    transactions = emptyList(),
                    errors = listOf(ImportError(
                        rowIndex = -1,
                        field = null,
                        message = "Excel文件解析失败: ${e.message}"
                    )),
                    totalCount = 0,
                    dateRangeStart = null,
                    dateRangeEnd = null
                )
            }
        }
    }
    
    private fun parseHeaderRow(row: Row): Map<Int, String> {
        val headers = mutableMapOf<Int, String>()
        for (i in 0 until row.lastCellNum) {
            val cell = row.getCell(i)
            val value = getCellValue(cell).trim()
            if (value.isNotBlank()) {
                headers[i] = value
            }
        }
        return headers
    }
    
    private fun parseExcelRow(
        row: Row,
        headerColumns: Map<Int, String>,
        rowIndex: Int
    ): ParsedTransaction? {
        val data = mutableMapOf<String, String>()
        
        for ((colIndex, header) in headerColumns) {
            val cell = row.getCell(colIndex)
            data[header] = getCellValue(cell)
        }
        
        val transactionTime = data["交易时间"] ?: return null
        val transactionType = data["交易分类"] ?: data["类型"] ?: ""
        val counterparty = data["交易对方"] ?: ""
        val commodity = data["商品说明"] ?: data["商品名称"] ?: ""
        val amountStr = data["金额"]?.replace("¥", "")?.replace(",", "")?.replace("元", "") ?: return null
        val status = data["交易状态"] ?: ""
        val transactionId = data["交易订单号"] ?: data["交易号"] ?: return null
        
        // 跳过已关闭的交易
        if (status.contains("已关闭") || status.contains("已退款")) {
            return null
        }
        
        // 解析金额
        val amount = try {
            amountStr.toBigDecimal()
        } catch (e: Exception) {
            throw IllegalArgumentException("金额格式错误: $amountStr")
        }
        
        // 解析时间
        val dateTime = parseDateTime(transactionTime)
        
        // 确定交易类型
        val type = when {
            transactionType.contains("收入") || transactionType.contains("退款") -> ImportTransactionType.INCOME
            transactionType.contains("支出") -> ImportTransactionType.EXPENSE
            transactionType.contains("转账") -> ImportTransactionType.TRANSFER
            status.contains("退款") -> ImportTransactionType.REFUND
            else -> ImportTransactionType.EXPENSE
        }
        
        return ParsedTransaction(
            id = UUID.randomUUID().toString(),
            source = ImportSource.ALIPAY_EXCEL,
            sourceId = transactionId,
            type = type,
            amount = amount,
            counterparty = counterparty,
            commodity = commodity.ifBlank { null },
            category = transactionType,
            note = data["备注"]?.ifBlank { null },
            transactionTime = dateTime,
            transactionDate = dateTime.toLocalDate(),
            paymentMethod = data["收/付款方式"],
            transactionStatus = status,
            merchantId = data["商家订单号"],
            merchantName = counterparty,
            rawData = data
        )
    }
    
    private fun getCellValue(cell: Cell?): String {
        if (cell == null) return ""
        
        return when (cell.cellType) {
            CellType.STRING -> cell.stringCellValue
            CellType.NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    cell.localDateTimeCellValue.toString()
                } else {
                    cell.numericCellValue.toString()
                }
            }
            CellType.BOOLEAN -> cell.booleanCellValue.toString()
            CellType.FORMULA -> try {
                cell.stringCellValue
            } catch (e: Exception) {
                try {
                    cell.numericCellValue.toString()
                } catch (e2: Exception) {
                    ""
                }
            }
            else -> ""
        }
    }
    
    private fun parseDateTime(dateTimeStr: String): LocalDateTime {
        for (format in dateFormats) {
            try {
                return LocalDateTime.parse(dateTimeStr, format)
            } catch (e: Exception) {
                // 继续尝试下一个格式
            }
        }
        throw IllegalArgumentException("无法解析时间: $dateTimeStr")
    }
}

// ==========================================
// 解析器工厂
// ==========================================

object BillParserFactory {
    
    fun createParser(source: ImportSource): BillParser {
        return when (source) {
            ImportSource.WECHAT_CSV -> WechatCsvParser()
            ImportSource.WECHAT_EXCEL -> WechatExcelParser()
            ImportSource.ALIPAY_CSV -> AlipayCsvParser()
            ImportSource.ALIPAY_EXCEL -> AlipayExcelParser()
        }
    }
    
    fun detectSource(fileName: String): ImportSource? {
        val lowerName = fileName.lowercase()
        return when {
            lowerName.contains("wechat") || lowerName.contains("微信") -> {
                if (lowerName.endsWith(".csv")) ImportSource.WECHAT_CSV
                else if (lowerName.endsWith(".xlsx") || lowerName.endsWith(".xls")) ImportSource.WECHAT_EXCEL
                else null
            }
            lowerName.contains("alipay") || lowerName.contains("支付宝") -> {
                if (lowerName.endsWith(".csv")) ImportSource.ALIPAY_CSV
                else if (lowerName.endsWith(".xlsx") || lowerName.endsWith(".xls")) ImportSource.ALIPAY_EXCEL
                else null
            }
            else -> null
        }
    }
}
