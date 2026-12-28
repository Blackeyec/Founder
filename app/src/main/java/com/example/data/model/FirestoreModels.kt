package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val handle: String = "",
    val bio: String = "",
    val mood: String = "Vibing",
    val moodEmoji: String = "✨",
    val themeId: String = "NEON_OBSIDIAN",
    val avatarKey: String = "",
    val photoUrl: String = "",
    val discoverable: Boolean = true,
    val followersCount: Long = 0L,
    val followingCount: Long = 0L,
    val streakCount: Long = 1L,
    val favoriteSigns: List<String> = emptyList(),
    val badges: List<String> = listOf("Day One"),
    val creatorStatus: String = "Rising Creator",
    val auraPoints: Long = 100L,
    val auraTier: String = "Rising Aura",
    val gamesWon: Long = 0L,
    val gamesLost: Long = 0L,
    val timeSpentMinutes: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserSettings(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val privateAccount: Boolean = false,
    val darkTheme: Boolean = true,
    val showActivityStatus: Boolean = true,
    val disappearingDefault: Boolean = false,
    val notificationsEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SocialPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorHandle: String = "",
    val authorAvatarKey: String = "",
    val authorPhotoUrl: String = "",
    val caption: String = "",
    val mediaType: String = "PHOTO",
    val imageKey: String = "",
    val mediaUri: String = "",
    val filterName: String = "Raw",
    val soundTitle: String = "",
    val tags: List<String> = emptyList(),
    val visibility: String = "PUBLIC",
    val totalReactions: Long = 0L,
    val commentsCount: Long = 0L,
    val topSignGlyph: String = "",
    val topSignName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PostReaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val postId: String = "",
    val signId: String = "",
    val signName: String = "",
    val signGlyph: String = "",
    val category: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PostComment(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorHandle: String = "",
    val text: String = "",
    val signId: String = "",
    val signGlyph: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StoryItem(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorHandle: String = "",
    val authorAvatarKey: String = "",
    val caption: String = "",
    val imageKey: String = "",
    val mediaUri: String = "",
    val filterName: String = "Cyber Neon",
    val visibility: String = "PUBLIC",
    val signPromptGlyph: String = "🫶",
    val viewCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomSignModel(
    @DocumentId val id: String = "",
    val creatorId: String = "",
    val creatorName: String = "",
    val name: String = "",
    val slangMeaning: String = "",
    val category: String = "Mood",
    val gestureGlyph: String = "🫰✨",
    val auraSymbol: String = "⚡",
    val motionStyle: String = "PULSE",
    val accentHex: String = "#B565FF",
    val usageCount: Long = 1L,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatThread(
    @DocumentId val id: String = "",
    val title: String = "",
    val chatType: String = "DIRECT",
    val ownerId: String = "",
    val memberUids: List<String> = emptyList(),
    val themeId: String = "NEON_PURPLE",
    val streakCount: Long = 1L,
    val disappearingHours: Long = 0L,
    val lastMessageText: String = "",
    val lastMessageSignGlyph: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val chatId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val memberUids: List<String> = emptyList(),
    val messageType: String = "TEXT",
    val text: String = "",
    val signId: String = "",
    val signGlyph: String = "",
    val signName: String = "",
    val voiceDurationSec: Long = 0L,
    val reactionGlyph: String = "",
    val ephemeral: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedPostRef(
    @DocumentId val id: String = "",
    val userId: String = "",
    val postId: String = "",
    val authorName: String = "",
    val caption: String = "",
    val imageKey: String = "",
    val mediaType: String = "PHOTO",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FollowRef(
    @DocumentId val id: String = "",
    val userId: String = "",
    val targetUserId: String = "",
    val targetName: String = "",
    val targetHandle: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ActivityNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "REACTION",
    val signGlyph: String = "✨",
    val readFlag: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VentPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val displayAlias: String = "",
    val anonymousMode: Boolean = false,
    val slangPrompt: String = "",
    val moodLevel: String = "LOWKEY",
    val text: String = "",
    val signGlyph: String = "",
    val relatableCount: Long = 0L,
    val supportCount: Long = 0L,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityChannel(
    @DocumentId val id: String = "",
    val serverName: String = "",
    val channelName: String = "",
    val topic: String = "",
    val channelKind: String = "TEXT",
    val activeVoiceCount: Long = 0L,
    val creatorId: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChannelMessage(
    @DocumentId val id: String = "",
    val channelId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderHandle: String = "",
    val roleTag: String = "Vibe Member",
    val text: String = "",
    val signGlyph: String = "",
    val reactionCount: Long = 0L,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GameRoom(
    @DocumentId val id: String = "",
    val title: String = "",
    val hostId: String = "",
    val hostName: String = "",
    val gameType: String = "SIGN_MATCH",
    val levelNumber: Long = 1L,
    val stakeAura: Long = 50L,
    val status: String = "OPEN",
    val participantUids: List<String> = emptyList(),
    val participantNames: List<String> = emptyList(),
    val hostScore: Long = 0L,
    val challengerId: String = "",
    val challengerName: String = "",
    val challengerScore: Long = 0L,
    val winnerId: String = "",
    val winnerName: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
