package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.navigation.Screen
import com.example.ui.theme.*
import com.example.ui.viewmodel.LiveStreamViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StartLiveSetupScreen(
    liveViewModel: LiveStreamViewModel,
    onNavigateBack: () -> Unit,
    onStartLive: () -> Unit
) {
    val currentConfig by liveViewModel.config.collectAsState()

    var targetViewers by remember { mutableStateOf(currentConfig.targetViewerCount) }
    var arrivalSpeed by remember { mutableStateOf(currentConfig.arrivalSpeed) }
    var durationMinutes by remember { mutableStateOf(currentConfig.sessionDurationMinutes) }
    var tone by remember { mutableStateOf(currentConfig.audienceTone) }
    var commentFreq by remember { mutableStateOf(currentConfig.commentFrequency) }
    var cameraMode by remember { mutableStateOf(currentConfig.cameraMode) }

    var giftsEnabled by remember { mutableStateOf(currentConfig.giftsEnabled) }
    var donationsEnabled by remember { mutableStateOf(currentConfig.donationsEnabled) }
    var reactionsEnabled by remember { mutableStateOf(currentConfig.reactionsEnabled) }
    var aiMemoryEnabled by remember { mutableStateOf(currentConfig.aiMemoryEnabled) }
    var voiceInteractionEnabled by remember { mutableStateOf(currentConfig.voiceInteractionEnabled) }
    var customCommentsEnabled by remember { mutableStateOf(currentConfig.customCommentsEnabled) }
    var autoRepliesEnabled by remember { mutableStateOf(currentConfig.autoRepliesEnabled) }

    var customAudienceInput by remember { mutableStateOf("") }
    var showCustomAudienceDialog by remember { mutableStateOf(false) }

    val presetViewers = listOf(50, 100, 500, 1000, 5000, 10000, 50000, 100000)

    Scaffold(
        containerColor = AuraDarkBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AuraDarkBackground),
                title = { Text("Pre-Live Studio Setup", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                }
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AuraDarkBackground)
                    .padding(16.dp)
            ) {
                Button(
                    onClick = {
                        val configured = AudienceConfig(
                            targetViewerCount = targetViewers,
                            arrivalSpeed = arrivalSpeed,
                            sessionDurationMinutes = durationMinutes,
                            audienceTone = tone,
                            commentFrequency = commentFreq,
                            giftsEnabled = giftsEnabled,
                            donationsEnabled = donationsEnabled,
                            reactionsEnabled = reactionsEnabled,
                            aiMemoryEnabled = aiMemoryEnabled,
                            voiceInteractionEnabled = voiceInteractionEnabled,
                            customCommentsEnabled = customCommentsEnabled,
                            autoRepliesEnabled = autoRepliesEnabled,
                            cameraMode = cameraMode
                        )
                        liveViewModel.startStream(configured)
                        onStartLive()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("launch_live_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AuraPrimary)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "START SIMULATED LIVE STREAM",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Audience Size Selector
            item {
                SectionHeader("Simulated Audience Size", "Virtual viewer target count")
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    items(presetViewers) { count ->
                        val selected = targetViewers == count
                        val label = when {
                            count >= 1000 -> "${count / 1000}K"
                            else -> count.toString()
                        }
                        PillOption(
                            text = label,
                            selected = selected,
                            onClick = { targetViewers = count }
                        )
                    }
                    item {
                        PillOption(
                            text = "Custom...",
                            selected = !presetViewers.contains(targetViewers),
                            onClick = { showCustomAudienceDialog = true }
                        )
                    }
                }
            }

            // Arrival Speed
            item {
                SectionHeader("Viewer Arrival Speed", "How fast audience flows into live chat")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ArrivalSpeed.values().forEach { speed ->
                        Box(modifier = Modifier.weight(1f)) {
                            PillOption(
                                text = speed.displayName,
                                selected = arrivalSpeed == speed,
                                onClick = { arrivalSpeed = speed },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Audience Tone & Personality
            item {
                SectionHeader("Audience Personality Tone", tone.description)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    items(AudienceTone.values()) { t ->
                        PillOption(
                            text = t.displayName,
                            selected = tone == t,
                            onClick = { tone = t }
                        )
                    }
                }
            }

            // Comment Frequency
            item {
                SectionHeader("Comment Frequency", "Chat scroll speed")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CommentFrequency.values().forEach { freq ->
                        Box(modifier = Modifier.weight(1f)) {
                            PillOption(
                                text = freq.displayName,
                                selected = commentFreq == freq,
                                onClick = { commentFreq = freq },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Camera / Broadcast Mode
            item {
                SectionHeader("Camera & Video Source", "Select your stream video feed")
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(AuraCardBackground)
                        .border(1.dp, AuraCardBorder, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CameraMode.values().forEach { mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (cameraMode == mode) AuraCardSurface else Color.Transparent)
                                .clickable { cameraMode = mode }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = mode.displayName,
                                color = if (cameraMode == mode) AuraSecondary else Color.White,
                                fontSize = 14.sp,
                                fontWeight = if (cameraMode == mode) FontWeight.Bold else FontWeight.Normal
                            )
                            RadioButton(
                                selected = cameraMode == mode,
                                onClick = { cameraMode = mode },
                                colors = RadioButtonDefaults.colors(selectedColor = AuraSecondary)
                            )
                        }
                    }
                }
            }

            // Feature Controls Toggles
            item {
                SectionHeader("Interactive Simulation Features", "Enable/disable stream dynamics")
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(AuraCardBackground)
                        .border(1.dp, AuraCardBorder, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FeatureToggleRow("Virtual Gifts Simulation", "Simulated Hearts, Stars & Crowns", giftsEnabled) { giftsEnabled = it }
                    FeatureToggleRow("Floating Reactions", "Hearts and emojis float up screen", reactionsEnabled) { reactionsEnabled = it }
                    FeatureToggleRow("Voice & Speech Recognition", "AI reacts to what you speak", voiceInteractionEnabled) { voiceInteractionEnabled = it }
                    FeatureToggleRow("Custom Comments Drawer", "One-tap trigger pre-set bursts", customCommentsEnabled) { customCommentsEnabled = it }
                    FeatureToggleRow("Auto AI Replies", "Contextual chatbot replies to viewer questions", autoRepliesEnabled) { autoRepliesEnabled = it }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showCustomAudienceDialog) {
        AlertDialog(
            onDismissRequest = { showCustomAudienceDialog = false },
            title = { Text("Set Custom Audience Size") },
            text = {
                OutlinedTextField(
                    value = customAudienceInput,
                    onValueChange = { customAudienceInput = it.filter { char -> char.isDigit() } },
                    label = { Text("Number of Viewers") },
                    placeholder = { Text("e.g. 15000") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = customAudienceInput.toIntOrNull()
                        if (parsed != null && parsed > 0) {
                            targetViewers = parsed.coerceIn(10, 500000)
                        }
                        showCustomAudienceDialog = false
                    }
                ) {
                    Text("Apply")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomAudienceDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun SectionHeader(title: String, subtitle: String) {
    Column {
        Text(
            text = title,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = subtitle,
            color = AuraTextMuted,
            fontSize = 11.sp
        )
    }
}

@Composable
fun PillOption(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) AuraPrimary else AuraCardBackground)
            .border(1.dp, if (selected) AuraPrimary else AuraCardBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (selected) Color.White else AuraTextSecondary,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun FeatureToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(text = subtitle, color = AuraTextMuted, fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = AuraPrimary, checkedTrackColor = AuraPrimary.copy(alpha = 0.5f))
        )
    }
}
