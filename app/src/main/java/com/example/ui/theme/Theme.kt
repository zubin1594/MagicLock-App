package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val MagicLockClayLightScheme = lightColorScheme(
    primary = RoyalNavy,
    onPrimary = ClayCardTop,
    primaryContainer = BrandNavy,
    onPrimaryContainer = SoftBlueTint,
    secondary = WarmBrassDark,
    onSecondary = ClayCardTop,
    secondaryContainer = WarmBrass,
    onSecondaryContainer = WarmBrassOnContainer,
    tertiary = DeepTeal,
    onTertiary = ClayCardTop,
    tertiaryContainer = DeepTealContainer,
    onTertiaryContainer = OnDeepTealContainer,
    error = ErrorCrimson,
    onError = ClayCardTop,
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

val MagicLockShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MagicLockTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = true
                isAppearanceLightNavigationBars = true
            }
        }
    }

    MaterialTheme(
        colorScheme = MagicLockClayLightScheme,
        typography = MagicLockTypography,
        shapes = MagicLockShapes,
        content = content
    )
}
