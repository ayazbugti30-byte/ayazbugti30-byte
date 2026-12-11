package com.neonchat.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddToHomeScreen
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neonchat.app.model.CallStatus
import com.neonchat.app.model.ChatMessage
import com.neonchat.app.model.ChatThread
import com.neonchat.app.model.DeliveryStatus
import com.neonchat.app.model.MessageType
import com.neonchat.app.ui.components.AddToListDialog
import com.neonchat.app.ui.components.PinEntryDialog
import com.neonchat.app.ui.components.UserAvatarBadge
import com.neonchat.app.ui.components.VoiceWaveformPlayer
import com.neonchat.app.ui.components.WhatsAppDoodleBackground
import com.neonchat.app.ui.theme.LocalNeonChatPalette
import com.neonchat.app.ui.theme.PureWhite
import com.neonchat.app.viewmodel.ChatFilter
import com.neonchat.app.viewmodel.NeonChatUiState

@Composable
fun ChatsTabScreen(
    uiState: NeonChatUiState,
    onSearchChange: (String) -> Unit,
    onSelectFilter: (ChatFilter) -> Unit,
    onSelectCustomList: (String?) -> Unit,
    onOpenChat: (String) -> Unit,
    onLongPressChat: (String) -> Unit,
    onDismissActionBar: () -> Unit,
    onToggleSideMenu: (Boolean) -> Unit,
    onAddShortcut: (String) -> Unit,
    onToggleLockChat: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenAddToList: (String) -> Unit,
    onClearChat: (String) -> Unit,
    onToggleBlock: (String) -> Unit,
    onDeleteChat: (String) -> Unit,
    onSubmitPin: (String) -> Unit,
    onDismissPin: () -> Unit,
    onLockSession: () -> Unit,
    onAssignToList: (String, String) -> Unit,
    onDismissListDialog: () -> Unit
) {
    val palette = LocalNeonChatPalette.current
    val selectedThread = uiState.store.threads.firstOrNull { it.id == uiState.selectedThreadIdForAction }

    val filteredThreads = remember(
        uiState.store.threads,
        uiState.searchQuery,
        uiState.activeFilter,
        uiState.activeCustomList,
        uiState.lockedChatsUnlocked
    ) {
        uiState.store.threads.filter { thread ->
            val matchesQuery = uiState.searchQuery.isBlank() ||
                thread.peerName.contains(uiState.searchQuery, ignoreCase = true) ||
                thread.lastMessagePreview.contains(uiState.searchQuery, ignoreCase = true)

            val matchesFilter = when {
                uiState.activeCustomList != null ->
                    thread.customListName == uiState.activeCustomList && !thread.isLocked
                uiState.activeFilter == ChatFilter.LOCKED ->
                    thread.isLocked && uiState.lockedChatsUnlocked
                uiState.activeFilter == ChatFilter.FAVORITES ->
                    thread.isFavorite && !thread.isLocked
                uiState.activeFilter == ChatFilter.UNREAD ->
                    thread.unreadCount > 0 && !thread.isLocked
                else -> !thread.isLocked
            }
            matchesQuery && matchesFilter
        }
    }

    val lockedCount = remember(uiState.store.threads) {
        uiState.store.threads.count { it.isLocked }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (selectedThread != null) {
            // Thin top action bar when a chat is selected or long-pressed
            Surface(
                color = palette.topBarActionBg,
                tonalElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("chat_selection_top_bar")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp)
                ) {
                    IconButton(
                        onClick = onDismissActionBar,
                        modifier = Modifier.testTag("close_selection_bar_button")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close selection")
                    }
                    Text(
                        text = selectedThread.peerName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { onToggleFavorite(selectedThread.id) },
                        modifier = Modifier.testTag("top_bar_favorite_button")
                    ) {
                        Icon(
                            imageVector = if (selectedThread.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Toggle Favorite"
                        )
                    }
                    IconButton(
                        onClick = { onToggleLockChat(selectedThread.id) },
                        modifier = Modifier.testTag("top_bar_lock_button")
                    ) {
                        Icon(
                            imageVector = if (selectedThread.isLocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                            contentDescription = "Lock Chat"
                        )
                    }
                    IconButton(
                        onClick = { onDeleteChat(selectedThread.id) },
                        modifier = Modifier.testTag("top_bar_delete_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete Chat"
                        )
                    }
                    Box {
                        IconButton(
                            onClick = { onToggleSideMenu(!uiState.showSideActionMenu) },
                            modifier = Modifier.testTag("top_bar_more_options_button")
                        ) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "More chat options")
                        }
                        ChatActionsSideMenu(
                            expanded = uiState.showSideActionMenu,
                            thread = selectedThread,
                            onDismiss = { onToggleSideMenu(false) },
                            onAddShortcut = { onAddShortcut(selectedThread.id) },
                            onToggleLock = { onToggleLockChat(selectedThread.id) },
                            onToggleFavorite = { onToggleFavorite(selectedThread.id) },
                            onAddToList = { onOpenAddToList(selectedThread.id) },
                            onClearChat = { onClearChat(selectedThread.id) },
                            onToggleBlock = { onToggleBlock(selectedThread.id) },
                            onDeleteChat = { onDeleteChat(selectedThread.id) }
                        )
                    }
                }
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Neon Chat",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                if (uiState.lockedChatsUnlocked) {
                    TextButton(
                        onClick = onLockSession,
                        modifier = Modifier.testTag("re_lock_chats_button")
                    ) {
                        Icon(
                            Icons.Filled.Lock,
                            contentDescription = "Hide locked chats",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Hide Locked")
                    }
                }
            }
        }

        // Search field
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search chats...") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("chats_search_input")
        )

        // Filter chips row
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            FilterChip(
                selected = uiState.activeFilter == ChatFilter.ALL && uiState.activeCustomList == null,
                onClick = { onSelectFilter(ChatFilter.ALL) },
                label = { Text("All") },
                modifier = Modifier.testTag("filter_chip_all")
            )
            FilterChip(
                selected = uiState.activeFilter == ChatFilter.UNREAD,
                onClick = { onSelectFilter(ChatFilter.UNREAD) },
                label = { Text("Unread") },
                modifier = Modifier.testTag("filter_chip_unread")
            )
            FilterChip(
                selected = uiState.activeFilter == ChatFilter.FAVORITES,
                onClick = { onSelectFilter(ChatFilter.FAVORITES) },
                label = { Text("Favorites") },
                modifier = Modifier.testTag("filter_chip_favorites")
            )
            if (lockedCount > 0) {
                FilterChip(
                    selected = uiState.activeFilter == ChatFilter.LOCKED,
                    onClick = { onSelectFilter(ChatFilter.LOCKED) },
                    leadingIcon = {
                        Icon(
                            imageVector = if (uiState.lockedChatsUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                            contentDescription = "Locked chats",
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text("Locked ($lockedCount)") },
                    modifier = Modifier.testTag("filter_chip_locked")
                )
            }
            uiState.store.customLists.forEach { listName ->
                FilterChip(
                    selected = uiState.activeCustomList == listName,
                    onClick = {
                        if (uiState.activeCustomList == listName) onSelectCustomList(null)
                        else onSelectCustomList(listName)
                    },
                    label = { Text(listName) },
                    modifier = Modifier.testTag("filter_chip_list_$listName")
                )
            }
        }

        if (lockedCount > 0 && !uiState.lockedChatsUnlocked && uiState.activeFilter == ChatFilter.ALL && uiState.activeCustomList == null) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clickable { onSelectFilter(ChatFilter.LOCKED) }
                    .testTag("locked_chats_banner")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Locked chats",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Locked chats ($lockedCount)",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "PIN required",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(filteredThreads, key = { it.id }) { thread ->
                ChatListRow(
                    thread = thread,
                    isSelected = thread.id == uiState.selectedThreadIdForAction,
                    onClick = {
                        if (uiState.selectedThreadIdForAction != null) {
                            onDismissActionBar()
                        } else {
                            onOpenChat(thread.id)
                        }
                    },
                    onLongPress = { onLongPressChat(thread.id) },
                    onMoreClick = { onLongPressChat(thread.id) }
                )
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                    modifier = Modifier.padding(start = 76.dp, end = 16.dp)
                )
            }
        }
    }

    if (uiState.showPinDialog) {
        PinEntryDialog(
            errorText = uiState.pinError,
            onDismiss = onDismissPin,
            onSubmit = onSubmitPin
        )
    }

    val listDialogThreadId = uiState.showAddToListDialogForThreadId
    if (listDialogThreadId != null) {
        val targetThread = uiState.store.threads.firstOrNull { it.id == listDialogThreadId }
        AddToListDialog(
            existingLists = uiState.store.customLists,
            currentList = targetThread?.customListName,
            onDismiss = onDismissListDialog,
            onSelectList = { listName -> onAssignToList(listDialogThreadId, listName) }
        )
    }
}

@Composable
private fun ChatActionsSideMenu(
    expanded: Boolean,
    thread: ChatThread,
    onDismiss: () -> Unit,
    onAddShortcut: () -> Unit,
    onToggleLock: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToList: () -> Unit,
    onClearChat: () -> Unit,
    onToggleBlock: () -> Unit,
    onDeleteChat: () -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("chat_side_popup_menu")
    ) {
        DropdownMenuItem(
            text = { Text(if (thread.hasShortcut) "Remove chat shortcut" else "Add chat shortcut") },
            leadingIcon = { Icon(Icons.Filled.AddToHomeScreen, contentDescription = null) },
            onClick = onAddShortcut,
            modifier = Modifier.testTag("menu_add_chat_shortcut")
        )
        DropdownMenuItem(
            text = { Text(if (thread.isLocked) "Unlock chat" else "Lock chat") },
            leadingIcon = { Icon(if (thread.isLocked) Icons.Filled.LockOpen else Icons.Filled.Lock, contentDescription = null) },
            onClick = onToggleLock,
            modifier = Modifier.testTag("menu_lock_chat")
        )
        DropdownMenuItem(
            text = { Text(if (thread.isFavorite) "Remove from Favorites" else "Add to Favorites") },
            leadingIcon = { Icon(Icons.Filled.Star, contentDescription = null) },
            onClick = onToggleFavorite,
            modifier = Modifier.testTag("menu_add_to_favorites")
        )
        DropdownMenuItem(
            text = { Text("Add to list") },
            leadingIcon = { Icon(Icons.AutoMirrored.Filled.PlaylistAdd, contentDescription = null) },
            onClick = onAddToList,
            modifier = Modifier.testTag("menu_add_to_list")
        )
        DropdownMenuItem(
            text = { Text("Clear chat") },
            leadingIcon = { Icon(Icons.Filled.CleaningServices, contentDescription = null) },
            onClick = onClearChat,
            modifier = Modifier.testTag("menu_clear_chat")
        )
        DropdownMenuItem(
            text = { Text(if (thread.isBlockedByMe) "Unblock" else "Block") },
            leadingIcon = { Icon(Icons.Filled.Block, contentDescription = null) },
            onClick = onToggleBlock,
            modifier = Modifier.testTag("menu_block_chat")
        )
        DropdownMenuItem(
            text = { Text("Delete chat", color = MaterialTheme.colorScheme.error) },
            leadingIcon = {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            onClick = onDeleteChat,
            modifier = Modifier.testTag("menu_delete_chat")
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatListRow(
    thread: ChatThread,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    onMoreClick: () -> Unit
) {
    val palette = LocalNeonChatPalette.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isSelected) palette.topBarActionBg else Color.Transparent)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongPress
            )
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("chat_row_${thread.id}")
    ) {
        UserAvatarBadge(
            initials = thread.avatarInitials,
            colorIndex = thread.avatarColorIndex,
            size = 48.dp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = thread.peerName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (thread.isFavorite) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Favorite",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                if (thread.isBlockedByMe) {
                    Icon(
                        imageVector = Icons.Filled.Block,
                        contentDescription = "Blocked",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = thread.lastTimestamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (thread.unreadCount > 0) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (thread.customListName != null) "[${thread.customListName}] ${thread.lastMessagePreview}" else thread.lastMessagePreview,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (thread.unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondary)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = thread.unreadCount.toString(),
                            color = PureWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        IconButton(
            onClick = onMoreClick,
            modifier = Modifier.testTag("chat_row_menu_${thread.id}")
        ) {
            Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = "Chat options for ${thread.peerName}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ChatDetailScreen(
    thread: ChatThread,
    userInitials: String,
    uiState: NeonChatUiState,
    onBack: () -> Unit,
    onSendText: (String) -> Unit,
    onSendVoice: () -> Unit,
    onSendPhoto: () -> Unit,
    onToggleVoicePlay: (ChatMessage) -> Unit,
    onSeekVoice: (String, Float) -> Unit,
    onJoinCall: () -> Unit,
    onDeleteMessage: (String) -> Unit,
    onToggleBlock: () -> Unit,
    onToggleSimulatePeerBlocked: () -> Unit,
    onClearChat: () -> Unit
) {
    BackHandler(onBack = onBack)

    val palette = LocalNeonChatPalette.current
    var draft by remember { mutableStateOf("") }
    var showOverflow by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(thread.messages.size) {
        if (thread.messages.isNotEmpty()) {
            listState.animateScrollToItem(thread.messages.lastIndex)
        }
    }

    val lastSeenOutgoingId = remember(thread.messages) {
        thread.messages.lastOrNull { it.senderIsMe && it.deliveryStatus == DeliveryStatus.SEEN && it.type != MessageType.DELETED }?.id
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Chat top bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("chat_detail_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to chats")
                }
                UserAvatarBadge(
                    initials = thread.avatarInitials,
                    colorIndex = thread.avatarColorIndex,
                    size = 40.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = thread.peerName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (thread.isBlockedByMe) "Blocked" else thread.peerHandle,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (thread.isBlockedByMe) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onJoinCall,
                    modifier = Modifier.testTag("chat_detail_call_button")
                ) {
                    Icon(Icons.Filled.Call, contentDescription = "Start voice call")
                }
                Box {
                    IconButton(
                        onClick = { showOverflow = true },
                        modifier = Modifier.testTag("chat_detail_menu_button")
                    ) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "Conversation actions")
                    }
                    DropdownMenu(
                        expanded = showOverflow,
                        onDismissRequest = { showOverflow = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(if (thread.isBlockedByMe) "Unblock user" else "Block user") },
                            onClick = {
                                showOverflow = false
                                onToggleBlock()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(if (thread.hasBlockedMe) "Restore peer access" else "Preview blocked banner") },
                            onClick = {
                                showOverflow = false
                                onToggleSimulatePeerBlocked()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Clear chat") },
                            onClick = {
                                showOverflow = false
                                onClearChat()
                            }
                        )
                    }
                }
            }
        }

        // Messages + Doodle Wallpaper
        WhatsAppDoodleBackground(modifier = Modifier.weight(1f)) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(thread.messages, key = { it.id }) { msg ->
                    ChatMessageBubble(
                        message = msg,
                        senderInitials = if (msg.senderIsMe) userInitials else thread.avatarInitials,
                        senderColorIndex = if (msg.senderIsMe) 0 else thread.avatarColorIndex,
                        isPlaying = uiState.playingVoiceMessageId == msg.id,
                        playbackProgress = uiState.voicePlaybackProgress[msg.id] ?: 0f,
                        showSeenLabel = msg.id == lastSeenOutgoingId,
                        onToggleVoicePlay = { onToggleVoicePlay(msg) },
                        onSeekVoice = { p -> onSeekVoice(msg.id, p) },
                        onJoinCall = onJoinCall,
                        onDeleteMessage = { onDeleteMessage(msg.id) }
                    )
                }
            }
        }

        // Blocked user strip / pop-up banner
        if (thread.hasBlockedMe || thread.isBlockedByMe) {
            Surface(
                color = palette.blockedStripBg,
                tonalElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("blocked_user_strip")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Block,
                        contentDescription = "Blocked notice",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (thread.hasBlockedMe) {
                            "You have been blocked. Messages and calls cannot be delivered."
                        } else {
                            "You blocked ${thread.peerName}. Unblock to resume messages & calls."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    if (thread.isBlockedByMe) {
                        TextButton(
                            onClick = onToggleBlock,
                            modifier = Modifier.testTag("unblock_strip_button")
                        ) {
                            Text("Unblock")
                        }
                    }
                }
            }
        } else {
            // Message input bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    IconButton(
                        onClick = onSendPhoto,
                        modifier = Modifier.testTag("attach_photo_button")
                    ) {
                        Icon(Icons.Filled.Image, contentDescription = "Send photo")
                    }
                    TextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text("Message") },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        colors = TextFieldDefaults.colors(
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("message_input_field")
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    if (draft.isBlank()) {
                        IconButton(
                            onClick = onSendVoice,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .testTag("send_voice_note_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Mic,
                                contentDescription = "Send voice message",
                                tint = PureWhite
                            )
                        }
                    } else {
                        IconButton(
                            onClick = {
                                onSendText(draft)
                                draft = ""
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .testTag("send_text_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send message",
                                tint = PureWhite
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatMessageBubble(
    message: ChatMessage,
    senderInitials: String,
    senderColorIndex: Int,
    isPlaying: Boolean,
    playbackProgress: Float,
    showSeenLabel: Boolean,
    onToggleVoicePlay: () -> Unit,
    onSeekVoice: (Float) -> Unit,
    onJoinCall: () -> Unit,
    onDeleteMessage: () -> Unit
) {
    val palette = LocalNeonChatPalette.current
    val isMe = message.senderIsMe
    val bubbleBg = if (isMe) palette.sentBubble else palette.receivedBubble
    val bubbleText = if (isMe) palette.sentText else palette.receivedText
    val subText = palette.secondaryText
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Column(
        horizontalAlignment = if (isMe) Alignment.End else Alignment.Start,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (message.type == MessageType.CALL) {
            Surface(
                color = palette.callBannerBg,
                shape = RoundedCornerShape(14.dp),
                tonalElevation = 1.dp,
                modifier = Modifier
                    .widthIn(max = 310.dp)
                    .combinedClickable(
                        onClick = {},
                        onLongClick = { showDeleteConfirm = true }
                    )
                    .testTag("call_banner_${message.id}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = "Voice call",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Voice call",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${message.callStatus.label} • ${message.timestamp}",
                            style = MaterialTheme.typography.labelMedium,
                            color = subText
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onJoinCall,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("join_call_button_${message.id}")
                    ) {
                        Text("Join Call", fontSize = 12.sp)
                    }
                }
            }
        } else {
            Surface(
                color = bubbleBg,
                shape = RoundedCornerShape(
                    topStart = 14.dp,
                    topEnd = 14.dp,
                    bottomStart = if (isMe) 14.dp else 4.dp,
                    bottomEnd = if (isMe) 4.dp else 14.dp
                ),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .widthIn(min = 120.dp, max = 300.dp)
                    .combinedClickable(
                        onClick = {},
                        onLongClick = {
                            if (message.type != MessageType.DELETED) {
                                showDeleteConfirm = true
                            }
                        }
                    )
                    .testTag("message_bubble_${message.id}")
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    when (message.type) {
                        MessageType.DELETED -> {
                            Text(
                                text = "Message permanently deleted",
                                style = MaterialTheme.typography.bodyMedium,
                                fontStyle = FontStyle.Italic,
                                color = subText
                            )
                        }
                        MessageType.VOICE -> {
                            // Symmetrical voice message design with circular avatar + blue mic indicator + waveform
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (!isMe) {
                                    UserAvatarBadge(
                                        initials = senderInitials,
                                        colorIndex = senderColorIndex,
                                        size = 42.dp,
                                        showMicIndicator = true
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                VoiceWaveformPlayer(
                                    isPlaying = isPlaying,
                                    progress = playbackProgress,
                                    durationSeconds = message.durationSeconds,
                                    waveformBars = message.waveformBars,
                                    textColor = bubbleText,
                                    subTextColor = subText,
                                    onTogglePlay = onToggleVoicePlay,
                                    onSeek = onSeekVoice,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isMe) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    UserAvatarBadge(
                                        initials = senderInitials,
                                        colorIndex = senderColorIndex,
                                        size = 42.dp,
                                        showMicIndicator = true
                                    )
                                }
                            }
                        }
                        MessageType.PHOTO -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Image,
                                    contentDescription = "Photo attachment",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = message.text,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = bubbleText
                                )
                            }
                        }
                        else -> {
                            Text(
                                text = message.text,
                                style = MaterialTheme.typography.bodyLarge,
                                color = bubbleText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(3.dp))
                    Row(
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(
                            text = message.timestamp,
                            style = MaterialTheme.typography.labelSmall,
                            color = subText
                        )
                        if (isMe && message.type != MessageType.DELETED) {
                            Spacer(modifier = Modifier.width(4.dp))
                            val tickIcon = if (message.deliveryStatus == DeliveryStatus.SENT) {
                                Icons.Filled.Done
                            } else {
                                Icons.Filled.DoneAll
                            }
                            val tickTint = if (message.deliveryStatus == DeliveryStatus.SEEN) {
                                palette.verifiedBlue
                            } else {
                                palette.tickMuted
                            }
                            Icon(
                                imageVector = tickIcon,
                                contentDescription = "Delivery status ${message.deliveryStatus.name}",
                                tint = tickTint,
                                modifier = Modifier
                                    .size(16.dp)
                                    .testTag("message_tick_${message.id}")
                            )
                        }
                    }
                }
            }
        }

        if (showSeenLabel) {
            Text(
                text = "Seen",
                style = MaterialTheme.typography.labelSmall,
                color = palette.verifiedBlue,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .padding(top = 2.dp, end = 4.dp)
                    .testTag("seen_indicator_${message.id}")
            )
        }
    }

    if (showDeleteConfirm) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete message?") },
            text = { Text("This permanently deletes the message across the chat.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteMessage()
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
