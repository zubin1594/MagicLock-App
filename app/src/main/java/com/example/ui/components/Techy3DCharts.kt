package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrightNavyAccent
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.DarkAccentBlue
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.DeepTealContainer
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.WarmBrass

/**
 * Trendy 3D-Style Isometric Claymorphic Column & Sparkline Chart
 * featuring layered perspective front/side/top faces, glossy depth shadows,
 * glowing trend curve, and interactive tap-to-inspect floating tooltip.
 */
@Composable
fun Techy3DBarChartCard(
    title: String,
    subtitle: String,
    headlineMetric: String,
    series: List<Pair<String, Float>>,
    valueFormatter: (Float) -> String,
    emptyMessage: String,
    accentPrimary: Color? = null,
    accentHighlight: Color = WarmBrass,
    modifier: Modifier = Modifier
) {
    val palette = ClayTheme.colors
    val primaryTop = accentPrimary ?: if (palette.isDark) BrightNavyAccent else BrandNavy
    val primaryBottom = if (palette.isDark) Color(0xFF1A3A73) else RoyalNavy
    val sideFaceColor = if (palette.isDark) Color(0xFF0E2144) else Color(0xFF00183A)
    val topFaceColor = if (palette.isDark) DarkAccentBlue else Color(0xFF4F7FE0)

    var selectedIndex by remember(series) { mutableIntStateOf((series.lastIndex).coerceAtLeast(0)) }

    ClayCard(
        elevation = 14.dp,
        contentPadding = PaddingValues(18.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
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
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = headlineMetric,
                style = MaterialTheme.typography.titleLarge,
                color = palette.accentTeal,
                fontWeight = FontWeight.ExtraBold
            )
        }

        // Interactive Floating Tooltip Banner
        if (series.isNotEmpty() && selectedIndex in series.indices) {
            val (selLabel, selVal) = series[selectedIndex]
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = ClayPillShape,
                color = palette.accentSoftBg
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = selLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.accentPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.inkMuted
                    )
                    Text(
                        text = valueFormatter(selVal),
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.inkPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "(Tap any bar)",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.inkMuted
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        if (series.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.inputSurface),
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
            val gridLineColor = palette.divider
            val floorColor = if (palette.isDark) Color(0xFF0A0B0E) else Color(0xFFD9DFEE)

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp)
                    .pointerInput(series) {
                        detectTapGestures { offset ->
                            val slotW = size.width.toFloat() / series.size.coerceAtLeast(1)
                            val tapped = (offset.x / slotW).toInt().coerceIn(0, series.lastIndex)
                            selectedIndex = tapped
                        }
                    }
            ) {
                val count = series.size.coerceAtLeast(1)
                val slotW = size.width / count
                val barW = (slotW * 0.44f).coerceIn(22f, 52f)
                val depthX = barW * 0.28f
                val depthY = barW * 0.20f
                val topPad = 24f
                val bottomY = size.height - 14f
                val usableH = (bottomY - topPad).coerceAtLeast(40f)

                // Soft perspective horizontal guide gridlines
                for (step in 0..3) {
                    val y = topPad + (usableH / 3f) * step
                    drawLine(
                        color = gridLineColor.copy(alpha = 0.65f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.5f
                    )
                }

                val sparkPoints = mutableListOf<Offset>()

                series.forEachIndexed { idx, (_, rawVal) ->
                    val ratio = (rawVal / maxVal).coerceIn(0.10f, 1f)
                    val barH = usableH * ratio
                    val xLeft = slotW * idx + (slotW - barW - depthX) / 2f
                    val yTop = bottomY - barH
                    val isSelected = idx == selectedIndex

                    // 1. Soft 3D Ground Shadow ellipse under each column
                    drawOval(
                        color = floorColor.copy(alpha = if (isSelected) 0.85f else 0.55f),
                        topLeft = Offset(xLeft - 4f, bottomY - 5f),
                        size = Size(barW + depthX + 10f, 12f)
                    )

                    // 2. Extruded 3D Right Side Face
                    val rightFace = Path().apply {
                        moveTo(xLeft + barW, yTop)
                        lineTo(xLeft + barW + depthX, yTop - depthY)
                        lineTo(xLeft + barW + depthX, bottomY - depthY)
                        lineTo(xLeft + barW, bottomY)
                        close()
                    }
                    drawPath(
                        path = rightFace,
                        color = if (isSelected) DeepTeal else sideFaceColor
                    )

                    // 3. Glossy 3D Front Face
                    val frontGrad = if (isSelected) {
                        Brush.verticalGradient(
                            colors = listOf(DeepTealContainer, DeepTeal),
                            startY = yTop,
                            endY = bottomY
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(primaryTop, primaryBottom),
                            startY = yTop,
                            endY = bottomY
                        )
                    }
                    drawRect(
                        brush = frontGrad,
                        topLeft = Offset(xLeft, yTop),
                        size = Size(barW, barH)
                    )

                    // Subtle specular gloss strip on left edge of front face
                    drawRect(
                        color = Color.White.copy(alpha = if (isSelected) 0.28f else 0.16f),
                        topLeft = Offset(xLeft + 3f, yTop + 2f),
                        size = Size(barW * 0.18f, (barH - 4f).coerceAtLeast(0f))
                    )

                    // 4. 3D Isometric Top Cap
                    val topCap = Path().apply {
                        moveTo(xLeft, yTop)
                        lineTo(xLeft + depthX, yTop - depthY)
                        lineTo(xLeft + barW + depthX, yTop - depthY)
                        lineTo(xLeft + barW, yTop)
                        close()
                    }
                    drawPath(
                        path = topCap,
                        color = if (isSelected) accentHighlight else topFaceColor
                    )

                    sparkPoints.add(Offset(xLeft + (barW + depthX) / 2f, yTop - depthY - 8f))
                }

                // 5. Floating Glowing Trend Sparkline connecting 3D bar peaks
                if (sparkPoints.size >= 2) {
                    val trendPath = Path().apply {
                        moveTo(sparkPoints.first().x, sparkPoints.first().y)
                        for (i in 1 until sparkPoints.size) {
                            val prev = sparkPoints[i - 1]
                            val curr = sparkPoints[i]
                            val midX = (prev.x + curr.x) / 2f
                            cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                        }
                    }
                    drawPath(
                        path = trendPath,
                        color = accentHighlight.copy(alpha = 0.28f),
                        style = Stroke(width = 10f, cap = StrokeCap.Round)
                    )
                    drawPath(
                        path = trendPath,
                        color = accentHighlight,
                        style = Stroke(width = 4f, cap = StrokeCap.Round)
                    )
                }

                sparkPoints.forEachIndexed { idx, pt ->
                    val isSel = idx == selectedIndex
                    drawCircle(color = Color.White, radius = if (isSel) 8f else 5.5f, center = pt)
                    drawCircle(color = if (isSel) DeepTeal else accentHighlight, radius = if (isSel) 5f else 3.2f, center = pt)
                }
            }

            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                series.forEachIndexed { idx, (label, _) ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (idx == selectedIndex) palette.accentPrimary else palette.inkSecondary,
                        fontWeight = if (idx == selectedIndex) FontWeight.ExtraBold else FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
