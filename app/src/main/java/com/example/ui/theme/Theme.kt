package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.ReadOnlyComposable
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
    primary = FieryCrimson,
    onPrimary = Color.White,
    primaryContainer = FieryDarkRed,
    onPrimaryContainer = Color.White,
    secondary = FieryOrange,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFEDD5),
    onSecondaryContainer = FieryDarkRed,
    tertiary = FieryOrange,
    onTertiary = Color.White,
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
    primary = FieryOrange,
    onPrimary = Color.White,
    primaryContainer = FieryCrimson,
    onPrimaryContainer = Color.White,
    secondary = FieryCrimson,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF2B0B0B),
    onSecondaryContainer = Color(0xFFFFEDD5),
    tertiary = FieryDarkRed,
    onTertiary = Color.White,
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
        DisposableEffect(view, darkTheme) {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.decorView.setBackgroundColor(
                    if (darkTheme) 0xFF000000.toInt() else 0xFFF4F5F7.toInt()
                )
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
            onDispose {}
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
