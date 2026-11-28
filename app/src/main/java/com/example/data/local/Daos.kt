package com.example.data.local

import androidx.room.*
import com.example.data.model.CustomCategoryEntity
import com.example.data.model.CustomCommentEntity
import com.example.data.model.SavedSessionEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.UserProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM user_profile WHERE id = 'primary_user' LIMIT 1")
    fun getUserProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: UserProfileEntity)

    @Query("UPDATE user_profile SET coinsBalance = coinsBalance + :delta WHERE id = 'primary_user'")
    suspend fun updateCoinBalance(delta: Int)

    @Query("UPDATE user_profile SET isPremium = :isPremium, premiumPlan = :plan, premiumExpiryTimestamp = :expiry WHERE id = 'primary_user'")
    suspend fun updatePremiumStatus(isPremium: Boolean, plan: String, expiry: Long)

    @Query("UPDATE user_profile SET livesCount = livesCount + 1, totalViewersCount = totalViewersCount + :newViewers WHERE id = 'primary_user'")
    suspend fun incrementStreamStats(newViewers: Int)
}

@Dao
interface CustomCommentDao {
    @Query("SELECT * FROM custom_comment_categories ORDER BY orderIndex ASC")
    fun getAllCategories(): Flow<List<CustomCategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CustomCategoryEntity): Long

    @Delete
    suspend fun deleteCategory(category: CustomCategoryEntity)

    @Query("SELECT * FROM custom_comments WHERE categoryId = :catId ORDER BY orderIndex ASC")
    fun getCommentsForCategory(catId: Long): Flow<List<CustomCommentEntity>>

    @Query("SELECT * FROM custom_comments ORDER BY orderIndex ASC")
    fun getAllComments(): Flow<List<CustomCommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CustomCommentEntity): Long

    @Delete
    suspend fun deleteComment(comment: CustomCommentEntity)
}

@Dao
interface SavedSessionDao {
    @Query("SELECT * FROM saved_sessions ORDER BY recordedDate DESC")
    fun getAllSavedSessions(): Flow<List<SavedSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SavedSessionEntity): Long

    @Query("DELETE FROM saved_sessions WHERE id = :sessionId")
    suspend fun deleteSessionById(sessionId: Long)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity): Long
}
