package com.moeteam.moeledger.database.converter

import androidx.room.TypeConverter
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Room TypeConverters
 * 处理 BigDecimal, LocalDate, Instant 等类型的数据库存储
 */
class Converters {

    // ==========================================
    // Instant (用于 created_at, updated_at)
    // ==========================================
    @TypeConverter
    fun fromInstant(instant: Instant?): Long? {
        return instant?.toEpochMilli()
    }

    @TypeConverter
    fun toInstant(epochMilli: Long?): Instant? {
        return epochMilli?.let { Instant.ofEpochMilli(it) }
    }

    // ==========================================
    // LocalDate (用于 date, start_date, end_date 等)
    // ==========================================
    @TypeConverter
    fun fromLocalDate(date: LocalDate?): String? {
        return date?.toString()
    }

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? {
        return value?.let { LocalDate.parse(it) }
    }

    // ==========================================
    // BigDecimal (用于 amount, balance 等金额字段)
    // ==========================================
    @TypeConverter
    fun fromBigDecimal(value: BigDecimal?): String? {
        return value?.toPlainString()
    }

    @TypeConverter
    fun toBigDecimal(value: String?): BigDecimal? {
        return value?.toBigDecimalOrNull()
    }

    // ==========================================
    // List<String> (用于 JSON 数组字段)
    // ==========================================
    @TypeConverter
    fun fromStringList(list: List<String>?): String? {
        return list?.joinToString(",")
    }

    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        return value?.split(",")?.filter { it.isNotBlank() }
    }

    // ==========================================
    // Map<String, String> (用于 JSON 对象字段)
    // ==========================================
    @TypeConverter
    fun fromStringMap(map: Map<String, String>?): String? {
        return map?.entries?.joinToString(",") { "${it.key}=${it.value}" }
    }

    @TypeConverter
    fun toStringMap(value: String?): Map<String, String>? {
        return value?.split(",")?.associate {
            val parts = it.split("=", limit = 2)
            parts[0] to (parts.getOrElse(1) { "" })
        }
    }
}
