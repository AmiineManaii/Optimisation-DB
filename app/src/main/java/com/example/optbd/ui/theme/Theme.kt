package com.example.optbd.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = Primary80,
    onPrimary = Neutral10,
    primaryContainer = Primary20,
    onPrimaryContainer = Primary80,

    secondary = Secondary80,
    onSecondary = Neutral10,
    secondaryContainer = Secondary20,
    onSecondaryContainer = Secondary80,

    tertiary = Tertiary80,
    onTertiary = Neutral10,
    tertiaryContainer = Tertiary20,
    onTertiaryContainer = Tertiary80,

    error = Error,
    onError = Color.White,
    errorContainer = ErrorContainer,
    onErrorContainer = Neutral10,

    background = BackgroundDark,
    onBackground = Neutral90,

    surface = SurfaceDark,
    onSurface = Neutral90,
    surfaceVariant = Neutral20,
    onSurfaceVariant = Neutral70,

    outline = Neutral50,
    outlineVariant = Neutral30,

    inverseSurface = Neutral90,
    inverseOnSurface = Neutral10,
    inversePrimary = Primary40
)

private val LightColorScheme = lightColorScheme(
    primary = Primary40,
    onPrimary = Color.White,
    primaryContainer = Primary80,
    onPrimaryContainer = Primary20,

    secondary = Secondary40,
    onSecondary = Color.White,
    secondaryContainer = Secondary80,
    onSecondaryContainer = Secondary20,

    tertiary = Tertiary40,
    onTertiary = Color.White,
    tertiaryContainer = Tertiary80,
    onTertiaryContainer = Tertiary20,

    error = Error,
    onError = Color.White,
    errorContainer = ErrorContainer,
    onErrorContainer = Neutral10,

    background = BackgroundLight,
    onBackground = Neutral10,

    surface = SurfaceLight,
    onSurface = Neutral10,
    surfaceVariant = Neutral90,
    onSurfaceVariant = Neutral40,

    outline = Neutral50,
    outlineVariant = Neutral70,

    inverseSurface = Neutral20,
    inverseOnSurface = Neutral90,
    inversePrimary = Primary80
)

@Composable
fun OptBDTheme(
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

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}