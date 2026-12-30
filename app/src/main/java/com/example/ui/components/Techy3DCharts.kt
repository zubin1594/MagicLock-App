package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentCrimson
import com.example.ui.theme.AccentDeepRed
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.RainbowChartPalette

/**
 * High-contrast glossy Rainbow Sales Bar Graph with Weekly/Monthly toggle,
 * interactive tap tooltip, and glossy vertical sheen overlay (exact match to HTML).
 */
@Composable
fun RainbowSalesChartCard(
    title: String = "Sales Overview",
    weeklySeries: List<Pair<String, Float>>,
    monthlySeries: List<Pair<String, Float>>,
    valueFormatter: (Float) -> String,
    emptyMessage: String,
    modifier: Modifier = Modifier
) {
    val palette = ClayTheme.colors
    var mode by remember { mutableStateOf("weekly") }
    val activeSeries = if (mode == "weekly") weeklySeries else monthlySeries
    var selectedIndex by remember(activeSeries) {
        mutableIntStateOf((activeSeries.lastIndex).coerceAtLeast(0))
    }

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
                val tooltipText = if (activeSeries.isNotEmpty() && selectedIndex in activeSeries.indices) {
                    val (lbl, value) = activeSeries[selectedIndex]
                    "$lbl • ${valueFormatter(value)}"
                } else {
                    "Tap a bar to inspect"
                }
                Text(
                    text = tooltipText,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.inkSecondary,
                    maxLines = 1
                )
            }
            Spacer(Modifier.width(8.dp))

            // Weekly / Monthly peeled-pill toggle
            Row(
                modifier = Modifier
                    .clip(ClayPillShape)
                    .background(palette.surfaceGlass)
                    .border(1.dp, palette.rimBorder, ClayPillShape)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                ChartModeTogglePill(
                    label = "Weekly",
                    selected = mode == "weekly",
                    onClick = { mode = "weekly" },
                    testTag = "chart_toggle_weekly"
                )
                ChartModeTogglePill(
                    label = "Monthly",
                    selected = mode == "monthly",
                    onClick = { mode = "monthly" },
                    testTag = "chart_toggle_monthly"
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        if (activeSeries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(136.dp)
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
            val maxVal = (activeSeries.maxOfOrNull { it.second } ?: 1f).coerceAtLeast(1f)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                activeSeries.forEachIndexed { idx, (label, rawVal) ->
                    val swatch = RainbowChartPalette[idx % RainbowChartPalette.size]
                    val heightFraction = (rawVal / maxVal).coerceIn(0.14f, 1f)
                    val isSelected = idx == selectedIndex
                    val barShape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 4.dp, bottomEnd = 4.dp)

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
                                    .fillMaxWidth(0.86f)
                                    .fillMaxHeight(heightFraction)
                                    .shadow(
                                        elevation = if (isSelected) 12.dp else 6.dp,
                                        shape = barShape,
                                        ambientColor = swatch.glow,
                                        spotColor = swatch.glow,
                                        clip = false
                                    )
                                    .clip(barShape)
                                    .background(swatch.color)
                                    // Glossy vertical sheen overlay matching `.rainbow-bar::after`
                                    .background(
                                        Brush.verticalGradient(
                                            0f to Color.White.copy(alpha = 0.42f),
                                            0.45f to Color.White.copy(alpha = 0.08f),
                                            1f to Color.Black.copy(alpha = 0.22f)
                                        )
                                    )
                                    .border(
                                        width = if (isSelected) 1.5.dp else 0.6.dp,
                                        color = if (isSelected) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.22f),
                                        shape = barShape
                                    )
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = if (isSelected) palette.inkPrimary else palette.inkMuted,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            maxLines = 1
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
        0f to AccentOrange,
        0.58f to AccentCrimson,
        1f to AccentDeepRed
    )
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(ClayPillShape)
            .background(
                brush = if (selected) activeBrush else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = if (selected) Color.White else palette.inkSecondary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

/**
 * Single-mode Glossy Rainbow Bar Card (reused by Telecaller Meta Ads Funnel).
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
    var selectedIndex by remember(series) { mutableIntStateOf((series.lastIndex).coerceAtLeast(0)) }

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
                val tip = if (series.isNotEmpty() && selectedIndex in series.indices) {
                    "${series[selectedIndex].first} • ${valueFormatter(series[selectedIndex].second)}"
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

        if (series.isEmpty()) {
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
            val maxVal = (series.maxOfOrNull { it.second } ?: 1f).coerceAtLeast(1f)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                series.forEachIndexed { idx, (label, rawVal) ->
                    val swatch = RainbowChartPalette[idx % RainbowChartPalette.size]
                    val ratio = (rawVal / maxVal).coerceIn(0.14f, 1f)
                    val isSelected = idx == selectedIndex
                    val barShape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 4.dp, bottomEnd = 4.dp)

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
                                            0f to Color.White.copy(alpha = 0.42f),
                                            0.45f to Color.White.copy(alpha = 0.08f),
                                            1f to Color.Black.copy(alpha = 0.22f)
                                        )
                                    )
                                    .border(
                                        width = if (isSelected) 1.5.dp else 0.6.dp,
                                        color = if (isSelected) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.22f),
                                        shape = barShape
                                    )
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = if (isSelected) palette.inkPrimary else palette.inkMuted,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
