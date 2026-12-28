package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.AuraCatalog
import com.example.data.model.SavedPostRef
import com.example.data.model.SocialPost
import com.example.data.model.StoryItem
import com.example.data.model.UserProfile
import com.example.data.model.VibeSignCatalog
import com.example.data.model.VibeSignDef
import com.example.ui.components.AnimatedSignBadge
import com.example.ui.components.AuraPointsPill
import com.example.ui.components.AvatarBubble
import com.example.ui.components.MediaArtwork
import com.example.ui.components.StreakBadgePill
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.CyberMint
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.SoftPink

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    myPosts: List<SocialPost>,
    myStories: List<StoryItem>,
    savedPosts: List<SavedPostRef>,
    myCustomSigns: List<VibeSignDef>,
    allSigns: List<VibeSignDef>,
    sessionSeconds: Long = 0L,
    onOpenAuraArena: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCreateSign: () -> Unit,
    onDeletePost: (String) -> Unit,
    onUpdateProfile: (
        username: String,
        handle: String,
        bio: String,
        mood: String,
        moodEmoji: String,
        themeId: String,
        favoriteSigns: List<String>
    ) -> Unit
) {
    var activeTab by remember { mutableStateOf("POSTS") }
    var showEditDialog by remember { mutableStateOf(false) }

    val themeOption = remember(profile?.themeId) {
        VibeSignCatalog.profileThemes.firstOrNull { it.id == profile?.themeId }
            ?: VibeSignCatalog.profileThemes.first()
    }

    val favSignDefs = remember(profile?.favoriteSigns, allSigns) {
        val ids = profile?.favoriteSigns.orEmpty()
        allSigns.filter { it.id in ids }.ifEmpty { allSigns.take(3) }
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 28.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .widthIn(max = 620.dp)
    ) {
        // Hero Theme Header
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .background(
                            Brush.linearGradient(listOf(themeOption.startColor, themeOption.endColor))
                        )
                )
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .testTag("profile_settings_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Settings and Privacy",
                        tint = Color.White
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 86.dp, start = 16.dp, end = 16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AvatarBubble(
                            name = profile?.username ?: "Creator",
                            photoUrl = profile?.photoUrl,
                            size = 86.dp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StreakBadgePill(streakCount = profile?.streakCount ?: 1L)
                            OutlinedButton(
                                onClick = { showEditDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("edit_profile_btn")
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Edit Vibe")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = profile?.username ?: "Vibe Creator",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = "Verified Creator",
                            tint = ElectricBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = "${profile?.handle ?: "@vibesign"} • ${profile?.creatorStatus ?: "Creator"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricBlue
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.clickable { showEditDialog = true }
                    ) {
                        Text(
                            text = "Mood: ${profile?.moodEmoji ?: "✨"} ${profile?.mood ?: "Vibing"}",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    if (!profile?.bio.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = profile?.bio ?: "",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    // Aura Points Hero Card
                    Spacer(modifier = Modifier.height(14.dp))
                    val auraPts = profile?.auraPoints ?: 100L
                    val auraTier = remember(auraPts) { AuraCatalog.computeTier(auraPts) }
                    val isNegativeAura = auraPts < 0L
                    val auraAccent = if (isNegativeAura) AlertCoral else auraTier.color
                    val secsToNext = 60L - (sessionSeconds % 60L)
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = auraAccent.copy(alpha = 0.14f),
                        border = BorderStroke(1.5.dp, auraAccent.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenAuraArena)
                            .testTag("profile_aura_hero_card")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    Text(
                                        text = if (isNegativeAura) "NEGATIVE AURA 💀" else "${auraTier.badgeEmoji} ${auraTier.label.uppercase()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = auraAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${if (auraPts > 0L) "+" else ""}$auraPts Aura",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = auraAccent,
                                        fontWeight = FontWeight.Black
                                    )
                                    Text(
                                        text = auraTier.tagline,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Button(
                                    onClick = onOpenAuraArena,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("profile_open_arena_btn")
                                ) {
                                    Text("Play Arena 🎮")
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "W ${profile?.gamesWon ?: 0L} • L ${profile?.gamesLost ?: 0L} • ${profile?.timeSpentMinutes ?: 0L}m active",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = CyberMint.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "+10 Aura in ${secsToNext}s",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberMint,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Stats Row
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier.padding(vertical = 12.dp)
                        ) {
                            StatBlock("${profile?.followersCount ?: 128}", "Followers")
                            StatBlock("${profile?.followingCount ?: 34}", "Friends")
                            StatBlock("${myPosts.size}", "Drops")
                            StatBlock("${myCustomSigns.size}", "Signs")
                        }
                    }

                    // Badges
                    val badges = profile?.badges.orEmpty()
                    if (badges.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            badges.forEach { badge ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = SoftPink.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, SoftPink.copy(alpha = 0.4f))
                                ) {
                                    Text(
                                        text = "🏅 $badge",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SoftPink,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Favorite Gen Z Signs
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Favorite AuraSigns", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        favSignDefs.forEach { sign ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                AnimatedSignBadge(sign = sign, size = 54.dp, animate = true)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(sign.name, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    // Story Highlights
                    if (myStories.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Story Highlights", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            myStories.take(6).forEach { story ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.width(68.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(60.dp)
                                            .clip(CircleShape)
                                            .border(2.dp, ElectricBlue, CircleShape)
                                            .padding(3.dp)
                                            .clip(CircleShape)
                                    ) {
                                        MediaArtwork(
                                            imageKey = story.imageKey,
                                            mediaUri = story.mediaUri,
                                            filterName = story.filterName,
                                            captionFallback = story.signPromptGlyph,
                                            contentDescription = story.caption,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = story.filterName,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // Profile Tabs
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = activeTab == "POSTS", onClick = { activeTab = "POSTS" }, label = { Text("My Drops") })
                        FilterChip(selected = activeTab == "SAVED", onClick = { activeTab = "SAVED" }, label = { Text("Saved (${savedPosts.size})") })
                        FilterChip(selected = activeTab == "SIGNS", onClick = { activeTab = "SIGNS" }, label = { Text("My Signs") })
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        when (activeTab) {
            "POSTS" -> {
                items(myPosts, key = { it.id }) { post ->
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            ) {
                                MediaArtwork(
                                    imageKey = post.imageKey,
                                    mediaUri = post.mediaUri,
                                    filterName = post.filterName,
                                    captionFallback = post.caption,
                                    contentDescription = post.caption,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = post.caption,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${post.topSignGlyph} ${post.totalReactions} reactions • ${post.mediaType}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricBlue
                                )
                            }
                            IconButton(onClick = { onDeletePost(post.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete post",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
            "SAVED" -> {
                items(savedPosts, key = { it.id }) { saved ->
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            ) {
                                MediaArtwork(
                                    imageKey = saved.imageKey,
                                    mediaUri = null,
                                    filterName = "Raw",
                                    captionFallback = saved.caption,
                                    contentDescription = saved.caption,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(saved.authorName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(saved.caption, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                            }
                        }
                    }
                }
            }
            "SIGNS" -> {
                item {
                    OutlinedButton(
                        onClick = onOpenCreateSign,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .height(48.dp)
                    ) {
                        Text("+ Create Another Custom AuraSign")
                    }
                }
                items(myCustomSigns, key = { it.id }) { sign ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            AnimatedSignBadge(sign = sign, size = 50.dp, animate = true)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(sign.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(sign.slangMeaning, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog && profile != null) {
        EditProfileDialog(
            profile = profile,
            onDismiss = { showEditDialog = false },
            onSave = { name, handle, bio, mood, emoji, themeId, favs ->
                onUpdateProfile(name, handle, bio, mood, emoji, themeId, favs)
                showEditDialog = false
            }
        )
    }
}

@Composable
private fun StatBlock(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditProfileDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (
        username: String,
        handle: String,
        bio: String,
        mood: String,
        moodEmoji: String,
        themeId: String,
        favoriteSigns: List<String>
    ) -> Unit
) {
    var name by remember { mutableStateOf(profile.username) }
    var handle by remember { mutableStateOf(profile.handle) }
    var bio by remember { mutableStateOf(profile.bio) }
    var selectedMood by remember { mutableStateOf(profile.mood to profile.moodEmoji) }
    var selectedTheme by remember { mutableStateOf(profile.themeId) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Text("Customize Profile Vibe", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 50) name = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = handle,
                    onValueChange = { if (it.length <= 32) handle = it },
                    label = { Text("Handle") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = bio,
                    onValueChange = { if (it.length <= 220) bio = it },
                    label = { Text("Bio") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text("Mood", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VibeSignCatalog.moodPresets.forEach { preset ->
                        FilterChip(
                            selected = selectedMood.first == preset.first,
                            onClick = { selectedMood = preset },
                            label = { Text("${preset.second} ${preset.first}") }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text("Theme", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VibeSignCatalog.profileThemes.forEach { t ->
                        FilterChip(
                            selected = selectedTheme == t.id,
                            onClick = { selectedTheme = t.id },
                            label = { Text(t.label) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSave(
                                name,
                                handle,
                                bio,
                                selectedMood.first,
                                selectedMood.second,
                                selectedTheme,
                                profile.favoriteSigns
                            )
                        },
                        enabled = name.trim().isNotEmpty()
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}
