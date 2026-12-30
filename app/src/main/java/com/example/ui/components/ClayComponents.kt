package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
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
import com.example.R
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrightNavyAccent
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.RoyalNavy

val ClayCardShape = RoundedCornerShape(24.dp)
val ClayHeroShape = RoundedCornerShape(28.dp)
val ClayInputShape = RoundedCornerShape(16.dp)
val ClayPillShape = RoundedCornerShape(999.dp)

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
 * Tactile Clay Card: soft 24.dp molded surface adapting seamlessly to Light Mode & Dark Mode
 * with top-edge light bevel and deep ambient drop shadow. Zero harsh borders.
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
        targetValue = if (pressed && onClick != null) 0.985f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "clayCardScale"
    )

    val clickMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interaction,
            indication = ripple(color = palette.accentPrimary.copy(alpha = 0.10f)),
            onClick = onClick
        )
    } else Modifier

    val tagMod = if (testTag != null) Modifier.testTag(testTag) else Modifier
    val topColor = if (highlighted) palette.accentSoftBg.copy(alpha = if (palette.isDark) 0.65f else 0.50f) else palette.cardTop
    val bottomColor = if (highlighted) palette.cardTop else palette.cardBottom

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = palette.shadowAmbient,
                spotColor = palette.shadowSpot,
                clip = false
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(topColor, bottomColor),
                    start = Offset(0f, 0f),
                    end = Offset(600f, 900f)
                )
            )
            .drawBehind {
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0f to palette.innerTopHighlight,
                        0.16f to Color.Transparent,
                        0.85f to Color.Transparent,
                        1f to palette.innerBottomBevel
                    ),
                    cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx())
                )
            }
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
 * Tactile Clay Primary Pill Button (Royal Navy gradient + glossy top bevel).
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
    val top = containerTop ?: if (palette.isDark) BrightNavyAccent else BrandNavy
    val bottom = containerBottom ?: if (palette.isDark) BrandNavy else RoyalNavy
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !isLoading) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "clayPrimaryBtnScale"
    )

    val disabledTop = if (palette.isDark) Color(0xFF343742) else Color(0xFFC5C9D6)
    val disabledBottom = if (palette.isDark) Color(0xFF2B2D36) else Color(0xFFB3B8C7)
    val bgBrush = if (enabled) {
        Brush.verticalGradient(listOf(top, bottom))
    } else {
        Brush.verticalGradient(listOf(disabledTop, disabledBottom))
    }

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
                ambientColor = bottom.copy(alpha = 0.36f),
                spotColor = bottom.copy(alpha = 0.44f),
                clip = false
            )
            .clip(ClayPillShape)
            .background(bgBrush)
            .drawBehind {
                if (enabled) {
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            0f to Color.White.copy(alpha = 0.24f),
                            0.35f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.18f)
                        ),
                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                    )
                }
            }
            .clickable(
                enabled = enabled && !isLoading,
                interactionSource = interaction,
                indication = ripple(color = Color.White.copy(alpha = 0.24f)),
                onClick = onClick
            )
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 20.dp, vertical = 13.dp),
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
                    Spacer(Modifier.width(8.dp))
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
 * Tactile Clay Secondary Soft Pill Button adapting cleanly to Light & Dark Mode.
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
    val fg = contentColor ?: palette.accentPrimary
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "claySecondaryBtnScale"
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
            .background(
                Brush.verticalGradient(listOf(palette.cardTop, palette.cardBottom))
            )
            .drawBehind {
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0f to palette.innerTopHighlight,
                        0.4f to Color.Transparent,
                        1f to palette.innerBottomBevel
                    ),
                    cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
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
 * Tactile Clay Circular Icon Button (guaranteed >= 48.dp touch target).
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
    val bg = containerColor ?: palette.cardTop
    val tint = iconTint ?: palette.inkPrimary

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .shadow(
                elevation = 8.dp,
                shape = CircleShape,
                ambientColor = palette.shadowAmbient,
                spotColor = palette.shadowSpot,
                clip = false
            )
            .clip(CircleShape)
            .background(bg)
            .clickable(
                onClick = onClick,
                indication = ripple(bounded = true, color = palette.accentPrimary.copy(alpha = 0.14f)),
                interactionSource = remember { MutableInteractionSource() }
            )
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 9.dp, end = 9.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(palette.accentPrimary)
            )
        }
    }
}

/**
 * Magic Lock Logo Emblem inside a Tactile Clay Squircle tile.
 */
@Composable
fun MagicLockLogoTile(
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val palette = ClayTheme.colors
    val corner = if (size >= 72.dp) 22.dp else 14.dp
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(corner),
                ambientColor = palette.shadowAmbient,
                spotColor = palette.shadowSpot,
                clip = false
            )
            .clip(RoundedCornerShape(corner))
            .background(Color.White)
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
            MagicLockLogoTile(size = 44.dp)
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
                disabledContainerColor = palette.inputSurface.copy(alpha = 0.7f),
                errorContainerColor = palette.errorPillBg.copy(alpha = 0.35f),
                focusedBorderColor = palette.accentPrimary.copy(alpha = 0.55f),
                unfocusedBorderColor = Color.Transparent,
                disabledBorderColor = Color.Transparent,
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
    Surface(
        modifier = modifier,
        shape = ClayPillShape,
        color = backgroundColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun statusPillColors(status: String): Pair<Color, Color> {
    val palette = ClayTheme.colors
    return when (status.trim().lowercase()) {
        "paid", "dispatched", "closed", "active", "verified", "renewed" ->
            palette.successPillBg to palette.successPillFg
        "pending", "packing", "follow-up due", "follow_up_due", "unattended", "partial" ->
            palette.warningPillBg to palette.warningPillFg
        "overdue", "cancelled", "expired", "failed", "rejected", "urgent" ->
            palette.errorPillBg to palette.errorPillFg
        else -> palette.accentSoftBg to palette.accentPrimary
    }
}

@Composable
fun ClayFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    val palette = ClayTheme.colors
    val selectedBg = if (palette.isDark) BrightNavyAccent else RoyalNavy
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 40.dp)
            .clip(ClayPillShape)
            .background(if (selected) selectedBg else palette.inputSurface)
            .clickable(onClick = onClick)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 16.dp, vertical = 9.dp),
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
                    disabledContainerColor = palette.inputSurface.copy(alpha = 0.85f),
                    focusedBorderColor = palette.accentPrimary.copy(alpha = 0.55f),
                    unfocusedBorderColor = Color.Transparent,
                    disabledBorderColor = Color.Transparent,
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
                containerColor = palette.cardTop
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
    Box(
        modifier = Modifier
            .size(size)
            .shadow(
                elevation = 6.dp,
                shape = CircleShape,
                ambientColor = backgroundColor.copy(alpha = 0.35f),
                spotColor = backgroundColor.copy(alpha = 0.45f),
                clip = false
            )
            .clip(CircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(size * 0.52f)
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
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = palette.inkPrimary,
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
                    style = MaterialTheme.typography.labelLarge,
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
                size = 52.dp
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.inkPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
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
