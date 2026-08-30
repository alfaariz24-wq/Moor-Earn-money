package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.entity.TaskEntity
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MidnightCardBorder
import com.example.ui.theme.MidnightElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceVariant
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/* =========================================================
   1. SPEED MATH CHALLENGE MODAL
   ========================================================= */
private data class MathProblem(val question: String, val correctAnswer: Int, val options: List<Int>)

@Composable
fun SpeedMathDialog(
    task: TaskEntity,
    onCompleted: () -> Unit,
    onDismiss: () -> Unit
) {
    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(30) }
    var isFinished by remember { mutableStateOf(false) }

    val problems = remember {
        listOf(
            generateMathProblem(1),
            generateMathProblem(2),
            generateMathProblem(3)
        )
    }

    LaunchedEffect(isFinished) {
        if (!isFinished) {
            while (timeLeft > 0) {
                delay(1000)
                timeLeft--
            }
            isFinished = true
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .testTag("math_dialog_card"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
            border = BorderStroke(
                1.dp,
                Brush.linearGradient(listOf(com.example.ui.theme.BluePrimary, com.example.ui.theme.CyanAccent))
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⚡ Speed Math Challenge",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.LightGray)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (!isFinished) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Question ${currentQuestionIndex + 1} of 3",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldLight
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = if (timeLeft <= 5) Color.Red else EmeraldPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${timeLeft}s",
                                fontWeight = FontWeight.Bold,
                                color = if (timeLeft <= 5) Color.Red else EmeraldPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    val currentProblem = problems[currentQuestionIndex]

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MidnightElevated
                    ) {
                        Text(
                            text = currentProblem.question,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        currentProblem.options.forEach { opt ->
                            Button(
                                onClick = {
                                    if (opt == currentProblem.correctAnswer) {
                                        score++
                                    }
                                    if (currentQuestionIndex < 2) {
                                        currentQuestionIndex++
                                    } else {
                                        isFinished = true
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MidnightSurfaceVariant),
                                border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(MidnightCardBorder, Color.DarkGray)))
                            ) {
                                Text(
                                    text = "$opt",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                } else {
                    // Result view
                    Icon(
                        imageVector = if (score >= 2) Icons.Default.Celebration else Icons.Default.Timer,
                        contentDescription = null,
                        tint = if (score >= 2) GoldPrimary else Color(0xFFFF9800),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (score >= 2) "Challenge Completed! 🎉" else "Time's Up!",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (score >= 2) "You got $score/3 correct!\nReward: +$${String.format("%.2f", task.dollarReward)} + ${task.ticketReward} Tickets" else "You scored $score/3. Try again to claim reward!",
                        textAlign = TextAlign.Center,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    if (score >= 2) {
                        Button(
                            onClick = {
                                onCompleted()
                                onDismiss()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("claim_math_reward_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                        ) {
                            Text("Claim Reward 💰", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    } else {
                        Button(
                            onClick = onDismiss,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MidnightElevated)
                        ) {
                            Text("Try Again Later", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

private fun generateMathProblem(level: Int): MathProblem {
    val a = Random.nextInt(12, 49)
    val b = Random.nextInt(8, 35)
    val isAdd = Random.nextBoolean()
    val question = if (isAdd) "$a + $b = ?" else "$a - $b = ?"
    val ans = if (isAdd) a + b else a - b

    val opts = mutableSetOf(ans)
    while (opts.size < 4) {
        opts.add(ans + Random.nextInt(-9, 10).let { if (it == 0) 5 else it })
    }
    return MathProblem(question, ans, opts.shuffled())
}

/* =========================================================
   2. TRIVIA MASTER QUIZ MODAL
   ========================================================= */
private data class TriviaQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)

@Composable
fun TriviaQuizDialog(
    task: TaskEntity,
    onCompleted: () -> Unit,
    onDismiss: () -> Unit
) {
    val questions = remember {
        listOf(
            TriviaQuestion(
                "What is the largest cryptocurrency by market capitalization?",
                listOf("Ethereum", "Bitcoin (BTC)", "Tether", "Dogecoin"),
                1
            ),
            TriviaQuestion(
                "Which metal gives gold scratch cards their sparkling luster?",
                listOf("Foil Alloy", "Copper", "Zinc", "Iron"),
                0
            ),
            TriviaQuestion(
                "What is the symbol for United States Dollars?",
                listOf("€", "£", "$", "¥"),
                2
            )
        )
    }

    var qIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var isAnswered by remember { mutableStateOf(false) }
    var isCorrect by remember { mutableStateOf(false) }

    val currentQ = questions[qIndex]

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .testTag("trivia_dialog_card"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
            border = BorderStroke(
                1.dp,
                Brush.linearGradient(listOf(com.example.ui.theme.BluePrimary, Color(0xFF7C4DFF)))
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🧠 Trivia Master Quest",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.LightGray)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MidnightElevated
                ) {
                    Text(
                        text = currentQ.question,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(20.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    currentQ.options.forEachIndexed { idx, opt ->
                        val isThisSelected = selectedOption == idx
                        val btnColor = when {
                            !isAnswered -> MidnightSurfaceVariant
                            idx == currentQ.correctIndex -> EmeraldDark
                            isThisSelected -> Color(0xFFB71C1C)
                            else -> MidnightSurfaceVariant
                        }

                        Button(
                            onClick = {
                                if (!isAnswered) {
                                    selectedOption = idx
                                    isAnswered = true
                                    isCorrect = idx == currentQ.correctIndex
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = btnColor)
                        ) {
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = Color.White
                            )
                        }
                    }
                }

                if (isAnswered) {
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = if (isCorrect) "Correct! +$${String.format("%.2f", task.dollarReward)} + ${task.ticketReward} Tickets 🎁" else "Incorrect! Correct answer: ${currentQ.options[currentQ.correctIndex]}",
                        color = if (isCorrect) Color(0xFF00E676) else Color(0xFFFF5252),
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            if (isCorrect) onCompleted()
                            onDismiss()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("trivia_continue_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (isCorrect) EmeraldPrimary else MidnightElevated)
                    ) {
                        Text(if (isCorrect) "Claim Cash Reward 💰" else "Close", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/* =========================================================
   3. CONSUMER OPINIONS SURVEY MODAL
   ========================================================= */
@Composable
fun SurveyDialog(
    task: TaskEntity,
    onCompleted: () -> Unit,
    onDismiss: () -> Unit
) {
    var q1Answer by remember { mutableStateOf("Daily") }
    var q2Answer by remember { mutableStateOf("Binance / Crypto") }
    var q3Answer by remember { mutableStateOf("Instant Payouts") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .testTag("survey_dialog_card"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
            border = BorderStroke(
                1.dp,
                Brush.linearGradient(listOf(com.example.ui.theme.BluePrimary, com.example.ui.theme.CyanAccent))
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📋 Consumer Feedback Survey",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.LightGray)
                    }
                }

                Text(
                    text = "Complete all 3 questions to unlock $${String.format("%.2f", task.dollarReward)} reward!",
                    style = MaterialTheme.typography.bodySmall,
                    color = GoldLight,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Q1
                SurveyQuestionBlock(
                    question = "1. How often do you play scratch games?",
                    options = listOf("Daily", "Few times a week", "First time"),
                    selected = q1Answer,
                    onSelected = { q1Answer = it }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Q2
                SurveyQuestionBlock(
                    question = "2. What is your favorite withdrawal method?",
                    options = listOf("Mobile Number (Phone)", "Binance (USDT)", "PayPal", "Mastercard"),
                    selected = q2Answer,
                    onSelected = { q2Answer = it }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Q3
                SurveyQuestionBlock(
                    question = "3. Which feature is most important to you?",
                    options = listOf("Instant Payouts", "Higher Jackpot Rewards", "More Scratch Cards"),
                    selected = q3Answer,
                    onSelected = { q3Answer = it }
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        onCompleted()
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("submit_survey_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Submit & Earn $${String.format("%.2f", task.dollarReward)} 💰", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun SurveyQuestionBlock(
    question: String,
    options: List<String>,
    selected: String,
    onSelected: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = question,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(6.dp))
        options.forEach { opt ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSelected(opt) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = opt == selected,
                    onClick = { onSelected(opt) },
                    colors = RadioButtonDefaults.colors(selectedColor = GoldPrimary, unselectedColor = Color.Gray)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = opt,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (opt == selected) Color.White else Color.LightGray
                )
            }
        }
    }
}

/* =========================================================
   4. FALLING COINS CATCH MINI-GAME MODAL
   ========================================================= */
private data class FallingCoin(
    val id: Int,
    var x: Float,
    var y: Float,
    val speed: Float,
    val size: Float,
    var isCaught: Boolean = false
)

@Composable
fun FallingCoinsGameDialog(
    task: TaskEntity,
    onCompleted: () -> Unit,
    onDismiss: () -> Unit
) {
    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(20) }
    var isGameOver by remember { mutableStateOf(false) }

    val coins = remember { mutableStateListOf<FallingCoin>() }

    // Game loop timer
    LaunchedEffect(isGameOver) {
        if (!isGameOver) {
            while (timeLeft > 0) {
                delay(1000)
                timeLeft--
            }
            isGameOver = true
        }
    }

    // Spawn falling coins
    LaunchedEffect(isGameOver) {
        var counter = 0
        while (!isGameOver) {
            delay(400)
            coins.add(
                FallingCoin(
                    id = counter++,
                    x = Random.nextFloat(),
                    y = -0.1f,
                    speed = Random.nextFloat() * 0.015f + 0.01f,
                    size = Random.nextFloat() * 20f + 50f
                )
            )
            // Cleanup coins that passed bottom
            coins.removeAll { it.y > 1.1f }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .height(520.dp)
                .testTag("coins_game_dialog_card"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
            border = BorderStroke(
                1.dp,
                Brush.linearGradient(listOf(com.example.ui.theme.BluePrimary, com.example.ui.theme.CyanAccent))
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🎮 Tap the Falling Gold Coins!",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.LightGray)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "🪙 Caught: $score", fontWeight = FontWeight.Bold, color = GoldLight)
                    Text(text = "⏳ Time: ${timeLeft}s", fontWeight = FontWeight.Bold, color = if (timeLeft <= 5) Color.Red else EmeraldPrimary)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MidnightElevated)
                        .pointerInput(isGameOver) {
                            if (isGameOver) return@pointerInput
                            detectTapGestures { tapOffset ->
                                val w = size.width.toFloat()
                                val h = size.height.toFloat()

                                val hit = coins.firstOrNull { coin ->
                                    !coin.isCaught &&
                                            (tapOffset.x in (coin.x * w - 60f)..(coin.x * w + 60f)) &&
                                            (tapOffset.y in (coin.y * h - 60f)..(coin.y * h + 60f))
                                }
                                if (hit != null) {
                                    hit.isCaught = true
                                    score++
                                }
                            }
                        }
                ) {
                    // Update positions
                    LaunchedEffect(coins.size) {
                        while (!isGameOver) {
                            delay(16)
                            coins.forEach { coin ->
                                coin.y += coin.speed
                            }
                        }
                    }

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        coins.forEach { coin ->
                            if (!coin.isCaught && coin.y in -0.1f..1.1f) {
                                val cx = coin.x * w
                                val cy = coin.y * h

                                // Draw glowing coin
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        listOf(GoldLight, GoldPrimary, GoldDark),
                                        center = Offset(cx, cy),
                                        radius = coin.size / 2f
                                    ),
                                    radius = coin.size / 2f,
                                    center = Offset(cx, cy)
                                )
                                drawCircle(
                                    color = Color(0xFFFFF9C4),
                                    radius = coin.size / 2.5f,
                                    center = Offset(cx, cy)
                                )
                            }
                        }
                    }

                    if (isGameOver) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = MidnightSurface.copy(alpha = 0.9f)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "Game Over! 🏆",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "You caught $score gold coins!\nReward: +$${String.format("%.2f", task.dollarReward)} + ${task.ticketReward} Tickets",
                                    textAlign = TextAlign.Center,
                                    color = GoldLight,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                                Button(
                                    onClick = {
                                        onCompleted()
                                        onDismiss()
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth(0.8f)
                                        .height(48.dp)
                                        .testTag("claim_game_reward_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                                ) {
                                    Text("Claim Game Earnings 💰", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/* =========================================================
   5. LUCKY SPIN & WIN WHEEL MODAL
   ========================================================= */
@Composable
fun SpinWheelDialog(
    onSpinClaimed: (dollar: Double, tickets: Int, text: String) -> Unit,
    onDismiss: () -> Unit
) {
    val prizes = remember {
        listOf(
            Pair("$0.50", Pair(0.50, 1)),
            Pair("2 Tickets", Pair(0.0, 2)),
            Pair("$1.00", Pair(1.00, 2)),
            Pair("Gold Card", Pair(1.50, 3)),
            Pair("$2.50", Pair(2.50, 4)),
            Pair("5 Tickets", Pair(0.0, 5)),
            Pair("$0.25", Pair(0.25, 1)),
            Pair("👑 $5.00 JACKPOT", Pair(5.00, 5))
        )
    }

    var rotationAngle by remember { mutableFloatStateOf(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var wonPrize by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .testTag("spin_wheel_dialog_card"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
            border = BorderStroke(
                1.dp,
                Brush.linearGradient(listOf(com.example.ui.theme.BluePrimary, Color(0xFFFF4081)))
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🎡 Lucky Spin & Win Wheel",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.LightGray)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Wheel Box with Arrow Pointer on Top
                Box(
                    modifier = Modifier
                        .size(240.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Rotating Wheel Canvas
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .rotate(rotationAngle)
                    ) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val radius = size.width / 2f
                        val sliceAngle = 360f / prizes.size

                        val colors = listOf(
                            Color(0xFFFFB800),
                            Color(0xFF10B981),
                            Color(0xFF00E5FF),
                            Color(0xFF7C4DFF),
                            Color(0xFFFF4081),
                            Color(0xFFFF9100),
                            Color(0xFF00B0FF),
                            Color(0xFFFF1744)
                        )

                        prizes.forEachIndexed { i, _ ->
                            drawArc(
                                color = colors[i % colors.size],
                                startAngle = i * sliceAngle,
                                sweepAngle = sliceAngle,
                                useCenter = true
                            )
                        }

                        // Center hub
                        drawCircle(
                            color = MidnightSurface,
                            radius = radius * 0.25f,
                            center = center
                        )
                        drawCircle(
                            color = GoldLight,
                            radius = radius * 0.12f,
                            center = center
                        )
                    }

                    // Top Pointer indicator
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (wonPrize != null) {
                    Text(
                        text = "🎉 You Won: $wonPrize!",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF00E676)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("claim_spin_reward_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                    ) {
                        Text("Claim & Return", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = {
                            if (!isSpinning) {
                                isSpinning = true
                                val targetIndex = Random.nextInt(prizes.size)
                                val extraSpins = 5 * 360f
                                val targetAngle = extraSpins + (360f - (targetIndex * (360f / prizes.size)) - 22.5f)

                                coroutineScope.launch {
                                    val anim = Animatable(rotationAngle)
                                    anim.animateTo(
                                        targetValue = rotationAngle + targetAngle,
                                        animationSpec = tween(durationMillis = 3500, easing = FastOutSlowInEasing)
                                    ) {
                                        rotationAngle = value
                                    }
                                    isSpinning = false
                                    val prize = prizes[targetIndex]
                                    wonPrize = prize.first
                                    onSpinClaimed(prize.second.first, prize.second.second, prize.first)
                                }
                            }
                        },
                        enabled = !isSpinning,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("spin_wheel_action_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary)
                    ) {
                        Text(
                            text = if (isSpinning) "Spinning Wheel... 🎡" else "Spin For Free! 🎰",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E1400),
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}

/* =========================================================
   6. REFERRAL INVITE MODAL
   ========================================================= */
@Composable
fun ReferralDialog(
    userReferralCode: String,
    onRedeemCode: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var inputCode by remember { mutableStateOf("") }
    val clipboardManager = LocalClipboardManager.current
    var isCopied by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .testTag("referral_dialog_card"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
            border = BorderStroke(
                1.dp,
                Brush.linearGradient(listOf(com.example.ui.theme.BluePrimary, com.example.ui.theme.CyanAccent))
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "👥 Invite Friends & Earn",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.LightGray)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Get $2.00 Cash + 5 Free Scratch Tickets for every friend who joins with your code!",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.LightGray,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Share user code card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MidnightElevated,
                    border = BorderStroke(
                        1.dp,
                        Brush.linearGradient(listOf(com.example.ui.theme.BluePrimary, com.example.ui.theme.CyanAccent))
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Your Referral Code", style = MaterialTheme.typography.labelSmall, color = GoldLight)
                            Text(text = userReferralCode, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White, letterSpacing = 2.sp)
                        }
                        Button(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(userReferralCode))
                                isCopied = true
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary)
                        ) {
                            Icon(if (isCopied) Icons.Default.Check else Icons.Default.ContentCopy, contentDescription = null, tint = Color(0xFF1E1400), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isCopied) "Copied" else "Copy", color = Color(0xFF1E1400), fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Enter friend's code
                Text(
                    text = "Have a friend's code? Enter it below for instant $2.00:",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.LightGray
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = inputCode,
                    onValueChange = { inputCode = it.uppercase() },
                    placeholder = { Text("e.g. CASH999", color = Color.Gray) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("referral_code_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = MidnightCardBorder
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        if (inputCode.isNotBlank()) {
                            onRedeemCode(inputCode)
                            onDismiss()
                        }
                    },
                    enabled = inputCode.length >= 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("redeem_referral_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Apply Code & Claim $2.00 🎁", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
