package com.example.data

import android.content.Context
import com.example.ai.BananabotPrompts
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class ChatRepository(
    context: Context,
    private val chatDao: ChatDao
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val sessions: Flow<List<ChatSessionEntity>> = chatDao.observeSessions()

    fun observeMessages(sessionId: String): Flow<List<ChatMessageEntity>> =
        chatDao.observeMessagesForSession(sessionId)

    fun getLastSessionId(): String? = prefs.getString(KEY_ACTIVE_SESSION_ID, null)

    fun saveLastSessionId(sessionId: String?) {
        prefs.edit().apply {
            if (sessionId == null) remove(KEY_ACTIVE_SESSION_ID)
            else putString(KEY_ACTIVE_SESSION_ID, sessionId)
        }.apply()
    }

    fun getDeepMode(): Boolean = prefs.getBoolean(KEY_DEEP_MODE, true)

    fun saveDeepMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DEEP_MODE, enabled).apply()
    }

    suspend fun pruneExpiredSessions() {
        val cutoff = System.currentTimeMillis() - BananabotPrompts.SESSION_TTL_MS
        chatDao.pruneSessionsOlderThan(cutoff)
    }

    suspend fun ensureSession(sessionId: String?, firstPrompt: String): ChatSessionEntity {
        val now = System.currentTimeMillis()
        if (!sessionId.isNullOrBlank()) {
            val existing = chatDao.getSessionById(sessionId)
            if (existing != null) {
                return existing
            }
        }
        val newId = if (!sessionId.isNullOrBlank()) sessionId else UUID.randomUUID().toString()
        val title = buildSessionTitle(firstPrompt)
        val created = ChatSessionEntity(
            id = newId,
            title = title,
            createdAt = now,
            updatedAt = now
        )
        chatDao.upsertSession(created)
        saveLastSessionId(newId)
        return created
    }

    suspend fun appendMessage(
        sessionId: String,
        role: String,
        content: String,
        mode: String,
        modelName: String? = null,
        isError: Boolean = false
    ): ChatMessageEntity {
        val now = System.currentTimeMillis()
        val message = ChatMessageEntity(
            id = UUID.randomUUID().toString(),
            sessionId = sessionId,
            role = role,
            content = content,
            mode = mode,
            modelName = modelName,
            createdAt = now,
            isError = isError
        )
        chatDao.insertMessage(message)
        val session = chatDao.getSessionById(sessionId)
        if (session != null) {
            val updatedTitle = if (session.title == DEFAULT_TITLE && role == "user") {
                buildSessionTitle(content)
            } else {
                session.title
            }
            chatDao.updateSessionMeta(sessionId, updatedTitle, now)
        }
        chatDao.trimSessionMessages(sessionId, BananabotPrompts.MAX_STORED_MESSAGES)
        return message
    }

    suspend fun getHistoryForAi(sessionId: String): List<ChatMessageEntity> =
        chatDao.getValidMessagesForSession(sessionId)
            .takeLast(BananabotPrompts.MAX_CONTEXT_MESSAGES)

    suspend fun deleteSession(sessionId: String) {
        chatDao.deleteSessionById(sessionId)
        if (getLastSessionId() == sessionId) {
            saveLastSessionId(null)
        }
    }

    private fun buildSessionTitle(rawText: String): String {
        val singleLine = rawText.replace(Regex("\\s+"), " ").trim()
        if (singleLine.isEmpty()) return DEFAULT_TITLE
        return if (singleLine.length <= 42) singleLine else singleLine.take(39).trimEnd() + "…"
    }

    companion object {
        private const val PREFS_NAME = "bananabot_prefs"
        private const val KEY_ACTIVE_SESSION_ID = "bananabot5_session"
        private const val KEY_DEEP_MODE = "bananabot5_deep_mode"
        private const val DEFAULT_TITLE = "New conversation"
    }
}
