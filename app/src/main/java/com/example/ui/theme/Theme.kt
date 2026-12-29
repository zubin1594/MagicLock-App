package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val MagicLockBrutalDarkScheme = darkColorScheme(
    primary = NeonAqua,
    onPrimary = ObsidianBg,
    primaryContainer = BrandTeal,
    onPrimaryContainer = PureWhite,
    secondary = GlossyRed,
    onSecondary = PureWhite,
    secondaryContainer = GlossyRedSoft,
    onSecondaryContainer = GlossyRedTop,
    tertiary = NeonAquaBright,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = PureWhite,
    surface = CharcoalSurface,
    onSurface = PureWhite,
    surfaceVariant = CharcoalHigh,
    onSurfaceVariant = CoolGrey,
    outline = BrutalBorderStrong,
    outlineVariant = BrutalBorder,
    error = GlossyRed,
    onError = PureWhite,
    errorContainer = StatusAlertBg,
    onErrorContainer = GlossyRedTop
)

// 100% Square Neo-Brutalist Shapes (0-2dp max)
private val MagicLockBrutalShapes = Shapes(
    extraSmall = RoundedCornerShape(0.dp),
    small = RoundedCornerShape(2.dp),
    medium = RoundedCornerShape(2.dp),
    large = RoundedCornerShape(2.dp),
    extraLarge = RoundedCornerShape(4.dp)
)

@Composable
fun MagicLockTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val insetsController = WindowCompat.getInsetsController(window, view)
            // Always dark mode: light status & nav bar icons on Deep Obsidian #09090B
            insetsController.isAppearanceLightStatusBars = false
            insetsController.isAppearanceLightNavigationBars = false
            @Suppress("DEPRECATION")
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            @Suppress("DEPRECATION")
            window.navigationBarColor = android.graphics.Color.TRANSPARENT
        }
    }

    MaterialTheme(
        colorScheme = MagicLockBrutalDarkScheme,
        typography = MagicLockTypography,
        shapes = MagicLockBrutalShapes,
        content = content
    )
}
