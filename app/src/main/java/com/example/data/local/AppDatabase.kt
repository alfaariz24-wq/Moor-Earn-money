package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.ScratchCardDao
import com.example.data.local.dao.TaskDao
import com.example.data.local.dao.TransactionDao
import com.example.data.local.dao.WalletDao
import com.example.data.local.dao.WithdrawalDao
import com.example.data.local.entity.ScratchCardEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.UserWalletEntity
import com.example.data.local.entity.WithdrawalEntity
import com.example.data.model.ScratchCardTier
import com.example.data.model.TaskCategory
import com.example.data.model.TransactionType
import com.example.data.model.WithdrawalMethod
import com.example.data.model.WithdrawalStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class Converters {
    @TypeConverter
    fun fromScratchTier(tier: ScratchCardTier): String = tier.name

    @TypeConverter
    fun toScratchTier(name: String): ScratchCardTier = ScratchCardTier.valueOf(name)

    @TypeConverter
    fun fromTaskCategory(cat: TaskCategory): String = cat.name

    @TypeConverter
    fun toTaskCategory(name: String): TaskCategory = TaskCategory.valueOf(name)

    @TypeConverter
    fun fromWithdrawalMethod(method: WithdrawalMethod): String = method.name

    @TypeConverter
    fun toWithdrawalMethod(name: String): WithdrawalMethod = WithdrawalMethod.valueOf(name)

    @TypeConverter
    fun fromWithdrawalStatus(status: WithdrawalStatus): String = status.name

    @TypeConverter
    fun toWithdrawalStatus(name: String): WithdrawalStatus = WithdrawalStatus.valueOf(name)

    @TypeConverter
    fun fromTransactionType(type: TransactionType): String = type.name

    @TypeConverter
    fun toTransactionType(name: String): TransactionType = TransactionType.valueOf(name)
}

@Database(
    entities = [
        UserWalletEntity::class,
        ScratchCardEntity::class,
        TaskEntity::class,
        WithdrawalEntity::class,
        TransactionEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun walletDao(): WalletDao
    abstract fun scratchCardDao(): ScratchCardDao
    abstract fun taskDao(): TaskDao
    abstract fun withdrawalDao(): WithdrawalDao
    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "scratch_earn_db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(DatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database)
                    }
                }
            }
        }

        suspend fun populateInitialData(db: AppDatabase) {
            // Initial user wallet
            db.walletDao().insertOrUpdate(
                UserWalletEntity(
                    id = 1,
                    balance = 2.50, // Initial welcome reward
                    totalEarned = 2.50,
                    totalWithdrawn = 0.0,
                    scratchTickets = 5,
                    streakDays = 1,
                    lastStreakClaimTimestamp = 0L,
                    totalCardsScratched = 0,
                    totalTasksCompleted = 0
                )
            )

            // Initial Starter Scratch Cards
            val starterCards = listOf(
                ScratchCardEntity(
                    tier = ScratchCardTier.DAILY_LUCKY,
                    rewardAmount = 1.25,
                    matchSymbol = "💎",
                    multiplier = 1.0
                ),
                ScratchCardEntity(
                    tier = ScratchCardTier.GOLD_RUSH,
                    rewardAmount = 2.50,
                    matchSymbol = "💰",
                    multiplier = 2.0
                ),
                ScratchCardEntity(
                    tier = ScratchCardTier.QUICK_BLITZ,
                    rewardAmount = 0.75,
                    matchSymbol = "⭐",
                    multiplier = 1.0
                ),
                ScratchCardEntity(
                    tier = ScratchCardTier.MYSTERY_CHEST,
                    rewardAmount = 3.00,
                    matchSymbol = "🎁",
                    multiplier = 1.5
                ),
                ScratchCardEntity(
                    tier = ScratchCardTier.DIAMOND_JACKPOT,
                    rewardAmount = 5.00,
                    matchSymbol = "👑",
                    multiplier = 2.5,
                    isJackpot = true
                )
            )
            db.scratchCardDao().insertCards(starterCards)

            // Initial Starter Tasks
            val starterTasks = listOf(
                TaskEntity(
                    id = "task_daily_checkin",
                    title = "Daily Check-in Streak",
                    category = TaskCategory.DAILY,
                    description = "Claim your daily login reward streak and earn bonus tickets",
                    dollarReward = 0.50,
                    ticketReward = 2,
                    cooldownHours = 24,
                    iconName = "calendar"
                ),
                TaskEntity(
                    id = "task_math_blitz",
                    title = "Speed Math Challenge",
                    category = TaskCategory.MATH,
                    description = "Solve 3 quick arithmetic questions under 30 seconds",
                    dollarReward = 0.75,
                    ticketReward = 1,
                    cooldownHours = 1,
                    iconName = "calculate"
                ),
                TaskEntity(
                    id = "task_trivia_quiz",
                    title = "Trivia Master Quest",
                    category = TaskCategory.TRIVIA,
                    description = "Answer interesting general knowledge trivia to earn instant cash",
                    dollarReward = 1.00,
                    ticketReward = 2,
                    cooldownHours = 2,
                    iconName = "quiz"
                ),
                TaskEntity(
                    id = "task_quick_survey",
                    title = "Consumer Opinions Survey",
                    category = TaskCategory.SURVEY,
                    description = "Share your thoughts on mobile games and digital finance (3 questions)",
                    dollarReward = 1.50,
                    ticketReward = 2,
                    cooldownHours = 4,
                    iconName = "rate_review"
                ),
                TaskEntity(
                    id = "task_coin_catcher",
                    title = "Falling Coins Mini-Game",
                    category = TaskCategory.MINI_GAME,
                    description = "Tap falling gold coins before time runs out to pocket direct earnings",
                    dollarReward = 1.25,
                    ticketReward = 3,
                    cooldownHours = 2,
                    iconName = "sports_esports"
                ),
                TaskEntity(
                    id = "task_invite_referral",
                    title = "Invite & Share Referral",
                    category = TaskCategory.REFERRAL,
                    description = "Share your unique referral code with friends and earn $2.00 per invite",
                    dollarReward = 2.00,
                    ticketReward = 5,
                    cooldownHours = 0,
                    iconName = "share"
                ),
                TaskEntity(
                    id = "task_sponsor_feedback",
                    title = "Rate App Experience",
                    category = TaskCategory.SPONSOR,
                    description = "Submit quick in-app feedback to help improve the scratch engine",
                    dollarReward = 0.80,
                    ticketReward = 2,
                    cooldownHours = 12,
                    iconName = "thumb_up"
                )
            )
            db.taskDao().insertTasks(starterTasks)

            // Initial Welcome Transaction
            db.transactionDao().insertTransaction(
                TransactionEntity(
                    title = "Welcome Bonus",
                    type = TransactionType.TASK_REWARD,
                    amount = 2.50,
                    isCredit = true,
                    details = "New player signup credit + 5 Free Scratch Tickets"
                )
            )
        }
    }
}
