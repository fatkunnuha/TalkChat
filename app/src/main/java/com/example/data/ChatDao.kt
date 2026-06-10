package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_sessions ORDER BY lastMessageTime DESC")
    fun getAllSessions(): Flow<List<ChatSession>>

    @Query("SELECT * FROM chat_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getSessionById(sessionId: String): ChatSession?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ChatSession)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<ChatSession>)

    @Query("SELECT * FROM chat_messages WHERE chatId = :chatId ORDER BY timestamp ASC")
    fun getMessagesForChat(chatId: String): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage)

    @Query("UPDATE chat_sessions SET lastMessage = :text, lastMessageTime = :timestamp, unreadCount = unreadCount + :unreadIncrement WHERE id = :chatId")
    suspend fun updateSessionLastMessage(chatId: String, text: String, timestamp: Long, unreadIncrement: Int)

    @Query("UPDATE chat_sessions SET unreadCount = 0 WHERE id = :chatId")
    suspend fun clearUnreadCount(chatId: String)

    @Query("UPDATE chat_messages SET isRead = 1 WHERE chatId = :chatId AND senderId != :currentUserId")
    suspend fun markMessagesAsRead(chatId: String, currentUserId: String)

    @Query("SELECT * FROM chat_sessions WHERE name LIKE '%' || :query || '%' OR lastMessage LIKE '%' || :query || '%'")
    fun searchSessions(query: String): Flow<List<ChatSession>>

    @Query("DELETE FROM chat_messages")
    suspend fun deleteAllMessages()

    @Query("DELETE FROM chat_sessions")
    suspend fun deleteAllSessions()

    @Transaction
    suspend fun insertMessageAndUpdateSession(message: ChatMessage, incrementUnread: Boolean, currentUserId: String) {
        insertMessage(message)
        val session = getSessionById(message.chatId)
        if (session != null) {
            val inc = if (incrementUnread && message.senderId != currentUserId) 1 else 0
            updateSessionLastMessage(message.chatId, message.text, message.timestamp, inc)
        }
    }
}
