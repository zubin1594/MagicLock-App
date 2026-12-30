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

val LocalClayPalette = staticCompositionLocalOf { LightClayPalette }

object ClayTheme {
    val colors: ClayPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalClayPalette.current
}

private val MagicLockClayLightScheme = lightColorScheme(
    primary = RoyalNavy,
    onPrimary = Color.White,
    primaryContainer = BrandNavy,
    onPrimaryContainer = SoftBlueTint,
    secondary = WarmBrassDark,
    onSecondary = Color.White,
    secondaryContainer = WarmBrass,
    onSecondaryContainer = WarmBrassOnContainer,
    tertiary = DeepTeal,
    onTertiary = Color.White,
    tertiaryContainer = DeepTealContainer,
    onTertiaryContainer = OnDeepTealContainer,
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
    background = ClayCanvas,
    onBackground = InkPrimary,
    surface = ClayCanvas,
    onSurface = InkPrimary,
    surfaceVariant = SoftBlueTint,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = ClayCardTop,
    surfaceContainerLow = ClayInputSurface,
    surfaceContainer = ClaySurfaceContainer,
    surfaceContainerHigh = ClaySurfaceHigh,
    surfaceContainerHighest = ClaySurfaceHighest,
    outline = InkMuted,
    outlineVariant = HairlineSoft
)

private val MagicLockClayDarkScheme = darkColorScheme(
    primary = DarkAccentBlue,
    onPrimary = Color(0xFF092856),
    primaryContainer = BrandNavy,
    onPrimaryContainer = SoftBlueTint,
    secondary = DarkWarmBrass,
    onSecondary = WarmBrassOnContainer,
    secondaryContainer = Color(0xFF8C5100),
    onSecondaryContainer = Color(0xFFFFE8D5),
    tertiary = DarkTealAccent,
    onTertiary = Color(0xFF003730),
    tertiaryContainer = Color(0xFF00473E),
    onTertiaryContainer = Color(0xFF9FF2E1),
    error = ErrorBright,
    onError = Color(0xFF690005),
    errorContainer = DarkErrorContainer,
    onErrorContainer = ErrorContainer,
    background = DarkClayCanvas,
    onBackground = DarkInkPrimary,
    surface = DarkClayCanvas,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkClaySurfaceHigh,
    onSurfaceVariant = DarkInkSecondary,
    surfaceContainerLowest = Color(0xFF0D0E12),
    surfaceContainerLow = DarkClayInputSurface,
    surfaceContainer = DarkClaySurfaceContainer,
    surfaceContainerHigh = DarkClaySurfaceHigh,
    surfaceContainerHighest = DarkClaySurfaceHighest,
    outline = DarkInkMuted,
    outlineVariant = DarkHairlineSoft
)

val MagicLockShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MagicLockTheme(
    darkTheme: Boolean = false,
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
    val colorScheme = if (darkTheme) MagicLockClayDarkScheme else MagicLockClayLightScheme

    CompositionLocalProvider(LocalClayPalette provides clayPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MagicLockTypography,
            shapes = MagicLockShapes,
            content = content
        )
    }
}
