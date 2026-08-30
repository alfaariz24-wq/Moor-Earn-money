package com.example.data.model

enum class WithdrawalMethod(val displayName: String, val iconName: String, val minLimit: Double) {
    PHONE("Mobile Number", "phone_android", 10.0),
    BINANCE("Binance (USDT/Pay)", "currency_bitcoin", 10.0),
    PAYPAL("PayPal", "payment", 10.0),
    MASTERCARD("Mastercard", "credit_card", 15.0)
}

enum class WithdrawalStatus(val label: String) {
    PENDING("Pending Verification"),
    PROCESSING("Processing Transfer"),
    COMPLETED("Successfully Paid"),
    REJECTED("Failed / Refunded")
}

enum class TransactionType(val title: String) {
    SCRATCH_WIN("Scratch Card Win"),
    TASK_REWARD("Task Reward"),
    STREAK_BONUS("Daily Streak Bonus"),
    WITHDRAWAL("Withdrawal Payout"),
    REFERRAL_BONUS("Referral Bonus"),
    SPIN_WIN("Lucky Spin Reward"),
    CARD_PURCHASE("Card Ticket Redemption")
}

enum class TaskCategory(val label: String) {
    DAILY("Daily Check-in"),
    MATH("Quick Math"),
    TRIVIA("Trivia Quiz"),
    SURVEY("Quick Survey"),
    MINI_GAME("Coin Catch Game"),
    REFERRAL("Invite Friends"),
    SPONSOR("Partner Offer")
}

enum class ScratchCardTier(
    val title: String,
    val description: String,
    val minReward: Double,
    val maxReward: Double,
    val ticketCost: Int,
    val themeColorHex: Long
) {
    DAILY_LUCKY("Daily Lucky", "Free daily scratch card with instant dollar rewards", 0.25, 2.50, 0, 0xFFFFB800),
    DIAMOND_JACKPOT("Diamond Jackpot", "High stakes scratch card with massive jackpot prizes", 1.00, 25.00, 3, 0xFF00E5FF),
    GOLD_RUSH("Gold Rush 777", "Scratch & match golden symbols for big multiplier wins", 0.50, 10.00, 2, 0xFFFFD700),
    MYSTERY_CHEST("Mystery Chest", "Unbox mystery dollar boosters and surprise multipliers", 0.75, 15.00, 2, 0xFF9C27B0),
    QUICK_BLITZ("Quick Blitz", "Fast micro scratch card for quick earnings", 0.15, 1.50, 1, 0xFF10B981)
}
