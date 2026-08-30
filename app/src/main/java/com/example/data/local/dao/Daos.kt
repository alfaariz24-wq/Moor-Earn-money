package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.ScratchCardEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.UserWalletEntity
import com.example.data.local.entity.WithdrawalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WalletDao {
    @Query("SELECT * FROM user_wallet WHERE id = 1 LIMIT 1")
    fun getWalletFlow(): Flow<UserWalletEntity?>

    @Query("SELECT * FROM user_wallet WHERE id = 1 LIMIT 1")
    suspend fun getWallet(): UserWalletEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(wallet: UserWalletEntity)

    @Query("UPDATE user_wallet SET balance = balance + :amount, totalEarned = totalEarned + :amount WHERE id = 1")
    suspend fun addBalance(amount: Double)

    @Query("UPDATE user_wallet SET balance = balance - :amount, totalWithdrawn = totalWithdrawn + :amount WHERE id = 1")
    suspend fun deductBalanceForWithdrawal(amount: Double)

    @Query("UPDATE user_wallet SET scratchTickets = scratchTickets + :tickets WHERE id = 1")
    suspend fun addTickets(tickets: Int)

    @Query("UPDATE user_wallet SET scratchTickets = scratchTickets - :tickets WHERE id = 1")
    suspend fun deductTickets(tickets: Int)

    @Query("UPDATE user_wallet SET totalCardsScratched = totalCardsScratched + 1 WHERE id = 1")
    suspend fun incrementScratchedCount()

    @Query("UPDATE user_wallet SET totalTasksCompleted = totalTasksCompleted + 1 WHERE id = 1")
    suspend fun incrementTasksCompletedCount()

    @Query("UPDATE user_wallet SET isRegistered = 1, fullName = :fullName, gmail = :gmail, phoneNumber = :phoneNumber, countryCode = :countryCode, registeredAt = :registeredAt WHERE id = 1")
    suspend fun updateRegistrationProfile(
        fullName: String,
        gmail: String,
        phoneNumber: String,
        countryCode: String,
        registeredAt: Long
    )

    @Query("UPDATE user_wallet SET isRegistered = 0 WHERE id = 1")
    suspend fun logoutUser()
}

@Dao
interface ScratchCardDao {
    @Query("SELECT * FROM scratch_cards WHERE isScratched = 0 ORDER BY id ASC")
    fun getActiveCardsFlow(): Flow<List<ScratchCardEntity>>

    @Query("SELECT * FROM scratch_cards WHERE isScratched = 1 ORDER BY scratchedAt DESC")
    fun getScratchedCardsFlow(): Flow<List<ScratchCardEntity>>

    @Query("SELECT * FROM scratch_cards WHERE id = :id LIMIT 1")
    suspend fun getCardById(id: Long): ScratchCardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: ScratchCardEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCards(cards: List<ScratchCardEntity>)

    @Update
    suspend fun updateCard(card: ScratchCardEntity)

    @Query("SELECT COUNT(*) FROM scratch_cards WHERE isScratched = 0")
    suspend fun getAvailableCardsCount(): Int
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, dollarReward DESC")
    fun getAllTasksFlow(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getTaskById(id: String): TaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("UPDATE tasks SET isCompleted = 1, completedAt = :timestamp WHERE id = :id")
    suspend fun markTaskCompleted(id: String, timestamp: Long)

    @Query("UPDATE tasks SET isCompleted = 0 WHERE cooldownHours > 0 AND ( :now - completedAt ) >= (cooldownHours * 3600000)")
    suspend fun resetCooldownTasks(now: Long)
}

@Dao
interface WithdrawalDao {
    @Query("SELECT * FROM withdrawals ORDER BY timestamp DESC")
    fun getAllWithdrawalsFlow(): Flow<List<WithdrawalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWithdrawal(withdrawal: WithdrawalEntity): Long

    @Query("UPDATE withdrawals SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: com.example.data.model.WithdrawalStatus)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC LIMIT 100")
    fun getAllTransactionsFlow(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity): Long
}
