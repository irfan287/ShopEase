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

// Talks to Gemini. ViewModels use this, never GeminiService directly.
interface AiRepository {
    suspend fun askGemini(prompt: String): Result<String>
}

class AiRepositoryImpl @Inject constructor(
    private val geminiService: GeminiService
) : AiRepository {

    override suspend fun askGemini(prompt: String): Result<String> {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank()) {
            return Result.failure(
                IllegalStateException("Gemini API key is missing. Add GEMINI_API_KEY to local.properties.")
            )
        }
        return try {
            val request = GeminiRequest(
                contents = listOf(
                    GeminiContent(parts = listOf(GeminiPart(text = prompt)), role = "user")
                ),
                generationConfig = GenerationConfig(temperature = 0.4)
            )
            val response = geminiService.generateContent(MODEL, apiKey, request)
            val text = response.replyText()
            if (text != null) {
                Result.success(text)
            } else {
                Result.failure(IllegalStateException("Gemini returned an empty reply."))
            }
        } catch (e: CancellationException) {
            throw e // let coroutine cancellation work normally
        } catch (e: Exception) {
            Result.failure(e) // no internet, timeout, 401, 404... never crash
        }
    }

    companion object {
        // Alias that always points to the latest Gemini Flash model
        const val MODEL = "gemini-3.1-flash-lite"
    }
}
