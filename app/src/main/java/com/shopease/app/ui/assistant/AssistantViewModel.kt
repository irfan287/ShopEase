package com.shopease.app.ui.assistant

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shopease.app.data.model.Product
import com.shopease.app.data.model.SavedChatMessage
import com.shopease.app.data.repository.AiRepository
import com.shopease.app.data.repository.ChatRepository
import com.shopease.app.data.repository.ChatTurn
import com.shopease.app.data.repository.EmptyAiReplyException
import com.shopease.app.data.repository.LocalRecommender
import com.shopease.app.data.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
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
    val isFallback: Boolean = false,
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
    private val productRepository: ProductRepository,
    private val chatRepository: ChatRepository
) : ViewModel() {

    // Our product catalogue, loaded once and sent to Gemini with every question
    private val catalogue = MutableStateFlow<List<Product>>(emptyList())
    private val input = MutableStateFlow("")
    private val isThinking = MutableStateFlow(false)

    // Saved chat (Room) + catalogue + typing state -> one screen state.
    // Saved product ids become real products once the catalogue is loaded.
    val uiState: StateFlow<AssistantUiState> = combine(
        chatRepository.messages, catalogue, input, isThinking
    ) { saved, products, text, thinking ->
        val byId = products.associateBy { it.id }
        AssistantUiState(
            messages = saved.map { m ->
                ChatMessage(
                    id = m.id,
                    text = m.text,
                    fromUser = m.fromUser,
                    isError = m.isError,
                    isFallback = m.isFallback,
                    products = m.productIds.mapNotNull { byId[it] }
                )
            },
            input = text,
            isThinking = thinking
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AssistantUiState())

    init {
        viewModelScope.launch { loadCatalogue() }
    }

    private suspend fun loadCatalogue(): List<Product> {
        if (catalogue.value.isEmpty()) {
            productRepository.getProducts().onSuccess { catalogue.value = it }
        }
        return catalogue.value
    }

    fun onInputChange(text: String) {
        input.value = text
    }

    // Sends the typed text, or a suggestion chip's text
    fun sendMessage(text: String = input.value) {
        val question = text.trim()
        if (question.isEmpty() || isThinking.value) return

        input.value = ""
        isThinking.value = true
        viewModelScope.launch {
            try {
                // 1. Save the user's question (it appears on screen through the Room Flow)
                chatRepository.add(SavedChatMessage(text = question, fromUser = true))

                // 2. Send the real conversation so far to Gemini
                val products = loadCatalogue()
                val history = buildHistory(chatRepository.messages.first())

                // 3. Save the AI answer, or offline suggestions / a friendly error
                aiRepository.chat(history, products).fold(
                    onSuccess = { answer ->
                        chatRepository.add(
                            SavedChatMessage(
                                text = answer.text.ifBlank { "Here are some options for you:" },
                                fromUser = false,
                                productIds = answer.productIds.filter { id -> products.any { it.id == id } }
                            )
                        )
                    },
                    onFailure = { error ->
                        chatRepository.add(
                            fallbackReply(
                                question,
                                products,
                                error
                            )
                        )
                    }
                )
            } finally {
                isThinking.value = false
            }
        }
    }

    fun clearChat() {
        viewModelScope.launch { chatRepository.clear() }
    }

    // Gemini needs turns in order (user, AI, user, AI...). A question the AI never answered
    // (error or offline suggestions) is left out together with its reply.
    private fun buildHistory(messages: List<SavedChatMessage>): List<ChatTurn> {
        val turns = mutableListOf<ChatTurn>()
        messages.forEachIndexed { index, message ->
            val next = messages.getOrNull(index + 1)
            val keep = if (message.fromUser) {
                next == null || (!next.fromUser && !next.isError && !next.isFallback)
            } else {
                !message.isError && !message.isFallback
            }
            if (keep) turns += ChatTurn(text = message.text, fromUser = message.fromUser)
        }
        return turns
    }

    // AI failed: try our own keyword search first, show an error only if nothing matches
    private fun fallbackReply(
        question: String,
        products: List<Product>,
        error: Throwable
    ): SavedChatMessage {
        Log.w(
            "AssistantViewModel",
            "AI request failed: ${error::class.simpleName} ${error.message}",
            error
        )
        val matches = LocalRecommender.recommend(question, products)
        return if (matches.isNotEmpty()) {
            SavedChatMessage(
                text = "The AI assistant is unavailable right now, so here are matching products from our catalogue:",
                fromUser = false,
                isFallback = true,
                productIds = matches.map { it.id }
            )
        } else {
            SavedChatMessage(text = friendlyError(error), fromUser = false, isError = true)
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
