package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SavedSessionEntity
import com.example.ui.components.formatNumber
import com.example.ui.navigation.Screen
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatorToolsScreen(
    onNavigate: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    var goalTitle by remember { mutableStateOf("Subscribers Goal") }
    var goalTarget by remember { mutableStateOf(500) }
    var goalCurrent by remember { mutableStateOf(340) }

    var pollQuestion by remember { mutableStateOf("What should we stream next?") }
    var pollVotesA by remember { mutableStateOf(84) }
    var pollVotesB by remember { mutableStateOf(52) }

    Scaffold(
        containerColor = AuraDarkBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AuraDarkBackground),
                title = { Text("Creator Studio Suite", color = Color.White, fontWeight = FontWeight.Bold) },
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
            // Quick tool links
            item {
                Text("Core Rehearsal Modules", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActionTile(
                        title = "Custom Comments",
                        subtitle = "Manage chat triggers",
                        icon = Icons.Default.ChatBubble,
                        tint = AuraPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.CustomComments.route) }
                    )
                    ActionTile(
                        title = "Audience Tuning",
                        subtitle = "Personalities & count",
                        icon = Icons.Default.Tune,
                        tint = AuraSecondary,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.AudienceControls.route) }
                    )
                }
            }

            // Stream Goal Simulator Widget
            item {
                Text("Stream Goal Overlay Simulator", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(AuraCardBackground)
                        .border(1.dp, AuraCardBorder, RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(goalTitle, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("$goalCurrent / $goalTarget", color = AuraGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { (goalCurrent.toFloat() / goalTarget.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                        color = AuraGold,
                        trackColor = AuraCardSurface
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = { goalCurrent = (goalCurrent + 10).coerceAtMost(goalTarget) },
                            colors = ButtonDefaults.buttonColors(containerColor = AuraCardSurface),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("+10 Progress ✨", fontSize = 12.sp, color = Color.White)
                        }
                    }
                }
            }

            // Simulated Live Poll Widget
            item {
                Text("Simulated Audience Polls", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(AuraCardBackground)
                        .border(1.dp, AuraCardBorder, RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Text(pollQuestion, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    val total = pollVotesA + pollVotesB
                    val pctA = if (total > 0) (pollVotesA * 100) / total else 50
                    val pctB = 100 - pctA

                    PollOptionBar("A. Gaming Stream (Valorant / GTA)", "$pctA%", pollVotesA, AuraPrimary) {
                        pollVotesA += 5
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    PollOptionBar("B. Q&A & Story Time Session", "$pctB%", pollVotesB, AuraSecondary) {
                        pollVotesB += 5
                    }
                }
            }

            // Rehearsal Guidance Tips
            item {
                Text("Livestream Rehearsal Tips", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(AuraCardBackground)
                        .border(1.dp, AuraCardBorder, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TipItem("💡 Maintain Eye Contact", "Look directly into the camera lens, not down at the screen, to create genuine connection with viewers.")
                    TipItem("🎯 Speak Confidently", "Virtual viewers respond positively to continuous banter. Try narrating your thoughts aloud.")
                    TipItem("⚡ Acknowledge Virtual Chat", "Practice calling out virtual usernames like 'Thanks @pixel_queen for the heart!' to master real live interaction.")
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun PollOptionBar(title: String, percentage: String, votes: Int, tint: Color, onVote: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(AuraCardSurface)
            .clickable(onClick = onVote)
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, color = Color.White, fontSize = 13.sp)
            Text(percentage, color = tint, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text("$votes virtual votes", color = AuraTextMuted, fontSize = 11.sp)
    }
}

@Composable
fun TipItem(title: String, body: String) {
    Column {
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(body, color = AuraTextSecondary, fontSize = 12.sp, lineHeight = 16.sp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedSessionsScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val savedSessions by viewModel.savedSessions.collectAsState()
    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()) }

    Scaffold(
        containerColor = AuraDarkBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AuraDarkBackground),
                title = { Text("Saved Rehearsals & Lives", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                }
            )
        }
    ) { innerPadding ->
        if (savedSessions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "📹", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No Saved Sessions Yet", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text("Start your first simulated live broadcast to save recordings!", color = AuraTextMuted, fontSize = 13.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(
                        text = "Recorded Rehearsal History (${savedSessions.size})",
                        color = AuraTextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                items(savedSessions, key = { it.id }) { session ->
                    SavedSessionCard(
                        session = session,
                        dateFormatted = dateFormat.format(Date(session.recordedDate)),
                        onDelete = { viewModel.deleteSavedSession(session.id) },
                        onShare = {
                            val shareIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "Check out my simulated livestream rehearsal '${session.title}'! Reached ${formatNumber(session.peakViewers)} peak viewers with ${formatNumber(session.totalLikes)} likes on AuraLive AI Studio."
                                )
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Live Session Summary"))
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SavedSessionCard(
    session: SavedSessionEntity,
    dateFormatted: String,
    onDelete: () -> Unit,
    onShare: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AuraCardBackground)
            .border(1.dp, AuraCardBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        // Thumbnail & Title row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Simulated video thumbnail gradient
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF7C4DFF), Color(0xFFFF2A85))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = session.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(text = dateFormatted, color = AuraTextMuted, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Tone: ${session.audienceTone} • ${session.durationSeconds / 60}m ${session.durationSeconds % 60}s",
                    color = AuraSecondary,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Stats Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(AuraCardSurface)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("👁️ ${formatNumber(session.peakViewers)} Viewers", color = Color.White, fontSize = 12.sp)
            Text("💖 ${formatNumber(session.totalLikes)} Likes", color = AuraPrimary, fontSize = 12.sp)
            Text("🎁 ${session.totalGifts} Gifts", color = AuraGold, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Actions Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onShare) {
                Icon(imageVector = Icons.Default.Share, contentDescription = "Share", tint = AuraSecondary, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onDelete) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(20.dp))
            }
        }
    }
}
