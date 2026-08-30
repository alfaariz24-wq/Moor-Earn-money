package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.ScratchCardEntity
import com.example.data.model.ScratchCardTier
import com.example.ui.theme.FoilDiamondEnd
import com.example.ui.theme.FoilDiamondStart
import com.example.ui.theme.FoilGoldEnd
import com.example.ui.theme.FoilGoldMid
import com.example.ui.theme.FoilGoldStart
import com.example.ui.theme.FoilRubyEnd
import com.example.ui.theme.FoilRubyStart
import com.example.ui.theme.FoilSilverEnd
import com.example.ui.theme.FoilSilverStart
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MidnightCardBorder
import com.example.ui.theme.MidnightElevated
import com.example.ui.theme.MidnightSurface
import kotlinx.coroutines.launch
import kotlin.math.hypot

@Composable
fun InteractiveScratchCard(
    card: ScratchCardEntity,
    onRevealed: (ScratchCardEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val scratchPaths = remember(card.id) { mutableStateListOf<Path>() }
    var currentPath by remember(card.id) { mutableStateOf<Path?>(null) }
    var scratchProgress by remember(card.id) { mutableFloatStateOf(if (card.isScratched) 1f else 0f) }
    var isFullyRevealed by remember(card.id) { mutableStateOf(card.isScratched) }
    val foilAlpha = remember(card.id) { Animatable(if (card.isScratched) 0f else 1f) }

    // Grid sampling points for calculating scratch coverage
    val gridPoints = remember(card.id) {
        val rows = 8
        val cols = 8
        List(rows * cols) { index ->
            val r = index / cols
            val c = index % cols
            Pair((c + 0.5f) / cols, (r + 0.5f) / rows) to false
        }.toMutableList()
    }
    val pointStatus = remember(card.id) { mutableStateListOf<Boolean>().apply { addAll(List(64) { card.isScratched }) } }

    val brush = remember(card.tier) {
        when (card.tier) {
            ScratchCardTier.DAILY_LUCKY -> Brush.linearGradient(listOf(FoilGoldStart, FoilGoldMid, FoilGoldEnd))
            ScratchCardTier.DIAMOND_JACKPOT -> Brush.linearGradient(listOf(FoilDiamondStart, Color(0xFF7C4DFF), FoilDiamondEnd))
            ScratchCardTier.GOLD_RUSH -> Brush.linearGradient(listOf(FoilGoldStart, Color(0xFFFF9100), FoilGoldEnd))
            ScratchCardTier.MYSTERY_CHEST -> Brush.linearGradient(listOf(FoilRubyStart, Color(0xFF651FFF), FoilRubyEnd))
            ScratchCardTier.QUICK_BLITZ -> Brush.linearGradient(listOf(FoilSilverStart, Color(0xFF00E676), FoilSilverEnd))
        }
    }

    val totalWin = card.rewardAmount * card.multiplier

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("scratch_card_container"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MidnightSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.linearGradient(
                listOf(
                    Color(card.tier.themeColorHex),
                    Color(card.tier.themeColorHex).copy(alpha = 0.3f),
                    MidnightCardBorder
                )
            ),
            width = 2.dp
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header: Tier Title, Badge, Ticket Cost
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = Color(card.tier.themeColorHex).copy(alpha = 0.2f),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = card.matchSymbol,
                                fontSize = 18.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = card.tier.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = if (card.isJackpot) "🔥 JACKPOT CHANCE" else "Match & Win",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (card.isJackpot) Color(0xFFFF5252) else GoldLight
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MidnightElevated
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color(card.tier.themeColorHex),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Up to $${String.format("%.2f", card.tier.maxReward)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(card.tier.themeColorHex)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Scratch Area Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(
                                Color(0xFF1E293B),
                                Color(0xFF0F172A)
                            )
                        )
                    )
            ) {
                // 1. REVEALED CONTENT (UNDERNEATH)
                RevealedRewardContent(
                    card = card,
                    totalWin = totalWin,
                    isFullyRevealed = isFullyRevealed
                )

                // 2. SCRATCH FOIL LAYER (ON TOP)
                if (foilAlpha.value > 0.01f) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                compositingStrategy = CompositingStrategy.Offscreen
                                alpha = foilAlpha.value
                            }
                            .pointerInput(card.id, isFullyRevealed) {
                                if (isFullyRevealed) return@pointerInput
                                val strokeRadius = 45f

                                detectDragGestures(
                                    onDragStart = { offset ->
                                        val p = Path().apply { moveTo(offset.x, offset.y) }
                                        currentPath = p
                                        scratchPaths.add(p)

                                        // Update grid points
                                        val cardW = size.width.toFloat()
                                        val cardH = size.height.toFloat()
                                        if (cardW > 0 && cardH > 0) {
                                            updateScratchProgress(
                                                offset,
                                                strokeRadius,
                                                cardW,
                                                cardH,
                                                gridPoints,
                                                pointStatus
                                            ) { newProg ->
                                                scratchProgress = newProg
                                                if (newProg >= 0.55f && !isFullyRevealed) {
                                                    isFullyRevealed = true
                                                    coroutineScope.launch {
                                                        foilAlpha.animateTo(0f, tween(400))
                                                        onRevealed(card)
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        val pos = change.position
                                        currentPath?.lineTo(pos.x, pos.y)

                                        val cardW = size.width.toFloat()
                                        val cardH = size.height.toFloat()
                                        if (cardW > 0 && cardH > 0) {
                                            updateScratchProgress(
                                                pos,
                                                strokeRadius,
                                                cardW,
                                                cardH,
                                                gridPoints,
                                                pointStatus
                                            ) { newProg ->
                                                scratchProgress = newProg
                                                if (newProg >= 0.55f && !isFullyRevealed) {
                                                    isFullyRevealed = true
                                                    coroutineScope.launch {
                                                        foilAlpha.animateTo(0f, tween(400))
                                                        onRevealed(card)
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    onDragEnd = {
                                        currentPath = null
                                    },
                                    onDragCancel = {
                                        currentPath = null
                                    }
                                )
                            }
                    ) {
                        // Draw Foil Background
                        drawRoundRect(
                            brush = brush,
                            cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
                        )

                        // Draw decorative holographic stars/pattern on foil
                        drawFoilPatterns(card.tier)

                        // Clear the scratched strokes using BlendMode.Clear
                        val stroke = Stroke(
                            width = 54.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )

                        scratchPaths.forEach { path ->
                            drawPath(
                                path = path,
                                color = Color.Transparent,
                                style = stroke,
                                blendMode = BlendMode.Clear
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Scratch Progress & Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isFullyRevealed) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Reward Credited to Wallet!",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF10B981)
                        )
                    } else {
                        Text(
                            text = "👉 Scratch off the foil surface",
                            style = MaterialTheme.typography.bodySmall,
                            color = GoldLight,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Text(
                    text = "${(scratchProgress * 100).toInt()}% Scratched",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.LightGray
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { scratchProgress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (isFullyRevealed) Color(0xFF10B981) else Color(card.tier.themeColorHex),
                trackColor = MidnightElevated,
            )
        }
    }
}

@Composable
private fun RevealedRewardContent(
    card: ScratchCardEntity,
    totalWin: Double,
    isFullyRevealed: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = card.matchSymbol,
                    fontSize = 32.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = card.matchSymbol,
                    fontSize = 32.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = card.matchSymbol,
                    fontSize = 32.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "YOU WON",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = GoldLight,
                letterSpacing = 2.sp
            )

            Text(
                text = "+$${String.format("%.2f", totalWin)}",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF00E676),
                fontSize = 38.sp
            )

            if (card.multiplier > 1.0) {
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFFF9100).copy(alpha = 0.25f),
                    border = CardDefaults.outlinedCardBorder().copy(width = 1.dp, brush = Brush.linearGradient(listOf(Color(0xFFFF9100), Color(0xFFFFD700))))
                ) {
                    Text(
                        text = "🔥 ${card.multiplier}x Multiplier Applied!",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFB74D)
                    )
                }
            }
        }
    }
}

private fun updateScratchProgress(
    pos: Offset,
    radius: Float,
    cardW: Float,
    cardH: Float,
    gridPoints: List<Pair<Pair<Float, Float>, Boolean>>,
    pointStatus: MutableList<Boolean>,
    onProgressCalculated: (Float) -> Unit
) {
    var changed = false
    gridPoints.forEachIndexed { i, pointItem ->
        if (!pointStatus[i]) {
            val px = pointItem.first.first * cardW
            val py = pointItem.first.second * cardH
            val dist = hypot(pos.x - px, pos.y - py)
            if (dist <= radius) {
                pointStatus[i] = true
                changed = true
            }
        }
    }
    if (changed) {
        val scratchedCount = pointStatus.count { it }
        val newProgress = scratchedCount.toFloat() / pointStatus.size.toFloat()
        onProgressCalculated(newProgress)
    }
}

private fun DrawScope.drawFoilPatterns(tier: ScratchCardTier) {
    // Draw decorative diagonal pattern and text
    val step = 40.dp.toPx()
    val width = size.width
    val height = size.height

    for (x in -height.toInt()..width.toInt() step step.toInt()) {
        drawLine(
            color = Color.White.copy(alpha = 0.15f),
            start = Offset(x.toFloat(), 0f),
            end = Offset(x + height, height),
            strokeWidth = 2.dp.toPx()
        )
    }
}
