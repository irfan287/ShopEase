package com.shopease.app.data.repository

import com.shopease.app.BuildConfig
import com.shopease.app.data.remote.GeminiContent
import com.shopease.app.data.remote.GeminiPart
import com.shopease.app.data.remote.GeminiRequest
import com.shopease.app.data.remote.GeminiService
import com.shopease.app.data.remote.GenerationConfig
import com.shopease.app.data.remote.replyText
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

// One message in a conversation, as the repository sees it
data class ChatTurn(val text: String, val fromUser: Boolean)

interface AiRepository {
    // One-off question (used later, e.g. for product summaries)
    suspend fun askGemini(prompt: String): Result<String>

    // AI Shopping Assistant: sends the recent conversation so follow-up questions work
    suspend fun chat(history: List<ChatTurn>): Result<String>
}

class AiRepositoryImpl @Inject constructor(
    private val geminiService: GeminiService
) : AiRepository {

    override suspend fun askGemini(prompt: String): Result<String> =
        generate(contents = listOf(userContent(prompt)), systemInstruction = null)

    override suspend fun chat(history: List<ChatTurn>): Result<String> {
        val contents = history
            .takeLast(MAX_HISTORY)          // only the last 10 messages, to keep requests fast
            .dropWhile { !it.fromUser }     // a conversation sent to Gemini must start with the user
            .map { turn ->
                GeminiContent(
                    parts = listOf(GeminiPart(text = turn.text)),
                    role = if (turn.fromUser) "user" else "model"
                )
            }
        return generate(contents, systemInstruction = SHOPPING_ASSISTANT_INSTRUCTION)
    }

    // Shared code for every Gemini call: key check, request, error handling
    private suspend fun generate(
        contents: List<GeminiContent>,
        systemInstruction: String?
    ): Result<String> {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank()) {
            return Result.failure(
                IllegalStateException("Gemini API key is missing. Add GEMINI_API_KEY to local.properties.")
            )
        }
        return try {
            val request = GeminiRequest(
                contents = contents,
                systemInstruction = systemInstruction?.let {
                    GeminiContent(parts = listOf(GeminiPart(text = it)))
                },
                generationConfig = GenerationConfig(temperature = 0.4)
            )
            val text = geminiService.generateContent(MODEL, apiKey, request).replyText()
            if (text != null) {
                Result.success(cleanText(text))
            } else {
                Result.failure(IllegalStateException("Gemini returned an empty reply."))
            }
        } catch (e: CancellationException) {
            throw e // let coroutine cancellation work normally
        } catch (e: Exception) {
            Result.failure(e) // no internet, timeout, server error... never crash
        }
    }

    private fun userContent(text: String) =
        GeminiContent(parts = listOf(GeminiPart(text = text)), role = "user")

    // Safety net: remove markdown bold markers if the model still sends them
    private fun cleanText(text: String) = text.replace("**", "").trim()

    companion object {
        // Stable, fast Gemini model (checked with the models list on 31/10/2026)
        const val MODEL = "gemini-3.1-flash-lite"

        private const val MAX_HISTORY = 10

        private val SHOPPING_ASSISTANT_INSTRUCTION = """
            You are ShopEase Assistant, a friendly shopping assistant inside the ShopEase
            online shopping app in India. Help users find products, compare options and
            decide what to buy. Prices are in Indian rupees (₹).
            Keep answers short: at most 4 short sentences, or up to 4 lines starting with "- ".
            Use plain text only: no markdown, no asterisks, no headings.
            If a question is not about shopping or products, politely say that you can
            only help with shopping.
        """.trimIndent()
    }
}
