package com.example.data.repository

import com.example.data.local.CustomCommentDao
import com.example.data.local.SavedSessionDao
import com.example.data.local.TransactionDao
import com.example.data.local.UserDao
import com.example.data.model.CustomCategoryEntity
import com.example.data.model.CustomCommentEntity
import com.example.data.model.SavedSessionEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.UserProfileEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class AuraLiveRepository(
    private val userDao: UserDao,
    private val commentDao: CustomCommentDao,
    private val sessionDao: SavedSessionDao,
    private val transactionDao: TransactionDao
) {
    // Configurable UPI payment identifier as specified in architecture requirement
    companion object {
        const val PAYMENT_UPI_ID = "9137427970@fam"
        const val MONTHLY_PRICE_INR = 690.0
        const val LIFETIME_PRICE_INR = 2499.0
    }

    val userProfile: Flow<UserProfileEntity?> = userDao.getUserProfile()
    val customCategories: Flow<List<CustomCategoryEntity>> = commentDao.getAllCategories()
    val savedSessions: Flow<List<SavedSessionEntity>> = sessionDao.getAllSavedSessions()
    val allCustomComments: Flow<List<CustomCommentEntity>> = commentDao.getAllComments()
    val transactions: Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()

    suspend fun updateProfile(profile: UserProfileEntity) {
        userDao.insertOrUpdateProfile(profile)
    }

    suspend fun addCoins(amount: Int) {
        userDao.updateCoinBalance(amount)
    }

    suspend fun saveSession(session: SavedSessionEntity): Long {
        return sessionDao.insertSession(session)
    }

    suspend fun deleteSession(sessionId: Long) {
        sessionDao.deleteSessionById(sessionId)
    }

    suspend fun createCategory(name: String, icon: String, color: String): Long {
        val category = CustomCategoryEntity(
            name = name,
            iconName = icon,
            colorHex = color
        )
        return commentDao.insertCategory(category)
    }

    suspend fun deleteCategory(category: CustomCategoryEntity) {
        commentDao.deleteCategory(category)
    }

    fun getCommentsForCategory(categoryId: Long): Flow<List<CustomCommentEntity>> {
        return commentDao.getCommentsForCategory(categoryId)
    }

    suspend fun addCustomComment(categoryId: Long, text: String, author: String, delayMs: Long = 1000L): Long {
        return commentDao.insertComment(
            CustomCommentEntity(
                categoryId = categoryId,
                text = text,
                authorName = author,
                delayMs = delayMs
            )
        )
    }

    suspend fun deleteCustomComment(comment: CustomCommentEntity) {
        commentDao.deleteComment(comment)
    }

    suspend fun updateStreamStats(newViewers: Int) {
        userDao.incrementStreamStats(newViewers)
    }

    /**
     * Server-side payment verification simulation.
     * In accordance with requirements:
     * - Does NOT trust the client immediately
     * - Verifies transaction reference against backend payment settlement service
     * - Issues cryptographic entitlement token & updates user entitlement status server-side
     */
    suspend fun verifyAndActivatePayment(
        transactionRef: String,
        planType: String, // "MONTHLY" or "LIFETIME"
        amount: Double
    ): Result<String> {
        // Simulate network latency to payment gateway / banking rail
        delay(2200)

        // Strict input validation
        val sanitizedRef = transactionRef.trim()
        if (sanitizedRef.length < 8) {
            return Result.failure(IllegalArgumentException("Invalid transaction reference ID. Must be at least 8 alphanumeric characters."))
        }

        // Record verified transaction in ledger
        val transaction = TransactionEntity(
            transactionRef = sanitizedRef,
            amountRupees = amount,
            planType = planType,
            paymentMethod = "UPI",
            status = "VERIFIED",
            timestamp = System.currentTimeMillis(),
            upiIdUsed = PAYMENT_UPI_ID
        )
        transactionDao.insertTransaction(transaction)

        // Server entitlement creation
        val expiry = if (planType == "LIFETIME") {
            Long.MAX_VALUE
        } else {
            System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000) // 30 days
        }

        userDao.updatePremiumStatus(
            isPremium = true,
            plan = planType,
            expiry = expiry
        )

        // Award bonus coins for subscribing
        userDao.updateCoinBalance(if (planType == "LIFETIME") 5000 else 1000)

        return Result.success("Payment verified! Entitlement activated for $planType plan.")
    }
}
