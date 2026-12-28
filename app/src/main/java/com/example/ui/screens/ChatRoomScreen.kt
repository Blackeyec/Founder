package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.data.model.UiState
import com.example.data.model.VibeSignCatalog
import com.example.data.model.VibeSignDef
import com.example.ui.components.SignReactionKeyboardSheet
import com.example.ui.components.StreakBadgePill
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.SoftPink

@Composable
fun ChatRoomScreen(
    chat: ChatThread,
    currentUserId: String,
    messagesState: UiState<List<ChatMessage>>,
    allSigns: List<VibeSignDef>,
    onBack: () -> Unit,
    onSendMessage: (messageType: String, text: String, sign: VibeSignDef?, voiceDurationSec: Long) -> Unit,
    onReactToMessage: (messageId: String, sign: VibeSignDef) -> Unit,
    onUpdateChatConfig: (themeId: String, disappearingHours: Long) -> Unit,
    onOpenCreateSign: () -> Unit,
    onOpenDictionary: () -> Unit
) {
    var messageText by remember { mutableStateOf("") }
    var showSignKeyboardForSend by remember { mutableStateOf(false) }
    var targetMessageForReact by remember { mutableStateOf<ChatMessage?>(null) }
    var showThemeMenu by remember { mutableStateOf(false) }
    var isRecordingVoice by remember { mutableStateOf(false) }

    val activeTheme = remember(chat.themeId) {
        VibeSignCatalog.chatThemes.firstOrNull { it.id == chat.themeId }
            ?: VibeSignCatalog.chatThemes.first()
    }

    val typingPulse = rememberInfiniteTransition(label = "typing_aura")
    val dotAlpha by typingPulse.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "typing_dot"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Chat Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = chat.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        StreakBadgePill(streakCount = chat.streakCount)
                    }
                    Text(
                        text = if (chat.disappearingHours > 0) "Disappearing ${chat.disappearingHours}h • Active now"
                        else "${activeTheme.label} Theme • Active now",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricBlue.copy(alpha = dotAlpha)
                    )
                }

                IconButton(
                    onClick = {
                        val nextHours = if (chat.disappearingHours > 0) 0L else 24L
                        onUpdateChatConfig(chat.themeId, nextHours)
                    },
                    modifier = Modifier.testTag("chat_disappearing_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = "Toggle disappearing messages",
                        tint = if (chat.disappearingHours > 0) ElectricBlue else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box {
                    IconButton(onClick = { showThemeMenu = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = "Chat theme",
                            tint = activeTheme.bubbleGradientEnd
                        )
                    }
                    DropdownMenu(expanded = showThemeMenu, onDismissRequest = { showThemeMenu = false }) {
                        VibeSignCatalog.chatThemes.forEach { theme ->
                            DropdownMenuItem(
                                text = { Text(theme.label) },
                                onClick = {
                                    onUpdateChatConfig(theme.id, chat.disappearingHours)
                                    showThemeMenu = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Messages Stream
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (messagesState) {
                is UiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is UiState.Error -> {
                    Text(
                        text = messagesState.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                is UiState.Success -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(messagesState.data, key = { it.id }) { msg ->
                            val isMine = msg.senderId == currentUserId
                            MessageBubbleItem(
                                message = msg,
                                isMine = isMine,
                                gradientStart = activeTheme.bubbleGradientStart,
                                gradientEnd = activeTheme.bubbleGradientEnd,
                                onReactClick = { targetMessageForReact = msg }
                            )
                        }
                    }
                }
            }
        }

        // Bottom Composer
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                IconButton(
                    onClick = { showSignKeyboardForSend = true },
                    modifier = Modifier.testTag("chat_sign_keyboard_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Gesture,
                        contentDescription = "Send AuraSign burst",
                        tint = SoftPink
                    )
                }

                IconButton(
                    onClick = {
                        if (isRecordingVoice) {
                            isRecordingVoice = false
                            onSendMessage("VOICE_NOTE", "Voice Memo 🎙️", null, 11L)
                        } else {
                            isRecordingVoice = true
                        }
                    },
                    modifier = Modifier.testTag("chat_voice_note_btn")
                ) {
                    Icon(
                        imageVector = if (isRecordingVoice) Icons.Rounded.GraphicEq else Icons.Rounded.Mic,
                        contentDescription = "Voice note",
                        tint = if (isRecordingVoice) ElectricBlue else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedTextField(
                    value = messageText,
                    onValueChange = { if (it.length <= 1000) messageText = it },
                    placeholder = {
                        Text(if (isRecordingVoice) "Tap mic again to send 11s voice note..." else "Message or drop a sign...")
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_message_input")
                )

                IconButton(
                    onClick = {
                        if (messageText.isNotBlank()) {
                            onSendMessage("TEXT", messageText, null, 0L)
                            messageText = ""
                        }
                    },
                    enabled = messageText.isNotBlank(),
                    modifier = Modifier.testTag("chat_send_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send message",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }

    if (showSignKeyboardForSend) {
        SignReactionKeyboardSheet(
            title = "Send Animated AuraSign Burst",
            allSigns = allSigns,
            onDismiss = { showSignKeyboardForSend = false },
            onSelectSign = { sign ->
                onSendMessage("SIGN_BURST", sign.slangMeaning, sign, 0L)
            },
            onOpenCreateSign = onOpenCreateSign,
            onOpenDictionary = onOpenDictionary
        )
    }

    targetMessageForReact?.let { msg ->
        SignReactionKeyboardSheet(
            title = "React to ${msg.senderName}'s message",
            allSigns = allSigns,
            onDismiss = { targetMessageForReact = null },
            onSelectSign = { sign ->
                onReactToMessage(msg.id, sign)
            },
            onOpenCreateSign = onOpenCreateSign,
            onOpenDictionary = onOpenDictionary
        )
    }
}

@Composable
private fun MessageBubbleItem(
    message: ChatMessage,
    isMine: Boolean,
    gradientStart: Color,
    gradientEnd: Color,
    onReactClick: () -> Unit
) {
    Column(
        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (!isMine) {
            Text(
                text = message.senderName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 8.dp, bottom = 2.dp)
            )
        }

        Box(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 20.dp,
                        bottomStart = if (isMine) 20.dp else 6.dp,
                        bottomEnd = if (isMine) 6.dp else 20.dp
                    )
                )
                .then(
                    if (isMine) {
                        Modifier.background(Brush.linearGradient(listOf(gradientStart, gradientEnd)))
                    } else {
                        Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                    }
                )
                .clickable(onClick = onReactClick)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            val textColor = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface
            Column {
                when (message.messageType) {
                    "SIGN_BURST" -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = message.signGlyph.ifBlank { "🫰⚡" }, fontSize = 32.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = message.signName.ifBlank { "AuraSign Burst" },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = textColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = message.text,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = textColor.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                    "VOICE_NOTE" -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.22f),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.GraphicEq,
                                        contentDescription = "Voice waveform",
                                        tint = textColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Voice Note • 0:${message.voiceDurationSec.toString().padStart(2, '0')}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = textColor
                                )
                                Text(
                                    text = "▁▃▆▄▇▅▂▆▄▃▅▂",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = textColor.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                    else -> {
                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyLarge,
                            color = textColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    if (message.ephemeral) {
                        Text(
                            text = "⏳ 24h  ",
                            style = MaterialTheme.typography.labelSmall,
                            color = textColor.copy(alpha = 0.78f)
                        )
                    }
                    if (isMine) {
                        Icon(
                            imageVector = Icons.Rounded.DoneAll,
                            contentDescription = "Read receipt",
                            tint = textColor.copy(alpha = 0.85f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        if (message.reactionGlyph.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
                modifier = Modifier.padding(top = 2.dp, end = 6.dp, start = 6.dp)
            ) {
                Text(
                    text = message.reactionGlyph,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}
