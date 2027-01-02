package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ClayTheme

/**
 * Recognizable brand vector logos for Magic Lock Official Social Media Channels:
 * Instagram, Facebook, YouTube, and WhatsApp.
 */
@Composable
fun InstagramBrandLogo(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Instagram logo" }
    ) {
        val w = this.size.width
        val h = this.size.height
        val corner = w * 0.27f

        // Authentic Instagram gradient rounded square
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFEDA75),
                    Color(0xFFFA7E1E),
                    Color(0xFFD62976),
                    Color(0xFF962FBF),
                    Color(0xFF4F5BD5)
                ),
                start = Offset(0f, h),
                end = Offset(w, 0f)
            ),
            cornerRadius = CornerRadius(corner, corner)
        )

        val strokeW = w * 0.085f
        val inset = w * 0.21f
        // Inner white camera rounded outline
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(inset, inset),
            size = Size(w - inset * 2f, h - inset * 2f),
            cornerRadius = CornerRadius(w * 0.17f, w * 0.17f),
            style = Stroke(width = strokeW)
        )

        // Central camera lens circle
        drawCircle(
            color = Color.White,
            radius = w * 0.155f,
            center = Offset(w * 0.5f, h * 0.5f),
            style = Stroke(width = strokeW)
        )

        // Top-right flash dot
        drawCircle(
            color = Color.White,
            radius = w * 0.045f,
            center = Offset(w * 0.675f, h * 0.325f)
        )
    }
}

@Composable
fun FacebookBrandLogo(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Facebook logo" }
    ) {
        val w = this.size.width
        val h = this.size.height

        // Authentic Facebook blue circle
        drawCircle(
            color = Color(0xFF1877F2),
            radius = w * 0.5f,
            center = Offset(w * 0.5f, h * 0.5f)
        )

        // Crisp geometric white 'f' glyph
        val path = Path().apply {
            moveTo(w * 0.575f, h * 0.99f)
            lineTo(w * 0.575f, h * 0.635f)
            lineTo(w * 0.695f, h * 0.635f)
            lineTo(w * 0.718f, h * 0.495f)
            lineTo(w * 0.575f, h * 0.495f)
            lineTo(w * 0.575f, h * 0.405f)
            cubicTo(w * 0.575f, h * 0.365f, w * 0.594f, h * 0.33f, w * 0.655f, h * 0.33f)
            lineTo(w * 0.725f, h * 0.33f)
            lineTo(w * 0.725f, h * 0.21f)
            cubicTo(w * 0.69f, h * 0.205f, w * 0.648f, h * 0.20f, w * 0.605f, h * 0.20f)
            cubicTo(w * 0.485f, h * 0.20f, w * 0.425f, h * 0.275f, w * 0.425f, h * 0.39f)
            lineTo(w * 0.425f, h * 0.495f)
            lineTo(w * 0.31f, h * 0.495f)
            lineTo(w * 0.31f, h * 0.635f)
            lineTo(w * 0.425f, h * 0.635f)
            lineTo(w * 0.425f, h * 0.99f)
            close()
        }
        drawPath(path = path, color = Color.White)
    }
}

@Composable
fun YouTubeBrandLogo(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "YouTube logo" }
    ) {
        val w = this.size.width
        val h = this.size.height
        val rectH = h * 0.72f
        val topOffset = (h - rectH) / 2f

        // Authentic YouTube red rounded rectangle
        drawRoundRect(
            color = Color(0xFFFF0000),
            topLeft = Offset(0f, topOffset),
            size = Size(w, rectH),
            cornerRadius = CornerRadius(w * 0.22f, w * 0.22f)
        )

        // Centered white play triangle
        val playPath = Path().apply {
            moveTo(w * 0.405f, h * 0.34f)
            lineTo(w * 0.405f, h * 0.66f)
            lineTo(w * 0.675f, h * 0.50f)
            close()
        }
        drawPath(path = playPath, color = Color.White)
    }
}

@Composable
fun WhatsAppBrandLogo(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "WhatsApp logo" }
    ) {
        val w = this.size.width
        val h = this.size.height

        // Authentic WhatsApp green speech bubble with bottom-left tail
        val bubbleTail = Path().apply {
            moveTo(w * 0.17f, h * 0.73f)
            lineTo(w * 0.06f, h * 0.94f)
            lineTo(w * 0.29f, h * 0.84f)
            close()
        }
        drawPath(path = bubbleTail, color = Color(0xFF25D366))

        drawCircle(
            color = Color(0xFF25D366),
            radius = w * 0.46f,
            center = Offset(w * 0.52f, h * 0.48f)
        )

        // White outer speech ring accent
        drawCircle(
            color = Color.White.copy(alpha = 0.22f),
            radius = w * 0.38f,
            center = Offset(w * 0.52f, h * 0.48f),
            style = Stroke(width = w * 0.045f)
        )

        // Clean white telephone receiver glyph
        val handset = Path().apply {
            moveTo(w * 0.35f, h * 0.31f)
            cubicTo(w * 0.32f, h * 0.35f, w * 0.32f, h * 0.43f, w * 0.38f, h * 0.53f)
            cubicTo(w * 0.45f, h * 0.63f, w * 0.55f, h * 0.68f, w * 0.64f, h * 0.66f)
            cubicTo(w * 0.68f, h * 0.65f, w * 0.71f, h * 0.61f, w * 0.70f, h * 0.58f)
            lineTo(w * 0.63f, h * 0.54f)
            cubicTo(w * 0.61f, h * 0.53f, w * 0.59f, h * 0.54f, w * 0.57f, h * 0.56f)
            cubicTo(w * 0.53f, h * 0.55f, w * 0.47f, h * 0.49f, w * 0.45f, h * 0.44f)
            cubicTo(w * 0.47f, h * 0.42f, w * 0.48f, h * 0.40f, w * 0.46f, h * 0.37f)
            lineTo(w * 0.42f, h * 0.30f)
            cubicTo(w * 0.40f, h * 0.28f, w * 0.37f, h * 0.29f, w * 0.35f, h * 0.31f)
            close()
        }
        drawPath(path = handset, color = Color.White)
    }
}

/**
 * Tactile 48.dp+ channel button displaying a real social brand logo alongside its label,
 * preserving Magic Lock's Off-White + Orange-to-Dark-Red surface styling.
 */
@Composable
fun SocialChannelLogoButton(
    label: String,
    logo: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    val palette = ClayTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, palette.rimBorder),
        modifier = modifier
            .heightIn(min = 48.dp)
            .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            logo()
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = palette.inkPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
