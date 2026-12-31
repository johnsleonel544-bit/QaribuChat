package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.BrandConfig
import com.example.data.local.ConversationEntity
import com.example.ui.components.OfflineModeBanner
import com.example.ui.components.QaribuAvatar
import com.example.ui.components.QaribuLogoMark
import com.example.ui.components.QaribuSearchBar
import com.example.ui.components.SecurityBadge
import com.example.ui.theme.QaribuRadii
import com.example.ui.theme.QaribuThemeTokens

private enum class ChatFilter(val label: String) {
    ALL("All"),
    UNREAD("Unread"),
    GROUPS("Groups"),
    DIRECT("Direct")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ChatsScreen(
    conversations: List<ConversationEntity>,
    onOpenConversation: (String) -> Unit,
    onTogglePin: (ConversationEntity) -> Unit,
    onToggleMute: (ConversationEntity) -> Unit,
    onToggleArchive: (ConversationEntity) -> Unit,
    onCreateConversation: (name: String, isGroup: Boolean) -> Unit,
    bottomContentPadding: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(ChatFilter.ALL) }
    var showArchived by remember { mutableStateOf(false) }
    var showNewChatSheet by remember { mutableStateOf(false) }

    val ext = QaribuThemeTokens.colors

    val activeConversations = remember(conversations, searchQuery, selectedFilter) {
        conversations.filter { !it.isArchived }.filter { item ->
            val matchesQuery = searchQuery.isBlank() ||
                item.name.contains(searchQuery, ignoreCase = true) ||
                item.lastMessage.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (selectedFilter) {
                ChatFilter.ALL -> true
                ChatFilter.UNREAD -> item.unreadCount > 0
                ChatFilter.GROUPS -> item.isGroup
                ChatFilter.DIRECT -> !item.isGroup
            }
            matchesQuery && matchesFilter
        }
    }

    val pinnedItems = remember(activeConversations) { activeConversations.filter { it.isPinned } }
    val recentItems = remember(activeConversations) { activeConversations.filter { !it.isPinned } }
    val archivedItems = remember(conversations) { conversations.filter { it.isArchived } }
    val onlineNow = remember(conversations) { conversations.filter { !it.isArchived && it.isOnline } }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = bottomContentPadding + 84.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Branded Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        QaribuLogoMark(size = 34.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = BrandConfig.APP_NAME,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "${conversations.count { !it.isArchived }} conversations · Local vault",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                    SecurityBadge(label = "E2EE")
                }
            }

            // Offline-first banner
            item {
                OfflineModeBanner(text = "Local preview mode · Sync activates when relay server is configured")
            }

            // Search bar
            item {
                QaribuSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "Search conversations"
                )
            }

            // Filter chips
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(ChatFilter.entries) { filter ->
                        val selected = selectedFilter == filter
                        FilterChip(
                            selected = selected,
                            onClick = { selectedFilter = filter },
                            label = {
                                Text(
                                    text = filter.label,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            shape = RoundedCornerShape(QaribuRadii.pill),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White,
                                containerColor = MaterialTheme.colorScheme.surface,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = ext.border,
                                selectedBorderColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("chat_filter_${filter.name.lowercase()}")
                        )
                    }
                }
            }

            // Active now horizontal strip
            if (onlineNow.isNotEmpty() && searchQuery.isBlank()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "ACTIVE NOW",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                letterSpacing = 1.2.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            items(onlineNow, key = { "online_${it.id}" }) { person ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .width(62.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onOpenConversation(person.id) }
                                        .padding(vertical = 4.dp)
                                ) {
                                    QaribuAvatar(
                                        initials = person.avatarInitials,
                                        colorHex = person.avatarColorHex,
                                        size = 48.dp,
                                        isOnline = true,
                                        isGroup = person.isGroup
                                    )
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = person.name.substringBefore(" "),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Pinned section
            if (pinnedItems.isNotEmpty()) {
                item {
                    SectionLabel("PINNED")
                }
                items(pinnedItems, key = { it.id }) { item ->
                    ConversationCard(
                        item = item,
                        onOpen = { onOpenConversation(item.id) },
                        onTogglePin = { onTogglePin(item) },
                        onToggleMute = { onToggleMute(item) },
                        onToggleArchive = { onToggleArchive(item) }
                    )
                }
            }

            // Recent section
            if (recentItems.isNotEmpty()) {
                item {
                    SectionLabel("RECENT")
                }
                items(recentItems, key = { it.id }) { item ->
                    ConversationCard(
                        item = item,
                        onOpen = { onOpenConversation(item.id) },
                        onTogglePin = { onTogglePin(item) },
                        onToggleMute = { onToggleMute(item) },
                        onToggleArchive = { onToggleArchive(item) }
                    )
                }
            }

            if (activeConversations.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(QaribuRadii.card),
                        border = BorderStroke(1.dp, ext.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            QaribuLogoMark(size = 44.dp)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "No matching conversations",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Try clearing your filters or start a new encrypted chat.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }

            // Archived section
            if (archivedItems.isNotEmpty()) {
                item {
                    Surface(
                        onClick = { showArchived = !showArchived },
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, ext.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Archive,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Archived (${archivedItems.size})",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            Icon(
                                imageVector = if (showArchived) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item {
                    AnimatedVisibility(visible = showArchived) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            archivedItems.forEach { item ->
                                ConversationCard(
                                    item = item,
                                    onOpen = { onOpenConversation(item.id) },
                                    onTogglePin = { onTogglePin(item) },
                                    onToggleMute = { onToggleMute(item) },
                                    onToggleArchive = { onToggleArchive(item) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // New Chat FAB positioned comfortably above floating nav bar
        FloatingActionButton(
            onClick = { showNewChatSheet = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = bottomContentPadding + 14.dp)
                .testTag("new_chat_fab")
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "New conversation"
            )
        }
    }

    if (showNewChatSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNewChatSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            var name by remember { mutableStateOf("") }
            var isGroup by remember { mutableStateOf(false) }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isGroup) Icons.Rounded.GroupAdd else Icons.Rounded.Edit,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isGroup) "Create Group Chat" else "Start New Conversation",
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(if (isGroup) "Group name" else "Contact name or @username") },
                    singleLine = true,
                    shape = RoundedCornerShape(QaribuRadii.control),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = ext.border
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_chat_name_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Group conversation",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Includes member roles & invite link support",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                    Switch(checked = isGroup, onCheckedChange = { isGroup = it })
                }

                Button(
                    onClick = {
                        onCreateConversation(name, isGroup)
                        showNewChatSheet = false
                    },
                    shape = RoundedCornerShape(QaribuRadii.control + 2.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("create_conversation_button")
                ) {
                    Text(
                        text = if (isGroup) "Create Group" else "Open Conversation",
                        style = MaterialTheme.typography.labelLarge.copy(color = Color.White)
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 1.2.sp,
            fontWeight = FontWeight.Bold
        ),
        modifier = Modifier.padding(top = 4.dp)
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ConversationCard(
    item: ConversationEntity,
    onOpen: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleArchive: () -> Unit
) {
    val ext = QaribuThemeTokens.colors
    var menuExpanded by remember { mutableStateOf(false) }

    Box {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(QaribuRadii.card),
            border = BorderStroke(
                width = 1.dp,
                color = if (item.unreadCount > 0) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else ext.border
            ),
            shadowElevation = if (ext.isDark) 0.dp else 1.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(QaribuRadii.card))
                .combinedClickable(
                    onClick = onOpen,
                    onLongClick = { menuExpanded = true }
                )
                .testTag("conversation_card_${item.id}")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QaribuAvatar(
                    initials = item.avatarInitials,
                    colorHex = item.avatarColorHex,
                    size = 52.dp,
                    isOnline = item.isOnline && !item.isGroup,
                    isGroup = item.isGroup
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = if (item.unreadCount > 0) FontWeight.Bold else FontWeight.SemiBold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (item.isE2ee) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Encrypted",
                                    tint = ext.mintDeep,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                        Text(
                            text = item.lastMessageTime,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (item.unreadCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (item.unreadCount > 0) FontWeight.Bold else FontWeight.Normal
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val preview = if (item.draftText.isNotBlank()) "Draft: ${item.draftText}" else item.lastMessage
                        Text(
                            text = preview,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = if (item.draftText.isNotBlank()) ext.coral else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (item.unreadCount > 0) FontWeight.Medium else FontWeight.Normal
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (item.isPinned) {
                                Icon(
                                    imageVector = Icons.Rounded.PushPin,
                                    contentDescription = "Pinned",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            if (item.isMuted) {
                                Icon(
                                    imageVector = Icons.Outlined.NotificationsOff,
                                    contentDescription = "Muted",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            if (item.unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(ext.coral)
                                        .padding(horizontal = 7.dp, vertical = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = item.unreadCount.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false }
        ) {
            DropdownMenuItem(
                text = { Text(if (item.isPinned) "Unpin" else "Pin to top") },
                leadingIcon = { Icon(Icons.Outlined.PushPin, contentDescription = null) },
                onClick = { menuExpanded = false; onTogglePin() }
            )
            DropdownMenuItem(
                text = { Text(if (item.isMuted) "Unmute" else "Mute notifications") },
                leadingIcon = {
                    Icon(
                        if (item.isMuted) Icons.Rounded.NotificationsActive else Icons.Outlined.NotificationsOff,
                        contentDescription = null
                    )
                },
                onClick = { menuExpanded = false; onToggleMute() }
            )
            DropdownMenuItem(
                text = { Text(if (item.isArchived) "Unarchive" else "Archive") },
                leadingIcon = {
                    Icon(
                        if (item.isArchived) Icons.Outlined.Unarchive else Icons.Outlined.Archive,
                        contentDescription = null
                    )
                },
                onClick = { menuExpanded = false; onToggleArchive() }
            )
        }
    }
}
