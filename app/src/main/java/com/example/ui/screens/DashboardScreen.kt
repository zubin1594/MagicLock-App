package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.api.OrderItem
import com.example.data.api.UserProfile
import com.example.ui.components.BentoCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InrText
import com.example.ui.components.MiniMapDealerHeader
import com.example.ui.components.MonthlySalesChart
import com.example.ui.components.ProductThumb
import com.example.ui.components.SectionHeader
import com.example.ui.components.SkeletonBentoCard
import com.example.ui.components.SquareShape2
import com.example.ui.components.StatusPill
import com.example.ui.components.neoBrutalShadow
import com.example.ui.state.MainUiState
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrutalBorder
import com.example.ui.theme.BrutalBorderStrong
import com.example.ui.theme.CharcoalHigh
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CoolGrey
import com.example.ui.theme.GlossyRed
import com.example.ui.theme.GlossyRedSoft
import com.example.ui.theme.MultiAccentPalette
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.NeonAquaSoft
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WhatsAppGreen
import com.example.util.PlatformUtils

/**
 * Dark Mode Neo-Brutalist Home Dashboard with Edge-to-Edge Mini-Map Hero Header.
 * 100% Live API data only — zero demo fallbacks.
 */
@Composable
fun DashboardScreen(
    uiState: MainUiState,
    onOpenAlerts: () -> Unit,
    onOpenCatalog: () -> Unit = {},
    onSelectScope: (String) -> Unit,
    onRenewOrder: (OrderItem) -> Unit
) {
    val context = LocalContext.current
    val orders = uiState.scopedOrders
    val totalSales = remember(orders) { orders.sumOf { it.amountCharged } }
    val pendingCount = remember(orders) { orders.count { !it.paymentStatus.equals("Paid", true) } }
    val renewedCount = remember(orders) { orders.count { it.insuranceType.equals("Renewed", true) } }
    val topProductName = remember(orders) {
        orders.groupingBy { it.productName }.eachCount().maxByOrNull { it.value }?.key
    }
    var expandedOrderId by remember { mutableStateOf<Int?>(null) }

    val displayCity = uiState.session.lastGpsCity?.takeIf { it.isNotBlank() } ?: uiState.user?.city.orEmpty()
    val displayState = uiState.session.lastGpsState?.takeIf { it.isNotBlank() } ?: uiState.user?.state.orEmpty()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Edge-to-Edge Dark Mini-Map Hero Header
        item {
            MiniMapDealerHeader(
                userName = uiState.user?.fullName ?: "Partner",
                role = uiState.user?.role ?: "DEALER",
                city = displayCity,
                state = displayState,
                latitude = uiState.session.lastGpsLat,
                longitude = uiState.session.lastGpsLng,
                avatarUri = uiState.session.avatarUri,
                unreadCount = uiState.unreadBroadcastCount,
                onBellClick = onOpenAlerts
            )
        }

        // Core Hero Revenue Card
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                if (uiState.isTempPreview) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .background(com.example.ui.theme.StatusWarnBg, SquareShape2)
                            .border(2.dp, com.example.ui.theme.StatusWarnFg, SquareShape2)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            "TEMP LOGIN ACTIVE • LOCAL TEST SESSION (SIGN OUT FOR LIVE API)",
                            style = MaterialTheme.typography.labelSmall,
                            color = com.example.ui.theme.StatusWarnFg,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                if (!uiState.dataError.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .background(GlossyRedSoft, SquareShape2)
                            .border(2.dp, GlossyRed, SquareShape2)
                            .padding(10.dp)
                    ) {
                        Text(
                            "API NOTICE: ${uiState.dataError.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GlossyRed,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                BentoCard(
                    containerColor = BrandTeal,
                    borderColor = NeonAqua,
                    shadowColor = Color.Black,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = if (uiState.isDistributorOrAdmin) "TOTAL NETWORK SALES" else "MY TOTAL SALES",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonAqua,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.height(6.dp))
                        InrText(amount = totalSales, color = PureWhite, fontSize = 32)
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HeroMiniStat("POLICIES", "${orders.size}", ObsidianBg.copy(alpha = 0.45f), NeonAqua, Modifier.weight(1f))
                            HeroMiniStat("RENEWED", "$renewedCount", ObsidianBg.copy(alpha = 0.45f), Color(0xFF38BDF8), Modifier.weight(1f))
                            HeroMiniStat("PENDING", "$pendingCount", GlossyRedSoft, GlossyRed, Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 2-Column Brutalist KPI Tiles
        if (uiState.session.showOrdersTile || uiState.session.showPendingTile) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (uiState.session.showOrdersTile) {
                        BrutalKpiTile(
                            title = "TOTAL ORDERS",
                            value = "${orders.size}",
                            subtitle = "Scoped records",
                            icon = Icons.Rounded.ShoppingBag,
                            accent = NeonAqua,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (uiState.session.showPendingTile) {
                        BrutalKpiTile(
                            title = "PENDING DUES",
                            value = "$pendingCount",
                            subtitle = "Action required",
                            icon = Icons.Rounded.PendingActions,
                            accent = GlossyRed,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Most Selling Product Block
        if (uiState.session.showTopProductTile) {
            item {
                BentoCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    borderColor = BrutalBorderStrong,
                    onClick = onOpenCatalog
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProductThumb(imageUrl = null, productName = topProductName ?: "Magic Lock", size = 54.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("MOST SELLING PRODUCT", style = MaterialTheme.typography.labelSmall, color = GlossyRed, fontWeight = FontWeight.ExtraBold)
                            Text(
                                topProductName ?: "NO SALES YET",
                                style = MaterialTheme.typography.titleSmall,
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text("Tap to browse live catalog", style = MaterialTheme.typography.bodySmall, color = CoolGrey)
                        }
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = NeonAqua)
                    }
                }
            }
        }

        // Live Monthly Sales Chart
        if (uiState.session.showSalesGraphTile) {
            item {
                BentoCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SectionHeader(title = "Monthly Sales Trend", accentColor = NeonAqua)
                        Spacer(Modifier.height(10.dp))
                        MonthlySalesChart(data = uiState.liveMonthlySales)
                    }
                }
            }
        }

        // Distributor Read-Only Network Filter
        if (uiState.isDistributorOrAdmin) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(
                        title = "Assigned Sub-Dealers (${uiState.dealers.size})",
                        accentColor = NeonAqua
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ScopeSquareTab("ALL NETWORK", uiState.scopeFilter == "ALL", NeonAqua) { onSelectScope("ALL") }
                        ScopeSquareTab("MY DIRECT", uiState.scopeFilter == "DIRECT", GlossyRed) { onSelectScope("DIRECT") }
                        uiState.dealers.forEachIndexed { idx, d ->
                            val accent = MultiAccentPalette[idx % MultiAccentPalette.size]
                            ScopeSquareTab(d.fullName.substringBefore(" ").uppercase(), uiState.scopeFilter == d.id.toString(), accent) {
                                onSelectScope(d.id.toString())
                            }
                        }
                    }
                }
            }
            if (uiState.dealers.isEmpty()) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        EmptyStateCard(
                            title = "NO SUB-DEALERS ASSIGNED",
                            subtitle = "Assigned dealers appear here automatically from cPanel.",
                            icon = Icons.Rounded.Storefront,
                            accentColor = NeonAqua
                        )
                    }
                }
            } else {
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(uiState.dealers, key = { _, d -> d.id }) { idx, dealer ->
                            DealerSquareCard(
                                dealer = dealer,
                                accent = MultiAccentPalette[idx % MultiAccentPalette.size],
                                selected = uiState.scopeFilter == dealer.id.toString(),
                                onClick = { onSelectScope(dealer.id.toString()) }
                            )
                        }
                    }
                }
            }
        }

        // Order History Header
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                SectionHeader(
                    title = "Order History (${orders.size})",
                    accentColor = GlossyRed,
                    actionLabel = "Catalog",
                    onActionClick = onOpenCatalog
                )
            }
        }

        if (uiState.isRefreshing && orders.isEmpty()) {
            item { Box(Modifier.padding(horizontal = 16.dp)) { SkeletonBentoCard() } }
            item { Box(Modifier.padding(horizontal = 16.dp)) { SkeletonBentoCard() } }
        } else if (orders.isEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    EmptyStateCard(
                        title = "NO ORDERS PUNCHED YET",
                        subtitle = "Tap the + button below to create your first live order.",
                        icon = Icons.Rounded.Storefront,
                        accentColor = GlossyRed
                    )
                }
            }
        } else {
            items(orders, key = { it.id }) { order ->
                val isExpanded = expandedOrderId == order.id
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    OrderBrutalRow(
                        order = order,
                        expanded = isExpanded,
                        onToggle = { expandedOrderId = if (isExpanded) null else order.id },
                        onDownloadPdf = { PlatformUtils.openUrl(context, order.pdfUrl) },
                        onShareWhatsApp = {
                            PlatformUtils.openWhatsApp(
                                context,
                                order.customerPhone,
                                "Magic Lock Order ${order.orderNumber} | Policy: ${order.policyNumber} | Product: ${order.productName} | Cover: ${PlatformUtils.formatInr(order.coverageAmount)} | PDF: ${order.pdfUrl}"
                            )
                        },
                        onRenew = { onRenewOrder(order) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroMiniStat(label: String, value: String, bg: Color, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(bg, SquareShape2)
            .border(1.dp, accent.copy(alpha = 0.7f), SquareShape2)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold)
        Text(value, style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun BrutalKpiTile(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    BentoCard(modifier = modifier, borderColor = accent.copy(alpha = 0.7f)) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(CharcoalHigh, SquareShape2)
                    .border(2.dp, accent, SquareShape2),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, color = PureWhite, fontWeight = FontWeight.ExtraBold)
            Text(title, style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.ExtraBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = CoolGrey, maxLines = 1)
        }
    }
}

@Composable
private fun ScopeSquareTab(label: String, selected: Boolean, accent: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(48.dp)
            .background(if (selected) accent else CharcoalSurface, SquareShape2)
            .border(2.dp, if (selected) PureWhite else BrutalBorderStrong, SquareShape2)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) ObsidianBg else PureWhite,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1
        )
    }
}

@Composable
private fun DealerSquareCard(
    dealer: UserProfile,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(142.dp)
            .height(104.dp)
            .padding(end = 3.dp, bottom = 3.dp)
            .neoBrutalShadow(3.dp, 3.dp, if (selected) accent else Color.Black)
            .background(if (selected) NeonAquaSoft else CharcoalSurface, SquareShape2)
            .border(2.dp, if (selected) accent else BrutalBorderStrong, SquareShape2)
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(accent, SquareShape2),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    dealer.fullName.firstOrNull()?.uppercase() ?: "D",
                    color = ObsidianBg,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Column {
                Text(
                    dealer.fullName,
                    style = MaterialTheme.typography.titleSmall,
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${dealer.city}, ${dealer.state}",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun OrderBrutalRow(
    order: OrderItem,
    expanded: Boolean,
    onToggle: () -> Unit,
    onDownloadPdf: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onRenew: () -> Unit
) {
    BentoCard(
        borderColor = if (expanded) NeonAqua else BrutalBorder,
        onClick = onToggle
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProductThumb(imageUrl = null, productName = order.productName, sku = order.sku, size = 48.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(order.productName, style = MaterialTheme.typography.titleSmall, color = PureWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${order.customerName} • ${order.orderNumber}", style = MaterialTheme.typography.bodySmall, color = CoolGrey, maxLines = 1)
                    Spacer(Modifier.height(5.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusPill(order.paymentStatus)
                        StatusPill(order.insuranceType)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    InrText(amount = order.amountCharged, fontSize = 16, color = NeonAqua)
                    Icon(
                        if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "Collapse order" else "Expand order",
                        tint = CoolGrey
                    )
                }
            }
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CharcoalHigh, SquareShape2)
                            .border(1.dp, BrutalBorderStrong, SquareShape2)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("POLICY: ${order.policyNumber}", style = MaterialTheme.typography.labelMedium, color = NeonAqua)
                        Text("Cover: ${PlatformUtils.formatInr(order.coverageAmount)} • Valid till ${order.endDate}", style = MaterialTheme.typography.bodySmall, color = CoolGrey)
                        Text("Location: ${order.customerCity}, ${order.customerState} • By ${order.createdByName}", style = MaterialTheme.typography.bodySmall, color = CoolGrey)
                        Text("Aadhaar: ${order.customerAadhaarMasked} • Mode: ${order.paymentMode.uppercase()}", style = MaterialTheme.typography.bodySmall, color = CoolGrey)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDownloadPdf,
                            shape = SquareShape2,
                            border = BorderStroke(2.dp, NeonAqua),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = NeonAqua, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("PDF", color = NeonAqua, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        Button(
                            onClick = onShareWhatsApp,
                            shape = SquareShape2,
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = ObsidianBg),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("SHARE", fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        }
                        Button(
                            onClick = onRenew,
                            shape = SquareShape2,
                            colors = ButtonDefaults.buttonColors(containerColor = GlossyRed, contentColor = PureWhite),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Autorenew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("RENEW", fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
