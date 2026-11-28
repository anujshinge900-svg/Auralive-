package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class AudienceTone(val displayName: String, val description: String) {
    POSITIVE("Positive", "Warm, encouraging, cheering you on"),
    FUNNY("Funny", "Full of jokes, memes, and teasing"),
    CURIOUS("Curious", "Asking lots of questions about your life"),
    FLIRTY("Flirty", "Playful compliments and supportive hype"),
    HYPE("Hype", "High energy, caps lock, spamming fire emojis"),
    NEUTRAL("Neutral", "Chill conversation, relaxed banter"),
    CRITICAL("Critical", "Slightly skeptical, asking for proof"),
    MIXED("Mixed", "Balanced mix of every personality type")
}

enum class ArrivalSpeed(val displayName: String, val multiplier: Float) {
    SLOW("Slow", 0.5f),
    NORMAL("Normal", 1.0f),
    FAST("Fast", 2.2f),
    VERY_FAST("Very Fast", 4.0f)
}

enum class CommentFrequency(val displayName: String, val intervalMs: Long) {
    LOW("Low", 3200L),
    MEDIUM("Medium", 1800L),
    HIGH("High", 900L),
    EXTREME("Extreme", 450L)
}

enum class CameraMode(val displayName: String) {
    FRONT("Front Camera"),
    BACK("Back Camera"),
    VIRTUAL_STUDIO("Virtual Studio"),
    CAMERA_OFF("Camera Off")
}

data class AudienceConfig(
    val targetViewerCount: Int = 1250,
    val arrivalSpeed: ArrivalSpeed = ArrivalSpeed.NORMAL,
    val sessionDurationMinutes: Int = 10,
    val audienceTone: AudienceTone = AudienceTone.MIXED,
    val commentFrequency: CommentFrequency = CommentFrequency.MEDIUM,
    val giftsEnabled: Boolean = true,
    val donationsEnabled: Boolean = true,
    val reactionsEnabled: Boolean = true,
    val aiMemoryEnabled: Boolean = true,
    val voiceInteractionEnabled: Boolean = true,
    val customCommentsEnabled: Boolean = true,
    val autoRepliesEnabled: Boolean = true,
    val cameraMode: CameraMode = CameraMode.FRONT
)

data class VirtualViewer(
    val id: String,
    val username: String,
    val displayName: String,
    val avatarColorHex: String,
    val personality: AudienceTone,
    val badge: String? = null,
    val isTopSupporter: Boolean = false
)

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val senderName: String,
    val senderUsername: String,
    val avatarColorHex: String = "#8B5CF6",
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isGift: Boolean = false,
    val giftType: GiftItem? = null,
    val isSystem: Boolean = false,
    val badge: String? = null
)

data class GiftItem(
    val id: String,
    val name: String,
    val emoji: String,
    val coinValue: Int,
    val colorHex: String,
    val comboMultiplier: Int = 1
) {
    companion object {
        val ALL = listOf(
            GiftItem("gift_heart", "Heart", "💖", 5, "#FF2A85"),
            GiftItem("gift_fire", "Fire", "🔥", 25, "#FF6D00"),
            GiftItem("gift_star", "Star", "⭐", 100, "#FFD600"),
            GiftItem("gift_crown", "Crown", "👑", 500, "#9C27B0"),
            GiftItem("gift_diamond", "Diamond", "💎", 1500, "#00E5FF")
        )
    }
}

data class FloatingReaction(
    val id: Long = System.nanoTime(),
    val emoji: String,
    val startXFraction: Float, // 0.0f to 1.0f
    val scale: Float = 1.0f
)
