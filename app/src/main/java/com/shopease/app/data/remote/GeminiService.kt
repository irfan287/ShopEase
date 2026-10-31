package com.shopease.app.data.remote

import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

// Retrofit interface for the Google Gemini API
interface GeminiService {

    // POST https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent?key=...
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,      // e.g. "gemini-3.1-flash-lite"
        @Query("key") apiKey: String,      // new "AQ." keys work as a URL parameter
        @Body request: GeminiRequest       // our question as JSON
    ): GeminiResponse
}
