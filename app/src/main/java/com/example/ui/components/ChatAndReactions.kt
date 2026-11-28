package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChatMessage
import com.example.data.model.FloatingReaction

@Composable
fun FloatingReactionCanvas(
    reactions: List<FloatingReaction>,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        reactions.forEach { reaction ->
            key(reaction.id) {
                SingleFloatingReaction(reaction = reaction)
            }
        }
    }
}

@Composable
fun SingleFloatingReaction(reaction: FloatingReaction) {
    val transition = rememberInfiniteTransition(label = "reactionFloat")
    val animProgress = remember { Animatable(0f) }

    LaunchedEffect(reaction.id) {
        animProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2200, easing = FastOutSlowInEasing)
        )
    }

    val yProgress = animProgress.value
    val alpha = when {
        yProgress < 0.2f -> yProgress / 0.2f
        yProgress > 0.7f -> (1f - yProgress) / 0.3f
        else -> 1f
    }.coerceIn(0f, 1f)

    val scale = (0.7f + yProgress * 0.5f) * reaction.scale
    val wobble = kotlin.math.sin(yProgress * 12f) * 14f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 90.dp)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(
                    x = (reaction.startXFraction * 260f + wobble).dp,
                    y = (-yProgress * 360f).dp
                )
                .scale(scale)
                .alpha(alpha)
        ) {
            Text(
                text = reaction.emoji,
                fontSize = 28.sp
            )
        }
    }
}

@Composable
fun ChatCommentBubble(
    message: ChatMessage,
    modifier: Modifier = Modifier
) {
    val avatarBgColor = remember(message.avatarColorHex) {
        try {
            Color(android.graphics.Color.parseColor(message.avatarColorHex))
        } catch (e: Exception) {
            Color(0xFF8B5CF6)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Round mini avatar
        Box(
            modifier = Modifier
                .size(26.dp)
                .background(avatarBgColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = message.senderName.take(1).uppercase(),
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.width(7.dp))

        // Message pill container
        Box(
            modifier = Modifier
                .background(
                    if (message.isGift) {
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFFFF2A85).copy(alpha = 0.55f),
                                Color(0xFF7C4DFF).copy(alpha = 0.45f)
                            )
                        )
                    } else if (message.isSystem) {
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFF00E5FF).copy(alpha = 0.35f),
                                Color(0xFF1E173C).copy(alpha = 0.65f)
                            )
                        )
                    } else {
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFF140E2C).copy(alpha = 0.82f),
                                Color(0xFF1E1640).copy(alpha = 0.72f)
                            )
                        )
                    },
                    RoundedCornerShape(14.dp)
                )
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (message.badge != null) {
                    Box(
                        modifier = Modifier
                            .background(
                                if (message.badge == "VIP") Color(0xFFFFD600) else Color(0xFFFF2A85),
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = message.badge,
                            color = Color.Black,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Spacer(modifier = Modifier.width(5.dp))
                }

                Text(
                    text = "${message.senderName}: ",
                    color = avatarBgColor.copy(alpha = 0.95f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = message.text,
                    color = Color.White.copy(alpha = 0.95f),
                    fontSize = 12.sp,
                    fontWeight = if (message.isGift) FontWeight.Bold else FontWeight.Normal
                )

                if (message.isGift && message.giftType != null) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = message.giftType.emoji,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}
