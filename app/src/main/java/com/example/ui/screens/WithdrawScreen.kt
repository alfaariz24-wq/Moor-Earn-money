package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.CurrencyBitcoin
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.entity.UserWalletEntity
import com.example.data.local.entity.WithdrawalEntity
import com.example.data.model.WithdrawalMethod
import com.example.data.model.WithdrawalStatus
import com.example.ui.theme.BinanceColor
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MasterCardColor
import com.example.ui.theme.MasterCardSecondary
import com.example.ui.theme.MidnightCardBorder
import com.example.ui.theme.MidnightElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceVariant
import com.example.ui.theme.PayPalColor
import com.example.ui.theme.PhoneMobileColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun WithdrawScreen(
    wallet: UserWalletEntity?,
    isSubmitting: Boolean,
    lastSuccessWithdrawal: WithdrawalEntity?,
    onSubmitWithdrawal: (WithdrawalMethod, Double, String, String) -> Unit,
    onDismissReceipt: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedMethod by remember { mutableStateOf(WithdrawalMethod.PHONE) }
    var withdrawAmount by remember { mutableDoubleStateOf(10.0) }
    var customAmountText by remember { mutableStateOf("10.00") }

    // Phone / Mobile Form state
    var selectedCountryCode by remember { mutableStateOf("+1 (USA / Global)") }
    var selectedCarrier by remember { mutableStateOf("Mobile Money / MPesa") }
    var phoneNumber by remember { mutableStateOf("") }
    var phoneAccountName by remember { mutableStateOf("") }

    // Binance Form state
    var binanceNetwork by remember { mutableStateOf("USDT (TRC20)") }
    var binanceIdOrAddress by remember { mutableStateOf("") }
    var binanceNick by remember { mutableStateOf("") }

    // PayPal Form state
    var paypalEmail by remember { mutableStateOf("") }
    var paypalFullName by remember { mutableStateOf("") }

    // Mastercard Form state
    var mastercardName by remember { mutableStateOf("") }
    var mastercardNumber by remember { mutableStateOf("") }
    var mastercardExpiry by remember { mutableStateOf("") }
    var mastercardReceiptEmail by remember { mutableStateOf("") }

    val userBalance = wallet?.balance ?: 0.0
    val minLimit = selectedMethod.minLimit
    val hasEnoughBalance = userBalance >= minLimit && userBalance >= withdrawAmount

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Balance Header Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("withdraw_balance_card"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
            border = BorderStroke(
                1.dp,
                Brush.linearGradient(listOf(com.example.ui.theme.BluePrimary, com.example.ui.theme.CyanAccent))
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "AVAILABLE WITHDRAWABLE BALANCE",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = GoldLight,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$${String.format("%.2f", userBalance)}",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF00E676),
                    fontSize = 38.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Progress towards min cashout
                val progress = (userBalance / minLimit).toFloat().coerceIn(0f, 1f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (userBalance >= minLimit) "✅ Min Limit Met ($${minLimit.toInt()})" else "Progress to Min Cashout",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (userBalance >= minLimit) Color(0xFF00E676) else Color.LightGray
                    )
                    Text(
                        text = "$${String.format("%.2f", userBalance)} / $${String.format("%.2f", minLimit)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (userBalance >= minLimit) Color(0xFF00E676) else GoldPrimary,
                    trackColor = MidnightElevated
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Withdrawal Method Selector Tabs (4 methods)
        Text(
            text = "Select Payout Channel",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WithdrawMethodPill(
                method = WithdrawalMethod.PHONE,
                isSelected = selectedMethod == WithdrawalMethod.PHONE,
                brandColor = PhoneMobileColor,
                icon = Icons.Default.PhoneAndroid,
                label = "Phone",
                modifier = Modifier.weight(1f),
                onClick = { selectedMethod = WithdrawalMethod.PHONE }
            )
            WithdrawMethodPill(
                method = WithdrawalMethod.BINANCE,
                isSelected = selectedMethod == WithdrawalMethod.BINANCE,
                brandColor = BinanceColor,
                icon = Icons.Default.CurrencyBitcoin,
                label = "Binance",
                modifier = Modifier.weight(1f),
                onClick = { selectedMethod = WithdrawalMethod.BINANCE }
            )
            WithdrawMethodPill(
                method = WithdrawalMethod.PAYPAL,
                isSelected = selectedMethod == WithdrawalMethod.PAYPAL,
                brandColor = PayPalColor,
                icon = Icons.Default.Payment,
                label = "PayPal",
                modifier = Modifier.weight(1f),
                onClick = { selectedMethod = WithdrawalMethod.PAYPAL }
            )
            WithdrawMethodPill(
                method = WithdrawalMethod.MASTERCARD,
                isSelected = selectedMethod == WithdrawalMethod.MASTERCARD,
                brandColor = MasterCardColor,
                icon = Icons.Default.CreditCard,
                label = "Mastercard",
                modifier = Modifier.weight(1f),
                onClick = { selectedMethod = WithdrawalMethod.MASTERCARD }
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Method Specific Form Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("withdraw_form_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
            border = BorderStroke(1.dp, MidnightCardBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Method Header banner
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val methodColor = when (selectedMethod) {
                        WithdrawalMethod.PHONE -> PhoneMobileColor
                        WithdrawalMethod.BINANCE -> BinanceColor
                        WithdrawalMethod.PAYPAL -> PayPalColor
                        WithdrawalMethod.MASTERCARD -> MasterCardColor
                    }

                    Surface(
                        shape = CircleShape,
                        color = methodColor.copy(alpha = 0.2f),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = when (selectedMethod) {
                                    WithdrawalMethod.PHONE -> Icons.Default.PhoneAndroid
                                    WithdrawalMethod.BINANCE -> Icons.Default.CurrencyBitcoin
                                    WithdrawalMethod.PAYPAL -> Icons.Default.Payment
                                    WithdrawalMethod.MASTERCARD -> Icons.Default.CreditCard
                                },
                                contentDescription = null,
                                tint = methodColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = selectedMethod.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Min Payout: $${minLimit.toInt()}.00 • Processing: Instant - 1 Hour",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.LightGray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // METHOD 1: PHONE / MOBILE NUMBER
                if (selectedMethod == WithdrawalMethod.PHONE) {
                    Text("Carrier / Mobile Money Network", style = MaterialTheme.typography.labelMedium, color = Color.LightGray)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = selectedCarrier,
                        onValueChange = { selectedCarrier = it },
                        placeholder = { Text("e.g. MPesa / Mobile Money / CashApp") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("carrier_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = formTextFieldColors(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Recipient Mobile Phone Number", style = MaterialTheme.typography.labelMedium, color = Color.LightGray)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it },
                        placeholder = { Text("+1 (555) 019-2834 or Country Phone") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("phone_number_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = formTextFieldColors(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        leadingIcon = {
                            Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = PhoneMobileColor)
                        },
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Recipient Legal Full Name", style = MaterialTheme.typography.labelMedium, color = Color.LightGray)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = phoneAccountName,
                        onValueChange = { phoneAccountName = it },
                        placeholder = { Text("Full Legal Name on Mobile Account") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("phone_name_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = formTextFieldColors(),
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Color.LightGray)
                        },
                        singleLine = true
                    )
                }

                // METHOD 2: BINANCE
                if (selectedMethod == WithdrawalMethod.BINANCE) {
                    Text("Binance Transfer Network", style = MaterialTheme.typography.labelMedium, color = Color.LightGray)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("USDT (TRC20)", "USDT (BEP20)", "Binance Pay ID").forEach { net ->
                            val isSel = binanceNetwork == net
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { binanceNetwork = net },
                                color = if (isSel) BinanceColor.copy(alpha = 0.2f) else MidnightElevated,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSel) BinanceColor else MidnightCardBorder
                                )
                            ) {
                                Text(
                                    text = net,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSel) BinanceColor else Color.LightGray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Binance Pay ID / USDT Wallet Address", style = MaterialTheme.typography.labelMedium, color = Color.LightGray)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = binanceIdOrAddress,
                        onValueChange = { binanceIdOrAddress = it },
                        placeholder = { Text("e.g. 583920193 or T..." ) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("binance_address_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = formTextFieldColors(),
                        leadingIcon = {
                            Icon(Icons.Default.CurrencyBitcoin, contentDescription = null, tint = BinanceColor)
                        },
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Binance Account Nickname / Note", style = MaterialTheme.typography.labelMedium, color = Color.LightGray)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = binanceNick,
                        onValueChange = { binanceNick = it },
                        placeholder = { Text("e.g. TraderJack (Optional)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("binance_nick_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = formTextFieldColors(),
                        singleLine = true
                    )
                }

                // METHOD 3: PAYPAL
                if (selectedMethod == WithdrawalMethod.PAYPAL) {
                    Text("PayPal Account Email", style = MaterialTheme.typography.labelMedium, color = Color.LightGray)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = paypalEmail,
                        onValueChange = { paypalEmail = it },
                        placeholder = { Text("your.email@example.com") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("paypal_email_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = formTextFieldColors(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        leadingIcon = {
                            Icon(Icons.Default.Email, contentDescription = null, tint = PayPalColor)
                        },
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Account Holder Full Legal Name", style = MaterialTheme.typography.labelMedium, color = Color.LightGray)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = paypalFullName,
                        onValueChange = { paypalFullName = it },
                        placeholder = { Text("First and Last Legal Name") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("paypal_name_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = formTextFieldColors(),
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Color.LightGray)
                        },
                        singleLine = true
                    )
                }

                // METHOD 4: MASTERCARD
                if (selectedMethod == WithdrawalMethod.MASTERCARD) {
                    Text("Cardholder Full Name", style = MaterialTheme.typography.labelMedium, color = Color.LightGray)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = mastercardName,
                        onValueChange = { mastercardName = it },
                        placeholder = { Text("NAME ON MASTERCARD") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mastercard_name_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = formTextFieldColors(),
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = null, tint = MasterCardColor)
                        },
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("16-Digit Mastercard Number", style = MaterialTheme.typography.labelMedium, color = Color.LightGray)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = mastercardNumber,
                        onValueChange = {
                            val digits = it.filter { c -> c.isDigit() }.take(16)
                            mastercardNumber = digits.chunked(4).joinToString(" ")
                        },
                        placeholder = { Text("5412 7534 8901 2345") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mastercard_number_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = formTextFieldColors(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        leadingIcon = {
                            Icon(Icons.Default.CreditCard, contentDescription = null, tint = MasterCardColor)
                        },
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Expiry (MM/YY)", style = MaterialTheme.typography.labelMedium, color = Color.LightGray)
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = mastercardExpiry,
                                onValueChange = {
                                    val clean = it.filter { c -> c.isDigit() || c == '/' }.take(5)
                                    mastercardExpiry = clean
                                },
                                placeholder = { Text("12/28") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("mastercard_expiry_input"),
                                shape = RoundedCornerShape(12.dp),
                                colors = formTextFieldColors(),
                                singleLine = true
                            )
                        }

                        Column(modifier = Modifier.weight(1.5f)) {
                            Text("Delivery Email", style = MaterialTheme.typography.labelMedium, color = Color.LightGray)
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = mastercardReceiptEmail,
                                onValueChange = { mastercardReceiptEmail = it },
                                placeholder = { Text("For payout receipt") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("mastercard_email_input"),
                                shape = RoundedCornerShape(12.dp),
                                colors = formTextFieldColors(),
                                singleLine = true
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Payout Amount Preset Selector
        Text(
            text = "Select Payout Amount",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(10.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val presets = listOf(10.0, 25.0, 50.0, 100.0)
            presets.forEach { amt ->
                val isSelected = withdrawAmount == amt
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            withdrawAmount = amt
                            customAmountText = String.format("%.2f", amt)
                        }
                        .testTag("amount_preset_${amt.toInt()}"),
                    color = if (isSelected) GoldPrimary else MidnightSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) GoldPrimary else MidnightCardBorder
                    )
                ) {
                    Text(
                        text = "$${amt.toInt()}.00",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color(0xFF1E1400) else Color.White
                    )
                }
            }

            // Max balance button
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        if (userBalance > 0) {
                            withdrawAmount = userBalance
                            customAmountText = String.format("%.2f", userBalance)
                        }
                    }
                    .testTag("amount_preset_max"),
                color = if (withdrawAmount == userBalance && userBalance > 0) EmeraldPrimary else MidnightElevated,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    if (withdrawAmount == userBalance && userBalance > 0) EmeraldPrimary else MidnightCardBorder
                )
            ) {
                Text(
                    text = "Max ($${String.format("%.2f", userBalance)})",
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (withdrawAmount == userBalance && userBalance > 0) Color.White else EmeraldPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Payout Summary Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
            border = BorderStroke(1.dp, MidnightCardBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Requested Amount:", color = Color.LightGray, style = MaterialTheme.typography.bodyMedium)
                    Text("$${String.format("%.2f", withdrawAmount)}", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Gateway Transfer Fee:", color = Color.LightGray, style = MaterialTheme.typography.bodyMedium)
                    Text("$0.00 (FREE Promo)", color = Color(0xFF00E676), fontWeight = FontWeight.Bold)
                }
                androidx.compose.material3.HorizontalDivider(color = MidnightCardBorder, modifier = Modifier.padding(vertical = 4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Total Net Payout:", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = "$${String.format("%.2f", withdrawAmount)}",
                        color = Color(0xFF00E676),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Withdrawal Submit Action Button
        val isFormValid = when (selectedMethod) {
            WithdrawalMethod.PHONE -> phoneNumber.isNotBlank() && phoneAccountName.isNotBlank()
            WithdrawalMethod.BINANCE -> binanceIdOrAddress.isNotBlank()
            WithdrawalMethod.PAYPAL -> paypalEmail.contains("@") && paypalFullName.isNotBlank()
            WithdrawalMethod.MASTERCARD -> mastercardName.isNotBlank() && mastercardNumber.replace(" ", "").length >= 15
        }

        val canSubmit = hasEnoughBalance && isFormValid && !isSubmitting

        Button(
            onClick = {
                val (account, name) = when (selectedMethod) {
                    WithdrawalMethod.PHONE -> Pair("$selectedCarrier: $phoneNumber", phoneAccountName)
                    WithdrawalMethod.BINANCE -> Pair("$binanceNetwork: $binanceIdOrAddress", binanceNick.ifBlank { "Binance User" })
                    WithdrawalMethod.PAYPAL -> Pair(paypalEmail, paypalFullName)
                    WithdrawalMethod.MASTERCARD -> Pair("MC: $mastercardNumber (${mastercardExpiry})", mastercardName)
                }
                onSubmitWithdrawal(selectedMethod, withdrawAmount, account, name)
            },
            enabled = canSubmit,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("submit_withdrawal_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = EmeraldPrimary,
                disabledContainerColor = MidnightElevated
            )
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Processing Gateway Transfer...", color = Color.White, fontWeight = FontWeight.Bold)
            } else {
                Icon(Icons.Default.Security, contentDescription = null, tint = if (canSubmit) Color.White else Color.Gray)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (!hasEnoughBalance) "Insufficient Balance (Need $${minLimit.toInt()})"
                    else if (!isFormValid) "Fill All Required Fields"
                    else "Confirm & Withdraw $${String.format("%.2f", withdrawAmount)} 💵",
                    fontWeight = FontWeight.Bold,
                    color = if (canSubmit) Color.White else Color.Gray,
                    fontSize = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }

    // Withdrawal Success Digital Receipt Dialog
    if (lastSuccessWithdrawal != null) {
        WithdrawalReceiptDialog(
            withdrawal = lastSuccessWithdrawal,
            onDismiss = onDismissReceipt
        )
    }
}

@Composable
private fun WithdrawMethodPill(
    method: WithdrawalMethod,
    isSelected: Boolean,
    brandColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .testTag("method_tab_${method.name.lowercase()}"),
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) brandColor.copy(alpha = 0.2f) else MidnightSurface,
        border = BorderStroke(
            if (isSelected) 2.dp else 1.dp,
            if (isSelected) brandColor else MidnightCardBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) brandColor else Color.LightGray,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) Color.White else Color.LightGray,
                maxLines = 1
            )
        }
    }
}

@Composable
fun WithdrawalReceiptDialog(
    withdrawal: WithdrawalEntity,
    onDismiss: () -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    var isCopied by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .testTag("withdrawal_receipt_dialog"),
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
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF10B981).copy(alpha = 0.2f),
                    modifier = Modifier.size(60.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF00E676), modifier = Modifier.size(36.dp))
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Withdrawal Submitted! 🎉",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text(
                    text = "Your funds are on the way!",
                    style = MaterialTheme.typography.bodySmall,
                    color = GoldLight
                )

                Spacer(modifier = Modifier.height(18.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MidnightElevated
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReceiptRow("Amount", "$${String.format("%.2f", withdrawal.amount)} USD", Color(0xFF00E676))
                        ReceiptRow("Method", withdrawal.method.displayName, Color.White)
                        ReceiptRow("Destination", withdrawal.destinationAccount, Color.LightGray)
                        ReceiptRow("Account Name", withdrawal.accountName, Color.White)
                        ReceiptRow("Status", "🟢 Processing Transfer", Color(0xFF10B981))
                        ReceiptRow(
                            "Date",
                            SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(withdrawal.timestamp)),
                            Color.LightGray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // TX Hash copyable row
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = MidnightSurfaceVariant
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Transaction Reference", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Text(withdrawal.txHash, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = GoldLight)
                        }
                        IconButton(onClick = {
                            clipboardManager.setText(AnnotatedString(withdrawal.txHash))
                            isCopied = true
                        }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy TX", tint = if (isCopied) EmeraldPrimary else Color.LightGray, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("dismiss_receipt_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Done & Return to Wallet", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = valueColor, maxLines = 1)
    }
}

@Composable
private fun formTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = com.example.ui.theme.BlueLight,
    unfocusedBorderColor = MidnightCardBorder,
    focusedContainerColor = MidnightElevated,
    unfocusedContainerColor = MidnightElevated
)
