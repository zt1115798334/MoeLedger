package com.moeteam.moeledger.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.moeteam.moeledger.database.entity.LoanEntity
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal

/**
 * 借贷记录 DAO
 */
@Dao
interface LoanDao {

    @Query("SELECT * FROM loans WHERE is_deleted = 0 ORDER BY created_at DESC")
    fun getAllFlow(): Flow<List<LoanEntity>>

    @Query("SELECT * FROM loans WHERE type = :type AND is_deleted = 0 ORDER BY created_at DESC")
    fun getByTypeFlow(type: String): Flow<List<LoanEntity>>

    @Query("SELECT * FROM loans WHERE id = :id AND is_deleted = 0")
    suspend fun getById(id: String): LoanEntity?

    @Query("SELECT * FROM loans WHERE id = :id AND is_deleted = 0")
    fun getByIdFlow(id: String): Flow<LoanEntity?>

    @Query("SELECT * FROM loans WHERE is_settled = 0 AND is_deleted = 0 ORDER BY due_date ASC")
    fun getUnsettledFlow(): Flow<List<LoanEntity>>

    @Query("SELECT * FROM loans WHERE is_settled = 0 AND is_deleted = 0 AND due_date IS NOT NULL AND due_date <= :date ORDER BY due_date ASC")
    fun getOverdueFlow(date: String): Flow<List<LoanEntity>>

    @Query("SELECT * FROM loans WHERE counterparty LIKE '%' || :counterparty || '%' AND is_deleted = 0")
    fun getByCounterpartyFlow(counterparty: String): Flow<List<LoanEntity>>

    @Query("SELECT SUM(remaining_amount) FROM loans WHERE type = :type AND is_settled = 0 AND is_deleted = 0")
    fun getUnsettledTotal(type: String): Flow<BigDecimal?>

    @Query("SELECT SUM(amount) FROM loans WHERE type = :type AND is_deleted = 0")
    fun getTotalByType(type: String): Flow<BigDecimal?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(loan: LoanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(loans: List<LoanEntity>)

    @Update
    suspend fun update(loan: LoanEntity)

    @Query("UPDATE loans SET settled_amount = :settledAmount, remaining_amount = :remainingAmount, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateSettledAmount(id: String, settledAmount: BigDecimal, remainingAmount: BigDecimal, updatedAt: Long)

    @Query("UPDATE loans SET is_settled = 1, settled_date = :settledDate, updated_at = :updatedAt WHERE id = :id")
    suspend fun markSettled(id: String, settledDate: String, updatedAt: Long)

    @Query("UPDATE loans SET is_deleted = 1, updated_at = :updatedAt WHERE id = :id")
    suspend fun softDelete(id: String, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM loans WHERE is_deleted = 0")
    suspend fun getCount(): Int

    @Query("DELETE FROM loans WHERE is_deleted = 1")
    suspend fun permanentlyDeleteSoftDeleted()

    @Query("DELETE FROM loans")
    suspend fun clearAll()
}
