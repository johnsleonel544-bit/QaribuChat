package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AccentPalette
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.qaribuDataStore: DataStore<Preferences> by preferencesDataStore(name = "qaribu_settings")

enum class PresenceStatus(val label: String) {
    ONLINE("Online"),
    AWAY("Away"),
    BUSY("Busy"),
    INVISIBLE("Invisible")
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val accentPalette: AccentPalette = AccentPalette.BURGUNDY,
    val onboardingCompleted: Boolean = false,
    val displayName: String = "Johns Leonel",
    val username: String = "johnsleonel",
    val bio: String = "Building private-first communities at QaribuTech.",
    val presenceStatus: PresenceStatus = PresenceStatus.ONLINE,
    val readReceiptsEnabled: Boolean = true,
    val lastSeenVisible: Boolean = true,
    val disappearingDefault: String = "Off",
    val screenSecurityEnabled: Boolean = false,
    val notificationPreviews: Boolean = false
)

class AppPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_PALETTE = stringPreferencesKey("accent_palette")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val USERNAME = stringPreferencesKey("username")
        val BIO = stringPreferencesKey("bio")
        val PRESENCE = stringPreferencesKey("presence_status")
        val READ_RECEIPTS = booleanPreferencesKey("read_receipts")
        val LAST_SEEN = booleanPreferencesKey("last_seen_visible")
        val DISAPPEARING = stringPreferencesKey("disappearing_default")
        val SCREEN_SECURITY = booleanPreferencesKey("screen_security")
        val NOTIF_PREVIEWS = booleanPreferencesKey("notif_previews")
    }

    val preferencesFlow: Flow<UserPreferences> = context.qaribuDataStore.data.map { prefs ->
        UserPreferences(
            themeMode = prefs[Keys.THEME_MODE]?.let { name ->
                ThemeMode.entries.firstOrNull { it.name == name }
            } ?: ThemeMode.LIGHT,
            accentPalette = prefs[Keys.ACCENT_PALETTE]?.let { name ->
                AccentPalette.entries.firstOrNull { it.name == name }
            } ?: AccentPalette.BURGUNDY,
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            displayName = prefs[Keys.DISPLAY_NAME] ?: "Johns Leonel",
            username = prefs[Keys.USERNAME] ?: "johnsleonel",
            bio = prefs[Keys.BIO] ?: "Building private-first communities at QaribuTech.",
            presenceStatus = prefs[Keys.PRESENCE]?.let { name ->
                PresenceStatus.entries.firstOrNull { it.name == name }
            } ?: PresenceStatus.ONLINE,
            readReceiptsEnabled = prefs[Keys.READ_RECEIPTS] ?: true,
            lastSeenVisible = prefs[Keys.LAST_SEEN] ?: true,
            disappearingDefault = prefs[Keys.DISAPPEARING] ?: "Off",
            screenSecurityEnabled = prefs[Keys.SCREEN_SECURITY] ?: false,
            notificationPreviews = prefs[Keys.NOTIF_PREVIEWS] ?: false
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.qaribuDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAccentPalette(palette: AccentPalette) {
        context.qaribuDataStore.edit { it[Keys.ACCENT_PALETTE] = palette.name }
    }

    suspend fun completeOnboarding(displayName: String? = null, username: String? = null) {
        context.qaribuDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_DONE] = true
            if (!displayName.isNullOrBlank()) prefs[Keys.DISPLAY_NAME] = displayName.trim()
            if (!username.isNullOrBlank()) prefs[Keys.USERNAME] = username.trim().lowercase().replace(" ", "")
        }
    }

    suspend fun updateProfile(displayName: String, username: String, bio: String) {
        context.qaribuDataStore.edit { prefs ->
            prefs[Keys.DISPLAY_NAME] = displayName.trim().ifBlank { "Johns Leonel" }
            prefs[Keys.USERNAME] = username.trim().lowercase().replace("@", "").replace(" ", "").ifBlank { "johnsleonel" }
            prefs[Keys.BIO] = bio.trim()
        }
    }

    suspend fun setPresenceStatus(status: PresenceStatus) {
        context.qaribuDataStore.edit { it[Keys.PRESENCE] = status.name }
    }

    suspend fun setReadReceipts(enabled: Boolean) {
        context.qaribuDataStore.edit { it[Keys.READ_RECEIPTS] = enabled }
    }

    suspend fun setLastSeenVisible(enabled: Boolean) {
        context.qaribuDataStore.edit { it[Keys.LAST_SEEN] = enabled }
    }

    suspend fun setDisappearingDefault(value: String) {
        context.qaribuDataStore.edit { it[Keys.DISAPPEARING] = value }
    }

    suspend fun setScreenSecurity(enabled: Boolean) {
        context.qaribuDataStore.edit { it[Keys.SCREEN_SECURITY] = enabled }
    }

    suspend fun setNotificationPreviews(enabled: Boolean) {
        context.qaribuDataStore.edit { it[Keys.NOTIF_PREVIEWS] = enabled }
    }
}
