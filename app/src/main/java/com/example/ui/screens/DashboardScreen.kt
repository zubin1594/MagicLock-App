package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.example.ui.components.ClayPillShape
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.ClaySecondaryButton
import com.example.ui.components.ClaySectionHeader
import com.example.ui.components.ClayStatusPill
import com.example.ui.components.ClayTopHeader
import com.example.ui.components.CustomerVoiceSearchBar
import com.example.ui.components.LiveCustomerSearchResultsOverlay
import com.example.ui.components.RainbowSalesChartCard
import com.example.ui.components.VoiceSearchLocale
import com.example.ui.components.filterCustomersByQuery
import com.example.ui.components.statusPillColors
import com.example.ui.i18n.AppLocale
import com.example.ui.state.MainUiState
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.FieryCrimson
import com.example.ui.theme.FieryDarkRed
import com.example.ui.theme.FieryOrange
import com.example.ui.theme.KpiNumberStyle
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.SuccessGreen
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
    val compactValue: Boolean = false,
    val progressFraction: Float? = null,
    val onClick: () -> Unit = {}
)

/**
 * Clean Dealer / Distributor Dashboard (Monochrome Peeled Glassmorphism + Liquid Particle Charts):
 * - High-contrast glossy Sales Bar Graph with Weekly/Monthly toggle & live liquid particles.
 * - Uniform, clickable 4–6 KPI widget cards navigating to filtered Orders/Reports/Payments views.
 * - Expandable Order History with Email PDF, Download PDF & system Share PDF.
 */
@Composable
fun DashboardScreen(
    uiState: MainUiState,
    onOpenAlerts: () -> Unit,
    onSelectScope: (String) -> Unit,
    onRefresh: () -> Unit,
    onNavigateToReports: (filter: String) -> Unit = {},
    onRenewOrder: (OrderItem) -> Unit,
    onSendEmailPdf: (OrderItem, String) -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val user = uiState.user
    val orders = uiState.scopedOrders

    var searchQuery by remember { mutableStateOf("") }
    var isVoiceListening by remember { mutableStateOf(false) }
    var voiceLocale by remember {
        mutableStateOf(
            if (uiState.session.appLanguage.equals("hi", ignoreCase = true)) VoiceSearchLocale.HI_IN
            else VoiceSearchLocale.EN_IN
        )
    }
    val searchMatches = remember(orders, searchQuery) {
        filterCustomersByQuery(orders, searchQuery)
    }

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
    val targetFraction = (totalSales / monthlyTargetGoal).toFloat().coerceIn(0f, 1f)
    val targetPct = ((totalSales / monthlyTargetGoal) * 100.0).toInt().coerceIn(0, 999)

    val allKpis = mapOf(
        DashboardWidgetIds.TOTAL_SALES to DealerKpiSpec(
            id = DashboardWidgetIds.TOTAL_SALES,
            label = "Total Sales",
            value = PlatformUtils.formatInr(totalSales),
            subtext = "${orders.map { it.customerPhone }.distinct().size} active customers",
            subtextColor = palette.inkSecondary,
            icon = Icons.Rounded.AccountBalanceWallet,
            badgeBg = palette.accentSoftBg,
            badgeTint = palette.accentPrimary,
            onClick = { onNavigateToReports("All") }
        ),
        DashboardWidgetIds.TOTAL_ORDERS to DealerKpiSpec(
            id = DashboardWidgetIds.TOTAL_ORDERS,
            label = "Total Orders",
            value = orders.size.toString(),
            subtext = "$renewedCount renewed policies",
            subtextColor = palette.successText,
            icon = Icons.Rounded.ReceiptLong,
            badgeBg = palette.accentSoftBg,
            badgeTint = palette.accentPrimary,
            onClick = {
                scope.launch {
                    val targetIdx = if (uiState.isDistributorOrAdmin) 4 else 3
                    listState.animateScrollToItem(targetIdx)
                }
            }
        ),
        DashboardWidgetIds.TOP_PRODUCT to DealerKpiSpec(
            id = DashboardWidgetIds.TOP_PRODUCT,
            label = "Top Product",
            value = topProduct?.first?.split(" ")?.take(2)?.joinToString(" ") ?: "—",
            subtext = if (topProduct != null) "${topProduct.second} orders" else "Awaiting live orders",
            subtextColor = palette.accentPrimary,
            icon = Icons.Rounded.Inventory2,
            badgeBg = palette.accentSoftBg,
            badgeTint = palette.accentPrimary,
            compactValue = true,
            onClick = { onNavigateToReports("All") }
        ),
        DashboardWidgetIds.PENDING_PAYMENTS to DealerKpiSpec(
            id = DashboardWidgetIds.PENDING_PAYMENTS,
            label = "Pending Payments",
            value = PlatformUtils.formatInr(pendingAmount),
            subtext = "${pendingOrders.size} unpaid orders",
            subtextColor = if (pendingOrders.isNotEmpty()) palette.accentPrimary else palette.successText,
            icon = Icons.Rounded.TrendingUp,
            badgeBg = if (pendingOrders.isNotEmpty()) ErrorCrimson else SuccessGreen,
            badgeTint = Color.White,
            onClick = { onNavigateToReports("Pending") }
        ),
        DashboardWidgetIds.INSURANCE_RENEWED to DealerKpiSpec(
            id = DashboardWidgetIds.INSURANCE_RENEWED,
            label = "Insurance Renewed",
            value = renewedCount.toString(),
            subtext = "${orders.count { it.policyNumber.isNotBlank() }} total policies",
            subtextColor = palette.inkSecondary,
            icon = Icons.Rounded.Shield,
            badgeBg = palette.accentSoftBg,
            badgeTint = palette.accentPrimary,
            onClick = { onNavigateToReports("Renewed") }
        ),
        DashboardWidgetIds.MONTHLY_TARGET to DealerKpiSpec(
            id = DashboardWidgetIds.MONTHLY_TARGET,
            label = "Monthly Target",
            value = "$targetPct%",
            subtext = "Goal ${PlatformUtils.formatInr(monthlyTargetGoal)}",
            subtextColor = if (targetPct >= 75) palette.successText else palette.accentPrimary,
            icon = Icons.Rounded.TrackChanges,
            badgeBg = FieryCrimson,
            badgeTint = Color.White,
            progressFraction = targetFraction,
            onClick = { onNavigateToReports("All") }
        )
    )

    val visibleWidgets = uiState.session.dealerWidgets.mapNotNull { allKpis[it] }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Sticky Top Brand Header + Global Voice Customer Search Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .background(palette.canvas)
                .padding(bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ClayTopHeader(
                title = "Magic Lock",
                subtitle = listOfNotNull(
                    user?.fullName?.takeIf { it.isNotBlank() },
                    user?.role?.takeIf { it.isNotBlank() }
                ).joinToString(" · ").ifBlank { "Partner Desk" },
                unreadCount = uiState.unreadBroadcastCount,
                onBellClick = onOpenAlerts
            )
            CustomerVoiceSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                isListening = isVoiceListening,
                onListeningChange = { isVoiceListening = it },
                voiceLocale = voiceLocale,
                onToggleVoiceLocale = {
                    voiceLocale = if (voiceLocale == VoiceSearchLocale.EN_IN) VoiceSearchLocale.HI_IN else VoiceSearchLocale.EN_IN
                    onToast("Voice search language: ${voiceLocale.label}")
                },
                onToast = onToast,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        if (searchQuery.isNotBlank()) {
            LiveCustomerSearchResultsOverlay(
                query = searchQuery,
                matches = searchMatches,
                baseUrl = uiState.session.baseUrl,
                authToken = uiState.session.token.orEmpty(),
                isSendingEmailPdf = uiState.isSendingEmailPdf,
                onClearSearch = { searchQuery = "" },
                onEmailPdf = onSendEmailPdf,
                onRenewOrder = onRenewOrder,
                onToast = onToast,
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 640.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 128.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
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

            // High-Contrast Glossy Rainbow Sales Bar Graph (Weekly / Monthly toggle)
            item {
                RainbowSalesChartCard(
                    title = if (uiState.isDistributorOrAdmin) "Network Sales Pulse" else s.salesOverview,
                    weeklySeries = uiState.liveWeeklySales,
                    monthlySeries = uiState.liveMonthlySales,
                    weeklyUnits = uiState.liveWeeklyUnits,
                    monthlyUnits = uiState.liveMonthlyUnits,
                    valueFormatter = { PlatformUtils.formatInr(it.toDouble()) },
                    emptyMessage = "Sales graph populates automatically from live /orders.php entries",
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
                                    spec = spec,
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
                    title = s.recentCustomerOrders,
                    actionLabel = s.refresh,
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
                    val shortOrdId = PlatformUtils.shortNumericOrderId(order.orderNumber, order.id)
                    ExpandableOrderClayCard(
                        order = order,
                        baseUrl = uiState.session.baseUrl,
                        isSendingEmailPdf = uiState.isSendingEmailPdf,
                        onEmailPdf = { url -> onSendEmailPdf(order, url) },
                        onDownloadPdf = { url ->
                            if (url.isNotBlank()) {
                                val ok = PlatformUtils.downloadFileToStorage(
                                    context = context,
                                    url = url,
                                    fileName = "MagicLock_Order_$shortOrdId.pdf",
                                    title = "Magic Lock Invoice #$shortOrdId",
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
                                append("Order: #$shortOrdId\n")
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
                                        fileName = "MagicLock_Order_$shortOrdId.pdf",
                                        subject = "Magic Lock Invoice #$shortOrdId",
                                        authToken = uiState.session.token,
                                        fallbackMessage = msg
                                    )
                                } else {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "Magic Lock Invoice #$shortOrdId")
                                        putExtra(Intent.EXTRA_TEXT, msg)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share Order Details"))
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
    }
}

@Composable
private fun KpiClayTile(
    spec: DealerKpiSpec,
    modifier: Modifier = Modifier
) {
    val palette = ClayTheme.colors
    ClayCard(
        elevation = 12.dp,
        contentPadding = PaddingValues(16.dp),
        onClick = spec.onClick,
        testTag = "kpi_tile_${spec.id.lowercase()}",
        modifier = modifier.height(146.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = spec.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(6.dp))
                ClayIconBadge(
                    icon = spec.icon,
                    backgroundColor = spec.badgeBg,
                    iconTint = spec.badgeTint,
                    size = 36.dp
                )
            }

            Text(
                text = spec.value,
                style = if (spec.compactValue) MaterialTheme.typography.titleLarge else KpiNumberStyle,
                color = palette.inkPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (spec.progressFraction != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(ClayPillShape)
                            .background(palette.trackBg)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(spec.progressFraction.coerceIn(0.03f, 1f))
                                .fillMaxHeight()
                                .clip(ClayPillShape)
                                .background(
                                    Brush.linearGradient(
                                        0f to FieryOrange,
                                        0.55f to FieryCrimson,
                                        1f to FieryDarkRed
                                    )
                                )
                        )
                    }
                }
                Text(
                    text = spec.subtext,
                    style = MaterialTheme.typography.bodySmall,
                    color = spec.subtextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ExpandableOrderClayCard(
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
                    text = "#${PlatformUtils.shortNumericOrderId(order.orderNumber, order.id)}  ·  ${order.sku.ifBlank { "QTY ${order.quantity}" }}",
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
                HorizontalDivider(color = palette.divider, thickness = 1.dp)

                OrderDetailRow("Phone", order.customerPhone.ifBlank { "—" })
                if (order.customerEmail.isNotBlank()) {
                    OrderDetailRow("Email", order.customerEmail)
                }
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
                ClayPrimaryButton(
                    text = "Email PDF",
                    icon = Icons.Rounded.Email,
                    enabled = !isSendingEmailPdf,
                    onClick = { onEmailPdf(resolvedPdfUrl) },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "order_email_pdf_${order.id}"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ClaySecondaryButton(
                        text = "Download PDF",
                        icon = Icons.Rounded.Download,
                        onClick = { onDownloadPdf(resolvedPdfUrl) },
                        modifier = Modifier.weight(1f),
                        testTag = "order_pdf_${order.id}"
                    )
                    ClaySecondaryButton(
                        text = "Share PDF",
                        icon = Icons.Rounded.Share,
                        onClick = { onSharePdf(resolvedPdfUrl) },
                        modifier = Modifier.weight(1f),
                        testTag = "order_share_pdf_${order.id}"
                    )
                }

                ClaySecondaryButton(
                    text = "Renew Insurance Policy",
                    icon = Icons.Rounded.Shield,
                    contentColor = palette.accentPrimary,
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
