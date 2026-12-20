package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.BananabotAiEngine
import com.example.ai.BananabotPrompts
import com.example.data.BananabotDatabase
import com.example.data.ChatMessageEntity
import com.example.data.ChatRepository
import com.example.data.ChatSessionEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "BananabotViewModel"

enum class NavSection {
    ASSISTANT,
    DEEP_REASONING,
    CONTEXT_MEMORY
}

data class BananabotUiState(
    val activeSessionId: String? = null,
    val sessions: List<ChatSessionEntity> = emptyList(),
    val messages: List<ChatMessageEntity> = emptyList(),
    val draftText: String = "",
    val deepMode: Boolean = true,
    val isBusy: Boolean = false,
    val streamingText: String = "",
    val inputError: String? = null,
    val selectedNav: NavSection = NavSection.ASSISTANT
)

class BananabotViewModel(application: Application) : AndroidViewModel(application) {

    private val database = BananabotDatabase.getInstance(application)
    private val repository = ChatRepository(application, database.chatDao())
    private val aiEngine = BananabotAiEngine()

    private val _uiState = MutableStateFlow(
        BananabotUiState(
            activeSessionId = repository.getLastSessionId(),
            deepMode = repository.getDeepMode()
        )
    )
    val uiState: StateFlow<BananabotUiState> = _uiState.asStateFlow()

    private var messagesJob: Job? = null
    private var generationJob: Job? = null

    init {
        viewModelScope.launch {
            repository.pruneExpiredSessions()
        }
        viewModelScope.launch {
            repository.sessions.collect { sessionList ->
                _uiState.update { state ->
                    val validActive = state.activeSessionId?.takeIf { id ->
                        sessionList.any { it.id == id }
                    }
                    state.copy(
                        sessions = sessionList,
                        activeSessionId = if (state.isBusy) state.activeSessionId else validActive
                    )
                }
            }
        }
        val initialSession = repository.getLastSessionId()
        if (!initialSession.isNullOrBlank()) {
            observeSessionMessages(initialSession)
        }
    }

    private fun observeSessionMessages(sessionId: String) {
        messagesJob?.cancel()
        messagesJob = viewModelScope.launch {
            repository.observeMessages(sessionId).collect { list ->
                _uiState.update { it.copy(messages = list) }
            }
        }
    }

    fun updateDraft(text: String) {
        val limited = if (text.length > BananabotPrompts.MAX_MESSAGE_CHARS) {
            text.take(BananabotPrompts.MAX_MESSAGE_CHARS)
        } else {
            text
        }
        _uiState.update { it.copy(draftText = limited, inputError = null) }
    }

    fun applySuggestion(prompt: String) {
        _uiState.update { it.copy(draftText = prompt, inputError = null) }
    }

    fun toggleDeepMode() {
        val next = !_uiState.value.deepMode
        repository.saveDeepMode(next)
        _uiState.update {
            it.copy(
                deepMode = next,
                selectedNav = if (next) NavSection.DEEP_REASONING else NavSection.ASSISTANT
            )
        }
    }

    fun selectNav(section: NavSection) {
        _uiState.update { it.copy(selectedNav = section) }
    }

    fun dismissInputError() {
        _uiState.update { it.copy(inputError = null) }
    }

    fun startNewChat() {
        generationJob?.cancel()
        generationJob = null
        messagesJob?.cancel()
        messagesJob = null
        repository.saveLastSessionId(null)
        _uiState.update {
            it.copy(
                activeSessionId = null,
                messages = emptyList(),
                draftText = "",
                isBusy = false,
                streamingText = "",
                inputError = null,
                selectedNav = NavSection.ASSISTANT
            )
        }
    }

    fun selectSession(sessionId: String) {
        if (_uiState.value.activeSessionId == sessionId) return
        generationJob?.cancel()
        generationJob = null
        repository.saveLastSessionId(sessionId)
        _uiState.update {
            it.copy(
                activeSessionId = sessionId,
                isBusy = false,
                streamingText = "",
                inputError = null,
                selectedNav = NavSection.ASSISTANT
            )
        }
        observeSessionMessages(sessionId)
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            if (_uiState.value.activeSessionId == sessionId) {
                startNewChat()
            }
            repository.deleteSession(sessionId)
        }
    }

    fun postMemoryExplanation(explanationText: String) {
        viewModelScope.launch {
            val session = repository.ensureSession(
                sessionId = _uiState.value.activeSessionId,
                firstPrompt = "Context memory info"
            )
            if (_uiState.value.activeSessionId != session.id) {
                _uiState.update { it.copy(activeSessionId = session.id) }
                observeSessionMessages(session.id)
            }
            val mode = if (_uiState.value.deepMode) "deep" else "normal"
            repository.appendMessage(
                sessionId = session.id,
                role = "assistant",
                content = explanationText,
                mode = mode
            )
            _uiState.update { it.copy(selectedNav = NavSection.CONTEXT_MEMORY) }
        }
    }

    fun sendMessage() {
        val current = _uiState.value
        val trimmed = current.draftText.trim()
        if (trimmed.isEmpty()) {
            _uiState.update { it.copy(inputError = "Write a message first.") }
            return
        }
        if (trimmed.length > BananabotPrompts.MAX_MESSAGE_CHARS) {
            _uiState.update {
                it.copy(
                    inputError = "That prompt is too long. The current limit is ${BananabotPrompts.MAX_MESSAGE_CHARS} characters."
                )
            }
            return
        }
        if (current.isBusy) return

        val deepMode = current.deepMode
        val modeLabel = if (deepMode) "deep" else "normal"
        _uiState.update {
            it.copy(
                draftText = "",
                isBusy = true,
                streamingText = "",
                inputError = null,
                selectedNav = NavSection.ASSISTANT
            )
        }

        generationJob = viewModelScope.launch {
            var activeId = current.activeSessionId
            try {
                val session = repository.ensureSession(activeId, trimmed)
                if (activeId != session.id) {
                    activeId = session.id
                    _uiState.update { it.copy(activeSessionId = session.id) }
                    observeSessionMessages(session.id)
                }

                // Fetch prior history BEFORE inserting the current user turn so startChat avoids duplication.
                val priorHistory = repository.getHistoryForAi(session.id)
                repository.appendMessage(
                    sessionId = session.id,
                    role = "user",
                    content = trimmed,
                    mode = modeLabel
                )

                val result = aiEngine.streamReply(
                    historyMessages = priorHistory,
                    userMessage = trimmed,
                    deepMode = deepMode,
                    onChunk = { partial ->
                        _uiState.update { it.copy(streamingText = partial) }
                    }
                )

                repository.appendMessage(
                    sessionId = session.id,
                    role = "assistant",
                    content = result.text,
                    mode = result.thinkingLabel,
                    modelName = result.modelUsed
                )
                _uiState.update { it.copy(isBusy = false, streamingText = "") }
            } catch (e: CancellationException) {
                _uiState.update { it.copy(isBusy = false, streamingText = "") }
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Bananabot generation failed", e)
                val friendlyError = BananabotPrompts.safeErrorMessage(e)
                if (!activeId.isNullOrBlank()) {
                    repository.appendMessage(
                        sessionId = activeId,
                        role = "assistant",
                        content = friendlyError,
                        mode = modeLabel,
                        isError = true
                    )
                }
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        streamingText = "",
                        inputError = null
                    )
                }
            }
        }
    }
}
