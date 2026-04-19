package com.pritam.pocketflow.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.util.Date
import java.util.UUID

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val initialBalance: BigDecimal = BigDecimal.ZERO
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val category: String,
    val amount: BigDecimal,
    val date: Date = Date(),
    val isCredit: Boolean,
    val note: String = "",
    val notificationID: String? = null
)

@Entity(tableName = "friends")
data class FriendEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val totalOwed: BigDecimal = BigDecimal.ZERO,
    val phoneNumber: String? = null,
    val colorHex: String // Store color as Hex string for Compose
)

@Entity(tableName = "friend_transactions")
data class FriendTransactionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val friendId: String,
    val date: Date = Date(),
    val amount: BigDecimal,
    val isDebt: Boolean, // true for debt, false for payment
    val note: String = ""
)
