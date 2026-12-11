package com.neonchat.app.data

import android.content.Context
import com.neonchat.app.model.CallLogEntry
import com.neonchat.app.model.CallStatus
import com.neonchat.app.model.ChatMessage
import com.neonchat.app.model.ChatThread
import com.neonchat.app.model.DeliveryStatus
import com.neonchat.app.model.MessageType
import com.neonchat.app.model.NeonChatStoreState
import com.neonchat.app.model.UserProfile
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class NeonChatRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun loadState(): NeonChatStoreState {
        val raw = prefs.getString(KEY_STATE, null)
        if (!raw.isNullOrBlank()) {
            runCatching {
                return json.decodeFromString<NeonChatStoreState>(raw)
            }
        }
        val initial = createSeedState()
        saveState(initial)
        return initial
    }

    fun saveState(state: NeonChatStoreState) {
        prefs.edit().putString(KEY_STATE, json.encodeToString(state)).apply()
    }

    fun currentTimeLabel(): String {
        return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
    }

    fun newId(prefix: String): String = "${prefix}_${UUID.randomUUID().toString().take(8)}"

    companion object {
        private const val PREFS_NAME = "neon_chat_store"
        private const val KEY_STATE = "store_state_v1"

        private val sampleWaveA = listOf(0.25f, 0.55f, 0.85f, 0.45f, 0.92f, 0.68f, 0.35f, 0.78f, 0.95f, 0.50f, 0.38f, 0.72f, 0.60f, 0.30f)
        private val sampleWaveB = listOf(0.40f, 0.70f, 0.42f, 0.88f, 0.62f, 0.34f, 0.75f, 0.90f, 0.52f, 0.65f, 0.80f, 0.46f, 0.30f, 0.58f)

        fun createSeedState(): NeonChatStoreState {
            val threads = listOf(
                ChatThread(
                    id = "chat_zara",
                    peerName = "Zara Khan",
                    peerHandle = "@zarakhan",
                    avatarInitials = "ZK",
                    avatarColorIndex = 0,
                    lastMessagePreview = "Voice message (0:14)",
                    lastTimestamp = "10:42 AM",
                    unreadCount = 0,
                    isFavorite = true,
                    customListName = "Friends",
                    messages = listOf(
                        ChatMessage(
                            id = "m_1",
                            senderIsMe = false,
                            type = MessageType.TEXT,
                            text = "Hey! Did you push the latest Neon Chat update yet?",
                            timestamp = "10:36 AM",
                            deliveryStatus = DeliveryStatus.SEEN
                        ),
                        ChatMessage(
                            id = "m_2",
                            senderIsMe = true,
                            type = MessageType.TEXT,
                            text = "Yes! Added the permanent download link and WhatsApp light bubbles.",
                            timestamp = "10:38 AM",
                            deliveryStatus = DeliveryStatus.SEEN
                        ),
                        ChatMessage(
                            id = "m_3",
                            senderIsMe = false,
                            type = MessageType.VOICE,
                            text = "Voice message",
                            timestamp = "10:40 AM",
                            durationSeconds = 14,
                            waveformBars = sampleWaveA,
                            deliveryStatus = DeliveryStatus.SEEN
                        ),
                        ChatMessage(
                            id = "m_4",
                            senderIsMe = true,
                            type = MessageType.VOICE,
                            text = "Voice message",
                            timestamp = "10:41 AM",
                            durationSeconds = 9,
                            waveformBars = sampleWaveB,
                            deliveryStatus = DeliveryStatus.SEEN
                        ),
                        ChatMessage(
                            id = "m_5",
                            senderIsMe = false,
                            type = MessageType.CALL,
                            text = "Voice call",
                            timestamp = "10:42 AM",
                            callStatus = CallStatus.INCOMING,
                            deliveryStatus = DeliveryStatus.SEEN
                        )
                    )
                ),
                ChatThread(
                    id = "chat_bilal",
                    peerName = "Bilal Ahmed",
                    peerHandle = "@bilalahmed",
                    avatarInitials = "BA",
                    avatarColorIndex = 1,
                    lastMessagePreview = "Let's test the voice call banner.",
                    lastTimestamp = "9:15 AM",
                    unreadCount = 2,
                    customListName = "Work",
                    messages = listOf(
                        ChatMessage(
                            id = "m_b1",
                            senderIsMe = false,
                            type = MessageType.CALL,
                            text = "Voice call",
                            timestamp = "9:10 AM",
                            callStatus = CallStatus.NO_ANSWER,
                            deliveryStatus = DeliveryStatus.DELIVERED
                        ),
                        ChatMessage(
                            id = "m_b2",
                            senderIsMe = false,
                            type = MessageType.TEXT,
                            text = "Let's test the voice call banner.",
                            timestamp = "9:15 AM",
                            deliveryStatus = DeliveryStatus.DELIVERED
                        )
                    )
                ),
                ChatThread(
                    id = "chat_sana",
                    peerName = "Sana Mir",
                    peerHandle = "@sanamir",
                    avatarInitials = "SM",
                    avatarColorIndex = 2,
                    lastMessagePreview = "Photo • Design preview",
                    lastTimestamp = "Yesterday",
                    unreadCount = 0,
                    customListName = "Family",
                    messages = listOf(
                        ChatMessage(
                            id = "m_s1",
                            senderIsMe = false,
                            type = MessageType.PHOTO,
                            text = "Shared a photo: Layout preview",
                            timestamp = "Yesterday",
                            deliveryStatus = DeliveryStatus.SEEN
                        ),
                        ChatMessage(
                            id = "m_s2",
                            senderIsMe = true,
                            type = MessageType.TEXT,
                            text = "Looks super clean!",
                            timestamp = "Yesterday",
                            deliveryStatus = DeliveryStatus.DELIVERED
                        )
                    )
                ),
                ChatThread(
                    id = "chat_hamza",
                    peerName = "Hamza Tariq",
                    peerHandle = "@hamzatariq",
                    avatarInitials = "HT",
                    avatarColorIndex = 3,
                    lastMessagePreview = "Locked private notes",
                    lastTimestamp = "Mon",
                    unreadCount = 0,
                    isLocked = true,
                    messages = listOf(
                        ChatMessage(
                            id = "m_h1",
                            senderIsMe = true,
                            type = MessageType.TEXT,
                            text = "Keep this chat locked with PIN 1234.",
                            timestamp = "Mon",
                            deliveryStatus = DeliveryStatus.SEEN
                        )
                    )
                )
            )

            val calls = listOf(
                CallLogEntry(
                    id = "call_1",
                    threadId = "chat_zara",
                    peerName = "Zara Khan",
                    peerHandle = "@zarakhan",
                    status = CallStatus.INCOMING,
                    timestamp = "Today, 10:42 AM",
                    isOutgoing = false
                ),
                CallLogEntry(
                    id = "call_2",
                    threadId = "chat_bilal",
                    peerName = "Bilal Ahmed",
                    peerHandle = "@bilalahmed",
                    status = CallStatus.NO_ANSWER,
                    timestamp = "Today, 9:10 AM",
                    isOutgoing = true
                ),
                CallLogEntry(
                    id = "call_3",
                    threadId = "chat_sana",
                    peerName = "Sana Mir",
                    peerHandle = "@sanamir",
                    status = CallStatus.MISSED,
                    timestamp = "Yesterday, 6:20 PM",
                    isOutgoing = false
                )
            )

            return NeonChatStoreState(
                profile = UserProfile(),
                threads = threads,
                calls = calls
            )
        }
    }
}
