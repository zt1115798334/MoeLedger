package com.moeteam.moeledger.home.data.local

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

// ==========================================
// Entity
// ==========================================

@Entity(
    tableName = "dashboard_cache",
    indices = [
        Index(value = ["date"], unique = true)
    ]
)
data class DashboardCacheEntity(
    @PrimaryKey
    val id: String = "dashboard_cache",
    
    @ColumnInfo(name = "date")
    val date: LocalDate,
    
    @ColumnInfo(name = "today_income")
    val todayIncome: BigDecimal,
    
    @ColumnInfo(name = "today_expense")
    val todayExpense: BigDecimal,
    
    @ColumnInfo(name = "month_income")
    val monthIncome: BigDecimal,
    
    @ColumnInfo(name = "month_expense")
    val monthExpense: BigDecimal,
    
    @ColumnInfo(name = "total_assets")
    val totalAssets: BigDecimal,
    
    @ColumnInfo(name = "total_receivables")
    val totalReceivables: BigDecimal,
    
    @ColumnInfo(name = "total_payables")
    val totalPayables: BigDecimal,
    
    @ColumnInfo(name = "budget_used")
    val budgetUsed: BigDecimal,
    
    @ColumnInfo(name = "budget_total")
    val budgetTotal: BigDecimal,
    
    @ColumnInfo(name = "user_name")
    val userName: String,
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Instant = Instant.now()
)

// ==========================================
// DAO
// ==========================================

@Dao
interface DashboardCacheDao {
    
    @Query("SELECT * FROM dashboard_cache WHERE date = :date LIMIT 1")
    fun getCacheByDate(date: LocalDate): Flow<DashboardCacheEntity?>
    
    @Query("SELECT * FROM dashboard_cache WHERE id = 'dashboard_cache' LIMIT 1")
    fun getLatestCache(): Flow<DashboardCacheEntity?>
    
    @androidx.room.Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun insertCache(cache: DashboardCacheEntity)
    
    @Query("DELETE FROM dashboard_cache WHERE date < :date")
    suspend fun deleteOldCache(date: LocalDate)
    
    @Query("DELETE FROM dashboard_cache")
    suspend fun clearAll()
}
