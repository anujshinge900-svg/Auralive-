package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AuraLiveDatabase
import com.example.data.model.CustomCategoryEntity
import com.example.data.model.CustomCommentEntity
import com.example.data.model.SavedSessionEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.UserProfileEntity
import com.example.data.repository.AuraLiveRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AuraLiveDatabase.getDatabase(application, viewModelScope)
    val repository = AuraLiveRepository(
        userDao = database.userDao(),
        commentDao = database.customCommentDao(),
        sessionDao = database.savedSessionDao(),
        transactionDao = database.transactionDao()
    )

    val userProfile: StateFlow<UserProfileEntity?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val customCategories: StateFlow<List<CustomCategoryEntity>> = repository.customCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCustomComments: StateFlow<List<CustomCommentEntity>> = repository.allCustomComments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedSessions: StateFlow<List<SavedSessionEntity>> = repository.savedSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<TransactionEntity>> = repository.transactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _paymentState = MutableStateFlow<PaymentState>(PaymentState.Idle)
    val paymentState: StateFlow<PaymentState> = _paymentState.asStateFlow()

    private val _dailyRewardClaimed = MutableStateFlow(false)
    val dailyRewardClaimed: StateFlow<Boolean> = _dailyRewardClaimed.asStateFlow()

    fun updateProfile(displayName: String, username: String, bio: String, avatarId: Int, isVerified: Boolean) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfileEntity()
            repository.updateProfile(
                current.copy(
                    displayName = displayName.trim(),
                    username = username.trim().removePrefix("@"),
                    bio = bio.trim(),
                    avatarId = avatarId,
                    isVerified = isVerified,
                    onboardingCompleted = true
                )
            )
        }
    }

    fun completeOnboarding(displayName: String, username: String, avatarId: Int) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfileEntity()
            repository.updateProfile(
                current.copy(
                    displayName = displayName.ifBlank { "Streamer" },
                    username = username.ifBlank { "streamer" }.removePrefix("@"),
                    avatarId = avatarId,
                    onboardingCompleted = true
                )
            )
        }
    }

    fun addCoins(amount: Int) {
        viewModelScope.launch {
            repository.addCoins(amount)
        }
    }

    fun claimDailyReward() {
        if (!_dailyRewardClaimed.value) {
            viewModelScope.launch {
                repository.addCoins(150)
                _dailyRewardClaimed.value = true
            }
        }
    }

    fun createCategory(name: String, icon: String, color: String) {
        viewModelScope.launch {
            repository.createCategory(name, icon, color)
        }
    }

    fun deleteCategory(category: CustomCategoryEntity) {
        viewModelScope.launch {
            repository.deleteCategory(category)
        }
    }

    fun addCustomComment(categoryId: Long, text: String, author: String, delayMs: Long = 1000L) {
        viewModelScope.launch {
            repository.addCustomComment(categoryId, text, author, delayMs)
        }
    }

    fun deleteCustomComment(comment: CustomCommentEntity) {
        viewModelScope.launch {
            repository.deleteCustomComment(comment)
        }
    }

    fun deleteSavedSession(sessionId: Long) {
        viewModelScope.launch {
            repository.deleteSession(sessionId)
        }
    }

    fun submitUpiPayment(transactionRef: String, planType: String, amount: Double) {
        viewModelScope.launch {
            _paymentState.value = PaymentState.Verifying
            val result = repository.verifyAndActivatePayment(transactionRef, planType, amount)
            if (result.isSuccess) {
                _paymentState.value = PaymentState.Success(result.getOrNull() ?: "Entitlement activated!")
            } else {
                _paymentState.value = PaymentState.Error(result.exceptionOrNull()?.message ?: "Verification failed")
            }
        }
    }

    fun resetPaymentState() {
        _paymentState.value = PaymentState.Idle
    }
}

sealed class PaymentState {
    object Idle : PaymentState()
    object Verifying : PaymentState()
    data class Success(val message: String) : PaymentState()
    data class Error(val error: String) : PaymentState()
}
