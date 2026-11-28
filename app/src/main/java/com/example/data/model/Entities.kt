package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: String = "primary_user",
    val displayName: String = "Alex Rivera",
    val username: String = "alexlives",
    val bio: String = "Simulated Live Creator & Digital Storyteller ✨ Rehearsing my next big stream!",
    val avatarId: Int = 1,
    val isVerified: Boolean = true,
    val followersCount: Long = 142800L,
    val livesCount: Int = 18,
    val totalViewersCount: Long = 1845000L,
    val coinsBalance: Int = 350,
    val isPremium: Boolean = false,
    val premiumPlan: String = "NONE", // NONE, MONTHLY, LIFETIME
    val premiumExpiryTimestamp: Long = 0L,
    val onboardingCompleted: Boolean = false
)

@Entity(tableName = "custom_comment_categories")
data class CustomCategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val iconName: String = "ChatBubble",
    val colorHex: String = "#7C4DFF",
    val orderIndex: Int = 0
)

@Entity(tableName = "custom_comments")
data class CustomCommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryId: Long,
    val text: String,
    val authorName: String,
    val delayMs: Long = 1500L,
    val orderIndex: Int = 0
)

@Entity(tableName = "saved_sessions")
data class SavedSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val recordedDate: Long = System.currentTimeMillis(),
    val durationSeconds: Long,
    val peakViewers: Int,
    val totalLikes: Int,
    val totalGifts: Int,
    val coinsEarned: Int,
    val audienceTone: String,
    val notes: String = ""
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val transactionRef: String,
    val amountRupees: Double,
    val planType: String,
    val paymentMethod: String = "UPI",
    val status: String = "VERIFIED", // PENDING, VERIFIED, REJECTED
    val timestamp: Long = System.currentTimeMillis(),
    val upiIdUsed: String
)
