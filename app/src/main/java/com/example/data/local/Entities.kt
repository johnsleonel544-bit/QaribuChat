package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey val id: String,
    val name: String,
    val avatarInitials: String,
    val avatarColorHex: Long,
    val isGroup: Boolean = false,
    val isPinned: Boolean = false,
    val isMuted: Boolean = false,
    val isArchived: Boolean = false,
    val isOnline: Boolean = false,
    val unreadCount: Int = 0,
    val lastMessage: String,
    val lastMessageTime: String,
    val sortTimestamp: Long,
    val isE2ee: Boolean = true,
    val memberCount: Int = 2,
    val statusLabel: String = "Active now",
    val draftText: String = "",
    val disappearingTimer: String = "Off"
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val conversationId: String,
    val senderName: String,
    val isMine: Boolean,
    val content: String,
    val timestampLabel: String,
    val createdAt: Long,
    val deliveryState: String = "READ", // PENDING, SENDING, SENT, DELIVERED, READ, FAILED
    val replyToPreview: String? = null,
    val reactionEmoji: String? = null,
    val isPinned: Boolean = false,
    val isVoiceNote: Boolean = false,
    val voiceDurationSec: Int = 0
)

@Entity(tableName = "communities")
data class CommunityEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val memberCount: Int,
    val roomCount: Int,
    val isPublic: Boolean,
    val isJoined: Boolean,
    val category: String,
    val accentHex: Long,
    val hasMusicLounge: Boolean = false,
    val roomsSummary: String // pipe-delimited rooms for clean Room storage
)

@Entity(tableName = "discovery_items")
data class DiscoveryItemEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val category: String, // PEOPLE, GROUPS, COMMUNITIES, ROOMS
    val isConnected: Boolean,
    val badgeText: String,
    val avatarInitials: String,
    val avatarHex: Long
)
