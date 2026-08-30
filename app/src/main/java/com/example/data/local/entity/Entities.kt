package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.ScratchCardTier
import com.example.data.model.TaskCategory
import com.example.data.model.TransactionType
import com.example.data.model.WithdrawalMethod
import com.example.data.model.WithdrawalStatus

@Entity(tableName = "user_wallet")
data class UserWalletEntity(
    @PrimaryKey val id: Int = 1,
    val balance: Double = 0.0,
    val totalEarned: Double = 0.0,
    val totalWithdrawn: Double = 0.0,
    val scratchTickets: Int = 0,
    val streakDays: Int = 1,
    val lastStreakClaimTimestamp: Long = 0L,
    val totalCardsScratched: Int = 0,
    val totalTasksCompleted: Int = 0,
    val referralCode: String = "MOOREARN888",
    val isRegistered: Boolean = false,
    val fullName: String = "",
    val gmail: String = "",
    val phoneNumber: String = "",
    val countryCode: String = "+1",
    val registeredAt: Long = 0L
)

@Entity(tableName = "scratch_cards")
data class ScratchCardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tier: ScratchCardTier,
    val rewardAmount: Double,
    val isScratched: Boolean = false,
    val scratchedAt: Long = 0L,
    val matchSymbol: String = "💰",
    val multiplier: Double = 1.0,
    val isJackpot: Boolean = false,
    val scratchProgress: Float = 0f
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: TaskCategory,
    val description: String,
    val dollarReward: Double,
    val ticketReward: Int,
    val isCompleted: Boolean = false,
    val completedAt: Long = 0L,
    val cooldownHours: Int = 24,
    val iconName: String = "star"
)

@Entity(tableName = "withdrawals")
data class WithdrawalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val method: WithdrawalMethod,
    val destinationAccount: String,
    val accountName: String,
    val status: WithdrawalStatus = WithdrawalStatus.PROCESSING,
    val timestamp: Long = System.currentTimeMillis(),
    val txHash: String = "",
    val fee: Double = 0.0,
    val note: String = ""
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val type: TransactionType,
    val amount: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val isCredit: Boolean = true,
    val details: String = ""
)
