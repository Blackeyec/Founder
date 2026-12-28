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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FollowRef
import com.example.data.model.SavedPostRef
import com.example.data.model.SignCategory
import com.example.data.model.SocialPost
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.VibeSignDef
import com.example.ui.components.AnimatedSignBadge
import com.example.ui.components.AuraPointsPill
import com.example.ui.components.AvatarBubble
import com.example.ui.components.MediaArtwork
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftPink

enum class DiscoverMode(val label: String) {
    TRENDING("Trending"),
    REELS("Reels"),
    DICTIONARY("Dictionary"),
    CREATORS("Creators")
}

@Composable
fun DiscoverScreen(
    initialMode: DiscoverMode = DiscoverMode.TRENDING,
    currentUserId: String,
    postsState: UiState<List<SocialPost>>,
    creatorsState: UiState<List<UserProfile>>,
    following: List<FollowRef>,
    savedPosts: List<SavedPostRef>,
    allSigns: List<VibeSignDef>,
    onOpenReactionKeyboard: (SocialPost) -> Unit,
    onQuickReact: (SocialPost, VibeSignDef) -> Unit,
    onOpenComments: (SocialPost) -> Unit,
    onToggleSave: (SocialPost, Boolean) -> Unit,
    onToggleFollow: (UserProfile, Boolean) -> Unit,
    onPracticeSign: (VibeSignDef) -> Unit,
    onOpenCreateSign: () -> Unit
) {
    var activeMode by remember(initialMode) { mutableStateOf(initialMode) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<SignCategory?>(null) }

    val posts = (postsState as? UiState.Success)?.data.orEmpty()
    val creators = (creatorsState as? UiState.Success)?.data.orEmpty()
    val followingIds = remember(following) { following.map { it.targetUserId }.toSet() }
    val savedIds = remember(savedPosts) { savedPosts.map { it.postId }.toSet() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .widthIn(max = 640.dp)
    ) {
        // Header + Search
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Discover",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                if (activeMode == DiscoverMode.DICTIONARY) {
                    Button(
                        onClick = onOpenCreateSign,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("dict_create_sign_btn")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Create Sign")
                    }
                }
            }

            if (activeMode != DiscoverMode.REELS) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search reels, tags, signs, creators...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("discover_search_input")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                DiscoverMode.entries.forEach { mode ->
                    val selected = activeMode == mode
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { activeMode = mode }
                            .testTag("discover_mode_${mode.name.lowercase()}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        when (activeMode) {
            DiscoverMode.TRENDING -> {
                val filteredPosts = posts.filter { post ->
                    searchQuery.isBlank() ||
                        post.caption.contains(searchQuery, ignoreCase = true) ||
                        post.authorName.contains(searchQuery, ignoreCase = true) ||
                        post.tags.any { it.contains(searchQuery, ignoreCase = true) }
                }.sortedByDescending { it.totalReactions }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TrendingUp,
                                    contentDescription = null,
                                    tint = ElectricBlue
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Trending AuraSigns Today",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = allSigns.take(4).joinToString("  •  ") { "${it.gestureGlyph} ${it.name}" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    items(filteredPosts, key = { it.id }) { post ->
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(92.dp)
                                        .clip(RoundedCornerShape(16.dp))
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
                                        text = "${post.authorName} ${post.topSignGlyph}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = post.caption,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = NeonPurple.copy(alpha = 0.2f),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .clickable { onOpenReactionKeyboard(post) }
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(horizontal = 12.dp)
                                            ) {
                                                Text(
                                                    text = "Throw Sign (${post.totalReactions})",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = NeonPurple
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            DiscoverMode.REELS -> {
                val reelList = posts.filter { it.mediaType == "REEL" }.ifEmpty { posts }
                if (reelList.isEmpty()) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text("No reels yet — create one in the Create tab!")
                    }
                } else {
                    val pagerState = rememberPagerState(pageCount = { reelList.size })
                    val pulse = rememberInfiniteTransition(label = "reel_pulse")
                    val discScale by pulse.animateFloat(
                        initialValue = 0.96f,
                        targetValue = 1.05f,
                        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
                        label = "reel_img_scale"
                    )

                    VerticalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        val reel = reelList[page]
                        val isSaved = reel.id in savedIds
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .clip(RoundedCornerShape(28.dp))
                                .background(Color.Black)
                        ) {
                            MediaArtwork(
                                imageKey = reel.imageKey,
                                mediaUri = reel.mediaUri,
                                filterName = reel.filterName,
                                captionFallback = reel.caption,
                                contentDescription = "Reel by ${reel.authorName}",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .scale(discScale)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0x66000000), Color.Transparent, Color(0xDD0B0914))
                                        )
                                    )
                            )

                            // Bottom-left creator info & audio ticker
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(18.dp)
                                    .fillMaxWidth(0.76f)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AvatarBubble(
                                        name = reel.authorName,
                                        photoUrl = reel.authorPhotoUrl,
                                        size = 38.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = reel.authorHandle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = reel.caption,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(0x88141026)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MusicNote,
                                            contentDescription = null,
                                            tint = ElectricBlue,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = reel.soundTitle.ifBlank { "Original Aura Audio" },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            // Right-rail floating reaction stack
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(14.dp)
                            ) {
                                val topSign = allSigns.firstOrNull()
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xAA1E1838),
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clickable {
                                            if (topSign != null) onQuickReact(reel, topSign)
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = reel.topSignGlyph.ifBlank { "🫰⚡" },
                                            fontSize = 22.sp
                                        )
                                    }
                                }
                                Text(
                                    text = "${reel.totalReactions}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )

                                Surface(
                                    shape = CircleShape,
                                    color = NeonPurple.copy(alpha = 0.85f),
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clickable { onOpenReactionKeyboard(reel) }
                                        .testTag("reel_keyboard_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Gesture,
                                            contentDescription = "Sign Keyboard",
                                            tint = Color.White
                                        )
                                    }
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xAA1E1838),
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clickable { onOpenComments(reel) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.ChatBubbleOutline,
                                            contentDescription = "Comments",
                                            tint = Color.White
                                        )
                                    }
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xAA1E1838),
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clickable { onToggleSave(reel, isSaved) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                            contentDescription = "Save Reel",
                                            tint = if (isSaved) SoftPink else Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            DiscoverMode.DICTIONARY -> {
                val filteredSigns = allSigns.filter { sign ->
                    val catOk = selectedCategory == null || sign.category == selectedCategory
                    val q = searchQuery.trim()
                    val qOk = q.isEmpty() ||
                        sign.name.contains(q, ignoreCase = true) ||
                        sign.slangMeaning.contains(q, ignoreCase = true) ||
                        sign.howToThrow.contains(q, ignoreCase = true)
                    catOk && qOk
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp)
                    ) {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("All (${allSigns.size})") }
                        )
                        SignCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text("${cat.badgeGlyph} ${cat.label}") }
                            )
                        }
                    }

                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredSigns, key = { it.id }) { sign ->
                            Card(
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, sign.accentColor.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(14.dp)
                                ) {
                                    AnimatedSignBadge(sign = sign, size = 64.dp, animate = true)
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = sign.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = sign.accentColor.copy(alpha = 0.18f)
                                            ) {
                                                Text(
                                                    text = sign.category.label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = sign.accentColor,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = sign.slangMeaning,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "How to throw: ${sign.howToThrow}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedButton(
                                            onClick = { onPracticeSign(sign) },
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Text("Throw Preview ${sign.auraSymbol}")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            DiscoverMode.CREATORS -> {
                val filteredCreators = creators.filter {
                    searchQuery.isBlank() ||
                        it.username.contains(searchQuery, ignoreCase = true) ||
                        it.handle.contains(searchQuery, ignoreCase = true)
                }.sortedByDescending { it.auraPoints }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(filteredCreators, key = { _, c -> c.userId }) { index, creator ->
                        val isFollowing = creator.userId in followingIds
                        val rankLabel = when (index) {
                            0 -> "🥇"
                            1 -> "🥈"
                            2 -> "🥉"
                            else -> "#${index + 1}"
                        }
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Text(
                                    text = rankLabel,
                                    fontSize = if (index < 3) 20.sp else 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(30.dp)
                                )
                                AvatarBubble(
                                    name = creator.username,
                                    photoUrl = creator.photoUrl,
                                    size = 48.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${creator.username} ${creator.moodEmoji}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${creator.handle} • ${creator.creatorStatus}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricBlue,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    AuraPointsPill(auraPoints = creator.auraPoints, compact = true)
                                }
                                if (creator.userId != currentUserId) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = { onToggleFollow(creator, isFollowing) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isFollowing) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text(if (isFollowing) "Locked In" else "Follow")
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
