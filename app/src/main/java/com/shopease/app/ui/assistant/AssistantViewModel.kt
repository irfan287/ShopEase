package com.shopease.app.ui.assistant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shopease.app.data.repository.AiRepository
import com.shopease.app.data.repository.ChatTurn
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject

// One chat bubble on screen
data class ChatMessage(
    val id: Long,
    val text: String,
    val fromUser: Boolean,
    val isError: Boolean = false
)

data class AssistantUiState(
    val messages: List<ChatMessage> = emptyList(),
    val input: String = "",
    val isThinking: Boolean = false
)

@HiltViewModel
class AssistantViewModel @Inject constructor(
    private val aiRepository: AiRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AssistantUiState())
    val uiState: StateFlow<AssistantUiState> = _uiState.asStateFlow()

    private var nextId = 0L

    fun onInputChange(text: String) {
        _uiState.update { it.copy(input = text) }
    }

    // Sends the typed text, or a suggestion chip's text
    fun sendMessage(text: String = _uiState.value.input) {
        val question = text.trim()
        if (question.isEmpty() || _uiState.value.isThinking) return

        // 1. Show the user's message right away and clear the input box
        val userMessage = ChatMessage(id = nextId++, text = question, fromUser = true)
        _uiState.update {
            it.copy(messages = it.messages + userMessage, input = "", isThinking = true)
        }

        // 2. Send the conversation so far (without error bubbles) to Gemini
        val history = _uiState.value.messages
            .filter { !it.isError }
            .map { ChatTurn(text = it.text, fromUser = it.fromUser) }

        viewModelScope.launch {
            val reply = aiRepository.chat(history).fold(
                onSuccess = { answer ->
                    ChatMessage(id = nextId++, text = answer, fromUser = false)
                },
                onFailure = { error ->
                    ChatMessage(id = nextId++, text = friendlyError(error), fromUser = false, isError = true)
                }
            )
            // 3. Show the reply and stop the "thinking" indicator
            _uiState.update { it.copy(messages = it.messages + reply, isThinking = false) }
        }
    }

    private fun friendlyError(error: Throwable): String = when (error) {
        is SocketTimeoutException -> "The assistant is taking too long to respond. Please try again."
        is IOException -> "No internet connection. Please check your network and try again."
        else -> "Sorry, the assistant is unavailable right now. Please try again later."
    }
}
