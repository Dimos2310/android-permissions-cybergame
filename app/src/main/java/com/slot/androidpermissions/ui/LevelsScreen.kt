package com.slot.androidpermissions.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slot.androidpermissions.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelsScreen(
    language: Language,
    onBackClick: () -> Unit,
    onLevelSelect: (Int) -> Unit
) {
    val speechManager = LocalSpeechManager.current

    val speechText = remember(language) {
        val title = if (language == Language.EN) "Select Level" else "Επιλογή Επιπέδου"
        val subtitle = if (language == Language.EN) 
            "Jump directly into any scenario to test" 
        else 
            "Μετάβαση απευθείας σε οποιοδήποτε σενάριο για δοκιμή"
        "$title. $subtitle"
    }

    LaunchedEffect(speechText, speechManager.isInitialized) {
        speechManager.speak(speechText, language)
    }

    DisposableEffect(speechText) {
        onDispose {
            speechManager.stop(speechText)
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        CyberDarkBg,
                        Color(0xFF0F172A),
                        CyberDarkBg
                    )
                )
            )
    ) {
        // Grid background drawing
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridSpacing = 60f
            val gridAlpha = 0.04f
            var x = 0f
            while (x < size.width) {
                drawLine(
                    color = CyberCyan.copy(alpha = gridAlpha),
                    start = androidx.compose.ui.geometry.Offset(x, 0f),
                    end = androidx.compose.ui.geometry.Offset(x, size.height),
                    strokeWidth = 0.8f
                )
                x += gridSpacing
            }
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = CyberCyan.copy(alpha = gridAlpha),
                    start = androidx.compose.ui.geometry.Offset(0f, y),
                    end = androidx.compose.ui.geometry.Offset(size.width, y),
                    strokeWidth = 0.8f
                )
                y += gridSpacing
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(24.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .background(CyberDarkCard, RoundedCornerShape(12.dp))
                        .border(1.dp, CyberCyan.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = CyberCyan
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = if (language == Language.EN) "SELECT LEVEL" else "ΕΠΙΛΟΓΗ ΕΠΙΠΕΔΟΥ",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    ),
                    color = Color.White
                )

                Spacer(modifier = Modifier.weight(1f))

                IconButton(
                    onClick = { speechManager.toggleSound() },
                    modifier = Modifier
                        .background(CyberDarkCard, RoundedCornerShape(12.dp))
                        .border(1.dp, CyberCyan.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        imageVector = if (speechManager.isSoundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = "Toggle Sound",
                        tint = if (speechManager.isSoundEnabled) CyberCyan else CyberTextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Info bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = CyberCyan.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp)
                    ),
                color = CyberDarkCard.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (language == Language.EN) 
                        "Jump directly into any scenario to test" 
                    else 
                        "Μετάβαση απευθείας σε οποιοδήποτε σενάριο για δοκιμή",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CyberTextSecondary,
                    modifier = Modifier.padding(16.dp),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Levels Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(1),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(GameData.levels) { level ->
                    LevelCard(
                        level = level,
                        language = language,
                        onClick = { onLevelSelect(level.id) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun LevelCard(
    level: GameScene,
    language: Language,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(CyberCyan.copy(alpha = 0.4f), CyberPurple.copy(alpha = 0.1f))
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick),
        color = CyberDarkCard.copy(alpha = 0.8f),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Level ID indicator
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(CyberCyan.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                    .border(1.dp, CyberCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "%02d".format(level.id),
                    style = MaterialTheme.typography.titleMedium,
                    color = CyberCyan,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Level Text Details
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = level.title.get(language),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = if (language == Language.EN) 
                        "App: ${level.appName.get(language)} • Permission: ${level.permissionName.get(language)}"
                    else 
                        "Εφαρμογή: ${level.appName.get(language)} • Δικαίωμα: ${level.permissionName.get(language)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextSecondary
                )
            }

            // Play Icon
            Icon(
                painter = painterResource(id = android.R.drawable.ic_media_play),
                contentDescription = "Start Level",
                tint = CyberCyan.copy(alpha = 0.8f),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
