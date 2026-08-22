package com.example.smartbillingsystem1.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = AppleBlueDark,
    onPrimary = iOSBackgroundDark,
    primaryContainer = AppleBlueContainerDark,
    onPrimaryContainer = AppleBlueDark,
    secondary = AppleGreenDark,
    onSecondary = iOSBackgroundDark,
    secondaryContainer = AppleGreenContainerDark,
    onSecondaryContainer = AppleGreenDark,
    background = iOSBackgroundDark,
    onBackground = iOSTextPrimaryDark,
    surface = iOSSurfaceDark,
    onSurface = iOSTextPrimaryDark,
    surfaceVariant = iOSSurfaceVariantDark,
    onSurfaceVariant = iOSTextSecondaryDark,
    outline = iOSBorderDark,
    outlineVariant = iOSBorderDark,
    error = AppleRedDark,
    onError = iOSBackgroundDark
)

private val LightColorScheme = lightColorScheme(
    primary = AppleBlue,
    onPrimary = iOSSurfaceLight,
    primaryContainer = AppleBlueContainerLight,
    onPrimaryContainer = AppleBlue,
    secondary = AppleGreen,
    onSecondary = iOSSurfaceLight,
    secondaryContainer = AppleGreenContainerLight,
    onSecondaryContainer = AppleGreen,
    background = iOSBackgroundLight,
    onBackground = iOSTextPrimaryLight,
    surface = iOSSurfaceLight,
    onSurface = iOSTextPrimaryLight,
    surfaceVariant = iOSSurfaceVariantLight,
    onSurfaceVariant = iOSTextSecondaryLight,
    outline = iOSBorderLight,
    outlineVariant = iOSBorderLight,
    error = AppleRed,
    onError = iOSSurfaceLight
)

@Composable
fun SmartBillingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
