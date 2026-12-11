package com.neonchat.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neonchat.app.data.NeonChatRepository
import com.neonchat.app.model.CallLogEntry
import com.neonchat.app.model.CallStatus
import com.neonchat.app.model.ChatMessage
import com.neonchat.app.model.ChatThread
import com.neonchat.app.model.DeliveryStatus
import com.neonchat.app.model.MessageType
import com.neonchat.app.model.NeonChatStoreState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ChatFilter {
    ALL,
    UNREAD,
    FAVORITES,
    LOCKED
}

data class ActiveCallUi(
    val threadId: String,
    val peerName: String,
    val statusText: String,
    val elapsedSeconds: Int = 0
)

data class NeonChatUiState(
    val store: NeonChatStoreState = NeonChatStoreState(),
    val activeThreadId: String? = null,
    val selectedThreadIdForAction: String? = null,
    val showSideActionMenu: Boolean = false,
    val searchQuery: String = "",
    val activeFilter: ChatFilter = ChatFilter.ALL,
    val activeCustomList: String? = null,
    val lockedChatsUnlocked: Boolean = false,
    val pendingUnlockActionThreadId: String? = null,
    val showPinDialog: Boolean = false,
    val pinError: String? = null,
    val showAddToListDialogForThreadId: String? = null,
    val playingVoiceMessageId: String? = null,
    val voicePlaybackProgress: Map<String, Float> = emptyMap(),
    val activeCall: ActiveCallUi? = null,
    val snackbarMessage: String? = null
)

class NeonChatViewModel(
    private val repository: NeonChatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        NeonChatUiState(store = repository.loadState())
    )
    val uiState: StateFlow<NeonChatUiState> = _uiState.asStateFlow()

    private var voiceJob: Job? = null
    private var callJob: Job? = null

    private fun updateStore(transform: (NeonChatStoreState) -> NeonChatStoreState) {
        _uiState.update { current ->
            val updated = transform(current.store)
            repository.saveState(updated)
            current.copy(store = updated)
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectFilter(filter: ChatFilter) {
        if (filter == ChatFilter.LOCKED && !_uiState.value.lockedChatsUnlocked) {
            _uiState.update {
                it.copy(
                    showPinDialog = true,
                    pendingUnlockActionThreadId = null,
                    pinError = null
                )
            }
            return
        }
        _uiState.update {
            it.copy(activeFilter = filter, activeCustomList = null)
        }
    }

    fun selectCustomListFilter(listName: String?) {
        _uiState.update {
            it.copy(activeFilter = ChatFilter.ALL, activeCustomList = listName)
        }
    }

    fun selectThreadForAction(threadId: String, openSideMenu: Boolean = true) {
        _uiState.update {
            it.copy(
                selectedThreadIdForAction = threadId,
                showSideActionMenu = openSideMenu
            )
        }
    }

    fun dismissActionSelection() {
        _uiState.update {
            it.copy(selectedThreadIdForAction = null, showSideActionMenu = false)
        }
    }

    fun setSideActionMenuVisible(visible: Boolean) {
        _uiState.update { it.copy(showSideActionMenu = visible) }
    }

    fun openChat(threadId: String) {
        val thread = _uiState.value.store.threads.firstOrNull { it.id == threadId } ?: return
        if (thread.isLocked && !_uiState.value.lockedChatsUnlocked) {
            _uiState.update {
                it.copy(
                    showPinDialog = true,
                    pendingUnlockActionThreadId = threadId,
                    pinError = null,
                    selectedThreadIdForAction = null,
                    showSideActionMenu = false
                )
            }
            return
        }
        markThreadRead(threadId)
        _uiState.update {
            it.copy(
                activeThreadId = threadId,
                selectedThreadIdForAction = null,
                showSideActionMenu = false
            )
        }
    }

    fun closeChat() {
        _uiState.update { it.copy(activeThreadId = null) }
    }

    fun submitPin(pin: String) {
        val expectedPin = _uiState.value.store.profile.pinCode
        if (pin == expectedPin) {
            val targetId = _uiState.value.pendingUnlockActionThreadId
            _uiState.update {
                it.copy(
                    lockedChatsUnlocked = true,
                    showPinDialog = false,
                    pinError = null,
                    pendingUnlockActionThreadId = null,
                    activeFilter = if (targetId == null) ChatFilter.LOCKED else it.activeFilter,
                    activeThreadId = targetId ?: it.activeThreadId
                )
            }
            if (targetId != null) {
                markThreadRead(targetId)
            }
        } else {
            _uiState.update { it.copy(pinError = "Incorrect PIN. Try 1234.") }
        }
    }

    fun dismissPinDialog() {
        _uiState.update {
            it.copy(showPinDialog = false, pendingUnlockActionThreadId = null, pinError = null)
        }
    }

    fun lockHiddenChatsSession() {
        _uiState.update {
            it.copy(
                lockedChatsUnlocked = false,
                activeFilter = if (it.activeFilter == ChatFilter.LOCKED) ChatFilter.ALL else it.activeFilter
            )
        }
    }

    fun updateProfilePin(newPin: String) {
        if (newPin.length == 4 && newPin.all { it.isDigit() }) {
            updateStore { store ->
                store.copy(profile = store.profile.copy(pinCode = newPin))
            }
            _uiState.update { it.copy(snackbarMessage = "Chat lock PIN updated") }
        }
    }

    fun toggleDarkTheme() {
        updateStore { store ->
            store.copy(profile = store.profile.copy(useDarkTheme = !store.profile.useDarkTheme))
        }
    }

    private fun markThreadRead(threadId: String) {
        updateStore { store ->
            store.copy(
                threads = store.threads.map { thread ->
                    if (thread.id != threadId) thread
                    else thread.copy(
                        unreadCount = 0,
                        messages = thread.messages.map { msg ->
                            if (!msg.senderIsMe && msg.deliveryStatus != DeliveryStatus.SEEN) {
                                msg.copy(deliveryStatus = DeliveryStatus.SEEN)
                            } else msg
                        }
                    )
                }
            )
        }
    }

    fun toggleAddChatShortcut(threadId: String) {
        var added = false
        updateStore { store ->
            store.copy(
                threads = store.threads.map { thread ->
                    if (thread.id != threadId) thread
                    else {
                        added = !thread.hasShortcut
                        thread.copy(hasShortcut = added)
                    }
                }
            )
        }
        _uiState.update {
            it.copy(
                selectedThreadIdForAction = null,
                showSideActionMenu = false,
                snackbarMessage = if (added) "Chat shortcut added to home" else "Chat shortcut removed"
            )
        }
    }

    fun toggleLockChat(threadId: String) {
        var lockedNow = false
        updateStore { store ->
            store.copy(
                threads = store.threads.map { thread ->
                    if (thread.id != threadId) thread
                    else {
                        lockedNow = !thread.isLocked
                        thread.copy(isLocked = lockedNow)
                    }
                }
            )
        }
        _uiState.update {
            it.copy(
                selectedThreadIdForAction = null,
                showSideActionMenu = false,
                lockedChatsUnlocked = if (lockedNow) false else it.lockedChatsUnlocked,
                snackbarMessage = if (lockedNow) "Chat locked & hidden (PIN: ${_uiState.value.store.profile.pinCode})" else "Chat unlocked"
            )
        }
    }

    fun toggleFavorite(threadId: String) {
        var favNow = false
        updateStore { store ->
            store.copy(
                threads = store.threads.map { thread ->
                    if (thread.id != threadId) thread
                    else {
                        favNow = !thread.isFavorite
                        thread.copy(isFavorite = favNow)
                    }
                }
            )
        }
        _uiState.update {
            it.copy(
                selectedThreadIdForAction = null,
                showSideActionMenu = false,
                snackbarMessage = if (favNow) "Added to Favorites" else "Removed from Favorites"
            )
        }
    }

    fun openAddToListDialog(threadId: String) {
        _uiState.update {
            it.copy(
                showAddToListDialogForThreadId = threadId,
                showSideActionMenu = false
            )
        }
    }

    fun dismissAddToListDialog() {
        _uiState.update { it.copy(showAddToListDialogForThreadId = null) }
    }

    fun assignThreadToList(threadId: String, listName: String) {
        val clean = listName.trim()
        if (clean.isEmpty()) return
        updateStore { store ->
            val updatedLists = if (store.customLists.contains(clean)) store.customLists else store.customLists + clean
            store.copy(
                customLists = updatedLists,
                threads = store.threads.map { thread ->
                    if (thread.id == threadId) thread.copy(customListName = clean) else thread
                }
            )
        }
        _uiState.update {
            it.copy(
                showAddToListDialogForThreadId = null,
                selectedThreadIdForAction = null,
                snackbarMessage = "Added to $clean list"
            )
        }
    }

    fun clearChat(threadId: String) {
        updateStore { store ->
            store.copy(
                threads = store.threads.map { thread ->
                    if (thread.id != threadId) thread
                    else thread.copy(
                        messages = emptyList(),
                        lastMessagePreview = "Chat cleared",
                        unreadCount = 0
                    )
                }
            )
        }
        _uiState.update {
            it.copy(
                selectedThreadIdForAction = null,
                showSideActionMenu = false,
                snackbarMessage = "Messages, voice notes & photos cleared"
            )
        }
    }

    fun toggleBlockPeer(threadId: String) {
        var blockedNow = false
        updateStore { store ->
            store.copy(
                threads = store.threads.map { thread ->
                    if (thread.id != threadId) thread
                    else {
                        blockedNow = !thread.isBlockedByMe
                        thread.copy(isBlockedByMe = blockedNow)
                    }
                }
            )
        }
        _uiState.update {
            it.copy(
                selectedThreadIdForAction = null,
                showSideActionMenu = false,
                snackbarMessage = if (blockedNow) "User blocked. Messages & calls stopped." else "User unblocked. Sync restored."
            )
        }
    }

    fun toggleSimulatePeerBlockedMe(threadId: String) {
        updateStore { store ->
            store.copy(
                threads = store.threads.map { thread ->
                    if (thread.id != threadId) thread
                    else thread.copy(hasBlockedMe = !thread.hasBlockedMe)
                }
            )
        }
    }

    fun deleteChat(threadId: String) {
        updateStore { store ->
            store.copy(
                threads = store.threads.filterNot { it.id == threadId },
                calls = store.calls.filterNot { it.threadId == threadId }
            )
        }
        _uiState.update {
            it.copy(
                activeThreadId = if (it.activeThreadId == threadId) null else it.activeThreadId,
                selectedThreadIdForAction = null,
                showSideActionMenu = false,
                snackbarMessage = "Chat deleted permanently"
            )
        }
    }

    fun sendTextMessage(threadId: String, rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty()) return
        val thread = _uiState.value.store.threads.firstOrNull { it.id == threadId } ?: return
        if (thread.isBlockedByMe || thread.hasBlockedMe) {
            _uiState.update {
                it.copy(snackbarMessage = "Cannot deliver message while blocked")
            }
            return
        }
        val msgId = repository.newId("msg")
        val time = repository.currentTimeLabel()
        val message = ChatMessage(
            id = msgId,
            senderIsMe = true,
            type = MessageType.TEXT,
            text = text,
            timestamp = time,
            deliveryStatus = DeliveryStatus.SENT
        )
        appendMessage(threadId, message, text, time)
        scheduleReceiptProgression(threadId, msgId)
    }

    fun sendVoiceMessage(threadId: String, durationSec: Int = 8) {
        val thread = _uiState.value.store.threads.firstOrNull { it.id == threadId } ?: return
        if (thread.isBlockedByMe || thread.hasBlockedMe) {
            _uiState.update {
                it.copy(snackbarMessage = "Cannot send voice note while blocked")
            }
            return
        }
        val msgId = repository.newId("voice")
        val time = repository.currentTimeLabel()
        val bars = List(14) { index ->
            0.28f + ((index * 37 + durationSec * 13) % 65) / 100f
        }
        val message = ChatMessage(
            id = msgId,
            senderIsMe = true,
            type = MessageType.VOICE,
            text = "Voice message",
            timestamp = time,
            durationSeconds = durationSec,
            waveformBars = bars,
            deliveryStatus = DeliveryStatus.SENT
        )
        appendMessage(threadId, message, "Voice message (0:${durationSec.toString().padStart(2, '0')})", time)
        scheduleReceiptProgression(threadId, msgId)
    }

    fun sendPhotoMessage(threadId: String) {
        val thread = _uiState.value.store.threads.firstOrNull { it.id == threadId } ?: return
        if (thread.isBlockedByMe || thread.hasBlockedMe) return
        val msgId = repository.newId("photo")
        val time = repository.currentTimeLabel()
        val message = ChatMessage(
            id = msgId,
            senderIsMe = true,
            type = MessageType.PHOTO,
            text = "Shared a photo",
            timestamp = time,
            deliveryStatus = DeliveryStatus.SENT
        )
        appendMessage(threadId, message, "Photo", time)
        scheduleReceiptProgression(threadId, msgId)
    }

    private fun appendMessage(threadId: String, message: ChatMessage, preview: String, time: String) {
        updateStore { store ->
            store.copy(
                threads = store.threads.map { thread ->
                    if (thread.id != threadId) thread
                    else thread.copy(
                        messages = thread.messages + message,
                        lastMessagePreview = preview,
                        lastTimestamp = time
                    )
                }
            )
        }
    }

    private fun scheduleReceiptProgression(threadId: String, messageId: String) {
        viewModelScope.launch {
            delay(450)
            updateMessageDelivery(threadId, messageId, DeliveryStatus.DELIVERED)
            delay(900)
            updateMessageDelivery(threadId, messageId, DeliveryStatus.SEEN)
        }
    }

    private fun updateMessageDelivery(threadId: String, messageId: String, status: DeliveryStatus) {
        updateStore { store ->
            store.copy(
                threads = store.threads.map { thread ->
                    if (thread.id != threadId) thread
                    else thread.copy(
                        messages = thread.messages.map { msg ->
                            if (msg.id == messageId && msg.type != MessageType.DELETED) {
                                msg.copy(deliveryStatus = status)
                            } else msg
                        }
                    )
                }
            )
        }
    }

    fun deleteMessagePermanently(threadId: String, messageId: String) {
        updateStore { store ->
            store.copy(
                threads = store.threads.map { thread ->
                    if (thread.id != threadId) thread
                    else thread.copy(
                        messages = thread.messages.map { msg ->
                            if (msg.id != messageId) msg
                            else msg.copy(
                                type = MessageType.DELETED,
                                text = "Message permanently deleted",
                                durationSeconds = 0,
                                waveformBars = emptyList()
                            )
                        },
                        lastMessagePreview = "Message permanently deleted"
                    )
                }
            )
        }
    }

    fun toggleVoicePlayback(message: ChatMessage) {
        if (_uiState.value.playingVoiceMessageId == message.id) {
            voiceJob?.cancel()
            _uiState.update { it.copy(playingVoiceMessageId = null) }
            return
        }
        voiceJob?.cancel()
        val totalMs = (message.durationSeconds.coerceAtLeast(3)) * 1000L
        val startProgress = _uiState.value.voicePlaybackProgress[message.id] ?: 0f
        val resetProgress = if (startProgress >= 0.98f) 0f else startProgress

        _uiState.update { state ->
            state.copy(
                playingVoiceMessageId = message.id,
                voicePlaybackProgress = state.voicePlaybackProgress + (message.id to resetProgress)
            )
        }
        voiceJob = viewModelScope.launch {
            var current = resetProgress
            val stepMs = 80L
            val delta = stepMs.toFloat() / totalMs.toFloat()
            while (current < 1f) {
                delay(stepMs)
                current = (current + delta).coerceAtMost(1f)
                _uiState.update { state ->
                    state.copy(
                        voicePlaybackProgress = state.voicePlaybackProgress + (message.id to current)
                    )
                }
            }
            _uiState.update { state ->
                state.copy(
                    playingVoiceMessageId = null,
                    voicePlaybackProgress = state.voicePlaybackProgress + (message.id to 0f)
                )
            }
        }
    }

    fun seekVoiceMessage(messageId: String, progress: Float) {
        val clamped = progress.coerceIn(0f, 1f)
        _uiState.update { state ->
            state.copy(
                voicePlaybackProgress = state.voicePlaybackProgress + (messageId to clamped)
            )
        }
    }

    fun startOrJoinVoiceCall(threadId: String) {
        val thread = _uiState.value.store.threads.firstOrNull { it.id == threadId } ?: return
        if (thread.isBlockedByMe || thread.hasBlockedMe) {
            _uiState.update {
                it.copy(snackbarMessage = "Voice call blocked for this user")
            }
            return
        }
        val time = repository.currentTimeLabel()
        val newCallLog = CallLogEntry(
            id = repository.newId("call"),
            threadId = threadId,
            peerName = thread.peerName,
            peerHandle = thread.peerHandle,
            status = CallStatus.ACTIVE,
            timestamp = "Today, $time",
            isOutgoing = true
        )
        val callMsg = ChatMessage(
            id = repository.newId("callmsg"),
            senderIsMe = true,
            type = MessageType.CALL,
            text = "Voice call",
            timestamp = time,
            callStatus = CallStatus.INCOMING,
            deliveryStatus = DeliveryStatus.DELIVERED
        )
        updateStore { store ->
            store.copy(
                calls = listOf(newCallLog) + store.calls,
                threads = store.threads.map { t ->
                    if (t.id == threadId) t.copy(messages = t.messages + callMsg, lastMessagePreview = "Voice call", lastTimestamp = time)
                    else t
                }
            )
        }
        callJob?.cancel()
        _uiState.update {
            it.copy(activeCall = ActiveCallUi(threadId = threadId, peerName = thread.peerName, statusText = "Connected"))
        }
        callJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { state ->
                    val current = state.activeCall ?: return@update state
                    state.copy(activeCall = current.copy(elapsedSeconds = current.elapsedSeconds + 1))
                }
            }
        }
    }

    fun endActiveCall() {
        callJob?.cancel()
        _uiState.update { it.copy(activeCall = null) }
    }

    override fun onCleared() {
        super.onCleared()
        voiceJob?.cancel()
        callJob?.cancel()
    }
}
