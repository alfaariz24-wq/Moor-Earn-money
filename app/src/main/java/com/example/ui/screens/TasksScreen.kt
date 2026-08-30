package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.TaskEntity
import com.example.data.local.entity.UserWalletEntity
import com.example.data.model.TaskCategory
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MidnightCardBorder
import com.example.ui.theme.MidnightElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceVariant

@Composable
fun TasksScreen(
    wallet: UserWalletEntity?,
    tasks: List<TaskEntity>,
    onTaskClicked: (TaskEntity) -> Unit,
    onClaimDailyStreak: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            // Daily Streak Banner
            DailyStreakBanner(
                currentStreak = wallet?.streakDays ?: 1,
                lastClaimTimestamp = wallet?.lastStreakClaimTimestamp ?: 0L,
                onClaimStreak = onClaimDailyStreak
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Earning Quests & Tasks",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MidnightElevated
                ) {
                    Text(
                        text = "${tasks.count { !it.isCompleted }} Active",
                        style = MaterialTheme.typography.labelSmall,
                        color = com.example.ui.theme.BlueLight,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        items(tasks, key = { it.id }) { task ->
            TaskItemCard(
                task = task,
                onClick = { onTaskClicked(task) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun DailyStreakBanner(
    currentStreak: Int,
    lastClaimTimestamp: Long,
    onClaimStreak: () -> Unit
) {
    val oneDayMillis = 24 * 60 * 60 * 1000L
    val now = System.currentTimeMillis()
    val canClaim = (now - lastClaimTimestamp) >= oneDayMillis || lastClaimTimestamp == 0L

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_streak_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MidnightSurface),
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(listOf(com.example.ui.theme.BluePrimary, com.example.ui.theme.CyanAccent))
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = com.example.ui.theme.BluePrimary.copy(alpha = 0.2f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Whatshot,
                                contentDescription = null,
                                tint = com.example.ui.theme.BlueAccent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Daily Login Streak",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "$currentStreak Day Streak 🔥 (Earn up to $3.50)",
                            style = MaterialTheme.typography.labelSmall,
                            color = com.example.ui.theme.BlueLight
                        )
                    }
                }

                Button(
                    onClick = onClaimStreak,
                    enabled = canClaim,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (canClaim) com.example.ui.theme.BluePrimary else MidnightElevated
                    ),
                    modifier = Modifier.testTag("claim_daily_streak_button")
                ) {
                    Text(
                        text = if (canClaim) "Claim 🎁" else "Claimed ✅",
                        fontWeight = FontWeight.Bold,
                        color = if (canClaim) Color.White else Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 7 Days Visual Streak Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                (1..7).forEach { day ->
                    val isPassed = day < currentStreak || (!canClaim && day == currentStreak)
                    val isToday = day == currentStreak && canClaim

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = CircleShape,
                            color = when {
                                isPassed -> Color(0xFF10B981)
                                isToday -> GoldPrimary
                                else -> MidnightElevated
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isPassed) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                } else {
                                    Text(
                                        text = "$day",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (isToday) Color(0xFF1E1400) else Color.LightGray
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = when (day) {
                                1 -> "$0.35"
                                2 -> "$0.50"
                                3 -> "$0.75"
                                4 -> "$1.00"
                                5 -> "$1.50"
                                6 -> "$2.00"
                                7 -> "👑$3.50"
                                else -> ""
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = if (day == 7) Color(0xFFFFD700) else Color.LightGray
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskItemCard(
    task: TaskEntity,
    onClick: () -> Unit
) {
    val icon = when (task.category) {
        TaskCategory.DAILY -> Icons.Default.CalendarMonth
        TaskCategory.MATH -> Icons.Default.Calculate
        TaskCategory.TRIVIA -> Icons.Default.Quiz
        TaskCategory.SURVEY -> Icons.Default.RateReview
        TaskCategory.MINI_GAME -> Icons.Default.SportsEsports
        TaskCategory.REFERRAL -> Icons.Default.Share
        TaskCategory.SPONSOR -> Icons.Default.ThumbUp
    }

    val iconBgColor = when (task.category) {
        TaskCategory.DAILY -> Color(0xFFFF9100)
        TaskCategory.MATH -> Color(0xFF00E5FF)
        TaskCategory.TRIVIA -> Color(0xFF7C4DFF)
        TaskCategory.SURVEY -> Color(0xFF10B981)
        TaskCategory.MINI_GAME -> GoldPrimary
        TaskCategory.REFERRAL -> Color(0xFFFF4081)
        TaskCategory.SPONSOR -> Color(0xFF3D5AFE)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = !task.isCompleted) { onClick() }
            .testTag("task_item_${task.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MidnightSurface),
        border = BorderStroke(
            1.dp,
            if (task.isCompleted) Color(0xFF1F2D3D) else MidnightCardBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = iconBgColor.copy(alpha = 0.15f),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = iconBgColor, modifier = Modifier.size(26.dp))
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (task.isCompleted) Color.Gray else Color.White
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = task.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (task.isCompleted) Color.DarkGray else Color.LightGray,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (task.isCompleted) MidnightElevated else Color(0xFF00E676).copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "+$${String.format("%.2f", task.dollarReward)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (task.isCompleted) Color.Gray else Color(0xFF00E676),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (task.isCompleted) MidnightElevated else GoldPrimary.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "+${task.ticketReward} 🎟️",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (task.isCompleted) Color.Gray else GoldLight,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            if (task.isCompleted) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF10B981).copy(alpha = 0.2f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Completed", tint = Color(0xFF10B981), modifier = Modifier.size(20.dp))
                    }
                }
            } else {
                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.BluePrimary),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text("Start", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
