package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.api.ApiConfig
import com.example.data.api.OrderItem
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayEmptyStateCard
import com.example.ui.components.ClayFilterChip
import com.example.ui.components.ClayHeroShape
import com.example.ui.components.ClayIconBadge
import com.example.ui.components.ClayInputShape
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.ClaySecondaryButton
import com.example.ui.components.ClaySectionHeader
import com.example.ui.components.ClayStatusPill
import com.example.ui.components.ClayTopHeader
import com.example.ui.components.statusPillColors
import com.example.ui.state.MainUiState
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.ClayInputSurface
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.KpiNumberStyle
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SoftBlueTint
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarmBrass
import com.example.ui.theme.WarmBrassDark
import com.example.ui.theme.WhatsAppGreen
import com.example.util.PlatformUtils

/**
 * Dealer / Distributor Dashboard matching Stitch Tactile Clay screen.png:
 * - Header (Magic Lock Logo, Name & Role, Alerts Bell)
 * - Fast Order Desk Hero Card ("Punch Order" + "View Catalog")
 * - KPI Grid: Sales + Trend Graph, Orders, Top Product, Pending Payments
 * - Distributor Read-Only Network Filter (GET /users.php, strictly NO "Add Dealer" button)
 * - Expandable Order History with Insurance PDF download (/insurance_pdf.php?token=) & WhatsApp Share
 */
@Composable
fun DashboardScreen(
    uiState: MainUiState,
    onOpenAlerts: () -> Unit,
    onOpenCatalog: () -> Unit,
    onPunchOrderClick: () -> Unit,
    onSelectScope: (String) -> Unit,
    onRefresh: () -> Unit,
    onRenewOrder: (OrderItem) -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val user = uiState.user
    val orders = uiState.scopedOrders

    val totalSales = remember(orders) { orders.sumOf { it.amountCharged } }
    val pendingOrders = remember(orders) { orders.filter { !it.paymentStatus.equals("Paid", true) } }
    val pendingAmount = remember(pendingOrders) { pendingOrders.sumOf { it.amountCharged } }
    val topProduct = remember(orders) {
        orders.groupBy { it.productName }
            .maxByOrNull { it.value.size }
            ?.let { it.key to it.value.size }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top Brand Header matching screen.png
            item {
                ClayTopHeader(
                    title = "Magic Lock",
                    subtitle = listOfNotNull(
                        user?.fullName?.takeIf { it.isNotBlank() },
                        user?.role?.takeIf { it.isNotBlank() }
                    ).joinToString(" · ").ifBlank { "Partner Desk" },
                    unreadCount = uiState.unreadBroadcastCount,
                    onBellClick = onOpenAlerts
                )
            }

            // Live API Error Banner (if server unreachable)
            if (!uiState.dataError.isNullOrBlank()) {
                item {
                    Surface(
                        shape = ClayInputShape,
                        color = ErrorContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = uiState.dataError,
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorCrimson,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Retry",
                                style = MaterialTheme.typography.labelMedium,
                                color = RoyalNavy,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable(onClick = onRefresh)
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Hero Fast Order Desk Card (exact screen.png aesthetic)
            item {
                ClayCard(
                    shape = ClayHeroShape,
                    elevation = 16.dp,
                    contentPadding = PaddingValues(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Text(
                        text = "Fast Order Desk",
                        style = MaterialTheme.typography.labelLarge,
                        color = DeepTeal,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Punch a customer order",
                        style = MaterialTheme.typography.headlineLarge,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Select live products, verify KYC, record Cash or UPI payment, and generate New India Assurance PDF.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ClayPrimaryButton(
                            text = "Punch Order",
                            icon = Icons.Rounded.AddCircleOutline,
                            onClick = onPunchOrderClick,
                            modifier = Modifier.weight(1f),
                            testTag = "hero_punch_order_button"
                        )
                        ClaySecondaryButton(
                            text = "Catalog",
                            icon = Icons.Rounded.Inventory2,
                            contentColor = WarmBrassDark,
                            onClick = onOpenCatalog,
                            modifier = Modifier.weight(0.9f),
                            testTag = "hero_catalog_button"
                        )
                    }
                }
            }

            // Distributor Read-Only Network Filter (GET /users.php — strictly NO Add Dealer button)
            if (uiState.isDistributorOrAdmin) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Dealer Network Filter",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${uiState.dealers.size} Dealers",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ClayFilterChip(
                                label = "All Network",
                                selected = uiState.scopeFilter == "ALL",
                                onClick = { onSelectScope("ALL") },
                                testTag = "scope_all"
                            )
                            ClayFilterChip(
                                label = "My Direct",
                                selected = uiState.scopeFilter == "DIRECT",
                                onClick = { onSelectScope("DIRECT") },
                                testTag = "scope_direct"
                            )
                            uiState.dealers.forEach { dealer ->
                                ClayFilterChip(
                                    label = dealer.fullName.substringBefore(" "),
                                    selected = uiState.scopeFilter == dealer.id.toString(),
                                    onClick = { onSelectScope(dealer.id.toString()) },
                                    testTag = "scope_dealer_${dealer.id}"
                                )
                            }
                        }
                    }
                }
            }

            // KPI 2x2 Grid: Orders, Punched Value (Sales), Top Product, Pending Payments
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        KpiClayTile(
                            label = "Orders",
                            value = orders.size.toString(),
                            subtext = "${orders.count { it.insuranceType.equals("Renewed", true) }} renewed policies",
                            subtextColor = SuccessGreen,
                            icon = Icons.Rounded.ReceiptLong,
                            badgeBg = DeepTeal,
                            badgeTint = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        KpiClayTile(
                            label = "Total Sales",
                            value = PlatformUtils.formatInr(totalSales),
                            subtext = "${orders.map { it.customerPhone }.distinct().size} active customers",
                            subtextColor = InkSecondary,
                            icon = Icons.Rounded.AccountBalanceWallet,
                            badgeBg = WarmBrass,
                            badgeTint = RoyalNavy,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        KpiClayTile(
                            label = "Top Product",
                            value = topProduct?.first?.split(" ")?.take(2)?.joinToString(" ") ?: "—",
                            subtext = if (topProduct != null) "${topProduct.second} orders" else "Awaiting live orders",
                            subtextColor = RoyalNavy,
                            icon = Icons.Rounded.Inventory2,
                            badgeBg = RoyalNavy,
                            badgeTint = Color.White,
                            compactValue = true,
                            modifier = Modifier.weight(1f)
                        )
                        KpiClayTile(
                            label = "Pending Payments",
                            value = PlatformUtils.formatInr(pendingAmount),
                            subtext = "${pendingOrders.size} unpaid orders",
                            subtextColor = if (pendingOrders.isNotEmpty()) WarmBrassDark else SuccessGreen,
                            icon = Icons.Rounded.TrendingUp,
                            badgeBg = if (pendingOrders.isNotEmpty()) ErrorCrimson else SuccessGreen,
                            badgeTint = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Sales Trend Graph Card (drawn cleanly with Canvas from live API order totals)
            item {
                SalesTrendClayCard(
                    monthlySales = uiState.liveMonthlySales,
                    totalSales = totalSales,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                )
            }

            // Recent Customer Orders Header
            item {
                ClaySectionHeader(
                    title = "Recent Customer Orders",
                    actionLabel = "Refresh",
                    onActionClick = onRefresh,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            // Expandable Order History List
            if (orders.isEmpty()) {
                item {
                    ClayEmptyStateCard(
                        icon = Icons.Rounded.ReceiptLong,
                        title = "No orders recorded yet",
                        subtitle = "Live orders from /orders.php will appear here once synced or punched.",
                        actionText = "Punch New Order",
                        onAction = onPunchOrderClick,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            } else {
                items(orders, key = { it.id }) { order ->
                    ExpandableOrderClayCard(
                        order = order,
                        baseUrl = uiState.session.baseUrl,
                        onDownloadPdf = { url ->
                            if (url.isNotBlank()) {
                                PlatformUtils.openUrl(context, url)
                            } else {
                                onToast("Insurance PDF link is not yet generated for this order.")
                            }
                        },
                        onShareWhatsApp = { url ->
                            val msg = buildString {
                                append("Magic Lock Order Confirmation\n")
                                append("Order: ${order.orderNumber}\n")
                                append("Product: ${order.productName}\n")
                                append("Customer: ${order.customerName}\n")
                                append("Amount: ${PlatformUtils.formatInr(order.amountCharged)} (${order.paymentMode})\n")
                                if (order.policyNumber.isNotBlank()) {
                                    append("Insurance Policy: ${order.policyNumber}\n")
                                }
                                if (url.isNotBlank()) {
                                    append("Policy PDF: $url")
                                }
                            }
                            PlatformUtils.openWhatsApp(
                                context = context,
                                phone = order.customerPhone.ifBlank { ApiConfig.COMPANY_WHATSAPP },
                                message = msg
                            )
                        },
                        onRenew = { onRenewOrder(order) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun KpiClayTile(
    label: String,
    value: String,
    subtext: String,
    subtextColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    badgeBg: Color,
    badgeTint: Color,
    compactValue: Boolean = false,
    modifier: Modifier = Modifier
) {
    ClayCard(
        elevation = 12.dp,
        contentPadding = PaddingValues(16.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = InkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            ClayIconBadge(
                icon = icon,
                backgroundColor = badgeBg,
                iconTint = badgeTint,
                size = 38.dp
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = value,
            style = if (compactValue) MaterialTheme.typography.titleLarge else KpiNumberStyle,
            color = RoyalNavy,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = subtext,
            style = MaterialTheme.typography.bodySmall,
            color = subtextColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SalesTrendClayCard(
    monthlySales: List<Pair<String, Float>>,
    totalSales: Double,
    modifier: Modifier = Modifier
) {
    ClayCard(
        elevation = 12.dp,
        contentPadding = PaddingValues(18.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Sales Velocity",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Live revenue curve from synced orders",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            }
            Text(
                text = PlatformUtils.formatInr(totalSales),
                style = MaterialTheme.typography.titleLarge,
                color = DeepTeal,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(16.dp))

        if (monthlySales.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ClayInputSurface),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Sales graph populates automatically from live /orders.php entries",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
        } else {
            val maxVal = (monthlySales.maxOfOrNull { it.second } ?: 1f).coerceAtLeast(1f)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
            ) {
                val count = monthlySales.size
                val slotW = size.width / count.coerceAtLeast(1)
                val barW = (slotW * 0.44f).coerceIn(18f, 44f)
                val chartH = size.height - 16f

                val points = mutableListOf<Offset>()
                monthlySales.forEachIndexed { idx, (_, amount) ->
                    val ratio = (amount / maxVal).coerceIn(0.08f, 1f)
                    val barH = chartH * ratio
                    val xCenter = slotW * idx + slotW / 2f
                    val topY = chartH - barH + 8f

                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(BrandNavy.copy(alpha = 0.25f), SoftBlueTint.copy(alpha = 0.55f))),
                        topLeft = Offset(xCenter - barW / 2f, topY),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    points.add(Offset(xCenter, topY))
                }

                if (points.size >= 2) {
                    val path = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            val prev = points[i - 1]
                            val curr = points[i]
                            val midX = (prev.x + curr.x) / 2f
                            cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = RoyalNavy,
                        style = Stroke(width = 5f, cap = StrokeCap.Round)
                    )
                }

                points.forEach { pt ->
                    drawCircle(color = Color.White, radius = 8f, center = pt)
                    drawCircle(color = WarmBrass, radius = 5f, center = pt)
                }
            }

            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                monthlySales.forEach { (month, _) ->
                    Text(
                        text = month,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpandableOrderClayCard(
    order: OrderItem,
    baseUrl: String,
    onDownloadPdf: (String) -> Unit,
    onShareWhatsApp: (String) -> Unit,
    onRenew: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val (pillBg, pillFg) = statusPillColors(order.paymentStatus)
    val resolvedPdfUrl = remember(order.pdfUrl, order.pdfToken, baseUrl) {
        ApiConfig.insurancePdfUrl(order.pdfUrl, order.pdfToken, baseUrl)
    }

    ClayCard(
        elevation = 12.dp,
        contentPadding = PaddingValues(18.dp),
        onClick = { expanded = !expanded },
        testTag = "order_card_${order.id}",
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = order.customerName.ifBlank { "Customer" },
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "${order.orderNumber}  ·  ${order.sku.ifBlank { "QTY ${order.quantity}" }}",
                    style = MonoCodeStyle,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            ClayStatusPill(
                text = order.paymentStatus,
                backgroundColor = pillBg,
                contentColor = pillFg
            )
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = order.productName,
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = PlatformUtils.formatInr(order.amountCharged),
                    style = MaterialTheme.typography.titleLarge,
                    color = RoyalNavy,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${order.paymentMode} · ${order.orderDate.take(10)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (expanded) "Hide details" else "View details",
                    style = MaterialTheme.typography.labelMedium,
                    color = RoyalNavy,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse order" else "Expand order",
                    tint = RoyalNavy,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HorizontalDivider(color = ClayInputSurface, thickness = 1.5.dp)

                OrderDetailRow("Phone", order.customerPhone.ifBlank { "—" })
                OrderDetailRow("Location", listOf(order.customerCity, order.customerState, order.customerPin).filter { it.isNotBlank() }.joinToString(", ").ifBlank { "—" })
                if (order.customerAadhaarMasked.isNotBlank()) {
                    OrderDetailRow("Aadhaar", order.customerAadhaarMasked)
                }
                if (order.policyNumber.isNotBlank()) {
                    OrderDetailRow("Insurance Policy", "${order.policyNumber} (${order.insuranceType})")
                }
                if (order.endDate.isNotBlank()) {
                    OrderDetailRow("Policy Valid Until", order.endDate)
                }
                if (order.createdByName.isNotBlank()) {
                    OrderDetailRow("Punched By", "${order.createdByName} (${order.createdByRole})")
                }

                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ClayPrimaryButton(
                        text = "PDF Policy",
                        icon = Icons.Rounded.PictureAsPdf,
                        onClick = { onDownloadPdf(resolvedPdfUrl) },
                        modifier = Modifier.weight(1f),
                        testTag = "order_pdf_${order.id}"
                    )
                    ClaySecondaryButton(
                        text = "WhatsApp",
                        icon = Icons.Rounded.Share,
                        contentColor = WhatsAppGreen,
                        onClick = { onShareWhatsApp(resolvedPdfUrl) },
                        modifier = Modifier.weight(1f),
                        testTag = "order_whatsapp_${order.id}"
                    )
                }

                ClaySecondaryButton(
                    text = "Renew Insurance Policy",
                    icon = Icons.Rounded.Shield,
                    contentColor = DeepTeal,
                    onClick = onRenew,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "order_renew_${order.id}"
                )
            }
        }
    }
}

@Composable
private fun OrderDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = InkMuted
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = InkPrimary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
