package com.example.fitnesstrackerapp.ui.theme

import android.app.Activity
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

private val DarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    secondary = NeonGreen,
    tertiary = BrightCoral,
    background = SlateDarkBg,
    surface = SlateDarkSurface,
    onPrimary = SlateDarkBg,
    onSecondary = SlateDarkBg,
    onTertiary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
    surfaceVariant = SlateDarkBorder,
    onSurfaceVariant = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = PremiumTeal,
    secondary = NeonGreen,
    tertiary = BrightCoral,
    background = SoftGray,
    surface = PureWhite,
    onPrimary = PureWhite,
    onSecondary = TextDark,
    onTertiary = PureWhite,
    onBackground = TextDark,
    onSurface = TextDark,
    surfaceVariant = BorderLight,
    onSurfaceVariant = TextDark
)

@Composable
fun FItnessTrackerAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Set to false to enforce our custom design colors
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}