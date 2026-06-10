package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LoginScreen(
    viewModel: MainViewModel,
    onNavigateToDashboard: () -> Unit
) {
    var emailOrPhone by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf("") }

    // Check if logged in, redirect
    LaunchedEffect(viewModel.userSession) {
        viewModel.userSession.value?.let { session ->
            if (session.isLoggedIn) {
                onNavigateToDashboard()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B141A)) // Dark Charcoal background
    ) {
        // --- Radial Ambient Canvas Glow ---
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF128C7E).copy(alpha = 0.2f), Color.Transparent),
                    center = Offset(width * 0.5f, height * 0.0f),
                    radius = width * 0.9f
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- HEADER TITLE AND SUBTITLE ---
            Text(
                text = "Selamat Datang!",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Masuk menggunakan email atau nomor telepon Anda untuk terhubung ke TalkFlow.",
                fontSize = 14.sp,
                color = Color(0xFF8696A0),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp),
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(36.dp))

            // --- INPUT FIELDS ---

            // Display Name (so we can welcome them!)
            OutlinedTextField(
                value = displayName,
                onValueChange = {
                    displayName = it
                    errorMessage = ""
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("display_name_input"),
                label = { Text("Nama Lengkap", color = Color(0xFF8696A0)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Name Icon",
                        tint = Color(0xFF00A884)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF00A884),
                    unfocusedBorderColor = Color(0xFF233138),
                    focusedLabelColor = Color(0xFF00A884),
                    cursorColor = Color(0xFF00A884),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color(0xFF111B21),
                    unfocusedContainerColor = Color(0xFF111B21)
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Email or Phone Field
            OutlinedTextField(
                value = emailOrPhone,
                onValueChange = {
                    emailOrPhone = it
                    errorMessage = ""
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("username_input"),
                label = { Text("Email atau Nomor Handphone", color = Color(0xFF8696A0)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "Contact Icon",
                        tint = Color(0xFF00A884)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF00A884),
                    unfocusedBorderColor = Color(0xFF233138),
                    focusedLabelColor = Color(0xFF00A884),
                    cursorColor = Color(0xFF00A884),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color(0xFF111B21),
                    unfocusedContainerColor = Color(0xFF111B21)
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Password Field
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    errorMessage = ""
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("password_input"),
                label = { Text("Kata Sandi", color = Color(0xFF8696A0)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Lock Icon",
                        tint = Color(0xFF00A884)
                    )
                },
                trailingIcon = {
                    IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                        Icon(
                            imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (isPasswordVisible) "Sembunyikan password" else "Lihat password",
                            tint = Color(0xFF8696A0)
                        )
                    }
                },
                singleLine = true,
                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF00A884),
                    unfocusedBorderColor = Color(0xFF233138),
                    focusedLabelColor = Color(0xFF00A884),
                    cursorColor = Color(0xFF00A884),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color(0xFF111B21),
                    unfocusedContainerColor = Color(0xFF111B21)
                )
            )

            // Dynamic Error Message
            AnimatedVisibility(
                visible = errorMessage.isNotEmpty(),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Text(
                    text = errorMessage,
                    color = Color(0xFFFF5252),
                    fontSize = 13.sp,
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .fillMaxWidth(),
                    textAlign = TextAlign.Start
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- FORGOT PASSWORD ACTION ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "Lupa Kata Sandi?",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF00A884),
                    modifier = Modifier.clickable {
                        errorMessage = "Fitur Reset Password akan dikirimkan ke email Anda yang terdaftar."
                    }
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // --- SUBMIT ACTION BUTTON ---
            Button(
                onClick = {
                    if (displayName.trim().isEmpty()) {
                        errorMessage = "Nama Lengkap wajib diisi!"
                    } else if (emailOrPhone.trim().isEmpty()) {
                        errorMessage = "Email atau Nomor Handphone wajib diisi!"
                    } else if (password.trim().length < 6) {
                        errorMessage = "Kata Sandi minimal terdiri dari 6 karakter!"
                    } else {
                        // All good, process login
                        viewModel.login(emailOrPhone.trim(), displayName.trim())
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("login_button"),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF00A884),
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 0.dp)
            ) {
                Text(
                    text = "Login",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- REGISTER REDIRECT ---
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Belum punya akun?", color = Color(0xFF8696A0), fontSize = 13.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Daftar Sekarang",
                    color = Color(0xFF00A884),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        errorMessage = "Silakan isi kolom Nama & Email untuk pendaftaran langsung cepat otomatis di atas!"
                    }
                )
            }
        }
    }
}
