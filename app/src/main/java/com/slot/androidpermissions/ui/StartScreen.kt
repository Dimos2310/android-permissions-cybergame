package com.slot.androidpermissions.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slot.androidpermissions.R
import com.slot.androidpermissions.ui.theme.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun StartScreen(
    language: Language,
    onLanguageChange: (Language) -> Unit,
    onStartGame: () -> Unit,
    onLevelsClick: () -> Unit = {},
    onLabClick: () -> Unit = {}
) {
    val speechManager = LocalSpeechManager.current

    LaunchedEffect(Unit) {
        speechManager.stop()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "bgAnim")

    // Floating particles animation
    val particleOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particles"
    )

    // Glow pulse for the start button
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    // Title shimmer effect
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )

    // Shield breathing
    val shieldScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shield"
    )

    // Character subtle float
    val characterFloat by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "charFloat"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF050810),
                        Color(0xFF0A0E1A),
                        Color(0xFF0D1B2A),
                        Color(0xFF0A0E1A)
                    )
                )
            )
    ) {
        // Animated particle background
        CyberParticles(particleOffset)

        // Scan line effect overlay
        ScanLineEffect()

        // Main content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar with language switch
            TopBar(language, onLanguageChange)

            Spacer(modifier = Modifier.weight(0.5f))

            // Shield icon with glow
            ShieldIcon(shieldScale, glowAlpha)

            Spacer(modifier = Modifier.height(16.dp))

            // Game Title
            GameTitle(shimmerOffset, language)

            val subtitle = Strings.get("app_subtitle", language)
            if (subtitle.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                // Subtitle
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = CyberCyan.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    letterSpacing = 3.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tagline
            Text(
                text = Strings.get("tagline", language),
                style = MaterialTheme.typography.bodyLarge,
                color = CyberTextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.weight(0.3f))

            // Character image
            Image(
                painter = painterResource(id = R.drawable.guide_neutral),
                contentDescription = "Guide character",
                modifier = Modifier
                    .height(200.dp)
                    .graphicsLayer {
                        translationY = -characterFloat
                    },
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.weight(0.3f))

            // Start Button
            StartButton(
                text = Strings.get("start_button", language),
                glowAlpha = glowAlpha,
                onClick = onStartGame
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Secondary button for Levels
            SecondaryButton(
                text = Strings.get("levels", language),
                onClick = onLevelsClick
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Secondary button for the real, technical Permissions Lab
            SecondaryButton(
                text = if (language == Language.EN) "PERMISSIONS LAB" else "ΕΡΓΑΣΤΗΡΙΟ ΔΙΚΑΙΩΜΑΤΩΝ",
                onClick = onLabClick
            )

            Spacer(modifier = Modifier.weight(0.3f))

            // Footer
            Text(
                text = Strings.get("version", language),
                style = MaterialTheme.typography.bodySmall,
                color = CyberTextMuted,
                textAlign = TextAlign.Center
            )
            val dept = Strings.get("dept", language)
            if (dept.isNotEmpty()) {
                Text(
                    text = dept,
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextMuted.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TopBar(
    language: Language,
    onLanguageChange: (Language) -> Unit
) {
    val speechManager = LocalSpeechManager.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Sound toggle button
        IconButton(
            onClick = { speechManager.toggleSound() },
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = CyberDarkCard.copy(alpha = 0.7f),
                contentColor = if (speechManager.isSoundEnabled) CyberCyan else CyberTextMuted
            ),
            modifier = Modifier
                .clip(CircleShape)
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(CyberCyan.copy(alpha = 0.3f), CyberPurple.copy(alpha = 0.3f))
                    ),
                    shape = CircleShape
                )
        ) {
            Icon(
                imageVector = if (speechManager.isSoundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                contentDescription = "Toggle Sound"
            )
        }

        // Language switch
        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(CyberCyan.copy(alpha = 0.3f), CyberPurple.copy(alpha = 0.3f))
                    ),
                    shape = RoundedCornerShape(20.dp)
                ),
            color = CyberDarkCard.copy(alpha = 0.7f),
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(
                modifier = Modifier.padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LanguageChip(
                    flag = Language.EN.flag,
                    label = "EN",
                    isSelected = language == Language.EN,
                    onClick = { onLanguageChange(Language.EN) }
                )
                Spacer(modifier = Modifier.width(2.dp))
                LanguageChip(
                    flag = Language.EL.flag,
                    label = "EL",
                    isSelected = language == Language.EL,
                    onClick = { onLanguageChange(Language.EL) }
                )
            }
        }
    }
}

@Composable
private fun LanguageChip(
    flag: String,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = if (isSelected) CyberCyan.copy(alpha = 0.15f) else Color.Transparent,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = flag,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (isSelected) CyberCyan else CyberTextMuted,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun ShieldIcon(scale: Float, glowAlpha: Float) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(90.dp)
    ) {
        // Glow behind shield
        Canvas(
            modifier = Modifier
                .size(90.dp)
                .alpha(glowAlpha * 0.3f)
                .scale(scale)
        ) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CyberCyan.copy(alpha = 0.4f), Color.Transparent),
                    radius = size.minDimension / 1.5f
                )
            )
        }

        // Shield shape drawn with canvas
        Canvas(
            modifier = Modifier
                .size(60.dp)
                .scale(scale)
        ) {
            val w = size.width
            val h = size.height
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(w / 2, 0f)
                lineTo(w, h * 0.25f)
                lineTo(w, h * 0.6f)
                quadraticBezierTo(w, h * 0.85f, w / 2, h)
                quadraticBezierTo(0f, h * 0.85f, 0f, h * 0.6f)
                lineTo(0f, h * 0.25f)
                close()
            }
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(CyberCyan, CyberBlue, CyberPurpleDark)
                )
            )
            // Inner shield
            val innerPath = androidx.compose.ui.graphics.Path().apply {
                val inset = 6f
                moveTo(w / 2, inset)
                lineTo(w - inset, h * 0.25f + inset * 0.3f)
                lineTo(w - inset, h * 0.58f)
                quadraticBezierTo(w - inset, h * 0.82f, w / 2, h - inset)
                quadraticBezierTo(inset, h * 0.82f, inset, h * 0.58f)
                lineTo(inset, h * 0.25f + inset * 0.3f)
                close()
            }
            drawPath(
                path = innerPath,
                color = CyberDarkBg.copy(alpha = 0.6f)
            )
            // Lock symbol (simplified)
            val lockW = w * 0.25f
            val lockH = h * 0.2f
            val lockX = (w - lockW) / 2
            val lockY = h * 0.42f
            // Lock body
            drawRoundRect(
                color = CyberCyan,
                topLeft = Offset(lockX, lockY),
                size = androidx.compose.ui.geometry.Size(lockW, lockH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f)
            )
            // Lock shackle
            drawArc(
                color = CyberCyan,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(lockX + lockW * 0.15f, lockY - lockH * 0.7f),
                size = androidx.compose.ui.geometry.Size(lockW * 0.7f, lockH * 0.9f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
            )
        }
    }
}

@Composable
private fun GameTitle(shimmerOffset: Float, language: Language) {
    Text(
        text = Strings.get("app_title", language),
        style = MaterialTheme.typography.displayLarge.copy(
            shadow = Shadow(
                color = CyberCyan.copy(alpha = 0.5f),
                offset = Offset(0f, 0f),
                blurRadius = 20f
            ),
            brush = Brush.linearGradient(
                colors = listOf(
                    CyberCyan,
                    Color.White,
                    CyberCyan,
                    CyberPurple,
                    CyberCyan
                ),
                start = Offset(shimmerOffset * 500f, 0f),
                end = Offset(shimmerOffset * 500f + 300f, 0f)
            )
        ),
        textAlign = TextAlign.Center,
        lineHeight = 44.sp
    )
}

@Composable
private fun StartButton(
    text: String,
    glowAlpha: Float,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val buttonScale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.75f),
        label = "buttonScale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp)
    ) {
        // Glow effect behind button
        Box(
            modifier = Modifier
                .matchParentSize()
                .alpha(glowAlpha * 0.4f)
                .blur(20.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(CyberCyan.copy(alpha = 0.3f), CyberPurple.copy(alpha = 0.3f))
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
        )

        Button(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .scale(buttonScale),
            interactionSource = interactionSource,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent
            ),
            contentPadding = PaddingValues(0.dp),
            border = null
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                CyberCyan.copy(alpha = 0.9f),
                                CyberBlue,
                                CyberPurpleDark
                            )
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                CyberCyan.copy(alpha = 0.6f),
                                CyberPurple.copy(alpha = 0.6f)
                            )
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    letterSpacing = 3.sp
                )
            }
        }
    }
}

@Composable
private fun SecondaryButton(
    text: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
            brush = Brush.horizontalGradient(
                colors = listOf(CyberTextMuted.copy(alpha = 0.3f), CyberCyan.copy(alpha = 0.2f))
            )
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = CyberTextSecondary
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            letterSpacing = 1.sp
        )
    }
}

@Composable
private fun CyberParticles(animOffset: Float) {
    val particles = remember {
        List(30) {
            CyberParticle(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                size = Random.nextFloat() * 3f + 1f,
                speed = Random.nextFloat() * 0.5f + 0.2f,
                alpha = Random.nextFloat() * 0.4f + 0.1f,
                color = if (Random.nextBoolean()) CyberCyan else CyberPurple
            )
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        particles.forEach { particle ->
            val x = particle.x * size.width
            val yOffset = (animOffset * particle.speed) % size.height
            val y = (particle.y * size.height + yOffset) % size.height

            drawCircle(
                color = particle.color.copy(alpha = particle.alpha),
                radius = particle.size,
                center = Offset(x, y)
            )
        }

        // Grid lines (subtle)
        val gridAlpha = 0.03f
        val gridSpacing = 50f
        var gx = 0f
        while (gx < size.width) {
            drawLine(
                color = CyberCyan.copy(alpha = gridAlpha),
                start = Offset(gx, 0f),
                end = Offset(gx, size.height),
                strokeWidth = 0.5f
            )
            gx += gridSpacing
        }
        var gy = 0f
        while (gy < size.height) {
            drawLine(
                color = CyberCyan.copy(alpha = gridAlpha),
                start = Offset(0f, gy),
                end = Offset(size.width, gy),
                strokeWidth = 0.5f
            )
            gy += gridSpacing
        }
    }
}

@Composable
private fun ScanLineEffect() {
    val infiniteTransition = rememberInfiniteTransition(label = "scanLine")
    val scanY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scanY"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        // Moving scan line
        val y = scanY * size.height
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    CyberCyan.copy(alpha = 0.08f),
                    CyberCyan.copy(alpha = 0.15f),
                    CyberCyan.copy(alpha = 0.08f),
                    Color.Transparent
                )
            ),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 2f
        )

        // Static scan lines (CRT effect)
        var ly = 0f
        while (ly < size.height) {
            drawLine(
                color = Color.Black.copy(alpha = 0.05f),
                start = Offset(0f, ly),
                end = Offset(size.width, ly),
                strokeWidth = 1f
            )
            ly += 3f
        }
    }
}

private data class CyberParticle(
    val x: Float,
    val y: Float,
    val size: Float,
    val speed: Float,
    val alpha: Float,
    val color: Color
)
