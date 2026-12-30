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
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.ClayCanvas
import com.example.ui.theme.ClayCardBottom
import com.example.ui.theme.ClayCardTop
import com.example.ui.theme.ClayInputSurface
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SoftBlueTint
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarmBrass
import com.example.ui.theme.WarmBrassDark
import com.example.ui.theme.WarningContainer
import com.example.ui.theme.OnSuccessContainer
import com.example.ui.theme.OnWarningContainer

val ClayCardShape = RoundedCornerShape(24.dp)
val ClayHeroShape = RoundedCornerShape(28.dp)
val ClayInputShape = RoundedCornerShape(16.dp)
val ClayPillShape = RoundedCornerShape(999.dp)

@Composable
fun ClayCanvasBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ClayCanvas),
        content = content
    )
}

/**
 * Tactile Clay Card: soft 24.dp rounded pillow surface with warm white-to-cool-alabaster
 * gradient, subtle top inner highlight, and diffused royal navy ambient shadow. Zero harsh borders.
 */
@Composable
fun ClayCard(
    modifier: Modifier = Modifier,
    shape: Shape = ClayCardShape,
    elevation: Dp = 14.dp,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    testTag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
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
            indication = ripple(color = RoyalNavy.copy(alpha = 0.08f)),
            onClick = onClick
        )
    } else Modifier

    val tagMod = if (testTag != null) Modifier.testTag(testTag) else Modifier

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = RoyalNavy.copy(alpha = 0.14f),
                spotColor = RoyalNavy.copy(alpha = 0.16f),
                clip = false
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(ClayCardTop, ClayCardBottom),
                    start = Offset(0f, 0f),
                    end = Offset(600f, 900f)
                )
            )
            .drawBehind {
                // Soft inner top edge highlight & gentle bottom clay bevel
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0f to Color.White.copy(alpha = 0.92f),
                        0.16f to Color.Transparent,
                        0.86f to Color.Transparent,
                        1f to BrandNavy.copy(alpha = 0.055f)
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
 * Tactile Clay Primary Pill Button (Royal Navy gradient + soft pill shadow).
 */
@Composable
fun ClayPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    containerTop: Color = BrandNavy,
    containerBottom: Color = RoyalNavy,
    contentColor: Color = Color.White,
    testTag: String? = null
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !isLoading) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "clayPrimaryBtnScale"
    )

    val bgBrush = if (enabled) {
        Brush.verticalGradient(listOf(containerTop, containerBottom))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFC8CCD6), Color(0xFFB5BAC6)))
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
                ambientColor = containerBottom.copy(alpha = 0.34f),
                spotColor = containerBottom.copy(alpha = 0.42f),
                clip = false
            )
            .clip(ClayPillShape)
            .background(bgBrush)
            .drawBehind {
                if (enabled) {
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            0f to Color.White.copy(alpha = 0.22f),
                            0.35f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.16f)
                        ),
                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                    )
                }
            }
            .clickable(
                enabled = enabled && !isLoading,
                interactionSource = interaction,
                indication = ripple(color = Color.White.copy(alpha = 0.22f)),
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
                        tint = contentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = contentColor,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Tactile Clay Secondary Soft Pill Button (alabaster pillow with subtle navy shadow).
 */
@Composable
fun ClaySecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    contentColor: Color = RoyalNavy,
    enabled: Boolean = true,
    testTag: String? = null
) {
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
                ambientColor = RoyalNavy.copy(alpha = 0.12f),
                spotColor = RoyalNavy.copy(alpha = 0.14f),
                clip = false
            )
            .clip(ClayPillShape)
            .background(
                Brush.verticalGradient(listOf(ClayCardTop, Color(0xFFF3F4FA)))
            )
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = ripple(color = RoyalNavy.copy(alpha = 0.08f)),
                onClick = onClick
            )
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 18.dp, vertical = 12.dp),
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
                    tint = if (enabled) contentColor else InkMuted,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(7.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) contentColor else InkMuted,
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
    containerColor: Color = ClayCardTop,
    iconTint: Color = InkPrimary,
    badgeCount: Int = 0,
    testTag: String? = null
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .shadow(
                elevation = 8.dp,
                shape = CircleShape,
                ambientColor = RoyalNavy.copy(alpha = 0.12f),
                spotColor = RoyalNavy.copy(alpha = 0.14f),
                clip = false
            )
            .clip(CircleShape)
            .background(containerColor)
            .clickable(
                onClick = onClick,
                indication = ripple(bounded = true, color = RoyalNavy.copy(alpha = 0.12f)),
                interactionSource = remember { MutableInteractionSource() }
            )
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 9.dp, end = 9.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(RoyalNavy)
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
    val corner = if (size >= 72.dp) 22.dp else 14.dp
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(corner),
                ambientColor = RoyalNavy.copy(alpha = 0.14f),
                spotColor = RoyalNavy.copy(alpha = 0.18f),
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

/**
 * Standard Stitch Tactile Clay Top Header matching screen.png.
 */
@Composable
fun ClayTopHeader(
    title: String,
    subtitle: String,
    unreadCount: Int = 0,
    onBellClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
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
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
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

/**
 * Tactile Clay soft-filled input field (#F4F3F8) with zero harsh outer borders.
 */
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
    Column(modifier = modifier.fillMaxWidth()) {
        if (label.isNotBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (isError) ErrorCrimson else InkSecondary,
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
                { Text(placeholder, color = InkMuted, style = MaterialTheme.typography.bodyMedium) }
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
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = InkPrimary),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = ClayInputSurface,
                disabledContainerColor = ClayInputSurface.copy(alpha = 0.7f),
                errorContainerColor = ErrorContainer.copy(alpha = 0.28f),
                focusedBorderColor = RoyalNavy.copy(alpha = 0.45f),
                unfocusedBorderColor = Color.Transparent,
                disabledBorderColor = Color.Transparent,
                errorBorderColor = ErrorCrimson,
                cursorColor = RoyalNavy
            )
        )
        if (!supportingText.isNullOrBlank()) {
            Text(
                text = supportingText,
                style = MaterialTheme.typography.labelSmall,
                color = if (isError) ErrorCrimson else InkMuted,
                modifier = Modifier.padding(start = 6.dp, top = 4.dp)
            )
        }
    }
}

/**
 * Tactile Clay Status Pill (Soft pastel fill + crisp high-contrast label).
 */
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

fun statusPillColors(status: String): Pair<Color, Color> {
    return when (status.trim().lowercase()) {
        "paid", "dispatched", "closed", "active", "verified", "renewed" ->
            SuccessContainer to OnSuccessContainer
        "pending", "packing", "follow-up due", "follow_up_due", "unattended", "partial" ->
            WarningContainer to OnWarningContainer
        "overdue", "cancelled", "expired", "failed", "rejected", "urgent" ->
            ErrorContainer to ErrorCrimson
        else -> SoftBlueTint to RoyalNavy
    }
}

/**
 * Tactile Clay Selectable Chip (48.dp touch target).
 */
@Composable
fun ClayFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 40.dp)
            .clip(ClayPillShape)
            .background(if (selected) RoyalNavy else ClayInputSurface)
            .clickable(onClick = onClick)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) Color.White else InkSecondary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

/**
 * Pre-loaded Indian States & UTs (28 States + 8 UTs) Exposed Dropdown.
 */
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
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (isError) ErrorCrimson else InkSecondary,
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
                placeholder = { Text("Select State / Union Territory", color = InkMuted) },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Select state",
                        tint = if (enabled) InkSecondary else InkMuted
                    )
                },
                shape = ClayInputShape,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = InkPrimary),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = ClayInputSurface,
                    disabledContainerColor = ClayInputSurface.copy(alpha = 0.85f),
                    focusedBorderColor = RoyalNavy.copy(alpha = 0.45f),
                    unfocusedBorderColor = Color.Transparent,
                    disabledBorderColor = Color.Transparent,
                    errorBorderColor = ErrorCrimson
                ),
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
                    .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            )
            ExposedDropdownMenu(
                expanded = expanded && enabled,
                onDismissRequest = { expanded = false },
                containerColor = Color.White
            ) {
                options.forEach { stateName ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stateName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (stateName == selectedState) RoyalNavy else InkPrimary,
                                fontWeight = if (stateName == selectedState) FontWeight.Bold else FontWeight.Normal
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
                color = if (isError) ErrorCrimson else InkMuted,
                modifier = Modifier.padding(start = 6.dp, top = 4.dp)
            )
        }
    }
}

/**
 * Icon Badge inside KPI & Quick Action cards matching Stitch screen.png.
 */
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
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = InkPrimary,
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
                    color = RoyalNavy,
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
                backgroundColor = SoftBlueTint,
                iconTint = RoyalNavy,
                size = 52.dp
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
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
