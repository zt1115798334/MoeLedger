package com.moeteam.moeledger.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.moeteam.moeledger.database.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal

/**
 * 预算 DAO
 */
@Dao
interface BudgetDao {

    @Query("SELECT * FROM budgets WHERE is_deleted = 0 ORDER BY created_at DESC")
    fun getAllFlow(): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets WHERE is_active = 1 AND is_deleted = 0 ORDER BY created_at DESC")
    fun getActiveFlow(): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets WHERE id = :id AND is_deleted = 0")
    suspend fun getById(id: String): BudgetEntity?

    @Query("SELECT * FROM budgets WHERE id = :id AND is_deleted = 0")
    fun getByIdFlow(id: String): Flow<BudgetEntity?>

    @Query("SELECT * FROM budgets WHERE category_id = :categoryId AND is_deleted = 0")
    fun getByCategoryIdFlow(categoryId: String): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets WHERE period = :period AND is_active = 1 AND is_deleted = 0")
    fun getByPeriodFlow(period: String): Flow<List<BudgetEntity>>

    @Query("SELECT SUM(amount) FROM budgets WHERE is_active = 1 AND is_deleted = 0")
    fun getTotalBudgetAmount(): Flow<BigDecimal?>

    @Query("SELECT SUM(spent_amount) FROM budgets WHERE is_active = 1 AND is_deleted = 0")
    fun getTotalSpentAmount(): Flow<BigDecimal?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(budget: BudgetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(budgets: List<BudgetEntity>)

    @Update
    suspend fun update(budget: BudgetEntity)

    @Query("UPDATE budgets SET spent_amount = :spentAmount, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateSpentAmount(id: String, spentAmount: BigDecimal, updatedAt: Long)

    @Query("UPDATE budgets SET is_active = :isActive, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateActiveStatus(id: String, isActive: Boolean, updatedAt: Long)

    @Query("UPDATE budgets SET is_deleted = 1, updated_at = :updatedAt WHERE id = :id")
    suspend fun softDelete(id: String, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM budgets WHERE is_deleted = 0")
    suspend fun getCount(): Int

    @Query("DELETE FROM budgets WHERE is_deleted = 1")
    suspend fun permanentlyDeleteSoftDeleted()

    @Query("DELETE FROM budgets")
    suspend fun clearAll()
}
