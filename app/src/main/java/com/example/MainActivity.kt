package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.TaskCategory
import com.example.ui.components.ConfettiCelebration
import com.example.ui.components.FallingCoinsGameDialog
import com.example.ui.components.ReferralDialog
import com.example.ui.components.SpeedMathDialog
import com.example.ui.components.SpinWheelDialog
import com.example.ui.components.SurveyDialog
import com.example.ui.components.TriviaQuizDialog
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.ProfileDetailsDialog
import com.example.ui.screens.RegistrationScreen
import com.example.ui.screens.ScratchScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.screens.WithdrawScreen
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MidnightCardBorder
import com.example.ui.theme.MidnightElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceVariant
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.delay

enum class AppNavTab(val title: String, val icon: ImageVector, val testTag: String) {
    SCRATCH("Scratch", Icons.Default.ConfirmationNumber, "nav_scratch"),
    TASKS("Tasks", Icons.Default.TaskAlt, "nav_tasks"),
    WITHDRAW("Withdraw", Icons.Default.Payment, "nav_withdraw"),
    HISTORY("History", Icons.Default.History, "nav_history")
}

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val context = LocalContext.current
                val snackbarHostState = remember { SnackbarHostState() }
                var selectedTab by remember { mutableStateOf(AppNavTab.SCRATCH) }

                val wallet by viewModel.walletState.collectAsStateWithLifecycle()
                val activeCards by viewModel.activeCardsState.collectAsStateWithLifecycle()
                val scratchedCards by viewModel.scratchedCardsState.collectAsStateWithLifecycle()
                val tasks by viewModel.tasksState.collectAsStateWithLifecycle()
                val withdrawals by viewModel.withdrawalsState.collectAsStateWithLifecycle()
                val transactions by viewModel.transactionsState.collectAsStateWithLifecycle()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                // Handle Toast / Alerts
                LaunchedEffect(uiState.toastMessage) {
                    uiState.toastMessage?.let { msg ->
                        snackbarHostState.showSnackbar(msg)
                        viewModel.clearToast()
                    }
                }

                // Handle Celebration auto-timer
                LaunchedEffect(uiState.celebrationActive) {
                    if (uiState.celebrationActive) {
                        delay(3500)
                        viewModel.clearCelebration()
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    val isRegistered = wallet?.isRegistered == true

                    if (!isRegistered) {
                        // Registration / Login Form Screen (Gmail & Phone Number)
                        RegistrationScreen(
                            isLoading = uiState.isRegistering,
                            onRegister = { name, email, phone, code, ref ->
                                viewModel.registerUser(name, email, phone, code, ref)
                            },
                            onLogin = { email, phone, code ->
                                viewModel.loginUser(email, phone, code)
                            }
                        )
                    } else {
                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            containerColor = MaterialTheme.colorScheme.background,
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            topBar = {
                                TopEarningAppBar(
                                    balance = wallet?.balance ?: 0.0,
                                    tickets = wallet?.scratchTickets ?: 0,
                                    streak = wallet?.streakDays ?: 1,
                                    userGmail = wallet?.gmail ?: "",
                                    onBalanceClick = { selectedTab = AppNavTab.WITHDRAW },
                                    onTicketsClick = { selectedTab = AppNavTab.SCRATCH },
                                    onProfileClick = { viewModel.openProfileDialog() }
                                )
                            },
                            bottomBar = {
                                EarningBottomBar(
                                    selectedTab = selectedTab,
                                    onTabSelected = { selectedTab = it }
                                )
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                when (selectedTab) {
                                    AppNavTab.SCRATCH -> {
                                        ScratchScreen(
                                            wallet = wallet,
                                            activeCards = activeCards,
                                            scratchedCards = scratchedCards,
                                            selectedCardId = uiState.selectedCardId,
                                            onCardSelected = { viewModel.selectCard(it) },
                                            onScratchRevealed = { viewModel.claimScratchReward(it.id) },
                                            onBuyCard = { viewModel.buyCard(it) },
                                            onOpenSpin = { viewModel.openSpinDialog() },
                                            onOpenTasks = { selectedTab = AppNavTab.TASKS }
                                        )
                                    }
                                    AppNavTab.TASKS -> {
                                        TasksScreen(
                                            wallet = wallet,
                                            tasks = tasks,
                                            onTaskClicked = { viewModel.openTaskDialog(it) },
                                            onClaimDailyStreak = { viewModel.claimDailyStreak() }
                                        )
                                    }
                                    AppNavTab.WITHDRAW -> {
                                        WithdrawScreen(
                                            wallet = wallet,
                                            isSubmitting = uiState.isSubmittingWithdrawal,
                                            lastSuccessWithdrawal = uiState.lastWithdrawalSuccess,
                                            onSubmitWithdrawal = { method, amount, acc, name ->
                                                viewModel.submitWithdrawal(method, amount, acc, name)
                                            },
                                            onDismissReceipt = { viewModel.dismissWithdrawalReceipt() }
                                        )
                                    }
                                    AppNavTab.HISTORY -> {
                                        HistoryScreen(
                                            wallet = wallet,
                                            transactions = transactions,
                                            withdrawals = withdrawals
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Confetti Layer
                    ConfettiCelebration(isActive = uiState.celebrationActive)

                    // Interactive Task Dialogs
                    uiState.activeTaskModal?.let { task ->
                        when (task.category) {
                            TaskCategory.MATH -> {
                                SpeedMathDialog(
                                    task = task,
                                    onCompleted = { viewModel.completeTask(task.id) },
                                    onDismiss = { viewModel.closeTaskDialog() }
                                )
                            }
                            TaskCategory.TRIVIA -> {
                                TriviaQuizDialog(
                                    task = task,
                                    onCompleted = { viewModel.completeTask(task.id) },
                                    onDismiss = { viewModel.closeTaskDialog() }
                                )
                            }
                            TaskCategory.SURVEY -> {
                                SurveyDialog(
                                    task = task,
                                    onCompleted = { viewModel.completeTask(task.id) },
                                    onDismiss = { viewModel.closeTaskDialog() }
                                )
                            }
                            TaskCategory.MINI_GAME -> {
                                FallingCoinsGameDialog(
                                    task = task,
                                    onCompleted = { viewModel.completeTask(task.id) },
                                    onDismiss = { viewModel.closeTaskDialog() }
                                )
                            }
                            TaskCategory.SPONSOR -> {
                                SurveyDialog(
                                    task = task,
                                    onCompleted = { viewModel.completeTask(task.id) },
                                    onDismiss = { viewModel.closeTaskDialog() }
                                )
                            }
                            else -> {
                                viewModel.completeTask(task.id)
                                viewModel.closeTaskDialog()
                            }
                        }
                    }

                    // Lucky Spin Wheel Dialog
                    if (uiState.showSpinDialog) {
                        SpinWheelDialog(
                            onSpinClaimed = { dollar, tickets, text ->
                                viewModel.claimSpinReward(dollar, tickets, text)
                            },
                            onDismiss = { viewModel.closeSpinDialog() }
                        )
                    }

                    // Referral Dialog
                    if (uiState.showReferralDialog) {
                        ReferralDialog(
                            userReferralCode = wallet?.referralCode ?: "MOOREARN888",
                            onRedeemCode = { viewModel.redeemReferralCode(it) },
                            onDismiss = { viewModel.closeReferralDialog() }
                        )
                    }

                    // Account Profile Dialog (Gmail & Phone Management)
                    if (uiState.showProfileDialog && wallet != null) {
                        ProfileDetailsDialog(
                            fullName = wallet?.fullName ?: "",
                            gmail = wallet?.gmail ?: "",
                            phoneNumber = wallet?.phoneNumber ?: "",
                            countryCode = wallet?.countryCode ?: "+1",
                            referralCode = wallet?.referralCode ?: "MOOREARN888",
                            totalEarned = wallet?.totalEarned ?: 0.0,
                            totalWithdrawn = wallet?.totalWithdrawn ?: 0.0,
                            onSaveProfile = { name, email, phone, code ->
                                viewModel.updateProfile(name, email, phone, code)
                            },
                            onLogout = { viewModel.logoutUser() },
                            onDismiss = { viewModel.closeProfileDialog() }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopEarningAppBar(
    balance: Double,
    tickets: Int,
    streak: Int,
    userGmail: String,
    onBalanceClick: () -> Unit,
    onTicketsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    CenterAlignedTopAppBar(
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MidnightSurface
        ),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Moor:Earn",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = com.example.ui.theme.BlueLight,
                    modifier = Modifier.size(18.dp)
                )
            }
        },
        actions = {
            // Live Dollar Balance Pill
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onBalanceClick() }
                    .testTag("app_bar_balance_pill"),
                color = Color(0xFF00E676).copy(alpha = 0.15f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00E676).copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalAtm,
                        contentDescription = null,
                        tint = Color(0xFF00E676),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$${String.format("%.2f", balance)}",
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF00E676),
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Profile Account Avatar Button
            Surface(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onProfileClick() }
                    .testTag("app_bar_profile_button"),
                color = com.example.ui.theme.BluePrimary.copy(alpha = 0.25f),
                border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.BlueLight)
            ) {
                Box(
                    modifier = Modifier.size(36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "User Account Profile ($userGmail)",
                        tint = com.example.ui.theme.BlueLight,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))
        },
        navigationIcon = {
            // Scratch Ticket & Streak Indicator
            Row(
                modifier = Modifier.padding(start = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onTicketsClick() }
                        .testTag("app_bar_tickets_pill"),
                    color = com.example.ui.theme.BluePrimary.copy(alpha = 0.2f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.BlueLight.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🎟️", fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "$tickets",
                            fontWeight = FontWeight.Bold,
                            color = com.example.ui.theme.BlueLight,
                            fontSize = 13.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFFF9100).copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFF9100).copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🔥", fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "$streak",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFB74D),
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    )
}

@Composable
fun EarningBottomBar(
    selectedTab: AppNavTab,
    onTabSelected: (AppNavTab) -> Unit
) {
    NavigationBar(
        containerColor = MidnightSurface,
        contentColor = Color.White,
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("bottom_nav_bar")
    ) {
        AppNavTab.entries.forEach { tab ->
            val isSelected = selectedTab == tab
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(tab) },
                icon = {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.title,
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = {
                    Text(
                        text = tab.title,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 12.sp
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = com.example.ui.theme.BlueLight,
                    indicatorColor = com.example.ui.theme.BluePrimary,
                    unselectedIconColor = Color(0xFF94A3B8),
                    unselectedTextColor = Color(0xFF64748B)
                ),
                modifier = Modifier.testTag(tab.testTag)
            )
        }
    }
}
