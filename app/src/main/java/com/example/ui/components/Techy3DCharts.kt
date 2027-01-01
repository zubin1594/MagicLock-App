package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.i18n.AppLocale
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.FieryCrimson
import com.example.ui.theme.FieryDarkRed
import com.example.ui.theme.FieryOrange
import com.example.ui.theme.RainbowChartPalette
import kotlin.math.PI
import kotlin.math.sin

private fun sanitizeSeries(raw: List<Pair<String, Float>>): List<Pair<String, Float>> {
    return raw.mapNotNull { (label, value) ->
        val safeVal = if (value.isFinite() && value >= 0f) value else 0f
        val safeLabel = label.trim().ifBlank { "—" }
        safeLabel to safeVal
    }
}

private fun DrawScope.drawLiquidParticles(
    phase: Float,
    barIndex: Int,
    waveAlpha: Float
) {
    val w = size.width
    val h = size.height
    if (w <= 2f || h <= 4f) return

    // Soft animated liquid wave meniscus near the top of the bar
    val waveHeight = (h * 0.08f).coerceIn(3f, 8f)
    val baseY = (waveHeight * 1.1f).coerceAtMost(h * 0.35f)
    val phaseOffset = phase * 2f * PI.toFloat() + barIndex * 1.15f
    val wavePath = Path().apply {
        moveTo(0f, 0f)
        lineTo(w, 0f)
        lineTo(w, baseY + sin(phaseOffset + 2f) * waveHeight * 0.5f)
        val steps = 10
        for (i in steps downTo 0) {
            val t = i.toFloat() / steps.toFloat()
            val x = w * t
            val y = baseY + sin(phaseOffset + t * PI.toFloat() * 2f) * waveHeight * 0.55f
            lineTo(x, y)
        }
        close()
    }
    drawPath(
        path = wavePath,
        color = Color.White.copy(alpha = waveAlpha)
    )

    // Rising live liquid micro-bubbles inside the bar
    val bubbleCount = 5
    for (b in 0 until bubbleCount) {
        val seed = (barIndex * 17 + b * 31).toFloat()
        val speed = 0.7f + (b % 3) * 0.25f
        val progress = ((phase * speed) + (seed * 0.07f)) % 1f
        val y = h * (1f - progress)
        val sway = sin((progress * 2f * PI.toFloat()) + seed) * (w * 0.14f)
        val x = (w * (0.22f + ((b * 0.17f) % 0.56f)) + sway).coerceIn(2f, (w - 2f).coerceAtLeast(2f))
        val radius = (1.6f + (b % 3) * 0.9f).coerceAtMost(w * 0.14f)
        val alpha = (sin(progress * PI.toFloat()) * 0.62f).coerceIn(0f, 0.62f)
        drawCircle(
            color = Color.White.copy(alpha = alpha),
            radius = radius,
            center = Offset(x, y)
        )
    }
}

/**
 * High-contrast glossy Sales Bar Graph with Weekly/Monthly toggle,
 * crash-safe data normalization, crisp toggle padding, and live liquid particle effect.
 */
@Composable
fun RainbowSalesChartCard(
    title: String = "Sales Overview",
    weeklySeries: List<Pair<String, Float>>,
    monthlySeries: List<Pair<String, Float>>,
    valueFormatter: (Float) -> String,
    emptyMessage: String,
    modifier: Modifier = Modifier,
    weeklyUnits: List<Int> = emptyList(),
    monthlyUnits: List<Int> = emptyList()
) {
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"
    var mode by remember { mutableStateOf("weekly") }
    val activeSeries = remember(mode, weeklySeries, monthlySeries) {
        sanitizeSeries(if (mode == "weekly") weeklySeries else monthlySeries)
    }
    val activeUnits = if (mode == "weekly") weeklyUnits else monthlyUnits
    var selectedIndex by remember(mode, activeSeries.size) {
        mutableIntStateOf((activeSeries.lastIndex).coerceAtLeast(0))
    }
    val safeSelectedIndex = if (activeSeries.isEmpty()) 0 else selectedIndex.coerceIn(0, activeSeries.lastIndex)

    val infiniteTransition = rememberInfiniteTransition(label = "liquidBarTransition")
    val liquidPhaseState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "liquidBarPhase"
    )

    ClayCard(
        elevation = 14.dp,
        contentPadding = PaddingValues(18.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.inkPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val tooltipText = if (activeSeries.isNotEmpty()) {
                    val (lbl, value) = activeSeries[safeSelectedIndex]
                    val unitCount = activeUnits.getOrNull(safeSelectedIndex)
                    if (unitCount != null) {
                        if (isHi) "$lbl • ${valueFormatter(value)} • $unitCount यूनिट"
                        else "$lbl • ${valueFormatter(value)} • $unitCount unit${if (unitCount == 1) "" else "s"}"
                    } else {
                        "$lbl • ${valueFormatter(value)}"
                    }
                } else {
                    if (isHi) "विवरण देखने के लिए बार टैप करें" else "Tap a bar to inspect"
                }
                Text(
                    text = tooltipText,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accentPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(10.dp))

            // Balanced Weekly / Monthly toggle pill (uniform 4.dp outer padding, zero uneven gap)
            Row(
                modifier = Modifier
                    .height(44.dp)
                    .clip(ClayPillShape)
                    .background(palette.trackBg)
                    .border(1.dp, palette.rimBorder, ClayPillShape)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChartModeTogglePill(
                    label = s.weekly,
                    selected = mode == "weekly",
                    onClick = {
                        mode = "weekly"
                        selectedIndex = 0
                    },
                    testTag = "chart_toggle_weekly"
                )
                ChartModeTogglePill(
                    label = s.monthly,
                    selected = mode == "monthly",
                    onClick = {
                        mode = "monthly"
                        selectedIndex = 0
                    },
                    testTag = "chart_toggle_monthly"
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        if (activeSeries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.trackBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emptyMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkMuted,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        } else {
            val rawMax = activeSeries.maxOfOrNull { it.second } ?: 0f
            val maxVal = if (rawMax.isFinite() && rawMax > 0f) rawMax else 1f
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(156.dp)
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(if (activeSeries.size > 5) 7.dp else 12.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                activeSeries.forEachIndexed { idx, (label, rawVal) ->
                    val swatch = RainbowChartPalette[idx % RainbowChartPalette.size]
                    val safeRatio = if (rawVal > 0f) (rawVal / maxVal) else 0f
                    val heightFraction = if (safeRatio.isFinite()) safeRatio.coerceIn(0.14f, 1f) else 0.14f
                    val isSelected = idx == safeSelectedIndex
                    val barShape = RoundedCornerShape(
                        topStart = 11.dp,
                        topEnd = 11.dp,
                        bottomStart = 5.dp,
                        bottomEnd = 5.dp
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { selectedIndex = idx },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.84f)
                                    .fillMaxHeight(heightFraction)
                                    .shadow(
                                        elevation = if (isSelected) 12.dp else 5.dp,
                                        shape = barShape,
                                        ambientColor = swatch.glow,
                                        spotColor = swatch.glow,
                                        clip = false
                                    )
                                    .clip(barShape)
                                    .background(swatch.color)
                                    .background(
                                        Brush.verticalGradient(
                                            0f to Color.White.copy(alpha = 0.34f),
                                            0.42f to Color.White.copy(alpha = 0.06f),
                                            1f to Color.Black.copy(alpha = 0.24f)
                                        )
                                    )
                                    .border(
                                        width = if (isSelected) 1.5.dp else 0.7.dp,
                                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.24f),
                                        shape = barShape
                                    )
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawLiquidParticles(
                                        phase = liquidPhaseState.value,
                                        barIndex = idx,
                                        waveAlpha = if (isSelected) 0.34f else 0.22f
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(7.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = if (isSelected) palette.inkPrimary else palette.inkMuted,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartModeTogglePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val palette = ClayTheme.colors
    val activeBrush = Brush.linearGradient(
        0f to FieryOrange,
        0.55f to FieryCrimson,
        1f to FieryDarkRed
    )
    Box(
        modifier = Modifier
            .height(36.dp)
            .clip(ClayPillShape)
            .background(
                brush = if (selected) activeBrush else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
            )
            .border(
                width = if (selected) 0.8.dp else 0.dp,
                color = if (selected) Color.White.copy(alpha = 0.28f) else Color.Transparent,
                shape = ClayPillShape
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
            color = if (selected) Color.White else palette.inkSecondary,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

/**
 * Single-mode Glossy Bar Card with live liquid particle effect (reused by Telecaller Meta Ads Funnel).
 */
@Composable
fun Techy3DBarChartCard(
    title: String,
    subtitle: String,
    headlineMetric: String,
    series: List<Pair<String, Float>>,
    valueFormatter: (Float) -> String,
    emptyMessage: String,
    modifier: Modifier = Modifier
) {
    val palette = ClayTheme.colors
    val cleanSeries = remember(series) { sanitizeSeries(series) }
    var selectedIndex by remember(cleanSeries.size) {
        mutableIntStateOf((cleanSeries.lastIndex).coerceAtLeast(0))
    }
    val safeSelectedIndex = if (cleanSeries.isEmpty()) 0 else selectedIndex.coerceIn(0, cleanSeries.lastIndex)

    val infiniteTransition = rememberInfiniteTransition(label = "liquidFunnelTransition")
    val liquidPhaseState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "liquidFunnelPhase"
    )

    ClayCard(
        elevation = 14.dp,
        contentPadding = PaddingValues(18.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.inkPrimary,
                    fontWeight = FontWeight.Bold
                )
                val tip = if (cleanSeries.isNotEmpty()) {
                    "${cleanSeries[safeSelectedIndex].first} • ${valueFormatter(cleanSeries[safeSelectedIndex].second)}"
                } else subtitle
                Text(
                    text = tip,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.inkSecondary
                )
            }
            Text(
                text = headlineMetric,
                style = MaterialTheme.typography.titleMedium,
                color = palette.accentPrimary,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(14.dp))

        if (cleanSeries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.trackBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emptyMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkMuted
                )
            }
        } else {
            val rawMax = cleanSeries.maxOfOrNull { it.second } ?: 0f
            val maxVal = if (rawMax.isFinite() && rawMax > 0f) rawMax else 1f
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                cleanSeries.forEachIndexed { idx, (label, rawVal) ->
                    val swatch = RainbowChartPalette[idx % RainbowChartPalette.size]
                    val safeRatio = if (rawVal > 0f) (rawVal / maxVal) else 0f
                    val ratio = if (safeRatio.isFinite()) safeRatio.coerceIn(0.14f, 1f) else 0.14f
                    val isSelected = idx == safeSelectedIndex
                    val barShape = RoundedCornerShape(
                        topStart = 10.dp,
                        topEnd = 10.dp,
                        bottomStart = 4.dp,
                        bottomEnd = 4.dp
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { selectedIndex = idx },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.76f)
                                    .fillMaxHeight(ratio)
                                    .shadow(
                                        elevation = if (isSelected) 12.dp else 6.dp,
                                        shape = barShape,
                                        ambientColor = swatch.glow,
                                        spotColor = swatch.glow
                                    )
                                    .clip(barShape)
                                    .background(swatch.color)
                                    .background(
                                        Brush.verticalGradient(
                                            0f to Color.White.copy(alpha = 0.36f),
                                            0.45f to Color.White.copy(alpha = 0.08f),
                                            1f to Color.Black.copy(alpha = 0.22f)
                                        )
                                    )
                                    .border(
                                        width = if (isSelected) 1.5.dp else 0.6.dp,
                                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.22f),
                                        shape = barShape
                                    )
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawLiquidParticles(
                                        phase = liquidPhaseState.value,
                                        barIndex = idx,
                                        waveAlpha = if (isSelected) 0.32f else 0.20f
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = if (isSelected) palette.inkPrimary else palette.inkMuted,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
