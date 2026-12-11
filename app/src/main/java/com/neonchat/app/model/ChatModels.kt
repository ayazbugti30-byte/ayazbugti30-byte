package com.neonchat.app.model

import kotlinx.serialization.Serializable

@Serializable
enum class MessageType {
    TEXT,
    VOICE,
    CALL,
    PHOTO,
    DELETED
}

@Serializable
enum class DeliveryStatus {
    SENT,
    DELIVERED,
    SEEN
}

@Serializable
enum class CallStatus(val label: String) {
    NO_ANSWER("No answer"),
    INCOMING("Incoming"),
    MISSED("Missed"),
    ACTIVE("Ongoing call")
}

@Serializable
data class ChatMessage(
    val id: String,
    val senderIsMe: Boolean,
    val type: MessageType = MessageType.TEXT,
    val text: String = "",
    val timestamp: String = "",
    val durationSeconds: Int = 0,
    val waveformBars: List<Float> = emptyList(),
    val callStatus: CallStatus = CallStatus.NO_ANSWER,
    val deliveryStatus: DeliveryStatus = DeliveryStatus.SEEN
)

@Serializable
data class ChatThread(
    val id: String,
    val peerName: String,
    val peerHandle: String,
    val avatarInitials: String,
    val avatarColorIndex: Int = 0,
    val lastMessagePreview: String = "",
    val lastTimestamp: String = "",
    val unreadCount: Int = 0,
    val isFavorite: Boolean = false,
    val isLocked: Boolean = false,
    val isBlockedByMe: Boolean = false,
    val hasBlockedMe: Boolean = false,
    val hasShortcut: Boolean = false,
    val customListName: String? = null,
    val messages: List<ChatMessage> = emptyList()
)

@Serializable
data class CallLogEntry(
    val id: String,
    val threadId: String,
    val peerName: String,
    val peerHandle: String,
    val status: CallStatus,
    val timestamp: String,
    val isOutgoing: Boolean
)

@Serializable
data class UserProfile(
    val displayName: String = "Ayaz Bugti",
    val handle: String = "@ayazbugti100",
    val statusNote: String = "Available on Neon Chat",
    val pinCode: String = "1234",
    val useDarkTheme: Boolean = false
)

@Serializable
data class NeonChatStoreState(
    val profile: UserProfile = UserProfile(),
    val threads: List<ChatThread> = emptyList(),
    val calls: List<CallLogEntry> = emptyList(),
    val customLists: List<String> = listOf("Family", "Work", "Friends")
)
