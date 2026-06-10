package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.ChatMessage
import com.example.data.ChatSession
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Predefined Category Emojis Data List
private val EmojiCategories = listOf(
    "Ekspresi" to listOf(
        "😀", "😃", "😄", "😁", "😆", "😅", "😂", "🤣", "😊", "😇", "🙂", "🙃", "😉", "😌", "😍", "🥰", 
        "😘", "😗", "😙", "😚", "😋", "😛", "😝", "😜", "🤪", "🤨", "🧐", "🤓", "😎", "🥸", "🤩", "🥳", 
        "😏", "😒", "😞", "😔", "😟", "😕", "🙁", "☹️", "😣", "😖", "😫", "😩", "🥺", "😢", "😭", "😤"
    ),
    "Gestur" to listOf(
        "👋", "🤚", "🖐️", "✋", "🖖", "👌", "🤌", "🤏", "✌️", "🤞", "🫰", "🤟", "🤘", "🤙", "👈", "👉", 
        "👆", "🖕", "👇", "☝️", "👍", "👎", "✊", "👊", "🤛", "🤜", "👏", "🙌", "👐", "🤲", "🤝", "🙏"
    ),
    "Simbol" to listOf(
        "❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍", "🤎", "💔", "❤️‍🔥", "❤️‍🩹", "❣️", "💕", "💞", "💓", 
        "💗", "💖", "💘", "💝", "💟", "☮️", "✝️", "☪️", "🕉️", "☸️", "✡️", "🔯", "🕎", "☯️", "☦️"
    )
)

// Predefined Simulated Gallery Stock Photo Assets
private val GalleryStockPhotos = listOf(
    "https://images.unsplash.com/photo-1541963463532-d68292c34b19" to "Buku & Secangkir Kopi",
    "https://images.unsplash.com/photo-1506744038136-46273834b3fb" to "Pemandangan Lembah",
    "https://images.unsplash.com/photo-1472214222541-d510753a49fa" to "Padang Rumput Hijau",
    "https://images.unsplash.com/photo-1513836279014-a89f7a76ae86" to "Hutan Hijau Teduh",
    "https://images.unsplash.com/photo-1447752875215-b2761acb3c5d" to "Jembatan Kayu Alam",
    "https://images.unsplash.com/photo-1501854140801-50d01698950b" to "Pegunungan Es Indah"
)

// Predefined Simulated Gallery Stock Video Assets
private val GalleryStockVideos = listOf(
    "https://images.unsplash.com/photo-1518020382113-a7e8fc38eac9" to ("Video Kucing Lucu" to 45),
    "https://images.unsplash.com/photo-1513836279014-a89f7a76ae86" to ("Keindahan Alam Hutan" to 60),
    "https://images.unsplash.com/photo-1447752875215-b2761acb3c5d" to ("Perjalanan Kereta Api" to 75)
)

@Composable
fun ChatRoomScreen(
    chatId: String,
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val rawSessions by viewModel.chatSessions.collectAsState()
    val messages by viewModel.chatMessages.collectAsState()
    val isAiReplying by viewModel.isAiReplying.collectAsState()
    val userMe by viewModel.userSession.collectAsState()
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()

    val session = rawSessions.find { it.id == chatId }
    var inputText by remember { mutableStateOf("") }
    
    // UI Panels toggle states
    var showEmojiPicker by remember { mutableStateOf(false) }
    var showMediaPicker by remember { mutableStateOf(false) }
    
    // Video Trimming workflow state
    var activeVideoToTrim by remember { mutableStateOf<Triple<String, String, Int>?>(null) } // (url, label, srcDurationSec)

    val listState = rememberLazyListState()

    // Automatically scroll to latest message when loading or receiving new message
    LaunchedEffect(messages.size, isAiReplying) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    // Set selected active chat in VM
    LaunchedEffect(chatId) {
        viewModel.selectChat(chatId)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (session != null) {
                val headerBg = if (isDarkTheme) Color(0xFF111B21) else Color(0xFF008069)
                val headerBorder = if (isDarkTheme) Color(0xFF202C33) else Color(0xFF006B56)
                ChatRoomHeader(
                    session = session,
                    isDarkTheme = isDarkTheme,
                    headerBg = headerBg,
                    headerBorder = headerBorder,
                    isAiReplying = isAiReplying,
                    onBackClick = onNavigateBack
                )
            }
        },
        bottomBar = {
            Column(modifier = Modifier.background(Color.Transparent)) {
                // Main Typing Input Bar
                ChatRoomInputBar(
                    text = inputText,
                    isDarkTheme = isDarkTheme,
                    showEmojiPicker = showEmojiPicker,
                    onEmojiToggle = {
                        showEmojiPicker = !showEmojiPicker
                        if (showEmojiPicker) {
                            showMediaPicker = false // close media drawer
                        }
                    },
                    onAttachClick = {
                        showMediaPicker = true
                        showEmojiPicker = false // close emoji drawer
                    },
                    onTextChange = { inputText = it },
                    onSendClick = {
                        if (inputText.trim().isNotEmpty()) {
                            viewModel.sendMessage(chatId, inputText.trim())
                            inputText = ""
                            showEmojiPicker = false
                        }
                    }
                )

                // 1. Emoji Complete Drawer Panel View
                AnimatedVisibility(
                    visible = showEmojiPicker,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    EmojiDrawerPanel(
                        isDarkTheme = isDarkTheme,
                        onEmojiSelected = { emoji ->
                            inputText += emoji
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Chat Room body area is scrollable while header stays fixed on position!
            if (messages.isEmpty() && !isAiReplying) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum ada pesan. Mulai obrolan sekarang!",
                        color = Color(0xFF8696A0),
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    items(messages) { message ->
                        val isMe = message.senderId == (userMe?.userId ?: "user_me")
                        ChatBubbleItem(
                            message = message, 
                            isMe = isMe,
                            isDarkTheme = isDarkTheme
                        )
                    }

                    // Simulated "Thinking" view for AI
                    if (isAiReplying) {
                        item {
                            AiTypingBubble(isDarkTheme = isDarkTheme)
                        }
                    }
                }
            }

            // 2. Media Upload Dialog (Pilih Multi-Gambar & Video)
            if (showMediaPicker) {
                MediaAttachmentDialog(
                    isDarkTheme = isDarkTheme,
                    onDismiss = { showMediaPicker = false },
                    onSendImages = { imagesList ->
                        imagesList.forEach { imgUrl ->
                            viewModel.sendMediaMessage(
                                chatId = chatId,
                                type = "image",
                                fileUrl = imgUrl,
                                textDesc = "📷 Gambar dari galeri"
                            )
                        }
                        showMediaPicker = false
                    },
                    onSelectVideo = { videoUrl, videoName, durationSec ->
                        showMediaPicker = false
                        // Launch trimming editor!
                        activeVideoToTrim = Triple(videoUrl, videoName, durationSec)
                    }
                )
            }

            // 3. Interactive Video Editor Trimming Modal (Maks 30 Detik Rule)
            activeVideoToTrim?.let { videoInfo ->
                VideoTrimDialog(
                    videoUrl = videoInfo.first,
                    videoName = videoInfo.second,
                    sourceDurationSec = videoInfo.third,
                    isDarkTheme = isDarkTheme,
                    onDismiss = { activeVideoToTrim = null },
                    onTrimCompleted = { finalStartSec, finalEndSec ->
                        val duration = (finalEndSec - finalStartSec).toInt()
                        viewModel.sendMediaMessage(
                            chatId = chatId,
                            type = "video",
                            fileUrl = videoInfo.first,
                            textDesc = "🎥 Video (${duration}s) - Dipotong dari [${finalStartSec.toInt()}s - ${finalEndSec.toInt()}s]"
                        )
                        activeVideoToTrim = null
                    }
                )
            }
        }
    }
}

@Composable
fun ChatRoomHeader(
    session: ChatSession,
    isDarkTheme: Boolean,
    headerBg: Color,
    headerBorder: Color,
    isAiReplying: Boolean,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(headerBg)
            .statusBarsPadding()
            .border(0.5.dp, headerBorder)
            .padding(horizontal = 4.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Kembali obrolan",
                tint = Color.White
            )
        }

        // Contact Avatar
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color(0xFF202C33))
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(session.photoUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = "Contact Picture",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                error = null
            )
            if (session.photoUrl.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF00A884).copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = session.name.take(1).uppercase(),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00A884),
                        fontSize = 15.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Name and Online subtext
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = session.name,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color.White
            )
            Text(
                text = if (isAiReplying && session.id == "chat_gemini") "Sedang berpikir..." else if (session.isOnline) "Aktif • Online" else "Offline",
                fontSize = 12.sp,
                color = if (isAiReplying && session.id == "chat_gemini") Color(0xFF00E676) else if (session.isOnline) Color(0xFF00E676) else Color(0xFF8696A0),
                fontWeight = if (isAiReplying || session.isOnline) FontWeight.Bold else FontWeight.Normal
            )
        }

        // Call Action and Video Action
        IconButton(onClick = {}) {
            Icon(imageVector = Icons.Default.Videocam, contentDescription = "Panggilan Video", tint = Color.White)
        }
        IconButton(onClick = {}) {
            Icon(imageVector = Icons.Default.Phone, contentDescription = "Telepon", tint = Color.White)
        }
    }
}

@Composable
fun ChatBubbleItem(
    message: ChatMessage, 
    isMe: Boolean,
    isDarkTheme: Boolean
) {
    val bubbleBg = if (isMe) {
        if (isDarkTheme) Color(0xFF005C4B) else Color(0xFFE1FFC7)
    } else {
        if (isDarkTheme) Color(0xFF202C33) else Color.White
    }

    val bubbleBorder = if (isDarkTheme) Color.Transparent else Color(0xFFE9EDEF)
    val textColor = if (isDarkTheme) Color.White else Color(0xFF111B21)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 285.dp)
                .background(
                    color = bubbleBg,
                    shape = if (isMe) {
                        RoundedCornerShape(12.dp, 1.dp, 12.dp, 12.dp)
                    } else {
                        RoundedCornerShape(1.dp, 12.dp, 12.dp, 12.dp)
                    }
                )
                .border(
                    width = if (isDarkTheme) 0.dp else 1.dp, 
                    color = bubbleBorder, 
                    shape = if (isMe) RoundedCornerShape(12.dp, 1.dp, 12.dp, 12.dp) else RoundedCornerShape(1.dp, 12.dp, 12.dp, 12.dp)
                )
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // Group Chat Name subtitle
            if (!isMe && message.senderId != "user_gemini") {
                Text(
                    text = message.senderName,
                    color = Color(0xFF53BDEB),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }

            // Display Photo Attachments
            if (message.type == "image" && !message.fileUrl.isNullOrEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .padding(bottom = 6.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(message.fileUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Gambar terkirim",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            // Display Video Attachments
            if (message.type == "video" && !message.fileUrl.isNullOrEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black)
                        .padding(bottom = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(message.fileUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Video Poster frame",
                        modifier = Modifier.fillMaxSize().background(Color.DarkGray).clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                    // Visual play circle overlay
                    Icon(
                        imageVector = Icons.Default.PlayCircle,
                        contentDescription = "Mainkan Video",
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(54.dp)
                    )
                }
            }

            // Message text body
            Text(
                text = message.text,
                fontSize = 14.sp,
                color = textColor,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Time and Checkmark Row
            Row(
                modifier = Modifier.align(Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatTime(message.timestamp),
                    fontSize = 10.sp,
                    color = Color(0xFF8696A0)
                )
                if (isMe) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.DoneAll,
                        contentDescription = "Status Terbaca",
                        tint = Color(0xFF53BDEB),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AiTypingBubble(isDarkTheme: Boolean) {
    val bubbleBg = if (isDarkTheme) Color(0xFF202C33) else Color.White
    val borderCol = if (isDarkTheme) Color.Transparent else Color(0xFFE9EDEF)
    val textCol = if (isDarkTheme) Color(0xFF8696A0) else Color(0xFF4A4A4A)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        Row(
            modifier = Modifier
                .background(bubbleBg, RoundedCornerShape(1.dp, 12.dp, 12.dp, 12.dp))
                .border(width = if (isDarkTheme) 0.dp else 1.dp, color = borderCol, shape = RoundedCornerShape(1.dp, 12.dp, 12.dp, 12.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(
                color = Color(0xFF00A884),
                strokeWidth = 2.dp,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Gemini sedang mengetik...",
                color = textCol,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun ChatRoomInputBar(
    text: String,
    isDarkTheme: Boolean,
    showEmojiPicker: Boolean,
    onEmojiToggle: () -> Unit,
    onAttachClick: () -> Unit,
    onTextChange: (String) -> Unit,
    onSendClick: () -> Unit
) {
    val barBg = if (isDarkTheme) Color(0xFF0B141A) else Color(0xFFF0F2F5)
    val inputBg = if (isDarkTheme) Color(0xFF1F2C34) else Color.White
    val itemTint = if (isDarkTheme) Color(0xFF8696A0) else Color(0xFF54656F)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(barBg)
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Text entry layout
        Row(
            modifier = Modifier
                .weight(1f)
                .background(inputBg, RoundedCornerShape(25.dp))
                .border(
                    width = if (isDarkTheme) 0.dp else 1.dp, 
                    color = if (isDarkTheme) Color.Transparent else Color(0xFFE9EDEF), 
                    shape = RoundedCornerShape(25.dp)
                )
                .padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Smile Icon Button to Toggle Emojis Drawer
            IconButton(onClick = onEmojiToggle) {
                Icon(
                    imageVector = Icons.Default.EmojiEmotions, 
                    contentDescription = "Pilih emoji", 
                    tint = if (showEmojiPicker) Color(0xFF00A884) else itemTint
                )
            }

            OutlinedTextField(
                value = text,
                onValueChange = onTextChange,
                placeholder = { Text("Ketik pesan di sini...", color = Color(0xFF8696A0), fontSize = 15.sp) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field"),
                singleLine = false,
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = if (isDarkTheme) Color.White else Color(0xFF111B21),
                    unfocusedTextColor = if (isDarkTheme) Color.White else Color(0xFF111B21)
                )
            )

            // Dynamic Plus Attachment click representation
            IconButton(onClick = onAttachClick) {
                Icon(
                    imageVector = Icons.Default.AttachFile, 
                    contentDescription = "Lampiran media", 
                    tint = itemTint
                )
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Send bubble circular button wrapper
        IconButton(
            onClick = onSendClick,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color(0xFF00A884))
                .testTag("send_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = "Kirim pesan",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

// 1. Unified Emoji Complete Drawer Panel Composable
@Composable
fun EmojiDrawerPanel(
    isDarkTheme: Boolean,
    onEmojiSelected: (String) -> Unit
) {
    var activeCategoryIndex by remember { mutableStateOf(0) }
    val panelBg = if (isDarkTheme) Color(0xFF1F2C34) else Color(0xFFF0F2F5)
    val tabSelectedCol = Color(0xFF00A884)
    val tabUnselectedCol = if (isDarkTheme) Color(0xFF8696A0) else Color(0xFF54656F)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp)
            .background(panelBg)
            .border(width = 0.5.dp, color = if (isDarkTheme) Color(0xFF202C33) else Color(0xFFE9EDEF))
    ) {
        // Tab Headers Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isDarkTheme) Color(0xFF111B21) else Color.White)
        ) {
            EmojiCategories.forEachIndexed { idx, pair ->
                val title = pair.first
                val isSel = activeCategoryIndex == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { activeCategoryIndex = idx }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        fontSize = 13.sp,
                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSel) tabSelectedCol else tabUnselectedCol
                    )
                }
            }
        }

        // Active Category Emojis Grid
        val activeEmojisList = EmojiCategories[activeCategoryIndex].second
        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(activeEmojisList) { emoji ->
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clickable { onEmojiSelected(emoji) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = emoji,
                        fontSize = 26.sp
                    )
                }
            }
        }
    }
}

// 2. Media Attachment Dialog View (Image & Video Selective Grid)
@Composable
fun MediaAttachmentDialog(
    isDarkTheme: Boolean,
    onDismiss: () -> Unit,
    onSendImages: (List<String>) -> Unit,
    onSelectVideo: (String, String, Int) -> Unit
) {
    var selectionTab by remember { mutableStateOf(0) } // 0: Foto, 1: Video
    var selectedPhotoUrls by remember { mutableStateOf(setOf<String>()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(450.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDarkTheme) Color(0xFF1F2C34) else Color.White
            )
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header of selection tab bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isDarkTheme) Color(0xFF111B21) else Color(0xFFF0F2F5))
                        .padding(vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectionTab = 0 }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "📸 Foto Galeri",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectionTab == 0) Color(0xFF00A884) else Color(0xFF8696A0)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectionTab = 1 }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🎥 Galeri Video",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectionTab == 1) Color(0xFF00A884) else Color(0xFF8696A0)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(12.dp)
                ) {
                    if (selectionTab == 0) {
                        // PHOTOS SELECTION GRID
                        Column(modifier = Modifier.fillMaxSize()) {
                            Text(
                                text = "Pilih Satu atau Banyak Foto:",
                                color = if (isDarkTheme) Color.White else Color(0xFF111B21),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(3),
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(GalleryStockPhotos) { pair ->
                                    val imgUrl = pair.first
                                    val isChosen = selectedPhotoUrls.contains(imgUrl)
                                    Box(
                                        modifier = Modifier
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                selectedPhotoUrls = if (isChosen) {
                                                    selectedPhotoUrls - imgUrl
                                                } else {
                                                    selectedPhotoUrls + imgUrl
                                                }
                                            }
                                    ) {
                                        AsyncImage(
                                            model = ImageRequest.Builder(LocalContext.current)
                                                .data(imgUrl)
                                                .crossfade(true)
                                                .build(),
                                            contentDescription = pair.second,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                        // Selected frame checkmark
                                        if (isChosen) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(Color.Black.copy(alpha = 0.45f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Dipilih",
                                                    tint = Color(0xFF25D366),
                                                    modifier = Modifier.size(32.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = { onSendImages(selectedPhotoUrls.toList()) },
                                enabled = selectedPhotoUrls.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A884)),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = if (selectedPhotoUrls.isEmpty()) "Pilih minimal 1 gambar" else "Kirim ${selectedPhotoUrls.size} Gambar Terpilih",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else {
                        // VIDEOS SELECTION GRID
                        Column(modifier = Modifier.fillMaxSize()) {
                            Text(
                                text = "Pilih Video untuk diedit/dipotong (Durasi maksimal 30s):",
                                color = if (isDarkTheme) Color.White else Color(0xFF111B21),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(GalleryStockVideos) { triple ->
                                    val videoUrl = triple.first
                                    val title = triple.second.first
                                    val duration = triple.second.second
                                    Box(
                                        modifier = Modifier
                                            .height(100.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.DarkGray)
                                            .clickable {
                                                onSelectVideo(videoUrl, title, duration)
                                            }
                                    ) {
                                        // Custom video representations
                                        AsyncImage(
                                            model = ImageRequest.Builder(LocalContext.current)
                                                .data(videoUrl)
                                                .crossfade(true)
                                                .build(),
                                            contentDescription = title,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color.Black.copy(alpha = 0.35f)),
                                            contentAlignment = Alignment.BottomStart
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(6.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.PlayCircle,
                                                    contentDescription = "Video",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Text(
                                                    text = "${duration}s",
                                                    color = Color.White,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier
                                                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = title,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .background(Color.Black.copy(alpha = 0.6f))
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Close footer
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End).padding(end = 12.dp, bottom = 12.dp)
                ) {
                    Text("Tutup Batal", color = Color(0xFFFF5252), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// 3. Complete Video Trimming Modal View (Maximum 30s criteria enforcement)
@Composable
fun VideoTrimDialog(
    videoUrl: String,
    videoName: String,
    sourceDurationSec: Int,
    isDarkTheme: Boolean,
    onDismiss: () -> Unit,
    onTrimCompleted: (Float, Float) -> Unit
) {
    // Trim ranges
    var trimStart by remember { mutableStateOf(0f) }
    var trimEnd by remember { mutableStateOf(if (sourceDurationSec < 30) sourceDurationSec.toFloat() else 30f) }

    val trimDuration = trimEnd - trimStart
    val isTrimInvalid = trimDuration > 30f

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDarkTheme) Color(0xFF1F2C34) else Color.White
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Edit & Potong Video",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkTheme) Color.White else Color(0xFF111B21),
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = videoName,
                    fontSize = 13.sp,
                    color = Color(0xFF00A884),
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Simulated timeline card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(videoUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Poster",
                        modifier = Modifier.fillMaxSize().background(Color.DarkGray),
                        contentScale = ContentScale.Crop
                    )
                    // Visual timeline border highlights
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .border(2.dp, Color(0xFF00A884), RoundedCornerShape(12.dp))
                    )
                    // Timeline duration stamps
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.5f))
                            .padding(8.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Asli: ${sourceDurationSec}s", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                            Text("Ketentuan: Maks 30s", color = Color(0xFF25D366), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Icon(
                            imageVector = Icons.Default.PlayCircle,
                            contentDescription = "Play",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp).align(Alignment.CenterHorizontally)
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Mulai: ${trimStart.toInt()}s", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Text("Selesai: ${trimEnd.toInt()}s", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Left Slider (Start Trim Cut)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Mulai:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color.LightGray else Color.DarkGray,
                        modifier = Modifier.width(54.dp)
                    )
                    Slider(
                        value = trimStart,
                        onValueChange = {
                            trimStart = it
                            if (trimStart >= trimEnd) {
                                trimEnd = (trimStart + 1f).coerceAtMost(sourceDurationSec.toFloat())
                            }
                        },
                        valueRange = 0f..sourceDurationSec.toFloat(),
                        colors = SliderDefaults.colors(
                            activeTrackColor = Color(0xFF00A884),
                            thumbColor = Color(0xFF00A884)
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${trimStart.toInt()}s",
                        fontSize = 13.sp,
                        color = if (isDarkTheme) Color.White else Color(0xFF111B21),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(36.dp),
                        textAlign = TextAlign.End
                    )
                }

                // Right Slider (End Trim Cut)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Selesai:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color.LightGray else Color.DarkGray,
                        modifier = Modifier.width(54.dp)
                    )
                    Slider(
                        value = trimEnd,
                        onValueChange = {
                            trimEnd = it
                            if (trimEnd <= trimStart) {
                                trimStart = (trimEnd - 1f).coerceAtLeast(0f)
                            }
                        },
                        valueRange = 0f..sourceDurationSec.toFloat(),
                        colors = SliderDefaults.colors(
                            activeTrackColor = Color(0xFF00A884),
                            thumbColor = Color(0xFF00A884)
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${trimEnd.toInt()}s",
                        fontSize = 13.sp,
                        color = if (isDarkTheme) Color.White else Color(0xFF111B21),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(36.dp),
                        textAlign = TextAlign.End
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Durasi Information & Alerts
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isTrimInvalid) Color(0xFFFF5252).copy(alpha = 0.1f) 
                            else Color(0xFF00A884).copy(alpha = 0.1f)
                        )
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isTrimInvalid) {
                            "⚠️ Durasi terpilih (${trimDuration.toInt()}s) Melebihi Batas 30 Detik!"
                        } else {
                            "Durasi potong sesuai ketentuan: ${trimDuration.toInt()} detik"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isTrimInvalid) Color(0xFFFF5252) else Color(0xFF00A884)
                    )
                }

                // Quick Autocrop utility if invalid
                if (isTrimInvalid) {
                    TextButton(
                        onClick = {
                            trimEnd = (trimStart + 30f).coerceAtMost(sourceDurationSec.toFloat())
                        },
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text("Potong Otomatis Jadi 30s", color = Color(0xFF00A884), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Actions Button footer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Batal", color = Color(0xFFFF5252))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onTrimCompleted(trimStart, trimEnd) },
                        enabled = !isTrimInvalid,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A884)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Potong & Kirim", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
