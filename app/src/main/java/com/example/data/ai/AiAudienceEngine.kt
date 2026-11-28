package com.example.data.ai

import com.example.BuildConfig
import com.example.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import kotlin.random.Random

data class AudiencePersona(
    val username: String,
    val displayName: String,
    val avatarColorHex: String,
    val tone: AudienceTone,
    val badge: String? = null,
    val giftChance: Float = 0.05f
)

object AiAudienceEngine {

    val PERSONAS = listOf(
        AudiencePersona("pixel_queen", "PixelQueen ✨", "#E040FB", AudienceTone.POSITIVE, "VIP", 0.08f),
        AudiencePersona("sammy_tech", "Sammy C", "#00E5FF", AudienceTone.CURIOUS, null, 0.04f),
        AudiencePersona("chill_vibes99", "Chill Vibez", "#10B981", AudienceTone.NEUTRAL, null, 0.03f),
        AudiencePersona("hype_beast_x", "HYPE BEAST 🔥", "#FF2A85", AudienceTone.HYPE, "MOD", 0.12f),
        AudiencePersona("maya_art", "Maya 🎨", "#FFB800", AudienceTone.POSITIVE, "TOP FAN", 0.09f),
        AudiencePersona("meme_dealer", "MemeDealer 😂", "#7C4DFF", AudienceTone.FUNNY, null, 0.06f),
        AudiencePersona("zoe_creates", "Zoe ✨", "#EC4899", AudienceTone.FLIRTY, null, 0.07f),
        AudiencePersona("crypto_hawk", "Hawk", "#3B82F6", AudienceTone.CRITICAL, null, 0.02f),
        AudiencePersona("luna_starlight", "Luna 🌙", "#8B5CF6", AudienceTone.POSITIVE, "VIP", 0.10f),
        AudiencePersona("kevin_beats", "Kevin Beats 🎧", "#F97316", AudienceTone.FUNNY, null, 0.05f),
        AudiencePersona("charlie_irl", "Charlie", "#14B8A6", AudienceTone.CURIOUS, null, 0.04f),
        AudiencePersona("neon_runner", "NeonRunner", "#06B6D4", AudienceTone.HYPE, null, 0.06f),
        AudiencePersona("grace_notes", "Grace", "#A855F7", AudienceTone.POSITIVE, null, 0.05f),
        AudiencePersona("sarcastic_steve", "Steve", "#64748B", AudienceTone.CRITICAL, null, 0.02f),
        AudiencePersona("aria_vibes", "Aria 💫", "#F43F5E", AudienceTone.FLIRTY, "TOP FAN", 0.09f),
        AudiencePersona("david_code", "David Dev 💻", "#6366F1", AudienceTone.CURIOUS, null, 0.04f),
        AudiencePersona("tasha_fit", "Tasha 🏋️‍♀️", "#22C55E", AudienceTone.HYPE, null, 0.08f),
        AudiencePersona("retro_gamer", "8-Bit Retro", "#EF4444", AudienceTone.FUNNY, null, 0.05f),
        AudiencePersona("olivia_rose", "Olivia 🌸", "#F472B6", AudienceTone.POSITIVE, null, 0.06f),
        AudiencePersona("mark_wanders", "Mark Travels ✈️", "#FBBF24", AudienceTone.CURIOUS, null, 0.05f)
    )

    private val GENERIC_GREETINGS = listOf(
        "Hey everyone! Just tuned in 👋",
        "Wassup streamer!!",
        "Glad I caught you live today!",
        "Hello from Tokyo! 🗼",
        "Yo yo yo, what did I miss?",
        "Hey! Finally caught a live stream",
        "Greetings from California ☀️",
        "Hiii streamer! ✨"
    )

    private val GENERIC_COMPLIMENTS = listOf(
        "Love the aesthetic today!",
        "Your camera quality is so crisp 📸",
        "Great energy as always!",
        "That background setup is fire 🔥",
        "You always brighten my day!",
        "Looking radiant today! ✨",
        "Your mic audio is super clear!"
    )

    private val TONE_COMMENTS = mapOf(
        AudienceTone.POSITIVE to listOf(
            "So happy to be here with you all! ❤️",
            "You got this, streamer! Keep inspiring us",
            "This stream is the highlight of my evening",
            "Sending love from the chat! 🥰",
            "Proud of how far you've come!",
            "10/10 vibes right here ✨"
        ),
        AudienceTone.FUNNY to listOf(
            "Bro looking like a movie character in 4K 😂",
            "My cat stopped eating to watch this stream 🐱",
            "Chat is spamming faster than my Wi-Fi speed 💀",
            "Wait, you actually woke up before noon today?!",
            "Someone tell the streamer's lighting director they deserve a raise 🤣",
            "Who else is supposed to be studying right now? 🙋‍♂️"
        ),
        AudienceTone.CURIOUS to listOf(
            "What camera lens are you using for this stream?",
            "How long do you plan on staying live today?",
            "Can you tell us about your routine before going live?",
            "Are you working on any new projects this week?",
            "What music is playing in the background?",
            "Where do you see your channel in one year?"
        ),
        AudienceTone.FLIRTY to listOf(
            "Okay but why are you so charismatic today? 😉",
            "The screen is glowing and it's definitely you ✨",
            "Chat is lucky to have you streaming tonight!",
            "Stop looking directly at the camera, my heart can't take it haha 💕",
            "10 out of 10 stream presence right here 🔥"
        ),
        AudienceTone.HYPE to listOf(
            "LETS GOOOOOOOO CHAT SPAM Ws IN THE CHAT!! 🔥🔥🔥",
            "W STREAM W STREAM W STREAM!! 👑",
            "THE ENERGY IS INSANE TONIGHT! 🚀",
            "EVERYBODY HIT THAT LIKE BUTTON RIGHT NOW! 💥",
            "NEW RECORD TONIGHT LESSS GOOOO!! ⚡"
        ),
        AudienceTone.NEUTRAL to listOf(
            "Just chilling with the stream in the background",
            "Audio levels seem balanced on my headphones",
            "Relaxing stream, perfect for winding down",
            "Good evening chat",
            "Watching while having some coffee ☕"
        ),
        AudienceTone.CRITICAL to listOf(
            "Wait, what's your source on that?",
            "Chat hold on, let's hear the full explanation first",
            "Is the bitrate dropping a tiny bit or just my connection?",
            "Interesting claim, but have you tried the alternative?",
            "Let's see how this goes"
        ),
        AudienceTone.MIXED to listOf(
            "Loving the live! ❤️",
            "Haha chat is undefeated today 😂",
            "What's on the agenda for tonight?",
            "Spam those hearts! 💖",
            "Big fan from London! 👋"
        )
    )

    // Speech-to-chat contextual responses for real-time speech reactions
    private val CONTEXTUAL_PATTERNS = mapOf(
        listOf("college", "university", "campus", "exam", "study", "class", "degree", "school") to listOf(
            "How was campus today?",
            "Did anything interesting happen in class?",
            "Bro exams are so exhausting, hang in there! 📚",
            "Are you studying full-time or working too?",
            "What's your major again?",
            "Don't worry, you're gonna ace those finals! 💪"
        ),
        listOf("food", "dinner", "lunch", "breakfast", "eat", "cooking", "pizza", "burger", "hungry") to listOf(
            "What did you have to eat? Give us the food review! 🍕",
            "Now I'm starving thanks a lot streamer haha 😂",
            "Did you cook it yourself or order in?",
            "Nothing beats good comfort food after a long day",
            "Drop the recipe or location please! 🤤"
        ),
        listOf("gym", "workout", "fitness", "run", "lifting", "training", "exercise") to listOf(
            "No days off! Love the dedication 💪🔥",
            "Leg day or upper body today?",
            "The discipline is inspiring honestly!",
            "Drink plenty of water streamer! 💧",
            "Fitness gains coming in strong!"
        ),
        listOf("travel", "trip", "flight", "vacation", "city", "hotel", "airport", "beach") to listOf(
            "Where are you heading next? ✈️",
            "That sounds like an amazing adventure!",
            "Pack extra chargers, travel essentials!",
            "Are you doing a travel vlog about it?",
            "Enjoy the journey, take lots of pictures! 📸"
        ),
        listOf("tired", "exhausted", "sleep", "bed", "rest", "drained") to listOf(
            "Get some good sleep after the stream! Rest is important ❤️",
            "Don't push yourself too hard streamer!",
            "We appreciate you streaming even when tired 🙏",
            "Grab some herbal tea and relax",
            "Take care of your health first always!"
        ),
        listOf("game", "gaming", "play", "ranked", "stream", "lobby", "win") to listOf(
            "What game are we playing next? 🎮",
            "Clutch gameplay as always!",
            "Can chat join the lobby?",
            "W gamer energy in the chat 🔥",
            "What rank are you currently at?"
        ),
        listOf("tech", "camera", "phone", "setup", "pc", "laptop", "code", "ai") to listOf(
            "Specs check! What hardware are you running?",
            "Tech talk is my favorite part of the stream 💻",
            "Are you liking the new update?",
            "AI is moving so fast lately it's wild!",
            "Crisp 60fps quality right now!"
        )
    )

    fun getRandomPersona(tone: AudienceTone = AudienceTone.MIXED): AudiencePersona {
        val filtered = if (tone == AudienceTone.MIXED) {
            PERSONAS
        } else {
            PERSONAS.filter { it.tone == tone }.ifEmpty { PERSONAS }
        }
        return filtered.random()
    }

    fun generateRoutineComment(tone: AudienceTone): ChatMessage {
        val persona = getRandomPersona(tone)
        val roll = Random.nextInt(100)

        val text = when {
            roll < 25 -> GENERIC_GREETINGS.random()
            roll < 50 -> GENERIC_COMPLIMENTS.random()
            else -> {
                val list = TONE_COMMENTS[tone] ?: TONE_COMMENTS[AudienceTone.MIXED]!!
                list.random()
            }
        }

        return ChatMessage(
            senderName = persona.displayName,
            senderUsername = persona.username,
            avatarColorHex = persona.avatarColorHex,
            text = text,
            badge = persona.badge
        )
    }

    fun generateGiftMessage(): Pair<ChatMessage, GiftItem> {
        val persona = PERSONAS.random()
        val gift = GiftItem.ALL.random()
        val text = "Sent ${gift.emoji} ${gift.name}!"
        val message = ChatMessage(
            senderName = persona.displayName,
            senderUsername = persona.username,
            avatarColorHex = persona.avatarColorHex,
            text = text,
            isGift = true,
            giftType = gift,
            badge = "SUPPORTER"
        )
        return Pair(message, gift)
    }

    /**
     * Given user spoken text from speech-to-text, returns a series of contextual chat comments.
     * Uses offline intelligent keyword analysis, or calls Gemini if API key is provided!
     */
    suspend fun generateContextualResponses(
        userSpeech: String,
        tone: AudienceTone
    ): List<ChatMessage> = withContext(Dispatchers.IO) {
        val prompt = userSpeech.trim()
        if (prompt.isEmpty()) return@withContext emptyList()

        // 1. Try Gemini REST API if key is set
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY") {
            try {
                val geminiResponses = callGeminiForComments(prompt, tone, apiKey)
                if (geminiResponses.isNotEmpty()) {
                    return@withContext geminiResponses
                }
            } catch (e: Exception) {
                // Fall back gracefully to local offline NLP
            }
        }

        // 2. Offline NLP Contextual Matching
        val lower = prompt.lowercase()
        val matchedResponses = mutableListOf<String>()

        for ((keywords, responses) in CONTEXTUAL_PATTERNS) {
            if (keywords.any { lower.contains(it) }) {
                matchedResponses.addAll(responses.shuffled().take(2))
            }
        }

        if (matchedResponses.isEmpty()) {
            matchedResponses.add("Wait tell us more about that! 👀")
            matchedResponses.add("Chat is listening, keep going! ✨")
            matchedResponses.add("Haha I love how authentic this stream is ❤️")
            matchedResponses.add("What made you think about that just now?")
        }

        // Generate gradual messages with diverse personas
        matchedResponses.take(4).map { replyText ->
            val persona = getRandomPersona(tone)
            ChatMessage(
                senderName = persona.displayName,
                senderUsername = persona.username,
                avatarColorHex = persona.avatarColorHex,
                text = replyText,
                badge = persona.badge
            )
        }
    }

    private fun callGeminiForComments(
        userSpeech: String,
        tone: AudienceTone,
        apiKey: String
    ): List<ChatMessage> {
        val url = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.setRequestProperty("Content-Type", "application/json")
        conn.connectTimeout = 8000
        conn.readTimeout = 8000
        conn.doOutput = true

        val promptText = "The live streamer just said: \"$userSpeech\". " +
                "Generate 3 short, realistic, enthusiastic live stream chat comments from viewers with tone '$tone'. " +
                "Format as a JSON array of strings only (e.g. [\"comment 1\", \"comment 2\", \"comment 3\"]). Avoid unsafe or inappropriate content."

        val requestJson = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply { put("text", promptText) })
                    })
                })
            })
        }

        OutputStreamWriter(conn.outputStream).use { it.write(requestJson.toString()) }

        val responseCode = conn.responseCode
        if (responseCode == 200) {
            val responseText = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
            val root = JSONObject(responseText)
            val candidate = root.getJSONArray("candidates").getJSONObject(0)
            val rawText = candidate.getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text")

            val jsonArrayStr = rawText.substringAfter("[").substringBeforeLast("]")
            val items = "[$jsonArrayStr]"
            val parsedArray = JSONArray(items)
            val results = mutableListOf<ChatMessage>()
            for (i in 0 until parsedArray.length()) {
                val commentText = parsedArray.getString(i)
                val persona = getRandomPersona(tone)
                results.add(
                    ChatMessage(
                        senderName = persona.displayName,
                        senderUsername = persona.username,
                        avatarColorHex = persona.avatarColorHex,
                        text = commentText,
                        badge = persona.badge
                    )
                )
            }
            return results
        }
        return emptyList()
    }
}
