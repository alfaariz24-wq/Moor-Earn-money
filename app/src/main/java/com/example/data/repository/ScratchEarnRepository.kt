package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.entity.ScratchCardEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.UserWalletEntity
import com.example.data.local.entity.WithdrawalEntity
import com.example.data.model.ScratchCardTier
import com.example.data.model.TransactionType
import com.example.data.model.WithdrawalMethod
import com.example.data.model.WithdrawalStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.random.Random

class ScratchEarnRepository(private val database: AppDatabase) {

    val walletFlow: Flow<UserWalletEntity?> = database.walletDao().getWalletFlow()
    val activeCardsFlow: Flow<List<ScratchCardEntity>> = database.scratchCardDao().getActiveCardsFlow()
    val scratchedCardsFlow: Flow<List<ScratchCardEntity>> = database.scratchCardDao().getScratchedCardsFlow()
    val tasksFlow: Flow<List<TaskEntity>> = database.taskDao().getAllTasksFlow()
    val withdrawalsFlow: Flow<List<WithdrawalEntity>> = database.withdrawalDao().getAllWithdrawalsFlow()
    val transactionsFlow: Flow<List<TransactionEntity>> = database.transactionDao().getAllTransactionsFlow()

    suspend fun initializeIfEmpty() = withContext(Dispatchers.IO) {
        val wallet = database.walletDao().getWallet()
        if (wallet == null) {
            AppDatabase.populateInitialData(database)
        } else {
            // Reset any tasks whose cooldown expired
            database.taskDao().resetCooldownTasks(System.currentTimeMillis())
        }
    }

    suspend fun claimScratchReward(cardId: Long): ScratchCardEntity? = withContext(Dispatchers.IO) {
        val card = database.scratchCardDao().getCardById(cardId) ?: return@withContext null
        if (card.isScratched) return@withContext card

        val totalWin = card.rewardAmount * card.multiplier
        val updatedCard = card.copy(
            isScratched = true,
            scratchedAt = System.currentTimeMillis(),
            scratchProgress = 1.0f
        )
        database.scratchCardDao().updateCard(updatedCard)
        database.walletDao().addBalance(totalWin)
        database.walletDao().incrementScratchedCount()

        database.transactionDao().insertTransaction(
            TransactionEntity(
                title = "${card.tier.title} Win",
                type = TransactionType.SCRATCH_WIN,
                amount = totalWin,
                isCredit = true,
                details = "Scratched & Won with ${card.matchSymbol} (Multiplier: ${card.multiplier}x)"
            )
        )

        updatedCard
    }

    suspend fun buyScratchCard(tier: ScratchCardTier): Result<ScratchCardEntity> = withContext(Dispatchers.IO) {
        val wallet = database.walletDao().getWallet() ?: return@withContext Result.failure(Exception("Wallet not found"))
        if (wallet.scratchTickets < tier.ticketCost) {
            return@withContext Result.failure(Exception("Not enough tickets (Need ${tier.ticketCost}, have ${wallet.scratchTickets})"))
        }

        if (tier.ticketCost > 0) {
            database.walletDao().deductTickets(tier.ticketCost)
            database.transactionDao().insertTransaction(
                TransactionEntity(
                    title = "Unlocked ${tier.title}",
                    type = TransactionType.CARD_PURCHASE,
                    amount = 0.0,
                    isCredit = false,
                    details = "Used ${tier.ticketCost} Scratch Tickets"
                )
            )
        }

        // Generate dynamic reward within tier range with probability curves
        val baseRandom = Random.nextDouble(tier.minReward, tier.maxReward)
        val roundedReward = (Math.round(baseRandom * 100.0) / 100.0)
        val symbols = listOf("💎", "💰", "👑", "⭐", "🎁", "🔥", "7️⃣")
        val chosenSymbol = symbols.random()
        val isJackpot = roundedReward >= (tier.maxReward * 0.8)
        val multiplier = if (isJackpot) 2.0 else 1.0

        val newCard = ScratchCardEntity(
            tier = tier,
            rewardAmount = roundedReward,
            matchSymbol = chosenSymbol,
            multiplier = multiplier,
            isJackpot = isJackpot
        )
        val id = database.scratchCardDao().insertCard(newCard)
        Result.success(newCard.copy(id = id))
    }

    suspend fun completeTask(taskId: String): Result<TaskEntity> = withContext(Dispatchers.IO) {
        val task = database.taskDao().getTaskById(taskId) ?: return@withContext Result.failure(Exception("Task not found"))
        if (task.isCompleted) {
            return@withContext Result.failure(Exception("Task already completed! Check back after cooldown."))
        }

        val now = System.currentTimeMillis()
        database.taskDao().markTaskCompleted(taskId, now)
        database.walletDao().addBalance(task.dollarReward)
        database.walletDao().addTickets(task.ticketReward)
        database.walletDao().incrementTasksCompletedCount()

        database.transactionDao().insertTransaction(
            TransactionEntity(
                title = "Task: ${task.title}",
                type = TransactionType.TASK_REWARD,
                amount = task.dollarReward,
                isCredit = true,
                details = "Earned $${String.format("%.2f", task.dollarReward)} + ${task.ticketReward} Tickets"
            )
        )

        // Automatically give a bonus scratch card if tickets exceed 1
        if (task.ticketReward >= 2) {
            buyScratchCard(ScratchCardTier.QUICK_BLITZ)
        }

        Result.success(task.copy(isCompleted = true, completedAt = now))
    }

    suspend fun claimDailyStreak(): Result<Double> = withContext(Dispatchers.IO) {
        val wallet = database.walletDao().getWallet() ?: return@withContext Result.failure(Exception("Wallet not found"))
        val now = System.currentTimeMillis()
        val oneDayMillis = 24 * 60 * 60 * 1000L

        if (now - wallet.lastStreakClaimTimestamp < oneDayMillis && wallet.lastStreakClaimTimestamp > 0) {
            val remainingHours = ((oneDayMillis - (now - wallet.lastStreakClaimTimestamp)) / (1000 * 60 * 60)).coerceAtLeast(1)
            return@withContext Result.failure(Exception("Daily streak already claimed today! Next claim in $remainingHours hours."))
        }

        val newStreak = if (now - wallet.lastStreakClaimTimestamp > (2 * oneDayMillis)) 1 else (wallet.streakDays % 7) + 1
        val rewardAmount = when (newStreak) {
            1 -> 0.35
            2 -> 0.50
            3 -> 0.75
            4 -> 1.00
            5 -> 1.50
            6 -> 2.00
            7 -> 3.50
            else -> 0.50
        }
        val ticketBonus = if (newStreak == 7) 5 else 2

        database.walletDao().insertOrUpdate(
            wallet.copy(
                streakDays = newStreak,
                lastStreakClaimTimestamp = now,
                balance = wallet.balance + rewardAmount,
                totalEarned = wallet.totalEarned + rewardAmount,
                scratchTickets = wallet.scratchTickets + ticketBonus
            )
        )

        database.transactionDao().insertTransaction(
            TransactionEntity(
                title = "Day $newStreak Streak Reward",
                type = TransactionType.STREAK_BONUS,
                amount = rewardAmount,
                isCredit = true,
                details = "Streak Day $newStreak bonus: +$${String.format("%.2f", rewardAmount)} and +$ticketBonus Tickets"
            )
        )

        // Give a free scratch card for claiming streak!
        buyScratchCard(if (newStreak >= 5) ScratchCardTier.GOLD_RUSH else ScratchCardTier.DAILY_LUCKY)

        Result.success(rewardAmount)
    }

    suspend fun spinWheelReward(rewardIndex: Int, rewardText: String, dollarVal: Double, ticketVal: Int): Result<String> = withContext(Dispatchers.IO) {
        if (dollarVal > 0) {
            database.walletDao().addBalance(dollarVal)
        }
        if (ticketVal > 0) {
            database.walletDao().addTickets(ticketVal)
        }

        database.transactionDao().insertTransaction(
            TransactionEntity(
                title = "Lucky Wheel Spin",
                type = TransactionType.SPIN_WIN,
                amount = dollarVal,
                isCredit = true,
                details = "Won $rewardText from the Daily Wheel of Fortune"
            )
        )

        Result.success(rewardText)
    }

    suspend fun submitWithdrawal(
        method: WithdrawalMethod,
        amount: Double,
        destinationAccount: String,
        accountName: String
    ): Result<WithdrawalEntity> = withContext(Dispatchers.IO) {
        val wallet = database.walletDao().getWallet() ?: return@withContext Result.failure(Exception("Wallet not found"))

        if (amount < method.minLimit) {
            return@withContext Result.failure(
                Exception("Minimum withdrawal limit for ${method.displayName} is $${String.format("%.2f", method.minLimit)}")
            )
        }

        if (wallet.balance < amount) {
            return@withContext Result.failure(
                Exception("Insufficient balance! You have $${String.format("%.2f", wallet.balance)}, requested $${String.format("%.2f", amount)}")
            )
        }

        if (destinationAccount.isBlank() || accountName.isBlank()) {
            return@withContext Result.failure(Exception("Please provide all required account details."))
        }

        // Deduct from balance
        database.walletDao().deductBalanceForWithdrawal(amount)

        // Generate unique TX Hash
        val prefix = when (method) {
            WithdrawalMethod.PHONE -> "TX-MOM"
            WithdrawalMethod.BINANCE -> "TX-BIN"
            WithdrawalMethod.PAYPAL -> "TX-PP"
            WithdrawalMethod.MASTERCARD -> "TX-MC"
        }
        val txHash = "$prefix-${UUID.randomUUID().toString().take(8).uppercase()}"

        val withdrawal = WithdrawalEntity(
            amount = amount,
            method = method,
            destinationAccount = destinationAccount,
            accountName = accountName,
            status = WithdrawalStatus.PROCESSING,
            timestamp = System.currentTimeMillis(),
            txHash = txHash,
            fee = 0.0,
            note = "Payment routed via ${method.displayName} Gateway"
        )

        val id = database.withdrawalDao().insertWithdrawal(withdrawal)

        database.transactionDao().insertTransaction(
            TransactionEntity(
                title = "Withdrawal Request (${method.displayName})",
                type = TransactionType.WITHDRAWAL,
                amount = amount,
                isCredit = false,
                details = "Sent $${String.format("%.2f", amount)} to $destinationAccount ($txHash)"
            )
        )

        Result.success(withdrawal.copy(id = id))
    }

    suspend fun redeemReferralCode(code: String): Result<Double> = withContext(Dispatchers.IO) {
        val cleanCode = code.trim().uppercase()
        if (cleanCode.length < 4) {
            return@withContext Result.failure(Exception("Invalid referral code format."))
        }

        val reward = 2.00
        val tickets = 3
        database.walletDao().addBalance(reward)
        database.walletDao().addTickets(tickets)

        database.transactionDao().insertTransaction(
            TransactionEntity(
                title = "Referral Code Applied ($cleanCode)",
                type = TransactionType.REFERRAL_BONUS,
                amount = reward,
                isCredit = true,
                details = "Friend invitation bonus + 3 Scratch Tickets"
            )
        )

        // Award lucky scratch card
        buyScratchCard(ScratchCardTier.GOLD_RUSH)

        Result.success(reward)
    }

    suspend fun registerUser(
        fullName: String,
        gmail: String,
        phoneNumber: String,
        countryCode: String,
        referralCode: String = ""
    ): Result<UserWalletEntity> = withContext(Dispatchers.IO) {
        val cleanGmail = gmail.trim().lowercase()
        val cleanPhone = phoneNumber.trim().filter { it.isDigit() }
        val cleanName = fullName.trim().ifBlank { "Earner" }
        val cleanCode = countryCode.trim().ifBlank { "+1" }

        // Gmail validation
        if (cleanGmail.isBlank()) {
            return@withContext Result.failure(Exception("Please enter your Gmail address"))
        }
        if (!cleanGmail.contains("@") || !cleanGmail.endsWith("@gmail.com")) {
            return@withContext Result.failure(Exception("Please enter a valid Gmail address ending with @gmail.com"))
        }
        if (cleanGmail.length < 11) {
            return@withContext Result.failure(Exception("Gmail username is too short"))
        }

        // Phone number validation
        if (cleanPhone.length < 7) {
            return@withContext Result.failure(Exception("Please enter a valid phone number (at least 7 digits)"))
        }

        val now = System.currentTimeMillis()
        var wallet = database.walletDao().getWallet()
        if (wallet == null) {
            wallet = UserWalletEntity(id = 1)
            database.walletDao().insertOrUpdate(wallet)
        }

        // Update profile in DB
        database.walletDao().updateRegistrationProfile(
            fullName = cleanName,
            gmail = cleanGmail,
            phoneNumber = cleanPhone,
            countryCode = cleanCode,
            registeredAt = now
        )

        // Award Starter Welcome Pack if not previously earned
        val welcomeBonus = 5.00
        val welcomeTickets = 10
        database.walletDao().addBalance(welcomeBonus)
        database.walletDao().addTickets(welcomeTickets)

        database.transactionDao().insertTransaction(
            TransactionEntity(
                title = "Welcome Registration Bonus",
                type = TransactionType.TASK_REWARD,
                amount = welcomeBonus,
                isCredit = true,
                details = "Registered with $cleanGmail & $cleanCode $cleanPhone + 10 Free Tickets"
            )
        )

        // Award Starter scratch cards
        buyScratchCard(ScratchCardTier.DIAMOND_JACKPOT)
        buyScratchCard(ScratchCardTier.GOLD_RUSH)

        // If referral code was entered
        if (referralCode.isNotBlank()) {
            val refBonus = 1.00
            database.walletDao().addBalance(refBonus)
            database.walletDao().addTickets(2)
            database.transactionDao().insertTransaction(
                TransactionEntity(
                    title = "Signup Promo Code (${referralCode.trim().uppercase()})",
                    type = TransactionType.REFERRAL_BONUS,
                    amount = refBonus,
                    isCredit = true,
                    details = "Starter promo code credit + 2 Tickets"
                )
            )
        }

        val updatedWallet = database.walletDao().getWallet()
        if (updatedWallet != null) {
            Result.success(updatedWallet)
        } else {
            Result.failure(Exception("Failed to load updated account profile"))
        }
    }

    suspend fun loginUser(
        gmail: String,
        phoneNumber: String,
        countryCode: String
    ): Result<UserWalletEntity> = withContext(Dispatchers.IO) {
        val cleanGmail = gmail.trim().lowercase()
        val cleanPhone = phoneNumber.trim().filter { it.isDigit() }
        val cleanCode = countryCode.trim().ifBlank { "+1" }

        if (cleanGmail.isBlank() || !cleanGmail.endsWith("@gmail.com")) {
            return@withContext Result.failure(Exception("Please enter a valid registered @gmail.com address"))
        }
        if (cleanPhone.length < 7) {
            return@withContext Result.failure(Exception("Please enter a valid phone number"))
        }

        var wallet = database.walletDao().getWallet()
        if (wallet == null) {
            wallet = UserWalletEntity(id = 1)
            database.walletDao().insertOrUpdate(wallet)
        }

        val name = if (wallet.fullName.isNotBlank()) wallet.fullName else cleanGmail.substringBefore("@")
        database.walletDao().updateRegistrationProfile(
            fullName = name,
            gmail = cleanGmail,
            phoneNumber = cleanPhone,
            countryCode = cleanCode,
            registeredAt = if (wallet.registeredAt > 0) wallet.registeredAt else System.currentTimeMillis()
        )

        val updatedWallet = database.walletDao().getWallet()
        if (updatedWallet != null) {
            Result.success(updatedWallet)
        } else {
            Result.failure(Exception("Failed to login"))
        }
    }

    suspend fun updateProfile(
        fullName: String,
        gmail: String,
        phoneNumber: String,
        countryCode: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val cleanGmail = gmail.trim().lowercase()
        val cleanPhone = phoneNumber.trim().filter { it.isDigit() }
        if (!cleanGmail.endsWith("@gmail.com")) {
            return@withContext Result.failure(Exception("Gmail must end with @gmail.com"))
        }
        if (cleanPhone.length < 7) {
            return@withContext Result.failure(Exception("Invalid phone number"))
        }
        database.walletDao().updateRegistrationProfile(
            fullName = fullName.trim(),
            gmail = cleanGmail,
            phoneNumber = cleanPhone,
            countryCode = countryCode.trim(),
            registeredAt = System.currentTimeMillis()
        )
        Result.success(Unit)
    }

    suspend fun logoutUser(): Result<Unit> = withContext(Dispatchers.IO) {
        database.walletDao().logoutUser()
        Result.success(Unit)
    }
}
