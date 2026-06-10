package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_sessions")
data class ChatSession(
    @PrimaryKey val id: String,
    val name: String,
    val photoUrl: String,
    val isGroup: Boolean,
    val lastMessage: String,
    val lastMessageTime: Long,
    val unreadCount: Int = 0,
    val isOnline: Boolean = false,
    val phoneNumber: String = ""
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey val messageId: String,
    val chatId: String,
    val senderId: String,
    val senderName: String,
    val text: String,
    val type: String = "text", // "text", "image", "file"
    val fileUrl: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

data class UserSession(
    val userId: String,
    val displayName: String,
    val email: String,
    val phoneNumber: String,
    val photoURL: String,
    val lastSeen: Long,
    val isLoggedIn: Boolean = false
)
