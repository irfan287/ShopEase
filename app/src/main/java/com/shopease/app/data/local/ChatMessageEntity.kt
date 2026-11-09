package com.shopease.app.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import com.shopease.app.data.model.SavedChatMessage
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "chat_messages", indices = [Index("userEmail")])
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userEmail: String,
    val text: String,
    val fromUser: Boolean,
    val isError: Boolean,
    val isFallback: Boolean,
    val productIds: String,    // "3,7" – simple text, so no TypeConverter is needed
    val createdAt: Long
)

@Dao
interface ChatDao {

    // Oldest first, like a chat
    @Query("SELECT * FROM chat_messages WHERE userEmail = :email ORDER BY id ASC")
    fun observeMessages(email: String): Flow<List<ChatMessageEntity>>

    @Insert
    suspend fun insert(message: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages WHERE userEmail = :email")
    suspend fun clear(email: String)

    @Query("DELETE FROM chat_messages")
    suspend fun clearAll()
}

fun ChatMessageEntity.toSavedMessage() = SavedChatMessage(
    id = id,
    text = text,
    fromUser = fromUser,
    isError = isError,
    isFallback = isFallback,
    productIds = productIds.split(",").mapNotNull { it.trim().toIntOrNull() }
)

fun SavedChatMessage.toEntity(userEmail: String) = ChatMessageEntity(
    userEmail = userEmail,
    text = text,
    fromUser = fromUser,
    isError = isError,
    isFallback = isFallback,
    productIds = productIds.joinToString(","),
    createdAt = System.currentTimeMillis()
)
