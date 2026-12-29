package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrutalBorder
import com.example.ui.theme.BrutalBorderStrong
import com.example.ui.theme.CharcoalHigh
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CoolGrey
import com.example.ui.theme.GlossyRed
import com.example.ui.theme.GlossyRedBottom
import com.example.ui.theme.GlossyRedSoft
import com.example.ui.theme.GlossyRedTop
import com.example.ui.theme.ModalOpaqueBg
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.NeonAquaBright
import com.example.ui.theme.NeonAquaSoft
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StatusAlertBg
import com.example.ui.theme.StatusAlertFg
import com.example.ui.theme.StatusInfoBg
import com.example.ui.theme.StatusInfoFg
import com.example.ui.theme.StatusOkBg
import com.example.ui.theme.StatusOkFg
import com.example.ui.theme.StatusPartialBg
import com.example.ui.theme.StatusPartialFg
import com.example.ui.theme.StatusWarnBg
import com.example.ui.theme.StatusWarnFg
import com.example.ui.theme.TabularStyle
import com.example.util.INDIAN_STATES_AND_UTS
import com.example.util.PlatformUtils
import java.util.Locale
import kotlin.math.abs

val SquareShape0 = RoundedCornerShape(0.dp)
val SquareShape2 = RoundedCornerShape(2.dp)
val SquareShape4 = RoundedCornerShape(4.dp)

/**
 * Signature Neo-Brutalist hard offset block shadow (no blur, crisp solid offset).
 */
fun Modifier.neoBrutalShadow(
    offsetX: Dp = 4.dp,
    offsetY: Dp = 4.dp,
    color: Color = Color.Black
): Modifier = this.drawBehind {
    drawRect(
        color = color,
        topLeft = Offset(offsetX.toPx(), offsetY.toPx()),
        size = size
    )
}

/**
 * Deep Obsidian #09090B Dark Mode Neo-Brutalist Canvas.
 */
@Composable
fun GlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 36.dp.toPx()
            val gridColor = Color(0xFF141418)
            var x = 0f
            while (x < size.width) {
                drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                y += step
            }
        }
        content()
    }
}

/**
 * Square Matte Charcoal Neo-Brutalist Card with 2dp crisp border & hard offset block shadow.
 */
@Composable
fun BentoCard(
    modifier: Modifier = Modifier,
    containerColor: Color = CharcoalSurface,
    borderColor: Color = BrutalBorder,
    shadowColor: Color = Color.Black,
    shadowOffset: Dp = 4.dp,
    cornerRadius: Dp = 2.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .padding(end = shadowOffset, bottom = shadowOffset)
            .neoBrutalShadow(offsetX = shadowOffset, offsetY = shadowOffset, color = shadowColor)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = containerColor,
        border = BorderStroke(2.dp, borderColor)
    ) {
        Column(content = content)
    }
}

/**
 * Ultra-Premium Edge-to-Edge Neo-Brutalist Dealer Hero Header:
 * - Dark Google-Maps-style mini-map preview smoothly fading left, right & bottom into #09090B
 * - Glossy-red Google Maps location pin anchored over live City, State
 * - Blended square profile photo on the left with smooth edge-fade
 * - Bold white typography, square Role Badge, and square Notification Bell button
 */
@Composable
fun MiniMapDealerHeader(
    userName: String,
    role: String,
    city: String,
    state: String,
    latitude: Double?,
    longitude: Double?,
    avatarUri: String?,
    unreadCount: Int,
    onBellClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayLocation = remember(city, state) {
        listOf(city, state).filter { it.isNotBlank() }.joinToString(", ").ifBlank { "LOCATING GPS..." }
    }
    val coordsText = if (latitude != null && longitude != null) {
        "${String.format(Locale.US, "%.4f", latitude)}, ${String.format(Locale.US, "%.4f", longitude)}"
    } else "PRECISE GPS ACTIVE"

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(148.dp)
            .background(ObsidianBg)
    ) {
        // Dark Mode Mini-Map Preview fading smoothly on left, right, and bottom
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                .drawWithContent {
                    drawContent()
                    // Horizontal fade (left & right edges melt into Obsidian)
                    drawRect(
                        brush = Brush.horizontalGradient(
                            0f to Color.Transparent,
                            0.18f to Color.Black,
                            0.78f to Color.Black,
                            1f to Color.Transparent
                        ),
                        blendMode = BlendMode.DstIn
                    )
                    // Bottom fade into Obsidian
                    drawRect(
                        brush = Brush.verticalGradient(
                            0f to Color.Black,
                            0.65f to Color.Black,
                            1f to Color.Transparent
                        ),
                        blendMode = BlendMode.DstIn
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val seedX = abs(((longitude ?: 72.87) * 1000).toInt() % 40)
                val seedY = abs(((latitude ?: 19.07) * 1000).toInt() % 30)

                // Dark map land base
                drawRect(color = Color(0xFF12161E))

                // Subtle urban block patches
                val blockColor = Color(0xFF181F2A)
                drawRect(blockColor, Offset(w * 0.25f + seedX, h * 0.12f), Size(w * 0.14f, h * 0.24f))
                drawRect(blockColor, Offset(w * 0.48f - seedX * 0.5f, h * 0.18f), Size(w * 0.18f, h * 0.22f))
                drawRect(blockColor, Offset(w * 0.62f, h * 0.48f - seedY * 0.4f), Size(w * 0.16f, h * 0.26f))
                drawRect(blockColor, Offset(w * 0.30f, h * 0.52f), Size(w * 0.15f, h * 0.25f))

                // Minor roads grid
                val minorRoad = Color(0xFF232C3B)
                for (i in 1..7) {
                    val rx = (w / 8f) * i + (seedX % 12)
                    drawLine(minorRoad, Offset(rx, 0f), Offset(rx - 18f, h), strokeWidth = 2f)
                }
                for (j in 1..5) {
                    val ry = (h / 5f) * j + (seedY % 8)
                    drawLine(minorRoad, Offset(0f, ry), Offset(w, ry + 10f), strokeWidth = 2f)
                }

                // Arterial highways (dark Google Maps amber/teal accents)
                drawLine(
                    color = Color(0xFF2C3B4E),
                    start = Offset(w * 0.10f, h * 0.85f),
                    end = Offset(w * 0.92f, h * 0.20f),
                    strokeWidth = 7f
                )
                drawLine(
                    color = BrandTeal.copy(alpha = 0.65f),
                    start = Offset(w * 0.10f, h * 0.85f),
                    end = Offset(w * 0.92f, h * 0.20f),
                    strokeWidth = 2.5f
                )
                drawLine(
                    color = Color(0xFF2C3B4E),
                    start = Offset(w * 0.35f, 0f),
                    end = Offset(w * 0.78f, h),
                    strokeWidth = 5f
                )

                // Soft radar ring around pin location
                val pinCenter = Offset(w * 0.68f, h * 0.44f)
                drawCircle(color = GlossyRed.copy(alpha = 0.18f), radius = 34f, center = pinCenter)
                drawCircle(color = NeonAqua.copy(alpha = 0.25f), radius = 16f, center = pinCenter)
            }

            // Glossy-Red Google Maps Location Pointer
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 94.dp, top = 26.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = "Live GPS pin",
                    tint = GlossyRed,
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        // Bottom hairline border separating hero header
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(NeonAqua, BrandTeal, GlossyRed)
                    )
                )
        )

        // Foreground Content: Blended Square Avatar + Dealer Name/Role/Location + Square Bell
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Blended Square Profile Photo
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .border(2.dp, NeonAqua, SquareShape2)
                        .background(CharcoalSurface)
                        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                        .drawWithContent {
                            drawContent()
                            // Subtle right-edge fade blending avatar into header
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    0f to Color.Black,
                                    0.75f to Color.Black,
                                    1f to Color.Black.copy(alpha = 0.38f)
                                ),
                                blendMode = BlendMode.DstIn
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (!avatarUri.isNullOrBlank()) {
                        AsyncImage(
                            model = avatarUri,
                            contentDescription = "Dealer profile photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = userName.firstOrNull()?.uppercase() ?: "M",
                            style = MaterialTheme.typography.headlineLarge,
                            color = NeonAqua,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Spacer(Modifier.width(14.dp))

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    StatusPill(label = role.uppercase(Locale.US))
                    Text(
                        text = "HI, ${userName.substringBefore(" ").uppercase(Locale.US)}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(GlossyRed)
                        )
                        Text(
                            text = displayLocation.uppercase(Locale.US),
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonAqua,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = coordsText,
                        style = TabularStyle.copy(fontSize = 10.sp, color = CoolGrey),
                        maxLines = 1
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            // Square Neo-Brutalist Notification Bell Button
            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .neoBrutalShadow(offsetX = 3.dp, offsetY = 3.dp, color = Color.Black)
                    .clickable(onClick = onBellClick)
                    .testTag("alerts_bell_button"),
                shape = SquareShape2,
                color = CharcoalSurface,
                border = BorderStroke(2.dp, if (unreadCount > 0) GlossyRed else NeonAqua)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    BadgedBox(
                        badge = {
                            if (unreadCount > 0) {
                                Badge(
                                    containerColor = GlossyRed,
                                    modifier = Modifier.clip(SquareShape0)
                                ) {
                                    Text("$unreadCount", color = PureWhite, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = "Broadcast alerts",
                            tint = if (unreadCount > 0) GlossyRedTop else NeonAqua
                        )
                    }
                }
            }
        }
    }
}

/**
 * Glossy Red Primary CTA Button (Neo-Brutalist Square, Top-Edge Gloss Highlight, Hard Block Shadow).
 */
@Composable
fun GlossyRedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String? = null
) {
    val bgBrush = if (enabled) {
        Brush.verticalGradient(listOf(GlossyRedTop, GlossyRedBottom))
    } else {
        Brush.verticalGradient(listOf(Color(0xFF27272A), Color(0xFF1F1F23)))
    }

    Box(
        modifier = modifier
            .height(50.dp)
            .padding(end = 3.dp, bottom = 3.dp)
            .neoBrutalShadow(3.dp, 3.dp, if (enabled) Color.Black else Color.Transparent)
            .border(2.dp, if (enabled) PureWhite.copy(alpha = 0.25f) else BrutalBorder, SquareShape2)
            .background(bgBrush, SquareShape2)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        // Subtle glossy top-edge highlight bar
        if (enabled) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .align(Alignment.TopCenter)
                    .background(Color.White.copy(alpha = 0.45f))
            )
        }
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = if (enabled) PureWhite else MutedGrey, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text.uppercase(Locale.US),
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) PureWhite else MutedGrey,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp,
                maxLines = 1
            )
        }
    }
}

/**
 * Square Neon Teal/Aqua Neo-Brutalist Toggle Switch (NO rounded pills!).
 */
@Composable
fun BrutalSquareSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) BrandTeal else CharcoalHigh,
        animationSpec = tween(120),
        label = "swTrack"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) NeonAqua else BrutalBorderStrong,
        animationSpec = tween(120),
        label = "swBorder"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 24.dp else 2.dp,
        animationSpec = tween(120),
        label = "swThumb"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .width(52.dp)
            .height(28.dp)
            .background(trackColor, SquareShape2)
            .border(2.dp, borderColor, SquareShape2)
            .clickable { onCheckedChange(!checked) }
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset, y = 2.dp)
                .size(20.dp)
                .background(if (checked) NeonAquaBright else CoolGrey, SquareShape0)
        )
    }
}

@Composable
fun brutalTextFieldColors(isError: Boolean = false) = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = if (isError) GlossyRed else NeonAqua,
    unfocusedBorderColor = if (isError) GlossyRed else BrutalBorderStrong,
    errorBorderColor = GlossyRed,
    focusedTextColor = PureWhite,
    unfocusedTextColor = PureWhite,
    focusedLabelColor = if (isError) GlossyRed else NeonAqua,
    unfocusedLabelColor = CoolGrey,
    errorLabelColor = GlossyRed,
    focusedContainerColor = CharcoalSurface,
    unfocusedContainerColor = CharcoalSurface,
    errorContainerColor = GlossyRedSoft,
    cursorColor = NeonAqua
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IndianStateDropdown(
    selectedState: String,
    onStateSelected: (String) -> Unit,
    label: String = "STATE / UNION TERRITORY",
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    enabled: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded && enabled,
        onExpandedChange = { if (enabled) expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedState,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            isError = isError,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded && enabled) },
            shape = SquareShape2,
            colors = brutalTextFieldColors(isError = isError),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(
            expanded = expanded && enabled,
            onDismissRequest = { expanded = false },
            containerColor = ModalOpaqueBg,
            modifier = Modifier.border(2.dp, NeonAqua, SquareShape0)
        ) {
            INDIAN_STATES_AND_UTS.forEach { stateName ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stateName,
                            fontWeight = if (stateName == selectedState) FontWeight.Bold else FontWeight.Normal,
                            color = if (stateName == selectedState) NeonAqua else PureWhite
                        )
                    },
                    onClick = {
                        onStateSelected(stateName)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (label.trim().lowercase()) {
        "paid", "regular", "active", "verified", "normal", "resolved", "live", "cash" -> StatusOkBg to StatusOkFg
        "renewed", "renewal", "upi" -> StatusInfoBg to StatusInfoFg
        "pending" -> StatusWarnBg to StatusWarnFg
        "partial", "distributor" -> StatusPartialBg to StatusPartialFg
        "urgent", "failed", "overdue", "error", "admin" -> StatusAlertBg to StatusAlertFg
        "high", "dealer" -> NeonAquaSoft to NeonAqua
        "telecaller" -> StatusInfoBg to StatusInfoFg
        else -> CharcoalHigh to CoolGrey
    }
    Box(
        modifier = modifier
            .background(bg, SquareShape2)
            .border(1.dp, fg.copy(alpha = 0.7f), SquareShape2)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = label.uppercase(Locale.US),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.5.sp,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
fun MagicLockLogoMark(size: Dp = 56.dp, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .size(size)
            .neoBrutalShadow(3.dp, 3.dp, GlossyRed),
        shape = SquareShape2,
        color = PureWhite,
        border = BorderStroke(2.dp, PureWhite)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(size * 0.08f),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.magic_lock_flame_logo_1798569596682),
                contentDescription = "Magic Lock logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun ProductThumb(
    imageUrl: String?,
    productName: String,
    sku: String = "",
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val fallbackRes = when {
        sku.contains("SH", true) || productName.contains("Shutter", true) -> R.drawable.img_lock_shutter_1798565652103
        sku.contains("SF", true) || productName.contains("Safe", true) -> R.drawable.img_lock_safe_1798565652132
        else -> R.drawable.img_lock_smart_door_1798565651115
    }
    Box(
        modifier = modifier
            .size(size)
            .background(CharcoalHigh, SquareShape2)
            .border(2.dp, BrutalBorderStrong, SquareShape2)
    ) {
        if (!imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = productName,
                placeholder = painterResource(fallbackRes),
                error = painterResource(fallbackRes),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Image(
                painter = painterResource(fallbackRes),
                contentDescription = productName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun InrText(
    amount: Double,
    color: Color = PureWhite,
    fontSize: Int = 22,
    fontWeight: FontWeight = FontWeight.ExtraBold,
    modifier: Modifier = Modifier
) {
    Text(
        text = PlatformUtils.formatInr(amount),
        style = TabularStyle.copy(
            color = color,
            fontSize = fontSize.sp,
            fontWeight = fontWeight,
            letterSpacing = (-0.4).sp
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
fun MonthlySalesChart(
    data: List<Pair<String, Float>>,
    modifier: Modifier = Modifier
) {
    if (data.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(100.dp)
                .background(CharcoalHigh, SquareShape2)
                .border(1.dp, BrutalBorder, SquareShape2),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "NO SALES DATA YET",
                style = MaterialTheme.typography.labelMedium,
                color = CoolGrey,
                letterSpacing = 1.sp
            )
        }
        return
    }

    val maxVal = (data.maxOfOrNull { it.second } ?: 1f).coerceAtLeast(1f)
    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(128.dp)
        ) {
            val count = data.size
            val w = size.width
            val h = size.height
            val slot = w / count
            val barWidth = (slot * 0.56f).coerceAtMost(48f)

            for (step in 1..3) {
                val y = h - (h * (step / 3.4f))
                drawLine(
                    color = BrutalBorder,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.5f
                )
            }

            data.forEachIndexed { i, (_, value) ->
                val frac = (value / maxVal).coerceIn(0.08f, 1f)
                val barH = frac * (h - 14f)
                val left = i * slot + (slot - barWidth) / 2f
                val top = h - barH - 2f
                val isLast = i == data.lastIndex

                // Hard offset black shadow behind square bar
                drawRect(
                    color = Color.Black,
                    topLeft = Offset(left + 4f, top + 4f),
                    size = Size(barWidth, barH)
                )
                drawRect(
                    color = if (isLast) GlossyRed else NeonAqua,
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barH)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            data.forEachIndexed { i, (label, _) ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (i == data.lastIndex) GlossyRedTop else CoolGrey,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    accentColor: Color = NeonAqua,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(18.dp)
                    .background(accentColor)
            )
            Text(
                text = title.uppercase(Locale.US),
                style = MaterialTheme.typography.titleSmall,
                color = PureWhite,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp
            )
        }
        if (actionLabel != null && onActionClick != null) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .background(CharcoalHigh, SquareShape2)
                    .border(1.dp, accentColor, SquareShape2)
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = actionLabel.uppercase(Locale.US),
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color = NeonAqua,
    modifier: Modifier = Modifier
) {
    BentoCard(modifier = modifier.fillMaxWidth(), borderColor = BrutalBorderStrong) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(CharcoalHigh, SquareShape2)
                    .border(2.dp, accentColor, SquareShape2),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.height(14.dp))
            Text(
                title.uppercase(Locale.US),
                style = MaterialTheme.typography.titleMedium,
                color = PureWhite,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.6.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = CoolGrey)
        }
    }
}

@Composable
fun SkeletonBentoCard(height: Dp = 88.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(CharcoalSurface, SquareShape2)
            .border(2.dp, BrutalBorder, SquareShape2)
    )
}
