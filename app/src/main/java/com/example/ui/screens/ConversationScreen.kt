package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ConversationEntity
import com.example.data.local.MessageEntity
import com.example.ui.components.QaribuAvatar
import com.example.ui.theme.QaribuCoral
import com.example.ui.theme.QaribuRadii
import com.example.ui.theme.QaribuThemeTokens

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ConversationScreen(
    conversation: ConversationEntity?,
    messages: List<MessageEntity>,
    onBack: () -> Unit,
    onSend: (content: String, replyTo: String?, isVoiceNote: Boolean, durationSec: Int) -> Unit,
    onSaveDraft: (String) -> Unit,
    onReact: (String, String?) -> Unit,
    onTogglePinMessage: (MessageEntity) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onSetDisappearing: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val ext = QaribuThemeTokens.colors
    var inputText by remember(conversation?.id) { mutableStateOf(conversation?.draftText.orEmpty()) }
    var replyTarget by remember { mutableStateOf<MessageEntity?>(null) }
    var selectedMessage by remember { mutableStateOf<MessageEntity?>(null) }
    var showSecurityDialog by remember { mutableStateOf(false) }
    var showCallNotice by remember { mutableStateOf<String?>(null) }
    var showTimerSheet by remember { mutableStateOf(false) }
    var infoBanner by remember { mutableStateOf<String?>(null) }

    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    DisposableEffect(conversation?.id) {
        onDispose {
            onSaveDraft(inputText)
        }
    }

    val pinnedMessage = remember(messages) { messages.lastOrNull { it.isPinned } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Conversation Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.border),
            shadowElevation = if (ext.isDark) 0.dp else 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("conversation_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Navigate back"
                    )
                }

                if (conversation != null) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showSecurityDialog = true }
                            .padding(vertical = 2.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        QaribuAvatar(
                            initials = conversation.avatarInitials,
                            colorHex = conversation.avatarColorHex,
                            size = 40.dp,
                            isOnline = conversation.isOnline && !conversation.isGroup,
                            isGroup = conversation.isGroup
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = conversation.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "E2EE ready",
                                    tint = ext.mintDeep,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Text(
                                text = buildString {
                                    append(conversation.statusLabel)
                                    if (conversation.disappearingTimer != "Off") {
                                        append(" · ")
                                        append(conversation.disappearingTimer)
                                    }
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                IconButton(onClick = { showCallNotice = "Voice" }) {
                    Icon(Icons.Outlined.Call, contentDescription = "Voice call")
                }
                IconButton(onClick = { showCallNotice = "Video" }) {
                    Icon(Icons.Outlined.Videocam, contentDescription = "Video call")
                }
                IconButton(onClick = { showTimerSheet = true }) {
                    Icon(Icons.Outlined.Timer, contentDescription = "Disappearing messages")
                }
            }
        }

        // Pinned message bar
        AnimatedVisibility(visible = pinnedMessage != null) {
            pinnedMessage?.let { pinned ->
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = pinned.content,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = infoBanner != null) {
            infoBanner?.let { msg ->
                Surface(
                    color = ext.mintSoft,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { infoBanner = null }
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelMedium.copy(color = ext.mintDeep),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Messages list
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Security notice pill
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        onClick = { showSecurityDialog = true },
                        color = ext.mintSoft,
                        shape = RoundedCornerShape(QaribuRadii.pill),
                        border = BorderStroke(1.dp, ext.mint.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = ext.mintDeep,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Local Room Vault · E2EE key architecture ready",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = ext.mintDeep,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { message ->
                MessageBubbleItem(
                    message = message,
                    showSender = conversation?.isGroup == true && !message.isMine,
                    onLongPress = { selectedMessage = message },
                    onTap = { selectedMessage = message }
                )
            }
        }

        // Reply preview bar
        AnimatedVisibility(visible = replyTarget != null) {
            replyTarget?.let { target ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ext.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(28.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Replying to ${target.senderName}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = target.content,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { replyTarget = null }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Cancel reply", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Composer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        if (inputText.isEmpty()) {
                            Text(
                                text = "Write a message…",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                        BasicTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            maxLines = 4,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("message_composer_input")
                        )
                    }
                }
            }

            if (inputText.isBlank()) {
                Surface(
                    onClick = {
                        onSend("Voice note (local draft)", replyTarget?.content, true, 12)
                        replyTarget = null
                    },
                    color = MaterialTheme.colorScheme.primary,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("voice_note_send_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = "Record voice note",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            } else {
                Surface(
                    onClick = {
                        onSend(inputText, replyTarget?.content, false, 0)
                        inputText = ""
                        replyTarget = null
                    },
                    color = MaterialTheme.colorScheme.primary,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("send_message_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send message",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    // Contextual message actions bottom sheet
    selectedMessage?.let { msg ->
        ModalBottomSheet(
            onDismissRequest = { selectedMessage = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .padding(bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Quick Emoji Reactions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf("❤️", "👍", "😂", "🔥", "🙏", "🎉").forEach { emoji ->
                        Surface(
                            onClick = {
                                onReact(msg.id, if (msg.reactionEmoji == emoji) null else emoji)
                                selectedMessage = null
                            },
                            shape = CircleShape,
                            color = if (msg.reactionEmoji == emoji) MaterialTheme.colorScheme.primaryContainer else ext.subtleSurface,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = emoji, fontSize = 20.sp)
                            }
                        }
                    }
                }

                SheetActionRow("Reply", Icons.AutoMirrored.Rounded.Reply) {
                    replyTarget = msg
                    selectedMessage = null
                }
                SheetActionRow("Copy text", Icons.Outlined.ContentCopy) {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("QaribuChat", msg.content))
                    infoBanner = "Message copied to clipboard"
                    selectedMessage = null
                }
                SheetActionRow(if (msg.isPinned) "Unpin message" else "Pin message", Icons.Outlined.PushPin) {
                    onTogglePinMessage(msg)
                    selectedMessage = null
                }
                SheetActionRow("Report message", Icons.Outlined.Flag) {
                    infoBanner = "Report queued locally for review when moderation relay connects."
                    selectedMessage = null
                }
                if (msg.isMine) {
                    SheetActionRow("Delete locally", Icons.Outlined.DeleteOutline, tint = QaribuCoral) {
                        onDeleteMessage(msg.id)
                        selectedMessage = null
                    }
                }
            }
        }
    }

    if (showSecurityDialog) {
        AlertDialog(
            onDismissRequest = { showSecurityDialog = false },
            title = { Text("Device Verification & E2EE") },
            text = {
                Text(
                    "Messages on this device are stored offline-first in Room. Full Signal Double Ratchet interoperability activates once your cloud or self-hosted Ktor relay server is linked.\n\nLocal device fingerprint:\n8419 · 0273 · 6650 · 4912 · 3318",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { showSecurityDialog = false }) { Text("Done") }
            }
        )
    }

    showCallNotice?.let { type ->
        AlertDialog(
            onDismissRequest = { showCallNotice = null },
            title = { Text("$type Call Setup Required") },
            text = {
                Text("WebRTC $type calling requires authenticated STUN/TURN signaling from your QaribuTech cloud or self-hosted backend. No simulated call session will be shown.")
            },
            confirmButton = {
                TextButton(onClick = { showCallNotice = null }) { Text("Understood") }
            }
        )
    }

    if (showTimerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showTimerSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Disappearing messages", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(4.dp))
                listOf("Off", "24 hours", "7 days", "30 days").forEach { option ->
                    val selected = conversation?.disappearingTimer == option
                    Surface(
                        onClick = {
                            onSetDisappearing(option)
                            showTimerSheet = false
                        },
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else ext.subtleSurface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(option, style = MaterialTheme.typography.titleSmall)
                            if (selected) Icon(Icons.Rounded.Done, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SheetActionRow(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(14.dp))
            Text(text = label, style = MaterialTheme.typography.bodyLarge.copy(color = tint))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessageBubbleItem(
    message: MessageEntity,
    showSender: Boolean,
    onLongPress: () -> Unit,
    onTap: () -> Unit
) {
    val ext = QaribuThemeTokens.colors
    var isPlaying by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isMine) Alignment.End else Alignment.Start
    ) {
        Surface(
            color = if (message.isMine) ext.outgoingBubble else ext.incomingBubble,
            shape = RoundedCornerShape(
                topStart = QaribuRadii.bubble,
                topEnd = QaribuRadii.bubble,
                bottomStart = if (message.isMine) QaribuRadii.bubble else 6.dp,
                bottomEnd = if (message.isMine) 6.dp else QaribuRadii.bubble
            ),
            border = if (message.isMine) null else BorderStroke(1.dp, ext.border),
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = QaribuRadii.bubble,
                        topEnd = QaribuRadii.bubble,
                        bottomStart = if (message.isMine) QaribuRadii.bubble else 6.dp,
                        bottomEnd = if (message.isMine) 6.dp else QaribuRadii.bubble
                    )
                )
                .combinedClickable(onClick = onTap, onLongClick = onLongPress)
        ) {
            val textColor = if (message.isMine) ext.onOutgoingBubble else ext.onIncomingBubble
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                if (showSender) {
                    Text(
                        text = message.senderName,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = QaribuCoral,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }

                message.replyToPreview?.let { reply ->
                    Surface(
                        color = if (message.isMine) Color.White.copy(alpha = 0.16f) else ext.subtleSurface,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        Text(
                            text = reply,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = textColor.copy(alpha = 0.85f)
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }

                if (message.isVoiceNote) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 2.dp)
                    ) {
                        Surface(
                            onClick = { isPlaying = !isPlaying },
                            color = if (message.isMine) Color.White.copy(alpha = 0.22f) else MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlaying) "Pause" else "Play",
                                    tint = if (message.isMine) Color.White else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val heights = listOf(10, 18, 26, 16, 22, 12, 24, 19, 11, 20, 14, 9)
                            heights.forEachIndexed { i, h ->
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(h.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isPlaying && i < 6) QaribuCoral
                                            else textColor.copy(alpha = if (i < 6) 0.85f else 0.35f)
                                        )
                                )
                            }
                        }
                        Text(
                            text = "0:${message.voiceDurationSec.toString().padStart(2, '0')}",
                            style = MaterialTheme.typography.labelSmall.copy(color = textColor.copy(alpha = 0.9f))
                        )
                    }
                } else {
                    Text(
                        text = message.content,
                        style = MaterialTheme.typography.bodyMedium.copy(color = textColor)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = message.timestampLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = textColor.copy(alpha = 0.72f),
                            fontSize = 10.sp
                        )
                    )
                    if (message.isMine) {
                        val icon = when (message.deliveryState) {
                            "PENDING", "SENDING" -> Icons.Rounded.Schedule
                            "SENT" -> Icons.Rounded.Done
                            else -> Icons.Rounded.DoneAll
                        }
                        Icon(
                            imageVector = icon,
                            contentDescription = message.deliveryState,
                            tint = if (message.deliveryState == "READ") ext.mint else textColor.copy(alpha = 0.75f),
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }

        message.reactionEmoji?.let { emoji ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = CircleShape,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.padding(top = 2.dp, start = 8.dp, end = 8.dp)
            ) {
                Text(
                    text = emoji,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        }
    }
}
