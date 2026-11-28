package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.CustomCategoryEntity
import com.example.data.model.CustomCommentEntity
import com.example.data.model.SavedSessionEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.UserProfileEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserProfileEntity::class,
        CustomCategoryEntity::class,
        CustomCommentEntity::class,
        SavedSessionEntity::class,
        TransactionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AuraLiveDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun customCommentDao(): CustomCommentDao
    abstract fun savedSessionDao(): SavedSessionDao
    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile
        private var INSTANCE: AuraLiveDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AuraLiveDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AuraLiveDatabase::class.java,
                    "aura_live_db"
                )
                    .addCallback(DatabaseCallback(scope))
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database)
                    }
                }
            }

            private suspend fun populateInitialData(database: AuraLiveDatabase) {
                val userDao = database.userDao()
                val commentDao = database.customCommentDao()
                val sessionDao = database.savedSessionDao()

                // Default Profile
                userDao.insertOrUpdateProfile(
                    UserProfileEntity(
                        id = "primary_user",
                        displayName = "Alex Rivera",
                        username = "alexlives",
                        bio = "Simulated Live Creator & Digital Storyteller ✨ Practicing my real-time broadcasting flow!",
                        avatarId = 1,
                        isVerified = true,
                        followersCount = 142800L,
                        livesCount = 12,
                        totalViewersCount = 1650000L,
                        coinsBalance = 450,
                        isPremium = false,
                        onboardingCompleted = true
                    )
                )

                // Predefined Categories & Comments
                val catHypeId = commentDao.insertCategory(
                    CustomCategoryEntity(name = "Hype & Energy", iconName = "Fire", colorHex = "#FF2A85", orderIndex = 0)
                )
                val catFunnyId = commentDao.insertCategory(
                    CustomCategoryEntity(name = "Funny & Memes", iconName = "Laugh", colorHex = "#FFB800", orderIndex = 1)
                )
                val catQuestionsId = commentDao.insertCategory(
                    CustomCategoryEntity(name = "Stream Questions", iconName = "Question", colorHex = "#00E5FF", orderIndex = 2)
                )
                val catComplimentsId = commentDao.insertCategory(
                    CustomCategoryEntity(name = "Compliments", iconName = "Heart", colorHex = "#E040FB", orderIndex = 3)
                )

                // Hype comments
                commentDao.insertComment(CustomCommentEntity(categoryId = catHypeId, text = "LET'S GOOOOOOO! 🔥🔥🔥", authorName = "hype_beast99", delayMs = 600, orderIndex = 0))
                commentDao.insertComment(CustomCommentEntity(categoryId = catHypeId, text = "W stream tonight!! 👑", authorName = "charlie_vibes", delayMs = 1200, orderIndex = 1))
                commentDao.insertComment(CustomCommentEntity(categoryId = catHypeId, text = "Spam the likes everyone! 💖💖", authorName = "jordan_live", delayMs = 1800, orderIndex = 2))

                // Funny comments
                commentDao.insertComment(CustomCommentEntity(categoryId = catFunnyId, text = "Bro caught in 4K 💀💀", authorName = "meme_lord", delayMs = 700, orderIndex = 0))
                commentDao.insertComment(CustomCommentEntity(categoryId = catFunnyId, text = "Not me watching this during work haha 😂", authorName = "office_slacker", delayMs = 1400, orderIndex = 1))
                commentDao.insertComment(CustomCommentEntity(categoryId = catFunnyId, text = "Chat is this real?! 😭", authorName = "kevin_k", delayMs = 2100, orderIndex = 2))

                // Questions comments
                commentDao.insertComment(CustomCommentEntity(categoryId = catQuestionsId, text = "What camera setup are you using right now?", authorName = "tech_curious", delayMs = 800, orderIndex = 0))
                commentDao.insertComment(CustomCommentEntity(categoryId = catQuestionsId, text = "How often do you stream every week?", authorName = "sara_designs", delayMs = 1600, orderIndex = 1))
                commentDao.insertComment(CustomCommentEntity(categoryId = catQuestionsId, text = "Can you share what inspired you today?", authorName = "deep_thoughts", delayMs = 2400, orderIndex = 2))

                // Compliments comments
                commentDao.insertComment(CustomCommentEntity(categoryId = catComplimentsId, text = "Your lighting is so aesthetic today ✨", authorName = "glow_girl", delayMs = 600, orderIndex = 0))
                commentDao.insertComment(CustomCommentEntity(categoryId = catComplimentsId, text = "Always love your positive energy!! ❤️", authorName = "maya_peace", delayMs = 1300, orderIndex = 1))
                commentDao.insertComment(CustomCommentEntity(categoryId = catComplimentsId, text = "Big fan since day one! Keep shining 🌟", authorName = "leo_fan", delayMs = 2000, orderIndex = 2))

                // Initial Seed Saved Session
                sessionDao.insertSession(
                    SavedSessionEntity(
                        title = "Friday Rehearsal Stream & Q&A",
                        recordedDate = System.currentTimeMillis() - 86400000L * 2,
                        durationSeconds = 645L,
                        peakViewers = 3420,
                        totalLikes = 18450,
                        totalGifts = 64,
                        coinsEarned = 320,
                        audienceTone = "Hype",
                        notes = "Great pacing on tech questions and high viewer engagement."
                    )
                )
            }
        }
    }
}
