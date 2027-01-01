package com.example.ui.components

import android.os.Build
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.example.ui.theme.ClayTheme

/**
 * Unified frosted glass modal tokens used across every Dialog and ModalBottomSheet
 * in Magic Lock for crisp contrast, consistent scrim dimming, and subtle theme borders.
 */
object FrostedModalDefaults {
    val ScrimColor: Color = Color.Black.copy(alpha = 0.65f)
    val DialogShape: RoundedCornerShape = RoundedCornerShape(28.dp)
    val SheetShape: RoundedCornerShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

    // High-opacity frosted glass surfaces matching exact dark/light readability targets
    fun surfaceColor(isDark: Boolean): Color =
        if (isDark) Color(0xE60E0E10) else Color(0xEBFFFFFF)

    fun sheenBrush(isDark: Boolean, cornerGlint: Color, accentSoftBg: Color): Brush =
        Brush.linearGradient(
            0f to cornerGlint.copy(alpha = if (isDark) 0.12f else 0.72f),
            0.42f to Color.Transparent,
            1f to accentSoftBg.copy(alpha = if (isDark) 0.16f else 0.10f)
        )

    fun borderBrush(
        isDark: Boolean,
        accentRing: Color,
        frameBorder: Color,
        useAccentBorder: Boolean = true
    ): Brush {
        val topHighlight = if (useAccentBorder) {
            accentRing.copy(alpha = if (isDark) 0.68f else 0.56f)
        } else {
            frameBorder.copy(alpha = if (isDark) 0.65f else 0.85f)
        }
        val midSheen = if (useAccentBorder) {
            frameBorder.copy(alpha = if (isDark) 0.48f else 0.65f)
        } else {
            frameBorder.copy(alpha = if (isDark) 0.35f else 0.45f)
        }
        val endTint = if (useAccentBorder) {
            accentRing.copy(alpha = if (isDark) 0.34f else 0.28f)
        } else {
            frameBorder.copy(alpha = if (isDark) 0.25f else 0.35f)
        }
        return Brush.linearGradient(
            0f to topHighlight,
            0.5f to midSheen,
            1f to endTint
        )
    }
}

/**
 * Applies native Android 12+ (API 31+) window blur behind a Compose [Dialog] when supported,
 * while removing the platform's default dim flag so our unified [FrostedModalDefaults.ScrimColor]
 * controls the exact 0.65f dimmed backdrop across all Android versions.
 */
@Composable
fun ApplyDialogBlurEffect(blurRadiusPx: Int = 24) {
    val view = LocalView.current
    DisposableEffect(view, blurRadiusPx) {
        runCatching {
            val window = (view.parent as? DialogWindowProvider)?.window ?: return@runCatching
            window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            window.setDimAmount(0f)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val wm = view.context.getSystemService(WindowManager::class.java)
                val blurSupported = wm?.isCrossWindowBlurEnabled == true
                if (blurSupported) {
                    val safeRadius = blurRadiusPx.coerceIn(0, 24)
                    window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                    val params = window.attributes
                    if (params.blurBehindRadius != safeRadius) {
                        params.blurBehindRadius = safeRadius
                        window.attributes = params
                    }
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                }
            }
        }
        onDispose {}
    }
}

/**
 * Reusable high-contrast frosted glass dialog container for all app alerts,
 * confirmations, auth popups, and detail modals.
 */
@Composable
fun FrostedModalDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    dismissOnBackPress: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    maxWidth: Dp = 460.dp,
    horizontalPadding: Dp = 20.dp,
    verticalPadding: Dp = 24.dp,
    contentPadding: PaddingValues = PaddingValues(22.dp),
    scrollable: Boolean = false,
    useAccentBorder: Boolean = true,
    testTag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = ClayTheme.colors
    val isDark = palette.isDark
    val surfaceColor = FrostedModalDefaults.surfaceColor(isDark)
    val sheenBrush = remember(isDark, palette.cornerGlint, palette.accentSoftBg) {
        FrostedModalDefaults.sheenBrush(isDark, palette.cornerGlint, palette.accentSoftBg)
    }
    val borderBrush = remember(isDark, palette.accentRing, palette.frameBorder, useAccentBorder) {
        FrostedModalDefaults.borderBrush(isDark, palette.accentRing, palette.frameBorder, useAccentBorder)
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = dismissOnBackPress,
            dismissOnClickOutside = dismissOnClickOutside
        )
    ) {
        ApplyDialogBlurEffect()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FrostedModalDefaults.ScrimColor)
                .then(
                    if (dismissOnClickOutside) {
                        Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onDismissRequest
                        )
                    } else {
                        Modifier
                    }
                )
                .imePadding()
                .padding(horizontal = horizontalPadding, vertical = verticalPadding),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .widthIn(max = maxWidth)
                    .shadow(
                        elevation = 24.dp,
                        shape = FrostedModalDefaults.DialogShape,
                        ambientColor = Color.Black.copy(alpha = if (isDark) 0.72f else 0.24f),
                        spotColor = Color.Black.copy(alpha = if (isDark) 0.72f else 0.24f)
                    )
                    .clip(FrostedModalDefaults.DialogShape)
                    .background(surfaceColor)
                    .background(sheenBrush)
                    .border(
                        width = 1.25.dp,
                        brush = borderBrush,
                        shape = FrostedModalDefaults.DialogShape
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            ) {
                CompositionLocalProvider(LocalContentColor provides palette.inkPrimary) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (scrollable) Modifier.verticalScroll(rememberScrollState())
                                else Modifier
                            )
                            .padding(contentPadding),
                        content = content
                    )
                }
            }
        }
    }
}
