package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.SavedPostRef
import com.example.data.model.SocialPost
import com.example.data.model.StoryItem
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.VibeSignCatalog
import com.example.data.model.VibeSignDef
import com.example.ui.components.AuraPointsPill
import com.example.ui.components.AvatarBubble
import com.example.ui.components.MediaArtwork
import com.example.ui.components.StreakBadgePill
import com.example.ui.theme.CyberMint
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftPink
import com.example.ui.theme.StreakAmber

@Composable
fun FeedScreen(
    myProfile: UserProfile?,
    postsState: UiState<List<SocialPost>>,
    storiesState: UiState<List<StoryItem>>,
    savedPosts: List<SavedPostRef>,
    unreadNotificationsCount: Int,
    allSigns: List<VibeSignDef>,
    sessionSeconds: Long = 0L,
    onOpenAuraArena: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenDictionary: () -> Unit,
    onOpenCreateStory: () -> Unit,
    onOpenReels: () -> Unit,
    onOpenVentLounge: () -> Unit,
    onOpenDiscordLounge: () -> Unit,
    onOpenQuickSnap: () -> Unit,
    onOpenFitCheck: () -> Unit,
    onOpenReactionKeyboard: (SocialPost) -> Unit,
    onQuickReact: (SocialPost, VibeSignDef) -> Unit,
    onOpenComments: (SocialPost) -> Unit,
    onToggleSave: (SocialPost, Boolean) -> Unit,
    onViewStory: (StoryItem) -> Unit
) {
    val context = LocalContext.current
    val savedIds = remember(savedPosts) { savedPosts.map { it.postId }.toSet() }
    var activeStory by remember { mutableStateOf<StoryItem?>(null) }
    var activeFilter by remember { mutableStateOf("ALL") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter)
        ) {
            // Top App Header
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Aura",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        AuraPointsPill(
                            auraPoints = myProfile?.auraPoints ?: 100L,
                            compact = true,
                            onClick = onOpenAuraArena,
                            modifier = Modifier.testTag("feed_aura_pill")
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenQuickSnap,
                            modifier = Modifier.testTag("feed_quick_snap_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = "Open Quick Snap",
                                tint = SoftPink
                            )
                        }
                        IconButton(
                            onClick = onOpenDictionary,
                            modifier = Modifier.testTag("feed_dictionary_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MenuBook,
                                contentDescription = "Open AuraSign Dictionary",
                                tint = ElectricBlue
                            )
                        }
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.testTag("feed_notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadNotificationsCount > 0) {
                                        Badge(containerColor = SoftPink) {
                                            Text(unreadNotificationsCount.coerceAtMost(9).toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = "Notifications"
                                )
                            }
                        }
                    }
                }
            }

            // 24h Stories Tray
            item {
                StoriesTray(
                    myProfile = myProfile,
                    storiesState = storiesState,
                    onAddStory = onOpenCreateStory,
                    onStoryClicked = { story ->
                        onViewStory(story)
                        activeStory = story
                    }
                )
            }

            // Gen Z Vibe Hubs: Vent Lounge, Discord Squads, Quick Snap
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp)
                ) {
                    VibeHubPill(
                        label = "🎮 Aura Arena",
                        accent = CyberMint,
                        testTag = "hub_aura_arena",
                        onClick = onOpenAuraArena
                    )
                    VibeHubPill(
                        label = "😤 Vent Zone",
                        accent = SoftPink,
                        testTag = "hub_vent_lounge",
                        onClick = onOpenVentLounge
                    )
                    VibeHubPill(
                        label = "👾 Discord Squads",
                        accent = NeonPurple,
                        testTag = "hub_discord_lounge",
                        onClick = onOpenDiscordLounge
                    )
                    VibeHubPill(
                        label = "⚡ Quick Snap",
                        accent = ElectricBlue,
                        testTag = "hub_quick_snap",
                        onClick = onOpenQuickSnap
                    )
                    VibeHubPill(
                        label = "🪞 Fit Check",
                        accent = SoftPink,
                        testTag = "hub_fit_check",
                        onClick = onOpenFitCheck
                    )
                }
            }

            // Live Earn Aura Hint Strip
            item {
                val secsLeft = 60L - (sessionSeconds % 60L)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp)
                ) {
                    Text(
                        text = "Earn Aura:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    listOf(
                        "Reel +80" to SoftPink,
                        "Photo +50" to NeonPurple,
                        "Snap +25" to ElectricBlue,
                        "Next +10 in ${secsLeft}s" to StreakAmber
                    ).forEach { (chip, color) ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = color.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = chip,
                                style = MaterialTheme.typography.labelSmall,
                                color = color,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Feed Mode Pills (For You / Reels / Sign Drops)
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    FeedTabPill("All Vibes", activeFilter == "ALL") { activeFilter = "ALL" }
                    FeedTabPill("Photos", activeFilter == "PHOTO") { activeFilter = "PHOTO" }
                    FeedTabPill("Reels 🎬", activeFilter == "REEL") {
                        activeFilter = "REEL"
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { onOpenReels() }
                            .testTag("open_immersive_reels_pill")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayCircle,
                                contentDescription = "Immersive Reels",
                                tint = ElectricBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Watch Reels",
                                style = MaterialTheme.typography.labelLarge,
                                color = ElectricBlue
                            )
                        }
                    }
                }
            }

            // Feed Content
            when (postsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp)
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = postsState.message,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
                is UiState.Success -> {
                    val filtered = if (activeFilter == "ALL") {
                        postsState.data
                    } else {
                        postsState.data.filter { it.mediaType == activeFilter }
                    }
                    if (filtered.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Gesture,
                                        contentDescription = null,
                                        tint = NeonPurple,
                                        modifier = Modifier.size(42.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "No drops in this filter yet",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "Tap Create below to snap a story, reel, or photo!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(filtered, key = { it.id }) { post ->
                            FeedPostCard(
                                post = post,
                                isSaved = post.id in savedIds,
                                quickSigns = allSigns.take(4),
                                onOpenReactionKeyboard = { onOpenReactionKeyboard(post) },
                                onQuickReact = { sign -> onQuickReact(post, sign) },
                                onOpenComments = { onOpenComments(post) },
                                onToggleSave = { onToggleSave(post, post.id in savedIds) },
                                onShare = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "${post.authorName} (${post.authorHandle}) on Aura: \"${post.caption}\" ${post.topSignGlyph}"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share Aura drop"))
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // 24h Story Viewer Modal
    activeStory?.let { story ->
        Dialog(
            onDismissRequest = { activeStory = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                MediaArtwork(
                    imageKey = story.imageKey,
                    mediaUri = story.mediaUri,
                    filterName = story.filterName,
                    captionFallback = story.caption,
                    contentDescription = "Story by ${story.authorName}",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xAA000000), Color.Transparent, Color(0xCC000000))
                            )
                        )
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 24.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarBubble(
                            name = story.authorName,
                            photoUrl = null,
                            size = 40.dp,
                            closeFriendsRing = story.visibility == "CLOSE_FRIENDS"
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = story.authorName,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White
                            )
                            Text(
                                text = if (story.visibility == "CLOSE_FRIENDS") "Close Friends • 24h" else "24h Story • ${story.filterName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (story.visibility == "CLOSE_FRIENDS") CyberMint else ElectricBlue
                            )
                        }
                    }
                    IconButton(onClick = { activeStory = null }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close story",
                            tint = Color.White
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = story.caption,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0x991E1838)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Visibility,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${story.viewCount + 1} views",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            VibeSignCatalog.builtInSigns.take(3).forEach { sign ->
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xCC1E1838),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clickable { activeStory = null }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(sign.gestureGlyph, fontSize = 18.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VibeHubPill(
    label: String,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = accent.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier
            .height(48.dp)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun FeedTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .height(48.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 18.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StoriesTray(
    myProfile: UserProfile?,
    storiesState: UiState<List<StoryItem>>,
    onAddStory: () -> Unit,
    onStoryClicked: (StoryItem) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(72.dp)
                    .clickable(onClick = onAddStory)
                    .testTag("add_story_button")
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    AvatarBubble(
                        name = myProfile?.username ?: "You",
                        photoUrl = myProfile?.photoUrl,
                        size = 64.dp
                    )
                    Surface(
                        shape = CircleShape,
                        color = ElectricBlue,
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.background),
                        modifier = Modifier.size(22.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add Story",
                            tint = Color.Black,
                            modifier = Modifier.padding(2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Your Story",
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (storiesState is UiState.Success) {
            items(storiesState.data, key = { it.id }) { story ->
                val isClose = story.visibility == "CLOSE_FRIENDS"
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(72.dp)
                        .clickable { onStoryClicked(story) }
                ) {
                    AvatarBubble(
                        name = story.authorName,
                        photoUrl = null,
                        size = 64.dp,
                        closeFriendsRing = isClose
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = story.authorName.split(" ").firstOrNull() ?: "Viber",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isClose) CyberMint else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FeedPostCard(
    post: SocialPost,
    isSaved: Boolean,
    quickSigns: List<VibeSignDef>,
    onOpenReactionKeyboard: () -> Unit,
    onQuickReact: (VibeSignDef) -> Unit,
    onOpenComments: () -> Unit,
    onToggleSave: () -> Unit,
    onShare: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Author Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarBubble(
                        name = post.authorName,
                        photoUrl = post.authorPhotoUrl,
                        size = 42.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = post.authorName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${post.authorHandle} • ${post.filterName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (post.mediaType == "REEL") {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SoftPink.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = "REEL",
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftPink,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Media / Artwork
            if (post.imageKey.isNotBlank() || post.mediaUri.isNotBlank() || post.mediaType == "SIGN_DROP") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(20.dp))
                ) {
                    MediaArtwork(
                        imageKey = post.imageKey,
                        mediaUri = post.mediaUri,
                        filterName = post.filterName,
                        captionFallback = post.caption,
                        contentDescription = "Post by ${post.authorName}",
                        modifier = Modifier.fillMaxSize()
                    )
                    if (post.topSignGlyph.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xCC141026),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "${post.topSignGlyph} ${post.topSignName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Caption & Tags
            Text(
                text = post.caption,
                style = MaterialTheme.typography.bodyLarge
            )
            if (post.tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    post.tags.forEach { tag ->
                        Text(
                            text = if (tag.startsWith("#")) tag else "#$tag",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricBlue
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quick Gen Z Sign Bar + Keyboard Trigger (USP!)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    quickSigns.forEach { sign ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = sign.accentColor.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, sign.accentColor.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { onQuickReact(sign) }
                                .testTag("quick_react_${post.id}_${sign.id}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            ) {
                                Text(text = sign.gestureGlyph, fontSize = 18.sp)
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .height(48.dp)
                        .clickable(onClick = onOpenReactionKeyboard)
                        .testTag("open_sign_keyboard_${post.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Gesture,
                            contentDescription = "Open Sign Reaction Keyboard",
                            tint = NeonPurple,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${post.totalReactions}",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Comments, Share, Save Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenComments,
                        modifier = Modifier.testTag("post_comments_btn_${post.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = "Comments"
                        )
                    }
                    Text(
                        text = "${post.commentsCount} replies",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = onShare) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Share post"
                        )
                    }
                }
                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier.testTag("post_save_btn_${post.id}")
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isSaved) "Remove bookmark" else "Save post",
                        tint = if (isSaved) SoftPink else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
