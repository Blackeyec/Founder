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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.VentMoodLevel
import com.example.data.model.VentPost
import com.example.data.model.VibeSignCatalog
import com.example.data.model.VibeSignDef
import com.example.ui.components.SignReactionKeyboardSheet
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.CyberMint
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftPink
import com.example.ui.theme.StreakAmber

@Composable
fun VentLoungeScreen(
    currentUserId: String,
    myProfile: UserProfile?,
    ventsState: UiState<List<VentPost>>,
    allSigns: List<VibeSignDef>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onCreateVent: (
        anonymousMode: Boolean,
        customAlias: String,
        slangPrompt: String,
        moodLevel: String,
        text: String,
        sign: VibeSignDef?
    ) -> Unit,
    onReactVent: (vent: VentPost, isRelatable: Boolean, sign: VibeSignDef?) -> Unit,
    onDeleteVent: (String) -> Unit,
    onOpenCreateSign: () -> Unit,
    onOpenDictionary: () -> Unit
) {
    var selectedMoodFilter by remember { mutableStateOf<String?>(null) }
    var selectedPrompt by remember { mutableStateOf(VibeSignCatalog.slangVentPrompts.first()) }
    var selectedMood by remember { mutableStateOf(VentMoodLevel.CRASH_OUT) }
    var anonymousMode by remember { mutableStateOf(true) }
    var customAlias by remember { mutableStateOf(VibeSignCatalog.ventAliasPool.first()) }
    var ventText by remember { mutableStateOf("") }
    var attachedSign by remember { mutableStateOf<VibeSignDef?>(allSigns.firstOrNull { it.id == "cloud_float" } ?: allSigns.firstOrNull()) }

    var showComposerSignSheet by remember { mutableStateOf(false) }
    var signTargetVent by remember { mutableStateOf<VentPost?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 28.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter)
        ) {
            // Top Bar
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("vent_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Vent Lounge 🫧",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Gen Z frustration relief — rant, reset & vibe-check safely",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Frustration Relief Composer Card
            item {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Spill the tea or crash out safely",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // Slang Prompt Chips
                        Text(
                            text = "Pick a Gen Z Vibe Prompt",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                        ) {
                            VibeSignCatalog.slangVentPrompts.forEach { prompt ->
                                FilterChip(
                                    selected = selectedPrompt == prompt,
                                    onClick = { selectedPrompt = prompt },
                                    label = { Text(prompt) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Mood Meter
                        Text(
                            text = "Frustration Level",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                        ) {
                            VentMoodLevel.entries.forEach { mood ->
                                FilterChip(
                                    selected = selectedMood == mood,
                                    onClick = { selectedMood = mood },
                                    label = { Text("${mood.emoji} ${mood.label}") }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = ventText,
                            onValueChange = { if (it.length <= 500) ventText = it },
                            label = { Text("Let it out... (max 500 chars)") },
                            placeholder = { Text("No cap, today tested my aura because...") },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("vent_text_input")
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Anonymous Toggle & Alias Shuffle
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = Icons.Rounded.VisibilityOff,
                                    contentDescription = null,
                                    tint = ElectricBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (anonymousMode) "Anon Alias: $customAlias" else "Posting as ${myProfile?.username ?: "You"}",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Text(
                                        text = if (anonymousMode) "Identity hidden in public vent feed" else "Your handle is shown",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (anonymousMode) {
                                IconButton(
                                    onClick = {
                                        val others = VibeSignCatalog.ventAliasPool.filter { it != customAlias }
                                        customAlias = others.randomOrNull() ?: "Neon Ghost"
                                    }
                                ) {
                                    Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle alias", tint = SoftPink)
                                }
                            }
                            Switch(
                                checked = anonymousMode,
                                onCheckedChange = { anonymousMode = it },
                                modifier = Modifier.testTag("vent_anon_switch")
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = { showComposerSignSheet = true },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("vent_attach_sign_btn")
                            ) {
                                Text(
                                    text = attachedSign?.let { "${it.gestureGlyph} ${it.name}" } ?: "Attach Sign",
                                    maxLines = 1
                                )
                            }
                            Button(
                                onClick = {
                                    onCreateVent(
                                        anonymousMode,
                                        customAlias,
                                        selectedPrompt,
                                        selectedMood.id,
                                        ventText,
                                        attachedSign
                                    )
                                    ventText = ""
                                },
                                enabled = !isBusy && ventText.trim().isNotEmpty(),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("vent_submit_button")
                            ) {
                                Text("Release It 🫧")
                            }
                        }
                    }
                }
            }

            // Mood Filter Bar
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    FilterChip(
                        selected = selectedMoodFilter == null,
                        onClick = { selectedMoodFilter = null },
                        label = { Text("All Vents") }
                    )
                    VentMoodLevel.entries.forEach { mood ->
                        FilterChip(
                            selected = selectedMoodFilter == mood.id,
                            onClick = {
                                selectedMoodFilter = if (selectedMoodFilter == mood.id) null else mood.id
                            },
                            label = { Text("${mood.emoji} ${mood.label}") }
                        )
                    }
                }
            }

            // Vent Feed
            when (ventsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Text(
                            text = ventsState.message,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                is UiState.Success -> {
                    val filtered = if (selectedMoodFilter == null) {
                        ventsState.data
                    } else {
                        ventsState.data.filter { it.moodLevel == selectedMoodFilter }
                    }
                    if (filtered.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "No vents in this mood yet — drop yours above and breathe easy 🫧",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        }
                    } else {
                        items(filtered, key = { it.id }) { vent ->
                            VentCard(
                                vent = vent,
                                isOwner = vent.authorId == currentUserId,
                                onRelatable = { onReactVent(vent, true, null) },
                                onSupport = { onReactVent(vent, false, null) },
                                onOpenSignBurst = { signTargetVent = vent },
                                onDelete = { onDeleteVent(vent.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showComposerSignSheet) {
        SignReactionKeyboardSheet(
            title = "Attach a Mood Sign",
            allSigns = allSigns,
            onDismiss = { showComposerSignSheet = false },
            onSelectSign = { attachedSign = it },
            onOpenCreateSign = onOpenCreateSign,
            onOpenDictionary = onOpenDictionary
        )
    }

    signTargetVent?.let { target ->
        SignReactionKeyboardSheet(
            title = "Send Sign Energy to ${target.displayAlias}",
            allSigns = allSigns,
            onDismiss = { signTargetVent = null },
            onSelectSign = { sign -> onReactVent(target, false, sign) },
            onOpenCreateSign = onOpenCreateSign,
            onOpenDictionary = onOpenDictionary
        )
    }
}

@Composable
private fun VentCard(
    vent: VentPost,
    isOwner: Boolean,
    onRelatable: () -> Unit,
    onSupport: () -> Unit,
    onOpenSignBurst: () -> Unit,
    onDelete: () -> Unit
) {
    val mood = VentMoodLevel.entries.firstOrNull { it.id == vent.moodLevel } ?: VentMoodLevel.LOWKEY
    val accent = when (mood) {
        VentMoodLevel.CRASH_OUT -> AlertCoral
        VentMoodLevel.SPICY -> StreakAmber
        VentMoodLevel.LOWKEY -> NeonPurple
        VentMoodLevel.CHILL_NOW -> CyberMint
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("vent_card_${vent.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accent.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "${mood.emoji} ${mood.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (vent.anonymousMode) "🥷 ${vent.displayAlias}" else vent.displayAlias,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (vent.signGlyph.isNotBlank()) {
                    Text(text = vent.signGlyph, fontSize = 20.sp)
                }
                if (isOwner) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("vent_delete_${vent.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete vent",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Prompt: ${vent.slangPrompt}",
                style = MaterialTheme.typography.labelMedium,
                color = ElectricBlue
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = vent.text,
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SoftPink.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, SoftPink.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable(onClick = onRelatable)
                        .testTag("vent_relatable_${vent.id}")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                        Text(
                            text = "Same Fr 😭 ${vent.relatableCount}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.Unspecified
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CyberMint.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, CyberMint.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable(onClick = onSupport)
                        .testTag("vent_support_${vent.id}")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                        Text(
                            text = "Hugs 🫶 ${vent.supportCount}",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .height(48.dp)
                        .clickable(onClick = onOpenSignBurst)
                        .testTag("vent_sign_btn_${vent.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Gesture,
                            contentDescription = "Throw AuraSign",
                            tint = NeonPurple,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
