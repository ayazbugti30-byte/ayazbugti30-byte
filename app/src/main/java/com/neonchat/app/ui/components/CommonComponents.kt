package com.neonchat.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neonchat.app.ui.theme.LocalNeonChatPalette
import com.neonchat.app.ui.theme.PureWhite
import kotlin.math.cos
import kotlin.math.sin

private val AvatarColors = listOf(
    Color(0xFF008069),
    Color(0xFF1E88E5),
    Color(0xFF8E24AA),
    Color(0xFFE65100),
    Color(0xFF00897B)
)

@Composable
fun WhatsAppDoodleBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val palette = LocalNeonChatPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.wallpaperBackground)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cellSize = 116.dp.toPx()
            val strokeColor = palette.doodleStroke
            val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
            val cols = (size.width / cellSize).toInt() + 2
            val rows = (size.height / cellSize).toInt() + 2

            for (row in 0 until rows) {
                for (col in 0 until cols) {
                    val ox = col * cellSize + if (row % 2 == 1) cellSize * 0.4f else 0f
                    val oy = row * cellSize
                    val pattern = (row * 3 + col) % 5

                    when (pattern) {
                        0 -> {
                            // Mini chat bubble doodle
                            drawRoundRect(
                                color = strokeColor,
                                topLeft = Offset(ox + 16f, oy + 20f),
                                size = Size(44f, 30f),
                                cornerRadius = CornerRadius(10f, 10f),
                                style = stroke
                            )
                            drawLine(
                                color = strokeColor,
                                start = Offset(ox + 26f, oy + 35f),
                                end = Offset(ox + 50f, oy + 35f),
                                strokeWidth = 1.6.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                        1 -> {
                            // Starburst doodle
                            val cx = ox + 40f
                            val cy = oy + 42f
                            for (k in 0 until 6) {
                                val angle = (k * 60.0) * Math.PI / 180.0
                                drawLine(
                                    color = strokeColor,
                                    start = Offset(cx + (6f * cos(angle)).toFloat(), cy + (6f * sin(angle)).toFloat()),
                                    end = Offset(cx + (16f * cos(angle)).toFloat(), cy + (16f * sin(angle)).toFloat()),
                                    strokeWidth = 1.5.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                        2 -> {
                            // Mic / audio wave doodle
                            drawRoundRect(
                                color = strokeColor,
                                topLeft = Offset(ox + 28f, oy + 16f),
                                size = Size(18f, 28f),
                                cornerRadius = CornerRadius(9f, 9f),
                                style = stroke
                            )
                            drawArc(
                                color = strokeColor,
                                startAngle = 0f,
                                sweepAngle = 180f,
                                useCenter = false,
                                topLeft = Offset(ox + 22f, oy + 24f),
                                size = Size(30f, 26f),
                                style = stroke
                            )
                        }
                        3 -> {
                            // Double ring / call doodle
                            drawCircle(
                                color = strokeColor,
                                radius = 15f,
                                center = Offset(ox + 38f, oy + 36f),
                                style = stroke
                            )
                            drawCircle(
                                color = strokeColor,
                                radius = 6f,
                                center = Offset(ox + 38f, oy + 36f),
                                style = stroke
                            )
                        }
                        else -> {
                            // Heart / spark curve doodle
                            val p = Path().apply {
                                moveTo(ox + 34f, oy + 48f)
                                cubicTo(ox + 16f, oy + 34f, ox + 20f, oy + 18f, ox + 34f, oy + 28f)
                                cubicTo(ox + 48f, oy + 18f, ox + 52f, oy + 34f, ox + 34f, oy + 48f)
                            }
                            drawPath(path = p, color = strokeColor, style = stroke)
                        }
                    }
                }
            }
        }
        content()
    }
}

@Composable
fun UserAvatarBadge(
    initials: String,
    colorIndex: Int,
    size: Dp = 44.dp,
    showMicIndicator: Boolean = false,
    modifier: Modifier = Modifier
) {
    val palette = LocalNeonChatPalette.current
    val bgColor = AvatarColors[colorIndex.mod(AvatarColors.size)]
    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                color = PureWhite,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.36f).sp
            )
        }
        if (showMicIndicator) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(palette.verifiedBlue)
                    .border(1.5.dp, PureWhite, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Mic,
                    contentDescription = "Voice message microphone indicator",
                    tint = PureWhite,
                    modifier = Modifier.size(11.dp)
                )
            }
        }
    }
}

@Composable
fun VoiceWaveformPlayer(
    isPlaying: Boolean,
    progress: Float,
    durationSeconds: Int,
    waveformBars: List<Float>,
    textColor: Color,
    subTextColor: Color,
    onTogglePlay: () -> Unit,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNeonChatPalette.current
    val bars = remember(waveformBars) {
        if (waveformBars.isNotEmpty()) waveformBars
        else listOf(0.3f, 0.6f, 0.8f, 0.5f, 0.9f, 0.4f, 0.7f, 0.85f, 0.45f, 0.65f, 0.5f, 0.75f)
    }
    val remainingSec = ((1f - progress.coerceIn(0f, 1f)) * durationSeconds).toInt().coerceAtLeast(0)
    val displaySec = if (isPlaying || progress > 0.01f) remainingSec else durationSeconds
    val formattedDuration = "0:${displaySec.toString().padStart(2, '0')}"

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        IconButton(
            onClick = onTogglePlay,
            modifier = Modifier
                .size(48.dp)
                .testTag("voice_play_toggle")
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = if (isPlaying) "Pause voice message" else "Play voice message",
                tint = textColor,
                modifier = Modifier.size(26.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            if (size.width > 0) {
                                onSeek((offset.x / size.width.toFloat()).coerceIn(0f, 1f))
                            }
                        }
                    }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            if (size.width > 0) {
                                onSeek((change.position.x / size.width.toFloat()).coerceIn(0f, 1f))
                            }
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val count = bars.size
                    val spacing = size.width / (count.coerceAtLeast(1) * 1.5f)
                    val barWidth = (size.width - spacing * (count - 1)) / count.coerceAtLeast(1)
                    val step = barWidth + spacing
                    val activeX = progress.coerceIn(0f, 1f) * size.width

                    bars.forEachIndexed { index, amp ->
                        val x = index * step + barWidth / 2f
                        val barH = (size.height * 0.78f * amp.coerceIn(0.2f, 1f))
                        val topY = (size.height - barH) / 2f
                        val isFilled = x <= activeX
                        drawLine(
                            color = if (isFilled) palette.verifiedBlue else subTextColor.copy(alpha = 0.55f),
                            start = Offset(x, topY),
                            end = Offset(x, topY + barH),
                            strokeWidth = barWidth.coerceIn(3f, 8f),
                            cap = StrokeCap.Round
                        )
                    }
                    // Blue seeker dot
                    drawCircle(
                        color = palette.verifiedBlue,
                        radius = 6.dp.toPx(),
                        center = Offset(activeX.coerceIn(6.dp.toPx(), size.width - 6.dp.toPx()), size.height / 2f)
                    )
                }
            }
            Text(
                text = formattedDuration,
                style = MaterialTheme.typography.labelSmall,
                color = subTextColor
            )
        }
    }
}

@Composable
fun PinEntryDialog(
    errorText: String?,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "Locked chats PIN",
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = { Text("Enter Chat PIN") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Enter your 4-digit PIN (default 1234) to open locked chats.",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { value ->
                        if (value.length <= 4 && value.all { it.isDigit() }) {
                            pinInput = value
                        }
                    },
                    label = { Text("4-digit PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    isError = errorText != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pin_input_field")
                )
                if (errorText != null) {
                    Text(
                        text = errorText,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(pinInput) },
                enabled = pinInput.length == 4,
                modifier = Modifier.testTag("pin_submit_button")
            ) {
                Text("Unlock")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AddToListDialog(
    existingLists: List<String>,
    currentList: String?,
    onDismiss: () -> Unit,
    onSelectList: (String) -> Unit
) {
    var chosen by remember { mutableStateOf(currentList ?: existingLists.firstOrNull().orEmpty()) }
    var customName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add to list") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                existingLists.forEach { listName ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                chosen = listName
                                customName = ""
                            }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = chosen == listName && customName.isBlank(),
                            onClick = {
                                chosen = listName
                                customName = ""
                            }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = listName, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = customName,
                    onValueChange = { customName = it },
                    label = { Text("Or create new list") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_list_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val target = if (customName.isNotBlank()) customName.trim() else chosen
                    if (target.isNotBlank()) onSelectList(target)
                },
                modifier = Modifier.testTag("confirm_add_to_list_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
