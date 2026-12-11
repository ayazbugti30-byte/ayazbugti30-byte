package com.neonchat.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neonchat.app.model.CallLogEntry
import com.neonchat.app.model.UserProfile
import com.neonchat.app.ui.components.UserAvatarBadge
import com.neonchat.app.ui.theme.DangerRed
import com.neonchat.app.ui.theme.LocalNeonChatPalette
import com.neonchat.app.ui.theme.PureWhite
import com.neonchat.app.viewmodel.ActiveCallUi

@Composable
fun CallsTabScreen(
    calls: List<CallLogEntry>,
    onJoinOrStartCall: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Text(
            text = "Calls",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        )
        LazyColumn(
            contentPadding = PaddingValues(bottom = 16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(calls, key = { it.id }) { call ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("call_row_${call.id}")
                ) {
                    val initials = call.peerName.split(" ")
                        .take(2)
                        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                        .joinToString("")
                    UserAvatarBadge(
                        initials = initials.ifEmpty { "NC" },
                        colorIndex = call.peerName.hashCode().let { if (it < 0) -it else it },
                        size = 46.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = call.peerName,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${call.status.label} • ${call.timestamp}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = { onJoinOrStartCall(call.threadId) },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("call_tab_join_${call.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = "Join call",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Join Call", fontSize = 12.sp)
                    }
                }
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                    modifier = Modifier.padding(start = 74.dp, end = 16.dp)
                )
            }
        }
    }
}

@Composable
fun ProfileTabScreen(
    profile: UserProfile,
    onUpdatePin: (String) -> Unit,
    onToggleDarkTheme: () -> Unit
) {
    val palette = LocalNeonChatPalette.current
    var showQrDialog by remember { mutableStateOf(false) }
    var showPinEditor by remember { mutableStateOf(false) }
    var showAccountInfo by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 12.dp)
    ) {
        // Profile header shifted directly upward (no top banner / "Add Banner")
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 12.dp)
                .testTag("profile_header_row")
        ) {
            UserAvatarBadge(
                initials = "AB",
                colorIndex = 0,
                size = 64.dp
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = profile.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 19.sp
                )
                Text(
                    text = profile.handle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = profile.statusNote,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(24.dp))
            // Scan/QR icon shifted to the side with NO text underneath
            IconButton(
                onClick = { showQrDialog = true },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("profile_qr_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.QrCode2,
                    contentDescription = "Scan or show QR code",
                    tint = palette.iconTint,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
            modifier = Modifier.padding(vertical = 6.dp)
        )

        // Enlarged crisp black/primary icons (no Color Customization option)
        ProfileMenuItem(
            icon = Icons.Filled.Key,
            title = "Account",
            subtitle = "Security status & handle verification",
            iconTint = palette.iconTint,
            onClick = { showAccountInfo = true },
            testTag = "profile_item_account"
        )
        ProfileMenuItem(
            icon = Icons.Filled.Lock,
            title = "Privacy & Chat Lock PIN",
            subtitle = "Manage 4-digit PIN for hidden chats",
            iconTint = palette.iconTint,
            onClick = { showPinEditor = true },
            testTag = "profile_item_privacy"
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleDarkTheme)
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .testTag("profile_item_chats")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Chat,
                contentDescription = "Chats appearance",
                tint = palette.iconTint,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(18.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Chats", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (profile.useDarkTheme) "Dark wallpaper theme" else "Light WhatsApp theme",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = profile.useDarkTheme,
                onCheckedChange = { onToggleDarkTheme() },
                modifier = Modifier.testTag("dark_theme_switch")
            )
        }
        ProfileMenuItem(
            icon = Icons.Filled.Notifications,
            title = "Notifications",
            subtitle = "Message & voice call alerts",
            iconTint = palette.iconTint,
            onClick = {},
            testTag = "profile_item_notifications"
        )
        ProfileMenuItem(
            icon = Icons.AutoMirrored.Filled.HelpOutline,
            title = "Help",
            subtitle = "Neon Chat v1.0.0",
            iconTint = palette.iconTint,
            onClick = {},
            testTag = "profile_item_help"
        )
    }

    if (showQrDialog) {
        AlertDialog(
            onDismissRequest = { showQrDialog = false },
            title = { Text("Profile QR Code") },
            text = { Text("Share ${profile.handle} to start chatting or calling on Neon Chat.") },
            confirmButton = {
                TextButton(onClick = { showQrDialog = false }) { Text("Done") }
            }
        )
    }

    if (showAccountInfo) {
        AlertDialog(
            onDismissRequest = { showAccountInfo = false },
            title = { Text("Account Status") },
            text = { Text("Your Neon Chat account (${profile.handle}) is active and in good standing.") },
            confirmButton = {
                TextButton(onClick = { showAccountInfo = false }) { Text("OK") }
            }
        )
    }

    if (showPinEditor) {
        var newPin by remember { mutableStateOf(profile.pinCode) }
        AlertDialog(
            onDismissRequest = { showPinEditor = false },
            title = { Text("Update Chat Lock PIN") },
            text = {
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { value ->
                        if (value.length <= 4 && value.all { it.isDigit() }) newPin = value
                    },
                    label = { Text("4-digit PIN") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdatePin(newPin)
                        showPinEditor = false
                    },
                    enabled = newPin.length == 4
                ) {
                    Text("Save PIN")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinEditor = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconTint: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = iconTint,
            modifier = Modifier.size(26.dp)
        )
        Spacer(modifier = Modifier.width(18.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ActiveVoiceCallBanner(
    activeCall: ActiveCallUi,
    onEndCall: () -> Unit
) {
    val minutes = activeCall.elapsedSeconds / 60
    val secs = activeCall.elapsedSeconds % 60
    val timer = "${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"

    Surface(
        color = MaterialTheme.colorScheme.primary,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("active_call_overlay")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(PureWhite.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Call, contentDescription = "Active voice call", tint = PureWhite)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = activeCall.peerName,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${activeCall.statusText} • $timer",
                    color = PureWhite.copy(alpha = 0.88f),
                    fontSize = 12.sp
                )
            }
            Button(
                onClick = onEndCall,
                colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                modifier = Modifier.testTag("end_active_call_button")
            ) {
                Icon(Icons.Filled.CallEnd, contentDescription = "End call", tint = PureWhite)
            }
        }
    }
}
