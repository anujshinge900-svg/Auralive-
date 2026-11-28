package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiAudienceEngine
import com.example.data.local.AuraLiveDatabase
import com.example.data.model.*
import com.example.data.repository.AuraLiveRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

class LiveStreamViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AuraLiveDatabase.getDatabase(application, viewModelScope)
    private val repository = AuraLiveRepository(
        userDao = database.userDao(),
        commentDao = database.customCommentDao(),
        sessionDao = database.savedSessionDao(),
        transactionDao = database.transactionDao()
    )

    private val _config = MutableStateFlow(AudienceConfig())
    val config: StateFlow<AudienceConfig> = _config.asStateFlow()

    private val _isLive = MutableStateFlow(false)
    val isLive: StateFlow<Boolean> = _isLive.asStateFlow()

    private val _elapsedSeconds = MutableStateFlow(0L)
    val elapsedSeconds: StateFlow<Long> = _elapsedSeconds.asStateFlow()

    private val _currentViewers = MutableStateFlow(12)
    val currentViewers: StateFlow<Int> = _currentViewers.asStateFlow()

    private val _peakViewers = MutableStateFlow(12)
    val peakViewers: StateFlow<Int> = _peakViewers.asStateFlow()

    private val _likeCount = MutableStateFlow(140)
    val likeCount: StateFlow<Int> = _likeCount.asStateFlow()

    private val _coinsEarnedInStream = MutableStateFlow(0)
    val coinsEarnedInStream: StateFlow<Int> = _coinsEarnedInStream.asStateFlow()

    private val _giftsReceivedCount = MutableStateFlow(0)
    val giftsReceivedCount: StateFlow<Int> = _giftsReceivedCount.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _floatingReactions = MutableStateFlow<List<FloatingReaction>>(emptyList())
    val floatingReactions: StateFlow<List<FloatingReaction>> = _floatingReactions.asStateFlow()

    private val _activeGiftBanner = MutableStateFlow<Pair<ChatMessage, GiftItem>?>(null)
    val activeGiftBanner: StateFlow<Pair<ChatMessage, GiftItem>?> = _activeGiftBanner.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _isCameraFront = MutableStateFlow(true)
    val isCameraFront: StateFlow<Boolean> = _isCameraFront.asStateFlow()

    private val _isFlashOn = MutableStateFlow(false)
    val isFlashOn: StateFlow<Boolean> = _isFlashOn.asStateFlow()

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _streamFinishedSummary = MutableStateFlow<SavedSessionEntity?>(null)
    val streamFinishedSummary: StateFlow<SavedSessionEntity?> = _streamFinishedSummary.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _recognizedSpeech = MutableStateFlow("")
    val recognizedSpeech: StateFlow<String> = _recognizedSpeech.asStateFlow()

    private var timerJob: Job? = null
    private var viewerCountJob: Job? = null
    private var chatGenerationJob: Job? = null
    private var reactionCleanupJob: Job? = null

    fun updateConfig(newConfig: AudienceConfig) {
        _config.value = newConfig
    }

    fun startStream(initialConfig: AudienceConfig) {
        _config.value = initialConfig
        _isLive.value = true
        _elapsedSeconds.value = 0L
        _currentViewers.value = maxOf(8, (initialConfig.targetViewerCount * 0.08f).toInt())
        _peakViewers.value = _currentViewers.value
        _likeCount.value = Random.nextInt(120, 280)
        _coinsEarnedInStream.value = 0
        _giftsReceivedCount.value = 0
        _chatMessages.value = listOf(
            ChatMessage(
                senderName = "AuraLive Bot",
                senderUsername = "system",
                avatarColorHex = "#7C4DFF",
                text = "Simulated Live Started! AI Virtual Audience is joining...",
                isSystem = true
            )
        )
        _streamFinishedSummary.value = null

        startSimulationLoops()
    }

    private fun startSimulationLoops() {
        // 1. Timer loop
        timerJob = viewModelScope.launch {
            while (_isLive.value) {
                delay(1000L)
                _elapsedSeconds.value += 1
            }
        }

        // 2. Dynamic Organic Viewer count fluctuation loop
        viewerCountJob = viewModelScope.launch {
            val target = _config.value.targetViewerCount
            val arrivalMultiplier = _config.value.arrivalSpeed.multiplier

            while (_isLive.value) {
                delay((1400L / arrivalMultiplier).toLong().coerceIn(400L, 2500L))

                val current = _currentViewers.value
                val diff = target - current

                val step = if (diff > 0) {
                    // Growing towards target
                    val growthRate = maxOf(1, (diff * 0.06f * arrivalMultiplier).toInt())
                    growthRate + Random.nextInt(-growthRate / 4, growthRate / 2 + 1)
                } else {
                    // Oscillating around target
                    val oscillation = maxOf(2, (target * 0.02f).toInt())
                    Random.nextInt(-oscillation, oscillation + 1)
                }

                val nextValue = maxOf(12, current + step)
                _currentViewers.value = nextValue
                if (nextValue > _peakViewers.value) {
                    _peakViewers.value = nextValue
                }
            }
        }

        // 3. Automated Chat & Gifts generation loop
        chatGenerationJob = viewModelScope.launch {
            val emojis = listOf("💖", "🔥", "⭐", "🎉", "✨", "👏", "💯", "🙌")

            while (_isLive.value) {
                val delayTime = _config.value.commentFrequency.intervalMs
                delay(delayTime + Random.nextLong(-150, 250))

                // Auto comment
                val comment = AiAudienceEngine.generateRoutineComment(_config.value.audienceTone)
                appendChatMessage(comment)

                // Simulated automated likes
                val autoLikes = Random.nextInt(3, 18)
                _likeCount.value += autoLikes

                // Periodic automated floating reactions
                if (_config.value.reactionsEnabled && Random.nextFloat() < 0.65f) {
                    val count = Random.nextInt(1, 3)
                    repeat(count) {
                        spawnFloatingReaction(emojis.random())
                    }
                }

                // Random virtual gifts
                if (_config.value.giftsEnabled && Random.nextFloat() < 0.18f) {
                    val (giftMsg, gift) = AiAudienceEngine.generateGiftMessage()
                    appendChatMessage(giftMsg)
                    _activeGiftBanner.value = Pair(giftMsg, gift)
                    _coinsEarnedInStream.value += gift.coinValue
                    _giftsReceivedCount.value += 1

                    // Banner auto-dismiss
                    launch {
                        delay(3500)
                        if (_activeGiftBanner.value?.first?.id == giftMsg.id) {
                            _activeGiftBanner.value = null
                        }
                    }
                }
            }
        }
    }

    private fun appendChatMessage(message: ChatMessage) {
        val updated = (_chatMessages.value + message).takeLast(45)
        _chatMessages.value = updated
    }

    fun spawnFloatingReaction(emoji: String = "💖") {
        val reaction = FloatingReaction(
            emoji = emoji,
            startXFraction = Random.nextFloat().coerceIn(0.60f, 0.95f),
            scale = Random.nextFloat().coerceIn(0.85f, 1.4f)
        )
        _floatingReactions.value = (_floatingReactions.value + reaction).takeLast(20)

        viewModelScope.launch {
            delay(2400)
            _floatingReactions.value = _floatingReactions.value.filter { it.id != reaction.id }
        }
    }

    fun triggerLike() {
        _likeCount.value += 1
        spawnFloatingReaction("💖")
    }

    fun triggerCustomComment(comment: CustomCommentEntity) {
        viewModelScope.launch {
            delay(comment.delayMs)
            val msg = ChatMessage(
                senderName = comment.authorName,
                senderUsername = comment.authorName.lowercase(),
                avatarColorHex = "#00E5FF",
                text = comment.text,
                badge = "FAN"
            )
            appendChatMessage(msg)
            repeat(3) { spawnFloatingReaction("✨") }
        }
    }

    fun triggerCategoryBurst(category: CustomCategoryEntity, comments: List<CustomCommentEntity>) {
        viewModelScope.launch {
            val matching = comments.filter { it.categoryId == category.id }
            matching.forEachIndexed { index, item ->
                delay(index * 900L + 300L)
                val msg = ChatMessage(
                    senderName = item.authorName,
                    senderUsername = item.authorName.lowercase(),
                    avatarColorHex = category.colorHex,
                    text = item.text,
                    badge = "BURST"
                )
                appendChatMessage(msg)
                spawnFloatingReaction("🔥")
            }
        }
    }

    fun sendViewerGift(gift: GiftItem) {
        val persona = AiAudienceEngine.getRandomPersona(_config.value.audienceTone)
        val giftMsg = ChatMessage(
            senderName = persona.displayName,
            senderUsername = persona.username,
            avatarColorHex = persona.avatarColorHex,
            text = "Sent ${gift.emoji} ${gift.name}!",
            isGift = true,
            giftType = gift,
            badge = "VIP"
        )
        appendChatMessage(giftMsg)
        _activeGiftBanner.value = Pair(giftMsg, gift)
        _coinsEarnedInStream.value += gift.coinValue
        _giftsReceivedCount.value += 1

        viewModelScope.launch {
            delay(3500)
            if (_activeGiftBanner.value?.first?.id == giftMsg.id) {
                _activeGiftBanner.value = null
            }
        }
    }

    fun handleSpokenSpeech(spokenText: String) {
        _recognizedSpeech.value = spokenText
        if (spokenText.isBlank()) return

        viewModelScope.launch {
            // Contextual responses from virtual audience appear gradually!
            val responses = AiAudienceEngine.generateContextualResponses(spokenText, _config.value.audienceTone)
            responses.forEachIndexed { index, resp ->
                delay(index * 1200L + 800L)
                appendChatMessage(resp)
                spawnFloatingReaction("💬")
            }
        }
    }

    fun toggleMute() {
        _isMuted.value = !_isMuted.value
    }

    fun switchCamera() {
        _isCameraFront.value = !_isCameraFront.value
    }

    fun toggleFlash() {
        _isFlashOn.value = !_isFlashOn.value
    }

    fun toggleRecording() {
        _isRecording.value = !_isRecording.value
    }

    fun endStream(onComplete: (SavedSessionEntity) -> Unit) {
        _isLive.value = false
        timerJob?.cancel()
        viewerCountJob?.cancel()
        chatGenerationJob?.cancel()

        val summary = SavedSessionEntity(
            title = "Live Stream #${Random.nextInt(100, 999)}",
            recordedDate = System.currentTimeMillis(),
            durationSeconds = _elapsedSeconds.value,
            peakViewers = _peakViewers.value,
            totalLikes = _likeCount.value,
            totalGifts = _giftsReceivedCount.value,
            coinsEarned = _coinsEarnedInStream.value,
            audienceTone = _config.value.audienceTone.displayName,
            notes = "Rehearsal live simulation with ${_peakViewers.value} peak viewers."
        )

        _streamFinishedSummary.value = summary

        viewModelScope.launch {
            repository.saveSession(summary)
            repository.addCoins(_coinsEarnedInStream.value)
            repository.updateStreamStats(_peakViewers.value)
            onComplete(summary)
        }
    }
}
