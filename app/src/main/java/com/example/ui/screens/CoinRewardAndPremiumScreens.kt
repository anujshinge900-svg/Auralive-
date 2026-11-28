package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GiftItem
import com.example.data.model.UserProfileEntity
import com.example.ui.navigation.Screen
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoinRewardScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val profile = userProfile ?: UserProfileEntity()
    val dailyClaimed by viewModel.dailyRewardClaimed.collectAsState()

    var tutorialQuest1Completed by remember { mutableStateOf(true) }
    var tutorialQuest2Completed by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = AuraDarkBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AuraDarkBackground),
                title = { Text("Coins & Rewards Studio", color = Color.White, fontWeight = FontWeight.Bold) },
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
            // Coin Balance Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF2E1C05), Color(0xFF1B1104))
                            )
                        )
                        .border(1.dp, AuraGold.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                        .padding(20.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text(text = "🪙", fontSize = 42.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${profile.coinsBalance}",
                            color = AuraGold,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "Fictional In-App Studio Coins",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Daily Reward Card
            item {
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
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "🎁", fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Daily Streamer Spin & Claim", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Claim +150 coins every 24 hours", color = AuraTextMuted, fontSize = 11.sp)
                            }
                        }

                        Button(
                            onClick = { viewModel.claimDailyReward() },
                            enabled = !dailyClaimed,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AuraGold,
                                disabledContainerColor = AuraCardSurface
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = if (dailyClaimed) "Claimed ✓" else "Claim 🪙",
                                color = if (dailyClaimed) Color.White.copy(alpha = 0.4f) else Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // Tutorial Quests
            item {
                Text("Creator Quests & Milestones", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(AuraCardBackground)
                        .border(1.dp, AuraCardBorder, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuestRow("Complete First Simulated Live", "+200 🪙", isCompleted = true) {}
                    QuestRow("Customize Audience Tone Profile", "+100 🪙", isCompleted = tutorialQuest2Completed) {
                        viewModel.addCoins(100)
                        tutorialQuest2Completed = true
                    }
                    QuestRow("Trigger a Custom Comment Burst", "+150 🪙", isCompleted = false) {
                        viewModel.addCoins(150)
                    }
                }
            }

            // Fictional Gift Showcase
            item {
                Text("Simulated Virtual Gifts Showcase", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("Viewers send these gifts during your live broadcasts", color = AuraTextMuted, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(AuraCardBackground)
                        .border(1.dp, AuraCardBorder, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GiftItem.ALL.forEach { gift ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(AuraCardSurface)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = gift.emoji, fontSize = 24.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(text = gift.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(text = "Virtual Audience Gift", color = AuraTextMuted, fontSize = 11.sp)
                                }
                            }
                            Text(text = "${gift.coinValue} 🪙", color = AuraGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }

            // Legal notice
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "⚠️ Notice: Fictional coins and gifts have no real-world cash value and cannot be redeemed for fiat currency. They are used exclusively for simulation fun.",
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
fun QuestRow(title: String, reward: String, isCompleted: Boolean, onClaim: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(reward, color = AuraGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        if (isCompleted) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF10B981).copy(alpha = 0.2f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text("Completed ✓", color = Color(0xFF10B981), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        } else {
            Button(
                onClick = onClaim,
                colors = ButtonDefaults.buttonColors(containerColor = AuraCardSurface),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(30.dp)
            ) {
                Text("Claim", color = AuraSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumProScreen(
    onNavigateToPayment: () -> Unit,
    onNavigateBack: () -> Unit
) {
    var selectedPlan by remember { mutableStateOf("LIFETIME") } // "MONTHLY" or "LIFETIME"

    Scaffold(
        containerColor = AuraDarkBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AuraDarkBackground),
                title = { Text("AuraLive Studio Pro", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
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
                    onClick = onNavigateToPayment,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AuraPrimary)
                ) {
                    Text(
                        text = if (selectedPlan == "LIFETIME") "Get Lifetime Access • ₹2,499" else "Get Monthly Access • ₹690/mo",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Banner
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF2C1650), Color(0xFF160D2D))
                            )
                        )
                        .border(1.dp, AuraTertiary.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(AuraPrimary, AuraGold))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "👑", fontSize = 28.sp)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Unlock Studio Pro",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        text = "Elevate your simulated broadcasting rehearsal with high-capacity audiences and advanced AI personalities.",
                        color = AuraTextSecondary,
                        fontSize = 12.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        lineHeight = 17.sp
                    )
                }
            }

            // Plan Selector Cards
            item {
                Text("Select Subscription Tier", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Monthly Plan
                    PlanCard(
                        title = "Monthly",
                        price = "₹690",
                        period = "/ month",
                        badge = "FLEXIBLE",
                        selected = selectedPlan == "MONTHLY",
                        modifier = Modifier.weight(1f),
                        onClick = { selectedPlan = "MONTHLY" }
                    )

                    // Lifetime Plan
                    PlanCard(
                        title = "Lifetime",
                        price = "₹2,499",
                        period = "one-time",
                        badge = "BEST VALUE",
                        selected = selectedPlan == "LIFETIME",
                        modifier = Modifier.weight(1f),
                        onClick = { selectedPlan = "LIFETIME" }
                    )
                }
            }

            // Features Checklist
            item {
                Text("What's Included in Studio Pro", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(AuraCardBackground)
                        .border(1.dp, AuraCardBorder, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProFeatureItem("Unlimited simulated live streams")
                    ProFeatureItem("Up to 100,000 simulated viewers")
                    ProFeatureItem("Advanced AI audience engine & memory")
                    ProFeatureItem("Custom comment triggers & burst categories")
                    ProFeatureItem("Fine-tuned audience mood controls")
                    ProFeatureItem("Unlimited local recording storage")
                    ProFeatureItem("Exclusive fictional gifts (Crown, Diamond)")
                    ProFeatureItem("Verified creator badge on profile")
                    ProFeatureItem("Zero advertisements or interruptions")
                }
            }

            // Explicit Transparency Statement
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "Viewer numbers and interactions are AI-generated simulations. AuraLive is a creative practice tool and does not provide real social media followers or real live broadcast distribution.",
                        color = AuraTextMuted,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun PlanCard(
    title: String,
    price: String,
    period: String,
    badge: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) AuraCardSurface else AuraCardBackground)
            .border(
                2.dp,
                if (selected) AuraPrimary else AuraCardBorder,
                RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (selected) AuraPrimary else AuraCardBorder)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(badge, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)

            Text(price, color = if (selected) AuraSecondary else Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)

            Text(period, color = AuraTextMuted, fontSize = 11.sp)
        }
    }
}

@Composable
fun ProFeatureItem(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(AuraPrimary.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = AuraPrimary, modifier = Modifier.size(13.dp))
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(text = text, color = Color.White, fontSize = 13.sp)
    }
}
