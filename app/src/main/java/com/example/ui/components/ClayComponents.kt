package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.FieryCrimson
import com.example.ui.theme.FieryDarkRed
import com.example.ui.theme.FieryOrange

val ClayCardShape = RoundedCornerShape(24.dp)
val ClayHeroShape = RoundedCornerShape(30.dp)
val ClayInputShape = RoundedCornerShape(16.dp)
val ClayPillShape = RoundedCornerShape(999.dp)

/**
 * Pure solid monochrome canvas with ZERO background gradients (exact match to HTML).
 * Pitch Black (#000000) in dark mode, Minimal Light (#F4F5F7) in light mode.
 */
@Composable
fun ClayCanvasBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = ClayTheme.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas),
        content = content
    )
}

/**
 * Draws the 4-corner peeled glass specular glints and subtle inner recess highlight
 * matching `.peeled-glass::before` and `inset` shadows from Magic Lock Dealer App UI.html.
 */
fun Modifier.peeledCornerGlints(
    glintColor: Color,
    topHighlight: Color,
    bottomBevel: Color,
    peelShadow: Color,
    cornerRadiusDp: Dp = 24.dp
): Modifier = this.drawWithContent {
    drawContent()
    val r = cornerRadiusDp.toPx().coerceAtMost(size.minDimension / 2f)
    val glintRadius = (size.minDimension * 0.42f).coerceAtLeast(36f)
    val glint = glintColor.copy(alpha = glintColor.alpha * 0.72f)

    // 4-corner radial specular glints
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(glint, Color.Transparent),
            center = Offset(0f, 0f),
            radius = glintRadius
        ),
        center = Offset(0f, 0f),
        radius = glintRadius
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(glint, Color.Transparent),
            center = Offset(size.width, 0f),
            radius = glintRadius
        ),
        center = Offset(size.width, 0f),
        radius = glintRadius
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(glint.copy(alpha = glint.alpha * 0.65f), Color.Transparent),
            center = Offset(0f, size.height),
            radius = glintRadius * 0.9f
        ),
        center = Offset(0f, size.height),
        radius = glintRadius * 0.9f
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(glint.copy(alpha = glint.alpha * 0.65f), Color.Transparent),
            center = Offset(size.width, size.height),
            radius = glintRadius * 0.9f
        ),
        center = Offset(size.width, size.height),
        radius = glintRadius * 0.9f
    )

    // Crisp inner top specular rim & bottom peeled bevel
    drawLine(
        brush = Brush.horizontalGradient(
            0f to Color.Transparent,
            0.2f to topHighlight,
            0.8f to topHighlight,
            1f to Color.Transparent
        ),
        start = Offset(r * 0.6f, 1.2f),
        end = Offset(size.width - r * 0.6f, 1.2f),
        strokeWidth = 1.5f
    )
    drawLine(
        brush = Brush.horizontalGradient(
            0f to Color.Transparent,
            0.25f to bottomBevel,
            0.75f to bottomBevel,
            1f to Color.Transparent
        ),
        start = Offset(r * 0.6f, size.height - 1.2f),
        end = Offset(size.width - r * 0.6f, size.height - 1.2f),
        strokeWidth = 1.2f
    )

    // Subtle angled corner peel lift strokes
    drawRoundRect(
        color = peelShadow.copy(alpha = peelShadow.alpha * 0.6f),
        topLeft = Offset(1f, 1f),
        size = Size(size.width - 2f, size.height - 2f),
        cornerRadius = CornerRadius(r, r),
        style = Stroke(width = 0.8f)
    )
}

/**
 * 4-Corner Peeled Glassmorphism Card matching `.peeled-glass` from Magic Lock Dealer App UI.html.
 * Highlighted state adds the fiery orange/red outline glow matching `.product-selected`.
 */
@Composable
fun ClayCard(
    modifier: Modifier = Modifier,
    shape: Shape = ClayCardShape,
    elevation: Dp = 14.dp,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    testTag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = ClayTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.98f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "peeledCardScale"
    )

    val clickMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interaction,
            indication = ripple(color = palette.accentPrimary.copy(alpha = 0.14f)),
            onClick = onClick
        )
    } else Modifier

    val tagMod = if (testTag != null) Modifier.testTag(testTag) else Modifier
    val borderColor = if (highlighted) palette.accentRing else palette.rimBorder
    val borderWidth = if (highlighted) 1.5.dp else 1.dp
    val shadowAmbient = if (highlighted) palette.accentGlow else palette.shadowAmbient
    val shadowSpot = if (highlighted) palette.accentGlow else palette.shadowSpot
    val cornerDp = if (shape == ClayHeroShape) 30.dp else 24.dp

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (highlighted) 18.dp else elevation,
                shape = shape,
                ambientColor = shadowAmbient,
                spotColor = shadowSpot,
                clip = false
            )
            .clip(shape)
            .background(palette.surfaceGlass)
            .peeledCornerGlints(
                glintColor = palette.cornerGlint,
                topHighlight = palette.innerTopHighlight,
                bottomBevel = palette.innerBottomBevel,
                peelShadow = palette.peelShadow,
                cornerRadiusDp = cornerDp
            )
            .border(width = borderWidth, color = borderColor, shape = shape)
            .then(clickMod)
            .then(tagMod)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * Primary CTA Button with the global app fiery accent gradient, crisp white text,
 * and a continuous left-to-right shimmer/shine highlight animation.
 */
@Composable
fun ClayPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    containerTop: Color? = null,
    containerBottom: Color? = null,
    contentColor: Color = Color.White,
    testTag: String? = null
) {
    val palette = ClayTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !isLoading) 0.98f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "accentBtnScale"
    )

    val shimmerProgressState = if (enabled && !isLoading) {
        val shimmerTransition = rememberInfiniteTransition(label = "ctaShimmerTransition")
        shimmerTransition.animateFloat(
            initialValue = -0.35f,
            targetValue = 1.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ctaShimmerProgress"
        )
    } else {
        null
    }

    val bgBrush = when {
        !enabled -> Brush.linearGradient(
            if (palette.isDark) listOf(Color(0xFF1E1E1E), Color(0xFF161616))
            else listOf(Color(0xFFD4D4D8), Color(0xFFE4E4E7))
        )
        containerTop != null && containerBottom != null -> Brush.linearGradient(
            listOf(containerTop, containerBottom)
        )
        else -> Brush.linearGradient(
            0f to FieryOrange,
            0.52f to FieryCrimson,
            1f to FieryDarkRed
        )
    }

    val glowColor = containerBottom?.copy(alpha = 0.40f) ?: palette.accentGlow

    Box(
        modifier = modifier
            .heightIn(min = 50.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (enabled) 12.dp else 0.dp,
                shape = ClayPillShape,
                ambientColor = glowColor,
                spotColor = glowColor,
                clip = false
            )
            .clip(ClayPillShape)
            .background(bgBrush)
            .drawWithContent {
                drawContent()
                val progress = shimmerProgressState?.value
                if (progress != null && enabled && !isLoading && size.width > 0f && size.height > 0f) {
                    val bandWidth = size.width * 0.34f
                    val centerX = size.width * progress
                    val shimmerBrush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.24f),
                            FieryOrange.copy(alpha = 0.20f),
                            Color.Transparent
                        ),
                        start = Offset(centerX - bandWidth, 0f),
                        end = Offset(centerX + bandWidth, size.height)
                    )
                    drawRect(brush = shimmerBrush)
                }
            }
            .then(
                if (enabled) {
                    Modifier.border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.26f),
                        shape = ClayPillShape
                    )
                } else {
                    Modifier.border(
                        width = 1.dp,
                        color = palette.rimBorder,
                        shape = ClayPillShape
                    )
                }
            )
            .clickable(
                enabled = enabled && !isLoading,
                interactionSource = interaction,
                indication = ripple(color = Color.White.copy(alpha = 0.25f)),
                onClick = onClick
            )
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 18.dp, vertical = 13.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = contentColor,
                strokeWidth = 2.4.dp
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (enabled) contentColor else palette.inkMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (enabled) contentColor else palette.inkMuted,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Secondary Peeled Glass Pill Button (`.peeled-pill .peeled-interactive`).
 */
@Composable
fun ClaySecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    contentColor: Color? = null,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val palette = ClayTheme.colors
    val fg = contentColor ?: palette.inkPrimary
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.98f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "peeledSecBtnScale"
    )

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = 8.dp,
                shape = ClayPillShape,
                ambientColor = palette.shadowAmbient,
                spotColor = palette.shadowSpot,
                clip = false
            )
            .clip(ClayPillShape)
            .background(if (pressed) palette.surfaceGlassHover else palette.surfaceGlass)
            .border(width = 1.dp, color = palette.rimBorder, shape = ClayPillShape)
            .drawBehind {
                drawLine(
                    color = palette.innerTopHighlight,
                    start = Offset(20f, 1f),
                    end = Offset(size.width - 20f, 1f),
                    strokeWidth = 1f
                )
            }
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = ripple(color = fg.copy(alpha = 0.12f)),
                onClick = onClick
            )
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) fg else palette.inkMuted,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(7.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) fg else palette.inkMuted,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Peeled Glass Icon Button (guaranteed >= 48.dp touch target).
 */
@Composable
fun ClayCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    iconTint: Color? = null,
    badgeCount: Int = 0,
    testTag: String? = null
) {
    val palette = ClayTheme.colors
    val bg = containerColor ?: palette.surfaceGlass
    val tint = iconTint ?: palette.inkPrimary
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = palette.shadowAmbient,
                spotColor = palette.shadowSpot,
                clip = false
            )
            .clip(shape)
            .background(bg)
            .border(width = 1.dp, color = palette.rimBorder, shape = shape)
            .clickable(
                onClick = onClick,
                indication = ripple(bounded = true, color = palette.accentPrimary.copy(alpha = 0.16f)),
                interactionSource = remember { MutableInteractionSource() }
            )
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(21.dp)
        )
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 8.dp)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(FieryOrange, FieryCrimson))
                    )
            )
        }
    }
}

/**
 * Magic Lock Logo Emblem inside a peeled glass rounded square.
 */
@Composable
fun MagicLockLogoTile(
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val palette = ClayTheme.colors
    val corner = if (size >= 72.dp) 22.dp else 14.dp
    val shape = RoundedCornerShape(corner)
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = palette.shadowAmbient,
                spotColor = palette.shadowSpot,
                clip = false
            )
            .clip(shape)
            .background(Color.White)
            .border(width = 1.dp, color = palette.rimBorder, shape = shape)
            .padding(size * 0.10f),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_magic_lock_logo),
            contentDescription = "Magic Lock logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun ClayTopHeader(
    title: String,
    subtitle: String,
    unreadCount: Int = 0,
    avatarModel: Any? = null,
    onBellClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val palette = ClayTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            MagicLockLogoTile(size = 42.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.inkPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (avatarModel != null) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(palette.accentSoftBg)
                        .border(1.5.dp, palette.accentRing.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = avatarModel,
                        contentDescription = "Profile avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            if (trailing != null) {
                trailing()
            } else if (onBellClick != null) {
                ClayCircleIconButton(
                    icon = Icons.Rounded.NotificationsNone,
                    contentDescription = "Broadcast alerts",
                    onClick = onBellClick,
                    badgeCount = unreadCount,
                    testTag = "header_alerts_button"
                )
            }
        }
    }
}

@Composable
fun ClayTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    supportingText: String? = null,
    isError: Boolean = false,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 4,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    testTag: String? = null
) {
    val palette = ClayTheme.colors
    Column(modifier = modifier.fillMaxWidth()) {
        if (label.isNotBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (isError) palette.errorText else palette.inkSecondary,
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
            )
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
            placeholder = if (placeholder.isNotBlank()) {
                { Text(placeholder, color = palette.inkMuted, style = MaterialTheme.typography.bodyMedium) }
            } else null,
            singleLine = singleLine,
            maxLines = maxLines,
            enabled = enabled,
            readOnly = readOnly,
            isError = isError,
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            shape = ClayInputShape,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.inkPrimary),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = palette.inputFocused,
                unfocusedContainerColor = palette.inputSurface,
                disabledContainerColor = palette.inputSurface.copy(alpha = 0.6f),
                errorContainerColor = palette.errorPillBg.copy(alpha = 0.3f),
                focusedBorderColor = palette.accentPrimary,
                unfocusedBorderColor = palette.rimBorder,
                disabledBorderColor = palette.rimBorder.copy(alpha = 0.5f),
                errorBorderColor = palette.errorText,
                cursorColor = palette.accentPrimary
            )
        )
        if (!supportingText.isNullOrBlank()) {
            Text(
                text = supportingText,
                style = MaterialTheme.typography.labelSmall,
                color = if (isError) palette.errorText else palette.inkMuted,
                modifier = Modifier.padding(start = 6.dp, top = 4.dp)
            )
        }
    }
}

@Composable
fun ClayStatusPill(
    text: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    val palette = ClayTheme.colors
    Surface(
        modifier = modifier.border(0.8.dp, palette.rimBorder, ClayPillShape),
        shape = ClayPillShape,
        color = backgroundColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun statusPillColors(status: String): Pair<Color, Color> {
    val palette = ClayTheme.colors
    return when (status.trim().lowercase()) {
        "paid", "dispatched", "closed", "active", "verified", "renewed" ->
            palette.successPillBg to palette.successPillFg
        "pending", "packing", "follow-up due", "follow_up_due", "unattended", "partial", "hot" ->
            palette.warningPillBg to palette.warningPillFg
        "overdue", "cancelled", "expired", "failed", "rejected", "urgent" ->
            palette.errorPillBg to palette.errorPillFg
        else -> palette.accentSoftBg to palette.accentPrimary
    }
}

/**
 * Filter Pill Chip matching `.peeled-pill` & `.pill-active` (fiery orange->red gradient).
 */
@Composable
fun ClayFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    val palette = ClayTheme.colors
    val activeBrush = Brush.linearGradient(
        0f to FieryOrange,
        0.55f to FieryCrimson,
        1f to FieryDarkRed
    )
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 38.dp)
            .then(
                if (selected) {
                    Modifier.shadow(
                        elevation = 8.dp,
                        shape = ClayPillShape,
                        ambientColor = palette.accentGlow,
                        spotColor = palette.accentGlow
                    )
                } else Modifier
            )
            .clip(ClayPillShape)
            .background(
                brush = if (selected) activeBrush else Brush.linearGradient(listOf(palette.surfaceGlass, palette.surfaceGlass))
            )
            .border(
                width = 1.dp,
                color = if (selected) Color.White.copy(alpha = 0.28f) else palette.rimBorder,
                shape = ClayPillShape
            )
            .clickable(onClick = onClick)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) Color.White else palette.inkSecondary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IndianStateDropdown(
    label: String,
    selectedState: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false,
    supportingText: String? = null,
    testTag: String? = null
) {
    val palette = ClayTheme.colors
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (isError) palette.errorText else palette.inkSecondary,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
        )
        ExposedDropdownMenuBox(
            expanded = expanded && enabled,
            onExpandedChange = { if (enabled) expanded = !expanded }
        ) {
            OutlinedTextField(
                value = selectedState,
                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                isError = isError,
                placeholder = { Text("Select State / Union Territory", color = palette.inkMuted) },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Select state",
                        tint = if (enabled) palette.inkSecondary else palette.inkMuted
                    )
                },
                shape = ClayInputShape,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.inkPrimary),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = palette.inputFocused,
                    unfocusedContainerColor = palette.inputSurface,
                    disabledContainerColor = palette.inputSurface.copy(alpha = 0.7f),
                    focusedBorderColor = palette.accentPrimary,
                    unfocusedBorderColor = palette.rimBorder,
                    disabledBorderColor = palette.rimBorder.copy(alpha = 0.5f),
                    errorBorderColor = palette.errorText
                ),
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
                    .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            )
            ExposedDropdownMenu(
                expanded = expanded && enabled,
                onDismissRequest = { expanded = false },
                containerColor = palette.surfaceSheet
            ) {
                options.forEach { stateName ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stateName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (stateName == selectedState) palette.accentPrimary else palette.inkPrimary,
                                fontWeight = if (stateName == selectedState) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        onClick = {
                            onSelect(stateName)
                            expanded = false
                        }
                    )
                }
            }
        }
        if (!supportingText.isNullOrBlank()) {
            Text(
                text = supportingText,
                style = MaterialTheme.typography.labelSmall,
                color = if (isError) palette.errorText else palette.inkMuted,
                modifier = Modifier.padding(start = 6.dp, top = 4.dp)
            )
        }
    }
}

@Composable
fun ClayIconBadge(
    icon: ImageVector,
    backgroundColor: Color,
    iconTint: Color = Color.White,
    size: Dp = 40.dp
) {
    val shape = RoundedCornerShape(size * 0.30f)
    Box(
        modifier = Modifier
            .size(size)
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = backgroundColor.copy(alpha = 0.35f),
                spotColor = backgroundColor.copy(alpha = 0.45f),
                clip = false
            )
            .clip(shape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(size * 0.50f)
        )
    }
}

@Composable
fun AccentGradientIconBadge(
    icon: ImageVector,
    iconTint: Color = Color.White,
    size: Dp = 40.dp
) {
    val palette = ClayTheme.colors
    val shape = RoundedCornerShape(size * 0.30f)
    Box(
        modifier = Modifier
            .size(size)
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = palette.accentGlow,
                spotColor = palette.accentGlow,
                clip = false
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    0f to FieryOrange,
                    0.55f to FieryCrimson,
                    1f to FieryDarkRed
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(size * 0.50f)
        )
    }
}

@Composable
fun ClaySectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = ClayTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = palette.inkSecondary,
            fontWeight = FontWeight.Bold
        )
        if (!actionLabel.isNullOrBlank() && onActionClick != null) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(ClayPillShape)
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.accentPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun ClayEmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = ClayTheme.colors
    ClayCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ClayIconBadge(
                icon = icon,
                backgroundColor = palette.accentSoftBg,
                iconTint = palette.accentPrimary,
                size = 50.dp
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.inkPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary
            )
            if (!actionText.isNullOrBlank() && onAction != null) {
                Spacer(Modifier.height(4.dp))
                ClayPrimaryButton(
                    text = actionText,
                    onClick = onAction
                )
            }
        }
    }
}
