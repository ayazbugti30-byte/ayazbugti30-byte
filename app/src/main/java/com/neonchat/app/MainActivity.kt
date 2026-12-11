package com.neonchat.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.neonchat.app.data.NeonChatRepository
import com.neonchat.app.ui.screens.ActiveVoiceCallBanner
import com.neonchat.app.ui.screens.CallsTabScreen
import com.neonchat.app.ui.screens.ChatDetailScreen
import com.neonchat.app.ui.screens.ChatsTabScreen
import com.neonchat.app.ui.screens.ProfileTabScreen
import com.neonchat.app.ui.theme.LocalNeonChatPalette
import com.neonchat.app.ui.theme.NeonChatTheme
import com.neonchat.app.viewmodel.NeonChatViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: NeonChatViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        NeonChatViewModel(NeonChatRepository(app.applicationContext))
                    }
                }
            )
            NeonChatRootApp(viewModel = viewModel)
        }
    }
}

@Composable
fun NeonChatRootApp(viewModel: NeonChatViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    NeonChatTheme(darkTheme = uiState.store.profile.useDarkTheme) {
        val palette = LocalNeonChatPalette.current
        val activeThread = uiState.store.threads.firstOrNull { it.id == uiState.activeThreadId }

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (activeThread == null) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NavigationBarItem(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            icon = {
                                Icon(
                                    Icons.AutoMirrored.Filled.Chat,
                                    contentDescription = "Chats",
                                    tint = palette.iconTint
                                )
                            },
                            label = { Text("Chats") },
                            modifier = Modifier.testTag("nav_tab_chats")
                        )
                        NavigationBarItem(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            icon = {
                                Icon(
                                    Icons.Filled.Call,
                                    contentDescription = "Calls",
                                    tint = palette.iconTint
                                )
                            },
                            label = { Text("Calls") },
                            modifier = Modifier.testTag("nav_tab_calls")
                        )
                        NavigationBarItem(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            icon = {
                                Icon(
                                    Icons.Filled.Person,
                                    contentDescription = "Profile",
                                    tint = palette.iconTint
                                )
                            },
                            label = { Text("Profile") },
                            modifier = Modifier.testTag("nav_tab_profile")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                val activeCall = uiState.activeCall
                if (activeCall != null) {
                    ActiveVoiceCallBanner(
                        activeCall = activeCall,
                        onEndCall = viewModel::endActiveCall
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    if (activeThread != null) {
                        ChatDetailScreen(
                            thread = activeThread,
                            userInitials = "AB",
                            uiState = uiState,
                            onBack = viewModel::closeChat,
                            onSendText = { text -> viewModel.sendTextMessage(activeThread.id, text) },
                            onSendVoice = { viewModel.sendVoiceMessage(activeThread.id) },
                            onSendPhoto = { viewModel.sendPhotoMessage(activeThread.id) },
                            onToggleVoicePlay = viewModel::toggleVoicePlayback,
                            onSeekVoice = viewModel::seekVoiceMessage,
                            onJoinCall = { viewModel.startOrJoinVoiceCall(activeThread.id) },
                            onDeleteMessage = { msgId -> viewModel.deleteMessagePermanently(activeThread.id, msgId) },
                            onToggleBlock = { viewModel.toggleBlockPeer(activeThread.id) },
                            onToggleSimulatePeerBlocked = { viewModel.toggleSimulatePeerBlockedMe(activeThread.id) },
                            onClearChat = { viewModel.clearChat(activeThread.id) }
                        )
                    } else {
                        when (selectedTab) {
                            0 -> ChatsTabScreen(
                                uiState = uiState,
                                onSearchChange = viewModel::onSearchQueryChange,
                                onSelectFilter = viewModel::selectFilter,
                                onSelectCustomList = viewModel::selectCustomListFilter,
                                onOpenChat = viewModel::openChat,
                                onLongPressChat = { id -> viewModel.selectThreadForAction(id, openSideMenu = true) },
                                onDismissActionBar = viewModel::dismissActionSelection,
                                onToggleSideMenu = viewModel::setSideActionMenuVisible,
                                onAddShortcut = viewModel::toggleAddChatShortcut,
                                onToggleLockChat = viewModel::toggleLockChat,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onOpenAddToList = viewModel::openAddToListDialog,
                                onClearChat = viewModel::clearChat,
                                onToggleBlock = viewModel::toggleBlockPeer,
                                onDeleteChat = viewModel::deleteChat,
                                onSubmitPin = viewModel::submitPin,
                                onDismissPin = viewModel::dismissPinDialog,
                                onLockSession = viewModel::lockHiddenChatsSession,
                                onAssignToList = viewModel::assignThreadToList,
                                onDismissListDialog = viewModel::dismissAddToListDialog
                            )
                            1 -> CallsTabScreen(
                                calls = uiState.store.calls,
                                onJoinOrStartCall = viewModel::startOrJoinVoiceCall
                            )
                            else -> ProfileTabScreen(
                                profile = uiState.store.profile,
                                onUpdatePin = viewModel::updateProfilePin,
                                onToggleDarkTheme = viewModel::toggleDarkTheme
                            )
                        }
                    }
                }
            }
        }
    }
}
