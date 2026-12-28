package com.example.data.remote

import android.content.Context
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.data.model.ActivityNotification
import com.example.data.model.AuraCatalog
import com.example.data.model.ChannelMessage
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.data.model.CommunityChannel
import com.example.data.model.CustomSignModel
import com.example.data.model.FollowRef
import com.example.data.model.GameRoom
import com.example.data.model.PostComment
import com.example.data.model.PostReaction
import com.example.data.model.SavedPostRef
import com.example.data.model.SignCategory
import com.example.data.model.SignMotionStyle
import com.example.data.model.SocialPost
import com.example.data.model.StoryItem
import com.example.data.model.UserProfile
import com.example.data.model.UserSettings
import com.example.data.model.VentPost
import com.example.data.model.VibeSignCatalog
import com.example.data.model.VibeSignDef
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class VibeSignRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun <T> Flow<T>.logAndRethrowFirestoreError(
        operationType: OperationType,
        path: String,
        uid: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    // --- PROFILE & SETTINGS ---

    fun observeMyProfile(uid: String): Flow<UserProfile?> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logAndRethrowFirestoreError(OperationType.GET, path, uid)
        )
    }

    fun observeMySettings(uid: String): Flow<UserSettings?> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        val path = "users/$uid/private/settings"
        emitAll(
            db.collection("users").document(uid).collection("private").document("settings")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logAndRethrowFirestoreError(OperationType.GET, path, uid)
        )
    }

    fun observeDiscoverableCreators(uid: String): Flow<List<UserProfile>> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        val path = "users"
        emitAll(
            db.collection("users")
                .whereEqualTo("discoverable", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.followersCount }
                }
                .logAndRethrowFirestoreError(OperationType.LIST, path, uid)
        )
    }

    suspend fun completeOnboardingAndSeedStarterData(
        username: String,
        handle: String,
        bio: String,
        mood: String,
        moodEmoji: String,
        themeId: String,
        favoriteSigns: List<String>,
        darkModeEnabled: Boolean
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser
            val cleanHandle = handle.trim().let { if (it.startsWith("@")) it else "@$it" }
                .take(32).ifBlank { "@viber_${uid.take(5)}" }
            val cleanName = username.trim().take(50).ifBlank { user?.displayName ?: "Vibe Creator" }
            val cleanBio = bio.trim().take(220)
            val cleanFavs = favoriteSigns.take(8)
            val photoUrl = user?.photoUrl?.toString()?.take(500)

            val profileDoc = db.collection("users").document(uid)
            path = profileDoc.path
            val profilePayload = mapOf(
                "userId" to uid,
                "username" to cleanName,
                "handle" to cleanHandle,
                "bio" to cleanBio,
                "mood" to mood.take(40),
                "moodEmoji" to moodEmoji.take(16),
                "themeId" to themeId,
                "photoUrl" to photoUrl,
                "discoverable" to true,
                "followersCount" to 128L,
                "followingCount" to 34L,
                "streakCount" to 7L,
                "favoriteSigns" to cleanFavs,
                "badges" to listOf("Day One", "Sign Architect", "Aura +1000"),
                "creatorStatus" to "Sign Pioneer",
                "auraPoints" to 250L,
                "auraTier" to "Cooking",
                "gamesWon" to 0L,
                "gamesLost" to 0L,
                "timeSpentMinutes" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            profileDoc.set(profilePayload).await()

            val settingsDoc = db.collection("users").document(uid)
                .collection("private").document("settings")
            val settingsPayload = mapOf(
                "userId" to uid,
                "email" to user?.email?.take(254),
                "privateAccount" to false,
                "darkTheme" to darkModeEnabled,
                "showActivityStatus" to true,
                "disappearingDefault" to false,
                "notificationsEnabled" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            settingsDoc.set(settingsPayload).await()

            // Seed starter interactive feed, stories, custom sign, chats & welcome notification
            seedStarterExperience(uid, cleanName, cleanHandle, photoUrl)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    private suspend fun seedStarterExperience(
        uid: String,
        name: String,
        handle: String,
        photoUrl: String?
    ) {
        val existingPosts = db.collection("posts")
            .whereEqualTo("authorId", uid)
            .limit(1)
            .get()
            .await()
        if (!existingPosts.isEmpty) return

        val starterPosts = listOf(
            mapOf(
                "authorId" to uid,
                "authorName" to name,
                "authorHandle" to handle,
                "authorPhotoUrl" to photoUrl,
                "caption" to "Midnight skate run under neon signs — drop a Spark Snap if you're outside tonight ⚡",
                "mediaType" to "PHOTO",
                "imageKey" to "img_feed_skate",
                "filterName" to "Cyber Neon",
                "soundTitle" to "Late Night Glide — Synth Mix",
                "tags" to listOf("#NightSkate", "#AuraEra", "#NeonArc"),
                "visibility" to "PUBLIC",
                "totalReactions" to 42L,
                "commentsCount" to 3L,
                "topSignGlyph" to "🫰⚡",
                "topSignName" to "Spark Snap",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null },
            mapOf(
                "authorId" to uid,
                "authorName" to name,
                "authorHandle" to handle,
                "authorPhotoUrl" to photoUrl,
                "caption" to "2AM bedroom beat lab. Built a whole hook around the Cloud Float sign vibe 🎧",
                "mediaType" to "PHOTO",
                "imageKey" to "img_feed_studio",
                "filterName" to "Vapor Glow",
                "soundTitle" to "Bedroom Lo-Fi Demo v4",
                "tags" to listOf("#ProducerLife", "#CloudFloat", "#Studio"),
                "visibility" to "PUBLIC",
                "totalReactions" to 31L,
                "commentsCount" to 2L,
                "topSignGlyph" to "🫠🌊",
                "topSignName" to "Cloud Float",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null },
            mapOf(
                "authorId" to uid,
                "authorName" to name,
                "authorHandle" to handle,
                "authorPhotoUrl" to photoUrl,
                "caption" to "Tokyo-pop alley mural hunt! Swipe up for the full reel energy 🔥🤟",
                "mediaType" to "REEL",
                "imageKey" to "img_feed_streetart",
                "filterName" to "Electric Ice",
                "soundTitle" to "Cyber Alley (Sped Up) — 128 BPM",
                "tags" to listOf("#StreetArt", "#Reels", "#CyberPop"),
                "visibility" to "PUBLIC",
                "totalReactions" to 67L,
                "commentsCount" to 5L,
                "topSignGlyph" to "🔥🤟",
                "topSignName" to "Neon Flare",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
        )

        starterPosts.forEach { payload ->
            db.collection("posts").document().set(payload).await()
        }

        // Starter stories
        val starterStories = listOf(
            mapOf(
                "authorId" to uid,
                "authorName" to name,
                "authorHandle" to handle,
                "caption" to "Golden hour neon check-in ✨",
                "imageKey" to "img_feed_skate",
                "filterName" to "Cyber Neon",
                "visibility" to "PUBLIC",
                "signPromptGlyph" to "🫰⚡",
                "viewCount" to 24L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            mapOf(
                "authorId" to uid,
                "authorName" to "$name (Close Friends)",
                "authorHandle" to handle,
                "caption" to "Unreleased synth snippet just for the inner circle 🔒🎧",
                "imageKey" to "img_feed_studio",
                "filterName" to "Vapor Glow",
                "visibility" to "CLOSE_FRIENDS",
                "signPromptGlyph" to "🤙🔗",
                "viewCount" to 9L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        starterStories.forEach { payload ->
            db.collection("stories").document().set(payload).await()
        }

        // Starter custom VibeSign
        db.collection("customSigns").document().set(
            mapOf(
                "creatorId" to uid,
                "creatorName" to name,
                "name" to "Prism Wink",
                "slangMeaning" to "Lowkey iconic — effortlessly stole the spotlight.",
                "category" to "Custom",
                "gestureGlyph" to "🫶⚡",
                "auraSymbol" to "💎",
                "motionStyle" to "ORBIT",
                "accentHex" to "#00E5FF",
                "usageCount" to 18L,
                "visibility" to "PUBLIC",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        // Starter Group Squad & Streak DM Chat
        val squadRef = db.collection("chats").document()
        squadRef.set(
            mapOf(
                "title" to "Aura Squad Lounge",
                "chatType" to "GROUP",
                "ownerId" to uid,
                "memberUids" to listOf(uid),
                "themeId" to "NEON_PURPLE",
                "streakCount" to 14L,
                "disappearingHours" to 24L,
                "lastMessageText" to "Drop your signature sign for tonight's fit check!",
                "lastMessageSignGlyph" to "🫰⚡",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        squadRef.collection("messages").document().set(
            mapOf(
                "chatId" to squadRef.id,
                "senderId" to uid,
                "senderName" to name,
                "memberUids" to listOf(uid),
                "messageType" to "SIGN_BURST",
                "text" to "Squad Lounge is live! Send an AuraSign burst or disappearing Snap Drop.",
                "signId" to "spark_snap",
                "signGlyph" to "🫰⚡",
                "signName" to "Spark Snap",
                "ephemeral" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        val dmRef = db.collection("chats").document()
        dmRef.set(
            mapOf(
                "title" to "Daily Streak Vault",
                "chatType" to "DIRECT",
                "ownerId" to uid,
                "memberUids" to listOf(uid),
                "themeId" to "PINK_GLOW",
                "streakCount" to 21L,
                "disappearingHours" to 24L,
                "lastMessageText" to "21-day streak locked in! Keep throwing signs.",
                "lastMessageSignGlyph" to "🤙🔗",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        dmRef.collection("messages").document().set(
            mapOf(
                "chatId" to dmRef.id,
                "senderId" to uid,
                "senderName" to name,
                "memberUids" to listOf(uid),
                "messageType" to "VOICE_NOTE",
                "text" to "Voice memo: Late night studio vibes 🎙️",
                "voiceDurationSec" to 14L,
                "ephemeral" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        // Welcome notification
        db.collection("users").document(uid).collection("notifications").document().set(
            mapOf(
                "userId" to uid,
                "title" to "Welcome to Aura!",
                "body" to "Your Sign Pioneer badge and 21-day streak vault are active. Tap any post to throw an AuraSign.",
                "category" to "STREAK",
                "signGlyph" to "🫰⚡",
                "readFlag" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun updateProfile(
        username: String,
        handle: String,
        bio: String,
        mood: String,
        moodEmoji: String,
        themeId: String,
        favoriteSigns: List<String>
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            val cleanHandle = handle.trim().let { if (it.startsWith("@")) it else "@$it" }.take(32)
            require(username.trim().isNotEmpty()) { "Username cannot be empty" }
            require(cleanHandle.length >= 2) { "Handle must be at least 2 characters" }
            docRef.update(
                mapOf(
                    "username" to username.trim().take(50),
                    "handle" to cleanHandle,
                    "bio" to bio.trim().take(220),
                    "mood" to mood.trim().take(40),
                    "moodEmoji" to moodEmoji.trim().take(16),
                    "themeId" to themeId,
                    "favoriteSigns" to favoriteSigns.take(8),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePrivacySettings(
        privateAccount: Boolean,
        darkTheme: Boolean,
        showActivityStatus: Boolean,
        disappearingDefault: Boolean,
        notificationsEnabled: Boolean
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("private").document("settings")
            path = docRef.path
            docRef.update(
                mapOf(
                    "privateAccount" to privateAccount,
                    "darkTheme" to darkTheme,
                    "showActivityStatus" to showActivityStatus,
                    "disappearingDefault" to disappearingDefault,
                    "notificationsEnabled" to notificationsEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- POSTS & REELS ---

    fun observePublicPosts(uid: String): Flow<List<SocialPost>> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        val path = "posts"
        emitAll(
            db.collection("posts")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SocialPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrowFirestoreError(OperationType.LIST, path, uid)
        )
    }

    fun observeMyPosts(uid: String): Flow<List<SocialPost>> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        val path = "posts"
        emitAll(
            db.collection("posts")
                .whereEqualTo("authorId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SocialPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrowFirestoreError(OperationType.LIST, path, uid)
        )
    }

    suspend fun createPost(
        authorProfile: UserProfile?,
        caption: String,
        mediaType: String,
        imageKey: String?,
        mediaUri: String?,
        filterName: String,
        soundTitle: String?,
        tags: List<String>,
        visibility: String
    ): Result<String> {
        var path = "posts"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser
            val docRef = db.collection("posts").document()
            path = docRef.path
            val payload = mapOf(
                "authorId" to uid,
                "authorName" to (authorProfile?.username?.takeIf { it.isNotBlank() } ?: user?.displayName ?: "Vibe Creator").take(60),
                "authorHandle" to (authorProfile?.handle?.takeIf { it.isNotBlank() } ?: "@viber_${uid.take(5)}").take(32),
                "authorPhotoUrl" to (authorProfile?.photoUrl?.takeIf { it.isNotBlank() } ?: user?.photoUrl?.toString())?.take(500),
                "caption" to caption.trim().take(800),
                "mediaType" to mediaType,
                "imageKey" to imageKey?.takeIf { it.isNotBlank() }?.take(64),
                "mediaUri" to mediaUri?.takeIf { it.isNotBlank() }?.take(500),
                "filterName" to filterName.take(40),
                "soundTitle" to soundTitle?.takeIf { it.isNotBlank() }?.take(100),
                "tags" to tags.map { it.trim() }.filter { it.isNotBlank() }.take(8),
                "visibility" to visibility,
                "totalReactions" to 0L,
                "commentsCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun reactToPost(
        post: SocialPost,
        sign: VibeSignDef
    ): Result<Unit> {
        var path = "posts/${post.id}/reactions"
        return try {
            val uid = requireUserId()
            require(post.id.isNotBlank()) { "Post ID must not be blank" }
            val reactionRef = db.collection("posts").document(post.id)
                .collection("reactions").document(uid)
            path = reactionRef.path
            val existingReaction = reactionRef.get().await()
            if (existingReaction.exists()) {
                reactionRef.update(
                    mapOf(
                        "signId" to sign.id.take(80),
                        "signName" to sign.name.take(50),
                        "signGlyph" to sign.gestureGlyph.take(24),
                        "category" to sign.category.label.take(30),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                db.collection("posts").document(post.id).update(
                    mapOf(
                        "topSignGlyph" to sign.gestureGlyph.take(24),
                        "topSignName" to sign.name.take(40),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                reactionRef.set(
                    mapOf(
                        "userId" to uid,
                        "postId" to post.id,
                        "signId" to sign.id.take(80),
                        "signName" to sign.name.take(50),
                        "signGlyph" to sign.gestureGlyph.take(24),
                        "category" to sign.category.label.take(30),
                        "visibility" to post.visibility,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                db.collection("posts").document(post.id).update(
                    mapOf(
                        "totalReactions" to FieldValue.increment(1L),
                        "topSignGlyph" to sign.gestureGlyph.take(24),
                        "topSignName" to sign.name.take(40),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            if (sign.isUserCreated) {
                db.collection("customSigns").document(sign.id).update(
                    mapOf(
                        "usageCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // Record notification for user activity log
            db.collection("users").document(uid).collection("notifications").document().set(
                mapOf(
                    "userId" to uid,
                    "title" to "Threw ${sign.name} ${sign.gestureGlyph}",
                    "body" to "You reacted to ${post.authorName}'s ${post.mediaType.lowercase()} drop.",
                    "category" to "REACTION",
                    "signGlyph" to sign.gestureGlyph.take(24),
                    "readFlag" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observePostComments(postId: String, uid: String): Flow<List<PostComment>> = flow {
        require(postId.isNotBlank() && uid.isNotBlank()) { "Post ID and UID required" }
        val path = "posts/$postId/comments"
        emitAll(
            db.collection("posts").document(postId).collection("comments")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PostComment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrowFirestoreError(OperationType.LIST, path, uid)
        )
    }

    suspend fun addComment(
        post: SocialPost,
        authorProfile: UserProfile?,
        text: String,
        attachedSign: VibeSignDef?
    ): Result<Unit> {
        var path = "posts/${post.id}/comments"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(400)
            require(cleanText.isNotEmpty()) { "Comment cannot be empty" }
            val user = auth.currentUser
            val commentRef = db.collection("posts").document(post.id).collection("comments").document()
            path = commentRef.path
            val payload = mapOf(
                "postId" to post.id,
                "authorId" to uid,
                "authorName" to (authorProfile?.username?.takeIf { it.isNotBlank() } ?: user?.displayName ?: "Vibe Creator").take(60),
                "authorHandle" to (authorProfile?.handle?.takeIf { it.isNotBlank() } ?: "@viber_${uid.take(5)}").take(32),
                "text" to cleanText,
                "signId" to attachedSign?.id?.take(80),
                "signGlyph" to attachedSign?.gestureGlyph?.take(24),
                "visibility" to post.visibility,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            commentRef.set(payload).await()
            db.collection("posts").document(post.id).update(
                mapOf(
                    "commentsCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePost(postId: String): Result<Unit> {
        var path = "posts/$postId"
        return try {
            requireUserId()
            db.collection("posts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- SAVED POSTS & FOLLOWING ---

    fun observeSavedPosts(uid: String): Flow<List<SavedPostRef>> = flow {
        require(uid.isNotBlank()) { "UID required" }
        val path = "users/$uid/savedPosts"
        emitAll(
            db.collection("users").document(uid).collection("savedPosts")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SavedPostRef::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrowFirestoreError(OperationType.LIST, path, uid)
        )
    }

    suspend fun toggleSavePost(post: SocialPost, currentlySaved: Boolean): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("savedPosts").document(post.id)
            path = ref.path
            if (currentlySaved) {
                ref.delete().await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "postId" to post.id,
                    "authorName" to post.authorName.take(60),
                    "caption" to post.caption.take(500),
                    "imageKey" to post.imageKey.takeIf { it.isNotBlank() }?.take(64),
                    "mediaType" to post.mediaType,
                    "createdAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeFollowing(uid: String): Flow<List<FollowRef>> = flow {
        require(uid.isNotBlank()) { "UID required" }
        val path = "users/$uid/following"
        emitAll(
            db.collection("users").document(uid).collection("following")
                .snapshots()
                .map { snap -> snap.toObjects(FollowRef::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrowFirestoreError(OperationType.LIST, path, uid)
        )
    }

    suspend fun toggleFollowCreator(target: UserProfile, currentlyFollowing: Boolean): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("following").document(target.userId)
            path = ref.path
            if (currentlyFollowing) {
                ref.delete().await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "targetUserId" to target.userId,
                        "targetName" to target.username.take(60),
                        "targetHandle" to target.handle.take(32),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- STORIES ---

    fun observePublicStories(uid: String): Flow<List<StoryItem>> = flow {
        require(uid.isNotBlank()) { "UID required" }
        val path = "stories"
        emitAll(
            db.collection("stories")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(StoryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrowFirestoreError(OperationType.LIST, path, uid)
        )
    }

    fun observeMyStories(uid: String): Flow<List<StoryItem>> = flow {
        require(uid.isNotBlank()) { "UID required" }
        val path = "stories"
        emitAll(
            db.collection("stories")
                .whereEqualTo("authorId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(StoryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrowFirestoreError(OperationType.LIST, path, uid)
        )
    }

    suspend fun createStory(
        authorProfile: UserProfile?,
        caption: String,
        imageKey: String?,
        mediaUri: String?,
        filterName: String,
        closeFriendsOnly: Boolean,
        signPromptGlyph: String
    ): Result<Unit> {
        var path = "stories"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser
            val ref = db.collection("stories").document()
            path = ref.path
            val payload = mapOf(
                "authorId" to uid,
                "authorName" to (authorProfile?.username?.takeIf { it.isNotBlank() } ?: user?.displayName ?: "Vibe Creator").take(60),
                "authorHandle" to (authorProfile?.handle?.takeIf { it.isNotBlank() } ?: "@viber_${uid.take(5)}").take(32),
                "caption" to caption.trim().take(300),
                "imageKey" to imageKey?.takeIf { it.isNotBlank() }?.take(64),
                "mediaUri" to mediaUri?.takeIf { it.isNotBlank() }?.take(500),
                "filterName" to filterName.take(40),
                "visibility" to if (closeFriendsOnly) "CLOSE_FRIENDS" else "PUBLIC",
                "signPromptGlyph" to signPromptGlyph.take(24),
                "viewCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun incrementStoryView(story: StoryItem): Result<Unit> {
        var path = "stories/${story.id}"
        return try {
            requireUserId()
            db.collection("stories").document(story.id).update(
                mapOf(
                    "viewCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- CUSTOM SIGNS ---

    fun observePublicCustomSigns(uid: String): Flow<List<VibeSignDef>> = flow {
        require(uid.isNotBlank()) { "UID required" }
        val path = "customSigns"
        emitAll(
            db.collection("customSigns")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CustomSignModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.toVibeSignDef() }
                }
                .logAndRethrowFirestoreError(OperationType.LIST, path, uid)
        )
    }

    fun observeMyCustomSigns(uid: String): Flow<List<VibeSignDef>> = flow {
        require(uid.isNotBlank()) { "UID required" }
        val path = "customSigns"
        emitAll(
            db.collection("customSigns")
                .whereEqualTo("creatorId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CustomSignModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.toVibeSignDef() }
                }
                .logAndRethrowFirestoreError(OperationType.LIST, path, uid)
        )
    }

    suspend fun createCustomSign(
        creatorProfile: UserProfile?,
        name: String,
        slangMeaning: String,
        category: SignCategory,
        gestureGlyph: String,
        auraSymbol: String,
        motionStyle: SignMotionStyle,
        accentHex: String,
        visibility: String
    ): Result<String> {
        var path = "customSigns"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser
            val cleanName = name.trim().take(36)
            val cleanMeaning = slangMeaning.trim().take(160)
            require(cleanName.length >= 2) { "Sign name must be at least 2 characters" }
            require(cleanMeaning.length >= 2) { "Meaning must be at least 2 characters" }

            val ref = db.collection("customSigns").document()
            path = ref.path
            ref.set(
                mapOf(
                    "creatorId" to uid,
                    "creatorName" to (creatorProfile?.username?.takeIf { it.isNotBlank() } ?: user?.displayName ?: "Vibe Creator").take(60),
                    "name" to cleanName,
                    "slangMeaning" to cleanMeaning,
                    "category" to category.label.take(30),
                    "gestureGlyph" to gestureGlyph.take(24),
                    "auraSymbol" to auraSymbol.take(16),
                    "motionStyle" to motionStyle.name,
                    "accentHex" to accentHex.take(12),
                    "usageCount" to 1L,
                    "visibility" to visibility,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- CHATS & MESSAGES ---

    fun observeMyChats(uid: String): Flow<List<ChatThread>> = flow {
        require(uid.isNotBlank()) { "UID required" }
        val path = "chats"
        emitAll(
            db.collection("chats")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatThread::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrowFirestoreError(OperationType.LIST, path, uid)
        )
    }

    fun observeChatMessages(chatId: String, uid: String): Flow<List<ChatMessage>> = flow {
        require(chatId.isNotBlank() && uid.isNotBlank()) { "Chat ID and UID required" }
        val path = "chats/$chatId/messages"
        emitAll(
            db.collection("chats").document(chatId).collection("messages")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrowFirestoreError(OperationType.LIST, path, uid)
        )
    }

    suspend fun createChatThread(
        title: String,
        chatType: String,
        otherMemberUids: List<String>,
        themeId: String,
        disappearingHours: Long
    ): Result<String> {
        var path = "chats"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(60)
            require(cleanTitle.isNotEmpty()) { "Chat name cannot be empty" }
            val members = (listOf(uid) + otherMemberUids).distinct().take(20)
            val ref = db.collection("chats").document()
            path = ref.path
            ref.set(
                mapOf(
                    "title" to cleanTitle,
                    "chatType" to chatType,
                    "ownerId" to uid,
                    "memberUids" to members,
                    "themeId" to themeId,
                    "streakCount" to 1L,
                    "disappearingHours" to disappearingHours.coerceIn(0L, 168L),
                    "lastMessageText" to "New Aura chat started ✨",
                    "lastMessageSignGlyph" to "🫶",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendChatMessage(
        chat: ChatThread,
        senderProfile: UserProfile?,
        messageType: String,
        text: String,
        sign: VibeSignDef?,
        voiceDurationSec: Long = 0L,
        ephemeral: Boolean = chat.disappearingHours > 0L
    ): Result<Unit> {
        var path = "chats/${chat.id}/messages"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser
            val cleanText = text.trim().take(1000)
            require(cleanText.isNotEmpty() || sign != null) { "Message cannot be empty" }
            val msgRef = db.collection("chats").document(chat.id).collection("messages").document()
            path = msgRef.path

            val payload = mapOf(
                "chatId" to chat.id,
                "senderId" to uid,
                "senderName" to (senderProfile?.username?.takeIf { it.isNotBlank() } ?: user?.displayName ?: "Vibe Creator").take(60),
                "memberUids" to chat.memberUids.ifEmpty { listOf(uid) }.take(20),
                "messageType" to messageType,
                "text" to cleanText.ifBlank { sign?.slangMeaning ?: "AuraSign Burst" },
                "signId" to sign?.id?.take(80),
                "signGlyph" to sign?.gestureGlyph?.take(24),
                "signName" to sign?.name?.take(50),
                "voiceDurationSec" to if (messageType == "VOICE_NOTE") voiceDurationSec.coerceIn(1L, 600L) else null,
                "ephemeral" to ephemeral,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            msgRef.set(payload).await()
            db.collection("chats").document(chat.id).update(
                mapOf(
                    "lastMessageText" to (cleanText.ifBlank { "${sign?.name ?: "AuraSign"} ${sign?.gestureGlyph ?: ""}" }).take(300),
                    "lastMessageSignGlyph" to (sign?.gestureGlyph ?: chat.lastMessageSignGlyph.ifBlank { "💬" }).take(24),
                    "streakCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun reactToChatMessage(chatId: String, messageId: String, signGlyph: String): Result<Unit> {
        var path = "chats/$chatId/messages/$messageId"
        return try {
            requireUserId()
            db.collection("chats").document(chatId).collection("messages").document(messageId)
                .update(
                    mapOf(
                        "reactionGlyph" to signGlyph.take(24),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateChatConfig(chatId: String, themeId: String, disappearingHours: Long): Result<Unit> {
        var path = "chats/$chatId"
        return try {
            requireUserId()
            db.collection("chats").document(chatId).update(
                mapOf(
                    "themeId" to themeId,
                    "disappearingHours" to disappearingHours.coerceIn(0L, 168L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- NOTIFICATIONS ---

    fun observeNotifications(uid: String): Flow<List<ActivityNotification>> = flow {
        require(uid.isNotBlank()) { "UID required" }
        val path = "users/$uid/notifications"
        emitAll(
            db.collection("users").document(uid).collection("notifications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ActivityNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrowFirestoreError(OperationType.LIST, path, uid)
        )
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("notifications").document(notificationId)
            path = ref.path
            ref.update(
                mapOf(
                    "readFlag" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- GEN Z VENT LOUNGE (FRUSTRATION RELIEF) ---

    fun observeVentPosts(uid: String): Flow<List<VentPost>> = flow {
        require(uid.isNotBlank()) { "UID required" }
        val path = "ventPosts"
        emitAll(
            db.collection("ventPosts")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(VentPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrowFirestoreError(OperationType.LIST, path, uid)
        )
    }

    suspend fun seedVentDefaultsIfEmpty(): Result<Unit> {
        var path = "ventPosts"
        return try {
            val uid = requireUserId()
            val existing = db.collection("ventPosts")
                .whereEqualTo("visibility", "PUBLIC")
                .limit(1)
                .get()
                .await()
            if (!existing.isEmpty) return Result.success(Unit)

            val starterVents = listOf(
                mapOf(
                    "authorId" to uid,
                    "displayAlias" to "Neon Ghost",
                    "anonymousMode" to true,
                    "slangPrompt" to "Lowkey crashing out",
                    "moodLevel" to "CRASH_OUT",
                    "text" to "Group project teammates literally ghosted until 11:58 PM... I am running purely on iced matcha and vibes rn 💀",
                    "signGlyph" to "🫠🌊",
                    "relatableCount" to 19L,
                    "supportCount" to 12L,
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                mapOf(
                    "authorId" to uid,
                    "displayAlias" to "Midnight Anon",
                    "anonymousMode" to true,
                    "slangPrompt" to "It's giving Monday",
                    "moodLevel" to "SPICY",
                    "text" to "Why did my 8 AM lecture feel like a 4-hour boss battle with zero checkpoints?? Need an Aura Reset asap.",
                    "signGlyph" to "🧘✨",
                    "relatableCount" to 27L,
                    "supportCount" to 16L,
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                mapOf(
                    "authorId" to uid,
                    "displayAlias" to "Cyber Otter",
                    "anonymousMode" to false,
                    "slangPrompt" to "Need a vibe reset",
                    "moodLevel" to "CHILL_NOW",
                    "text" to "Put my phone on DND for an hour, blasted synthwave, and actually stopped spiraling. Protect your peace besties 🫶",
                    "signGlyph" to "🫶",
                    "relatableCount" to 34L,
                    "supportCount" to 29L,
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            starterVents.forEach { payload ->
                val ref = db.collection("ventPosts").document()
                path = ref.path
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun createVentPost(
        authorProfile: UserProfile?,
        anonymousMode: Boolean,
        customAlias: String,
        slangPrompt: String,
        moodLevel: String,
        text: String,
        sign: VibeSignDef?
    ): Result<String> {
        var path = "ventPosts"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser
            val cleanText = text.trim().take(500)
            require(cleanText.isNotEmpty()) { "Vent message cannot be empty" }
            val alias = if (anonymousMode) {
                customAlias.trim().ifBlank { VibeSignCatalog.ventAliasPool.random() }.take(50)
            } else {
                (authorProfile?.username?.takeIf { it.isNotBlank() } ?: user?.displayName ?: "Vibe Creator").take(50)
            }
            val ref = db.collection("ventPosts").document()
            path = ref.path
            val payload = mapOf(
                "authorId" to uid,
                "displayAlias" to alias,
                "anonymousMode" to anonymousMode,
                "slangPrompt" to slangPrompt.trim().ifBlank { "Unfiltered hot take" }.take(80),
                "moodLevel" to moodLevel,
                "text" to cleanText,
                "signGlyph" to sign?.gestureGlyph?.take(24),
                "relatableCount" to 0L,
                "supportCount" to 0L,
                "visibility" to "PUBLIC",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun reactToVentPost(
        vent: VentPost,
        isRelatable: Boolean,
        sign: VibeSignDef? = null
    ): Result<Unit> {
        var path = "ventPosts/${vent.id}"
        return try {
            requireUserId()
            val updates = mutableMapOf<String, Any>(
                (if (isRelatable) "relatableCount" else "supportCount") to FieldValue.increment(1L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (sign != null) {
                updates["signGlyph"] = sign.gestureGlyph.take(24)
            }
            db.collection("ventPosts").document(vent.id).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteVentPost(ventId: String): Result<Unit> {
        var path = "ventPosts/$ventId"
        return try {
            requireUserId()
            db.collection("ventPosts").document(ventId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- DISCORD-STYLE COMMUNITY CHANNELS ---

    fun observeCommunityChannels(uid: String): Flow<List<CommunityChannel>> = flow {
        require(uid.isNotBlank()) { "UID required" }
        val path = "communityChannels"
        emitAll(
            db.collection("communityChannels")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CommunityChannel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<CommunityChannel> { it.serverName }.thenBy { it.channelKind }.thenBy { it.channelName })
                }
                .logAndRethrowFirestoreError(OperationType.LIST, path, uid)
        )
    }

    fun observeChannelMessages(channelId: String, uid: String): Flow<List<ChannelMessage>> = flow {
        require(channelId.isNotBlank() && uid.isNotBlank()) { "Channel ID and UID required" }
        val path = "communityChannels/$channelId/messages"
        emitAll(
            db.collection("communityChannels").document(channelId).collection("messages")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChannelMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrowFirestoreError(OperationType.LIST, path, uid)
        )
    }

    suspend fun seedDiscordChannelsIfEmpty(authorProfile: UserProfile?): Result<Unit> {
        var path = "communityChannels"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser
            val existing = db.collection("communityChannels")
                .whereEqualTo("visibility", "PUBLIC")
                .limit(1)
                .get()
                .await()
            if (!existing.isEmpty) return Result.success(Unit)

            val senderName = (authorProfile?.username?.takeIf { it.isNotBlank() } ?: user?.displayName ?: "Vibe Host").take(60)
            val senderHandle = (authorProfile?.handle?.takeIf { it.isNotBlank() } ?: "@viber_${uid.take(5)}").take(32)

            VibeSignCatalog.starterDiscordChannels.forEach { starter ->
                val chRef = db.collection("communityChannels").document()
                path = chRef.path
                chRef.set(
                    mapOf(
                        "serverName" to starter.serverName,
                        "channelName" to starter.channelName,
                        "topic" to starter.topic,
                        "channelKind" to starter.channelKind,
                        "activeVoiceCount" to starter.initialVoiceCount,
                        "creatorId" to uid,
                        "visibility" to "PUBLIC",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()

                val msgRef = chRef.collection("messages").document()
                path = msgRef.path
                msgRef.set(
                    mapOf(
                        "channelId" to chRef.id,
                        "senderId" to uid,
                        "senderName" to senderName,
                        "senderHandle" to senderHandle,
                        "roleTag" to "Server Mod",
                        "text" to starter.starterMessage,
                        "signGlyph" to starter.starterSignGlyph,
                        "reactionCount" to 3L,
                        "visibility" to "PUBLIC",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun createCommunityChannel(
        serverName: String,
        channelName: String,
        topic: String,
        channelKind: String
    ): Result<String> {
        var path = "communityChannels"
        return try {
            val uid = requireUserId()
            val cleanServer = serverName.trim().ifBlank { "Aura HQ" }.take(50)
            val cleanChannel = channelName.trim()
                .lowercase()
                .replace(" ", "-")
                .removePrefix("#")
                .take(40)
            require(cleanChannel.length >= 2) { "Channel name must be at least 2 characters" }
            val cleanTopic = topic.trim().ifBlank { "Open community hangout ✨" }.take(160)

            val ref = db.collection("communityChannels").document()
            path = ref.path
            ref.set(
                mapOf(
                    "serverName" to cleanServer,
                    "channelName" to cleanChannel,
                    "topic" to cleanTopic,
                    "channelKind" to if (channelKind == "VOICE") "VOICE" else "TEXT",
                    "activeVoiceCount" to if (channelKind == "VOICE") 1L else 0L,
                    "creatorId" to uid,
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleVoiceChannelPresence(channel: CommunityChannel, joining: Boolean): Result<Unit> {
        var path = "communityChannels/${channel.id}"
        return try {
            requireUserId()
            val nextCount = if (joining) {
                (channel.activeVoiceCount + 1L).coerceAtMost(500L)
            } else {
                (channel.activeVoiceCount - 1L).coerceAtLeast(0L)
            }
            db.collection("communityChannels").document(channel.id).update(
                mapOf(
                    "activeVoiceCount" to nextCount,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendChannelMessage(
        channel: CommunityChannel,
        senderProfile: UserProfile?,
        roleTag: String,
        text: String,
        sign: VibeSignDef?
    ): Result<Unit> {
        var path = "communityChannels/${channel.id}/messages"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser
            val cleanText = text.trim().take(600)
            require(cleanText.isNotEmpty() || sign != null) { "Message cannot be empty" }
            val msgRef = db.collection("communityChannels").document(channel.id)
                .collection("messages").document()
            path = msgRef.path
            val payload = mapOf(
                "channelId" to channel.id,
                "senderId" to uid,
                "senderName" to (senderProfile?.username?.takeIf { it.isNotBlank() } ?: user?.displayName ?: "Vibe Creator").take(60),
                "senderHandle" to (senderProfile?.handle?.takeIf { it.isNotBlank() } ?: "@viber_${uid.take(5)}").take(32),
                "roleTag" to roleTag.trim().ifBlank { "Squad Member" }.take(30),
                "text" to cleanText.ifBlank { "${sign?.name ?: "AuraSign"} ${sign?.gestureGlyph ?: ""}" },
                "signGlyph" to sign?.gestureGlyph?.take(24),
                "reactionCount" to 0L,
                "visibility" to "PUBLIC",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            msgRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun reactToChannelMessage(
        channelId: String,
        messageId: String,
        sign: VibeSignDef
    ): Result<Unit> {
        var path = "communityChannels/$channelId/messages/$messageId"
        return try {
            requireUserId()
            db.collection("communityChannels").document(channelId)
                .collection("messages").document(messageId)
                .update(
                    mapOf(
                        "reactionCount" to FieldValue.increment(1L),
                        "signGlyph" to sign.gestureGlyph.take(24),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- QUICK SNAP DROP ---

    suspend fun sendQuickSnapToChat(
        chat: ChatThread,
        senderProfile: UserProfile?,
        caption: String,
        filterName: String,
        sign: VibeSignDef?
    ): Result<Unit> {
        val snapCaption = buildString {
            append("⚡ Quick Snap [")
            append(filterName)
            append("]")
            val clean = caption.trim()
            if (clean.isNotBlank()) {
                append(": ")
                append(clean)
            }
        }
        return sendChatMessage(
            chat = chat,
            senderProfile = senderProfile,
            messageType = "SNAP_DROP",
            text = snapCaption,
            sign = sign,
            voiceDurationSec = 0L,
            ephemeral = true
        )
    }

    // --- AURA POINTS & SQUAD GAME ARENA ---

    suspend fun adjustMyAuraPoints(
        delta: Long,
        wonGame: Boolean = false,
        lostGame: Boolean = false,
        addMinutes: Long = 0L
    ): Result<Long> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            path = ref.path
            val snap = ref.get().await()
            val currentPoints = snap.getLong("auraPoints") ?: 100L
            val nextPoints = (currentPoints + delta).coerceIn(-100000L, 10000000L)
            val nextTier = AuraCatalog.computeTier(nextPoints).label

            val updates = mutableMapOf<String, Any>(
                "auraPoints" to nextPoints,
                "auraTier" to nextTier,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (wonGame) updates["gamesWon"] = FieldValue.increment(1L)
            if (lostGame) updates["gamesLost"] = FieldValue.increment(1L)
            if (addMinutes > 0L) updates["timeSpentMinutes"] = FieldValue.increment(addMinutes)

            ref.update(updates).await()
            Result.success(nextPoints)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeGameRooms(uid: String): Flow<List<GameRoom>> = flow {
        require(uid.isNotBlank()) { "UID required" }
        val path = "gameRooms"
        emitAll(
            db.collection("gameRooms")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(GameRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrowFirestoreError(OperationType.LIST, path, uid)
        )
    }

    suspend fun seedGameRoomsIfEmpty(authorProfile: UserProfile?): Result<Unit> {
        var path = "gameRooms"
        return try {
            val uid = requireUserId()
            val existing = db.collection("gameRooms")
                .whereEqualTo("visibility", "PUBLIC")
                .limit(1)
                .get()
                .await()
            if (!existing.isEmpty) return Result.success(Unit)

            val hostName = (authorProfile?.username?.takeIf { it.isNotBlank() } ?: auth.currentUser?.displayName ?: "Squad Host").take(60)
            val starters = listOf(
                mapOf(
                    "title" to "Midnight Sign Battle",
                    "hostId" to uid,
                    "hostName" to hostName,
                    "gameType" to "SIGN_MATCH",
                    "levelNumber" to 1L,
                    "stakeAura" to 50L,
                    "status" to "OPEN",
                    "participantUids" to listOf(uid),
                    "participantNames" to listOf(hostName),
                    "hostScore" to 320L,
                    "challengerScore" to 0L,
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                mapOf(
                    "title" to "Vibe or Cap? Open Lobby",
                    "hostId" to uid,
                    "hostName" to hostName,
                    "gameType" to "VIBE_OR_CAP",
                    "levelNumber" to 2L,
                    "stakeAura" to 100L,
                    "status" to "OPEN",
                    "participantUids" to listOf(uid),
                    "participantNames" to listOf(hostName),
                    "hostScore" to 300L,
                    "challengerScore" to 0L,
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            starters.forEach { payload ->
                val ref = db.collection("gameRooms").document()
                path = ref.path
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun createGameRoom(
        hostProfile: UserProfile?,
        title: String,
        gameType: String,
        levelNumber: Long,
        stakeAura: Long,
        hostScore: Long
    ): Result<String> {
        var path = "gameRooms"
        return try {
            val uid = requireUserId()
            val hostName = (hostProfile?.username?.takeIf { it.isNotBlank() } ?: auth.currentUser?.displayName ?: "Aura Player").take(60)
            val cleanTitle = title.trim().ifBlank { "Squad Aura Challenge" }.take(60)
            val safeStake = stakeAura.coerceIn(10L, 500L)
            val safeLevel = levelNumber.coerceIn(1L, 10L)
            val safeScore = hostScore.coerceIn(0L, 10000L)

            val ref = db.collection("gameRooms").document()
            path = ref.path
            ref.set(
                mapOf(
                    "title" to cleanTitle,
                    "hostId" to uid,
                    "hostName" to hostName,
                    "gameType" to gameType,
                    "levelNumber" to safeLevel,
                    "stakeAura" to safeStake,
                    "status" to "OPEN",
                    "participantUids" to listOf(uid),
                    "participantNames" to listOf(hostName),
                    "hostScore" to safeScore,
                    "challengerScore" to 0L,
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    data class ChallengeOutcome(
        val didWin: Boolean,
        val isTie: Boolean,
        val auraDelta: Long,
        val myScore: Long,
        val opponentScore: Long,
        val opponentName: String
    )

    suspend fun submitChallengeScore(
        room: GameRoom,
        challengerProfile: UserProfile?,
        myScore: Long
    ): Result<ChallengeOutcome> {
        var path = "gameRooms/${room.id}"
        return try {
            val uid = requireUserId()
            val myName = (challengerProfile?.username?.takeIf { it.isNotBlank() } ?: auth.currentUser?.displayName ?: "Challenger").take(60)
            val safeMyScore = myScore.coerceIn(0L, 10000L)
            val opponentScore = room.hostScore
            val didWin = safeMyScore > opponentScore
            val isTie = safeMyScore == opponentScore

            val winnerId = when {
                didWin -> uid
                isTie -> room.hostId
                else -> room.hostId
            }
            val winnerName = when {
                didWin -> myName
                else -> room.hostName
            }

            val updatedUids = (room.participantUids + uid).distinct().take(12)
            val updatedNames = (room.participantNames + myName).distinct().take(12)

            db.collection("gameRooms").document(room.id).update(
                mapOf(
                    "status" to "FINISHED",
                    "participantUids" to updatedUids,
                    "participantNames" to updatedNames,
                    "challengerId" to uid,
                    "challengerName" to myName,
                    "challengerScore" to safeMyScore,
                    "winnerId" to winnerId,
                    "winnerName" to winnerName,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val delta = when {
                didWin -> room.stakeAura
                isTie -> 0L
                else -> -room.stakeAura
            }
            if (delta != 0L) {
                adjustMyAuraPoints(
                    delta = delta,
                    wonGame = didWin,
                    lostGame = !didWin && !isTie
                )
            }

            Result.success(
                ChallengeOutcome(
                    didWin = didWin,
                    isTie = isTie,
                    auraDelta = delta,
                    myScore = safeMyScore,
                    opponentScore = opponentScore,
                    opponentName = room.hostName
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteGameRoom(roomId: String): Result<Unit> {
        var path = "gameRooms/$roomId"
        return try {
            requireUserId()
            db.collection("gameRooms").document(roomId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}

fun CustomSignModel.toVibeSignDef(): VibeSignDef {
    val parsedCategory = SignCategory.entries.firstOrNull {
        it.label.equals(category, ignoreCase = true) || it.name.equals(category, ignoreCase = true)
    } ?: SignCategory.CUSTOM
    val parsedMotion = SignMotionStyle.entries.firstOrNull {
        it.name.equals(motionStyle, ignoreCase = true)
    } ?: SignMotionStyle.PULSE
    val parsedColor = try {
        val hex = accentHex.removePrefix("#")
        Color(("FF$hex").toLong(16))
    } catch (_: Exception) {
        Color(0xFFB565FF)
    }
    return VibeSignDef(
        id = id.ifBlank { name.lowercase().replace(" ", "_") },
        name = name,
        slangMeaning = slangMeaning,
        howToThrow = "Created by $creatorName — tap or hold to burst with ${parsedMotion.label} aura.",
        category = parsedCategory,
        gestureGlyph = gestureGlyph,
        auraSymbol = auraSymbol.ifBlank { "✨" },
        motionStyle = parsedMotion,
        accentColor = parsedColor,
        originTag = "Community Sign",
        popularityScore = usageCount.toInt().coerceIn(1, 999),
        isUserCreated = true,
        creatorName = creatorName
    )
}
