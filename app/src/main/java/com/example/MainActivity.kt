package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.QaribuViewModel
import com.example.ui.StartupStage
import com.example.ui.components.FloatingNavigationBar
import com.example.ui.components.MainTab
import com.example.ui.components.QaribuLogoMark
import com.example.ui.screens.AnimatedSplashScreen
import com.example.ui.screens.ChatsScreen
import com.example.ui.screens.CommunitiesScreen
import com.example.ui.screens.ConversationScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.InitialLoadingScreen
import com.example.ui.screens.OnboardingAuthScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.QaribuChatTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: QaribuViewModel = viewModel()
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()
            val startup by viewModel.startup.collectAsStateWithLifecycle()
            val conversations by viewModel.conversations.collectAsStateWithLifecycle()
            val communities by viewModel.communities.collectAsStateWithLifecycle()
            val discoveryItems by viewModel.discoveryItems.collectAsStateWithLifecycle()

            QaribuChatTheme(
                themeMode = prefs.themeMode,
                accentPalette = prefs.accentPalette
            ) {
                QaribuAppRoot(
                    startupStage = startup.stage,
                    loadingProgress = startup.progress,
                    loadingStatus = startup.statusText,
                    replayToken = startup.replayToken,
                    onSplashFinished = viewModel::finishSplash,
                    prefs = prefs,
                    conversations = conversations,
                    communities = communities,
                    discoveryItems = discoveryItems,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
private fun QaribuAppRoot(
    startupStage: StartupStage,
    loadingProgress: Float,
    loadingStatus: String,
    replayToken: Int,
    onSplashFinished: () -> Unit,
    prefs: com.example.data.preferences.UserPreferences,
    conversations: List<com.example.data.local.ConversationEntity>,
    communities: List<com.example.data.local.CommunityEntity>,
    discoveryItems: List<com.example.data.local.DiscoveryItemEntity>,
    viewModel: QaribuViewModel
) {
    var currentTab by remember { mutableStateOf(MainTab.CHATS) }
    var activeConversationId by remember { mutableStateOf<String?>(null) }

    AnimatedContent(
        targetState = Pair(startupStage, replayToken),
        transitionSpec = {
            (fadeIn(tween(380)) + scaleIn(initialScale = 0.97f, animationSpec = tween(380))) togetherWith
                fadeOut(tween(260))
        },
        label = "startup_stage_transition"
    ) { (stage, _) ->
        when (stage) {
            StartupStage.LOADING -> {
                InitialLoadingScreen(
                    progress = loadingProgress,
                    statusText = loadingStatus
                )
            }

            StartupStage.SPLASH -> {
                AnimatedSplashScreen(
                    onFinished = onSplashFinished
                )
            }

            StartupStage.READY -> {
                if (!prefs.onboardingCompleted) {
                    OnboardingAuthScreen(
                        onComplete = { displayName, username ->
                            viewModel.completeOnboarding(displayName, username)
                        }
                    )
                } else if (activeConversationId != null) {
                    val convId = activeConversationId!!
                    val activeConversation by viewModel.observeConversation(convId)
                        .collectAsStateWithLifecycle(initialValue = conversations.firstOrNull { it.id == convId })
                    val activeMessages by viewModel.observeMessages(convId)
                        .collectAsStateWithLifecycle(initialValue = emptyList())

                    LaunchedEffect(convId) {
                        viewModel.markConversationRead(convId)
                    }

                    ConversationScreen(
                        conversation = activeConversation,
                        messages = activeMessages,
                        onBack = { activeConversationId = null },
                        onSend = { content, replyTo, isVoice, duration ->
                            viewModel.sendMessage(convId, content, replyTo, isVoice, duration)
                        },
                        onSaveDraft = { draft -> viewModel.saveDraft(convId, draft) },
                        onReact = viewModel::reactToMessage,
                        onTogglePinMessage = viewModel::togglePinMessage,
                        onDeleteMessage = viewModel::deleteMessage,
                        onSetDisappearing = { timer -> viewModel.setDisappearingTimer(convId, timer) }
                    )
                } else {
                    BackHandler(enabled = currentTab != MainTab.CHATS) {
                        currentTab = MainTab.CHATS
                    }

                    val totalUnread = remember(conversations) {
                        conversations.filter { !it.isArchived }.sumOf { it.unreadCount }
                    }

                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        val isExpanded = maxWidth >= 840.dp
                        if (isExpanded) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .statusBarsPadding()
                            ) {
                                NavigationRail(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxHeight(),
                                    header = {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        QaribuLogoMark(size = 38.dp)
                                        Spacer(modifier = Modifier.height(12.dp))
                                    }
                                ) {
                                    MainTab.entries.forEach { tab ->
                                        NavigationRailItem(
                                            selected = currentTab == tab,
                                            onClick = { currentTab = tab },
                                            icon = {
                                                Icon(
                                                    imageVector = if (currentTab == tab) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            },
                                            label = { Text(tab.label) }
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                ) {
                                    MainTabContent(
                                        tab = currentTab,
                                        prefs = prefs,
                                        conversations = conversations,
                                        communities = communities,
                                        discoveryItems = discoveryItems,
                                        bottomPadding = 24.dp,
                                        onOpenConversation = { activeConversationId = it },
                                        viewModel = viewModel
                                    )
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .statusBarsPadding()
                            ) {
                                MainTabContent(
                                    tab = currentTab,
                                    prefs = prefs,
                                    conversations = conversations,
                                    communities = communities,
                                    discoveryItems = discoveryItems,
                                    bottomPadding = 88.dp,
                                    onOpenConversation = { activeConversationId = it },
                                    viewModel = viewModel
                                )

                                FloatingNavigationBar(
                                    selectedTab = currentTab,
                                    unreadCount = totalUnread,
                                    onSelect = { currentTab = it },
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MainTabContent(
    tab: MainTab,
    prefs: com.example.data.preferences.UserPreferences,
    conversations: List<com.example.data.local.ConversationEntity>,
    communities: List<com.example.data.local.CommunityEntity>,
    discoveryItems: List<com.example.data.local.DiscoveryItemEntity>,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onOpenConversation: (String) -> Unit,
    viewModel: QaribuViewModel
) {
    AnimatedContent(
        targetState = tab,
        transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(140)) },
        label = "main_tab_switch"
    ) { activeTab ->
        when (activeTab) {
            MainTab.CHATS -> ChatsScreen(
                conversations = conversations,
                onOpenConversation = onOpenConversation,
                onTogglePin = viewModel::togglePin,
                onToggleMute = viewModel::toggleMute,
                onToggleArchive = viewModel::toggleArchive,
                onCreateConversation = { name, isGroup ->
                    viewModel.createConversation(name, isGroup) { createdId ->
                        onOpenConversation(createdId)
                    }
                },
                bottomContentPadding = bottomPadding
            )

            MainTab.COMMUNITIES -> CommunitiesScreen(
                communities = communities,
                onToggleJoin = viewModel::toggleCommunityJoin,
                onCreateCommunity = viewModel::createCommunity,
                bottomContentPadding = bottomPadding
            )

            MainTab.DISCOVER -> DiscoverScreen(
                items = discoveryItems,
                username = prefs.username,
                onToggleConnect = viewModel::toggleDiscoveryConnect,
                bottomContentPadding = bottomPadding
            )

            MainTab.PROFILE -> ProfileScreen(
                prefs = prefs,
                onSetThemeMode = viewModel::setThemeMode,
                onSetAccentPalette = viewModel::setAccentPalette,
                onSetPresence = viewModel::setPresenceStatus,
                onUpdateProfile = viewModel::updateProfile,
                onSetReadReceipts = viewModel::setReadReceipts,
                onSetLastSeen = viewModel::setLastSeenVisible,
                onSetNotifPreviews = viewModel::setNotificationPreviews,
                onReplaySplash = viewModel::replayStartupSequence,
                bottomContentPadding = bottomPadding
            )
        }
    }
}
