package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ActivityNotification
import com.example.data.model.AuraCatalog
import com.example.data.model.ChannelMessage
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.data.model.CommunityChannel
import com.example.data.model.FollowRef
import com.example.data.model.GameRoom
import com.example.data.model.PostComment
import com.example.data.model.SavedPostRef
import com.example.data.model.SignCategory
import com.example.data.model.SignMotionStyle
import com.example.data.model.SocialPost
import com.example.data.model.StoryItem
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.UserSettings
import com.example.data.model.VentPost
import com.example.data.model.VibeSignCatalog
import com.example.data.model.VibeSignDef
import com.example.data.preferences.ThemePreferencesRepository
import com.example.data.remote.VibeSignRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuraResultEvent(
    val delta: Long,
    val title: String,
    val subtitle: String,
    val isGameOutcome: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class SocialViewModel(
    private val repository: VibeSignRepository,
    private val themePrefs: ThemePreferencesRepository,
    val currentUserId: String
) : ViewModel() {

    private companion object {
        const val TAG = "SocialViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }

    private fun <T> Flow<T>.toUiStateFlow(
        initial: UiState<T> = UiState.Loading,
        errorLabel: String
    ): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, errorLabel, rootError)
                emit(UiState.Error(rootError.message ?: errorLabel))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = initial
            )

    val myProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeMyProfile(currentUserId)
            .toUiStateFlow(errorLabel = "Failed to load profile")

    val mySettingsState: StateFlow<UiState<UserSettings?>> =
        repository.observeMySettings(currentUserId)
            .toUiStateFlow(errorLabel = "Failed to load privacy settings")

    val feedPostsState: StateFlow<UiState<List<SocialPost>>> =
        combine(
            repository.observePublicPosts(currentUserId),
            repository.observeMyPosts(currentUserId)
        ) { publicPosts, myPosts ->
            (myPosts + publicPosts).distinctBy { it.id }
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }.toUiStateFlow(errorLabel = "Failed to load feed")

    val storiesState: StateFlow<UiState<List<StoryItem>>> =
        combine(
            repository.observePublicStories(currentUserId),
            repository.observeMyStories(currentUserId)
        ) { publicStories, myStories ->
            (myStories + publicStories).distinctBy { it.id }
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }.toUiStateFlow(errorLabel = "Failed to load stories")

    val customSignsState: StateFlow<UiState<List<VibeSignDef>>> =
        combine(
            repository.observePublicCustomSigns(currentUserId),
            repository.observeMyCustomSigns(currentUserId)
        ) { pubSigns, mySigns ->
            (mySigns + pubSigns).distinctBy { it.id }
        }.toUiStateFlow(errorLabel = "Failed to load custom signs")

    val chatsState: StateFlow<UiState<List<ChatThread>>> =
        repository.observeMyChats(currentUserId)
            .toUiStateFlow(errorLabel = "Failed to load chats")

    val discoverCreatorsState: StateFlow<UiState<List<UserProfile>>> =
        repository.observeDiscoverableCreators(currentUserId)
            .toUiStateFlow(errorLabel = "Failed to load creators")

    val savedPostsState: StateFlow<UiState<List<SavedPostRef>>> =
        repository.observeSavedPosts(currentUserId)
            .toUiStateFlow(errorLabel = "Failed to load saved posts")

    val followingState: StateFlow<UiState<List<FollowRef>>> =
        repository.observeFollowing(currentUserId)
            .toUiStateFlow(errorLabel = "Failed to load following")

    val notificationsState: StateFlow<UiState<List<ActivityNotification>>> =
        repository.observeNotifications(currentUserId)
            .toUiStateFlow(errorLabel = "Failed to load notifications")

    private val activePostIdForComments = MutableStateFlow<String?>(null)
    val commentsState: StateFlow<UiState<List<PostComment>>> =
        activePostIdForComments.flatMapLatest { postId ->
            if (postId.isNullOrBlank()) flowOf(emptyList())
            else repository.observePostComments(postId, currentUserId)
        }.toUiStateFlow(initial = UiState.Success(emptyList()), errorLabel = "Failed to load comments")

    private val activeChatId = MutableStateFlow<String?>(null)
    val activeMessagesState: StateFlow<UiState<List<ChatMessage>>> =
        activeChatId.flatMapLatest { chatId ->
            if (chatId.isNullOrBlank()) flowOf(emptyList())
            else repository.observeChatMessages(chatId, currentUserId)
        }.toUiStateFlow(initial = UiState.Success(emptyList()), errorLabel = "Failed to load messages")

    val ventPostsState: StateFlow<UiState<List<VentPost>>> =
        repository.observeVentPosts(currentUserId)
            .toUiStateFlow(errorLabel = "Failed to load Vent Lounge")

    val communityChannelsState: StateFlow<UiState<List<CommunityChannel>>> =
        repository.observeCommunityChannels(currentUserId)
            .toUiStateFlow(errorLabel = "Failed to load Discord channels")

    private val _activeChannelId = MutableStateFlow<String?>(null)
    val activeChannelId: StateFlow<String?> = _activeChannelId.asStateFlow()

    val activeChannelMessagesState: StateFlow<UiState<List<ChannelMessage>>> =
        _activeChannelId.flatMapLatest { channelId ->
            if (channelId.isNullOrBlank()) flowOf(emptyList())
            else repository.observeChannelMessages(channelId, currentUserId)
        }.toUiStateFlow(initial = UiState.Success(emptyList()), errorLabel = "Failed to load channel messages")

    private val _activeVoiceChannelId = MutableStateFlow<String?>(null)
    val activeVoiceChannelId: StateFlow<String?> = _activeVoiceChannelId.asStateFlow()

    val gameRoomsState: StateFlow<UiState<List<GameRoom>>> =
        repository.observeGameRooms(currentUserId)
            .toUiStateFlow(errorLabel = "Failed to load Aura Arena")

    private val _auraResultEvent = MutableStateFlow<AuraResultEvent?>(null)
    val auraResultEvent: StateFlow<AuraResultEvent?> = _auraResultEvent.asStateFlow()

    private val _sessionSeconds = MutableStateFlow(0L)
    val sessionSeconds: StateFlow<Long> = _sessionSeconds.asStateFlow()

    private val _burstSign = MutableStateFlow<VibeSignDef?>(null)
    val burstSign: StateFlow<VibeSignDef?> = _burstSign.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastMessage = _toastMessage.asSharedFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            themePrefs.setDarkMode(enabled)
            val currentSettings = (mySettingsState.value as? UiState.Success)?.data
            if (currentSettings != null) {
                repository.updatePrivacySettings(
                    privateAccount = currentSettings.privateAccount,
                    darkTheme = enabled,
                    showActivityStatus = currentSettings.showActivityStatus,
                    disappearingDefault = currentSettings.disappearingDefault,
                    notificationsEnabled = currentSettings.notificationsEnabled
                )
            }
        }
    }

    fun selectPostForComments(postId: String?) {
        activePostIdForComments.value = postId
    }

    fun selectActiveChat(chatId: String?) {
        activeChatId.value = chatId
    }

    fun triggerBurst(sign: VibeSignDef) {
        viewModelScope.launch {
            _burstSign.value = sign
            delay(1150)
            if (_burstSign.value?.id == sign.id) {
                _burstSign.value = null
            }
        }
    }

    fun allAvailableSigns(): List<VibeSignDef> {
        val custom = (customSignsState.value as? UiState.Success)?.data.orEmpty()
        return VibeSignCatalog.builtInSigns + custom
    }

    private fun currentProfileOrNull(): UserProfile? =
        (myProfileState.value as? UiState.Success)?.data

    fun completeOnboarding(
        username: String,
        handle: String,
        bio: String,
        mood: String,
        moodEmoji: String,
        themeId: String,
        favoriteSigns: List<String>,
        darkModeEnabled: Boolean
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.completeOnboardingAndSeedStarterData(
                username = username,
                handle = handle,
                bio = bio,
                mood = mood,
                moodEmoji = moodEmoji,
                themeId = themeId,
                favoriteSigns = favoriteSigns,
                darkModeEnabled = darkModeEnabled
            )
            _isBusy.value = false
            result.onFailure {
                _toastMessage.tryEmit(it.localizedMessage ?: "Couldn't finish setup")
            }
        }
    }

    fun updateProfile(
        username: String,
        handle: String,
        bio: String,
        mood: String,
        moodEmoji: String,
        themeId: String,
        favoriteSigns: List<String>
    ) {
        viewModelScope.launch {
            val res = repository.updateProfile(username, handle, bio, mood, moodEmoji, themeId, favoriteSigns)
            res.onSuccess { _toastMessage.tryEmit("Profile vibe updated ✨") }
                .onFailure { _toastMessage.tryEmit(it.localizedMessage ?: "Profile update failed") }
        }
    }

    fun updatePrivacySettings(
        privateAccount: Boolean,
        darkTheme: Boolean,
        showActivityStatus: Boolean,
        disappearingDefault: Boolean,
        notificationsEnabled: Boolean
    ) {
        viewModelScope.launch {
            themePrefs.setDarkMode(darkTheme)
            val res = repository.updatePrivacySettings(
                privateAccount = privateAccount,
                darkTheme = darkTheme,
                showActivityStatus = showActivityStatus,
                disappearingDefault = disappearingDefault,
                notificationsEnabled = notificationsEnabled
            )
            res.onSuccess { _toastMessage.tryEmit("Privacy settings saved") }
                .onFailure { _toastMessage.tryEmit(it.localizedMessage ?: "Settings update failed") }
        }
    }

    fun reactToPost(post: SocialPost, sign: VibeSignDef) {
        triggerBurst(sign)
        viewModelScope.launch {
            val res = repository.reactToPost(post, sign)
            res.onSuccess {
                awardAura(AuraCatalog.AURA_REACTION_REWARD, "+5 Aura", "Threw ${sign.name}")
            }.onFailure { _toastMessage.tryEmit(it.localizedMessage ?: "Couldn't send reaction") }
        }
    }

    fun addComment(post: SocialPost, text: String, sign: VibeSignDef?) {
        viewModelScope.launch {
            val res = repository.addComment(post, currentProfileOrNull(), text, sign)
            res.onSuccess {
                if (sign != null) triggerBurst(sign)
            }.onFailure {
                _toastMessage.tryEmit(it.localizedMessage ?: "Couldn't post comment")
            }
        }
    }

    fun toggleSavePost(post: SocialPost, currentlySaved: Boolean) {
        viewModelScope.launch {
            val res = repository.toggleSavePost(post, currentlySaved)
            res.onSuccess {
                _toastMessage.tryEmit(if (currentlySaved) "Removed from Saved" else "Saved to your Vault 🔖")
            }.onFailure {
                _toastMessage.tryEmit(it.localizedMessage ?: "Failed to update saved posts")
            }
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            val res = repository.deletePost(postId)
            res.onSuccess { _toastMessage.tryEmit("Post deleted") }
                .onFailure { _toastMessage.tryEmit(it.localizedMessage ?: "Delete failed") }
        }
    }

    fun createPost(
        caption: String,
        mediaType: String,
        imageKey: String?,
        mediaUri: String?,
        filterName: String,
        soundTitle: String?,
        tags: List<String>,
        visibility: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createPost(
                authorProfile = currentProfileOrNull(),
                caption = caption,
                mediaType = mediaType,
                imageKey = imageKey,
                mediaUri = mediaUri,
                filterName = filterName,
                soundTitle = soundTitle,
                tags = tags,
                visibility = visibility
            )
            _isBusy.value = false
            res.onSuccess {
                val gain = if (mediaType == "REEL") AuraCatalog.AURA_REEL_REWARD else AuraCatalog.AURA_PHOTO_REWARD
                awardAura(gain, "AURA POSITIVE ✨", if (mediaType == "REEL") "Posted a Reel (+$gain Aura)" else "Posted a Photo (+$gain Aura)", showBanner = true)
                onSuccess()
            }.onFailure {
                _toastMessage.tryEmit(it.localizedMessage ?: "Post failed")
            }
        }
    }

    fun createStory(
        caption: String,
        imageKey: String?,
        mediaUri: String?,
        filterName: String,
        closeFriendsOnly: Boolean,
        signPromptGlyph: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createStory(
                authorProfile = currentProfileOrNull(),
                caption = caption,
                imageKey = imageKey,
                mediaUri = mediaUri,
                filterName = filterName,
                closeFriendsOnly = closeFriendsOnly,
                signPromptGlyph = signPromptGlyph
            )
            _isBusy.value = false
            res.onSuccess {
                awardAura(AuraCatalog.AURA_STORY_REWARD, "AURA POSITIVE ✨", "Shared a 24h Story (+${AuraCatalog.AURA_STORY_REWARD} Aura)")
                _toastMessage.tryEmit(if (closeFriendsOnly) "Shared to Close Friends 🔒 (+25 Aura)" else "Story live for 24h ✨ (+25 Aura)")
                onSuccess()
            }.onFailure {
                _toastMessage.tryEmit(it.localizedMessage ?: "Story publish failed")
            }
        }
    }

    fun viewStory(story: StoryItem) {
        viewModelScope.launch {
            repository.incrementStoryView(story)
        }
    }

    fun createCustomSign(
        name: String,
        slangMeaning: String,
        category: SignCategory,
        gestureGlyph: String,
        auraSymbol: String,
        motionStyle: SignMotionStyle,
        accentHex: String,
        visibility: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createCustomSign(
                creatorProfile = currentProfileOrNull(),
                name = name,
                slangMeaning = slangMeaning,
                category = category,
                gestureGlyph = gestureGlyph,
                auraSymbol = auraSymbol,
                motionStyle = motionStyle,
                accentHex = accentHex,
                visibility = visibility
            )
            _isBusy.value = false
            res.onSuccess {
                _toastMessage.tryEmit("Custom AuraSign '$name' published! ✨")
                onSuccess()
            }.onFailure {
                _toastMessage.tryEmit(it.localizedMessage ?: "Couldn't create sign")
            }
        }
    }

    fun toggleFollowCreator(target: UserProfile, currentlyFollowing: Boolean) {
        viewModelScope.launch {
            val res = repository.toggleFollowCreator(target, currentlyFollowing)
            res.onSuccess {
                _toastMessage.tryEmit(if (currentlyFollowing) "Unfollowed ${target.handle}" else "Locked in with ${target.handle} 🤙")
            }.onFailure {
                _toastMessage.tryEmit(it.localizedMessage ?: "Follow action failed")
            }
        }
    }

    fun createChat(
        title: String,
        chatType: String,
        otherUids: List<String>,
        themeId: String,
        disappearingHours: Long,
        onCreated: (String) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.createChatThread(title, chatType, otherUids, themeId, disappearingHours)
            res.onSuccess { chatId -> onCreated(chatId) }
                .onFailure { _toastMessage.tryEmit(it.localizedMessage ?: "Couldn't create chat") }
        }
    }

    fun sendChatMessage(
        chat: ChatThread,
        messageType: String,
        text: String,
        sign: VibeSignDef?,
        voiceDurationSec: Long = 0L,
        ephemeral: Boolean = chat.disappearingHours > 0L
    ) {
        viewModelScope.launch {
            if (sign != null) triggerBurst(sign)
            val res = repository.sendChatMessage(
                chat = chat,
                senderProfile = currentProfileOrNull(),
                messageType = messageType,
                text = text,
                sign = sign,
                voiceDurationSec = voiceDurationSec,
                ephemeral = ephemeral
            )
            res.onFailure { _toastMessage.tryEmit(it.localizedMessage ?: "Failed to send message") }
        }
    }

    fun reactToMessage(chatId: String, messageId: String, sign: VibeSignDef) {
        triggerBurst(sign)
        viewModelScope.launch {
            repository.reactToChatMessage(chatId, messageId, sign.gestureGlyph)
        }
    }

    fun updateChatConfig(chatId: String, themeId: String, disappearingHours: Long) {
        viewModelScope.launch {
            val res = repository.updateChatConfig(chatId, themeId, disappearingHours)
            res.onSuccess {
                _toastMessage.tryEmit(if (disappearingHours > 0) "Disappearing mode: ${disappearingHours}h ⏳" else "Chat theme updated")
            }
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notificationId)
        }
    }

    // --- VENT LOUNGE, DISCORD CHANNELS & QUICK SNAP ---

    private var hasAttemptedCommunitySeed = false

    fun ensureCommunitySeeded() {
        if (hasAttemptedCommunitySeed) return
        hasAttemptedCommunitySeed = true
        viewModelScope.launch {
            repository.seedVentDefaultsIfEmpty()
            repository.seedDiscordChannelsIfEmpty(currentProfileOrNull())
            repository.seedGameRoomsIfEmpty(currentProfileOrNull())
        }
    }

    fun createVentPost(
        anonymousMode: Boolean,
        customAlias: String,
        slangPrompt: String,
        moodLevel: String,
        text: String,
        sign: VibeSignDef?,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createVentPost(
                authorProfile = currentProfileOrNull(),
                anonymousMode = anonymousMode,
                customAlias = customAlias,
                slangPrompt = slangPrompt,
                moodLevel = moodLevel,
                text = text,
                sign = sign
            )
            _isBusy.value = false
            res.onSuccess {
                if (sign != null) triggerBurst(sign)
                awardAura(AuraCatalog.AURA_VENT_REWARD, "+15 Aura", "Shared in Vent Lounge")
                _toastMessage.tryEmit("Let it out — dropped in Vent Lounge 🫧 (+15 Aura)")
                onSuccess()
            }.onFailure {
                _toastMessage.tryEmit(it.localizedMessage ?: "Couldn't post vent")
            }
        }
    }

    fun reactToVentPost(vent: VentPost, isRelatable: Boolean, sign: VibeSignDef? = null) {
        if (sign != null) triggerBurst(sign)
        viewModelScope.launch {
            val res = repository.reactToVentPost(vent, isRelatable, sign)
            res.onSuccess {
                _toastMessage.tryEmit(if (isRelatable) "Relatable tap sent 😭" else "Support energy sent 🫶")
            }.onFailure {
                _toastMessage.tryEmit(it.localizedMessage ?: "Couldn't react")
            }
        }
    }

    fun deleteVentPost(ventId: String) {
        viewModelScope.launch {
            val res = repository.deleteVentPost(ventId)
            res.onSuccess { _toastMessage.tryEmit("Vent cleared") }
                .onFailure { _toastMessage.tryEmit(it.localizedMessage ?: "Delete failed") }
        }
    }

    fun selectChannel(channelId: String?) {
        _activeChannelId.value = channelId
    }

    fun createChannel(
        serverName: String,
        channelName: String,
        topic: String,
        channelKind: String,
        onCreated: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createCommunityChannel(serverName, channelName, topic, channelKind)
            _isBusy.value = false
            res.onSuccess { id ->
                _activeChannelId.value = id
                _toastMessage.tryEmit("Channel #$channelName created 👾")
                onCreated(id)
            }.onFailure {
                _toastMessage.tryEmit(it.localizedMessage ?: "Couldn't create channel")
            }
        }
    }

    fun toggleVoiceChannel(channel: CommunityChannel) {
        viewModelScope.launch {
            val currentlyInThis = _activeVoiceChannelId.value == channel.id
            val res = repository.toggleVoiceChannelPresence(channel, joining = !currentlyInThis)
            res.onSuccess {
                _activeVoiceChannelId.value = if (currentlyInThis) null else channel.id
                _toastMessage.tryEmit(
                    if (currentlyInThis) "Left #${channel.channelName} voice room"
                    else "Joined #${channel.channelName} voice stage 🎧"
                )
            }.onFailure {
                _toastMessage.tryEmit(it.localizedMessage ?: "Voice update failed")
            }
        }
    }

    fun sendChannelMessage(
        channel: CommunityChannel,
        text: String,
        sign: VibeSignDef?
    ) {
        viewModelScope.launch {
            if (sign != null) triggerBurst(sign)
            val roleTag = currentProfileOrNull()?.creatorStatus?.ifBlank { "Squad Member" } ?: "Squad Member"
            val res = repository.sendChannelMessage(
                channel = channel,
                senderProfile = currentProfileOrNull(),
                roleTag = roleTag,
                text = text,
                sign = sign
            )
            res.onSuccess {
                awardAura(AuraCatalog.AURA_CHANNEL_MSG_REWARD, "+10 Aura", "Active in Squad Server")
            }.onFailure { _toastMessage.tryEmit(it.localizedMessage ?: "Couldn't send channel message") }
        }
    }

    fun reactToChannelMessage(channelId: String, messageId: String, sign: VibeSignDef) {
        triggerBurst(sign)
        viewModelScope.launch {
            repository.reactToChannelMessage(channelId, messageId, sign)
        }
    }

    fun sendQuickSnapToChat(
        chat: ChatThread,
        caption: String,
        filterName: String,
        sign: VibeSignDef?,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.sendQuickSnapToChat(
                chat = chat,
                senderProfile = currentProfileOrNull(),
                caption = caption,
                filterName = filterName,
                sign = sign
            )
            _isBusy.value = false
            res.onSuccess {
                if (sign != null) triggerBurst(sign)
                awardAura(AuraCatalog.AURA_STORY_REWARD, "+25 Aura", "Dropped a Quick Snap")
                _toastMessage.tryEmit("Quick Snap dropped to ${chat.title} ⚡🔥 (+25 Aura)")
                onSuccess()
            }.onFailure {
                _toastMessage.tryEmit(it.localizedMessage ?: "Quick Snap failed")
            }
        }
    }

    // --- AURA POINTS ENGINE & GAME ARENA ---

    fun dismissAuraResult() {
        _auraResultEvent.value = null
    }

    fun onForegroundSecondTick() {
        val next = _sessionSeconds.value + 1L
        _sessionSeconds.value = next
        if (next % 60L == 0L) {
            viewModelScope.launch {
                val res = repository.adjustMyAuraPoints(
                    delta = AuraCatalog.AURA_PER_MINUTE_REWARD,
                    addMinutes = 1L
                )
                res.onSuccess {
                    _toastMessage.tryEmit("+${AuraCatalog.AURA_PER_MINUTE_REWARD} Aura for hanging out on Aura ✨")
                }
            }
        }
    }

    private fun awardAura(
        delta: Long,
        title: String,
        subtitle: String,
        wonGame: Boolean = false,
        lostGame: Boolean = false,
        showBanner: Boolean = false
    ) {
        viewModelScope.launch {
            val res = repository.adjustMyAuraPoints(delta = delta, wonGame = wonGame, lostGame = lostGame)
            res.onSuccess {
                if (showBanner) {
                    _auraResultEvent.value = AuraResultEvent(
                        delta = delta,
                        title = title,
                        subtitle = subtitle,
                        isGameOutcome = wonGame || lostGame
                    )
                }
            }
        }
    }

    fun completeSoloLevel(
        levelTitle: String,
        score: Long,
        winThreshold: Long,
        rewardAura: Long,
        penaltyAura: Long = 25L
    ) {
        val didWin = score >= winThreshold
        val delta = if (didWin) rewardAura else -penaltyAura
        val title = if (didWin) "AURA POSITIVE" else "NEGATIVE AURA"
        val subtitle = if (didWin) {
            "Cleared $levelTitle with $score pts!"
        } else {
            "Scored $score pts (needed $winThreshold) on $levelTitle"
        }
        awardAura(
            delta = delta,
            title = title,
            subtitle = subtitle,
            wonGame = didWin,
            lostGame = !didWin,
            showBanner = true
        )
    }

    fun createChallengeRoom(
        title: String,
        gameType: String,
        levelNumber: Long,
        stakeAura: Long,
        hostScore: Long,
        onCreated: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createGameRoom(
                hostProfile = currentProfileOrNull(),
                title = title,
                gameType = gameType,
                levelNumber = levelNumber,
                stakeAura = stakeAura,
                hostScore = hostScore
            )
            _isBusy.value = false
            res.onSuccess {
                awardAura(20L, "CHALLENGE HOSTED", "Hosted $title")
                _auraResultEvent.value = AuraResultEvent(
                    delta = 20L,
                    title = "CHALLENGE LIVE",
                    subtitle = "Your score ($hostScore) is locked in! Waiting for rivals.",
                    isGameOutcome = false
                )
                onCreated()
            }.onFailure {
                _toastMessage.tryEmit(it.localizedMessage ?: "Couldn't create challenge")
            }
        }
    }

    fun submitChallengeResult(
        room: GameRoom,
        myScore: Long
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitChallengeScore(
                room = room,
                challengerProfile = currentProfileOrNull(),
                myScore = myScore
            )
            _isBusy.value = false
            res.onSuccess { outcome ->
                val bannerTitle = when {
                    outcome.isTie -> "AURA TIED"
                    outcome.didWin -> "AURA POSITIVE"
                    else -> "NEGATIVE AURA"
                }
                val bannerSubtitle = when {
                    outcome.isTie -> "Tied ${outcome.opponentName} (${outcome.myScore} vs ${outcome.opponentScore})"
                    outcome.didWin -> "Beat ${outcome.opponentName}! (${outcome.myScore} vs ${outcome.opponentScore})"
                    else -> "Lost to ${outcome.opponentName} (${outcome.myScore} vs ${outcome.opponentScore})"
                }
                _auraResultEvent.value = AuraResultEvent(
                    delta = outcome.auraDelta,
                    title = bannerTitle,
                    subtitle = bannerSubtitle,
                    isGameOutcome = true
                )
            }.onFailure {
                _toastMessage.tryEmit(it.localizedMessage ?: "Couldn't submit score")
            }
        }
    }

    fun deleteGameRoom(roomId: String) {
        viewModelScope.launch {
            repository.deleteGameRoom(roomId)
        }
    }
}
