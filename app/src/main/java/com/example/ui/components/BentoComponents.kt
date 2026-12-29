package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.AccentAqua
import com.example.ui.theme.BerryRose
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.CardBorder
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.EmeraldMintSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.StatusHighBg
import com.example.ui.theme.StatusHighFg
import com.example.ui.theme.StatusPaidBg
import com.example.ui.theme.StatusPaidFg
import com.example.ui.theme.StatusPartialBg
import com.example.ui.theme.StatusPartialFg
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusPendingFg
import com.example.ui.theme.StatusRenewedBg
import com.example.ui.theme.StatusRenewedFg
import com.example.ui.theme.StatusUrgentBg
import com.example.ui.theme.StatusUrgentFg
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.TabularStyle
import com.example.ui.theme.VibrantIndigo
import com.example.util.INDIAN_STATES_AND_UTS
import com.example.util.PlatformUtils

/**
 * Subtle #f4f8f8 frosted-glass canvas with soft ambient glow spheres so translucent
 * Bento cards and the floating glass pill navigation visibly pop.
 */
@Composable
fun GlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFEEF7F7),
                        Color(0xFFF4F8F8),
                        Color(0xFFF0F4FA)
                    )
                )
            )
    ) {
        Box(
            modifier = Modifier
                .size(260.dp)
                .offset(x = 180.dp, y = (-60).dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(AccentAqua.copy(alpha = 0.22f), Color.Transparent)))
        )
        Box(
            modifier = Modifier
                .size(240.dp)
                .align(Alignment.BottomStart)
                .offset(x = (-80).dp, y = 40.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(ElectricViolet.copy(alpha = 0.14f), Color.Transparent)))
        )
        Box(
            modifier = Modifier
                .size(200.dp)
                .align(Alignment.CenterEnd)
                .offset(x = 70.dp, y = 80.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(SunsetCoral.copy(alpha = 0.10f), Color.Transparent)))
        )
        content()
    }
}

@Composable
fun BentoCard(
    modifier: Modifier = Modifier,
    containerColor: Color = Color.White.copy(alpha = 0.80f),
    borderColor: Color = Color.White.copy(alpha = 0.72f),
    cornerRadius: Dp = 24.dp,
    elevation: Dp = 4.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                clip = false,
                ambientColor = BrandTeal.copy(alpha = 0.10f),
                spotColor = VibrantIndigo.copy(alpha = 0.10f)
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(content = content)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IndianStateDropdown(
    selectedState: String,
    onStateSelected: (String) -> Unit,
    label: String = "State / Union Territory",
    modifier: Modifier = Modifier,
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
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded && enabled) },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BrandTeal,
                unfocusedBorderColor = CardBorder,
                focusedContainerColor = Color.White.copy(alpha = 0.85f),
                unfocusedContainerColor = Color.White.copy(alpha = 0.72f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(
            expanded = expanded && enabled,
            onDismissRequest = { expanded = false },
            containerColor = Color.White
        ) {
            INDIAN_STATES_AND_UTS.forEach { stateName ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stateName,
                            fontWeight = if (stateName == selectedState) FontWeight.Bold else FontWeight.Normal,
                            color = if (stateName == selectedState) BrandTeal else InkPrimary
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
        "paid", "regular", "active", "verified", "normal", "resolved", "live" -> StatusPaidBg to StatusPaidFg
        "renewed", "renewal" -> StatusRenewedBg to StatusRenewedFg
        "pending" -> StatusPendingBg to StatusPendingFg
        "partial", "distributor" -> StatusPartialBg to StatusPartialFg
        "urgent", "failed", "overdue", "error" -> StatusUrgentBg to StatusUrgentFg
        "high", "dealer" -> StatusHighBg to StatusHighFg
        "telecaller" -> Color(0xFFF3EFFE) to ElectricViolet
        else -> SurfaceMuted to InkSecondary
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = bg.copy(alpha = 0.92f),
        border = BorderStroke(0.5.dp, fg.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(fg)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun LiveGpsPill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pulse by rememberInfiniteTransition(label = "gpsPulse").animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(950, easing = LinearEasing), RepeatMode.Reverse),
        label = "gpsAlpha"
    )
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(999.dp),
        color = EmeraldMintSoft.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, EmeraldMint.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .alpha(pulse)
                    .clip(CircleShape)
                    .background(EmeraldMint)
            )
            Icon(
                imageVector = Icons.Rounded.GpsFixed,
                contentDescription = "Sync GPS location",
                tint = EmeraldMint,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldMint,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun MagicLockLogoMark(size: Dp = 48.dp, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 5.dp,
                shape = RoundedCornerShape(size * 0.28f),
                ambientColor = SunsetCoral.copy(alpha = 0.18f),
                spotColor = BrandTeal.copy(alpha = 0.18f)
            ),
        shape = RoundedCornerShape(size * 0.28f),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFEAEFF2))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(size * 0.06f),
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
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceMuted)
            .border(1.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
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
    color: Color = InkPrimary,
    fontSize: Int = 22,
    fontWeight: FontWeight = FontWeight.Bold,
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
    val maxVal = (data.maxOfOrNull { it.second } ?: 1f).coerceAtLeast(1f)
    val barGradients = listOf(
        listOf(SkyCyan, AccentAqua),
        listOf(VibrantIndigo, SkyCyan),
        listOf(ElectricViolet, VibrantIndigo),
        listOf(SunsetCoral, Color(0xFFFBBF24)),
        listOf(BerryRose, SunsetCoral),
        listOf(BrandTeal, AccentAqua)
    )
    val dotColors = listOf(SkyCyan, VibrantIndigo, ElectricViolet, SunsetCoral, BerryRose, BrandTeal)

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
        ) {
            val count = data.size
            if (count == 0) return@Canvas
            val w = size.width
            val h = size.height
            val slot = w / count
            val barWidth = (slot * 0.44f).coerceAtMost(38f)

            for (step in 1..3) {
                val y = h - (h * (step / 3.4f))
                drawLine(
                    color = Color(0xFFE1ECEC),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.5f
                )
            }

            val linePath = Path()
            val points = mutableListOf<Offset>()

            data.forEachIndexed { i, (_, value) ->
                val frac = (value / maxVal).coerceIn(0.10f, 1f)
                val barH = frac * (h - 24f)
                val left = i * slot + (slot - barWidth) / 2f
                val top = h - barH - 6f
                val colors = barGradients[i % barGradients.size]

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(colors[0], colors[1].copy(alpha = 0.72f)),
                        startY = top,
                        endY = h - 6f
                    ),
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barH),
                    cornerRadius = CornerRadius(12f, 12f)
                )

                val cx = left + barWidth / 2f
                val pt = Offset(cx, top - 10f)
                points.add(pt)
                if (i == 0) linePath.moveTo(pt.x, pt.y) else linePath.lineTo(pt.x, pt.y)
            }

            drawPath(
                path = linePath,
                brush = Brush.horizontalGradient(listOf(SkyCyan, VibrantIndigo, ElectricViolet, SunsetCoral, BerryRose, BrandTeal)),
                style = Stroke(width = 4.5f, cap = StrokeCap.Round)
            )

            points.forEachIndexed { i, pt ->
                val c = dotColors[i % dotColors.size]
                drawCircle(color = c.copy(alpha = 0.22f), radius = 12f, center = pt)
                drawCircle(color = Color.White, radius = 6.5f, center = pt)
                drawCircle(color = c, radius = 4f, center = pt)
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            data.forEachIndexed { i, (label, _) ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (i == data.lastIndex) BrandTeal else InkSecondary,
                    fontWeight = if (i == data.lastIndex) FontWeight.Bold else FontWeight.Medium,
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
    accentColor: Color = BrandTeal,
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
                    .width(4.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(accentColor)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
                fontWeight = FontWeight.Bold
            )
        }
        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium,
                color = accentColor,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color = RoyalBlue,
    modifier: Modifier = Modifier
) {
    BentoCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = InkPrimary)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
        }
    }
}

@Composable
fun SkeletonBentoCard(height: Dp = 88.dp, modifier: Modifier = Modifier) {
    val alpha by rememberInfiniteTransition(label = "skel").animateFloat(
        initialValue = 0.45f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "skelAlpha"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .alpha(alpha)
            .clip(RoundedCornerShape(22.dp))
            .background(SurfaceMuted)
    )
}
