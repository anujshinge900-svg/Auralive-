package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChatMessage
import com.example.data.model.GiftItem

@Composable
fun GiftAnnouncementBanner(
    bannerData: Pair<ChatMessage, GiftItem>?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = bannerData != null,
        enter = slideInHorizontally(initialOffsetX = { -it }) + fadeIn(),
        exit = slideOutHorizontally(targetOffsetX = { -it }) + fadeOut(),
        modifier = modifier
    ) {
        if (bannerData != null) {
            val (msg, gift) = bannerData
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFFFF2A85).copy(alpha = 0.90f),
                                Color(0xFF7C4DFF).copy(alpha = 0.90f)
                            )
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Gift icon bubble
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(Color.White.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = gift.emoji,
                        fontSize = 20.sp
                    )
                }

                Spacer(modifier = Modifier.width(9.dp))

                Column {
                    Text(
                        text = "${msg.senderName} sent",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = gift.name,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Coin value pill
                Box(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "+${gift.coinValue} 🪙",
                        color = Color(0xFFFFD600),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun OrganicViewerBadge(
    viewersCount: Int,
    modifier: Modifier = Modifier
) {
    val animatedCount by animateIntAsState(
        targetValue = viewersCount,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "viewerCountAnim"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val dotAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotAlpha"
    )

    Row(
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Red LIVE Pill
        Box(
            modifier = Modifier
                .background(Color(0xFFEF4444), RoundedCornerShape(4.dp))
                .padding(horizontal = 5.dp, vertical = 1.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .background(Color.White.copy(alpha = dotAlpha), CircleShape)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "LIVE",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        Spacer(modifier = Modifier.width(7.dp))

        // Eye icon + Animated viewer count
        Text(
            text = "👁️",
            fontSize = 10.sp
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = formatNumber(animatedCount),
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

fun formatNumber(number: Int): String {
    return when {
        number >= 1_000_000 -> String.format("%.1fM", number / 1_000_000.0)
        number >= 1_000 -> String.format("%,d", number)
        else -> number.toString()
    }
}

@Composable
fun AudienceCurveGraph(
    currentCount: Int,
    targetCount: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(110.dp)
            .background(Color(0xFF140E2C), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Background grid lines
            drawLine(
                color = Color.White.copy(alpha = 0.08f),
                start = Offset(0f, height * 0.25f),
                end = Offset(width, height * 0.25f),
                strokeWidth = 1f
            )
            drawLine(
                color = Color.White.copy(alpha = 0.08f),
                start = Offset(0f, height * 0.75f),
                end = Offset(width, height * 0.75f),
                strokeWidth = 1f
            )

            // Simulated organic growth bezier curve
            val path = Path().apply {
                moveTo(0f, height * 0.95f)
                cubicTo(
                    width * 0.25f, height * 0.75f,
                    width * 0.45f, height * 0.45f,
                    width * 0.70f, height * 0.25f
                )
                cubicTo(
                    width * 0.85f, height * 0.22f,
                    width * 0.95f, height * 0.28f,
                    width, height * 0.20f
                )
            }

            drawPath(
                path = path,
                brush = Brush.horizontalGradient(
                    listOf(
                        Color(0xFF7C4DFF),
                        Color(0xFFFF2A85),
                        Color(0xFF00E5FF)
                    )
                ),
                style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
            )

            // Draw glowing head point
            drawCircle(
                color = Color(0xFF00E5FF),
                radius = 5.dp.toPx(),
                center = Offset(width, height * 0.20f)
            )
        }

        // Live stats label on top of graph
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Audience Trajectory",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 11.sp
            )
            Text(
                text = "${formatNumber(currentCount)} / ${formatNumber(targetCount)} target",
                color = Color(0xFF00E5FF),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
