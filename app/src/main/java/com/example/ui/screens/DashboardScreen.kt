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
import androidx.compose.foundation.lazy.itemsIndexed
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
import com.example.ui.components.PaperReceiptOrderCard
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
    onOpenB2bLeads: () -> Unit = {},
    onRenewOrder: (OrderItem) -> Unit,
    onSendEmailPdf: (OrderItem, String) -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"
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
            label = s.kpiTotalSales,
            value = PlatformUtils.formatInr(totalSales),
            subtext = if (isHi) "${orders.map { it.customerPhone }.distinct().size} सक्रिय ग्राहक" else "${orders.map { it.customerPhone }.distinct().size} active customers",
            subtextColor = palette.inkSecondary,
            icon = Icons.Rounded.AccountBalanceWallet,
            badgeBg = palette.accentSoftBg,
            badgeTint = palette.accentPrimary,
            onClick = { onNavigateToReports("All") }
        ),
        DashboardWidgetIds.TOTAL_ORDERS to DealerKpiSpec(
            id = DashboardWidgetIds.TOTAL_ORDERS,
            label = s.kpiTotalOrders,
            value = orders.size.toString(),
            subtext = if (isHi) "$renewedCount नवीनीकृत पॉलिसी" else "$renewedCount renewed policies",
            subtextColor = palette.accentPrimary,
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
            label = s.kpiTopProduct,
            value = topProduct?.first?.split(" ")?.take(2)?.joinToString(" ") ?: "—",
            subtext = if (topProduct != null) {
                if (isHi) "${topProduct.second} ऑर्डर" else "${topProduct.second} orders"
            } else {
                if (isHi) "लाइव ऑर्डर की प्रतीक्षा" else "Awaiting live orders"
            },
            subtextColor = palette.accentPrimary,
            icon = Icons.Rounded.Inventory2,
            badgeBg = palette.accentSoftBg,
            badgeTint = palette.accentPrimary,
            compactValue = true,
            onClick = { onNavigateToReports("All") }
        ),
        DashboardWidgetIds.PENDING_PAYMENTS to DealerKpiSpec(
            id = DashboardWidgetIds.PENDING_PAYMENTS,
            label = s.kpiPendingPayments,
            value = PlatformUtils.formatInr(pendingAmount),
            subtext = if (isHi) "${pendingOrders.size} बकाया ऑर्डर" else "${pendingOrders.size} unpaid orders",
            subtextColor = if (pendingOrders.isNotEmpty()) palette.accentPrimary else palette.inkSecondary,
            icon = Icons.Rounded.TrendingUp,
            badgeBg = if (pendingOrders.isNotEmpty()) ErrorCrimson else FieryCrimson,
            badgeTint = Color.White,
            onClick = { onNavigateToReports("Pending") }
        ),
        DashboardWidgetIds.INSURANCE_RENEWED to DealerKpiSpec(
            id = DashboardWidgetIds.INSURANCE_RENEWED,
            label = s.kpiInsuranceRenewed,
            value = renewedCount.toString(),
            subtext = if (isHi) "${orders.count { it.policyNumber.isNotBlank() }} कुल पॉलिसी" else "${orders.count { it.policyNumber.isNotBlank() }} total policies",
            subtextColor = palette.inkSecondary,
            icon = Icons.Rounded.Shield,
            badgeBg = palette.accentSoftBg,
            badgeTint = palette.accentPrimary,
            onClick = { onNavigateToReports("Renewed") }
        ),
        DashboardWidgetIds.MONTHLY_TARGET to DealerKpiSpec(
            id = DashboardWidgetIds.MONTHLY_TARGET,
            label = s.kpiMonthlyTarget,
            value = "$targetPct%",
            subtext = if (isHi) "लक्ष्य ${PlatformUtils.formatInr(monthlyTargetGoal)}" else "Goal ${PlatformUtils.formatInr(monthlyTargetGoal)}",
            subtextColor = palette.accentPrimary,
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
                title = s.appName,
                subtitle = listOfNotNull(
                    user?.fullName?.takeIf { it.isNotBlank() },
                    user?.role?.takeIf { it.isNotBlank() }
                ).joinToString(" · ").ifBlank { s.partnerDesk },
                unreadCount = uiState.unreadBroadcastCount,
                avatarModel = ApiConfig.resolveMediaUrl(user?.effectivePhotoUrl, uiState.session.baseUrl)
                    ?: uiState.session.avatarUri,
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
                    onToast(if (isHi) "वॉइस खोज भाषा: ${voiceLocale.label}" else "Voice search language: ${voiceLocale.label}")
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
                                text = s.retry,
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

            // Show quick Assigned B2B Leads entry banner whenever backend returns leads for this user
            if (uiState.b2bLeads.isNotEmpty()) {
                item {
                    ClayCard(
                        elevation = 10.dp,
                        highlighted = true,
                        contentPadding = PaddingValues(14.dp),
                        onClick = onOpenB2bLeads,
                        testTag = "dashboard_b2b_leads_banner",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.openAssignedLeadsBanner,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.inkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${uiState.b2bLeads.size} ${s.assignedLeadsKpi}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.accentPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            ClayStatusPill(
                                text = s.continueLabel,
                                backgroundColor = palette.accentSoftBg,
                                contentColor = palette.accentPrimary
                            )
                        }
                    }
                }
            }

            // Distributor Network Filter: strictly hide distributor's own name — show My Direct first, followed by sub-dealers
            if (uiState.isDistributorOrAdmin) {
                val subDealers = uiState.subDealers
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
                                text = s.dealerNetworkFilter,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.inkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${subDealers.size} ${s.navDealers}",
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
                                label = s.myDirect,
                                selected = uiState.scopeFilter == "DIRECT",
                                onClick = {
                                    onSelectScope(if (uiState.scopeFilter == "DIRECT") "ALL" else "DIRECT")
                                },
                                testTag = "scope_direct"
                            )
                            subDealers.forEach { dealer ->
                                val key = dealer.id.toString()
                                ClayFilterChip(
                                    label = dealer.fullName.substringBefore(" "),
                                    selected = uiState.scopeFilter == key,
                                    onClick = {
                                        onSelectScope(if (uiState.scopeFilter == key) "ALL" else key)
                                    },
                                    testTag = "scope_dealer_${dealer.id}"
                                )
                            }
                            if (subDealers.isNotEmpty()) {
                                ClayFilterChip(
                                    label = s.allNetwork,
                                    selected = uiState.scopeFilter == "ALL",
                                    onClick = { onSelectScope("ALL") },
                                    testTag = "scope_all"
                                )
                            }
                        }
                    }
                }
            }

            // High-Contrast Glossy Rainbow Sales Bar Graph (Weekly / Monthly toggle)
            item {
                RainbowSalesChartCard(
                    title = if (uiState.isDistributorOrAdmin) s.networkSalesPulse else s.salesOverview,
                    weeklySeries = uiState.liveWeeklySales,
                    monthlySeries = uiState.liveMonthlySales,
                    weeklyUnits = uiState.liveWeeklyUnits,
                    monthlyUnits = uiState.liveMonthlyUnits,
                    valueFormatter = { PlatformUtils.formatInr(it.toDouble()) },
                    emptyMessage = s.noOrdersSubtitle,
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
                        title = s.noOrdersTitle,
                        subtitle = s.noOrdersSubtitle,
                        actionText = s.refreshOrders,
                        onAction = onRefresh,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            } else {
                itemsIndexed(
                    items = orders,
                    key = { idx, order -> "dash_ord_${idx}_${order.id}_${order.orderNumber}" }
                ) { _, order ->
                    val shortOrdId = PlatformUtils.shortNumericOrderId(order.orderNumber, order.id)
                    PaperReceiptOrderCard(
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
                                onToast(
                                    if (ok) {
                                        if (isHi) "PDF Downloads फ़ोल्डर में डाउनलोड हो रहा है..." else "Downloading PDF to Downloads..."
                                    } else {
                                        if (isHi) "PDF खुल रहा है..." else "Opening PDF..."
                                    }
                                )
                            } else {
                                onToast(
                                    if (isHi) "इस ऑर्डर का बीमा PDF लिंक अभी उपलब्ध नहीं है।" else "Insurance PDF link is not yet generated for this order."
                                )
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

