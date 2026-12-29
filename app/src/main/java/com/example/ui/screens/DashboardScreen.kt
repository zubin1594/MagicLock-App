package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.api.OrderItem
import com.example.data.api.UserProfile
import com.example.data.repo.DemoData
import com.example.ui.components.BentoCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InrText
import com.example.ui.components.MagicLockLogoMark
import com.example.ui.components.MonthlySalesChart
import com.example.ui.components.ProductThumb
import com.example.ui.components.SectionHeader
import com.example.ui.components.SkeletonBentoCard
import com.example.ui.components.StatusPill
import com.example.ui.state.MainUiState
import com.example.ui.theme.AccentAqua
import com.example.ui.theme.BerryRose
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MultiAccentPalette
import com.example.ui.theme.MultiSoftPalette
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.SunsetCoralSoft
import com.example.ui.theme.VibrantIndigo
import com.example.ui.theme.VibrantIndigoSoft
import com.example.ui.theme.WhatsAppGreen
import com.example.util.PlatformUtils

/**
 * Decluttered, frosted-glass Bento Home Dashboard.
 * Shows ONLY: Greeting + Notification Bell, Core Bento KPIs (Total Sales + Graph, Total Orders,
 * Most Selling Product, Pending Payments), Read-Only Distributor Network Filter, and Expandable
 * Order History List. All utility controls live in Profile / Settings.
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
            ?: "Magic Lock Biometric Pro X9"
    }
    var expandedOrderId by remember { mutableStateOf<Int?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 118.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Ultra-Clean Greeting + Notification Bell
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    MagicLockLogoMark(size = 46.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Hi, ${uiState.user?.fullName?.substringBefore(" ") ?: "Partner"}",
                                style = MaterialTheme.typography.titleLarge,
                                color = InkPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                            StatusPill(label = uiState.user?.role ?: "Dealer")
                        }
                        Text(
                            text = uiState.user?.let { "${it.city}, ${it.state}" } ?: "Magic Lock Portal",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, Color.White),
                    shadowElevation = 3.dp
                ) {
                    IconButton(onClick = onOpenAlerts, modifier = Modifier.testTag("alerts_bell_button")) {
                        BadgedBox(
                            badge = {
                                if (uiState.unreadBroadcastCount > 0) {
                                    Badge(containerColor = BerryRose) {
                                        Text("${uiState.unreadBroadcastCount}", color = Color.White)
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Rounded.Notifications, contentDescription = "Broadcast alerts", tint = SunsetCoral)
                        }
                    }
                }
            }
        }

        // Core Bento Hero Revenue Card
        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.Transparent,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(BrandTeal, RoyalBlue, ElectricViolet)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (uiState.isDistributorOrAdmin) "Total Network Sales" else "My Total Sales",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.2f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = AccentAqua, modifier = Modifier.size(13.dp))
                                    Text("+18.4%", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        InrText(amount = totalSales, color = Color.White, fontSize = 32, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HeroMiniStat("Policies", "${orders.size}", Color.White.copy(alpha = 0.16f), Modifier.weight(1f))
                            HeroMiniStat("Renewed", "$renewedCount", AccentAqua.copy(alpha = 0.24f), Modifier.weight(1f))
                            HeroMiniStat("Pending", "$pendingCount", SunsetCoral.copy(alpha = 0.35f), Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Core 2-Column Bento KPIs: Total Orders & Pending Payments
        if (uiState.session.showOrdersTile || uiState.session.showPendingTile) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (uiState.session.showOrdersTile) {
                        ColorfulKpiTile(
                            title = "Total Orders",
                            value = "${orders.size}",
                            subtitle = "All scoped policies",
                            icon = Icons.Rounded.ShoppingBag,
                            accent = VibrantIndigo,
                            softBg = VibrantIndigoSoft,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (uiState.session.showPendingTile) {
                        ColorfulKpiTile(
                            title = "Pending Payments",
                            value = "$pendingCount",
                            subtitle = "Action required",
                            icon = Icons.Rounded.PendingActions,
                            accent = SunsetCoral,
                            softBg = SunsetCoralSoft,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Most Selling Product Glass Card
        if (uiState.session.showTopProductTile) {
            item {
                BentoCard(
                    containerColor = Color.White.copy(alpha = 0.84f),
                    borderColor = Color.White,
                    onClick = onOpenCatalog
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProductThumb(imageUrl = null, productName = topProductName, size = 56.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("MOST SELLING PRODUCT", style = MaterialTheme.typography.labelSmall, color = BerryRose, fontWeight = FontWeight.Bold)
                            Text(topProductName, style = MaterialTheme.typography.titleSmall, color = InkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("Tap to browse Magic Lock catalog", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        }
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = EmeraldMint)
                    }
                }
            }
        }

        // Monthly Sales Trend Graph (Glass Bento)
        if (uiState.session.showSalesGraphTile) {
            item {
                BentoCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SectionHeader(title = "Monthly Sales Trend", accentColor = SkyCyan)
                        Spacer(Modifier.height(10.dp))
                        MonthlySalesChart(data = DemoData.monthlySales)
                    }
                }
            }
        }

        // Distributor Read-Only Network Filter (NO "+ Add Dealer" — managed strictly in cPanel)
        if (uiState.isDistributorOrAdmin) {
            item {
                SectionHeader(
                    title = "Assigned Sub-Dealers (${uiState.dealers.size})",
                    accentColor = ElectricViolet
                )
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ScopeFilterChip("All Network", uiState.scopeFilter == "ALL", BrandTeal) { onSelectScope("ALL") }
                    ScopeFilterChip("My Direct", uiState.scopeFilter == "DIRECT", VibrantIndigo) { onSelectScope("DIRECT") }
                    uiState.dealers.forEachIndexed { idx, d ->
                        val accent = MultiAccentPalette[idx % MultiAccentPalette.size]
                        ScopeFilterChip(d.fullName.substringBefore(" "), uiState.scopeFilter == d.id.toString(), accent) {
                            onSelectScope(d.id.toString())
                        }
                    }
                }
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    itemsIndexed(uiState.dealers, key = { _, d -> d.id }) { idx, dealer ->
                        DealerMiniCard(
                            dealer = dealer,
                            accent = MultiAccentPalette[idx % MultiAccentPalette.size],
                            softBg = MultiSoftPalette[idx % MultiSoftPalette.size],
                            selected = uiState.scopeFilter == dealer.id.toString(),
                            onClick = { onSelectScope(dealer.id.toString()) }
                        )
                    }
                }
            }
        }

        // Expandable Order History List
        item {
            SectionHeader(
                title = "Order History (${orders.size})",
                accentColor = BrandTeal,
                actionLabel = "Catalog",
                onActionClick = onOpenCatalog
            )
        }

        if (uiState.isRefreshing && orders.isEmpty()) {
            item { SkeletonBentoCard() }
            item { SkeletonBentoCard() }
        } else if (orders.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No orders in this filter",
                    subtitle = "Tap the + button below to punch a new Magic Lock order.",
                    icon = Icons.Rounded.Storefront,
                    accentColor = VibrantIndigo
                )
            }
        } else {
            items(orders, key = { it.id }) { order ->
                val isExpanded = expandedOrderId == order.id
                OrderBentoRow(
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

@Composable
private fun HeroMiniStat(label: String, value: String, bg: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = bg
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
            Text(value, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun ColorfulKpiTile(
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    softBg: Color,
    modifier: Modifier = Modifier
) {
    BentoCard(modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(softBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, color = accent, fontWeight = FontWeight.ExtraBold)
            Text(title, style = MaterialTheme.typography.titleSmall, color = InkPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = InkSecondary, maxLines = 1)
        }
    }
}

@Composable
private fun ScopeFilterChip(label: String, selected: Boolean, accent: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .height(48.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(999.dp),
        color = if (selected) accent else Color.White.copy(alpha = 0.82f),
        border = BorderStroke(1.dp, if (selected) accent else Color.White)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else InkPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DealerMiniCard(
    dealer: UserProfile,
    accent: Color,
    softBg: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(138.dp)
            .height(104.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = if (selected) softBg else Color.White.copy(alpha = 0.82f),
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) accent else Color.White)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accent),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    dealer.fullName.firstOrNull()?.uppercase() ?: "D",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Column {
                Text(
                    dealer.fullName,
                    style = MaterialTheme.typography.titleSmall,
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${dealer.city}, ${dealer.state}",
                    style = MaterialTheme.typography.bodySmall,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun OrderBentoRow(
    order: OrderItem,
    expanded: Boolean,
    onToggle: () -> Unit,
    onDownloadPdf: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onRenew: () -> Unit
) {
    BentoCard(onClick = onToggle) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProductThumb(imageUrl = null, productName = order.productName, sku = order.sku, size = 50.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(order.productName, style = MaterialTheme.typography.titleSmall, color = InkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${order.customerName} • ${order.orderNumber}", style = MaterialTheme.typography.bodySmall, color = InkSecondary, maxLines = 1)
                    Spacer(Modifier.height(5.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusPill(order.paymentStatus)
                        StatusPill(order.insuranceType)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    InrText(amount = order.amountCharged, fontSize = 16, color = BrandTeal)
                    Icon(
                        if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "Collapse order" else "Expand order",
                        tint = InkSecondary
                    )
                }
            }
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF3F8F8),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Policy: ${order.policyNumber}", style = MaterialTheme.typography.labelMedium, color = RoyalBlue)
                            Text("Cover: ${PlatformUtils.formatInr(order.coverageAmount)} • Valid till ${order.endDate}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                            Text("Location: ${order.customerCity}, ${order.customerState} • By ${order.createdByName}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                            Text("Aadhaar: ${order.customerAadhaarMasked} • Mode: ${order.paymentMode}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDownloadPdf,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.4f)),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("PDF", color = RoyalBlue, maxLines = 1)
                        }
                        Button(
                            onClick = onShareWhatsApp,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Share", maxLines = 1)
                        }
                        Button(
                            onClick = onRenew,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Autorenew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Renew", maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
