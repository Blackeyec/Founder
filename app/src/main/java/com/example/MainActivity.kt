package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.SocialPost
import com.example.data.model.UiState
import com.example.data.model.VibeSignCatalog
import com.example.data.preferences.ThemePreferencesRepository
import com.example.data.remote.VibeSignRepository
import com.example.ui.auth.VibeOnboardingSetupScreen
import com.example.ui.auth.WelcomeOnboardingScreen
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.components.AuraResultOverlay
import com.example.ui.components.CommentsSheet
import com.example.ui.components.CreateSignDialog
import com.example.ui.components.SignBurstOverlay
import com.example.ui.components.SignReactionKeyboardSheet
import com.example.ui.screens.AuraArenaScreen
import com.example.ui.screens.ChatRoomScreen
import com.example.ui.screens.CreateMode
import com.example.ui.screens.CreateStudioScreen
import com.example.ui.screens.DiscordLoungeScreen
import com.example.ui.screens.DiscoverMode
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.FitCheckScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuickSnapScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VentLoungeScreen
import com.example.ui.theme.VibeSignTheme
import com.example.ui.viewmodel.SocialViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

object Routes {
    const val HOME = "home"
    const val DISCOVER = "discover"
    const val DISCOVER_WITH_MODE = "discover?mode={mode}"
    const val CREATE = "create"
    const val CREATE_WITH_MODE = "create?mode={mode}"
    const val MESSAGES = "messages"
    const val PROFILE = "profile"
    const val NOTIFICATIONS = "notifications"
    const val SETTINGS = "settings"
    const val CHAT_ROOM = "chat/{chatId}"
    const val VENT_LOUNGE = "vent_lounge"
    const val DISCORD_LOUNGE = "discord_lounge"
    const val QUICK_SNAP = "quick_snap"
    const val AURA_ARENA = "aura_arena"
    const val FIT_CHECK = "fit_check"
}

private data class TopTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val bottomTabs = listOf(
    TopTab(Routes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    TopTab(Routes.DISCOVER, "Discover", Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_discover"),
    TopTab(Routes.CREATE, "Create", Icons.Rounded.AddCircle, Icons.Outlined.AddCircleOutline, "nav_create"),
    TopTab(Routes.MESSAGES, "Messages", Icons.Rounded.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_messages"),
    TopTab(Routes.PROFILE, "Profile", Icons.Rounded.Person, Icons.Outlined.PersonOutline, "nav_profile")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val themePrefs = remember(context) { ThemePreferencesRepository(context.applicationContext) }
            val darkModeEnabled by themePrefs.darkModeFlow.collectAsStateWithLifecycle(initialValue = true)

            VibeSignTheme(darkTheme = darkModeEnabled) {
                AppRoot(
                    themePrefs = themePrefs,
                    darkModeEnabled = darkModeEnabled
                )
            }
        }
    }
}

@Composable
private fun AppRoot(
    themePrefs: ThemePreferencesRepository,
    darkModeEnabled: Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            onUnauthenticated = {},
            scope = scope
        )
    }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        WelcomeOnboardingScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        val uid = user.uid
        key(uid) {
            val socialViewModel: SocialViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        SocialViewModel(
                            repository = VibeSignRepository(db),
                            themePrefs = themePrefs,
                            currentUserId = uid
                        )
                    }
                }
            )
            AuthenticatedFlow(
                firebaseUser = user,
                viewModel = socialViewModel,
                darkModeEnabled = darkModeEnabled
            )
        }
    }
}

@Composable
private fun AuthenticatedFlow(
    firebaseUser: FirebaseUser,
    viewModel: SocialViewModel,
    darkModeEnabled: Boolean
) {
    val myProfileState by viewModel.myProfileState.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    when (val state = myProfileState) {
        is UiState.Loading -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                CircularProgressIndicator()
            }
        }
        is UiState.Success -> {
            val profile = state.data
            if (profile == null) {
                VibeOnboardingSetupScreen(
                    firebaseUser = firebaseUser,
                    isBusy = isBusy,
                    darkModeEnabled = darkModeEnabled,
                    onCompleteSetup = { name, handle, bio, mood, emoji, themeId, favs, dark ->
                        viewModel.completeOnboarding(name, handle, bio, mood, emoji, themeId, favs, dark)
                    }
                )
            } else {
                VibeSignMainShell(
                    viewModel = viewModel,
                    darkModeEnabled = darkModeEnabled
                )
            }
        }
        is UiState.Error -> {
            VibeSignMainShell(
                viewModel = viewModel,
                darkModeEnabled = darkModeEnabled
            )
        }
    }
}

@Composable
private fun VibeSignMainShell(
    viewModel: SocialViewModel,
    darkModeEnabled: Boolean
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }

    val profileState by viewModel.myProfileState.collectAsStateWithLifecycle()
    val settingsState by viewModel.mySettingsState.collectAsStateWithLifecycle()
    val postsState by viewModel.feedPostsState.collectAsStateWithLifecycle()
    val storiesState by viewModel.storiesState.collectAsStateWithLifecycle()
    val customSignsState by viewModel.customSignsState.collectAsStateWithLifecycle()
    val chatsState by viewModel.chatsState.collectAsStateWithLifecycle()
    val creatorsState by viewModel.discoverCreatorsState.collectAsStateWithLifecycle()
    val savedPostsState by viewModel.savedPostsState.collectAsStateWithLifecycle()
    val followingState by viewModel.followingState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val commentsState by viewModel.commentsState.collectAsStateWithLifecycle()
    val activeMessagesState by viewModel.activeMessagesState.collectAsStateWithLifecycle()
    val ventPostsState by viewModel.ventPostsState.collectAsStateWithLifecycle()
    val communityChannelsState by viewModel.communityChannelsState.collectAsStateWithLifecycle()
    val activeChannelId by viewModel.activeChannelId.collectAsStateWithLifecycle()
    val activeChannelMessagesState by viewModel.activeChannelMessagesState.collectAsStateWithLifecycle()
    val activeVoiceChannelId by viewModel.activeVoiceChannelId.collectAsStateWithLifecycle()
    val gameRoomsState by viewModel.gameRoomsState.collectAsStateWithLifecycle()
    val auraResultEvent by viewModel.auraResultEvent.collectAsStateWithLifecycle()
    val sessionSeconds by viewModel.sessionSeconds.collectAsStateWithLifecycle()
    val burstSign by viewModel.burstSign.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                delay(1000L)
                viewModel.onForegroundSecondTick()
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.ensureCommunitySeeded()
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val profile = (profileState as? UiState.Success)?.data
    val settings = (settingsState as? UiState.Success)?.data
    val customSigns = (customSignsState as? UiState.Success)?.data.orEmpty()
    val allSigns = remember(customSigns) { VibeSignCatalog.builtInSigns + customSigns }
    val savedPosts = (savedPostsState as? UiState.Success)?.data.orEmpty()
    val following = (followingState as? UiState.Success)?.data.orEmpty()
    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
    val unreadNotifications = remember(notifications) { notifications.count { !it.readFlag } }
    val posts = (postsState as? UiState.Success)?.data.orEmpty()
    val stories = (storiesState as? UiState.Success)?.data.orEmpty()
    val chats = (chatsState as? UiState.Success)?.data.orEmpty()

    var reactionKeyboardPost by remember { mutableStateOf<SocialPost?>(null) }
    var commentsPost by remember { mutableStateOf<SocialPost?>(null) }
    var showCreateSignDialog by remember { mutableStateOf(false) }

    val showChromeNav = currentRoute in setOf(
        Routes.HOME,
        Routes.DISCOVER,
        Routes.DISCOVER_WITH_MODE,
        Routes.CREATE,
        Routes.CREATE_WITH_MODE,
        Routes.MESSAGES,
        Routes.PROFILE
    )

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showChromeNav && !useNavRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        bottomTabs.forEach { tab ->
                            val selected = currentRoute?.startsWith(tab.route) == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChromeNav && useNavRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        bottomTabs.forEach { tab ->
                            val selected = currentRoute?.startsWith(tab.route) == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME
                    ) {
                        composable(Routes.HOME) {
                            FeedScreen(
                                myProfile = profile,
                                postsState = postsState,
                                storiesState = storiesState,
                                savedPosts = savedPosts,
                                unreadNotificationsCount = unreadNotifications,
                                allSigns = allSigns,
                                sessionSeconds = sessionSeconds,
                                onOpenAuraArena = { navController.navigate(Routes.AURA_ARENA) },
                                onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                                onOpenDictionary = { navController.navigate("discover?mode=DICTIONARY") },
                                onOpenCreateStory = { navController.navigate("create?mode=STORY") },
                                onOpenReels = { navController.navigate("discover?mode=REELS") },
                                onOpenVentLounge = { navController.navigate(Routes.VENT_LOUNGE) },
                                onOpenDiscordLounge = { navController.navigate(Routes.DISCORD_LOUNGE) },
                                onOpenQuickSnap = { navController.navigate(Routes.QUICK_SNAP) },
                                onOpenFitCheck = { navController.navigate(Routes.FIT_CHECK) },
                                onOpenReactionKeyboard = { post -> reactionKeyboardPost = post },
                                onQuickReact = { post, sign -> viewModel.reactToPost(post, sign) },
                                onOpenComments = { post ->
                                    viewModel.selectPostForComments(post.id)
                                    commentsPost = post
                                },
                                onToggleSave = { post, saved -> viewModel.toggleSavePost(post, saved) },
                                onViewStory = { story -> viewModel.viewStory(story) }
                            )
                        }

                        composable(
                            route = Routes.DISCOVER_WITH_MODE,
                            arguments = listOf(
                                navArgument("mode") {
                                    type = NavType.StringType
                                    defaultValue = "TRENDING"
                                }
                            )
                        ) { entry ->
                            val modeArg = entry.arguments?.getString("mode") ?: "TRENDING"
                            val initialMode = DiscoverMode.entries.firstOrNull { it.name == modeArg }
                                ?: DiscoverMode.TRENDING
                            DiscoverScreen(
                                initialMode = initialMode,
                                currentUserId = viewModel.currentUserId,
                                postsState = postsState,
                                creatorsState = creatorsState,
                                following = following,
                                savedPosts = savedPosts,
                                allSigns = allSigns,
                                onOpenReactionKeyboard = { post -> reactionKeyboardPost = post },
                                onQuickReact = { post, sign -> viewModel.reactToPost(post, sign) },
                                onOpenComments = { post ->
                                    viewModel.selectPostForComments(post.id)
                                    commentsPost = post
                                },
                                onToggleSave = { post, saved -> viewModel.toggleSavePost(post, saved) },
                                onToggleFollow = { creator, isFollowing ->
                                    viewModel.toggleFollowCreator(creator, isFollowing)
                                },
                                onPracticeSign = { sign -> viewModel.triggerBurst(sign) },
                                onOpenCreateSign = { showCreateSignDialog = true }
                            )
                        }

                        composable(
                            route = Routes.CREATE_WITH_MODE,
                            arguments = listOf(
                                navArgument("mode") {
                                    type = NavType.StringType
                                    defaultValue = "POST"
                                }
                            )
                        ) { entry ->
                            val modeArg = entry.arguments?.getString("mode") ?: "POST"
                            val initialMode = CreateMode.entries.firstOrNull { it.name == modeArg }
                                ?: CreateMode.POST
                            CreateStudioScreen(
                                initialMode = initialMode,
                                isBusy = isBusy,
                                onPublishPost = { caption, mediaType, imageKey, mediaUri, filterName, soundTitle, tags, visibility ->
                                    viewModel.createPost(
                                        caption, mediaType, imageKey, mediaUri, filterName, soundTitle, tags, visibility
                                    ) {
                                        navigateTopTab(Routes.HOME)
                                    }
                                },
                                onPublishStory = { caption, imageKey, mediaUri, filterName, closeFriends, signGlyph ->
                                    viewModel.createStory(
                                        caption, imageKey, mediaUri, filterName, closeFriends, signGlyph
                                    ) {
                                        navigateTopTab(Routes.HOME)
                                    }
                                },
                                onOpenCreateSignDialog = { showCreateSignDialog = true }
                            )
                        }

                        composable(Routes.MESSAGES) {
                            MessagesScreen(
                                chatsState = chatsState,
                                onOpenChat = { chat ->
                                    viewModel.selectActiveChat(chat.id)
                                    navController.navigate("chat/${chat.id}")
                                },
                                onCreateChat = { title, type, themeId, hours ->
                                    viewModel.createChat(title, type, emptyList(), themeId, hours) { chatId ->
                                        viewModel.selectActiveChat(chatId)
                                        navController.navigate("chat/$chatId")
                                    }
                                },
                                onOpenAuraArena = { navController.navigate(Routes.AURA_ARENA) },
                                onOpenVentLounge = { navController.navigate(Routes.VENT_LOUNGE) },
                                onOpenDiscordLounge = { navController.navigate(Routes.DISCORD_LOUNGE) },
                                onOpenQuickSnap = { navController.navigate(Routes.QUICK_SNAP) },
                                onOpenFitCheck = { navController.navigate(Routes.FIT_CHECK) }
                            )
                        }

                        composable(
                            route = Routes.CHAT_ROOM,
                            arguments = listOf(navArgument("chatId") { type = NavType.StringType })
                        ) { entry ->
                            val chatId = entry.arguments?.getString("chatId").orEmpty()
                            LaunchedEffect(chatId) {
                                viewModel.selectActiveChat(chatId)
                            }
                            val activeChat = chats.firstOrNull { it.id == chatId }
                            if (activeChat != null) {
                                ChatRoomScreen(
                                    chat = activeChat,
                                    currentUserId = viewModel.currentUserId,
                                    messagesState = activeMessagesState,
                                    allSigns = allSigns,
                                    onBack = { navController.popBackStack() },
                                    onSendMessage = { type, text, sign, duration ->
                                        viewModel.sendChatMessage(activeChat, type, text, sign, duration)
                                    },
                                    onReactToMessage = { msgId, sign ->
                                        viewModel.reactToMessage(activeChat.id, msgId, sign)
                                    },
                                    onUpdateChatConfig = { themeId, hours ->
                                        viewModel.updateChatConfig(activeChat.id, themeId, hours)
                                    },
                                    onOpenCreateSign = { showCreateSignDialog = true },
                                    onOpenDictionary = { navController.navigate("discover?mode=DICTIONARY") }
                                )
                            } else {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                    CircularProgressIndicator()
                                }
                            }
                        }

                        composable(Routes.PROFILE) {
                            val myPosts = remember(posts, viewModel.currentUserId) {
                                posts.filter { it.authorId == viewModel.currentUserId }
                            }
                            val myStories = remember(stories, viewModel.currentUserId) {
                                stories.filter { it.authorId == viewModel.currentUserId }
                            }
                            val myCustomSigns = remember(customSigns) {
                                customSigns
                            }
                            ProfileScreen(
                                profile = profile,
                                myPosts = myPosts,
                                myStories = myStories,
                                savedPosts = savedPosts,
                                myCustomSigns = myCustomSigns,
                                allSigns = allSigns,
                                sessionSeconds = sessionSeconds,
                                onOpenAuraArena = { navController.navigate(Routes.AURA_ARENA) },
                                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                                onOpenCreateSign = { showCreateSignDialog = true },
                                onDeletePost = { postId -> viewModel.deletePost(postId) },
                                onUpdateProfile = { name, handle, bio, mood, emoji, themeId, favs ->
                                    viewModel.updateProfile(name, handle, bio, mood, emoji, themeId, favs)
                                }
                            )
                        }

                        composable(Routes.NOTIFICATIONS) {
                            NotificationsScreen(
                                notificationsState = notificationsState,
                                onBack = { navController.popBackStack() },
                                onMarkRead = { id -> viewModel.markNotificationRead(id) }
                            )
                        }

                        composable(Routes.SETTINGS) {
                            SettingsScreen(
                                settings = settings,
                                darkModeEnabled = darkModeEnabled,
                                onBack = { navController.popBackStack() },
                                onToggleDarkMode = { viewModel.setDarkMode(it) },
                                onUpdateSettings = { priv, dark, act, dis, notifs ->
                                    viewModel.updatePrivacySettings(priv, dark, act, dis, notifs)
                                }
                            )
                        }

                        composable(Routes.VENT_LOUNGE) {
                            VentLoungeScreen(
                                currentUserId = viewModel.currentUserId,
                                myProfile = profile,
                                ventsState = ventPostsState,
                                allSigns = allSigns,
                                isBusy = isBusy,
                                onBack = { navController.popBackStack() },
                                onCreateVent = { anon, alias, prompt, mood, text, sign ->
                                    viewModel.createVentPost(anon, alias, prompt, mood, text, sign)
                                },
                                onReactVent = { vent, isRelatable, sign ->
                                    viewModel.reactToVentPost(vent, isRelatable, sign)
                                },
                                onDeleteVent = { ventId -> viewModel.deleteVentPost(ventId) },
                                onOpenCreateSign = { showCreateSignDialog = true },
                                onOpenDictionary = { navController.navigate("discover?mode=DICTIONARY") }
                            )
                        }

                        composable(Routes.DISCORD_LOUNGE) {
                            DiscordLoungeScreen(
                                channelsState = communityChannelsState,
                                activeChannelId = activeChannelId,
                                activeVoiceChannelId = activeVoiceChannelId,
                                messagesState = activeChannelMessagesState,
                                allSigns = allSigns,
                                onBack = { navController.popBackStack() },
                                onSelectChannel = { chId -> viewModel.selectChannel(chId) },
                                onCreateChannel = { server, name, topic, kind ->
                                    viewModel.createChannel(server, name, topic, kind)
                                },
                                onToggleVoiceChannel = { ch -> viewModel.toggleVoiceChannel(ch) },
                                onSendChannelMessage = { ch, text, sign ->
                                    viewModel.sendChannelMessage(ch, text, sign)
                                },
                                onReactToChannelMessage = { chId, msgId, sign ->
                                    viewModel.reactToChannelMessage(chId, msgId, sign)
                                },
                                onOpenCreateSign = { showCreateSignDialog = true },
                                onOpenDictionary = { navController.navigate("discover?mode=DICTIONARY") }
                            )
                        }

                        composable(Routes.QUICK_SNAP) {
                            QuickSnapScreen(
                                chatsState = chatsState,
                                allSigns = allSigns,
                                isBusy = isBusy,
                                onBack = { navController.popBackStack() },
                                onSendSnapToChat = { chat, caption, filter, sign ->
                                    viewModel.sendQuickSnapToChat(chat, caption, filter, sign) {
                                        viewModel.selectActiveChat(chat.id)
                                        navController.navigate("chat/${chat.id}") {
                                            popUpTo(Routes.QUICK_SNAP) { inclusive = true }
                                        }
                                    }
                                },
                                onPostQuickStory = { caption, imageKey, mediaUri, filter, closeFriends, signGlyph ->
                                    viewModel.createStory(caption, imageKey, mediaUri, filter, closeFriends, signGlyph) {
                                        navController.popBackStack()
                                    }
                                },
                                onOpenCreateSign = { showCreateSignDialog = true },
                                onOpenDictionary = { navController.navigate("discover?mode=DICTIONARY") }
                            )
                        }

                        composable(Routes.AURA_ARENA) {
                            AuraArenaScreen(
                                currentUserId = viewModel.currentUserId,
                                myProfile = profile,
                                gameRoomsState = gameRoomsState,
                                creatorsState = creatorsState,
                                allSigns = allSigns,
                                onBack = { navController.popBackStack() },
                                onCompleteSoloLevel = { title, score, threshold, reward, penalty ->
                                    viewModel.completeSoloLevel(title, score, threshold, reward, penalty)
                                },
                                onCreateChallengeRoom = { title, gameType, levelNum, stake, hostScore ->
                                    viewModel.createChallengeRoom(title, gameType, levelNum, stake, hostScore)
                                },
                                onSubmitChallengeResult = { room, myScore ->
                                    viewModel.submitChallengeResult(room, myScore)
                                },
                                onDeleteGameRoom = { roomId -> viewModel.deleteGameRoom(roomId) }
                            )
                        }

                        composable(Routes.FIT_CHECK) {
                            FitCheckScreen(
                                postsState = postsState,
                                savedPosts = savedPosts,
                                allSigns = allSigns,
                                isBusy = isBusy,
                                onBack = { navController.popBackStack() },
                                onPublishFitCheck = { caption, imageKey, mediaUri, filterName, tags, soundTitle, onPublished ->
                                    viewModel.createPost(
                                        caption = caption,
                                        mediaType = "PHOTO",
                                        imageKey = imageKey,
                                        mediaUri = mediaUri,
                                        filterName = filterName,
                                        soundTitle = soundTitle,
                                        tags = tags,
                                        visibility = "PUBLIC",
                                        onSuccess = onPublished
                                    )
                                },
                                onOpenReactionKeyboard = { post -> reactionKeyboardPost = post },
                                onQuickReact = { post, sign -> viewModel.reactToPost(post, sign) },
                                onOpenComments = { post ->
                                    viewModel.selectPostForComments(post.id)
                                    commentsPost = post
                                },
                                onToggleSave = { post, saved -> viewModel.toggleSavePost(post, saved) },
                                onOpenCreateSign = { showCreateSignDialog = true },
                                onOpenDictionary = { navController.navigate("discover?mode=DICTIONARY") }
                            )
                        }
                    }

                    // Global Animated Sign Burst Overlay
                    SignBurstOverlay(sign = burstSign)

                    // Global Aura Positive / Negative Overlay
                    AuraResultOverlay(
                        event = auraResultEvent,
                        onDismiss = { viewModel.dismissAuraResult() }
                    )
                }
            }
        }
    }

    // Shared Gen Z Reaction Keyboard Modal
    reactionKeyboardPost?.let { post ->
        SignReactionKeyboardSheet(
            title = "React to ${post.authorName}",
            allSigns = allSigns,
            onDismiss = { reactionKeyboardPost = null },
            onSelectSign = { sign -> viewModel.reactToPost(post, sign) },
            onOpenCreateSign = { showCreateSignDialog = true },
            onOpenDictionary = { navController.navigate("discover?mode=DICTIONARY") }
        )
    }

    // Shared Comments Modal
    commentsPost?.let { post ->
        CommentsSheet(
            post = post,
            commentsState = commentsState,
            allSigns = allSigns,
            onDismiss = {
                commentsPost = null
                viewModel.selectPostForComments(null)
            },
            onAddComment = { text, sign ->
                viewModel.addComment(post, text, sign)
            },
            onOpenCreateSign = { showCreateSignDialog = true },
            onOpenDictionary = { navController.navigate("discover?mode=DICTIONARY") }
        )
    }

    // Custom VibeSign Creator Modal
    if (showCreateSignDialog) {
        CreateSignDialog(
            isBusy = isBusy,
            onDismiss = { showCreateSignDialog = false },
            onCreateSign = { name, meaning, category, glyph, aura, motion, hex, vis ->
                viewModel.createCustomSign(name, meaning, category, glyph, aura, motion, hex, vis) {
                    showCreateSignDialog = false
                }
            }
        )
    }
}
