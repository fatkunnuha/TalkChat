package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun OnboardingScreen(onNavigateToLogin: () -> Unit) {
    var animateIn by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        animateIn = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B141A)) // Elite dark charcoal base
    ) {
        // --- Ambient Background Glow and Fluid Shapes ---
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Top-Right deep emerald glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF00A884).copy(alpha = 0.25f), Color.Transparent),
                    center = Offset(width * 0.85f, height * 0.15f),
                    radius = width * 0.7f
                )
            )

            // Bottom-Left deep teal glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF128C7E).copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(width * 0.15f, height * 0.85f),
                    radius = width * 0.8f
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(28.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- HEADER BRANDING ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Fluent Chat Icon Badge
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF00E676), Color(0xFF00A884))
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(22.dp)) {
                        drawCircle(color = Color.White, radius = 22f)
                        drawCircle(color = Color(0xFF00A884), radius = 14f)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "TalkFlow",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 0.5.sp
                )
            }

            // --- DECORATIVE INTERACTIVE ILLUSTRATION ---
            AnimatedVisibility(
                visible = animateIn,
                enter = fadeIn() + slideInVertically(initialOffsetY = { 80 })
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(vertical = 32.dp)
                ) {
                    // Floating geometric circle layers
                    Box(
                        modifier = Modifier.size(240.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Large outer ring
                            drawCircle(
                                color = Color(0xFF00A884).copy(alpha = 0.15f),
                                radius = size.minDimension / 2,
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                            )
                            // Medium inner solid circle
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFF111B21), Color(0xFF00A884).copy(alpha = 0.12f))
                                ),
                                radius = size.minDimension / 2.8f
                            )
                            // Elegant Accent Dots
                            drawCircle(
                                color = Color(0xFF00E676),
                                radius = 8f,
                                center = Offset(size.width * 0.28f, size.height * 0.28f)
                            )
                            drawCircle(
                                color = Color(0xFF00A884),
                                radius = 12f,
                                center = Offset(size.width * 0.78f, size.height * 0.72f)
                            )
                        }

                        // Superimposed Text Mock Chats
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Start)
                                    .background(Color(0xFF202C33), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text("Halo! Apa kabar?", color = Color.White, fontSize = 13.sp)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .background(Color(0xFF005C4B), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text("Luar biasa baik! 🚀", color = Color.White, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            // --- INTUITIVE TEXT & CORE CALL TO ACTION ---
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Berkomunikasi Tanpa Batas\nDengan Keamanan Maksimal",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    lineHeight = 30.sp
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Nikmati pengalaman kirim pesan instan gratis, cepat, real-time dengan asisten AI Gemini internal kapan saja.",
                    fontSize = 14.sp,
                    color = Color(0xFF8696A0),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp),
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(34.dp))

                // Feature Indicators
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(24.dp, 6.dp).background(Color(0xFF00A884), RoundedCornerShape(100.dp)))
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(modifier = Modifier.size(6.dp).background(Color(0xFF202C33), CircleShape))
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(modifier = Modifier.size(6.dp).background(Color(0xFF202C33), CircleShape))
                }

                Spacer(modifier = Modifier.height(36.dp))

                Button(
                    onClick = onNavigateToLogin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("get_started_button"),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00A884),
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp, pressedElevation = 0.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Mulai Sekarang",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Selanjutnya",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
