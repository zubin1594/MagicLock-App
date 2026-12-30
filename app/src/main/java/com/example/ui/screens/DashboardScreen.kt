package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TrackChanges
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.api.ApiConfig
import com.example.data.api.OrderItem
import com.example.data.local.DashboardWidgetIds
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayEmptyStateCard
import com.example.ui.components.ClayFilterChip
import com.example.ui.components.ClayIconBadge
import com.example.ui.components.ClayInputShape
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.ClaySecondaryButton
import com.example.ui.components.ClaySectionHeader
import com.example.ui.components.ClayStatusPill
import com.example.ui.components.ClayTopHeader
import com.example.ui.components.Techy3DBarChartCard
import com.example.ui.components.statusPillColors
import com.example.ui.state.MainUiState
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.KpiNumberStyle
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarmBrass
import com.example.ui.theme.WarmBrassDark
import com.example.util.PlatformUtils
import kotlinx.coroutines.launch

private data class DealerKpiSpec(
    val id: String,
    val label: String,
    val value: String,
    val subtext: String,
    val subtextColor: Color,
    val icon: ImageVector,
    val badgeBg: Color,
    val badgeTint: Color,
    val compactValue: Boolean = false
)

/**
 * Clean Dealer / Distributor Dashboard (Tactile Clay Dark/Light + 3D Analytics):
 * - Standalone "Punch Order" & "Catalogue" hero cards removed (accessed via right floating + button).
 * - Distributor Read-Only Network filter (GET /users.php, NO Add Dealer button).
 * - Customizable 4–6 KPI Widgets configured from Profile.
 * - Techy 3D-Style Isometric Sales Velocity Graph with interactive tap tooltips.
 * - Expandable Order History with Download PDF (DownloadManager) & Share PDF (FileProvider).
 */
@Composable
fun DashboardScreen(
    uiState: MainUiState,
    onOpenAlerts: () -> Unit,
    onSelectScope: (String) -> Unit,
    onRefresh: () -> Unit,
    onRenewOrder: (OrderItem) -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = ClayTheme.colors
    val user = uiState.user
    val orders = uiState.scopedOrders

    val totalSales = remember(orders) { orders.sumOf { it.amountCharged } }
    val pendingOrders = remember(orders) { orders.filter { !it.paymentStatus.equals("Paid", true) } }
    val pendingAmount = remember(pendingOrders) { pendingOrders.sumOf { it.amountCharged } }
    val renewedCount = remember(orders) { orders.count { it.insuranceType.equals("Renewed", true) } }
    val topProduct = remember(orders) {
        orders.groupBy { it.productName }
            .maxByOrNull { it.value.size }
            ?.let { it.key to it.value.size }
    }
    val monthlyTargetGoal = if (uiState.isDistributorOrAdmin) 500_000.0 else 150_000.0
    val targetPct = ((totalSales / monthlyTargetGoal) * 100.0).toInt().coerceIn(0, 999)

    val allKpis = mapOf(
        DashboardWidgetIds.TOTAL_SALES to DealerKpiSpec(
            id = DashboardWidgetIds.TOTAL_SALES,
            label = "Total Sales",
            value = PlatformUtils.formatInr(totalSales),
            subtext = "${orders.map { it.customerPhone }.distinct().size} active customers",
            subtextColor = palette.inkSecondary,
            icon = Icons.Rounded.AccountBalanceWallet,
            badgeBg = WarmBrass,
            badgeTint = RoyalNavy
        ),
        DashboardWidgetIds.TOTAL_ORDERS to DealerKpiSpec(
            id = DashboardWidgetIds.TOTAL_ORDERS,
            label = "Total Orders",
            value = orders.size.toString(),
            subtext = "$renewedCount renewed policies",
            subtextColor = palette.successText,
            icon = Icons.Rounded.ReceiptLong,
            badgeBg = DeepTeal,
            badgeTint = Color.White
        ),
        DashboardWidgetIds.TOP_PRODUCT to DealerKpiSpec(
            id = DashboardWidgetIds.TOP_PRODUCT,
            label = "Top Product",
            value = topProduct?.first?.split(" ")?.take(2)?.joinToString(" ") ?: "—",
            subtext = if (topProduct != null) "${topProduct.second} orders" else "Awaiting live orders",
            subtextColor = palette.accentPrimary,
            icon = Icons.Rounded.Inventory2,
            badgeBg = BrandNavy,
            badgeTint = Color.White,
            compactValue = true
        ),
        DashboardWidgetIds.PENDING_PAYMENTS to DealerKpiSpec(
            id = DashboardWidgetIds.PENDING_PAYMENTS,
            label = "Pending Payments",
            value = PlatformUtils.formatInr(pendingAmount),
            subtext = "${pendingOrders.size} unpaid orders",
            subtextColor = if (pendingOrders.isNotEmpty()) palette.accentBrass else palette.successText,
            icon = Icons.Rounded.TrendingUp,
            badgeBg = if (pendingOrders.isNotEmpty()) ErrorCrimson else SuccessGreen,
            badgeTint = Color.White
        ),
        DashboardWidgetIds.INSURANCE_RENEWED to DealerKpiSpec(
            id = DashboardWidgetIds.INSURANCE_RENEWED,
            label = "Insurance Renewed",
            value = renewedCount.toString(),
            subtext = "${orders.count { it.policyNumber.isNotBlank() }} total policies",
            subtextColor = palette.accentTeal,
            icon = Icons.Rounded.Shield,
            badgeBg = DeepTeal,
            badgeTint = Color.White
        ),
        DashboardWidgetIds.MONTHLY_TARGET to DealerKpiSpec(
            id = DashboardWidgetIds.MONTHLY_TARGET,
            label = "Monthly Target",
            value = "$targetPct%",
            subtext = "Goal ${PlatformUtils.formatInr(monthlyTargetGoal)}",
            subtextColor = if (targetPct >= 75) palette.successText else palette.accentBrass,
            icon = Icons.Rounded.TrackChanges,
            badgeBg = WarmBrassDark,
            badgeTint = Color.White
        )
    )

    val visibleWidgets = uiState.session.dealerWidgets.mapNotNull { allKpis[it] }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top Brand Header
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

            // Live API Error Banner
            if (!uiState.dataError.isNullOrBlank()) {
                item {
                    Surface(
                        shape = ClayInputShape,
                        color = palette.errorPillBg,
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
                                color = palette.errorPillFg,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Retry",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.accentPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable(onClick = onRefresh)
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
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
                                color = palette.inkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${uiState.dealers.size} Dealers",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.inkSecondary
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

            // Techy 3D Isometric Sales Velocity Chart
            item {
                Techy3DBarChartCard(
                    title = if (uiState.isDistributorOrAdmin) "Network 3D Sales Pulse" else "3D Sales Velocity",
                    subtitle = "Live monthly revenue · interactive 3D breakdown",
                    headlineMetric = PlatformUtils.formatInr(totalSales),
                    series = uiState.liveMonthlySales,
                    valueFormatter = { PlatformUtils.formatInr(it.toDouble()) },
                    emptyMessage = "3D sales graph populates automatically from live /orders.php entries",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                )
            }

            // Customizable 4–6 KPI Widget Grid
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    visibleWidgets.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            pair.forEach { spec ->
                                KpiClayTile(
                                    label = spec.label,
                                    value = spec.value,
                                    subtext = spec.subtext,
                                    subtextColor = spec.subtextColor,
                                    icon = spec.icon,
                                    badgeBg = spec.badgeBg,
                                    badgeTint = spec.badgeTint,
                                    compactValue = spec.compactValue,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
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
                        subtitle = "Live orders from /orders.php will appear here. Tap the floating + button to punch a new order.",
                        actionText = "Refresh Orders",
                        onAction = onRefresh,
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
                                val ok = PlatformUtils.downloadFileToStorage(
                                    context = context,
                                    url = url,
                                    fileName = "MagicLock_Order_${order.orderNumber}.pdf",
                                    title = "Magic Lock Invoice ${order.orderNumber}",
                                    authToken = uiState.session.token
                                )
                                onToast(if (ok) "Downloading PDF to Downloads..." else "Opening PDF...")
                            } else {
                                onToast("Insurance PDF link is not yet generated for this order.")
                            }
                        },
                        onSharePdf = { url ->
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
                            scope.launch {
                                if (url.isNotBlank()) {
                                    PlatformUtils.downloadAndSharePdf(
                                        context = context,
                                        pdfUrl = url,
                                        fileName = "MagicLock_Order_${order.orderNumber}.pdf",
                                        subject = "Magic Lock Invoice ${order.orderNumber}",
                                        authToken = uiState.session.token,
                                        fallbackPhone = order.customerPhone.ifBlank { ApiConfig.COMPANY_WHATSAPP },
                                        fallbackMessage = msg
                                    )
                                } else {
                                    PlatformUtils.openWhatsApp(
                                        context = context,
                                        phone = order.customerPhone.ifBlank { ApiConfig.COMPANY_WHATSAPP },
                                        message = msg
                                    )
                                }
                            }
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
    icon: ImageVector,
    badgeBg: Color,
    badgeTint: Color,
    compactValue: Boolean = false,
    modifier: Modifier = Modifier
) {
    val palette = ClayTheme.colors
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
                color = palette.inkSecondary,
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
            color = palette.accentPrimary,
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
private fun ExpandableOrderClayCard(
    order: OrderItem,
    baseUrl: String,
    onDownloadPdf: (String) -> Unit,
    onSharePdf: (String) -> Unit,
    onRenew: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = ClayTheme.colors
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
                    color = palette.inkPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "${order.orderNumber}  ·  ${order.sku.ifBlank { "QTY ${order.quantity}" }}",
                    style = MonoCodeStyle,
                    color = palette.inkSecondary,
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
            color = palette.inkSecondary,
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
                    color = palette.accentPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${order.paymentMode} · ${order.orderDate.take(10)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.inkMuted
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (expanded) "Hide details" else "View details",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.accentPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse order" else "Expand order",
                    tint = palette.accentPrimary,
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
                HorizontalDivider(color = palette.divider, thickness = 1.5.dp)

                OrderDetailRow("Phone", order.customerPhone.ifBlank { "—" })
                OrderDetailRow(
                    "Location",
                    listOf(order.customerCity, order.customerState, order.customerPin)
                        .filter { it.isNotBlank() }
                        .joinToString(", ")
                        .ifBlank { "—" }
                )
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
                        text = "Download PDF",
                        icon = Icons.Rounded.Download,
                        onClick = { onDownloadPdf(resolvedPdfUrl) },
                        modifier = Modifier.weight(1f),
                        testTag = "order_pdf_${order.id}"
                    )
                    ClaySecondaryButton(
                        text = "Share PDF",
                        icon = Icons.Rounded.Share,
                        contentColor = palette.whatsAppText,
                        onClick = { onSharePdf(resolvedPdfUrl) },
                        modifier = Modifier.weight(1f),
                        testTag = "order_whatsapp_${order.id}"
                    )
                }

                ClaySecondaryButton(
                    text = "Renew Insurance Policy",
                    icon = Icons.Rounded.Shield,
                    contentColor = palette.accentTeal,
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
    val palette = ClayTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = palette.inkMuted
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = palette.inkPrimary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
