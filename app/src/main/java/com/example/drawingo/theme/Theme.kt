package com.example.drawingo.theme

import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

enum class DrawingoThemeMode(val label: String) {
    LIGHT("Light"),
    SYSTEM("System"),
    DARK("Dark")
}

val LocalDrawingoDarkTheme = staticCompositionLocalOf { false }
val LocalReducedMotion = staticCompositionLocalOf { false }

private val DrawingoLightColorScheme = lightColorScheme(
    primary = IrisGlossMid,
    onPrimary = CloudWhite,
    primaryContainer = Color(0xFFF1EBFB),
    onPrimaryContainer = InkPrimary,
    secondary = InkPrimary,
    onSecondary = CloudWhite,
    secondaryContainer = AlabasterWell,
    onSecondaryContainer = InkPrimary,
    tertiary = IrisGlossTop,
    onTertiary = CloudWhite,
    tertiaryContainer = Color(0xFFF1EBFB),
    onTertiaryContainer = InkPrimary,
    background = PorcelainBase,
    onBackground = InkPrimary,
    surface = PorcelainElevated,
    onSurface = InkPrimary,
    surfaceVariant = AlabasterWell,
    onSurfaceVariant = InkMuted,
    outline = PorcelainRimStrong,
    outlineVariant = PorcelainBorder,
    error = Color(0xFFC62A2F),
    onError = CloudWhite
)

private val DrawingoDarkColorScheme = darkColorScheme(
    primary = IrisDarkTop,
    onPrimary = CloudWhite,
    primaryContainer = Color(0xFF3A2B56),
    onPrimaryContainer = Color(0xFFF1EBFB),
    secondary = Color(0xFFC9BED6),
    onSecondary = Color(0xFF1A1426),
    secondaryContainer = ObsidianWell,
    onSecondaryContainer = CloudWhite,
    tertiary = Color(0xFFC5B5D9),
    onTertiary = Color(0xFF1A1426),
    tertiaryContainer = Color(0xFF332947),
    onTertiaryContainer = Color(0xFFF1EBFB),
    background = ObsidianBlack,
    onBackground = CloudWhite,
    surface = MidnightIndigo,
    onSurface = CloudWhite,
    surfaceVariant = ObsidianWell,
    onSurfaceVariant = ObsidianInkMuted,
    outline = Color(0xFF6B738F),
    outlineVariant = ObsidianBorder,
    error = Color(0xFFF06469),
    onError = Color(0xFF2B0A0C)
)

@Composable
fun DrawingoTheme(
    themeMode: DrawingoThemeMode = DrawingoThemeMode.LIGHT,
    dynamicColor: Boolean = false,
    reducedMotionOverride: Boolean? = null,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val darkTheme = when (themeMode) {
        DrawingoThemeMode.SYSTEM -> isSystemInDarkTheme()
        DrawingoThemeMode.LIGHT -> false
        DrawingoThemeMode.DARK -> true
    }
    val systemReducedMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }
    val reducedMotion = reducedMotionOverride ?: systemReducedMotion

    val colorScheme =
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            darkTheme -> DrawingoDarkColorScheme
            else -> DrawingoLightColorScheme
        }

    CompositionLocalProvider(
        LocalDrawingoDarkTheme provides darkTheme,
        LocalReducedMotion provides reducedMotion
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
