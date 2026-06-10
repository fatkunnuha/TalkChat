package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Message
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.ChatSession
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateToChat: (String) -> Unit,
    onLogout: () -> Unit
) {
    val activeTab by viewModel.dashboardTab.collectAsState()
    val rawSessions by viewModel.chatSessions.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val userMe by viewModel.userSession.collectAsState()
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()

    var showMenu by remember { mutableStateOf(false) }
    var inlineSearchActive by remember { mutableStateOf(false) }

    // Check if logout occurred
    if (userMe == null) {
        onLogout()
    }

    // Filter sessions depending on active tab
    val sessions = when (activeTab) {
        2 -> rawSessions.filter { it.isGroup } // Groups Tab
        else -> rawSessions // All Chats Tab (Home / Search)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            // Header Apps: Fixed/Sticky on top
            val headerBg = if (isDarkTheme) Color(0xFF111B21) else Color(0xFF008069)
            val headerBorder = if (isDarkTheme) Color(0xFF202C33) else Color(0xFF006B56)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBg) // WhatsApp Dynamic Header
                    .statusBarsPadding()
                    .border(width = 0.5.dp, color = headerBorder)
            ) {
                if (inlineSearchActive || activeTab == 1) {
                    // Search bar active view
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.searchQuery.value = it },
                            placeholder = { Text("Cari obrolan atau pesan...", color = Color(0xFF8696A0), fontSize = 14.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("search_input"),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search Icon",
                                    tint = Color(0xFF00A884)
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Clear",
                                            tint = Color(0xFF8696A0)
                                        )
                                    }
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFF202C33),
                                unfocusedContainerColor = Color(0xFF202C33),
                                focusedBorderColor = Color(0xFF00A884),
                                unfocusedBorderColor = Color.Transparent,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Batal",
                            color = Color(0xFF00A884),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clickable {
                                    inlineSearchActive = false
                                    viewModel.searchQuery.value = ""
                                    if (activeTab == 1) {
                                        viewModel.setTab(0) // Switch back to Chats
                                    }
                                }
                                .padding(8.dp)
                        )
                    }
                } else {
                    // Standard brand top bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TalkFlow",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )

                        // Action Buttons (Search & Options)
                        IconButton(onClick = {
                            inlineSearchActive = true
                            viewModel.setTab(1) // Redirect to Search state
                        }) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Pencarian",
                                tint = Color(0xFF8696A0)
                            )
                        }

                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Opsi Lainnya",
                                    tint = Color(0xFF8696A0)
                                )
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false },
                                modifier = Modifier.background(Color(0xFF202C33))
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Setelan Akun", color = Color.White) },
                                    onClick = {
                                        showMenu = false
                                        viewModel.setTab(3) // Go to profile
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Bersihkan Obrolan", color = Color.White) },
                                    onClick = { showMenu = false }
                                )
                                DropdownMenuItem(
                                    text = { Text("Log Keluar", color = Color(0xFFFF5252)) },
                                    onClick = {
                                        showMenu = false
                                        viewModel.logout()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            // Bottom navigation with a beautiful dynamic bar
            val bottomBg = if (isDarkTheme) Color(0xFF111B21) else Color.White
            val bottomBorder = if (isDarkTheme) Color(0xFF202C33) else Color(0xFFE9EDEF)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bottomBg)
                    .navigationBarsPadding()
                    .border(width = 0.5.dp, color = bottomBorder)
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Home/Chats
                BottomTabItem(
                    title = "Chat",
                    isSelected = activeTab == 0,
                    activeIcon = Icons.Filled.Message,
                    inactiveIcon = Icons.Outlined.Message,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.setTab(0) }
                )

                // Search focus
                BottomTabItem(
                    title = "Cari",
                    isSelected = activeTab == 1,
                    activeIcon = Icons.Filled.Search,
                    inactiveIcon = Icons.Outlined.Search,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        viewModel.setTab(1)
                        inlineSearchActive = true
                    }
                )

                // Group filter
                BottomTabItem(
                    title = "Grup",
                    isSelected = activeTab == 2,
                    activeIcon = Icons.Filled.Groups,
                    inactiveIcon = Icons.Outlined.Groups,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.setTab(2) }
                )

                // Profile / Settings
                BottomTabItem(
                    title = "Saya",
                    isSelected = activeTab == 3,
                    activeIcon = Icons.Outlined.Person,
                    inactiveIcon = Icons.Outlined.Person,
                    badgeCount = 0,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.setTab(3) }
                )
            }
        },
        floatingActionButton = {
            if (activeTab == 0) {
                FloatingActionButton(
                    onClick = {
                        // Quick click to Gemini Meta-AI room chat helper as a primary action
                        onNavigateToChat("chat_gemini")
                    },
                    containerColor = Color(0xFF00A884),
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.testTag("new_chat_fab")
                ) {
                    Icon(imageVector = Icons.Default.Message, contentDescription = "Chat Baru")
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                0, 1, 2 -> {
                    // Chat list presentation page
                    if (sessions.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Icon(
                                    imageVector = if (activeTab == 2) Icons.Default.Groups else Icons.Default.Search,
                                    contentDescription = "Empty State Icon",
                                    tint = Color(0xFF202C33),
                                    modifier = Modifier.size(72.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = if (searchQuery.isNotEmpty()) "Hasil pencarian tidak ditemukan" else if (activeTab == 2) "Belum ada Grup Chat yang aktif" else "Belum ada obrolan aktif",
                                    color = Color(0xFF8696A0),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(sessions) { session ->
                                ChatListTile(
                                    session = session,
                                    onClick = {
                                        viewModel.selectChat(session.id)
                                        onNavigateToChat(session.id)
                                    }
                                )
                            }
                        }
                    }
                }
                3 -> {
                    // Profile/Settings Page
                    ProfileScreenContent(
                        user = userMe,
                        isDarkTheme = isDarkTheme,
                        onThemeToggle = { viewModel.setDarkTheme(it) },
                        onLogoutClick = { viewModel.logout() }
                    )
                }
            }
        }
    }
}

@Composable
fun BottomTabItem(
    title: String,
    isSelected: Boolean,
    activeIcon: androidx.compose.ui.graphics.vector.ImageVector,
    inactiveIcon: androidx.compose.ui.graphics.vector.ImageVector,
    badgeCount: Int = 0,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (badgeCount > 0) {
            BadgedBox(badge = { Badge(containerColor = Color(0xFF25D366)) { Text(badgeCount.toString(), color = Color.Black) } }) {
                Icon(
                    imageVector = if (isSelected) activeIcon else inactiveIcon,
                    contentDescription = title,
                    tint = if (isSelected) Color(0xFF00A884) else Color(0xFF8696A0),
                    modifier = Modifier.size(24.dp)
                )
            }
        } else {
            Icon(
                imageVector = if (isSelected) activeIcon else inactiveIcon,
                contentDescription = title,
                tint = if (isSelected) Color(0xFF00A884) else Color(0xFF8696A0),
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = title,
            fontSize = 11.sp,
            color = if (isSelected) Color(0xFF00A884) else Color(0xFF8696A0),
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun ChatListTile(
    session: ChatSession,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // --- Avatar section with fallback initials ---
        Box(modifier = Modifier.size(54.dp)) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(session.photoUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = "Profile Picture",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Color(0xFF202C33)),
                contentScale = ContentScale.Crop,
                error = null
            )
            // Initial Fallback Circle
            if (session.photoUrl.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(Color(0xFF00A884).copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = session.name.take(1).uppercase(),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00A884),
                        fontSize = 18.sp
                    )
                }
            }

            // Green online ring indicator
            if (session.isOnline) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF00A884))
                        .border(2.dp, Color(0xFF0B141A), CircleShape)
                        .align(Alignment.BottomEnd)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        // --- Name and Last Message text content ---
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = session.name,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = session.lastMessage,
                fontSize = 14.sp,
                color = if (session.unreadCount > 0) Color(0xFFE9EDEF) else Color(0xFF8696A0),
                fontWeight = if (session.unreadCount > 0) FontWeight.Medium else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // --- Time, unread message count badge, status tickers ---
        Column(
            horizontalAlignment = Alignment.End
        ) {
            // Time ticker
            Text(
                text = formatTime(session.lastMessageTime),
                fontSize = 12.sp,
                color = if (session.unreadCount > 0) Color(0xFF00A884) else Color(0xFF8696A0)
            )
            Spacer(modifier = Modifier.height(6.dp))

            if (session.unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF00A884)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = session.unreadCount.toString(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0B141A)
                    )
                }
            } else {
                // Double read ticks
                Icon(
                    imageVector = Icons.Default.DoneAll,
                    contentDescription = "Read Status",
                    tint = if (session.id == "chat_gemini") Color(0xFF8696A0) else Color(0xFF53BDEB),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun ProfileScreenContent(
    user: com.example.data.UserSession?,
    isDarkTheme: Boolean,
    onThemeToggle: (Boolean) -> Unit,
    onLogoutClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        // Large user Avatar representation
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(Color(0xFF00A884).copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = (user?.displayName ?: "Me").take(1).uppercase(),
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00A884)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Display Name
        Text(
            text = user?.displayName ?: "Your Name",
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (isDarkTheme) Color.White else Color(0xFF111B21)
        )
        Text(
            text = "Aktif • Online",
            fontSize = 14.sp,
            color = Color(0xFF00A884),
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        val cardBg = if (isDarkTheme) Color(0xFF111B21) else Color.White
        val cardBorder = if (isDarkTheme) Color.Transparent else Color(0xFFE9EDEF)

        // Account Details Block
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardBg, RoundedCornerShape(16.dp))
                .border(1.dp, cardBorder, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            ProfileDetailItem(
                icon = Icons.Default.Phone,
                label = "Telepon",
                value = user?.phoneNumber ?: "+62 812-3456-7890",
                isDarkTheme = isDarkTheme
            )
            Spacer(modifier = Modifier.height(12.dp))
            ProfileDetailItem(
                icon = Icons.Default.Info,
                label = "Email / User ID",
                value = user?.email ?: "user@talkflow.id",
                isDarkTheme = isDarkTheme
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tema Card Block
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardBg, RoundedCornerShape(16.dp))
                .border(1.dp, cardBorder, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Default.Brightness4 else Icons.Default.Brightness7,
                    contentDescription = "Pilihan Tema",
                    tint = Color(0xFF00A884),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tema Aplikasi",
                        fontSize = 14.sp,
                        color = if (isDarkTheme) Color.White else Color(0xFF111B21),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isDarkTheme) "Mode Gelap (Aktif)" else "Mode Cerah (Aktif)",
                        fontSize = 12.sp,
                        color = Color(0xFF8696A0)
                    )
                }
                Switch(
                    checked = isDarkTheme,
                    onCheckedChange = onThemeToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF00A884),
                        checkedTrackColor = Color(0xFF00A884).copy(alpha = 0.5f),
                        uncheckedThumbColor = Color(0xFF8696A0),
                        uncheckedTrackColor = Color(0xFF202C33)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Log out button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFFF5252).copy(alpha = 0.15f))
                .clickable(onClick = onLogoutClick)
                .padding(vertical = 16.dp, horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.ExitToApp,
                contentDescription = "Logout icon",
                tint = Color(0xFFFF5252),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Keluar dari Akun",
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFF5252),
                fontSize = 15.sp,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun ProfileDetailItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    isDarkTheme: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = Color(0xFF8696A0),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = label, fontSize = 12.sp, color = Color(0xFF8696A0))
            Text(
                text = value,
                fontSize = 15.sp,
                color = if (isDarkTheme) Color.White else Color(0xFF111B21),
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

fun formatTime(timestamp: Long): String {
    val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
