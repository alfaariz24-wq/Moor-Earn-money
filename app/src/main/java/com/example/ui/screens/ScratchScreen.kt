package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.Lock
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.IconButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.entity.ScratchCardEntity
import com.example.data.local.entity.UserWalletEntity
import com.example.data.model.ScratchCardTier
import com.example.ui.components.InteractiveScratchCard
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MidnightCardBorder
import com.example.ui.theme.MidnightElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceVariant

@Composable
fun ScratchScreen(
    wallet: UserWalletEntity?,
    activeCards: List<ScratchCardEntity>,
    scratchedCards: List<ScratchCardEntity>,
    selectedCardId: Long?,
    onCardSelected: (Long) -> Unit,
    onScratchRevealed: (ScratchCardEntity) -> Unit,
    onBuyCard: (ScratchCardTier) -> Unit,
    onOpenSpin: () -> Unit,
    onOpenTasks: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showUnlockModal by remember { mutableStateOf(false) }

    val currentCard = activeCards.firstOrNull { it.id == selectedCardId }
        ?: activeCards.firstOrNull()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Quick Action Row: Spin Wheel & Free Tickets
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Lucky Spin Mini Banner
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onOpenSpin() }
                    .testTag("open_spin_wheel_banner"),
                color = MidnightSurface,
                border = BorderStroke(
                    1.dp,
                    Brush.linearGradient(listOf(com.example.ui.theme.BluePrimary, com.example.ui.theme.CyanAccent))
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFFF4081).copy(alpha = 0.2f),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Casino, contentDescription = null, tint = Color(0xFFFF4081), modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Lucky Wheel", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Spin for $ & cards", style = MaterialTheme.typography.labelSmall, color = GoldLight)
                    }
                }
            }

            // Earn More Tickets Banner
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onOpenTasks() }
                    .testTag("earn_tickets_banner"),
                color = MidnightSurface,
                border = BorderStroke(
                    1.dp,
                    Brush.linearGradient(listOf(com.example.ui.theme.CyanAccent, EmeraldPrimary))
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = EmeraldPrimary.copy(alpha = 0.2f),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Earn Tasks", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Get $ & Tickets", style = MaterialTheme.typography.labelSmall, color = Color(0xFF6EE7B7))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Main Scratch Card Display
        if (currentCard != null) {
            InteractiveScratchCard(
                card = currentCard,
                onRevealed = { onScratchRevealed(it) }
            )
        } else {
            // Empty State: All cards scratched -> Call to unlock
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .testTag("empty_scratch_cards_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(GoldPrimary, MidnightCardBorder)))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ConfirmationNumber,
                        contentDescription = null,
                        tint = GoldPrimary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No Scratch Cards Ready!",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Use your tickets or complete tasks to unlock more lucky scratch cards!",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.LightGray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { showUnlockModal = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                        modifier = Modifier.testTag("unlock_cards_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFF1E1400))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Unlock New Cards", fontWeight = FontWeight.Bold, color = Color(0xFF1E1400))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Cards Carousel Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Your Card Deck",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = GoldPrimary.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "${activeCards.size} ready",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = GoldLight,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Button(
                onClick = { showUnlockModal = true },
                colors = ButtonDefaults.buttonColors(containerColor = MidnightElevated),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag("add_card_deck_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Get Cards", color = GoldPrimary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Card Deck Horizontal List
        if (activeCards.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(activeCards, key = { it.id }) { card ->
                    val isSelected = currentCard?.id == card.id
                    DeckCardItem(
                        card = card,
                        isSelected = isSelected,
                        onClick = { onCardSelected(card.id) }
                    )
                }
            }
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MidnightSurfaceVariant
            ) {
                Text(
                    text = "Scratch tickets available: ${wallet?.scratchTickets ?: 0} 🎟️. Tap 'Get Cards' to unlock!",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.LightGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Scratch Stats Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
            border = BorderStroke(1.dp, MidnightCardBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "Cards Scratched", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${wallet?.totalCardsScratched ?: 0}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }

                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .width(1.dp)
                        .background(MidnightCardBorder)
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "Total Dollars Earned", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$${String.format("%.2f", wallet?.totalEarned ?: 0.0)}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF00E676)
                    )
                }

                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .width(1.dp)
                        .background(MidnightCardBorder)
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "Tickets Left", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${wallet?.scratchTickets ?: 0} 🎟️",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = GoldLight
                    )
                }
            }
        }
    }

    // Modal to unlock/buy scratch cards with tickets
    if (showUnlockModal) {
        UnlockCardTiersDialog(
            userTickets = wallet?.scratchTickets ?: 0,
            onBuyTier = { tier ->
                onBuyCard(tier)
                showUnlockModal = false
            },
            onDismiss = { showUnlockModal = false }
        )
    }
}

@Composable
private fun DeckCardItem(
    card: ScratchCardEntity,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(130.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .testTag("deck_card_${card.id}"),
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) MidnightElevated else MidnightSurface,
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.linearGradient(
                if (isSelected) listOf(Color(card.tier.themeColorHex), GoldPrimary)
                else listOf(MidnightCardBorder, Color.Transparent)
            ),
            width = if (isSelected) 2.dp else 1.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = card.matchSymbol, fontSize = 24.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = card.tier.title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1
            )
            Text(
                text = "Up to $${String.format("%.2f", card.tier.maxReward)}",
                style = MaterialTheme.typography.labelSmall,
                color = Color(card.tier.themeColorHex)
            )
        }
    }
}

@Composable
fun UnlockCardTiersDialog(
    userTickets: Int,
    onBuyTier: (ScratchCardTier) -> Unit,
    onDismiss: () -> Unit
) {
    val tiers = ScratchCardTier.entries.toList()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .testTag("unlock_tiers_dialog"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
            border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(GoldPrimary, EmeraldPrimary)))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "🎟️ Unlock Lucky Cards",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "You have $userTickets Scratch Tickets",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldLight
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.LightGray)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    tiers.forEach { tier ->
                        val canAfford = userTickets >= tier.ticketCost
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = canAfford) { onBuyTier(tier) },
                            color = MidnightElevated,
                            border = BorderStroke(
                                1.dp,
                                if (canAfford) Color(tier.themeColorHex).copy(alpha = 0.5f) else Color.DarkGray
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tier.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Prize: $${String.format("%.2f", tier.minReward)} - $${String.format("%.2f", tier.maxReward)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(tier.themeColorHex)
                                    )
                                }

                                Button(
                                    onClick = { onBuyTier(tier) },
                                    enabled = canAfford,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (tier.ticketCost == 0) EmeraldPrimary else GoldPrimary
                                    )
                                ) {
                                    Text(
                                        text = if (tier.ticketCost == 0) "FREE" else "${tier.ticketCost} 🎟️",
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1E1400)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
