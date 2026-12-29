package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val MagicLockLightColors = lightColorScheme(
    primary = VibrantIndigo,
    onPrimary = Color.White,
    primaryContainer = VibrantIndigoSoft,
    onPrimaryContainer = VibrantIndigo,
    secondary = BrandTeal,
    onSecondary = Color.White,
    secondaryContainer = AccentAquaSoft,
    onSecondaryContainer = BrandTealDark,
    tertiary = SunsetCoral,
    onTertiary = Color.White,
    background = CanvasBg,
    onBackground = InkPrimary,
    surface = CardWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = InkSecondary,
    outline = CardBorder,
    outlineVariant = CardBorderStrong,
    error = BerryRose,
    onError = Color.White,
    errorContainer = BerryRoseSoft,
    onErrorContainer = BerryRose
)

private val MagicLockDarkColors = darkColorScheme(
    primary = AccentAqua,
    onPrimary = DarkCanvas,
    primaryContainer = BrandTealDark,
    onPrimaryContainer = AccentAquaSoft,
    secondary = VibrantIndigo,
    onSecondary = Color.White,
    secondaryContainer = DarkSurfaceHigh,
    onSecondaryContainer = DarkInk,
    tertiary = SunsetCoral,
    onTertiary = DarkCanvas,
    background = DarkCanvas,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = Color(0xFFFF8A80),
    onError = Color(0xFF410002),
    errorContainer = Color(0xFF5A1A1A),
    onErrorContainer = Color(0xFFFFDAD6)
)

val MagicLockShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MagicLockTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MagicLockDarkColors else MagicLockLightColors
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MagicLockTypography,
        shapes = MagicLockShapes,
        content = content
    )
}
