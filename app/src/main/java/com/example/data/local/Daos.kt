package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ConversationDao {
    @Query("SELECT * FROM conversations ORDER BY isPinned DESC, sortTimestamp DESC")
    fun observeAll(): Flow<List<ConversationEntity>>

    @Query("SELECT * FROM conversations WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<ConversationEntity?>

    @Query("SELECT COUNT(*) FROM conversations")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ConversationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ConversationEntity)

    @Query("UPDATE conversations SET unreadCount = 0 WHERE id = :id")
    suspend fun clearUnread(id: String)

    @Query("UPDATE conversations SET isPinned = :pinned WHERE id = :id")
    suspend fun setPinned(id: String, pinned: Boolean)

    @Query("UPDATE conversations SET isMuted = :muted WHERE id = :id")
    suspend fun setMuted(id: String, muted: Boolean)

    @Query("UPDATE conversations SET isArchived = :archived WHERE id = :id")
    suspend fun setArchived(id: String, archived: Boolean)

    @Query("UPDATE conversations SET draftText = :draft WHERE id = :id")
    suspend fun saveDraft(id: String, draft: String)

    @Query("UPDATE conversations SET disappearingTimer = :timer WHERE id = :id")
    suspend fun setDisappearingTimer(id: String, timer: String)

    @Query("UPDATE conversations SET lastMessage = :preview, lastMessageTime = :timeLabel, sortTimestamp = :timestamp WHERE id = :id")
    suspend fun updateLastMessage(id: String, preview: String, timeLabel: String, timestamp: Long)
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY createdAt ASC")
    fun observeForConversation(conversationId: String): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(messages: List<MessageEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: MessageEntity)

    @Query("UPDATE messages SET deliveryState = :state WHERE id = :id")
    suspend fun updateDeliveryState(id: String, state: String)

    @Query("UPDATE messages SET reactionEmoji = :emoji WHERE id = :id")
    suspend fun setReaction(id: String, emoji: String?)

    @Query("UPDATE messages SET isPinned = :pinned WHERE id = :id")
    suspend fun setPinned(id: String, pinned: Boolean)

    @Query("DELETE FROM messages WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface CommunityDao {
    @Query("SELECT * FROM communities ORDER BY isJoined DESC, memberCount DESC")
    fun observeAll(): Flow<List<CommunityEntity>>

    @Query("SELECT COUNT(*) FROM communities")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CommunityEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CommunityEntity)

    @Query("UPDATE communities SET isJoined = :joined, memberCount = memberCount + :delta WHERE id = :id")
    suspend fun setJoined(id: String, joined: Boolean, delta: Int)
}

@Dao
interface DiscoveryDao {
    @Query("SELECT * FROM discovery_items ORDER BY title ASC")
    fun observeAll(): Flow<List<DiscoveryItemEntity>>

    @Query("SELECT COUNT(*) FROM discovery_items")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<DiscoveryItemEntity>)

    @Query("UPDATE discovery_items SET isConnected = :connected WHERE id = :id")
    suspend fun setConnected(id: String, connected: Boolean)
}
