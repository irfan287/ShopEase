package com.shopease.app.data.repository

import com.shopease.app.data.local.ChatDao
import com.shopease.app.data.local.SessionManager
import com.shopease.app.data.local.toEntity
import com.shopease.app.data.local.toSavedMessage
import com.shopease.app.data.model.SavedChatMessage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

interface ChatRepository {
    val messages: Flow<List<SavedChatMessage>>   // the logged-in user's chat, oldest first
    suspend fun add(message: SavedChatMessage)
    suspend fun clear()
}

class ChatRepositoryImpl @Inject constructor(
    private val chatDao: ChatDao,
    private val sessionManager: SessionManager
) : ChatRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override val messages: Flow<List<SavedChatMessage>> =
        sessionManager.currentUser.flatMapLatest { user ->
            if (user == null) {
                flowOf(emptyList())
            } else {
                chatDao.observeMessages(user.email).map { list -> list.map { it.toSavedMessage() } }
            }
        }

    override suspend fun add(message: SavedChatMessage) {
        val email = currentEmail() ?: return
        chatDao.insert(message.toEntity(email))
    }

    override suspend fun clear() {
        val email = currentEmail() ?: return
        chatDao.clear(email)
    }

    private suspend fun currentEmail(): String? = sessionManager.currentUser.first()?.email
}