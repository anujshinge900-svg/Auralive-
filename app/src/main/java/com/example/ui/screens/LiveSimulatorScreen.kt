package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.LiveStreamViewModel
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveSimulatorScreen(
    liveViewModel: LiveStreamViewModel,
    mainViewModel: MainViewModel,
    onEndLiveNavigateHome: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val config by liveViewModel.config.collectAsState()
    val isLive by liveViewModel.isLive.collectAsState()
    val elapsedSeconds by liveViewModel.elapsedSeconds.collectAsState()
    val currentViewers by liveViewModel.currentViewers.collectAsState()
    val peakViewers by liveViewModel.peakViewers.collectAsState()
    val likeCount by liveViewModel.likeCount.collectAsState()
    val chatMessages by liveViewModel.chatMessages.collectAsState()
    val floatingReactions by liveViewModel.floatingReactions.collectAsState()
    val activeGiftBanner by liveViewModel.activeGiftBanner.collectAsState()
    val isCameraFront by liveViewModel.isCameraFront.collectAsState()
    val isMuted by liveViewModel.isMuted.collectAsState()
    val isFlashOn by liveViewModel.isFlashOn.collectAsState()
    val isRecording by liveViewModel.isRecording.collectAsState()
    val streamSummary by liveViewModel.streamFinishedSummary.collectAsState()

    val customCategories by mainViewModel.customCategories.collectAsState()
    val allCustomComments by mainViewModel.allCustomComments.collectAsState()

    var showAudienceControlsSheet by remember { mutableStateOf(false) }
    var showCustomCommentsDrawer by remember { mutableStateOf(false) }
    var showGiftSelectorSheet by remember { mutableStateOf(false) }
    var showSpeechDialog by remember { mutableStateOf(false) }
    var speechInputText by remember { mutableStateOf("") }
    var showEndConfirmDialog by remember { mutableStateOf(false) }

    val chatListState = rememberLazyListState()

    // Auto-scroll chat to latest message
    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) {
            chatListState.animateScrollToItem(chatMessages.size - 1)
        }
    }

    // Speech-To-Text Launcher for Android Speech Recognition
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                liveViewModel.handleSpokenSpeech(spoken)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        // Tap anywhere on screen to like!
                        liveViewModel.triggerLike()
                    },
                    onDoubleTap = {
                        repeat(3) { liveViewModel.triggerLike() }
                    }
                )
            }
    ) {
        // 1. Camera / Video surface
        CameraStreamSurface(
            cameraMode = config.cameraMode,
            isCameraFront = isCameraFront,
            isLive = isLive,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Floating Reactions Canvas (particles rising up right side)
        FloatingReactionCanvas(
            reactions = floatingReactions,
            modifier = Modifier.fillMaxSize()
        )

        // 3. Top Overlay Bar: LIVE pill, Viewer counter, Timer, and Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 42.dp, start = 12.dp, end = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: LIVE badge & Viewer counter
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OrganicViewerBadge(viewersCount = currentViewers)
                    Spacer(modifier = Modifier.width(8.dp))

                    // Timer Pill
                    val minutes = elapsedSeconds / 60
                    val seconds = elapsedSeconds % 60
                    Box(
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.50f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = String.format("%02d:%02d", minutes, seconds),
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (isRecording) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFEF4444).copy(alpha = 0.8f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text("REC", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }

                // Right: Quick Live Controls & End Button
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { liveViewModel.switchCamera() },
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                    ) {
                        Icon(imageVector = Icons.Default.FlipCameraAndroid, contentDescription = "Flip", tint = Color.White, modifier = Modifier.size(18.dp))
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(
                        onClick = { liveViewModel.toggleMute() },
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                            contentDescription = "Mic",
                            tint = if (isMuted) Color(0xFFEF4444) else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(
                        onClick = { showAudienceControlsSheet = true },
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                    ) {
                        Icon(imageVector = Icons.Default.Tune, contentDescription = "Tuning", tint = AuraSecondary, modifier = Modifier.size(18.dp))
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // End Live Button
                    Button(
                        onClick = { showEndConfirmDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp).testTag("end_live_button")
                    ) {
                        Text("End", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Gift Combo Banner announcement
            Spacer(modifier = Modifier.height(10.dp))
            GiftAnnouncementBanner(bannerData = activeGiftBanner)
        }

        // 4. Floating Like Counter on Right
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(Color(0xFFFF2A85), Color(0xFFE040FB)))
                        )
                        .clickable { liveViewModel.triggerLike() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "💖", fontSize = 22.sp)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatNumber(likeCount),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 5. Bottom Overlay: Chat Feed & Controls Dock
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 18.dp)
        ) {
            // Live Chat Feed (occupies lower-left quadrant)
            LazyColumn(
                state = chatListState,
                modifier = Modifier
                    .fillMaxWidth(0.82f)
                    .height(230.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                items(chatMessages, key = { it.id }) { msg ->
                    ChatCommentBubble(message = msg)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Action Bar: Mic speech-to-text, Custom comments drawer, Gifts, Recording
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Speech to AI audience button
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black.copy(alpha = 0.55f))
                        .border(1.dp, AuraCardBorder, RoundedCornerShape(20.dp))
                        .clickable {
                            try {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to your simulated live audience...")
                                }
                                speechLauncher.launch(intent)
                            } catch (e: Exception) {
                                showSpeechDialog = true
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "🎙️", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Speak to Chat...",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Custom Comments trigger drawer button
                    IconButton(
                        onClick = { showCustomCommentsDrawer = true },
                        modifier = Modifier
                            .size(42.dp)
                            .background(Color.Black.copy(alpha = 0.55f), CircleShape)
                            .border(1.dp, AuraCardBorder, CircleShape)
                    ) {
                        Text(text = "💬", fontSize = 18.sp)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Simulate Gift button
                    IconButton(
                        onClick = { showGiftSelectorSheet = true },
                        modifier = Modifier
                            .size(42.dp)
                            .background(Color.Black.copy(alpha = 0.55f), CircleShape)
                            .border(1.dp, AuraCardBorder, CircleShape)
                    ) {
                        Text(text = "🎁", fontSize = 18.sp)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Recording toggle
                    IconButton(
                        onClick = { liveViewModel.toggleRecording() },
                        modifier = Modifier
                            .size(42.dp)
                            .background(if (isRecording) Color(0xFFEF4444).copy(alpha = 0.8f) else Color.Black.copy(alpha = 0.55f), CircleShape)
                            .border(1.dp, AuraCardBorder, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FiberManualRecord,
                            contentDescription = "Record",
                            tint = if (isRecording) Color.White else Color.Red,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    // Bottom Sheet: Audience Tuning Mid-Stream
    if (showAudienceControlsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAudienceControlsSheet = false },
            containerColor = AuraCardBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Live Audience Tuning",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                AudienceCurveGraph(currentCount = currentViewers, targetCount = config.targetViewerCount)

                Text("Audience Tone", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AudienceTone.values()) { t ->
                        PillOption(
                            text = t.displayName,
                            selected = config.audienceTone == t,
                            onClick = {
                                liveViewModel.updateConfig(config.copy(audienceTone = t))
                            }
                        )
                    }
                }

                Text("Chat Speed", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CommentFrequency.values().forEach { freq ->
                        Box(modifier = Modifier.weight(1f)) {
                            PillOption(
                                text = freq.displayName,
                                selected = config.commentFrequency == freq,
                                onClick = { liveViewModel.updateConfig(config.copy(commentFrequency = freq)) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Bottom Sheet: Custom Comments Burst Trigger
    if (showCustomCommentsDrawer) {
        ModalBottomSheet(
            onDismissRequest = { showCustomCommentsDrawer = false },
            containerColor = AuraCardBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "Trigger Custom Comments",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Tap a category or comment to inject it into live chat immediately",
                    color = AuraTextMuted,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text("Burst by Category:", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(customCategories) { category ->
                        Button(
                            onClick = {
                                liveViewModel.triggerCategoryBurst(category, allCustomComments)
                                showCustomCommentsDrawer = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AuraCardSurface),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("⚡ ${category.name}", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text("Individual Comment Triggers:", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.height(200.dp)) {
                    items(allCustomComments) { comment ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(AuraCardSurface)
                                .clickable {
                                    liveViewModel.triggerCustomComment(comment)
                                    showCustomCommentsDrawer = false
                                }
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(comment.text, color = Color.White, fontSize = 13.sp)
                                Text("by @${comment.authorName}", color = AuraTextMuted, fontSize = 11.sp)
                            }
                            Text("Send ▶", color = AuraSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }
    }

    // Bottom Sheet: Gift Simulator
    if (showGiftSelectorSheet) {
        ModalBottomSheet(
            onDismissRequest = { showGiftSelectorSheet = false },
            containerColor = AuraCardBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "Simulate Viewer Gift Drop",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Select a fictional gift to drop into your stream",
                    color = AuraTextMuted,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    GiftItem.ALL.forEach { gift ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(AuraCardSurface)
                                .clickable {
                                    liveViewModel.sendViewerGift(gift)
                                    showGiftSelectorSheet = false
                                }
                                .padding(12.dp)
                        ) {
                            Text(text = gift.emoji, fontSize = 32.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = gift.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(text = "+${gift.coinValue}🪙", color = AuraGold, fontSize = 11.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Speech-To-Text fallback text input dialog (for emulators or when speech recognition intent is unavailable)
    if (showSpeechDialog) {
        AlertDialog(
            onDismissRequest = { showSpeechDialog = false },
            title = { Text("Speak or Type to Audience") },
            text = {
                Column {
                    Text(
                        text = "Say something in your stream (e.g., 'Just finished college today' or 'What should I eat for dinner?') and virtual viewers will react!",
                        fontSize = 12.sp,
                        color = AuraTextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = speechInputText,
                        onValueChange = { speechInputText = it },
                        placeholder = { Text("What did you just say on stream?") },
                        singleLine = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (speechInputText.isNotBlank()) {
                            liveViewModel.handleSpokenSpeech(speechInputText)
                            speechInputText = ""
                        }
                        showSpeechDialog = false
                    }
                ) {
                    Text("Broadcast Voice Context")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSpeechDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // End Live Confirmation Dialog
    if (showEndConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showEndConfirmDialog = false },
            title = { Text("End Live Stream?") },
            text = {
                Text("Your session statistics will be finalized and saved to your studio library.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showEndConfirmDialog = false
                        liveViewModel.endStream { summary ->
                            // Handled by streamFinishedSummary below
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("End Stream Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEndConfirmDialog = false }) {
                    Text("Stay Live")
                }
            }
        )
    }

    // Post-Stream Summary Dialog
    if (streamSummary != null) {
        val s = streamSummary!!
        AlertDialog(
            onDismissRequest = { /* Require user action */ },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🎉 Stream Finished!")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Great rehearsal! Here is how your AI virtual audience engaged:",
                        fontSize = 13.sp,
                        color = AuraTextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("⏱️ Duration: ${s.durationSeconds / 60}m ${s.durationSeconds % 60}s", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("👁️ Peak Viewers: ${formatNumber(s.peakViewers)}", color = AuraSecondary, fontWeight = FontWeight.Bold)
                    Text("💖 Total Likes: ${formatNumber(s.totalLikes)}", color = AuraPrimary, fontWeight = FontWeight.Bold)
                    Text("🎁 Gifts Received: ${s.totalGifts}", color = AuraTertiary, fontWeight = FontWeight.Bold)
                    Text("🪙 Coins Earned: +${s.coinsEarned}", color = AuraGold, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Saved to 'Saved Sessions' library automatically.", color = AuraTextMuted, fontSize = 11.sp)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onEndLiveNavigateHome()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AuraPrimary)
                ) {
                    Text("Return to Studio Dashboard")
                }
            }
        )
    }
}
