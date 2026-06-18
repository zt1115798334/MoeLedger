package com.moeteam.moeledger.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.moeteam.moeledger.database.entity.RepaymentEntity
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal

/**
 * 还款记录 DAO
 */
@Dao
interface RepaymentDao {

    @Query("SELECT * FROM repayments WHERE loan_id = :loanId AND is_deleted = 0 ORDER BY date DESC")
    fun getByLoanIdFlow(loanId: String): Flow<List<RepaymentEntity>>

    @Query("SELECT * FROM repayments WHERE id = :id AND is_deleted = 0")
    suspend fun getById(id: String): RepaymentEntity?

    @Query("SELECT * FROM repayments WHERE is_deleted = 0 ORDER BY date DESC")
    fun getAllFlow(): Flow<List<RepaymentEntity>>

    @Query("SELECT * FROM repayments WHERE account_id = :accountId AND is_deleted = 0 ORDER BY date DESC")
    fun getByAccountIdFlow(accountId: String): Flow<List<RepaymentEntity>>

    @Query("SELECT SUM(amount) FROM repayments WHERE loan_id = :loanId AND is_deleted = 0")
    suspend fun getTotalByLoanId(loanId: String): BigDecimal?

    @Query("SELECT SUM(principal) FROM repayments WHERE loan_id = :loanId AND is_deleted = 0")
    suspend fun getTotalPrincipalByLoanId(loanId: String): BigDecimal?

    @Query("SELECT SUM(interest) FROM repayments WHERE loan_id = :loanId AND is_deleted = 0")
    suspend fun getTotalInterestByLoanId(loanId: String): BigDecimal?

    @Query("SELECT SUM(amount) FROM repayments WHERE date BETWEEN :startDate AND :endDate AND is_deleted = 0")
    suspend fun getTotalByDateRange(startDate: String, endDate: String): BigDecimal?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(repayment: RepaymentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(repayments: List<RepaymentEntity>)

    @Update
    suspend fun update(repayment: RepaymentEntity)

    @Query("UPDATE repayments SET is_deleted = 1, updated_at = :updatedAt WHERE id = :id")
    suspend fun softDelete(id: String, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM repayments WHERE is_deleted = 0")
    suspend fun getCount(): Int

    @Query("DELETE FROM repayments WHERE is_deleted = 1")
    suspend fun permanentlyDeleteSoftDeleted()

    @Query("DELETE FROM repayments")
    suspend fun clearAll()
}
