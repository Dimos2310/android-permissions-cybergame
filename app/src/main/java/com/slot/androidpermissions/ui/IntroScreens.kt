package com.slot.androidpermissions.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slot.androidpermissions.R
import com.slot.androidpermissions.ui.theme.*

@Composable
fun DisclaimerScreen(
    language: Language,
    onConfirm: () -> Unit
) {
    val contentText = remember(language) {
        if (language == Language.EN) {
            "This application is developed solely for educational and training purposes.\n\n" +
            "Any application permissions requested, popups shown, or threats simulated within this game are completely simulated and sandboxed.\n\n" +
            "No real settings on your physical device will be altered, and no personal data is collected or transmitted."
        } else {
            "Αυτή η εφαρμογή έχει αναπτυχθεί αποκλειστικά για εκπαιδευτικούς σκοπούς.\n\n" +
            "Όλες οι αιτήσεις δικαιωμάτων, τα μηνύματα συστήματος και οι απειλές που παρουσιάζονται είναι πλήρως εικονικά.\n\n" +
            "Καμία πραγματική ρύθμιση της συσκευής σας δεν θα αλλάξει και κανένα προσωπικό δεδομένο δεν συλλέγεται ή μεταδίδεται."
        }
    }

    val titleText = remember(language) {
        if (language == Language.EN) "SYSTEM DISCLAIMER" else "ΣΗΜΑΝΤΙΚΗ ΕΝΗΜΕΡΩΣΗ"
    }

    val speechText = remember(titleText, contentText) {
        "$titleText. $contentText".replace('\n', ' ')
    }

    val speechManager = LocalSpeechManager.current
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
                    colors = listOf(CyberDarkBg, Color(0xFF1E0F0F), CyberDarkBg) // Subtle warning red tone
                )
            )
    ) {
        // Subtle background grid
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridSpacing = 70f
            val gridAlpha = 0.03f
            var x = 0f
            while (x < size.width) {
                drawLine(
                    color = PermissionDeny.copy(alpha = gridAlpha),
                    start = androidx.compose.ui.geometry.Offset(x, 0f),
                    end = androidx.compose.ui.geometry.Offset(x, size.height),
                    strokeWidth = 0.8f
                )
                x += gridSpacing
            }
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = PermissionDeny.copy(alpha = gridAlpha),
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

            // Warning Icon and Title
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Warning",
                    tint = PermissionWarning,
                    modifier = Modifier.size(72.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                val highlightedTitle = rememberHighlightedText(
                    text = titleText,
                    speechText = speechText,
                    rangeOffset = 0
                )
                Text(
                    text = highlightedTitle,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    ),
                    color = Color.White
                )
            }

            // Disclaimer Content Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = PermissionWarning.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(24.dp)
                    ),
                color = CyberDarkCard.copy(alpha = 0.9f),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val highlightedText = rememberHighlightedText(
                        text = contentText,
                        speechText = speechText,
                        rangeOffset = titleText.length + 2
                    )
                    Text(
                        text = highlightedText,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 21.sp,
                            lineHeight = 28.sp
                        ),
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Action Button
            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .border(1.dp, PermissionWarning.copy(alpha = 0.6f), RoundedCornerShape(16.dp)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberDarkCard
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = if (language == Language.EN) "I UNDERSTAND & CONTINUE" else "ΚΑΤΑΝΟΩ & ΣΥΝΕΧΕΙΑ",
                    color = PermissionWarning,
                    style = MaterialTheme.typography.labelLarge,
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// Theory slide representation
data class TheorySlide(
    val title: Translatable,
    val text: Translatable,
    val imageResId: Int
)

@Composable
fun TheoryScreen(
    language: Language,
    onStartSimulation: () -> Unit
) {
    val slides = remember {
        listOf(
            TheorySlide(
                title = Translatable(en = "1. What are Permissions?", el = "1. Τι είναι τα Δικαιώματα;"),
                text = Translatable(
                    en = "Android apps need permissions to access sensitive system features like Camera, Location, or Contacts. They act as a security gate to protect your privacy from unauthorized access.",
                    el = "Οι εφαρμογές Android χρειάζονται άδειες για να έχουν πρόσβαση σε ευαίσθητα στοιχεία του κινητού όπως Κάμερα, Τοποθεσία, Επαφές. Λειτουργούν ως πύλη ασφαλείας για την προστασία των δεδομένων σας."
                ),
                imageResId = R.drawable.safe_aware
            ),
            TheorySlide(
                title = Translatable(en = "2. Types of Permissions", el = "2. Κατηγορίες Δικαιωμάτων"),
                text = Translatable(
                    en = "• Low risk: Granted automatically by the system (e.g., Internet, Vibration).\n\n• High risk: Require explicit confirmation by you via a popup (e.g., SMS, Contacts, Location).",
                    el = "• Χαμηλού κινδύνου: Παραχωρούνται αυτόματα από το σύστημα (π.χ. δόνηση, Internet).\n\n• Υψηλού κινδύνου: Απαιτούν τη δική σας ρητή έγκριση μέσω παραθύρου συστήματος (π.χ. SMS, Τοποθεσία, Επαφές)."
                ),
                imageResId = R.drawable.guide2_thinking
            ),
            TheorySlide(
                title = Translatable(en = "3. Golden Rule: Least Privilege", el = "3. Χρυσός Κανόνας"),
                text = Translatable(
                    en = "Only grant permissions that are strictly necessary for the app to function.\n\nIf a simple Flashlight or Calculator app asks to access your Contacts or SMS, it is a major security red flag. Deny it!",
                    el = "Δίνετε μόνο τα δικαιώματα που είναι απολύτως απαραίτητα για τη λειτουργία της εφαρμογής.\n\nΑν ένας απλός Φακός ή μια Αριθμομηχανή ζητήσει πρόσβαση στις Επαφές ή στα SMS σας, είναι ύποπτο. Απορρίψτε το!"
                ),
                imageResId = R.drawable.guide2_point
            )
        )
    }

    var currentSlideIndex by remember { mutableStateOf(0) }
    val activeSlide = slides[currentSlideIndex]

    val slideTitle = activeSlide.title.get(language)
    val slideText = activeSlide.text.get(language)
    val speechText = remember(slideTitle, slideText) {
        "$slideTitle. $slideText".replace('\n', ' ')
    }

    val speechManager = LocalSpeechManager.current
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
                    colors = listOf(CyberDarkBg, Color(0xFF0F172A), CyberDarkBg)
                )
            )
    ) {
        // Grid lines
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Theory",
                    tint = CyberCyan,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (language == Language.EN) "SECURITY LESSON" else "ΜΑΘΗΜΑ ΑΣΦΑΛΕΙΑΣ",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    ),
                    color = CyberCyan
                )
            }

            // Interactive Slide Card with Crossfade for smooth slides
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 24.dp)
                    .border(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(listOf(CyberCyan.copy(alpha = 0.4f), CyberPurple.copy(alpha = 0.1f))),
                        shape = RoundedCornerShape(24.dp)
                    ),
                color = CyberDarkCard.copy(alpha = 0.95f),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Slide Title
                    val highlightedTitle = rememberHighlightedText(
                        text = slideTitle,
                        speechText = speechText,
                        rangeOffset = 0
                    )
                    Text(
                        text = highlightedTitle,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Slide Graphic illustration (rendered on all slides)
                    Image(
                        painter = painterResource(id = activeSlide.imageResId),
                        contentDescription = "Slide Illustration",
                        modifier = Modifier
                            .height(140.dp)
                            .fillMaxWidth(),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    // Slide Text content & Cyber Visualizations
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clipToBounds()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val highlightedSlideText = rememberHighlightedText(
                            text = slideText,
                            speechText = speechText,
                            rangeOffset = slideTitle.length + 2
                        )
                        Text(
                            text = highlightedSlideText,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 21.sp,
                                lineHeight = 28.sp
                            ),
                            color = Color.White.copy(alpha = 0.9f),
                            textAlign = TextAlign.Start,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        SlideVisuals(slideIndex = currentSlideIndex, language = language)

                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Progress Dot Indicators
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        slides.forEachIndexed { index, _ ->
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(
                                        color = if (index == currentSlideIndex) CyberCyan else Color.Gray.copy(alpha = 0.5f),
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                }
            }

            // Navigation Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (currentSlideIndex > 0) {
                    OutlinedButton(
                        onClick = { currentSlideIndex-- },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                            brush = Brush.linearGradient(listOf(Color.Gray, Color.DarkGray))
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Text(
                            text = if (language == Language.EN) "BACK" else "ΠΙΣΩ",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                }

                val isLastSlide = currentSlideIndex == slides.size - 1
                Button(
                    onClick = {
                        if (isLastSlide) {
                            onStartSimulation()
                        } else {
                            currentSlideIndex++
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .border(
                            width = 1.dp,
                            brush = Brush.horizontalGradient(listOf(CyberCyan.copy(alpha = 0.7f), CyberPurple.copy(alpha = 0.7f))),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = if (isLastSlide) {
                            if (language == Language.EN) "START" else "ΕΚΚΙΝΗΣΗ"
                        } else {
                            if (language == Language.EN) "NEXT" else "ΕΠΟΜΕΝΟ"
                        },
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun SlideVisuals(slideIndex: Int, language: Language) {
    when (slideIndex) {
        0 -> Slide1Visuals(language)
        else -> { /* No visuals on slides 2 & 3 as requested */ }
    }
}

@Composable
private fun Slide1Visuals(language: Language) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val features = listOf(
            Triple(Icons.Default.Phone, if (language == Language.EN) "PHONE" else "ΤΗΛΕΦΩΝΟ", CyberCyan),
            Triple(Icons.Default.LocationOn, if (language == Language.EN) "LOCATION" else "ΤΟΠΟΘΕΣΙΑ", CyberPurple),
            Triple(Icons.Default.Person, if (language == Language.EN) "CONTACTS" else "ΕΠΑΦΕΣ", CyberCyan)
        )
        features.forEach { (icon, label, color) ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .width(90.dp)
                    .background(Color.White.copy(alpha = 0.03f), RoundedCornerShape(12.dp))
                    .border(1.dp, color.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                    .padding(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = color,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = label,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun Slide2Visuals(language: Language) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Normal Permissions Card (Green)
        Card(
            modifier = Modifier.weight(1f),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2A22)),
            border = BorderStroke(1.dp, PermissionGrant.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Safe",
                        tint = PermissionGrant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (language == Language.EN) "NORMAL" else "ΑΠΛΑ",
                        color = PermissionGrant,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (language == Language.EN) "Granted automatically\n(e.g., Internet, Vibration)" else "Εγκρίνονται αυτόματα\n(π.χ., Ίντερνετ, Δόνηση)",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Dangerous Permissions Card (Red)
        Card(
            modifier = Modifier.weight(1f),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF341C1C)),
            border = BorderStroke(1.dp, PermissionDeny.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Dangerous",
                        tint = PermissionDeny,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (language == Language.EN) "DANGEROUS" else "ΕΠΙΚΙΝΔΥΝΑ",
                        color = PermissionDeny,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (language == Language.EN) "Explicit user prompt\n(e.g., Location, SMS)" else "Απαιτούν έγκριση\n(π.χ., Τοποθεσία, SMS)",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun Slide3Visuals(language: Language) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.02f), RoundedCornerShape(16.dp))
            .border(1.dp, CyberPurple.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (language == Language.EN) "LEAST PRIVILEGE VIOLATION EXAMPLE" else "ΠΑΡΑΔΕΙΓΜΑ ΠΑΡΑΒΙΑΣΗΣ ΕΛΑΧΙΣΤΩΝ ΔΙΚΑΙΩΜΑΤΩΝ",
            color = CyberCyan,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Flashlight app mockup
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(Color(0xFFFFD54F), Color(0xFFFF8F00)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PowerSettingsNew,
                        contentDescription = "Flashlight",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = if (language == Language.EN) "Flashlight" else "Φακός", color = Color.White, fontSize = 11.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Warning bridge
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Requesting",
                    tint = PermissionDeny,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (language == Language.EN) "Requests" else "Ζητάει",
                    color = PermissionDeny,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Sensitive SMS / Contacts
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE53935).copy(alpha = 0.2f))
                            .border(1.dp, Color(0xFFE53935), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MailOutline,
                            contentDescription = "SMS",
                            tint = Color(0xFFE53935),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE53935).copy(alpha = 0.2f))
                            .border(1.dp, Color(0xFFE53935), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Contacts",
                            tint = Color(0xFFE53935),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = if (language == Language.EN) "SMS & Contacts" else "SMS & Επαφές", color = Color.White, fontSize = 11.sp)
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Row(
            modifier = Modifier
                .background(Color(0xFF341C1C), RoundedCornerShape(8.dp))
                .border(1.dp, PermissionDeny.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Security Alert",
                tint = PermissionDeny,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (language == Language.EN) "SECURITY RED FLAG: DENY IT!" else "ΚΟΚΚΙΝΗ ΣΗΜΑΙΑ: ΑΠΟΡΡΙΨΤΕ ΤΟ!",
                color = PermissionDeny,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
