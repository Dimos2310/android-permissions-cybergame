package com.slot.androidpermissions.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Phone
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slot.androidpermissions.R
import com.slot.androidpermissions.ui.theme.*

enum class GameplayState {
    INTRO_DIALOGUE,
    HOME_SCREEN,
    APP_RUNNING,
    PERMISSION_PROMPT,
    CHOICE_FEEDBACK,
    OUTRO_DIALOGUE
}

@Composable
fun GameScreen(
    levelId: Int,
    currentScore: Int,
    language: Language,
    onNavigateBack: () -> Unit,
    onGameFinished: (Int) -> Unit // returns final score delta/total
) {
    val level = remember(levelId) { GameData.levels.firstOrNull { it.id == levelId } ?: GameData.levels.first() }
    
    // Gameplay States (keyed by levelId to reset on level changes)
    var currentStep by remember(levelId) { mutableStateOf(GameplayState.INTRO_DIALOGUE) }
    var introDialogIndex by remember(levelId) { mutableStateOf(0) }
    var outroDialogIndex by remember(levelId) { mutableStateOf(0) }
    var selectedChoice by remember(levelId) { mutableStateOf<ChoiceType?>(null) }
    var scoreChange by remember(levelId) { mutableStateOf(0) }
    var level1SubStep by remember(levelId) { mutableStateOf(0) }
    var level1ContactsGranted by remember(levelId) { mutableStateOf(false) }
    
    // Typing animation for dialogue text
    val activeDialogue = when (currentStep) {
        GameplayState.INTRO_DIALOGUE -> level.introDialogues.getOrNull(introDialogIndex)
        GameplayState.OUTRO_DIALOGUE -> level.outroDialogues.getOrNull(outroDialogIndex)
        else -> null
    }

    val speechManager = LocalSpeechManager.current

    LaunchedEffect(currentStep, introDialogIndex, outroDialogIndex, level1SubStep, language, speechManager.isInitialized) {
        // Add a 200ms delay to let click sounds and recomposition settle before speaking.
        kotlinx.coroutines.delay(200)
        android.util.Log.d("AndroidPermissions", "GameScreen LaunchedEffect: currentStep=$currentStep, level1SubStep=$level1SubStep")
        when (currentStep) {
            GameplayState.INTRO_DIALOGUE -> {
                level.introDialogues.getOrNull(introDialogIndex)?.let { dialogue ->
                    speechManager.speak(dialogue.text.get(language), language)
                }
            }
            GameplayState.OUTRO_DIALOGUE -> {
                level.outroDialogues.getOrNull(outroDialogIndex)?.let { dialogue ->
                    speechManager.speak(dialogue.text.get(language), language)
                }
            }
            GameplayState.PERMISSION_PROMPT -> {
                val appName = level.appName.get(language)
                val speechText = if (language == Language.EN) {
                    val desc = when (level.id) {
                        1 -> if (level1SubStep == 0) " to access your contacts" else " to send and view SMS messages"
                        2 -> " to access this device's location"
                        3 -> " to record audio"
                        4 -> " to access all files on this device"
                        else -> " to access permissions"
                    }
                    "Allow $appName$desc?"
                } else {
                    val desc = when (level.id) {
                        1 -> if (level1SubStep == 0) " να έχει πρόσβαση στις επαφές σας;" else " να στέλνει και να προβάλλει μηνύματα SMS;"
                        2 -> " να έχει πρόσβαση στην τοποθεσία αυτής της συσκευής;"
                        3 -> " να κάνει εγγραφή ήχου;"
                        4 -> " να έχει πρόσβαση σε όλα τα αρχεία στη συσκευή σας;"
                        else -> " να έχει πρόσβαση;"
                    }
                    "Να επιτρέπεται στην εφαρμογή $appName$desc"
                }
                speechManager.speak(speechText, language)
            }
            GameplayState.CHOICE_FEEDBACK -> {
                selectedChoice?.let { choice ->
                    val isCorrect = choice == level.correctChoice
                    val feedbackText = if (choice == ChoiceType.GRANT) {
                        level.grantFeedback.get(language)
                    } else {
                        level.denyFeedback.get(language)
                    }
                    val justificationText = level.generalJustification.get(language)
                    
                    val correctPrefix = if (language == Language.EN) {
                        if (isCorrect) "Correct choice! " else "Incorrect choice. "
                    } else {
                        if (isCorrect) "Σωστή επιλογή! " else "Λανθασμένη επιλογή. "
                    }
                    speechManager.speak("$correctPrefix$feedbackText. $justificationText", language)
                }
            }
            GameplayState.HOME_SCREEN -> {
                val homePrompt = if (language == Language.EN) {
                    "Tap the application to launch it."
                } else {
                    "Επιλέξτε την εφαρμογή για εκκίνηση."
                }
                speechManager.speak(homePrompt, language)
            }
            else -> {
                speechManager.stop()
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            speechManager.stop()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. Dynamic Background Image / Mock screens
        if (currentStep == GameplayState.HOME_SCREEN) {
            Image(
                painter = painterResource(id = R.drawable.background_t),
                contentDescription = "Wallpaper",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center
            )
        } else if (currentStep == GameplayState.APP_RUNNING || currentStep == GameplayState.PERMISSION_PROMPT) {
            // Simulated Active App Screen
            SimulatedAppScreen(levelId = level.id, language = language)
        } else {
            Image(
                painter = painterResource(id = level.backgroundResId),
                contentDescription = "Background",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Dark dim overlay to make text readable
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
            )
        }

        // Render SimulatedHomeScreen outside padded layouts to take up the ENTIRE screen
        if (currentStep == GameplayState.HOME_SCREEN) {
            var isLaunching by remember(levelId) { mutableStateOf(false) }
            val scale by animateFloatAsState(
                targetValue = if (isLaunching) 3f else 1f,
                animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
                label = "launchScale"
            )
            val alpha by animateFloatAsState(
                targetValue = if (isLaunching) 0f else 1f,
                animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
                label = "launchAlpha"
            )

            LaunchedEffect(isLaunching) {
                if (isLaunching) {
                    kotlinx.coroutines.delay(800)
                    currentStep = GameplayState.APP_RUNNING
                }
            }

            SimulatedHomeScreen(
                activeLevelId = level.id,
                language = language,
                scale = scale,
                alpha = alpha,
                onAppLaunch = {
                    isLaunching = true
                }
            )
        }

        // CRT / Scan-line effect
        ScanLinesOverlay()

        // 2. Character Sprite (if present)
        activeDialogue?.let { line ->
            val characterImg = if (line.speaker.equals("Nyx", ignoreCase = true)) {
                R.drawable.nyx
            } else {
                line.characterResId ?: level.defaultCharacterResId
            }
            val infiniteTransition = rememberInfiniteTransition(label = "charFloat")
            val characterFloat by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 6f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2200, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "charFloat"
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 250.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Image(
                    painter = painterResource(id = characterImg),
                    contentDescription = line.speaker,
                    modifier = Modifier
                        .height(320.dp)
                        .graphicsLayer {
                            translationY = -characterFloat
                        },
                    contentScale = ContentScale.Fit
                )
            }
        }

        // 3. UI Content (Overlay HUD, Dialogues, Popups)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top HUD
            HUD(
                levelTitle = level.title.get(language),
                score = currentScore + scoreChange,
                currentLevel = level.id,
                totalLevels = GameData.levels.size,
                language = language,
                onQuitClick = onNavigateBack
            )

            Spacer(modifier = Modifier.weight(1f))

            // Main interactive area depending on active state
            when (currentStep) {
                GameplayState.INTRO_DIALOGUE -> {
                    activeDialogue?.let {
                        DialogueBox(
                            speaker = it.speaker,
                            text = it.text.get(language),
                            language = language,
                            onClick = {
                                if (introDialogIndex < level.introDialogues.size - 1) {
                                    introDialogIndex++
                                } else {
                                    currentStep = GameplayState.HOME_SCREEN
                                }
                            }
                        )
                    }
                }
                
                GameplayState.HOME_SCREEN -> {
                    // Render nothing inside the column, since it's displayed as a full-screen overlay
                    Spacer(modifier = Modifier.weight(1f))
                }

                GameplayState.APP_RUNNING -> {
                    LaunchedEffect(Unit) {
                        kotlinx.coroutines.delay(1800)
                        currentStep = GameplayState.PERMISSION_PROMPT
                    }
                    
                    Spacer(modifier = Modifier.weight(1f))
                }
                
                GameplayState.PERMISSION_PROMPT -> {
                    // Render nothing inside the column, since it's displayed as a full-screen overlay
                    Spacer(modifier = Modifier.weight(1f))
                }
                
                GameplayState.CHOICE_FEEDBACK -> {
                    // Render nothing inside the column, since it's displayed as a full-screen overlay
                    Spacer(modifier = Modifier.weight(1f))
                }
                
                GameplayState.OUTRO_DIALOGUE -> {
                    activeDialogue?.let {
                        DialogueBox(
                            speaker = it.speaker,
                            text = it.text.get(language),
                            language = language,
                            onClick = {
                                if (outroDialogIndex < level.outroDialogues.size - 1) {
                                    outroDialogIndex++
                                } else {
                                    onGameFinished(scoreChange)
                                }
                            }
                        )
                    }
                }
            }
        }

        // 4. Simulated Native System Dialog Modal Overlay
        if (currentStep == GameplayState.PERMISSION_PROMPT) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f)), // Dim overlay / shadow effect
                contentAlignment = Alignment.Center
            ) {
                var isVisible by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) { isVisible = true }

                AnimatedVisibility(
                    visible = isVisible,
                    enter = scaleIn(initialScale = 0.8f, animationSpec = tween(400, easing = EaseOutBack)) + fadeIn(animationSpec = tween(300)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AndroidPermissionDialog(
                            levelId = level.id,
                            level1SubStep = level1SubStep,
                            appName = level.appName.get(language),
                            appIconRes = level.appIconResId,
                            permissionDesc = level.permissionDescription.get(language),
                            language = language,
                            onChoice = { choice ->
                                if (level.id == 1 && level1SubStep == 0) {
                                    level1ContactsGranted = (choice == ChoiceType.GRANT)
                                    level1SubStep = 1
                                } else {
                                    val finalChoice = if (level.id == 1) {
                                        if (level1ContactsGranted || choice == ChoiceType.GRANT) {
                                            ChoiceType.GRANT
                                        } else {
                                            ChoiceType.DENY
                                        }
                                    } else {
                                        choice
                                    }
                                    selectedChoice = finalChoice
                                    scoreChange = if (finalChoice == ChoiceType.GRANT) level.grantScoreDelta else level.denyScoreDelta
                                    currentStep = GameplayState.CHOICE_FEEDBACK
                                }
                            }
                        )
                    }
                }
            }
        }

        // 5. Choice Feedback Modal Overlay (Centered and Greyed out/Shadowed background)
        if (currentStep == GameplayState.CHOICE_FEEDBACK) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f)), // Dim overlay / shadow effect
                contentAlignment = Alignment.Center
            ) {
                var isVisible by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) { isVisible = true }

                AnimatedVisibility(
                    visible = isVisible,
                    enter = scaleIn(initialScale = 0.8f, animationSpec = tween(400, easing = EaseOutBack)) + fadeIn(animationSpec = tween(300)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        selectedChoice?.let { choice ->
                            val isCorrect = choice == level.correctChoice
                            val feedbackText = if (choice == ChoiceType.GRANT) {
                                level.grantFeedback.get(language)
                            } else {
                                level.denyFeedback.get(language)
                            }

                            FeedbackOverlay(
                                isCorrect = isCorrect,
                                feedbackText = feedbackText,
                                generalJustification = level.generalJustification.get(language),
                                scoreDelta = scoreChange,
                                language = language,
                                onContinue = {
                                    if (level.outroDialogues.isNotEmpty()) {
                                        currentStep = GameplayState.OUTRO_DIALOGUE
                                    } else {
                                        onGameFinished(scoreChange)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HUD(
    levelTitle: String,
    score: Int,
    currentLevel: Int,
    totalLevels: Int,
    language: Language,
    onQuitClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .border(1.dp, CyberCyan.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
            .padding(bottom = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = levelTitle,
                color = Color.White,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = if (language == Language.EN) "SCORE: $score" else "ΣΚΟΡ: $score",
                color = CyberCyan,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            val speechManager = LocalSpeechManager.current
            IconButton(
                onClick = { speechManager.toggleSound() },
                modifier = Modifier
                    .padding(end = 8.dp)
                    .size(32.dp)
            ) {
                Icon(
                    imageVector = if (speechManager.isSoundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                    contentDescription = "Toggle Sound",
                    tint = if (speechManager.isSoundEnabled) CyberCyan else CyberTextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }

            Text(
                text = if (language == Language.EN) "[ QUIT ]" else "[ ΕΞΟΔΟΣ ]",
                color = PermissionDeny,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.clickable(onClick = onQuitClick)
            )
        }

        val progress = currentLevel.toFloat() / totalLevels.toFloat()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(3.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(CyberCyan, CyberPurple)
                            ),
                            shape = RoundedCornerShape(3.dp)
                        )
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = if (language == Language.EN) {
                    "PROGRESS: LEVEL $currentLevel OF $totalLevels"
                } else {
                    "ΠΡΟΟΔΟΣ: ΕΠΙΠΕΔΟ $currentLevel ΑΠΟ $totalLevels"
                },
                color = CyberTextMuted,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    letterSpacing = 1.sp
                )
            )
        }
    }
}

@Composable
private fun DialogueBox(
    speaker: String,
    text: String,
    language: Language,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 230.dp)
            .border(
                width = 1.5.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(CyberCyan, CyberPurple)
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick),
        color = CyberDarkCard.copy(alpha = 0.95f),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 198.dp)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Speaker Name tag
                Text(
                    text = speaker.uppercase(),
                    color = if (speaker == "Nyx") CyberCyan else CyberPurple,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Scrollable text viewport to prevent clipping on small screens or large fonts
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 130.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    val displayedText = if (speaker.equals("Nyx", ignoreCase = true)) {
                        rememberHighlightedText(text = text, speechText = text)
                    } else {
                        androidx.compose.ui.text.AnnotatedString(text)
                    }
                    Text(
                        text = displayedText,
                        color = Color.White,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 21.sp,
                            lineHeight = 28.sp
                        )
                    )
                }
            }

            // Prompt indicator
            Text(
                text = if (language == Language.EN) "▶ CLICK TO CONTINUE" else "▶ ΠΑΤΑ ΓΙΑ ΣΥΝΕΧΕΙΑ",
                color = CyberTextMuted,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun AndroidPermissionDialog(
    levelId: Int,
    level1SubStep: Int,
    appName: String,
    appIconRes: Int,
    permissionDesc: String,
    language: Language,
    onChoice: (ChoiceType) -> Unit
) {
    val questionText = remember(levelId, level1SubStep, appName, language) {
        androidx.compose.ui.text.buildAnnotatedString {
            if (language == Language.EN) {
                append("Allow ")
                withStyle(style = androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Bold)) {
                    append(appName)
                }
                val desc = when (levelId) {
                    1 -> if (level1SubStep == 0) " to access your contacts" else " to send and view SMS messages"
                    2 -> " to access this device's location"
                    3 -> " to record audio"
                    4 -> " to access all files on this device"
                    else -> " to access permissions"
                }
                append("$desc?")
            } else {
                append("Να επιτρέπεται στην εφαρμογή ")
                withStyle(style = androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Bold)) {
                    append(appName)
                }
                val desc = when (levelId) {
                    1 -> if (level1SubStep == 0) " να έχει πρόσβαση στις επαφές σας;" else " να στέλνει και να προβάλλει μηνύματα SMS;"
                    2 -> " να έχει πρόσβαση στην τοποθεσία αυτής της συσκευής;"
                    3 -> " να κάνει εγγραφή ήχου;"
                    4 -> " να έχει πρόσβαση σε όλα τα αρχεία στη συσκευή σας;"
                    else -> " να έχει πρόσβαση;"
                }
                append(desc)
            }
        }
    }

    val icon = when (levelId) {
        1 -> if (level1SubStep == 0) Icons.Default.Person else Icons.Default.MailOutline
        2 -> Icons.Default.LocationOn
        3 -> Icons.Default.Mic
        4 -> Icons.Default.Info
        else -> Icons.Default.Info
    }

    var isPreciseSelected by remember { mutableStateOf(true) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        color = Color(0xFF2C2F30), // Dark themed native dialog card background
        shape = RoundedCornerShape(28.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "Permission Icon",
                tint = Color(0xFFD2E4FF),
                modifier = Modifier.size(32.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = questionText,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 28.sp,
                    textAlign = TextAlign.Center
                ),
                color = Color(0xFFE3E3E3),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
            )

            if (levelId == 2) {
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { isPreciseSelected = true }
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1C1D20))
                                .border(
                                    width = if (isPreciseSelected) 3.dp else 1.dp,
                                    color = if (isPreciseSelected) Color(0xFF8AB4F8) else Color(0xFF444746),
                                    shape = CircleShape
                                )
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawLine(
                                    color = Color(0xFF3C4043),
                                    start = androidx.compose.ui.geometry.Offset(0f, size.height * 0.3f),
                                    end = androidx.compose.ui.geometry.Offset(size.width, size.height * 0.4f),
                                    strokeWidth = 2f
                                )
                                drawLine(
                                    color = Color(0xFF3C4043),
                                    start = androidx.compose.ui.geometry.Offset(size.width * 0.4f, 0f),
                                    end = androidx.compose.ui.geometry.Offset(size.width * 0.3f, size.height),
                                    strokeWidth = 2f
                                )
                                drawLine(
                                    color = Color(0xFF3C4043),
                                    start = androidx.compose.ui.geometry.Offset(0f, size.height * 0.7f),
                                    end = androidx.compose.ui.geometry.Offset(size.width, size.height * 0.6f),
                                    strokeWidth = 2f
                                )
                                drawCircle(
                                    color = Color(0xFF8AB4F8).copy(alpha = 0.25f),
                                    radius = 12.dp.toPx(),
                                    center = center
                                )
                                drawCircle(
                                    color = Color(0xFF8AB4F8),
                                    radius = 5.dp.toPx(),
                                    center = center
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (language == Language.EN) "Precise" else "Ακριβής",
                            color = if (isPreciseSelected) Color(0xFF8AB4F8) else Color(0xFFE3E3E3),
                            fontWeight = if (isPreciseSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 14.sp
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { isPreciseSelected = false }
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1C1D20))
                                .border(
                                    width = if (!isPreciseSelected) 3.dp else 1.dp,
                                    color = if (!isPreciseSelected) Color(0xFF8AB4F8) else Color(0xFF444746),
                                    shape = CircleShape
                                )
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawLine(
                                    color = Color(0xFF3C4043),
                                    start = androidx.compose.ui.geometry.Offset(0f, size.height * 0.5f),
                                    end = androidx.compose.ui.geometry.Offset(size.width, size.height * 0.4f),
                                    strokeWidth = 2f
                                )
                                drawLine(
                                    color = Color(0xFF3C4043),
                                    start = androidx.compose.ui.geometry.Offset(size.width * 0.6f, 0f),
                                    end = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height),
                                    strokeWidth = 2f
                                )
                                drawCircle(
                                    color = Color(0xFF8AB4F8).copy(alpha = 0.15f),
                                    radius = 32.dp.toPx(),
                                    center = center
                                )
                                drawCircle(
                                    color = Color(0xFF8AB4F8).copy(alpha = 0.35f),
                                    radius = 28.dp.toPx(),
                                    center = center,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (language == Language.EN) "Approximate" else "Κατά προσέγγιση",
                            color = if (!isPreciseSelected) Color(0xFF8AB4F8) else Color(0xFFE3E3E3),
                            fontWeight = if (!isPreciseSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (levelId == 2 || levelId == 3) {
                    Button(
                        onClick = { onChoice(ChoiceType.GRANT) },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFD2E4FF),
                            contentColor = Color(0xFF001D35)
                        ),
                        shape = RoundedCornerShape(26.dp)
                    ) {
                        Text(
                            text = if (language == Language.EN) "While using the app" else "Κατά τη χρήση της εφαρμογής",
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp
                        )
                    }

                    Button(
                        onClick = { onChoice(ChoiceType.GRANT) },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFD2E4FF),
                            contentColor = Color(0xFF001D35)
                        ),
                        shape = RoundedCornerShape(26.dp)
                    ) {
                        Text(
                            text = if (language == Language.EN) "Only this time" else "Μόνο αυτήν τη φορά",
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp
                        )
                    }

                    Button(
                        onClick = { onChoice(ChoiceType.DENY) },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFD2E4FF),
                            contentColor = Color(0xFF001D35)
                        ),
                        shape = RoundedCornerShape(26.dp)
                    ) {
                        Text(
                            text = if (language == Language.EN) "Don't allow" else "Να μην επιτρέπεται",
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp
                        )
                    }
                } else {
                    Button(
                        onClick = { onChoice(ChoiceType.GRANT) },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFD2E4FF),
                            contentColor = Color(0xFF001D35)
                        ),
                        shape = RoundedCornerShape(26.dp)
                    ) {
                        Text(
                            text = if (language == Language.EN) "Allow" else "Να επιτρέπεται",
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp
                        )
                    }

                    Button(
                        onClick = { onChoice(ChoiceType.DENY) },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFD2E4FF),
                            contentColor = Color(0xFF001D35)
                        ),
                        shape = RoundedCornerShape(26.dp)
                    ) {
                        Text(
                            text = if (language == Language.EN) "Don't allow" else "Να μην επιτρέπεται",
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeedbackOverlay(
    isCorrect: Boolean,
    feedbackText: String,
    generalJustification: String,
    scoreDelta: Int,
    language: Language,
    onContinue: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 2.dp,
                color = if (isCorrect) PermissionGrant else PermissionDeny,
                shape = RoundedCornerShape(24.dp)
            ),
        color = CyberDarkCard.copy(alpha = 0.95f),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Warning,
                contentDescription = if (isCorrect) "Success" else "Warning",
                tint = if (isCorrect) PermissionGrant else PermissionDeny,
                modifier = Modifier.size(60.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (scoreDelta >= 0) "+$scoreDelta Points" else "$scoreDelta Points",
                color = if (isCorrect) PermissionGrant else PermissionDeny,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = feedbackText,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 21.sp,
                    lineHeight = 28.sp
                ),
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Column {
                    Text(
                        text = if (language == Language.EN) "SECURITY RULE" else "ΚΑΝΟΝΑΣ ΑΣΦΑΛΕΙΑΣ",
                        color = CyberCyan,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = generalJustification,
                        color = Color.White.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 17.sp,
                            lineHeight = 22.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onContinue,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCorrect) PermissionGrant else PermissionDeny
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (language == Language.EN) "CONTINUE" else "ΣΥΝΕΧΕΙΑ",
                    color = if (isCorrect) Color.Black else Color.White,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    fontSize = 18.sp
                )
            }
        }
    }
}

@Composable
private fun ScanLinesOverlay() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        var y = 0f
        while (y < size.height) {
            drawLine(
                color = Color.Black.copy(alpha = 0.08f),
                start = androidx.compose.ui.geometry.Offset(0f, y),
                end = androidx.compose.ui.geometry.Offset(size.width, y),
                strokeWidth = 1f
            )
            y += 4f
        }
    }
}

@Composable
private fun SimulatedHomeScreen(
    activeLevelId: Int,
    language: Language,
    scale: Float,
    alpha: Float,
    onAppLaunch: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxSize()
        ) {
            // Time & Date Widget
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 150.dp) // Pushed lower down to avoid overlapping floating game HUD
            ) {
                var timeStr by remember { mutableStateOf("") }
                var dateStr by remember { mutableStateOf("") }
                val locale = remember(language) { if (language == Language.EL) Locale.forLanguageTag("el-GR") else Locale.US }
                
                LaunchedEffect(language) {
                    while (true) {
                        val now = Date()
                        timeStr = SimpleDateFormat("HH:mm", locale).format(now)
                        dateStr = SimpleDateFormat("EEEE, d MMMM", locale).format(now)
                        kotlinx.coroutines.delay(1000)
                    }
                }

                Text(
                    text = timeStr,
                    color = Color.White,
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Light,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dateStr,
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }

            // Main Desktop Icons Grid: Display all 4 game apps
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                // High-tech tap instruction banner (positioned directly above the apps)
                val targetLevel = remember(activeLevelId) { GameData.levels.first { it.id == activeLevelId } }
                val instructionText = remember(targetLevel, language) {
                    if (language == Language.EN) {
                        "▶ Tap the \"${targetLevel.appName.en}\" app"
                    } else {
                        "▶ Πάτα την εφαρμογή \"${targetLevel.appName.el}\""
                    }
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .border(
                            width = 1.dp,
                            brush = Brush.horizontalGradient(listOf(CyberCyan, CyberPurple)),
                            shape = RoundedCornerShape(12.dp)
                        ),
                    color = CyberDarkCard.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = instructionText,
                            color = CyberCyan,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(0.7f),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // App 1: Super Flashlight Widget
                    DesktopAppItem(
                        levelId = 1,
                        activeLevelId = activeLevelId,
                        label = if (language == Language.EN) "Flashlight" else "Φακός",
                        scale = scale,
                        alpha = alpha,
                        onAppLaunch = onAppLaunch
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(Color(0xFFFFD54F), Color(0xFFFF8F00))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PowerSettingsNew,
                                contentDescription = "Flashlight",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    // App 2: CyberBeasts Go
                    DesktopAppItem(
                        levelId = 2,
                        activeLevelId = activeLevelId,
                        label = "CyberBeasts Go",
                        scale = scale,
                        alpha = alpha,
                        onAppLaunch = onAppLaunch
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(Color(0xFF7E57C2), Color(0xFF4527A0))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "CyberBeasts",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(0.7f),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // App 3: NeonType Keyboard
                    DesktopAppItem(
                        levelId = 3,
                        activeLevelId = activeLevelId,
                        label = "NeonType",
                        scale = scale,
                        alpha = alpha,
                        onAppLaunch = onAppLaunch
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF212121))
                                .border(1.5.dp, Color(0xFF00FFCC), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(28.dp)) {
                                val keyWidth = size.width / 4
                                val keyHeight = size.height / 3
                                for (r in 0..2) {
                                    for (c in 0..3) {
                                        drawRoundRect(
                                            color = Color(0xFF00FFCC),
                                            topLeft = androidx.compose.ui.geometry.Offset(c * keyWidth + 1.dp.toPx(), r * keyHeight + 1.dp.toPx()),
                                            size = androidx.compose.ui.geometry.Size(keyWidth - 2.dp.toPx(), keyHeight - 2.dp.toPx()),
                                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
                                            style = Stroke(width = 1.dp.toPx())
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // App 4: Fast PDF Reader
                    DesktopAppItem(
                        levelId = 4,
                        activeLevelId = activeLevelId,
                        label = "PDF Reader",
                        scale = scale,
                        alpha = alpha,
                        onAppLaunch = onAppLaunch
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE53935)),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(30.dp)) {
                                drawRoundRect(
                                    color = Color.White,
                                    topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.22f, size.height * 0.18f),
                                    size = androidx.compose.ui.geometry.Size(size.width * 0.56f, size.height * 0.64f),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx(), 2.dp.toPx())
                                )
                                drawRect(
                                    color = Color(0xFFC5221F),
                                    topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.22f, size.height * 0.18f),
                                    size = androidx.compose.ui.geometry.Size(size.width * 0.56f, size.height * 0.2f)
                                )
                                drawLine(color = Color.Gray, start = androidx.compose.ui.geometry.Offset(size.width * 0.32f, size.height * 0.48f), end = androidx.compose.ui.geometry.Offset(size.width * 0.68f, size.height * 0.48f), strokeWidth = 1.5f)
                                drawLine(color = Color.Gray, start = androidx.compose.ui.geometry.Offset(size.width * 0.32f, size.height * 0.58f), end = androidx.compose.ui.geometry.Offset(size.width * 0.68f, size.height * 0.58f), strokeWidth = 1.5f)
                                drawLine(color = Color.Gray, start = androidx.compose.ui.geometry.Offset(size.width * 0.32f, size.height * 0.68f), end = androidx.compose.ui.geometry.Offset(size.width * 0.55f, size.height * 0.68f), strokeWidth = 1.5f)
                            }
                        }
                    }
                }
            }

            // Bottom Dock: Google Pixel/Android exact replica style
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp, start = 16.dp, end = 16.dp)
                    .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Phone (Green)
                MockAppIcon(
                    label = if (language == Language.EN) "Phone" else "Τηλέφωνο",
                    containerColor = Color(0xFF34A853)
                ) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = "Phone",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                // Messages (Blue)
                MockAppIcon(
                    label = if (language == Language.EN) "Messages" else "Μηνύματα",
                    containerColor = Color(0xFF4285F4)
                ) {
                    Icon(
                        imageVector = Icons.Default.MailOutline,
                        contentDescription = "Messages",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                // Chrome (Stylized Chrome Wheel in Canvas)
                MockAppIcon(
                    label = "Chrome"
                ) {
                    Canvas(modifier = Modifier.size(56.dp)) {
                        drawCircle(color = Color(0xFFFBBC05), radius = size.minDimension / 2)
                        drawArc(
                            color = Color(0xFFEA4335),
                            startAngle = -120f,
                            sweepAngle = 120f,
                            useCenter = true
                        )
                        drawArc(
                            color = Color(0xFF34A853),
                            startAngle = 0f,
                            sweepAngle = 120f,
                            useCenter = true
                        )
                        drawCircle(color = Color.White, radius = size.minDimension / 4)
                        drawCircle(color = Color(0xFF4285F4), radius = size.minDimension / 5.5f)
                    }
                }

                // Camera (Styled grey camera body)
                MockAppIcon(
                    label = if (language == Language.EN) "Camera" else "Κάμερα",
                    containerColor = Color(0xFF5F6368)
                ) {
                    Canvas(modifier = Modifier.size(28.dp)) {
                        drawRoundRect(
                            color = Color.White,
                            topLeft = androidx.compose.ui.geometry.Offset(0f, size.height * 0.15f),
                            size = androidx.compose.ui.geometry.Size(size.width, size.height * 0.7f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                        drawCircle(
                            color = Color(0xFF5F6368),
                            radius = size.minDimension * 0.22f,
                            center = center
                        )
                        drawCircle(
                            color = Color.Black,
                            radius = size.minDimension * 0.12f,
                            center = center
                        )
                        drawCircle(
                            color = Color(0xFFFBBC05),
                            radius = size.minDimension * 0.05f,
                            center = androidx.compose.ui.geometry.Offset(size.width * 0.8f, size.height * 0.35f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DesktopAppItem(
    levelId: Int,
    activeLevelId: Int,
    label: String,
    scale: Float,
    alpha: Float,
    onAppLaunch: () -> Unit,
    iconContent: @Composable () -> Unit
) {
    val isActive = levelId == activeLevelId
    val modifier = if (isActive) {
        Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
            .clickable(onClick = onAppLaunch)
    } else {
        Modifier.alpha(0.6f)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(80.dp)
        ) {
            if (isActive) {
                val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                val pulseScale by infiniteTransition.animateFloat(
                    initialValue = 1.0f,
                    targetValue = 1.35f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1400, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "pulseScale"
                )
                val pulseAlpha by infiniteTransition.animateFloat(
                    initialValue = 0.5f,
                    targetValue = 0f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1400, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "pulseAlpha"
                )
                Box(
                    modifier = Modifier
                        .size((56 * pulseScale).dp)
                        .clip(CircleShape)
                        .background(CyberCyan.copy(alpha = pulseAlpha))
                )
            }
            iconContent()
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = Color.White,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            lineHeight = 14.sp,
            modifier = Modifier.width(90.dp)
        )
    }
}

@Composable
private fun MockAppIcon(
    label: String,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Transparent,
    iconContent: @Composable BoxScope.() -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(containerColor),
            contentAlignment = Alignment.Center
        ) {
            iconContent()
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            lineHeight = 14.sp,
            modifier = Modifier.width(90.dp)
        )
    }
}

@Composable
fun SimulatedAppScreen(levelId: Int, language: Language) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212)),
        contentAlignment = Alignment.Center
    ) {
        when (levelId) {
            1 -> {
                // Flashlight app: Dark screen, big power button
                var isPowerOn by remember { mutableStateOf(false) }
                val powerColor by animateColorAsState(
                    targetValue = if (isPowerOn) Color(0xFF00FFCC) else Color(0xFF555555),
                    animationSpec = tween(300),
                    label = "powerColor"
                )
                val powerScale by animateFloatAsState(
                    targetValue = if (isPowerOn) 1.1f else 1.0f,
                    animationSpec = tween(300),
                    label = "powerScale"
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text(
                        text = if (language == Language.EN) "SUPER FLASHLIGHT" else "SUPER ΦΑΚΟΣ",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (isPowerOn) {
                            if (language == Language.EN) "STATUS: SHINING" else "ΚΑΤΑΣΤΑΣΗ: ΕΝΕΡΓΟΣ"
                        } else {
                            if (language == Language.EN) "STATUS: OFF" else "ΚΑΤΑΣΤΑΣΗ: ΑΝΕΝΕΡΓΟΣ"
                        },
                        color = if (isPowerOn) Color(0xFF00FFCC) else Color.Gray,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(48.dp))
                    Box(
                        modifier = Modifier
                            .size(150.dp)
                            .scale(powerScale)
                            .clip(CircleShape)
                            .background(powerColor.copy(alpha = 0.15f))
                            .border(3.dp, powerColor, CircleShape)
                            .clickable { isPowerOn = !isPowerOn },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PowerSettingsNew,
                            contentDescription = "Power",
                            tint = powerColor,
                            modifier = Modifier.size(64.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(48.dp))
                    Text(
                        text = if (language == Language.EN) "Tap button to toggle light" else "Πάτα το κουμπί για εναλλαγή",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
            2 -> {
                // CyberBeasts Go app: AR Game Loading Screen
                var progress by remember { mutableStateOf(0f) }
                LaunchedEffect(Unit) {
                    var currentProgress = 0f
                    while (currentProgress < 1f) {
                        kotlinx.coroutines.delay(40)
                        currentProgress += 0.015f
                        progress = currentProgress.coerceAtMost(1f)
                    }
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0D0E15))
                        .padding(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .background(Color(0xFF1A1C29), RoundedCornerShape(32.dp))
                            .border(2.dp, CyberPurple, RoundedCornerShape(32.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Beast Radar",
                            tint = CyberPurple,
                            modifier = Modifier.size(72.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                    Text(
                        text = "CYBERBEASTS GO",
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 3.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (language == Language.EN) "AUGMENTED REALITY WORLD" else "ΚΟΣΜΟΣ ΕΠΑΥΞΗΜΕΝΗΣ ΠΡΑΓΜΑΤΙΚΟΤΗΤΑΣ",
                        color = CyberTextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(48.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = CyberPurple,
                        trackColor = Color.White.copy(alpha = 0.1f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (language == Language.EN) {
                            "Scanning for virtual monsters nearby..."
                        } else {
                            "Αναζήτηση για εικονικά τέρατα στη γύρω περιοχή..."
                        },
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }
            3 -> {
                // NeonType Keyboard settings screen
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF1E1E24))
                        .padding(24.dp)
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (language == Language.EN) "NEONTYPE KEYBOARD CONFIG" else "ΡΥΘΜΙΣΗ ΠΛΗΚΤΡΟΛΟΓΙΟΥ NEONTYPE",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    // Demo settings items
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Active",
                            tint = CyberCyan,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = if (language == Language.EN) "Step 1: Enable Keyboard" else "Βήμα 1: Ενεργοποίηση Πληκτρολογίου",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = if (language == Language.EN) "NeonType active in settings" else "Το NeonType είναι ενεργοποιημένο",
                                color = Color.Gray,
                                fontSize = 12.sp
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Select",
                            tint = CyberPurple,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = if (language == Language.EN) "Step 2: Choose Glow Theme" else "Βήμα 2: Επιλογή Θέματος Φωτισμού",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = if (language == Language.EN) "Cyberpunk style selected" else "Έχει επιλεγεί το Cyberpunk στυλ",
                                color = Color.Gray,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // Text field container mockup
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = if (language == Language.EN) "Testing voice typing..." else "Δοκιμή φωνητικής πληκτρολόγησης...",
                            color = Color.LightGray,
                            fontSize = 14.sp
                        )
                    }
                }
            }
            4 -> {
                // PDF Reader application screen simulation
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFD4D4D8)) // zinc-300 background
                ) {
                    // Reader Top Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .background(Color(0xFF27272A)) // charcoal gray
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = "PDF File",
                                tint = Color(0xFFEF4444), // PDF Red
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "document_enrollment.pdf",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Page 1 / 1",
                            color = Color(0xFFA1A1AA),
                            fontSize = 12.sp
                        )
                    }

                    // Simulated PDF page layout (rendered as an A4 document)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(16.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White, RoundedCornerShape(4.dp))
                                .border(1.dp, Color(0xFFE4E4E7), RoundedCornerShape(4.dp))
                                .padding(16.dp)
                        ) {
                            // Document Header
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (language == Language.EN) "STATE UNIVERSITY" else "ΚΡΑΤΙΚΟ ΠΑΝΕΠΙΣΤΗΜΙΟ",
                                    color = Color(0xFF52525B),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "FORM ENROLL-1",
                                    color = Color.LightGray,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(Color(0xFFEF4444)) // red divider stripe
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            // Form Title
                            Text(
                                text = if (language == Language.EN) {
                                    "STUDENT REGISTRATION FORM"
                                } else {
                                    "ΑΙΤΗΣΗ ΕΓΓΡΑΦΗΣ ΦΟΙΤΗΤΗ"
                                },
                                color = Color.Black,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = if (language == Language.EN) "Academic Year: 2026 - 2027" else "Ακαδημαϊκό Έτος: 2026 - 2027",
                                color = Color.Gray,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            // Fields Header
                            Text(
                                text = if (language == Language.EN) "1. PERSONAL DETAILS" else "1. ΠΡΟΣΩΠΙΚΑ ΣΤΟΙΧΕΙΑ",
                                color = Color(0xFF71717A),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            // Info details mapping
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (language == Language.EN) "Full Name:" else "Ονοματεπώνυμο:",
                                    color = Color.Gray,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Georgios Papadopoulos",
                                    color = Color.Black,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (language == Language.EN) "Student ID (AM):" else "Α.Μ. Φοιτητή:",
                                    color = Color.Gray,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "1094052",
                                    color = Color.Black,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (language == Language.EN) "Department:" else "Τμήμα:",
                                    color = Color.Gray,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = if (language == Language.EN) "Computer Engineering" else "Μηχανικών Πληροφορικής",
                                    color = Color.Black,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Declaration Section
                            Text(
                                text = if (language == Language.EN) "2. DECLARATION OF COMPLIANCE" else "2. ΥΠΕΥΘΥΝΗ ΔΗΛΩΣΗ ΑΠΟΔΟΧΗΣ",
                                color = Color(0xFF71717A),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (language == Language.EN) {
                                    "I hereby certify that all info is correct. I request enrollment in my selected semester modules and accept all academic regulations."
                                } else {
                                    "Δηλώνω υπεύθυνα ότι όλα τα στοιχεία μου είναι ακριβή. Ζητώ την εγγραφή μου στα επιλεγμένα μαθήματα και αποδέχομαι τους κανονισμούς σπουδών."
                                },
                                color = Color.DarkGray,
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )

                            Spacer(modifier = Modifier.height(24.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .width(120.dp)
                                            .height(1.dp)
                                            .background(Color.DarkGray)
                                    )
                                    Text(
                                        text = if (language == Language.EN) "Student Signature" else "Υπογραφή Φοιτητή",
                                        color = Color.Gray,
                                        fontSize = 9.sp,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

