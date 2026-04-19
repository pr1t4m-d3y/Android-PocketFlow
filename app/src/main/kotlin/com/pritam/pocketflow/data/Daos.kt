package com.pritam.pocketflow.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)

    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)

    // Reactive Balance Flow
    @Query("""
        SELECT 
        (SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE isCredit = 1) - 
        (SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE isCredit = 0)
    """)
    fun observeBalance(): Flow<BigDecimal>
}

@Dao
interface FriendDao {
    @Query("SELECT * FROM friends ORDER BY totalOwed DESC")
    fun getAllFriends(): Flow<List<FriendEntity>>

    @Query("SELECT * FROM friends WHERE id = :id")
    suspend fun getFriendById(id: String): FriendEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFriend(friend: FriendEntity)

    @Update
    suspend fun updateFriend(friend: FriendEntity)

    @Transaction
    @Query("SELECT * FROM friend_transactions WHERE friendId = :friendId ORDER BY date DESC")
    fun getFriendHistory(friendId: String): Flow<List<FriendTransactionEntity>>

    @Insert
    suspend fun insertFriendTransaction(tx: FriendTransactionEntity)
}
