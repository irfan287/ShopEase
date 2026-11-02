package com.shopease.app.data.remote


// The full request: the conversation, plus optional instructions for the AI
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val systemInstruction: GeminiContent? = null,
    val generationConfig: GenerationConfig? = null
)


data class GeminiContent(
    val parts: List<GeminiPart>,
    val role: String? = null
)


data class GeminiPart(
    val text: String? = null
)


data class GenerationConfig(
    val temperature: Double? = null
)




data class GeminiResponse(
    val candidates: List<GeminiCandidate>? = null
)

data class GeminiCandidate(
    val content: GeminiContent? = null,
    val finishReason: String? = null
)


fun GeminiResponse.replyText(): String? =
    candidates?.firstOrNull()?.content?.parts
        ?.mapNotNull { it.text }
        ?.joinToString("")
        ?.takeIf { it.isNotBlank() }