package com.slot.androidpermissions

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.animation.Crossfade
import com.slot.androidpermissions.ui.Language
import com.slot.androidpermissions.ui.LocalLanguage
import com.slot.androidpermissions.ui.StartScreen
import com.slot.androidpermissions.ui.LevelsScreen
import com.slot.androidpermissions.ui.GameScreen
import com.slot.androidpermissions.ui.EndingScreen
import com.slot.androidpermissions.ui.DisclaimerScreen
import com.slot.androidpermissions.ui.TheoryScreen
import com.slot.androidpermissions.ui.LevelTransitionScreen
import com.slot.androidpermissions.ui.GameData
import com.slot.androidpermissions.ui.SpeechManager
import com.slot.androidpermissions.ui.LocalSpeechManager
import com.slot.androidpermissions.ui.lab.AppAuditorScreen
import com.slot.androidpermissions.ui.lab.PermissionsLabScreen
import com.slot.androidpermissions.ui.theme.AndroidPermissionsTheme

enum class ScreenState {
    START,
    DISCLAIMER,
    THEORY,
    LEVELS,
    GAMEPLAY,
    LEVEL_TRANSITION,
    ENDING,
    PERMISSIONS_LAB,
    APP_AUDITOR
}

class MainActivity : ComponentActivity() {
    private lateinit var speechManager: SpeechManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        speechManager = SpeechManager(applicationContext)
        enableEdgeToEdge()
        setContent {
            var currentLanguage by remember { mutableStateOf(Language.EN) }
            var currentScreen by remember { mutableStateOf(ScreenState.START) }
            var currentLevelId by remember { mutableStateOf(1) }
            var cumulativeScore by remember { mutableStateOf(0) }
            var transitionCompletedLevelId by remember { mutableStateOf(1) }
            var transitionNextLevelId by remember { mutableStateOf(2) }

            CompositionLocalProvider(
                LocalLanguage provides currentLanguage,
                LocalSpeechManager provides speechManager
            ) {
                AndroidPermissionsTheme {
                    Crossfade(
                        targetState = currentScreen,
                        label = "screen_transitions"
                    ) { screen ->
                        when (screen) {
                            ScreenState.START -> {
                                StartScreen(
                                    language = currentLanguage,
                                    onLanguageChange = { currentLanguage = it },
                                    onStartGame = {
                                        currentScreen = ScreenState.DISCLAIMER
                                    },
                                    onLevelsClick = {
                                        currentScreen = ScreenState.LEVELS
                                    },
                                    onLabClick = {
                                        currentScreen = ScreenState.PERMISSIONS_LAB
                                    }
                                )
                            }
                            ScreenState.DISCLAIMER -> {
                                DisclaimerScreen(
                                    language = currentLanguage,
                                    onConfirm = {
                                        currentScreen = ScreenState.THEORY
                                    }
                                )
                            }
                            ScreenState.THEORY -> {
                                TheoryScreen(
                                    language = currentLanguage,
                                    onStartSimulation = {
                                        cumulativeScore = 0
                                        currentLevelId = 1
                                        currentScreen = ScreenState.GAMEPLAY
                                    }
                                )
                            }
                            ScreenState.LEVELS -> {
                                LevelsScreen(
                                    language = currentLanguage,
                                    onBackClick = {
                                        currentScreen = ScreenState.START
                                    },
                                    onLevelSelect = { selectedLevelId ->
                                        cumulativeScore = 0
                                        currentLevelId = selectedLevelId
                                        currentScreen = ScreenState.GAMEPLAY
                                    }
                                )
                            }
                            ScreenState.GAMEPLAY -> {
                                GameScreen(
                                    levelId = currentLevelId,
                                    currentScore = cumulativeScore,
                                    language = currentLanguage,
                                    onNavigateBack = {
                                        currentScreen = ScreenState.START
                                    },
                                    onGameFinished = { scoreDelta ->
                                        cumulativeScore += scoreDelta
                                        
                                        // Check if there is a next level
                                        val nextLevel = GameData.levels.firstOrNull { it.id == currentLevelId + 1 }
                                        if (nextLevel != null) {
                                            transitionCompletedLevelId = currentLevelId
                                            transitionNextLevelId = nextLevel.id
                                            currentScreen = ScreenState.LEVEL_TRANSITION
                                        } else {
                                            currentScreen = ScreenState.ENDING
                                        }
                                    }
                                )
                            }
                            ScreenState.LEVEL_TRANSITION -> {
                                val nextLevel = remember(transitionNextLevelId) {
                                    GameData.levels.firstOrNull { it.id == transitionNextLevelId } ?: GameData.levels.first()
                                }
                                LevelTransitionScreen(
                                    completedLevelId = transitionCompletedLevelId,
                                    nextLevelId = transitionNextLevelId,
                                    nextLevelTitle = nextLevel.title.get(currentLanguage),
                                    currentScore = cumulativeScore,
                                    language = currentLanguage,
                                    onStartNextLevel = {
                                        currentLevelId = transitionNextLevelId
                                        currentScreen = ScreenState.GAMEPLAY
                                    }
                                )
                            }
                            ScreenState.ENDING -> {
                                EndingScreen(
                                    score = cumulativeScore,
                                    language = currentLanguage,
                                    onRestartClick = {
                                        currentScreen = ScreenState.START
                                    }
                                )
                            }
                            ScreenState.PERMISSIONS_LAB -> {
                                PermissionsLabScreen(
                                    language = currentLanguage,
                                    onBackClick = {
                                        currentScreen = ScreenState.START
                                    },
                                    onOpenAuditor = {
                                        currentScreen = ScreenState.APP_AUDITOR
                                    }
                                )
                            }
                            ScreenState.APP_AUDITOR -> {
                                AppAuditorScreen(
                                    language = currentLanguage,
                                    onBackClick = {
                                        currentScreen = ScreenState.PERMISSIONS_LAB
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        speechManager.shutdown()
        super.onDestroy()
    }
}