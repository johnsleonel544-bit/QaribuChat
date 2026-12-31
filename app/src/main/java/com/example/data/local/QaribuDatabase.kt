package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ConversationEntity::class,
        MessageEntity::class,
        CommunityEntity::class,
        DiscoveryItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class QaribuDatabase : RoomDatabase() {
    abstract fun conversationDao(): ConversationDao
    abstract fun messageDao(): MessageDao
    abstract fun communityDao(): CommunityDao
    abstract fun discoveryDao(): DiscoveryDao

    companion object {
        @Volatile
        private var INSTANCE: QaribuDatabase? = null

        fun getInstance(context: Context): QaribuDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    QaribuDatabase::class.java,
                    "qaribuchat_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
