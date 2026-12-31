package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.QaribuRepository
import com.example.data.local.CommunityEntity
import com.example.data.local.ConversationEntity
import com.example.data.local.DiscoveryItemEntity
import com.example.data.local.MessageEntity
import com.example.data.local.QaribuDatabase
import com.example.data.preferences.AppPreferencesRepository
import com.example.data.preferences.PresenceStatus
import com.example.data.preferences.UserPreferences
import com.example.ui.theme.AccentPalette
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class StartupStage {
    LOADING,
    SPLASH,
    READY
}

data class StartupState(
    val stage: StartupStage = StartupStage.LOADING,
    val progress: Float = 0.08f,
    val statusText: String = "Preparing secure workspace…",
    val replayToken: Int = 0
)

class QaribuViewModel(application: Application) : AndroidViewModel(application) {

    private val database = QaribuDatabase.getInstance(application)
    private val repository = QaribuRepository(
        conversationDao = database.conversationDao(),
        messageDao = database.messageDao(),
        communityDao = database.communityDao(),
        discoveryDao = database.discoveryDao()
    )
    private val prefsRepository = AppPreferencesRepository(application)

    private val _startup = MutableStateFlow(StartupState())
    val startup: StateFlow<StartupState> = _startup.asStateFlow()

    val preferences: StateFlow<UserPreferences> = prefsRepository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences()
        )

    val conversations: StateFlow<List<ConversationEntity>> = repository.conversations
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val communities: StateFlow<List<CommunityEntity>> = repository.communities
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val discoveryItems: StateFlow<List<DiscoveryItemEntity>> = repository.discoveryItems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    init {
        runInitialBootstrap()
    }

    private fun runInitialBootstrap() {
        viewModelScope.launch {
            _startup.value = StartupState(
                stage = StartupStage.LOADING,
                progress = 0.16f,
                statusText = "Preparing secure workspace…"
            )
            delay(360)

            _startup.value = _startup.value.copy(
                progress = 0.44f,
                statusText = "Checking local encrypted vault…"
            )
            repository.ensureSeeded()
            delay(420)

            _startup.value = _startup.value.copy(
                progress = 0.78f,
                statusText = "Applying theme and preferences…"
            )
            prefsRepository.preferencesFlow.first()
            delay(360)

            _startup.value = _startup.value.copy(
                progress = 1.0f,
                statusText = "Welcome to QaribuChat"
            )
            delay(280)

            _startup.value = _startup.value.copy(stage = StartupStage.SPLASH)
        }
    }

    fun finishSplash() {
        _startup.value = _startup.value.copy(stage = StartupStage.READY)
    }

    fun replayStartupSequence() {
        viewModelScope.launch {
            val nextToken = _startup.value.replayToken + 1
            _startup.value = StartupState(
                stage = StartupStage.LOADING,
                progress = 0.18f,
                statusText = "Preparing secure workspace…",
                replayToken = nextToken
            )
            delay(380)
            _startup.value = _startup.value.copy(
                progress = 0.56f,
                statusText = "Checking local encrypted vault…"
            )
            delay(380)
            _startup.value = _startup.value.copy(
                progress = 0.92f,
                statusText = "Applying theme and preferences…"
            )
            delay(280)
            _startup.value = _startup.value.copy(
                stage = StartupStage.SPLASH,
                progress = 1.0f,
                statusText = "Welcome to QaribuChat"
            )
        }
    }

    fun observeConversation(id: String): Flow<ConversationEntity?> =
        repository.observeConversation(id)

    fun observeMessages(conversationId: String): Flow<List<MessageEntity>> =
        repository.observeMessages(conversationId)

    fun markConversationRead(id: String) {
        viewModelScope.launch { repository.markRead(id) }
    }

    fun togglePin(item: ConversationEntity) {
        viewModelScope.launch { repository.togglePin(item) }
    }

    fun toggleMute(item: ConversationEntity) {
        viewModelScope.launch { repository.toggleMute(item) }
    }

    fun toggleArchive(item: ConversationEntity) {
        viewModelScope.launch { repository.toggleArchive(item) }
    }

    fun saveDraft(conversationId: String, draft: String) {
        viewModelScope.launch { repository.saveDraft(conversationId, draft) }
    }

    fun setDisappearingTimer(conversationId: String, timer: String) {
        viewModelScope.launch { repository.setDisappearingTimer(conversationId, timer) }
    }

    fun sendMessage(
        conversationId: String,
        content: String,
        replyToPreview: String? = null,
        isVoiceNote: Boolean = false,
        voiceDurationSec: Int = 0
    ) {
        if (!isVoiceNote && content.isBlank()) return
        viewModelScope.launch {
            val msgId = repository.sendMessage(
                conversationId = conversationId,
                content = content,
                replyToPreview = replyToPreview,
                isVoiceNote = isVoiceNote,
                voiceDurationSec = voiceDurationSec
            )
            repository.markLocalQueued(msgId)
        }
    }

    fun reactToMessage(messageId: String, emoji: String?) {
        viewModelScope.launch { repository.reactToMessage(messageId, emoji) }
    }

    fun togglePinMessage(message: MessageEntity) {
        viewModelScope.launch { repository.togglePinMessage(message) }
    }

    fun deleteMessage(messageId: String) {
        viewModelScope.launch { repository.deleteMessage(messageId) }
    }

    fun createConversation(name: String, isGroup: Boolean, onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val id = repository.createConversation(name, isGroup)
            onCreated(id)
        }
    }

    fun toggleCommunityJoin(item: CommunityEntity) {
        viewModelScope.launch { repository.toggleCommunityJoin(item) }
    }

    fun createCommunity(name: String, description: String, isPublic: Boolean, hasMusic: Boolean) {
        viewModelScope.launch {
            repository.createCommunity(name, description, isPublic, hasMusic)
        }
    }

    fun toggleDiscoveryConnect(item: DiscoveryItemEntity) {
        viewModelScope.launch { repository.toggleDiscoveryConnect(item) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepository.setThemeMode(mode) }
    }

    fun setAccentPalette(palette: AccentPalette) {
        viewModelScope.launch { prefsRepository.setAccentPalette(palette) }
    }

    fun completeOnboarding(displayName: String? = null, username: String? = null) {
        viewModelScope.launch { prefsRepository.completeOnboarding(displayName, username) }
    }

    fun updateProfile(displayName: String, username: String, bio: String) {
        viewModelScope.launch { prefsRepository.updateProfile(displayName, username, bio) }
    }

    fun setPresenceStatus(status: PresenceStatus) {
        viewModelScope.launch { prefsRepository.setPresenceStatus(status) }
    }

    fun setReadReceipts(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setReadReceipts(enabled) }
    }

    fun setLastSeenVisible(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setLastSeenVisible(enabled) }
    }

    fun setDisappearingDefault(value: String) {
        viewModelScope.launch { prefsRepository.setDisappearingDefault(value) }
    }

    fun setScreenSecurity(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setScreenSecurity(enabled) }
    }

    fun setNotificationPreviews(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setNotificationPreviews(enabled) }
    }
}
