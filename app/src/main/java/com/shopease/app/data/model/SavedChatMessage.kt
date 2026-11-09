package com.shopease.app.data.model

// One saved message of the AI assistant chat
data class SavedChatMessage(
    val id: Long = 0,                       // 0 = not saved yet
    val text: String,
    val fromUser: Boolean,
    val isError: Boolean = false,
    val isFallback: Boolean = false,        // offline suggestions, not written by the AI
    val productIds: List<Int> = emptyList() // recommended products, shown as cards
)