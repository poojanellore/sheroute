package com.example.ui.theme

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

private val DarkColorScheme =
  darkColorScheme(
    primary = SheRoutePrimaryLight,
    onPrimary = Color.Black,
    primaryContainer = SheRoutePrimaryDark,
    onPrimaryContainer = Color.White,
    secondary = SheRouteSecondaryLight,
    onSecondary = Color.Black,
    background = Color(0xFF191217),
    surface = Color(0xFF241A22),
    onBackground = Color(0xFFF0E5EC),
    onSurface = Color(0xFFF0E5EC),
    surfaceVariant = Color(0xFF332530),
    onSurfaceVariant = Color(0xFFD3C2CD)
  )

private val LightColorScheme =
  lightColorScheme(
    primary = SheRoutePrimary,
    onPrimary = Color.White,
    primaryContainer = SheRouteCardPink,
    onPrimaryContainer = SheRoutePrimaryDark,
    secondary = SheRouteSecondary,
    onSecondary = Color.White,
    secondaryContainer = SheRouteCardPurple,
    onSecondaryContainer = SafetyScorePurple,
    background = SheRouteBackground,
    surface = SheRouteSurface,
    onBackground = TextDark,
    onSurface = TextDark,
    surfaceVariant = SheRouteCardPink,
    onSurfaceVariant = TextMuted,
    outline = DividerColor
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        window.statusBarColor = colorScheme.background.toArgb()
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
      }
    }
  }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

