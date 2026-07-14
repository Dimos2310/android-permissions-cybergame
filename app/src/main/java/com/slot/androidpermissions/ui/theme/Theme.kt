package com.slot.androidpermissions.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val CyberColorScheme = darkColorScheme(
    primary = CyberCyan,
    onPrimary = CyberDarkBg,
    primaryContainer = CyberCyanDark,
    onPrimaryContainer = CyberTextPrimary,
    secondary = CyberPurple,
    onSecondary = CyberDarkBg,
    secondaryContainer = CyberPurpleDark,
    onSecondaryContainer = CyberTextPrimary,
    tertiary = CyberGreen,
    onTertiary = CyberDarkBg,
    background = CyberDarkBg,
    onBackground = CyberTextPrimary,
    surface = CyberDarkSurface,
    onSurface = CyberTextPrimary,
    surfaceVariant = CyberDarkCard,
    onSurfaceVariant = CyberTextSecondary,
    error = CyberRed,
    onError = Color.White,
    outline = CyberTextMuted
)

@Composable
fun AndroidPermissionsTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = CyberColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = CyberDarkBg.toArgb()
            window.navigationBarColor = CyberDarkBg.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}