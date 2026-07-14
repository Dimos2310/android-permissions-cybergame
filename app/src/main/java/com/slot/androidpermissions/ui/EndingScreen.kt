package com.slot.androidpermissions.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slot.androidpermissions.ui.theme.*

@Composable
fun EndingScreen(
    score: Int,
    language: Language,
    onRestartClick: () -> Unit
) {
    val totalPossible = GameData.levels.size * 20
    val scorePercentage = if (totalPossible > 0) (score.toFloat() / totalPossible.toFloat()) * 100f else 0f
    
    // Performance Evaluation
    val (title, color, icon, message) = when {
        scorePercentage >= 80f -> {
            Quadruple(
                Translatable(en = "CYBER DETECTOR: SECURE", el = "ΑΣΦΑΛΗΣ ΣΥΣΚΕΥΗ"),
                PermissionGrant,
                Icons.Default.CheckCircle,
                Translatable(
                    en = "Excellent work! Your mobile device is safe. You followed the Principle of Least Privilege and blocked all suspicious requests.",
                    el = "Εξαιρετική δουλειά! Η συσκευή σου είναι απόλυτα ασφαλής. Ακολούθησες την αρχή των ελάχιστων δικαιωμάτων και απέτρεψες όλες τις απειλές."
                )
            )
        }
        scorePercentage >= 50f -> {
            Quadruple(
                Translatable(en = "CYBER DETECTOR: WARNING", el = "ΠΡΟΕΙΔΟΠΟΙΗΣΗ ΑΣΦΑΛΕΙΑΣ"),
                PermissionWarning,
                Icons.Default.Info,
                Translatable(
                    en = "Decent effort, but you left some entry points open. The adversary managed to leak some personal data. Be more critical with permissions!",
                    el = "Καλή προσπάθεια, αλλά άφησες κάποια παράθυρα ανοιχτά. Ο Zero κατάφερε να υποκλέψει κάποια προσωπικά σου δεδομένα. Γίνε πιο καχύποπτος με τα δικαιώματα!"
                )
            )
        }
        else -> {
            Quadruple(
                Translatable(en = "SYSTEM BREACHED!", el = "ΠΑΡΑΒΙΑΣΗ ΣΥΣΤΗΜΑΤΟΣ!"),
                PermissionDeny,
                Icons.Default.Warning,
                Translatable(
                    en = "Critical error! Your system is compromised. Trojan horse applications were granted access to system overlays or accessibility API. Try again to lock it down.",
                    el = "Κρίσιμο σφάλμα! Το σύστημά σου παραβιάστηκε. Εφαρμογές trojan απέκτησαν πρόσβαση σε επικίνδυνα δικαιώματα. Ξαναπροσπάθησε για να ασφαλίσεις τη συσκευή σου."
                )
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        CyberDarkBg,
                        Color(0xFF11071D),
                        CyberDarkBg
                    )
                )
            )
    ) {
        // Futuristic background lines
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridSpacing = 80f
            val gridAlpha = 0.03f
            var x = 0f
            while (x < size.width) {
                drawLine(
                    color = color.copy(alpha = gridAlpha),
                    start = androidx.compose.ui.geometry.Offset(x, 0f),
                    end = androidx.compose.ui.geometry.Offset(x, size.height),
                    strokeWidth = 0.8f
                )
                x += gridSpacing
            }
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = color.copy(alpha = gridAlpha),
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Icon / Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title.get(language),
                    tint = color,
                    modifier = Modifier.size(80.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = title.get(language),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    ),
                    color = color,
                    textAlign = TextAlign.Center
                )
            }

            // Results Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.5.dp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(color, color.copy(alpha = 0.3f))
                        ),
                        shape = RoundedCornerShape(24.dp)
                    ),
                color = CyberDarkCard.copy(alpha = 0.9f),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (language == Language.EN) "FINAL EVALUATION" else "ΤΕΛΙΚΗ ΑΞΙΟΛΟΓΗΣΗ",
                        style = MaterialTheme.typography.labelLarge,
                        color = CyberTextSecondary,
                        letterSpacing = 2.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "$score / $totalPossible",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = message.get(language),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center,
                        lineHeight = 24.sp
                    )
                }
            }

            // Restart Button
            Button(
                onClick = onRestartClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .border(1.dp, CyberCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberDarkCard
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = if (language == Language.EN) "MAIN MENU" else "ΚΥΡΙΟ ΜΕΝΟΥ",
                    color = CyberCyan,
                    style = MaterialTheme.typography.labelLarge,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
