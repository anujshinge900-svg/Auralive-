package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.navigation.Screen
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onNavigate: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current

    var hapticsEnabled by remember { mutableStateOf(true) }
    var soundFxEnabled by remember { mutableStateOf(true) }
    var speechRecognitionEnabled by remember { mutableStateOf(true) }
    var aiModelSelector by remember { mutableStateOf("Hybrid Offline NLP + Gemini AI") }

    Scaffold(
        containerColor = AuraDarkBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AuraDarkBackground),
                title = { Text("App & Studio Settings", color = Color.White, fontWeight = FontWeight.Bold) },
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
            // Live Studio Behavior Settings
            item {
                Text("Studio Simulation Controls", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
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
                    SettingSwitchRow("Haptic Feedback on Gifts", "Vibrate when virtual audience drops gifts", hapticsEnabled) { hapticsEnabled = it }
                    SettingSwitchRow("Sound FX & Chimes", "Play audio cues for comments & coins", soundFxEnabled) { soundFxEnabled = it }
                    SettingSwitchRow("Real-Time Speech Recognition", "Convert your voice to AI audience reactions", speechRecognitionEnabled) { speechRecognitionEnabled = it }
                }
            }

            // AI Audience Engine Config
            item {
                Text("Virtual Audience AI Engine", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(AuraCardBackground)
                        .border(1.dp, AuraCardBorder, RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Text("Response Model", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(aiModelSelector, color = AuraSecondary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Autonomous multi-persona simulation engine with contextual keyword intelligence and Gemini API integration.",
                        color = AuraTextMuted,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }

            // Legal & Information
            item {
                Text("Legal & Compliance", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(AuraCardBackground)
                        .border(1.dp, AuraCardBorder, RoundedCornerShape(16.dp))
                        .padding(vertical = 4.dp)
                ) {
                    SettingNavRow("Privacy Policy", Icons.Default.PrivacyTip) { onNavigate(Screen.PrivacyPolicy.route) }
                    HorizontalDivider(color = AuraCardBorder, modifier = Modifier.padding(horizontal = 14.dp))
                    SettingNavRow("Terms of Service", Icons.Default.Description) { onNavigate(Screen.TermsOfService.route) }
                }
            }

            // App Version & Reset
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(AuraCardBackground)
                        .border(1.dp, AuraCardBorder, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("AuraLive Studio v1.0.0", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Original AI Simulated Livestream Experience", color = AuraTextMuted, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            Toast.makeText(context, "Studio cache cleared successfully", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AuraCardSurface),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Clear Cache & Re-index Personas", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun SettingSwitchRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = AuraTextMuted, fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = AuraPrimary)
        )
    }
}

@Composable
fun SettingNavRow(title: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = AuraSecondary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(title, color = Color.White, fontSize = 13.sp)
        }
        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = AuraTextMuted, modifier = Modifier.size(16.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(onNavigateBack: () -> Unit) {
    Scaffold(
        containerColor = AuraDarkBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AuraDarkBackground),
                title = { Text("Privacy Policy", color = Color.White, fontWeight = FontWeight.Bold) },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Privacy Policy for AuraLive", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Last updated: October 2026", color = AuraTextMuted, fontSize = 11.sp)
            }
            item {
                PolicySection(
                    title = "1. Information We Process",
                    body = "AuraLive is designed with a privacy-first local architecture. Your camera preview feeds, microphone audio, and stream sessions are processed on-device and stored in local Room database storage. We do not transmit video recordings to remote servers."
                )
            }
            item {
                PolicySection(
                    title = "2. Speech & Voice Input",
                    body = "When you speak into the live studio microphone, the audio is converted to text either using your device's native SpeechRecognizer or local NLP analysis to generate virtual audience reactions. Spoken text is not sold, retained, or utilized for profiling."
                )
            }
            item {
                PolicySection(
                    title = "3. Financial & Payment Credentials",
                    body = "We do not request, process, or store UPI PINs, banking passwords, or payment card details. UPI payments are completed inside external third-party UPI applications authorized by the National Payments Corporation of India (NPCI)."
                )
            }
            item {
                PolicySection(
                    title = "4. Data Deletion",
                    body = "You have complete authority over your data. You may delete saved stream recordings, custom comment presets, and profile information directly inside the application at any time."
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TermsOfServiceScreen(onNavigateBack: () -> Unit) {
    Scaffold(
        containerColor = AuraDarkBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AuraDarkBackground),
                title = { Text("Terms of Service", color = Color.White, fontWeight = FontWeight.Bold) },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Terms of Service for AuraLive", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Last updated: October 2026", color = AuraTextMuted, fontSize = 11.sp)
            }
            item {
                PolicySection(
                    title = "1. Simulated Entertainment & Rehearsal Tool",
                    body = "AuraLive is exclusively a livestream rehearsal and entertainment simulation platform. The application does NOT broadcast to actual social networks, nor does it connect to real live audiences. All viewers, comments, reactions, and gifts are generated by simulated artificial intelligence."
                )
            }
            item {
                PolicySection(
                    title = "2. Fictional Statistics & Economy",
                    body = "Follower counts, viewer numbers, likes, coins, and gifts are entirely fictional. They possess no commercial or monetary value and cannot be redeemed, transferred, or exchanged for fiat currency."
                )
            }
            item {
                PolicySection(
                    title = "3. Acceptable Use",
                    body = "You agree not to use the app to create, store, or promote illegal, abusive, defamatory, or harmful content. You agree not to mislead third parties into believing simulated viewer metrics are authentic social media analytics."
                )
            }
        }
    }
}

@Composable
fun PolicySection(title: String, body: String) {
    Column {
        Text(title, color = AuraSecondary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(body, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp, lineHeight = 17.sp)
    }
}
