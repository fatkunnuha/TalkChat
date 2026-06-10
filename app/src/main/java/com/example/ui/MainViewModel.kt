package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.ChatMessage
import com.example.data.ChatSession
import com.example.data.UserSession
import com.example.network.GeminiApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val dao = db.chatDao

    private val sharedPrefs = application.getSharedPreferences("talkflow_prefs", Context.MODE_PRIVATE)

    // --- Search Queries ---
    val searchQuery = MutableStateFlow("")

    // --- Dark / Light Theme Preference ---
    private val _isDarkTheme = MutableStateFlow(sharedPrefs.getBoolean("is_dark_theme", true))
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    fun setDarkTheme(dark: Boolean) {
        _isDarkTheme.value = dark
        sharedPrefs.edit().putBoolean("is_dark_theme", dark).apply()
    }

    // --- Active Dashboard Tab ---
    private val _dashboardTab = MutableStateFlow(0) // 0: Home, 1: Search, 2: Group, 3: Profile
    val dashboardTab: StateFlow<Int> = _dashboardTab.asStateFlow()

    // --- Active Session Info ---
    private val _userSession = MutableStateFlow<UserSession?>(null)
    val userSession: StateFlow<UserSession?> = _userSession.asStateFlow()

    // --- Active Selected Room ---
    private val _activeChatId = MutableStateFlow<String?>(null)
    val activeChatId: StateFlow<String?> = _activeChatId.asStateFlow()

    // --- Chat Sessions list (Filtered or searched dynamically) ---
    val chatSessions: StateFlow<List<ChatSession>> = combine(
        dao.getAllSessions(),
        searchQuery
    ) { sessions, query ->
        if (query.isEmpty()) {
            sessions
        } else {
            sessions.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.lastMessage.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // --- Messages in current active room ---
    val chatMessages: StateFlow<List<ChatMessage>> = _activeChatId.flatMapLatest { chatId ->
        if (chatId == null) {
            flowOf(emptyList())
        } else {
            dao.getMessagesForChat(chatId)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // --- Is AI Bot replying state ---
    private val _isAiReplying = MutableStateFlow(false)
    val isAiReplying: StateFlow<Boolean> = _isAiReplying.asStateFlow()

    init {
        checkSession()
        seedDatabaseIfNeeded()
    }

    private fun checkSession() {
        val isLoggedIn = sharedPrefs.getBoolean("is_logged_in", false)
        if (isLoggedIn) {
            _userSession.value = UserSession(
                userId = sharedPrefs.getString("user_id", "user_me") ?: "user_me",
                displayName = sharedPrefs.getString("display_name", "Your Name") ?: "Your Name",
                email = sharedPrefs.getString("email", "user@example.com") ?: "user@example.com",
                phoneNumber = sharedPrefs.getString("phone", "+62 812-3456-7890") ?: "+62 812-3456-7890",
                photoURL = "",
                lastSeen = System.currentTimeMillis(),
                isLoggedIn = true
            )
        } else {
            _userSession.value = null
        }
    }

    fun setTab(index: Int) {
        _dashboardTab.value = index
    }

    fun selectChat(chatId: String?) {
        _activeChatId.value = chatId
        if (chatId != null) {
            viewModelScope.launch(Dispatchers.IO) {
                dao.clearUnreadCount(chatId)
                val currentMe = _userSession.value?.userId ?: "user_me"
                dao.markMessagesAsRead(chatId, currentMe)
            }
        }
    }

    fun login(emailOrPhone: String, name: String) {
        viewModelScope.launch {
            val generatedId = "user_" + UUID.randomUUID().toString().take(6)
            val phone = if (emailOrPhone.contains("@")) "+62 822-1000-4000" else emailOrPhone
            val email = if (emailOrPhone.contains("@")) emailOrPhone else "${name.lowercase().replace(" ", "")}@talkflow.id"

            sharedPrefs.edit()
                .putBoolean("is_logged_in", true)
                .putString("user_id", generatedId)
                .putString("display_name", name)
                .putString("email", email)
                .putString("phone", phone)
                .apply()

            _userSession.value = UserSession(
                userId = generatedId,
                displayName = name,
                email = email,
                phoneNumber = phone,
                photoURL = "",
                lastSeen = System.currentTimeMillis(),
                isLoggedIn = true
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            sharedPrefs.edit().clear().apply()
            _userSession.value = null
            _activeChatId.value = null
            // Also seed database again or we can let it be
        }
    }

    fun sendMessage(chatId: String, text: String) {
        if (text.trim().isEmpty()) return
        val currentMe = _userSession.value ?: return

        viewModelScope.launch(Dispatchers.IO) {
            val messageId = "msg_" + UUID.randomUUID().toString()
            val userMsg = ChatMessage(
                messageId = messageId,
                chatId = chatId,
                senderId = currentMe.userId,
                senderName = currentMe.displayName,
                text = text,
                timestamp = System.currentTimeMillis()
            )

            // Save our message
            dao.insertMessageAndUpdateSession(userMsg, incrementUnread = false, currentUserId = currentMe.userId)

            // Trigger automation reply simulator
            simulateReply(chatId, text)
        }
    }

    fun sendMediaMessage(chatId: String, type: String, fileUrl: String, textDesc: String = "") {
        val currentMe = _userSession.value ?: return

        viewModelScope.launch(Dispatchers.IO) {
            val messageId = "msg_media_" + UUID.randomUUID().toString()
            val mediaMsg = ChatMessage(
                messageId = messageId,
                chatId = chatId,
                senderId = currentMe.userId,
                senderName = currentMe.displayName,
                text = textDesc.ifEmpty { if (type == "video") "🎥 Kiriman Video" else "📷 Kiriman Gambar" },
                type = type,
                fileUrl = fileUrl,
                timestamp = System.currentTimeMillis()
            )

            // Save our message
            dao.insertMessageAndUpdateSession(mediaMsg, incrementUnread = false, currentUserId = currentMe.userId)

            // Trigger automation reply simulator
            simulateReply(chatId, "Berhasil menerima media Anda.")
        }
    }

    private suspend fun simulateReply(chatId: String, userMessageText: String) {
        if (chatId == "chat_gemini") {
            _isAiReplying.value = true
            // Load previous chat history to send to Gemini
            val historyList = mutableListOf<Pair<String, Boolean>>()
            val messagesSnapshot = chatMessages.value
            // Only send last 10 messages for context
            messagesSnapshot.takeLast(10).forEach { msg ->
                val isUser = msg.senderId == (_userSession.value?.userId ?: "user_me")
                historyList.add(msg.text to isUser)
            }

            // Remove last item since we pass it as primary query prompt
            if (historyList.isNotEmpty()) {
                historyList.removeAt(historyList.lastIndex)
            }

            val replyText = GeminiApiClient.chatWithGemini(userMessageText, historyList)
            _isAiReplying.value = false

            val replyMsg = ChatMessage(
                messageId = "msg_reply_" + UUID.randomUUID().toString(),
                chatId = chatId,
                senderId = "user_gemini",
                senderName = "Gemini Meta-AI",
                text = replyText,
                timestamp = System.currentTimeMillis()
            )
            dao.insertMessageAndUpdateSession(replyMsg, incrementUnread = true, currentUserId = _userSession.value?.userId ?: "user_me")

        } else {
            // Simulated human replies based on chatId
            withContext(Dispatchers.Default) {
                kotlinx.coroutines.delay(1200) // Small conversational wait
            }

            val (replySenderId, replySenderName, replyText) = when (chatId) {
                "chat_budi" -> Triple(
                    "user_budi",
                    "Budi Darmawan",
                    listOf(
                        "Mantap bro! Colek ntar malam ya, mau nongkrong santai.",
                        "Lagi sibuk bentar nih, entar ane kabarin lagi.",
                        "Siap, terima kasih infonya!",
                        "Keren bener aplikasi TalkFlow buatanmu ini!"
                    ).random()
                )
                "chat_anita" -> Triple(
                    "user_anita",
                    "Anita Wijaya",
                    listOf(
                        "Wah menarik sekali! Yuk, boleh.",
                        "Aku lagi di jalan nih, nanti aku hubungi ya.",
                        "Hehehe iya nih, seru banget.",
                        "Oke siap, ditunggu!"
                    ).random()
                )
                "chat_group_alumni" -> Triple(
                    "user_budi",
                    "Budi Darmawan",
                    listOf(
                        "Wah rame nih alumni, kapan mau adain reuni?",
                        "Setuju sama Anita!",
                        "Saya bisa hari Sabtu depan teman-teman.",
                        "Grup ini seru banget ya."
                    ).random()
                )
                else -> Triple(
                    "user_guest",
                    "Teman Chatting",
                    "Halo! Pesanmu sudah diterima dengan baik."
                )
            }

            val replyMsg = ChatMessage(
                messageId = "msg_reply_" + UUID.randomUUID().toString(),
                chatId = chatId,
                senderId = replySenderId,
                senderName = replySenderName,
                text = replyText,
                timestamp = System.currentTimeMillis()
            )
            dao.insertMessageAndUpdateSession(replyMsg, incrementUnread = true, currentUserId = _userSession.value?.userId ?: "user_me")
        }
    }

    private fun seedDatabaseIfNeeded() {
        viewModelScope.launch(Dispatchers.IO) {
            // Check if sessions are already created
            val count = dao.getSessionById("chat_gemini")
            if (count == null) {
                // Clear any leftover data
                dao.deleteAllSessions()
                dao.deleteAllMessages()

                val sessions = listOf(
                    ChatSession(
                        id = "chat_gemini",
                        name = "Gemini Meta-AI",
                        photoUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe", // Modern abstract fluid Art
                        isGroup = false,
                        lastMessage = "Halo! Saya Gemini Meta-AI asisten cerdas Anda. Kirim pesan apa saja di sini!",
                        lastMessageTime = System.currentTimeMillis() - 5000,
                        unreadCount = 1,
                        isOnline = true,
                        phoneNumber = "AI Companion"
                    ),
                    ChatSession(
                        id = "chat_budi",
                        name = "Budi Darmawan",
                        photoUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde", // Dynamic modern male avatar
                        isGroup = false,
                        lastMessage = "Oke bro, nanti kabarin kalau udah nyampe cafe ya.",
                        lastMessageTime = System.currentTimeMillis() - 3600000,
                        unreadCount = 0,
                        isOnline = false,
                        phoneNumber = "+62 813-9090-1122"
                    ),
                    ChatSession(
                        id = "chat_anita",
                        name = "Anita Wijaya",
                        photoUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330", // Professional female avatar
                        isGroup = false,
                        lastMessage = "Makasih banyak ya, resep kuenya enak lho!",
                        lastMessageTime = System.currentTimeMillis() - 7200000 * 2,
                        unreadCount = 0,
                        isOnline = true,
                        phoneNumber = "+62 821-4455-2233"
                    ),
                    ChatSession(
                        id = "chat_group_alumni",
                        name = "Alumni ITB Angkatan '18",
                        photoUrl = "https://images.unsplash.com/photo-1522071820081-009f0129c71c", // Beautiful group collaboration avatar
                        isGroup = true,
                        lastMessage = "Anita: Kak, resep bimbingannya kemarin sudah saya kirim ya.",
                        lastMessageTime = System.currentTimeMillis() - 86400000,
                        unreadCount = 0,
                        isOnline = false,
                        phoneNumber = "Group Chat - 12 Members"
                    )
                )
                dao.insertSessions(sessions)

                // Populate welcome messages
                val welcomeMessages = listOf(
                    ChatMessage(
                        messageId = "w1",
                        chatId = "chat_gemini",
                        senderId = "user_gemini",
                        senderName = "Gemini Meta-AI",
                        text = "Halo! Selamat datang di TalkFlow. Saya adalah Gemini Meta-AI yang terintegrasi secara cerdas di dalam aplikasi.",
                        timestamp = System.currentTimeMillis() - 20000,
                        isRead = false
                    ),
                    ChatMessage(
                        messageId = "w2",
                        chatId = "chat_gemini",
                        senderId = "user_gemini",
                        senderName = "Gemini Meta-AI",
                        text = "Halo! Saya Gemini Meta-AI asisten cerdas Anda. Kirim pesan apa saja di sini!",
                        timestamp = System.currentTimeMillis() - 5000,
                        isRead = false
                    ),
                    // Budi
                    ChatMessage(
                        messageId = "b1",
                        chatId = "chat_budi",
                        senderId = "user_me",
                        senderName = "Me",
                        text = "Halo bud, nanti sore nongkrong yuk?",
                        timestamp = System.currentTimeMillis() - 4000000,
                        isRead = true
                    ),
                    ChatMessage(
                        messageId = "b2",
                        chatId = "chat_budi",
                        senderId = "user_budi",
                        senderName = "Budi Darmawan",
                        text = "Oke bro, nanti kabarin kalau udah nyampe cafe ya.",
                        timestamp = System.currentTimeMillis() - 3600000,
                        isRead = true
                    ),
                    // Anita
                    ChatMessage(
                        messageId = "a1",
                        chatId = "chat_anita",
                        senderId = "user_anita",
                        senderName = "Anita Wijaya",
                        text = "Makasih banyak ya, resep kuenya enak lho!",
                        timestamp = System.currentTimeMillis() - 7200000 * 2,
                        isRead = true
                    ),
                    // Group chat
                    ChatMessage(
                        messageId = "g1",
                        chatId = "chat_group_alumni",
                        senderId = "user_budi",
                        senderName = "Budi Darmawan",
                        text = "Kirim tautan websitenya dong kak.",
                        timestamp = System.currentTimeMillis() - 86420000,
                        isRead = true
                    ),
                    ChatMessage(
                        messageId = "g2",
                        chatId = "chat_group_alumni",
                        senderId = "user_anita",
                        senderName = "Anita Wijaya",
                        text = "Kak, resep bimbingannya kemarin sudah saya kirim ya.",
                        timestamp = System.currentTimeMillis() - 86400000,
                        isRead = true
                    )
                )

                for (msg in welcomeMessages) {
                    dao.insertMessage(msg)
                }
            }
        }
    }
}
