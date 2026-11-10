package com.shopease.app.data.repository

import com.shopease.app.BuildConfig
import com.shopease.app.data.model.Product
import com.shopease.app.data.remote.GeminiContent
import com.shopease.app.data.remote.GeminiPart
import com.shopease.app.data.remote.GeminiRequest
import com.shopease.app.data.remote.GeminiService
import com.shopease.app.data.remote.GenerationConfig
import com.shopease.app.data.remote.replyText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import kotlin.math.roundToInt

// One message in a conversation, as the repository sees it
data class ChatTurn(val text: String, val fromUser: Boolean)

// The assistant's answer: text to show + ids of the products it recommended
data class AssistantReply(val text: String, val productIds: List<Int>)

// Gemini answered, but with no usable text
class EmptyAiReplyException : Exception("Gemini returned an empty reply.")

interface AiRepository {
    // One-off question (used for the AI product summary)
    suspend fun askGemini(prompt: String): Result<String>

    // AI Shopping Assistant: recent conversation + our product catalogue
    suspend fun chat(history: List<ChatTurn>, catalogue: List<Product>): Result<AssistantReply>
}

class AiRepositoryImpl @Inject constructor(
    private val geminiService: GeminiService
) : AiRepository {

    override suspend fun askGemini(prompt: String): Result<String> =
        generate(contents = listOf(userContent(prompt)), systemInstruction = null)
            .map { it.replace("**", "").trim() }

    override suspend fun chat(
        history: List<ChatTurn>,
        catalogue: List<Product>
    ): Result<AssistantReply> {
        val contents = history
            .takeLast(MAX_HISTORY)          // only the last 10 messages, to keep requests fast
            .dropWhile { !it.fromUser }     // a conversation sent to Gemini must start with the user
            .map { turn ->
                GeminiContent(
                    parts = listOf(GeminiPart(text = turn.text)),
                    role = if (turn.fromUser) "user" else "model"
                )
            }
        return generate(contents, systemInstruction = buildInstruction(catalogue))
            .map { raw -> parseAssistantReply(raw) }
    }

    // Shared code for every Gemini call: key check, request, retry, error handling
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
        val request = GeminiRequest(
            contents = contents,
            systemInstruction = systemInstruction?.let {
                GeminiContent(parts = listOf(GeminiPart(text = it)))
            },
            generationConfig = GenerationConfig(temperature = 0.4)
        )

        var lastError: Exception = IllegalStateException("Gemini request failed.")
        for (model in MODELS) {
            repeat(MAX_ATTEMPTS) { attempt ->
                try {
                    val text = geminiService.generateContent(model, apiKey, request).replyText()
                    return if (text != null) Result.success(text) else Result.failure(
                        EmptyAiReplyException()
                    )
                } catch (e: CancellationException) {
                    throw e // let coroutine cancellation work normally
                } catch (e: Exception) {
                    lastError = e
                    // No internet, wrong key, too many requests: another try or model won't help
                    if (!isRetryable(e)) return Result.failure(e)
                    if (attempt < MAX_ATTEMPTS - 1) delay(RETRY_DELAY_MS)
                }
            }
            // A slow answer: don't make the user wait for a second model too
            if (lastError is SocketTimeoutException) return Result.failure(lastError)
            // Server busy (5xx) on this model -> try the next one
        }
        return Result.failure(lastError)
    }

    // Retry only problems that may fix themselves: a slow answer or a server error.
    // No internet, a wrong key or "too many requests" won't be fixed by trying again at once.
    private fun isRetryable(e: Exception): Boolean = when (e) {
        is UnknownHostException -> false              // no internet
        is SocketTimeoutException -> true             // slow answer
        is HttpException -> e.code() >= 500           // Gemini server error (500, 503)
        is IOException -> true                        // connection dropped
        else -> false
    }

    private fun userContent(text: String) =
        GeminiContent(parts = listOf(GeminiPart(text = text)), role = "user")

    // Instructions + our real catalogue, so Gemini recommends only ShopEase products
    private fun buildInstruction(catalogue: List<Product>): String {
        if (catalogue.isEmpty()) return SHOPPING_ASSISTANT_INSTRUCTION
        val lines = catalogue.joinToString("\n") { p ->
            "${p.id} | ${p.title} | ${p.brand} | ${p.category} | ₹${p.price.roundToInt()} | ${p.rating}"
        }
        return "$SHOPPING_ASSISTANT_INSTRUCTION\n\n$CATALOGUE_RULES\n$lines"
    }

    companion object {
        // Main model first; if it is overloaded (HTTP 503), the backup model is tried
        private val MODELS = listOf("gemini-3.1-flash-lite", "gemini-2.5-flash-lite")

        private const val MAX_HISTORY = 10
        private const val MAX_ATTEMPTS = 2        // first try + one retry
        private const val RETRY_DELAY_MS = 1_000L

        private val SHOPPING_ASSISTANT_INSTRUCTION = """
            You are ShopEase Assistant, a friendly shopping assistant inside the ShopEase
            online shopping app in India. Help users find products, compare options and
            decide what to buy. Prices are in Indian rupees (₹).
            Keep answers short: at most 4 short sentences, or up to 4 lines starting with "- ".
            Use plain text only: no markdown, no asterisks, no headings.
            If a question is not about shopping or products, politely say that you can
            only help with shopping.
        """.trimIndent()

        private val CATALOGUE_RULES = """
            Only recommend products from the ShopEase catalogue below. Never mention products,
            brands, offers or prices that are not in the catalogue. If nothing fits, say so
            briefly and suggest the closest products from the catalogue.
            When you recommend products, end your answer with one extra line in exactly this
            format: [[IDS: 12, 45]] (up to 4 product ids from the catalogue).
            If you recommend no products, do not add this line.
            Catalogue (id | name | brand | category | price in ₹ | rating):
        """.trimIndent()
    }
}

private val IDS_REGEX = Regex("""\[\[IDS:\s*([\d,\s]*)\]\]""")

// Splits Gemini's raw answer into the text to show and the recommended product ids.
// Kept outside the class so it can be unit-tested easily.
fun parseAssistantReply(raw: String): AssistantReply {
    val ids = IDS_REGEX.find(raw)
        ?.groupValues?.get(1)
        ?.split(",")
        ?.mapNotNull { it.trim().toIntOrNull() }
        ?.distinct()
        ?.take(4)
        ?: emptyList()
    val text = raw.replace(IDS_REGEX, "").replace("**", "").trim()
    return AssistantReply(text = text, productIds = ids)
}
