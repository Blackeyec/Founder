package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.ChatThread
import com.example.data.model.UiState
import com.example.data.model.VibeSignCatalog
import com.example.ui.components.AvatarBubble
import com.example.ui.components.StreakBadgePill
import com.example.ui.theme.CyberMint
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftPink

@Composable
fun MessagesScreen(
    chatsState: UiState<List<ChatThread>>,
    onOpenChat: (ChatThread) -> Unit,
    onCreateChat: (title: String, chatType: String, themeId: String, disappearingHours: Long) -> Unit,
    onOpenAuraArena: () -> Unit,
    onOpenVentLounge: () -> Unit,
    onOpenDiscordLounge: () -> Unit,
    onOpenQuickSnap: () -> Unit,
    onOpenFitCheck: () -> Unit
) {
    var filterType by remember { mutableStateOf("ALL") }
    var showNewChatDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .widthIn(max = 620.dp)
            .padding(horizontal = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Column {
                Text(
                    text = "Messages",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Private DMs, Squads & Disappearing Streaks",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = { showNewChatDialog = true },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("new_chat_button")
            ) {
                Icon(Icons.Rounded.AddComment, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("New")
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CyberMint.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, CyberMint.copy(alpha = 0.45f)),
                modifier = Modifier
                    .height(48.dp)
                    .clickable(onClick = onOpenAuraArena)
                    .testTag("messages_arena_hub")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                    Text("🎮 Games", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = NeonPurple.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.45f)),
                modifier = Modifier
                    .height(48.dp)
                    .clickable(onClick = onOpenDiscordLounge)
                    .testTag("messages_discord_hub")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                    Text("👾 Servers", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SoftPink.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, SoftPink.copy(alpha = 0.45f)),
                modifier = Modifier
                    .height(48.dp)
                    .clickable(onClick = onOpenVentLounge)
                    .testTag("messages_vent_hub")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                    Text("😤 Vent", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ElectricBlue.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.45f)),
                modifier = Modifier
                    .height(48.dp)
                    .clickable(onClick = onOpenQuickSnap)
                    .testTag("messages_snap_hub")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                    Text("⚡ Snap", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SoftPink.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, SoftPink.copy(alpha = 0.45f)),
                modifier = Modifier
                    .height(48.dp)
                    .clickable(onClick = onOpenFitCheck)
                    .testTag("messages_fitcheck_hub")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                    Text("🪞 Fit Check", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = filterType == "ALL", onClick = { filterType = "ALL" }, label = { Text("All") })
            FilterChip(selected = filterType == "DIRECT", onClick = { filterType = "DIRECT" }, label = { Text("Private DMs") })
            FilterChip(selected = filterType == "GROUP", onClick = { filterType = "GROUP" }, label = { Text("Group Squads") })
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (chatsState) {
            is UiState.Loading -> {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    CircularProgressIndicator()
                }
            }
            is UiState.Error -> {
                Text(text = chatsState.message, color = MaterialTheme.colorScheme.error)
            }
            is UiState.Success -> {
                val filtered = if (filterType == "ALL") chatsState.data else chatsState.data.filter { it.chatType == filterType }
                if (filtered.isEmpty()) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Text(
                            text = "No chats here yet — start a DM or Squad room!",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtered, key = { it.id }) { chat ->
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenChat(chat) }
                                    .testTag("chat_item_${chat.id}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(14.dp)
                                ) {
                                    AvatarBubble(
                                        name = chat.title,
                                        photoUrl = null,
                                        size = 52.dp,
                                        ringColors = if (chat.chatType == "GROUP") {
                                            listOf(ElectricBlue, NeonPurple)
                                        } else {
                                            listOf(SoftPink, NeonPurple)
                                        }
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = if (chat.chatType == "GROUP") Icons.Rounded.Group else Icons.Rounded.Person,
                                                contentDescription = null,
                                                tint = ElectricBlue,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = chat.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = chat.lastMessageText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            StreakBadgePill(streakCount = chat.streakCount)
                                            if (chat.disappearingHours > 0) {
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Timer,
                                                            contentDescription = null,
                                                            tint = ElectricBlue,
                                                            modifier = Modifier.size(13.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(3.dp))
                                                        Text(
                                                            text = "${chat.disappearingHours}h snap",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = ElectricBlue
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    if (chat.lastMessageSignGlyph.isNotBlank()) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = chat.lastMessageSignGlyph, fontSize = 24.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewChatDialog) {
        NewChatDialog(
            onDismiss = { showNewChatDialog = false },
            onCreate = { title, type, themeId, disappearingHours ->
                onCreateChat(title, type, themeId, disappearingHours)
                showNewChatDialog = false
            }
        )
    }
}

@Composable
private fun NewChatDialog(
    onDismiss: () -> Unit,
    onCreate: (title: String, chatType: String, themeId: String, disappearingHours: Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var isGroup by remember { mutableStateOf(false) }
    var themeId by remember { mutableStateOf(VibeSignCatalog.chatThemes.first().id) }
    var disappearing by remember { mutableStateOf(true) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Start New Chat", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 60) title = it },
                    label = { Text(if (isGroup) "Squad Name" else "Friend Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Group Squad Chat", style = MaterialTheme.typography.titleSmall)
                    Switch(checked = isGroup, onCheckedChange = { isGroup = it })
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("24h Disappearing Mode", style = MaterialTheme.typography.titleSmall)
                    Switch(checked = disappearing, onCheckedChange = { disappearing = it })
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VibeSignCatalog.chatThemes.take(3).forEach { t ->
                        FilterChip(
                            selected = themeId == t.id,
                            onClick = { themeId = t.id },
                            label = { Text(t.label.split(" ").first()) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onCreate(
                                title,
                                if (isGroup) "GROUP" else "DIRECT",
                                themeId,
                                if (disappearing) 24L else 0L
                            )
                        },
                        enabled = title.trim().isNotEmpty()
                    ) {
                        Text("Create")
                    }
                }
            }
        }
    }
}
