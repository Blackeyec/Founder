package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.ChannelMessage
import com.example.data.model.CommunityChannel
import com.example.data.model.UiState
import com.example.data.model.VibeSignDef
import com.example.ui.components.AvatarBubble
import com.example.ui.components.SignReactionKeyboardSheet
import com.example.ui.theme.CyberMint
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftPink

@Composable
fun DiscordLoungeScreen(
    channelsState: UiState<List<CommunityChannel>>,
    activeChannelId: String?,
    activeVoiceChannelId: String?,
    messagesState: UiState<List<ChannelMessage>>,
    allSigns: List<VibeSignDef>,
    onBack: () -> Unit,
    onSelectChannel: (String) -> Unit,
    onCreateChannel: (serverName: String, channelName: String, topic: String, channelKind: String) -> Unit,
    onToggleVoiceChannel: (CommunityChannel) -> Unit,
    onSendChannelMessage: (CommunityChannel, String, VibeSignDef?) -> Unit,
    onReactToChannelMessage: (channelId: String, messageId: String, sign: VibeSignDef) -> Unit,
    onOpenCreateSign: () -> Unit,
    onOpenDictionary: () -> Unit
) {
    val channels = (channelsState as? UiState.Success)?.data.orEmpty()
    val servers = remember(channels) { listOf("All Servers") + channels.map { it.serverName }.distinct() }
    var selectedServer by remember { mutableStateOf("All Servers") }

    val visibleChannels = remember(channels, selectedServer) {
        if (selectedServer == "All Servers") channels
        else channels.filter { it.serverName == selectedServer }
    }

    LaunchedEffect(visibleChannels, activeChannelId) {
        if (visibleChannels.isNotEmpty() && visibleChannels.none { it.id == activeChannelId }) {
            onSelectChannel(visibleChannels.first().id)
        }
    }

    val activeChannel = remember(visibleChannels, activeChannelId) {
        visibleChannels.firstOrNull { it.id == activeChannelId } ?: visibleChannels.firstOrNull()
    }

    var messageInput by remember { mutableStateOf("") }
    var showCreateChannelDialog by remember { mutableStateOf(false) }
    var showComposerSignSheet by remember { mutableStateOf(false) }
    var reactTargetMessage by remember { mutableStateOf<ChannelMessage?>(null) }

    val listState = rememberLazyListState()
    val messages = (messagesState as? UiState.Success)?.data.orEmpty()
    LaunchedEffect(messages.size, activeChannel?.id) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .widthIn(max = 680.dp)
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("discord_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = "Squad Servers 👾",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = activeChannel?.let { "${it.serverName} • #${it.channelName}" }
                            ?: "Real-time text & voice channels",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricBlue,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            OutlinedButton(
                onClick = { showCreateChannelDialog = true },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .height(48.dp)
                    .padding(end = 6.dp)
                    .testTag("discord_new_channel_btn")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Channel")
            }
        }

        // Server Selector Bar
        if (servers.size > 1) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                servers.forEach { server ->
                    FilterChip(
                        selected = selectedServer == server,
                        onClick = { selectedServer = server },
                        label = { Text(server) }
                    )
                }
            }
        }

        // Channel Switcher Strip
        if (visibleChannels.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                visibleChannels.forEach { channel ->
                    val isSelected = channel.id == activeChannel?.id
                    val isVoice = channel.channelKind == "VOICE"
                    val joinedHere = activeVoiceChannelId == channel.id
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = when {
                            isSelected -> NeonPurple.copy(alpha = 0.24f)
                            joinedHere -> CyberMint.copy(alpha = 0.16f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                isSelected -> NeonPurple
                                joinedHere -> CyberMint
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            }
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { onSelectChannel(channel.id) }
                            .testTag("discord_channel_${channel.channelName}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Icon(
                                imageVector = if (isVoice) Icons.Rounded.HeadsetMic else Icons.Rounded.Tag,
                                contentDescription = null,
                                tint = if (isVoice) CyberMint else ElectricBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = channel.channelName,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                            if (isVoice) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${channel.activeVoiceCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberMint
                                )
                            }
                        }
                    }
                }
            }
        }

        // Channel Topic & Voice Stage Bar
        activeChannel?.let { channel ->
            val inVoice = activeVoiceChannelId == channel.id
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (channel.channelKind == "VOICE") "🎧 Voice Stage • ${channel.activeVoiceCount} online" else "#${channel.channelName}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (channel.channelKind == "VOICE") CyberMint else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = channel.topic,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (channel.channelKind == "VOICE") {
                        Spacer(modifier = Modifier.width(10.dp))
                        VoiceRoomButton(
                            joined = inVoice,
                            onClick = { onToggleVoiceChannel(channel) }
                        )
                    }
                }
            }
        }

        // Channel Messages List
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                channelsState is UiState.Loading -> {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        CircularProgressIndicator()
                    }
                }
                channelsState is UiState.Error -> {
                    Text(
                        text = channelsState.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                activeChannel == null -> {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Text("Create a channel to get the squad talking!")
                    }
                }
                messagesState is UiState.Loading -> {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        CircularProgressIndicator()
                    }
                }
                else -> {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            DiscordMessageRow(
                                message = msg,
                                onReactClick = { reactTargetMessage = msg }
                            )
                        }
                    }
                }
            }
        }

        // Bottom Composer
        activeChannel?.let { channel ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = NeonPurple.copy(alpha = 0.2f),
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = { showComposerSignSheet = true },
                            modifier = Modifier.testTag("discord_sign_composer_btn")
                        ) {
                            Icon(Icons.Rounded.Gesture, contentDescription = "Send AuraSign to channel", tint = NeonPurple)
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = messageInput,
                        onValueChange = { if (it.length <= 600) messageInput = it },
                        placeholder = { Text("Message #${channel.channelName}") },
                        maxLines = 3,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("discord_message_input")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = {
                                if (messageInput.trim().isNotEmpty()) {
                                    onSendChannelMessage(channel, messageInput, null)
                                    messageInput = ""
                                }
                            },
                            modifier = Modifier.testTag("discord_send_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send channel message",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }
    }

    if (showComposerSignSheet && activeChannel != null) {
        SignReactionKeyboardSheet(
            title = "Drop AuraSign in #${activeChannel.channelName}",
            allSigns = allSigns,
            onDismiss = { showComposerSignSheet = false },
            onSelectSign = { sign -> onSendChannelMessage(activeChannel, "", sign) },
            onOpenCreateSign = onOpenCreateSign,
            onOpenDictionary = onOpenDictionary
        )
    }

    reactTargetMessage?.let { target ->
        if (activeChannel != null) {
            SignReactionKeyboardSheet(
                title = "React to ${target.senderName}",
                allSigns = allSigns,
                onDismiss = { reactTargetMessage = null },
                onSelectSign = { sign -> onReactToChannelMessage(activeChannel.id, target.id, sign) },
                onOpenCreateSign = onOpenCreateSign,
                onOpenDictionary = onOpenDictionary
            )
        }
    }

    if (showCreateChannelDialog) {
        CreateChannelDialog(
            onDismiss = { showCreateChannelDialog = false },
            onCreate = { server, name, topic, kind ->
                onCreateChannel(server, name, topic, kind)
                showCreateChannelDialog = false
            }
        )
    }
}

@Composable
private fun VoiceRoomButton(
    joined: Boolean,
    onClick: () -> Unit
) {
    val pulse by rememberInfiniteTransition(label = "voice_pulse").animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "alpha"
    )
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (joined) CyberMint else NeonPurple,
            contentColor = if (joined) Color.Black else Color.White
        ),
        modifier = Modifier
            .height(48.dp)
            .testTag("discord_voice_toggle_btn")
    ) {
        Icon(
            imageVector = if (joined) Icons.Rounded.GraphicEq else Icons.Rounded.HeadsetMic,
            contentDescription = null,
            modifier = Modifier
                .size(18.dp)
                .alpha(if (joined) pulse else 1f)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(if (joined) "In Voice" else "Join VC")
    }
}

@Composable
private fun DiscordMessageRow(
    message: ChannelMessage,
    onReactClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("discord_msg_${message.id}")
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.padding(12.dp)
        ) {
            AvatarBubble(
                name = message.senderName,
                photoUrl = null,
                size = 42.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = message.senderName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = NeonPurple.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = message.roleTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftPink,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = message.senderHandle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable(onClick = onReactClick)
                        .testTag("discord_react_${message.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Text(
                            text = message.signGlyph.ifBlank { "🫶" },
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (message.reactionCount > 0) "${message.reactionCount} vibes" else "React",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricBlue
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateChannelDialog(
    onDismiss: () -> Unit,
    onCreate: (serverName: String, channelName: String, topic: String, channelKind: String) -> Unit
) {
    var serverName by remember { mutableStateOf("Aura HQ") }
    var channelName by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }
    var isVoice by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Create Squad Channel", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = serverName,
                    onValueChange = { if (it.length <= 50) serverName = it },
                    label = { Text("Server Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = channelName,
                    onValueChange = { if (it.length <= 40) channelName = it },
                    label = { Text("Channel Name (e.g. late-night-tea)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = topic,
                    onValueChange = { if (it.length <= 160) topic = it },
                    label = { Text("Channel Topic") },
                    maxLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Voice Stage Channel 🎧", style = MaterialTheme.typography.titleSmall)
                    Switch(checked = isVoice, onCheckedChange = { isVoice = it })
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onCreate(
                                serverName,
                                channelName,
                                topic,
                                if (isVoice) "VOICE" else "TEXT"
                            )
                        },
                        enabled = channelName.trim().length >= 2
                    ) {
                        Text("Create")
                    }
                }
            }
        }
    }
}
