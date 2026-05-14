package com.shaalevikas.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9FBEF),
    onPrimaryContainer = Color(0xFF063F35),
    secondary = DeepBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDDEBFF),
    onSecondaryContainer = Color(0xFF092445),
    tertiary = AchievementGold,
    onTertiary = Ink900,
    background = WarmWhite,
    onBackground = Ink900,
    surface = Color.White,
    onSurface = Ink900,
    surfaceVariant = SoftMist,
    onSurfaceVariant = Ink700,
    error = CoralSignal,
    onError = Color.White,
    outline = Slate300
)

private val DarkColors = darkColorScheme(
    primary = MintGreen,
    onPrimary = Color(0xFF053B31),
    primaryContainer = Color(0xFF0C594B),
    onPrimaryContainer = Color(0xFFBDF8E1),
    secondary = Color(0xFF93C5FD),
    onSecondary = Color(0xFF08233F),
    secondaryContainer = Color(0xFF164B7D),
    onSecondaryContainer = Color(0xFFDDEBFF),
    tertiary = AchievementGold,
    onTertiary = Ink900,
    background = Ink900,
    onBackground = Color(0xFFE5EEF8),
    surface = DarkSurface,
    onSurface = Color(0xFFE5EEF8),
    surfaceVariant = DarkPanel,
    onSurfaceVariant = Color(0xFFC7D2E3),
    error = Color(0xFFFF9B9B),
    onError = Ink900,
    outline = Color(0xFF435168)
)

@Composable
fun ShaaleVikasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colors,
        typography = AppTypography,
        content = content
    )
}
