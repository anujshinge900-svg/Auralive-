package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfileEntity
import com.example.ui.components.formatNumber
import com.example.ui.navigation.Screen
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigate: (String) -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val profile = userProfile ?: UserProfileEntity()

    Scaffold(
        containerColor = AuraDarkBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AuraDarkBackground),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onNavigate(Screen.Profile.route) }
                    ) {
                        // User avatar
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(AuraPrimary, AuraTertiary))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (profile.avatarId) {
                                    1 -> "✨"
                                    2 -> "🎙️"
                                    3 -> "🕶️"
                                    4 -> "🚀"
                                    else -> "👑"
                                },
                                fontSize = 18.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = profile.displayName,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (profile.isVerified) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Simulated Verified",
                                        tint = AuraSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Text(
                                text = "@${profile.username}",
                                color = AuraTextMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                },
                actions = {
                    // Coin pill
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(AuraCardSurface)
                            .border(1.dp, AuraCardBorder, RoundedCornerShape(16.dp))
                            .clickable { onNavigate(Screen.CoinReward.route) }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🪙", fontSize = 13.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${profile.coinsBalance}",
                            color = AuraGold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(onClick = { onNavigate(Screen.Settings.route) }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Color.White.copy(alpha = 0.8f)
                        )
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
            // Plan Pill Banner
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (profile.isPremium) {
                                Brush.horizontalGradient(listOf(Color(0xFF2A164E), Color(0xFF1B0E35)))
                            } else {
                                Brush.horizontalGradient(listOf(AuraCardBackground, AuraCardSurface))
                            }
                        )
                        .border(1.dp, if (profile.isPremium) AuraGold.copy(alpha = 0.5f) else AuraCardBorder, RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(
                                    if (profile.isPremium) AuraGold else AuraPrimary,
                                    RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (profile.isPremium) "PRO ACTIVE" else "FREE TIER",
                                color = Color.Black,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (profile.isPremium) "Unlimited Live Simulations" else "Up to 5K Simulated Viewers",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp
                        )
                    }

                    if (!profile.isPremium) {
                        Text(
                            text = "Upgrade ✨",
                            color = AuraPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onNavigate(Screen.PremiumPro.route) }
                        )
                    }
                }
            }

            // PRIMARY CTA: START SIMULATED LIVE
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFFFF2A85),
                                    Color(0xFF8B5CF6),
                                    Color(0xFF00E5FF)
                                )
                            )
                        )
                        .clickable { onNavigate(Screen.StartLiveSetup.route) }
                        .testTag("start_live_button")
                        .padding(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFF1E1035).copy(alpha = 0.95f),
                                        Color(0xFF0F0820).copy(alpha = 0.98f)
                                    )
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .background(AuraPrimary, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "LIVE STUDIO READY",
                                        color = AuraPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.sp
                                    )
                                }

                                Text(text = "🎙️", fontSize = 22.sp)
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "START SIMULATED LIVE",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black
                            )

                            Text(
                                text = "Go on camera or audio mode. AI audience joins automatically.",
                                color = AuraTextSecondary,
                                fontSize = 13.sp
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = { onNavigate(Screen.StartLiveSetup.route) },
                                colors = ButtonDefaults.buttonColors(containerColor = AuraPrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Launch Studio Setup 🚀",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Simulated Creator Metrics Card
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(AuraCardBackground)
                        .border(1.dp, AuraCardBorder, RoundedCornerShape(16.dp))
                        .padding(vertical = 16.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatMetricColumn("Followers", formatNumber(profile.followersCount.toInt()), "👥")
                    VerticalDivider(
                        color = AuraCardBorder,
                        modifier = Modifier
                            .height(38.dp)
                            .width(1.dp)
                    )
                    StatMetricColumn("Total Lives", profile.livesCount.toString(), "🔴")
                    VerticalDivider(
                        color = AuraCardBorder,
                        modifier = Modifier
                            .height(38.dp)
                            .width(1.dp)
                    )
                    StatMetricColumn("Simulated Viewers", formatNumber((profile.totalViewersCount / 1000).toInt()) + "k", "👁️")
                }
            }

            // Secondary Quick Actions Grid
            item {
                Text(
                    text = "Studio & Creator Tools",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActionTile(
                        title = "Saved Sessions",
                        subtitle = "Recordings & replay",
                        icon = Icons.Default.VideoLibrary,
                        tint = AuraSecondary,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.SavedSessions.route) }
                    )
                    ActionTile(
                        title = "Creator Tools",
                        subtitle = "Comments & Sound FX",
                        icon = Icons.Default.AutoFixHigh,
                        tint = AuraPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.CreatorTools.route) }
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActionTile(
                        title = "Customize Audience",
                        subtitle = "Persona & mood tuning",
                        icon = Icons.Default.Tune,
                        tint = AuraTertiary,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.AudienceControls.route) }
                    )
                    ActionTile(
                        title = "Custom Comments",
                        subtitle = "Chat trigger presets",
                        icon = Icons.Default.ChatBubble,
                        tint = AuraGold,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.CustomComments.route) }
                    )
                }
            }

            // Coin Rewards & Pro Banner
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF2E1955), Color(0xFF170D30))
                            )
                        )
                        .border(1.dp, AuraTertiary.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .clickable { onNavigate(Screen.CoinReward.route) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🎁", fontSize = 28.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Daily Rewards & Gifts",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Claim daily coins and unlock simulated gifts",
                                color = AuraTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = AuraSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Clear Fictional Disclaimer
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "ℹ️ Simulation Notice: AuraLive is a practice and creative studio simulator. All viewer statistics, comments, gifts and interactions are generated by AI.",
                        color = AuraTextMuted,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun StatMetricColumn(label: String, value: String, emoji: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = emoji, fontSize = 12.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = value,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = AuraTextMuted,
            fontSize = 11.sp
        )
    }
}

@Composable
fun ActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(AuraCardBackground)
            .border(1.dp, AuraCardBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = subtitle,
                color = AuraTextMuted,
                fontSize = 11.sp
            )
        }
    }
}
