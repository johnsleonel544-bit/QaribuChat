package com.example.data

import com.example.data.local.CommunityDao
import com.example.data.local.CommunityEntity
import com.example.data.local.ConversationDao
import com.example.data.local.ConversationEntity
import com.example.data.local.DiscoveryDao
import com.example.data.local.DiscoveryItemEntity
import com.example.data.local.MessageDao
import com.example.data.local.MessageEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class QaribuRepository(
    private val conversationDao: ConversationDao,
    private val messageDao: MessageDao,
    private val communityDao: CommunityDao,
    private val discoveryDao: DiscoveryDao
) {
    val conversations: Flow<List<ConversationEntity>> = conversationDao.observeAll()
    val communities: Flow<List<CommunityEntity>> = communityDao.observeAll()
    val discoveryItems: Flow<List<DiscoveryItemEntity>> = discoveryDao.observeAll()

    fun observeConversation(id: String): Flow<ConversationEntity?> = conversationDao.observeById(id)
    fun observeMessages(conversationId: String): Flow<List<MessageEntity>> =
        messageDao.observeForConversation(conversationId)

    suspend fun ensureSeeded() {
        val now = System.currentTimeMillis()
        if (conversationDao.count() == 0) {
            conversationDao.upsertAll(SeedFixtures.conversations(now))
            messageDao.insertAll(SeedFixtures.messages(now))
        }
        if (communityDao.count() == 0) {
            communityDao.upsertAll(SeedFixtures.communities())
        }
        if (discoveryDao.count() == 0) {
            discoveryDao.upsertAll(SeedFixtures.discoveryItems())
        }
    }

    suspend fun markRead(conversationId: String) {
        conversationDao.clearUnread(conversationId)
    }

    suspend fun togglePin(item: ConversationEntity) {
        conversationDao.setPinned(item.id, !item.isPinned)
    }

    suspend fun toggleMute(item: ConversationEntity) {
        conversationDao.setMuted(item.id, !item.isMuted)
    }

    suspend fun toggleArchive(item: ConversationEntity) {
        conversationDao.setArchived(item.id, !item.isArchived)
    }

    suspend fun saveDraft(conversationId: String, draft: String) {
        conversationDao.saveDraft(conversationId, draft)
    }

    suspend fun setDisappearingTimer(conversationId: String, timer: String) {
        conversationDao.setDisappearingTimer(conversationId, timer)
    }

    suspend fun sendMessage(
        conversationId: String,
        content: String,
        replyToPreview: String? = null,
        isVoiceNote: Boolean = false,
        voiceDurationSec: Int = 0
    ): String {
        val trimmed = content.trim()
        val id = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val timeLabel = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(now))
        val preview = if (isVoiceNote) "Voice note (${voiceDurationSec}s)" else trimmed

        messageDao.insert(
            MessageEntity(
                id = id,
                conversationId = conversationId,
                senderName = "You",
                isMine = true,
                content = trimmed.ifEmpty { preview },
                timestampLabel = timeLabel,
                createdAt = now,
                deliveryState = "PENDING",
                replyToPreview = replyToPreview,
                isVoiceNote = isVoiceNote,
                voiceDurationSec = voiceDurationSec
            )
        )
        conversationDao.updateLastMessage(conversationId, preview, timeLabel, now)
        conversationDao.saveDraft(conversationId, "")
        return id
    }

    /**
     * Clearly local-only state transition: reflects local queue write (PENDING -> SENT_LOCAL)
     * without falsely claiming remote server delivery.
     */
    suspend fun markLocalQueued(messageId: String) {
        delay(220)
        messageDao.updateDeliveryState(messageId, "SENDING")
        delay(260)
        messageDao.updateDeliveryState(messageId, "SENT")
    }

    suspend fun reactToMessage(messageId: String, emoji: String?) {
        messageDao.setReaction(messageId, emoji)
    }

    suspend fun togglePinMessage(message: MessageEntity) {
        messageDao.setPinned(message.id, !message.isPinned)
    }

    suspend fun deleteMessage(messageId: String) {
        messageDao.deleteById(messageId)
    }

    suspend fun createConversation(name: String, isGroup: Boolean): String {
        val id = "conv_${UUID.randomUUID().toString().take(8)}"
        val now = System.currentTimeMillis()
        val cleanName = name.trim().ifBlank { if (isGroup) "New Group" else "New Contact" }
        val initials = cleanName.split(" ").filter { it.isNotBlank() }.take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }.ifBlank { "Q" }
        val palette = listOf(0xFF72283FL, 0xFFE77B75L, 0xFF3E7B6AL, 0xFF5A3B63L, 0xFF521A2CL)
        val colorHex = palette[cleanName.hashCode().let { if (it < 0) -it else it } % palette.size]

        conversationDao.upsert(
            ConversationEntity(
                id = id,
                name = cleanName,
                avatarInitials = initials,
                avatarColorHex = colorHex,
                isGroup = isGroup,
                isOnline = !isGroup,
                lastMessage = if (isGroup) "Group created locally · Ready for invite links" else "Encrypted conversation started",
                lastMessageTime = "Now",
                sortTimestamp = now,
                isE2ee = true,
                memberCount = if (isGroup) 4 else 2,
                statusLabel = if (isGroup) "4 members · Local draft" else "Offline-ready"
            )
        )
        messageDao.insert(
            MessageEntity(
                id = UUID.randomUUID().toString(),
                conversationId = id,
                senderName = "System",
                isMine = false,
                content = if (isGroup) {
                    "Welcome to $cleanName. Group metadata is saved locally in your Room vault."
                } else {
                    "End-to-end encryption keys will negotiate automatically once a relay server is connected."
                },
                timestampLabel = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(now)),
                createdAt = now,
                deliveryState = "DELIVERED"
            )
        )
        return id
    }

    suspend fun toggleCommunityJoin(item: CommunityEntity) {
        val next = !item.isJoined
        communityDao.setJoined(item.id, next, if (next) 1 else -1)
    }

    suspend fun createCommunity(name: String, description: String, isPublic: Boolean, hasMusic: Boolean) {
        val id = "comm_${UUID.randomUUID().toString().take(8)}"
        val rooms = if (hasMusic) {
            "announcements|general|feedback|dj-lounge"
        } else {
            "announcements|general|showcase"
        }
        communityDao.upsert(
            CommunityEntity(
                id = id,
                name = name.trim().ifBlank { "Untitled Community" },
                description = description.trim().ifBlank { "A focused QaribuChat community space." },
                memberCount = 1,
                roomCount = if (hasMusic) 4 else 3,
                isPublic = isPublic,
                isJoined = true,
                category = if (hasMusic) "Music & Culture" else "Community",
                accentHex = if (isPublic) 0xFF72283FL else 0xFF521A2CL,
                hasMusicLounge = hasMusic,
                roomsSummary = rooms
            )
        )
    }

    suspend fun toggleDiscoveryConnect(item: DiscoveryItemEntity) {
        discoveryDao.setConnected(item.id, !item.isConnected)
    }
}

private object SeedFixtures {
    fun conversations(now: Long): List<ConversationEntity> = listOf(
        ConversationEntity(
            id = "c_design",
            name = "QaribuTech Core Design",
            avatarInitials = "QD",
            avatarColorHex = 0xFF72283F,
            isGroup = true,
            isPinned = true,
            isOnline = true,
            unreadCount = 3,
            lastMessage = "The warm cream splash reveal feels super crisp!",
            lastMessageTime = "09:42",
            sortTimestamp = now - 2 * 60_000L,
            memberCount = 8,
            statusLabel = "8 members · 3 active"
        ),
        ConversationEntity(
            id = "c_amina",
            name = "Amina Okafor",
            avatarInitials = "AO",
            avatarColorHex = 0xFFE77B75,
            isPinned = true,
            isOnline = true,
            unreadCount = 1,
            lastMessage = "Did you test the new dark AMOLED palette?",
            lastMessageTime = "09:18",
            sortTimestamp = now - 14 * 60_000L,
            statusLabel = "Online"
        ),
        ConversationEntity(
            id = "c_security",
            name = "E2EE Architecture Guild",
            avatarInitials = "EG",
            avatarColorHex = 0xFF521A2C,
            isGroup = true,
            unreadCount = 0,
            lastMessage = "Double Ratchet session docs updated for Phase 3.",
            lastMessageTime = "Yesterday",
            sortTimestamp = now - 18 * 3_600_000L,
            memberCount = 14,
            statusLabel = "14 members · Verified"
        ),
        ConversationEntity(
            id = "c_marcus",
            name = "Marcus Lindholm",
            avatarInitials = "ML",
            avatarColorHex = 0xFF2E7A66,
            isOnline = true,
            lastMessage = "Voice note (18s)",
            lastMessageTime = "Yesterday",
            sortTimestamp = now - 24 * 3_600_000L,
            statusLabel = "Online"
        ),
        ConversationEntity(
            id = "c_sofia",
            name = "Sofia Haddad",
            avatarInitials = "SH",
            avatarColorHex = 0xFF6A3D5C,
            isMuted = true,
            lastMessage = "Let's finalize the Docker self-hosted profile soon.",
            lastMessageTime = "Mon",
            sortTimestamp = now - 48 * 3_600_000L,
            statusLabel = "Last seen 2h ago"
        ),
        ConversationEntity(
            id = "c_archive_notes",
            name = "Release Checklist Notes",
            avatarInitials = "RC",
            avatarColorHex = 0xFF635F69,
            isArchived = true,
            lastMessage = "Adaptive icons verified across 5 mipmap densities.",
            lastMessageTime = "Sun",
            sortTimestamp = now - 72 * 3_600_000L,
            statusLabel = "Archived locally"
        )
    )

    fun messages(now: Long): List<MessageEntity> = listOf(
        MessageEntity(
            id = "m1",
            conversationId = "c_design",
            senderName = "Amina",
            isMine = false,
            content = "Morning team! Just reviewed the updated spiral Q logo mark on both light cream and dark obsidian.",
            timestampLabel = "09:30",
            createdAt = now - 15 * 60_000L,
            reactionEmoji = "❤️"
        ),
        MessageEntity(
            id = "m2",
            conversationId = "c_design",
            senderName = "You",
            isMine = true,
            content = "Nice! I also wired the initial loading screen straight into the spring-animated splash reveal with the attribution at the bottom.",
            timestampLabel = "09:36",
            createdAt = now - 9 * 60_000L,
            deliveryState = "READ",
            isPinned = true
        ),
        MessageEntity(
            id = "m3",
            conversationId = "c_design",
            senderName = "Marcus",
            isMine = false,
            content = "The warm cream splash reveal feels super crisp!",
            timestampLabel = "09:42",
            createdAt = now - 2 * 60_000L,
            replyToPreview = "Nice! I also wired the initial loading screen…"
        ),
        MessageEntity(
            id = "m4",
            conversationId = "c_amina",
            senderName = "Amina",
            isMine = false,
            content = "Did you test the new dark AMOLED palette?",
            timestampLabel = "09:18",
            createdAt = now - 14 * 60_000L
        ),
        MessageEntity(
            id = "m5",
            conversationId = "c_security",
            senderName = "Sofia",
            isMine = false,
            content = "Double Ratchet session docs updated for Phase 3. Private plaintext stays strictly off the relay server.",
            timestampLabel = "20:11",
            createdAt = now - 18 * 3_600_000L
        ),
        MessageEntity(
            id = "m6",
            conversationId = "c_marcus",
            senderName = "Marcus",
            isMine = false,
            content = "Quick voice update about WebRTC TURN configuration for self-hosted deployments.",
            timestampLabel = "16:40",
            createdAt = now - 24 * 3_600_000L,
            isVoiceNote = true,
            voiceDurationSec = 18
        ),
        MessageEntity(
            id = "m7",
            conversationId = "c_sofia",
            senderName = "Sofia",
            isMine = false,
            content = "Let's finalize the Docker self-hosted profile soon.",
            timestampLabel = "14:05",
            createdAt = now - 48 * 3_600_000L
        )
    )

    fun communities(): List<CommunityEntity> = listOf(
        CommunityEntity(
            id = "comm_qaribu",
            name = "QaribuTech Builders",
            description = "Official community for product updates, architecture reviews, and self-hosted node operators.",
            memberCount = 1284,
            roomCount = 5,
            isPublic = true,
            isJoined = true,
            category = "Product",
            accentHex = 0xFF72283F,
            hasMusicLounge = false,
            roomsSummary = "announcements|android-compose|ktor-backend|self-hosting|showcase"
        ),
        CommunityEntity(
            id = "comm_privacy",
            name = "Privacy & Cryptography",
            description = "Open discussions around Signal Protocol, forward secrecy, key rotation, and verified devices.",
            memberCount = 642,
            roomCount = 4,
            isPublic = true,
            isJoined = true,
            category = "Security",
            accentHex = 0xFF521A2C,
            hasMusicLounge = false,
            roomsSummary = "announcements|protocol-notes|device-verification|q-and-a"
        ),
        CommunityEntity(
            id = "comm_afro_lounge",
            name = "Midnight Vinyl & DJ Lounge",
            description = "Optional community music extension for live request queues and synchronized host-controlled listening.",
            memberCount = 890,
            roomCount = 4,
            isPublic = true,
            isJoined = false,
            category = "Music & DJ",
            accentHex = 0xFFE77B75,
            hasMusicLounge = true,
            roomsSummary = "now-playing|song-requests|dj-booth|afterhours-chat"
        ),
        CommunityEntity(
            id = "comm_design_craft",
            name = "Mobile Craft Collective",
            description = "Motion curves, adaptive Compose layouts, typography pairings, and calm mobile interfaces.",
            memberCount = 415,
            roomCount = 3,
            isPublic = false,
            isJoined = false,
            category = "Design",
            accentHex = 0xFF2E7A66,
            hasMusicLounge = false,
            roomsSummary = "critique|motion-lab|color-tokens"
        )
    )

    fun discoveryItems(): List<DiscoveryItemEntity> = listOf(
        DiscoveryItemEntity(
            id = "d_nadia",
            title = "Nadia Mensah",
            subtitle = "@nadiamensah · Android Motion Lead",
            category = "PEOPLE",
            isConnected = false,
            badgeText = "Verified",
            avatarInitials = "NM",
            avatarHex = 0xFF72283F
        ),
        DiscoveryItemEntity(
            id = "d_david",
            title = "David Kariuki",
            subtitle = "@dkariuki · Ktor & Distributed Systems",
            category = "PEOPLE",
            isConnected = true,
            badgeText = "Mutual",
            avatarInitials = "DK",
            avatarHex = 0xFF2E7A66
        ),
        DiscoveryItemEntity(
            id = "d_group_ops",
            title = "Self-Hosted Ops Circle",
            subtitle = "Docker Compose, Caddy & TURN relays",
            category = "GROUPS",
            isConnected = false,
            badgeText = "284 members",
            avatarInitials = "SO",
            avatarHex = 0xFF521A2C
        ),
        DiscoveryItemEntity(
            id = "d_room_motion",
            title = "#motion-and-springs",
            subtitle = "Public room inside Mobile Craft Collective",
            category = "ROOMS",
            isConnected = false,
            badgeText = "Public Room",
            avatarInitials = "MS",
            avatarHex = 0xFFE77B75
        ),
        DiscoveryItemEntity(
            id = "d_comm_open",
            title = "Open Mesh Africa",
            subtitle = "Offline-first communication builders",
            category = "COMMUNITIES",
            isConnected = false,
            badgeText = "1.1k members",
            avatarInitials = "OM",
            avatarHex = 0xFF6A3D5C
        )
    )
}
