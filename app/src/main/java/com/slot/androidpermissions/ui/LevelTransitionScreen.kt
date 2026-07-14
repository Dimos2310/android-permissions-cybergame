package com.slot.androidpermissions.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slot.androidpermissions.ui.theme.*
import kotlin.math.ceil

@Composable
fun LevelTransitionScreen(
    completedLevelId: Int,
    nextLevelId: Int,
    nextLevelTitle: String,
    currentScore: Int,
    language: Language,
    onStartNextLevel: () -> Unit
) {
    val progressAnim = remember { Animatable(1f) }
    
    LaunchedEffect(Unit) {
        progressAnim.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 3000, easing = LinearEasing)
        )
        onStartNextLevel()
    }

    val secondsRemaining = remember(progressAnim.value) {
        ceil(progressAnim.value * 3).toInt().coerceIn(1, 3)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberDarkBg),
        contentAlignment = Alignment.Center
    ) {
        // High-tech matrix grid background overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = Color.Black.copy(alpha = 0.15f),
                    start = androidx.compose.ui.geometry.Offset(0f, y),
                    end = androidx.compose.ui.geometry.Offset(size.width, y),
                    strokeWidth = 1.5f
                )
                y += 8f
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            // Achievement Icon
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Completed",
                tint = PermissionGrant,
                modifier = Modifier
                    .size(80.dp)
                    .border(3.dp, PermissionGrant.copy(alpha = 0.2f), CircleShape)
                    .padding(8.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Glowing Level Completed Banner
            Text(
                text = if (language == Language.EN) {
                    "LEVEL $completedLevelId COMPLETED!"
                } else {
                    "ΤΟ ΕΠΙΠΕΔΟ $completedLevelId ΟΛΟΚΛΗΡΩΘΗΚΕ!"
                },
                color = PermissionGrant,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Score Banner
            Text(
                text = if (language == Language.EN) {
                    "CUMULATIVE SCORE: $currentScore"
                } else {
                    "ΣΥΝΟΛΙΚΟ ΣΚΟΡ: $currentScore"
                },
                color = Color.White,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Medium
                )
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Next Level Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(listOf(CyberCyan, CyberPurple)),
                        shape = RoundedCornerShape(16.dp)
                    ),
                color = CyberDarkCard.copy(alpha = 0.85f),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (language == Language.EN) "NEXT CHALLENGE" else "ΕΠΟΜΕΝΗ ΔΟΚΙΜΑΣΙΑ",
                        color = CyberCyan,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                            fontSize = 14.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = nextLevelTitle,
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Circular Countdown Loader
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(90.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Track circle
                    drawCircle(
                        color = Color.White.copy(alpha = 0.05f),
                        style = Stroke(width = 6.dp.toPx())
                    )
                    // Animated Arc loader
                    drawArc(
                        color = CyberPurple,
                        startAngle = -90f,
                        sweepAngle = progressAnim.value * 360f,
                        useCenter = false,
                        style = Stroke(width = 6.dp.toPx())
                    )
                }
                
                // Count text inside the loader
                Text(
                    text = "$secondsRemaining",
                    color = CyberPurple,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Manual Start Button
            Button(
                onClick = onStartNextLevel,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberCyan
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = if (language == Language.EN) "START NEXT LEVEL" else "ΕΝΑΡΞΗ ΕΠΟΜΕΝΟΥ ΕΠΙΠΕΔΟΥ",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    fontSize = 17.sp
                )
            }
        }
    }
}
