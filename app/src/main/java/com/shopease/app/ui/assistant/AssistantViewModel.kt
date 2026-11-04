package com.shopease.app.ui.assistant

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shopease.app.data.model.Product
import com.shopease.app.data.repository.AiRepository
import com.shopease.app.data.repository.ChatTurn
import com.shopease.app.data.repository.EmptyAiReplyException
import com.shopease.app.data.repository.LocalRecommender
import com.shopease.app.data.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject

// One chat bubble on screen (AI bubbles can carry recommended products)
data class ChatMessage(
    val id: Long,
    val text: String,
    val fromUser: Boolean,
    val isError: Boolean = false,
    val isFallback: Boolean = false, // offline suggestions, not written by the AI
    val products: List<Product> = emptyList()
)

data class AssistantUiState(
    val messages: List<ChatMessage> = emptyList(),
    val input: String = "",
    val isThinking: Boolean = false
)

@HiltViewModel
class AssistantViewModel @Inject constructor(
    private val aiRepository: AiRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AssistantUiState())
    val uiState: StateFlow<AssistantUiState> = _uiState.asStateFlow()

    private var nextId = 0L

    // Our product catalogue, loaded once and sent to Gemini with every question
    private var catalogue: List<Product> = emptyList()

    init {
        viewModelScope.launch { loadCatalogue() }
    }

    private suspend fun loadCatalogue(): List<Product> {
        if (catalogue.isEmpty()) {
            productRepository.getProducts().onSuccess { catalogue = it }
        }
        return catalogue
    }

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

        // 2. The real conversation so far, always user -> AI -> user -> AI
        val history = buildHistory(_uiState.value.messages)

        viewModelScope.launch {
            val products = loadCatalogue()
            val reply = aiRepository.chat(history, products).fold(
                onSuccess = { answer ->
                    ChatMessage(
                        id = nextId++,
                        text = answer.text.ifBlank { "Here are some options for you:" },
                        fromUser = false,
                        // Turn the ids Gemini gave us into real products from our catalogue
                        products = answer.productIds.mapNotNull { id -> products.find { it.id == id } }
                    )
                },
                onFailure = { error -> fallbackReply(question, products, error) }
            )
            // 3. Show the reply and stop the "thinking" indicator
            _uiState.update { it.copy(messages = it.messages + reply, isThinking = false) }
        }
    }

    // Gemini needs turns in order (user, AI, user, AI...). A question the AI never answered
    // (error or offline suggestions) is left out together with its reply.
    private fun buildHistory(messages: List<ChatMessage>): List<ChatTurn> {
        val turns = mutableListOf<ChatTurn>()
        messages.forEachIndexed { index, message ->
            val next = messages.getOrNull(index + 1)
            val keep = if (message.fromUser) {
                // keep the newest question, or one that got a real AI answer
                next == null || (!next.fromUser && !next.isError && !next.isFallback)
            } else {
                !message.isError && !message.isFallback
            }
            if (keep) turns += ChatTurn(text = message.text, fromUser = message.fromUser)
        }
        return turns
    }

    // AI failed: try our own keyword search first, show an error only if nothing matches
    private fun fallbackReply(question: String, products: List<Product>, error: Throwable): ChatMessage {
        Log.w("AssistantViewModel", "AI request failed: ${error::class.simpleName} ${error.message}", error)
        val matches = LocalRecommender.recommend(question, products)
        return if (matches.isNotEmpty()) {
            ChatMessage(
                id = nextId++,
                text = "The AI assistant is unavailable right now, so here are matching products from our catalogue:",
                fromUser = false,
                isFallback = true,
                products = matches
            )
        } else {
            ChatMessage(id = nextId++, text = friendlyError(error), fromUser = false, isError = true)
        }
    }

    private fun friendlyError(error: Throwable): String = when {
        error is SocketTimeoutException -> "The assistant is taking too long to respond. Please try again."
        error is IOException -> "No internet connection. Please check your network and try again."
        error is HttpException && (error.code() == 429 || error.code() == 503) ->
            "The assistant is very busy right now. Please try again in a minute."
        error is EmptyAiReplyException -> "Sorry, I couldn't get an answer for that. Please try asking in a different way."
        else -> "Sorry, the assistant is unavailable right now. Please try again later."
    }
}
