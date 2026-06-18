package com.moeteam.moeledger.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.moeteam.moeledger.database.entity.TransactionTagEntity
import kotlinx.coroutines.flow.Flow

/**
 * 交易-标签关联 DAO
 */
@Dao
interface TransactionTagDao {

    @Query("SELECT * FROM transaction_tags WHERE transaction_id = :transactionId")
    fun getByTransactionIdFlow(transactionId: String): Flow<List<TransactionTagEntity>>

    @Query("SELECT * FROM transaction_tags WHERE tag_id = :tagId")
    fun getByTagIdFlow(tagId: String): Flow<List<TransactionTagEntity>>

    @Query("SELECT * FROM transaction_tags WHERE transaction_id = :transactionId")
    suspend fun getByTransactionId(transactionId: String): List<TransactionTagEntity>

    @Query("SELECT tag_id FROM transaction_tags WHERE transaction_id = :transactionId")
    suspend fun getTagIdsByTransactionId(transactionId: String): List<String>

    @Query("SELECT transaction_id FROM transaction_tags WHERE tag_id = :tagId")
    suspend fun getTransactionIdsByTagId(tagId: String): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(relation: TransactionTagEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(relations: List<TransactionTagEntity>)

    @Query("DELETE FROM transaction_tags WHERE transaction_id = :transactionId")
    suspend fun deleteByTransactionId(transactionId: String)

    @Query("DELETE FROM transaction_tags WHERE tag_id = :tagId")
    suspend fun deleteByTagId(tagId: String)

    @Query("DELETE FROM transaction_tags WHERE transaction_id = :transactionId AND tag_id = :tagId")
    suspend fun delete(transactionId: String, tagId: String)

    @Query("DELETE FROM transaction_tags")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM transaction_tags WHERE tag_id = :tagId")
    suspend fun getUsageCount(tagId: String): Int
}
