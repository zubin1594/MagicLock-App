package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.api.ApiConfig
import com.example.data.api.OrderItem
import com.example.ui.i18n.AppLocale
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.FieryCrimson
import com.example.ui.theme.FieryDarkRed
import com.example.ui.theme.FieryOrange
import com.example.util.PlatformUtils
import com.example.util.QrCodeUtil
import kotlin.math.ceil

private val PaperWhite = Color(0xFFFAFAFA)
private val PaperCreamBottom = Color(0xFFF3F4F6)
private val ReceiptInkBlack = Color(0xFF111111)
private val ReceiptInkDark = Color(0xFF222222)
private val ReceiptInkMuted = Color(0xFF5A5A60)
private val ReceiptDividerGray = Color(0xFF9CA3AF)

/**
 * Custom Compose Shape producing a crisp thermal paper receipt with softly rounded
 * top corners and a realistic serrated zigzag sawtooth cut edge along the bottom.
 */
class ThermalReceiptShape(
    private val toothWidth: Dp = 10.dp,
    private val toothHeight: Dp = 7.dp,
    private val topCornerRadius: Dp = 8.dp
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val tw = with(density) { toothWidth.toPx() }.coerceAtLeast(6f)
        val th = with(density) { toothHeight.toPx() }.coerceAtLeast(4f)
        val r = with(density) { topCornerRadius.toPx() }.coerceAtMost(size.minDimension / 4f)
        val w = size.width
        val h = size.height
        val baseY = (h - th).coerceAtLeast(r + 2f)

        val teethCount = ceil(w / tw).toInt().coerceAtLeast(6)
        val actualToothW = w / teethCount

        val path = Path().apply {
            moveTo(0f, r)
            quadraticTo(0f, 0f, r, 0f)
            lineTo(w - r, 0f)
            quadraticTo(w, 0f, w, r)
            lineTo(w, baseY)

            var x = w
            for (i in 0 until teethCount) {
                val midX = x - actualToothW / 2f
                val nextX = x - actualToothW
                lineTo(midX, h)
                lineTo(nextX.coerceAtLeast(0f), baseY)
                x = nextX
            }
            close()
        }
        return Outline.Generic(path)
    }
}

@Composable
private fun ReceiptDashedDivider(
    color: Color = ReceiptDividerGray,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(2.dp)
    ) {
        val y = size.height / 2f
        drawLine(
            color = color,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.25.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f), 0f)
        )
    }
}

/**
 * Realistic printed white thermal paper receipt card for Recent Orders:
 * - Bottom serrated zigzag cut edge
 * - Floating shadow + subtle peeled/curled shading at all 4 corners
 * - High-contrast black text on #FAFAFA paper with dashed dividers & tabular alignment
 * - Smooth vertical unfold/expand animation revealing full details, serial, policy & PDF actions
 * - Subtle sweeping diagonal light sheen/shine
 * - Crisp scannable Code-128 barcode at the bottom
 */
@Composable
fun PaperReceiptOrderCard(
    order: OrderItem,
    baseUrl: String,
    isSendingEmailPdf: Boolean,
    onEmailPdf: (String) -> Unit,
    onDownloadPdf: (String) -> Unit,
    onSharePdf: (String) -> Unit,
    onRenew: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    var expanded by remember { mutableStateOf(false) }

    val shortOrdId = remember(order.orderNumber, order.id) {
        PlatformUtils.shortNumericOrderId(order.orderNumber, order.id)
    }
    val resolvedPdfUrl = remember(order.pdfUrl, order.pdfToken, baseUrl) {
        ApiConfig.insurancePdfUrl(order.pdfUrl, order.pdfToken, baseUrl)
    }
    val barcodeText = remember(order.orderNumber, shortOrdId) {
        order.orderNumber.ifBlank { "ML-$shortOrdId" }
    }
    val barcodeBitmap by produceState<Bitmap?>(
        initialValue = QrCodeUtil.getCachedBarcodeBitmap(
            content = barcodeText,
            widthPx = 320,
            heightPx = 64,
            darkColor = android.graphics.Color.rgb(17, 17, 17),
            lightColor = android.graphics.Color.TRANSPARENT
        ),
        key1 = barcodeText
    ) {
        if (value == null) {
            value = withContext(Dispatchers.Default) {
                QrCodeUtil.generateBarcodeBitmap(
                    content = barcodeText,
                    widthPx = 320,
                    heightPx = 64,
                    darkColor = android.graphics.Color.rgb(17, 17, 17),
                    lightColor = android.graphics.Color.TRANSPARENT
                )
            }
        }
    }

    val receiptShape = remember {
        ThermalReceiptShape(toothWidth = 11.dp, toothHeight = 7.dp, topCornerRadius = 6.dp)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "receipt_sheen")
    val sheenProgressState = infiniteTransition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sheen_progress"
    )

    val statusColor = remember(order.paymentStatus) {
        when (order.paymentStatus.lowercase()) {
            "paid", "completed", "success", "active" -> Color(0xFF065F46)
            "pending", "partial" -> Color(0xFF9A3412)
            "failed", "cancelled", "overdue" -> Color(0xFF991B1B)
            else -> Color(0xFF1F2937)
        }
    }
    val statusBg = remember(order.paymentStatus) {
        when (order.paymentStatus.lowercase()) {
            "paid", "completed", "success", "active" -> Color(0xFFD1FAE5)
            "pending", "partial" -> Color(0xFFFFEDD5)
            "failed", "cancelled", "overdue" -> Color(0xFFFEE2E2)
            else -> Color(0xFFE5E7EB)
        }
    }

    val unitPrice = remember(order.amountCharged, order.quantity) {
        val qty = order.quantity.coerceAtLeast(1)
        order.amountCharged / qty
    }

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            // Extra bottom inset gives the floating zigzag shadow breathing room
            .padding(bottom = 4.dp)
            .drawBehind {
                // Soft ambient floating shadow beneath receipt (extra angled corner lift)
                val leftShadow = Offset(10f, size.height - 6f)
                val rightShadow = Offset(size.width - 10f, size.height - 6f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = if (palette.isDark) 0.55f else 0.16f),
                            Color.Transparent
                        ),
                        center = leftShadow,
                        radius = 48.dp.toPx()
                    ),
                    center = leftShadow,
                    radius = 48.dp.toPx()
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = if (palette.isDark) 0.55f else 0.16f),
                            Color.Transparent
                        ),
                        center = rightShadow,
                        radius = 48.dp.toPx()
                    ),
                    center = rightShadow,
                    radius = 48.dp.toPx()
                )
            }
            .shadow(
                elevation = if (palette.isDark) 14.dp else 12.dp,
                shape = receiptShape,
                ambientColor = if (palette.isDark) Color(0x88FFFFFF) else Color(0x38000000),
                spotColor = if (palette.isDark) Color(0xCC000000) else Color(0x45000000)
            )
            .clip(receiptShape)
            .background(
                Brush.verticalGradient(
                    0f to Color(0xFFFFFFFF),
                    0.5f to PaperWhite,
                    1f to PaperCreamBottom
                )
            )
            .drawWithContent {
                drawContent()

                // Subtle peeled/curled shading at all 4 corners for a 3D physical paper feel
                val cornerRadius = 64.dp.toPx()
                val curlAlpha = 0.075f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Black.copy(alpha = curlAlpha), Color.Transparent),
                        center = Offset(0f, 0f),
                        radius = cornerRadius
                    ),
                    center = Offset(0f, 0f),
                    radius = cornerRadius
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Black.copy(alpha = curlAlpha), Color.Transparent),
                        center = Offset(size.width, 0f),
                        radius = cornerRadius
                    ),
                    center = Offset(size.width, 0f),
                    radius = cornerRadius
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Black.copy(alpha = curlAlpha * 1.25f), Color.Transparent),
                        center = Offset(0f, size.height - 6.dp.toPx()),
                        radius = cornerRadius
                    ),
                    center = Offset(0f, size.height - 6.dp.toPx()),
                    radius = cornerRadius
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Black.copy(alpha = curlAlpha * 1.25f), Color.Transparent),
                        center = Offset(size.width, size.height - 6.dp.toPx()),
                        radius = cornerRadius
                    ),
                    center = Offset(size.width, size.height - 6.dp.toPx()),
                    radius = cornerRadius
                )

                // Soft diagonal light sheen sweeping gently across the receipt paper
                val w = size.width
                val h = size.height
                val sheenStart = w * sheenProgressState.value
                val sheenWidth = w * 0.34f
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.42f),
                            Color(0xFFFFFFFF).copy(alpha = 0.56f),
                            Color.White.copy(alpha = 0.18f),
                            Color.Transparent
                        ),
                        start = Offset(sheenStart - sheenWidth, 0f),
                        end = Offset(sheenStart + sheenWidth, h * 0.72f)
                    )
                )
            }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = FieryCrimson.copy(alpha = 0.14f)),
                onClick = { expanded = !expanded }
            )
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .testTag("order_card_${order.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Thermal Header Line: Brand + Order ID + Status Stamp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.officialReceiptBanner,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FieryCrimson
                    )
                    Text(
                        text = "${s.orderNoLabel} #$shortOrdId  •  ${order.orderDate.take(10).ifBlank { "—" }}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReceiptInkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(statusBg)
                        .border(1.dp, statusColor.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                        .testTag("order_status_badge_${order.id}")
                ) {
                    val statusDisplay = when (order.paymentStatus.trim().lowercase()) {
                        "paid", "completed", "success", "verified" -> "PAID"
                        "pending", "partial" -> "PENDING"
                        "failed", "cancelled", "declined" -> "FAILED"
                        else -> order.paymentStatus.uppercase().ifBlank { "PAID" }
                    }
                    Text(
                        text = statusDisplay,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp,
                        color = statusColor
                    )
                }
            }

            // Show Razorpay Payment ID clearly alongside status on Insurance Renewal / Razorpay receipts
            val compactPaymentId = order.effectivePaymentId
            if (!compactPaymentId.isNullOrBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PAYMENT ID",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReceiptInkMuted
                    )
                    Text(
                        text = compactPaymentId,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ReceiptInkDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("order_payment_id_${order.id}")
                    )
                }
            }

            ReceiptDashedDivider()

            // Customer & Summary Row (Compact View)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.customerName.ifBlank { "Customer" },
                        style = MaterialTheme.typography.titleMedium,
                        color = ReceiptInkBlack,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = order.productName.ifBlank { "Magic Lock Product" },
                        style = MaterialTheme.typography.bodySmall,
                        color = ReceiptInkDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = PlatformUtils.formatInr(order.amountCharged),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ReceiptInkBlack
                    )
                    Text(
                        text = "QTY ${order.quantity.coerceAtLeast(1)} • ${order.paymentMode.uppercase()}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.5.sp,
                        color = ReceiptInkMuted
                    )
                }
            }

            // Expandable Full Thermal Receipt Body
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(spring(dampingRatio = 0.82f, stiffness = 360f)) + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReceiptDashedDivider()

                    // Tabular Item Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = s.qtyLabel,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ReceiptInkMuted,
                            modifier = Modifier.width(34.dp)
                        )
                        Text(
                            text = s.itemLabel,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ReceiptInkMuted,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = s.amountLabel,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ReceiptInkMuted,
                            textAlign = TextAlign.End
                        )
                    }

                    // Tabular Item Line
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "${order.quantity.coerceAtLeast(1)}x",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = ReceiptInkBlack,
                            modifier = Modifier.width(34.dp)
                        )
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = order.productName.ifBlank { "Magic Lock Device" },
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ReceiptInkBlack
                            )
                            Text(
                                text = "Unit: ${PlatformUtils.formatInr(unitPrice)}${if (order.sku.isNotBlank()) " • ${order.sku}" else ""}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.5.sp,
                                color = ReceiptInkMuted
                            )
                        }
                        Text(
                            text = PlatformUtils.formatInr(order.amountCharged),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = ReceiptInkBlack,
                            textAlign = TextAlign.End
                        )
                    }

                    ReceiptDashedDivider()

                    // Detailed Customer / Policy / Serial Fields
                    ReceiptKVLine(s.orderNoLabel, "#$shortOrdId${if (order.orderNumber.isNotBlank() && order.orderNumber != shortOrdId) " (${order.orderNumber})" else ""}")
                    ReceiptKVLine(s.customerLabel, order.customerName.ifBlank { "—" })
                    ReceiptKVLine(s.phoneLabel, order.customerPhone.ifBlank { "—" })
                    if (order.customerEmail.isNotBlank()) {
                        ReceiptKVLine(s.emailLabel, order.customerEmail)
                    }
                    val loc = listOf(order.customerCity, order.customerState, order.customerPin)
                        .filter { it.isNotBlank() }
                        .joinToString(", ")
                    if (loc.isNotBlank()) {
                        ReceiptKVLine(s.idLocationLabel, loc)
                    }
                    if (order.sku.isNotBlank()) {
                        ReceiptKVLine(s.serialNumberLabel, order.sku)
                    }
                    if (order.customerAadhaarMasked.isNotBlank()) {
                        ReceiptKVLine("AADHAAR", order.customerAadhaarMasked)
                    }
                    if (order.policyNumber.isNotBlank()) {
                        ReceiptKVLine(s.policyNumberLabel, "${order.policyNumber} (${order.insuranceType})")
                    }
                    if (order.endDate.isNotBlank()) {
                        ReceiptKVLine(s.validUntilPrefix, order.endDate)
                    }
                    val expandedPaymentId = order.effectivePaymentId
                    if (!expandedPaymentId.isNullOrBlank()) {
                        ReceiptKVLine("PAYMENT ID", expandedPaymentId)
                    }
                    if (order.createdByName.isNotBlank()) {
                        ReceiptKVLine(s.partnerDesk, "${order.createdByName} (${order.createdByRole})")
                    }

                    ReceiptDashedDivider()

                    // Grand Total Line
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${s.totalLabel} (${order.paymentMode.uppercase()})",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ReceiptInkBlack
                        )
                        Text(
                            text = PlatformUtils.formatInr(order.amountCharged),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = FieryCrimson
                        )
                    }

                    Spacer(Modifier.height(2.dp))

                    // Crisp high-contrast PDF & Renewal actions matched to the app's global theme accent
                    ReceiptPrimaryActionButton(
                        text = if (isSendingEmailPdf) s.emailSending else s.emailPdf,
                        icon = Icons.Rounded.Email,
                        enabled = !isSendingEmailPdf,
                        onClick = { onEmailPdf(resolvedPdfUrl) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("order_email_pdf_${order.id}")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReceiptOutlineActionButton(
                            text = s.downloadPdf,
                            icon = Icons.Rounded.Download,
                            tint = FieryCrimson,
                            onClick = { onDownloadPdf(resolvedPdfUrl) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("order_pdf_${order.id}")
                        )
                        ReceiptOutlineActionButton(
                            text = s.sharePdf,
                            icon = Icons.Rounded.Share,
                            tint = FieryCrimson,
                            onClick = { onSharePdf(resolvedPdfUrl) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("order_share_pdf_${order.id}")
                        )
                    }

                    ReceiptOutlineActionButton(
                        text = s.renewInsurance,
                        icon = Icons.Rounded.Shield,
                        tint = FieryCrimson,
                        onClick = onRenew,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("order_renew_${order.id}")
                    )
                }
            }

            // Bottom Decorative Code-128 Barcode + Toggle Cue
            ReceiptDashedDivider(color = ReceiptDividerGray.copy(alpha = 0.65f))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                val resolvedBarcode = barcodeBitmap
                if (resolvedBarcode != null) {
                    val barcodeImage = remember(resolvedBarcode) { resolvedBarcode.asImageBitmap() }
                    Image(
                        bitmap = barcodeImage,
                        contentDescription = "Order barcode $barcodeText",
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier
                            .fillMaxWidth(if (expanded) 0.88f else 0.62f)
                            .height(if (expanded) 34.dp else 20.dp)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (expanded) "*${s.thankYouReceiptFooter}*" else "*$barcodeText*",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        color = ReceiptInkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (expanded) s.tapToCollapseReceipt else s.tapToExpandReceipt,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.4.sp,
                            color = FieryCrimson
                        )
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (expanded) s.tapToCollapseReceipt else s.tapToExpandReceipt,
                            tint = FieryCrimson,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReceiptKVLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = ReceiptInkMuted,
            modifier = Modifier.padding(end = 10.dp)
        )
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = ReceiptInkBlack,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ReceiptPrimaryActionButton(
    text: String,
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgBrush = if (enabled) {
        Brush.linearGradient(
            0f to FieryOrange,
            0.52f to FieryCrimson,
            1f to FieryDarkRed
        )
    } else {
        Brush.linearGradient(listOf(Color(0xFF9CA3AF), Color(0xFF6B7280)))
    }
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgBrush)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(7.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ReceiptOutlineActionButton(
    text: String,
    icon: ImageVector,
    tint: Color = ReceiptInkBlack,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, tint.copy(alpha = 0.38f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = tint.copy(alpha = 0.06f),
            contentColor = tint
        ),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
