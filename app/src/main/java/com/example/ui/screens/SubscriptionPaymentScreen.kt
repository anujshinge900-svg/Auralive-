package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.AuraLiveRepository
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.PaymentState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionPaymentScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val paymentState by viewModel.paymentState.collectAsState()

    var selectedPlan by remember { mutableStateOf("LIFETIME") } // "MONTHLY" or "LIFETIME"
    var transactionRefInput by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf<String?>(null) }

    val amount = if (selectedPlan == "LIFETIME") AuraLiveRepository.LIFETIME_PRICE_INR else AuraLiveRepository.MONTHLY_PRICE_INR
    val planLabel = if (selectedPlan == "LIFETIME") "Lifetime Studio Pro" else "Monthly Studio Pro"

    Scaffold(
        containerColor = AuraDarkBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AuraDarkBackground),
                title = { Text("Secure UPI Payment", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Plan Selector
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PlanSelectorButton(
                        title = "Monthly Plan",
                        price = "₹690/mo",
                        selected = selectedPlan == "MONTHLY",
                        modifier = Modifier.weight(1f),
                        onClick = { selectedPlan = "MONTHLY" }
                    )
                    PlanSelectorButton(
                        title = "Lifetime Plan",
                        price = "₹2,499",
                        selected = selectedPlan == "LIFETIME",
                        modifier = Modifier.weight(1f),
                        onClick = { selectedPlan = "LIFETIME" }
                    )
                }
            }

            // Payment Amount & Merchant Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(AuraCardBackground)
                        .border(1.dp, AuraCardBorder, RoundedCornerShape(20.dp))
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Total Payable Amount", color = AuraTextMuted, fontSize = 12.sp)
                    Text("₹${amount.toInt()}", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black)
                    Text(planLabel, color = AuraSecondary, fontSize = 13.sp, fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(16.dp))

                    // Simulated Clean UPI QR Code Graphic
                    UpiQrGraphic(modifier = Modifier.size(150.dp))

                    Spacer(modifier = Modifier.height(16.dp))

                    // Configurable UPI ID Box with copy
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(AuraCardSurface)
                            .border(1.dp, AuraCardBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Merchant UPI ID", color = AuraTextMuted, fontSize = 10.sp)
                            Text(
                                text = AuraLiveRepository.PAYMENT_UPI_ID.trim(),
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        IconButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("UPI ID", AuraLiveRepository.PAYMENT_UPI_ID.trim())
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "UPI ID copied to clipboard!", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy UPI ID", tint = AuraSecondary)
                        }
                    }
                }
            }

            // Step-by-Step Instructions
            item {
                Text("Verification Steps", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(AuraCardBackground)
                        .border(1.dp, AuraCardBorder, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InstructionStep(1, "Open any UPI App (GPay, PhonePe, Paytm, BHIM, Cred).")
                    InstructionStep(2, "Pay ₹${amount.toInt()} to UPI ID: ${AuraLiveRepository.PAYMENT_UPI_ID.trim()}.")
                    InstructionStep(3, "Copy the 12-digit UTR or Transaction Reference ID.")
                    InstructionStep(4, "Paste the Reference ID below to trigger server verification.")
                }
            }

            // Reference ID Input Form
            item {
                Text("Enter Transaction / Reference ID", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = transactionRefInput,
                    onValueChange = {
                        transactionRefInput = it
                        inputError = null
                    },
                    label = { Text("12-Digit UPI Ref / UTR ID") },
                    placeholder = { Text("e.g. 427918365012") },
                    singleLine = true,
                    isError = inputError != null,
                    supportingText = {
                        if (inputError != null) {
                            Text(inputError!!, color = Color(0xFFEF4444))
                        } else {
                            Text("Located on your UPI payment receipt screen", color = AuraTextMuted)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("transaction_id_input"),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Verification Button & Status
                when (val state = paymentState) {
                    is PaymentState.Verifying -> {
                        Button(
                            onClick = {},
                            enabled = false,
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Verifying with Payment Banking Rail...")
                        }
                    }

                    is PaymentState.Success -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF10B981).copy(alpha = 0.15f))
                                .border(1.dp, Color(0xFF10B981), RoundedCornerShape(14.dp))
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Payment Verified!", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(state.message, color = AuraTextSecondary, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = onNavigateBack,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                            ) {
                                Text("Return to Studio Dashboard", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    is PaymentState.Error -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFEF4444).copy(alpha = 0.15f))
                                .border(1.dp, Color(0xFFEF4444), RoundedCornerShape(14.dp))
                                .padding(14.dp)
                        ) {
                            Text("Verification Failed", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
                            Text(state.error, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { viewModel.resetPaymentState() },
                                colors = ButtonDefaults.buttonColors(containerColor = AuraCardSurface)
                            ) {
                                Text("Try Again", color = Color.White)
                            }
                        }
                    }

                    PaymentState.Idle -> {
                        Button(
                            onClick = {
                                if (transactionRefInput.trim().length < 8) {
                                    inputError = "Please enter a valid Transaction / UTR ID (at least 8 characters)."
                                } else {
                                    viewModel.submitUpiPayment(transactionRefInput, selectedPlan, amount)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("verify_payment_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AuraPrimary)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Verify Payment & Activate Entitlement", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            // Security note
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = AuraTextMuted, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Encrypted TLS verification. We never store bank passwords, OTPs, or UPI PINs.",
                        color = AuraTextMuted,
                        fontSize = 11.sp
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun PlanSelectorButton(
    title: String,
    price: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) AuraCardSurface else AuraCardBackground)
            .border(2.dp, if (selected) AuraPrimary else AuraCardBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(price, color = if (selected) AuraSecondary else Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
fun InstructionStep(number: Int, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(AuraPrimary.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Text(number.toString(), color = AuraPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(text, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp, lineHeight = 16.sp)
    }
}

@Composable
fun UpiQrGraphic(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = size.width / 11f
            val dotColor = Color.Black

            // Corner squares
            drawRoundRect(
                color = dotColor,
                topLeft = Offset(0f, 0f),
                size = Size(step * 3, step * 3),
                cornerRadius = CornerRadius(4f)
            )
            drawRoundRect(
                color = dotColor,
                topLeft = Offset(size.width - step * 3, 0f),
                size = Size(step * 3, step * 3),
                cornerRadius = CornerRadius(4f)
            )
            drawRoundRect(
                color = dotColor,
                topLeft = Offset(0f, size.height - step * 3),
                size = Size(step * 3, step * 3),
                cornerRadius = CornerRadius(4f)
            )

            // Inner finder patterns
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(step * 0.7f, step * 0.7f),
                size = Size(step * 1.6f, step * 1.6f),
                cornerRadius = CornerRadius(2f)
            )
            drawRoundRect(
                color = dotColor,
                topLeft = Offset(step * 1.1f, step * 1.1f),
                size = Size(step * 0.8f, step * 0.8f)
            )

            // Center UPI Symbol
            drawCircle(
                color = Color(0xFFFF2A85),
                radius = step * 1.2f,
                center = Offset(size.width / 2, size.height / 2)
            )
        }
        Text("UPI", color = Color.White, fontWeight = FontWeight.Black, fontSize = 10.sp)
    }
}
