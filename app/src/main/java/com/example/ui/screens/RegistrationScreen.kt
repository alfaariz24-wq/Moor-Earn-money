package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Loyalty
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.BlueAccent
import com.example.ui.theme.BlueDark
import com.example.ui.theme.BlueLight
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightCardBorder
import com.example.ui.theme.MidnightElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

data class CountryDialCode(val name: String, val code: String, val flag: String)

val PopularCountries = listOf(
    CountryDialCode("United States", "+1", "🇺🇸"),
    CountryDialCode("United Kingdom", "+44", "🇬🇧"),
    CountryDialCode("India", "+91", "🇮🇳"),
    CountryDialCode("Nigeria", "+234", "🇳🇬"),
    CountryDialCode("Kenya", "+254", "🇰🇪"),
    CountryDialCode("Philippines", "+63", "🇵🇭"),
    CountryDialCode("Pakistan", "+92", "🇵🇰"),
    CountryDialCode("Bangladesh", "+880", "🇧🇩"),
    CountryDialCode("Indonesia", "+62", "🇮🇩"),
    CountryDialCode("Brazil", "+55", "🇧🇷"),
    CountryDialCode("South Africa", "+27", "🇿🇦"),
    CountryDialCode("Canada", "+1", "🇨🇦"),
    CountryDialCode("Germany", "+49", "🇩🇪"),
    CountryDialCode("France", "+33", "🇫🇷"),
    CountryDialCode("United Arab Emirates", "+971", "🇦🇪"),
    CountryDialCode("Saudi Arabia", "+966", "🇸🇦"),
    CountryDialCode("Ghana", "+233", "🇬🇭"),
    CountryDialCode("Uganda", "+256", "🇺🇬"),
    CountryDialCode("Tanzania", "+255", "🇹🇿"),
    CountryDialCode("Mexico", "+52", "🇲🇽"),
    CountryDialCode("Australia", "+61", "🇦🇺")
)

@Composable
fun RegistrationScreen(
    isLoading: Boolean,
    onRegister: (fullName: String, gmail: String, phoneNumber: String, countryCode: String, referralCode: String) -> Unit,
    onLogin: (gmail: String, phoneNumber: String, countryCode: String) -> Unit
) {
    var isSignUpMode by remember { mutableStateOf(true) }
    var fullName by remember { mutableStateOf("") }
    var gmail by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var selectedCountry by remember { mutableStateOf(PopularCountries[0]) }
    var referralCode by remember { mutableStateOf("") }
    var termsAccepted by remember { mutableStateOf(true) }
    var showCountryPicker by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Validation helpers
    val isGmailValid = remember(gmail) {
        val clean = gmail.trim().lowercase()
        clean.contains("@") && clean.endsWith("@gmail.com") && clean.length >= 11
    }

    val isPhoneValid = remember(phoneNumber) {
        val digits = phoneNumber.filter { it.isDigit() }
        digits.length >= 7
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Logo & Header Brand
            Surface(
                shape = CircleShape,
                color = BluePrimary.copy(alpha = 0.2f),
                border = BorderStroke(2.dp, Brush.linearGradient(listOf(BluePrimary, CyanAccent))),
                modifier = Modifier.size(80.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Moor:Earn Logo",
                        tint = CyanAccent,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Moor:Earn",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                letterSpacing = 1.sp
            )

            Text(
                text = if (isSignUpMode) "Register with Gmail & Phone Number" else "Sign In to Your Earning Account",
                style = MaterialTheme.typography.titleSmall,
                color = BlueLight,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )

            Text(
                text = "Fast payouts directly to Phone, Binance, PayPal & Mastercard",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 2.dp, bottom = 18.dp)
            )

            // Welcome Bonus Box
            if (isSignUpMode) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 18.dp)
                        .testTag("welcome_bonus_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                    border = BorderStroke(1.dp, Brush.linearGradient(listOf(BluePrimary, CyanAccent)))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Stars,
                                    contentDescription = null,
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "FREE SIGNUP WELCOME PACK",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = GoldLight,
                                    letterSpacing = 1.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "🎁 $5.00 Bonus Cash + 🎟️ 10 Free Scratch Tickets",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Mode Selector Tabs (Sign Up vs Sign In)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp)),
                color = MidnightSurface,
                border = BorderStroke(1.dp, MidnightCardBorder)
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                isSignUpMode = true
                                errorMessage = null
                            }
                            .testTag("tab_signup"),
                        color = if (isSignUpMode) BluePrimary else Color.Transparent
                    ) {
                        Text(
                            text = "New Registration",
                            modifier = Modifier.padding(vertical = 10.dp),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            color = if (isSignUpMode) Color.White else TextSecondary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                isSignUpMode = false
                                errorMessage = null
                            }
                            .testTag("tab_signin"),
                        color = if (!isSignUpMode) BluePrimary else Color.Transparent
                    ) {
                        Text(
                            text = "Existing Sign In",
                            modifier = Modifier.padding(vertical = 10.dp),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            color = if (!isSignUpMode) Color.White else TextSecondary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Registration Card Form
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("registration_form_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                border = BorderStroke(1.dp, MidnightCardBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {

                    // Full Name (Only for signup)
                    if (isSignUpMode) {
                        Text(
                            text = "Full Name",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.LightGray,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            placeholder = { Text("e.g. Alex Johnson", color = Color.Gray) },
                            leadingIcon = {
                                Icon(Icons.Default.Person, contentDescription = null, tint = BlueLight)
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reg_input_name"),
                            colors = regTextFieldColors(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    // Gmail Input Field
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Gmail Address *",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.LightGray,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (isGmailValid) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "Valid Gmail",
                                    color = EmeraldPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = gmail,
                        onValueChange = {
                            gmail = it
                            errorMessage = null
                        },
                        placeholder = { Text("yourname@gmail.com", color = Color.Gray) },
                        leadingIcon = {
                            Icon(Icons.Default.Email, contentDescription = null, tint = BlueLight)
                        },
                        trailingIcon = {
                            if (isGmailValid) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = EmeraldPrimary)
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_input_gmail"),
                        colors = regTextFieldColors(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Quick "@gmail.com" chip if user hasn't typed it
                    if (!gmail.contains("@") && gmail.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = BluePrimary.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, BlueLight.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .clickable {
                                        gmail = "${gmail.trim()}@gmail.com"
                                    }
                                    .testTag("chip_add_gmail_domain")
                            ) {
                                Text(
                                    text = "+ @gmail.com",
                                    color = BlueLight,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Phone Number with Country Code Picker
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Phone Number *",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.LightGray,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (isPhoneValid) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "Valid Phone",
                                    color = EmeraldPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Country Code Selector Button
                        Surface(
                            modifier = Modifier
                                .height(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showCountryPicker = true }
                                .testTag("reg_country_code_selector"),
                            color = MidnightElevated,
                            border = BorderStroke(1.dp, MidnightCardBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(selectedCountry.flag, fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    selectedCountry.code,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Icon(
                                    Icons.Default.ArrowDropDown,
                                    contentDescription = "Select country",
                                    tint = Color.LightGray
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Phone Number Input
                        OutlinedTextField(
                            value = phoneNumber,
                            onValueChange = {
                                phoneNumber = it.filter { ch -> ch.isDigit() || ch == ' ' || ch == '-' }
                                errorMessage = null
                            },
                            placeholder = { Text("712 345 6789", color = Color.Gray) },
                            leadingIcon = {
                                Icon(Icons.Default.Phone, contentDescription = null, tint = BlueLight)
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("reg_input_phone"),
                            colors = regTextFieldColors(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // Optional Referral Code for Sign Up
                    if (isSignUpMode) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Referral / Invite Code (Optional)",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.LightGray,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = referralCode,
                            onValueChange = { referralCode = it.uppercase() },
                            placeholder = { Text("e.g. MOOREARN888 (+$1.00 Bonus)", color = Color.Gray) },
                            leadingIcon = {
                                Icon(Icons.Default.Loyalty, contentDescription = null, tint = GoldPrimary)
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reg_input_referral"),
                            colors = regTextFieldColors(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // Terms Checkbox
                    if (isSignUpMode) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = termsAccepted,
                                onCheckedChange = { termsAccepted = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = BluePrimary,
                                    uncheckedColor = Color.Gray,
                                    checkmarkColor = Color.White
                                ),
                                modifier = Modifier.testTag("reg_terms_checkbox")
                            )
                            Text(
                                text = "I confirm my Gmail and Phone Number are accurate for daily earning cashouts.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    // Error Message Banner
                    errorMessage?.let { error ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF4A1515),
                            border = BorderStroke(1.dp, Color(0xFFFF5252)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "⚠️ $error",
                                color = Color(0xFFFF8A80),
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Submit Button
                    Button(
                        onClick = {
                            if (!isGmailValid) {
                                errorMessage = "Please enter a valid Gmail address ending with @gmail.com"
                                return@Button
                            }
                            if (!isPhoneValid) {
                                errorMessage = "Please enter a valid phone number (min 7 digits)"
                                return@Button
                            }
                            if (isSignUpMode && !termsAccepted) {
                                errorMessage = "Please agree to the earning withdrawal rules"
                                return@Button
                            }

                            if (isSignUpMode) {
                                onRegister(fullName, gmail, phoneNumber, selectedCountry.code, referralCode)
                            } else {
                                onLogin(gmail, phoneNumber, selectedCountry.code)
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("reg_submit_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White,
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    if (isSignUpMode) Icons.Default.AutoAwesome else Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isSignUpMode) "Register & Claim $5.00 Bonus" else "Sign In with Gmail & Phone",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Trust & Security Guarantees
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Security,
                    contentDescription = null,
                    tint = CyanAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "End-to-End Encrypted • Verified Earning Account",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Country Dial Code Picker Dialog
        if (showCountryPicker) {
            CountryPickerDialog(
                countries = PopularCountries,
                selectedCountry = selectedCountry,
                onSelectCountry = {
                    selectedCountry = it
                    showCountryPicker = false
                },
                onDismiss = { showCountryPicker = false }
            )
        }
    }
}

@Composable
fun CountryPickerDialog(
    countries: List<CountryDialCode>,
    selectedCountry: CountryDialCode,
    onSelectCountry: (CountryDialCode) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filtered = countries.filter {
        it.name.contains(searchQuery, ignoreCase = true) || it.code.contains(searchQuery)
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(480.dp)
                .testTag("country_picker_dialog"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
            border = BorderStroke(1.dp, BluePrimary.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Select Country Code",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search country...", color = Color.Gray) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp)
                        .testTag("country_search_input"),
                    colors = regTextFieldColors(),
                    shape = RoundedCornerShape(10.dp)
                )

                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(filtered) { country ->
                        val isSelected = country.code == selectedCountry.code && country.name == selectedCountry.name
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectCountry(country) }
                                .testTag("country_item_${country.code}"),
                            color = if (isSelected) BluePrimary.copy(alpha = 0.25f) else Color.Transparent,
                            border = if (isSelected) BorderStroke(1.dp, BlueLight) else null
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(country.flag, fontSize = 20.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        country.name,
                                        color = Color.White,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                                Text(
                                    country.code,
                                    color = BlueLight,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileDetailsDialog(
    fullName: String,
    gmail: String,
    phoneNumber: String,
    countryCode: String,
    referralCode: String,
    totalEarned: Double,
    totalWithdrawn: Double,
    onSaveProfile: (fullName: String, gmail: String, phoneNumber: String, countryCode: String) -> Unit,
    onLogout: () -> Unit,
    onDismiss: () -> Unit
) {
    var editName by remember { mutableStateOf(fullName) }
    var editGmail by remember { mutableStateOf(gmail) }
    var editPhone by remember { mutableStateOf(phoneNumber) }
    var isEditing by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("profile_details_dialog"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
            border = BorderStroke(1.dp, Brush.linearGradient(listOf(BluePrimary, CyanAccent)))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Account Profile",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.LightGray)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Avatar Icon
                Surface(
                    shape = CircleShape,
                    color = BluePrimary.copy(alpha = 0.25f),
                    border = BorderStroke(2.dp, BlueLight),
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.AccountCircle,
                            contentDescription = null,
                            tint = BlueLight,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = fullName.ifBlank { "Moor:Earn Member" },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = EmeraldPrimary.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f)),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text = "Verified Earner ✅",
                        color = EmeraldPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Stats Overview
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = MidnightElevated
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Total Earned", fontSize = 11.sp, color = TextSecondary)
                            Text(
                                "$${String.format("%.2f", totalEarned)}",
                                fontWeight = FontWeight.Bold,
                                color = GoldLight,
                                fontSize = 14.sp
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = MidnightElevated
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Withdrawn", fontSize = 11.sp, color = TextSecondary)
                            Text(
                                "$${String.format("%.2f", totalWithdrawn)}",
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Registered Credentials
                if (!isEditing) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MidnightElevated,
                        border = BorderStroke(1.dp, MidnightCardBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Email, contentDescription = null, tint = BlueLight, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Registered Gmail", fontSize = 10.sp, color = TextSecondary)
                                    Text(gmail, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                }
                            }

                            HorizontalDivider(color = MidnightCardBorder, modifier = Modifier.padding(vertical = 10.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Phone, contentDescription = null, tint = BlueLight, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Registered Phone Number", fontSize = 10.sp, color = TextSecondary)
                                    Text("$countryCode $phoneNumber", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                }
                            }

                            HorizontalDivider(color = MidnightCardBorder, modifier = Modifier.padding(vertical = 10.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Loyalty, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Your Referral Code", fontSize = 10.sp, color = TextSecondary)
                                    Text(referralCode, color = GoldLight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                } else {
                    // Edit Form
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Full Name", color = Color.LightGray) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = regTextFieldColors(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editGmail,
                        onValueChange = { editGmail = it },
                        label = { Text("Gmail (@gmail.com)", color = Color.LightGray) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = regTextFieldColors(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editPhone,
                        onValueChange = { editPhone = it },
                        label = { Text("Phone Number", color = Color.LightGray) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = regTextFieldColors(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Action Buttons
                if (!isEditing) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { isEditing = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_edit_profile"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MidnightElevated),
                            border = BorderStroke(1.dp, BlueLight)
                        ) {
                            Text("Edit Details", color = BlueLight, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onLogout,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_logout"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B151E))
                        ) {
                            Text("Switch / Log Out", color = Color(0xFFFF8A80), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { isEditing = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MidnightElevated)
                        ) {
                            Text("Cancel", color = Color.LightGray)
                        }

                        Button(
                            onClick = {
                                onSaveProfile(editName, editGmail, editPhone, countryCode)
                                isEditing = false
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                        ) {
                            Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun regTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = BlueLight,
    unfocusedBorderColor = MidnightCardBorder,
    focusedContainerColor = MidnightElevated,
    unfocusedContainerColor = MidnightElevated
)
