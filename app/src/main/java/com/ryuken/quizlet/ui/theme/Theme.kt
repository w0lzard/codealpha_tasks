package com.ryuken.quizlet.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = VibrantBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1A237E),
    onPrimaryContainer = Color(0xFFE3F2FD),
    secondary = VibrantTeal,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF004D40),
    onSecondaryContainer = Color(0xFFE0F2F1),
    tertiary = VibrantOrange,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE65100),
    onTertiaryContainer = Color(0xFFFFF3E0),
    background = WarmGrey10,
    onBackground = WarmGrey95,
    surface = WarmGrey10,
    onSurface = WarmGrey95,
    surfaceVariant = WarmGrey20,
    onSurfaceVariant = WarmGrey90,
    outline = Color(0xFF938F99),
    surfaceContainer = Color(0xFF2A2930),
    surfaceContainerHigh = Color(0xFF3A3A42),
    surfaceContainerHighest = Color(0xFF4A4A52),
    surfaceContainerLow = Color(0xFF232329),
    surfaceContainerLowest = WarmGrey10
)

private val LightColorScheme = lightColorScheme(
    primary = VibrantBlue,
    onPrimary = Color.White,
    primaryContainer = SurfaceTintBlue,
    onPrimaryContainer = Color(0xFF0D47A1),
    secondary = VibrantTeal,
    onSecondary = Color.White,
    secondaryContainer = SurfaceTintTeal,
    onSecondaryContainer = Color(0xFF006064),
    tertiary = VibrantOrange,
    onTertiary = Color.White,
    tertiaryContainer = SurfaceTintOrange,
    onTertiaryContainer = Color(0xFFBF360C),
    background = Color(0xFFFFFBFF),
    onBackground = WarmGrey10,
    surface = Color(0xFFFFFBFF),
    onSurface = WarmGrey10,
    surfaceVariant = WarmGrey95,
    onSurfaceVariant = Color(0xFF49454F),
    outline = Color(0xFF79747E),
    surfaceContainer = Color(0xFFF7F2FA),
    surfaceContainerHigh = Color(0xFFECE6F0),
    surfaceContainerHighest = Color(0xFFE6E0E9),
    surfaceContainerLow = Color(0xFFFDF7FF),
    surfaceContainerLowest = Color.White
)

@Composable
fun QuizletTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}