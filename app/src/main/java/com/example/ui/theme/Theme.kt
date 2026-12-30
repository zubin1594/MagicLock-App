package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val LocalClayPalette = staticCompositionLocalOf { DarkClayPalette }

object ClayTheme {
    val colors: ClayPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalClayPalette.current
}

private val MagicLockMinimalLightScheme = lightColorScheme(
    primary = AccentLightModeInk,
    onPrimary = Color.White,
    primaryContainer = AccentLime,
    onPrimaryContainer = AccentOnGradient,
    secondary = AccentDarkYellow,
    onSecondary = AccentOnGradient,
    secondaryContainer = Color(0xFFECFCCB),
    onSecondaryContainer = Color(0xFF365314),
    tertiary = AccentNeon,
    onTertiary = AccentOnGradient,
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
    background = MinimalLightCanvas,
    onBackground = LightTextPrimary,
    surface = MinimalLightCanvas,
    onSurface = LightTextPrimary,
    surfaceVariant = Color(0xFFE4E6EB),
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF9FAFB),
    surfaceContainer = Color(0xFFF0F1F4),
    surfaceContainerHigh = Color(0xFFE8EAEE),
    surfaceContainerHighest = Color(0xFFDFE1E6),
    outline = LightTextMuted,
    outlineVariant = LightRimBorder
)

private val MagicLockPitchBlackScheme = darkColorScheme(
    primary = AccentNeon,
    onPrimary = AccentOnGradient,
    primaryContainer = AccentLime,
    onPrimaryContainer = AccentOnGradient,
    secondary = AccentDarkYellow,
    onSecondary = AccentOnGradient,
    secondaryContainer = Color(0xFF283600),
    onSecondaryContainer = Color(0xFFD9F99D),
    tertiary = AccentLime,
    onTertiary = AccentOnGradient,
    error = ErrorBright,
    onError = Color(0xFF450A0A),
    errorContainer = DarkErrorContainer,
    onErrorContainer = ErrorContainer,
    background = PitchBlackCanvas,
    onBackground = DarkTextPrimary,
    surface = PitchBlackCanvas,
    onSurface = DarkTextPrimary,
    surfaceVariant = Color(0xFF141414),
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF0A0A0A),
    surfaceContainer = Color(0xFF121212),
    surfaceContainerHigh = Color(0xFF1A1A1A),
    surfaceContainerHighest = Color(0xFF242424),
    outline = DarkTextMuted,
    outlineVariant = DarkRimBorder
)

val MagicLockShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun MagicLockTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    val clayPalette = if (darkTheme) DarkClayPalette else LightClayPalette
    val colorScheme = if (darkTheme) MagicLockPitchBlackScheme else MagicLockMinimalLightScheme

    CompositionLocalProvider(LocalClayPalette provides clayPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MagicLockTypography,
            shapes = MagicLockShapes,
            content = content
        )
    }
}
