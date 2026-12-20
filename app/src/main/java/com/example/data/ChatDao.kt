package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_sessions ORDER BY updatedAt DESC LIMIT 50")
    fun observeSessions(): Flow<List<ChatSessionEntity>>

    @Query("SELECT * FROM chat_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getSessionById(sessionId: String): ChatSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: ChatSessionEntity)

    @Query("UPDATE chat_sessions SET updatedAt = :updatedAt, title = :title WHERE id = :sessionId")
    suspend fun updateSessionMeta(sessionId: String, title: String, updatedAt: Long)

    @Query("DELETE FROM chat_sessions WHERE id = :sessionId")
    suspend fun deleteSessionById(sessionId: String)

    @Query("DELETE FROM chat_sessions WHERE updatedAt < :cutoffMs")
    suspend fun pruneSessionsOlderThan(cutoffMs: Long)

    @Query("SELECT * FROM chat_messages WHERE sessionId = :sessionId ORDER BY createdAt ASC, rowid ASC")
    fun observeMessagesForSession(sessionId: String): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_messages WHERE sessionId = :sessionId AND isError = 0 ORDER BY createdAt ASC, rowid ASC")
    suspend fun getValidMessagesForSession(sessionId: String): List<ChatMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)

    @Query(
        """
        DELETE FROM chat_messages
        WHERE sessionId = :sessionId
        AND id NOT IN (
            SELECT id FROM chat_messages
            WHERE sessionId = :sessionId
            ORDER BY createdAt DESC, rowid DESC
            LIMIT :maxMessages
        )
        """
    )
    suspend fun trimSessionMessages(sessionId: String, maxMessages: Int)
}
