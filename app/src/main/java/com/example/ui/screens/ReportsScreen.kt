package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.api.OrderItem
import com.example.ui.components.BentoCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InrText
import com.example.ui.components.StatusPill
import com.example.ui.state.MainUiState
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SunsetCoral
import com.example.util.PlatformUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    uiState: MainUiState,
    onRenewOrder: (OrderItem) -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val lockedState = uiState.user?.state?.takeIf { it.isNotBlank() } ?: "Maharashtra"
    var insuranceFilter by remember { mutableStateOf("All") }
    var paymentFilter by remember { mutableStateOf("All") }
    var showDownloadSheet by remember { mutableStateOf(false) }

    // Locked strictly to the logged-in user's default state (user.state from /api/v1/auth.php)
    val stateLockedOrders = remember(uiState.scopedOrders, lockedState) {
        uiState.scopedOrders.filter { it.customerState.equals(lockedState, ignoreCase = true) }
    }
    val filtered = remember(stateLockedOrders, insuranceFilter, paymentFilter) {
        stateLockedOrders.filter { o ->
            (insuranceFilter == "All" || o.insuranceType.equals(insuranceFilter, true)) &&
                (paymentFilter == "All" || o.paymentStatus.equals(paymentFilter, true))
        }
    }
    val revenue = remember(filtered) { filtered.sumOf { it.amountCharged } }
    val renewedCount = remember(filtered) { filtered.count { it.insuranceType.equals("Renewed", true) } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 118.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Reports & Export", style = MaterialTheme.typography.headlineMedium, color = InkPrimary)
                    Text("Scoped to your assigned state", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                }
                Button(
                    onClick = { showDownloadSheet = true },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                    modifier = Modifier.height(48.dp).testTag("download_reports_button")
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Download")
                }
            }
        }

        // Locked State Badge (non-editable)
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, BrandTeal.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(BrandTeal.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = "State locked", tint = BrandTeal, modifier = Modifier.size(18.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Assigned State: $lockedState", style = MaterialTheme.typography.titleSmall, color = BrandTeal, fontWeight = FontWeight.Bold)
                        Text("Locked to your account profile — cannot switch states", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                    }
                }
            }
        }

        // Colorful Trio Summary Strip
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                SummaryColorCard("Revenue", PlatformUtils.formatInr(revenue), RoyalBlue, Modifier.weight(1.3f))
                SummaryColorCard("Records", "${filtered.size}", ElectricViolet, Modifier.weight(0.9f))
                SummaryColorCard("Renewed", "$renewedCount", EmeraldMint, Modifier.weight(0.9f))
            }
        }

        // Filter Rows (Insurance Type & Payment Status only)
        item {
            BentoCard {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Insurance Type", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("All", "Regular", "Renewed").forEach { item ->
                            FilterPill(item, insuranceFilter == item, RoyalBlue) { insuranceFilter = item }
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text("Payment Status", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("All", "Paid", "Pending", "Partial").forEach { item ->
                            FilterPill(item, paymentFilter == item, EmeraldMint) { paymentFilter = item }
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No matching records in $lockedState",
                    subtitle = "Adjust the insurance or payment filter above.",
                    icon = Icons.Rounded.Assessment,
                    accentColor = RoyalBlue
                )
            }
        } else {
            items(filtered, key = { it.id }) { order ->
                BentoCard(onClick = { onRenewOrder(order) }) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${order.orderNumber} • ${order.customerName}", style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                            Text("${order.productName} (${order.customerCity})", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                            Spacer(Modifier.height(5.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(order.paymentStatus)
                                StatusPill(order.insuranceType)
                            }
                        }
                        InrText(order.amountCharged, fontSize = 16, color = BrandTeal)
                    }
                }
            }
        }
    }

    if (showDownloadSheet) {
        ModalBottomSheet(
            onDismissRequest = { showDownloadSheet = false },
            containerColor = Color.White.copy(alpha = 0.96f),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Download Reports", style = MaterialTheme.typography.headlineMedium, color = InkPrimary)
                Text("Export $lockedState data in CSV or PDF format.", style = MaterialTheme.typography.bodySmall, color = InkSecondary)

                // 1. Full Sales & Orders Report (CSV / PDF)
                ReportDownloadOptionCard(
                    title = "Full Sales & Orders Report",
                    subtitle = "${filtered.size} orders • ${PlatformUtils.formatInr(revenue)}",
                    icon = Icons.Rounded.ReceiptLong,
                    accent = BrandTeal,
                    onCsv = {
                        val ok = PlatformUtils.exportOrdersCsvAndShare(context, filtered, lockedState)
                        onToast(if (ok) "Sales CSV exported" else "Export failed")
                        showDownloadSheet = false
                    },
                    onPdf = {
                        val ok = PlatformUtils.exportTablePdfAndShare(
                            context = context,
                            title = "Magic Lock Sales Report",
                            subtitle = "State: $lockedState (${filtered.size} orders)",
                            headers = listOf("Order", "Customer", "Product", "Status", "Amount"),
                            rows = filtered.map { listOf(it.orderNumber, it.customerName, it.productName, it.paymentStatus, PlatformUtils.formatInr(it.amountCharged)) },
                            filePrefix = "magiclock_sales"
                        )
                        onToast(if (ok) "Sales PDF exported" else "Export failed")
                        showDownloadSheet = false
                    }
                )

                // 2. Insurance Policies Report (CSV / PDF)
                ReportDownloadOptionCard(
                    title = "Insurance Policies Report",
                    subtitle = "Regular vs. Renewed ($renewedCount renewed)",
                    icon = Icons.Rounded.Shield,
                    accent = RoyalBlue,
                    onCsv = {
                        val ok = PlatformUtils.exportInsuranceCsvAndShare(context, filtered, lockedState)
                        onToast(if (ok) "Insurance CSV exported" else "Export failed")
                        showDownloadSheet = false
                    },
                    onPdf = {
                        val ok = PlatformUtils.exportTablePdfAndShare(
                            context = context,
                            title = "Magic Lock Insurance Policies",
                            subtitle = "Regular vs Renewed • $lockedState",
                            headers = listOf("Policy", "Type", "Customer", "Cover", "Valid Till"),
                            rows = filtered.map { listOf(it.policyNumber, it.insuranceType, it.customerName, PlatformUtils.formatInr(it.coverageAmount), it.endDate) },
                            filePrefix = "magiclock_insurance"
                        )
                        onToast(if (ok) "Insurance PDF exported" else "Export failed")
                        showDownloadSheet = false
                    }
                )

                // 3. Pending Payments Report (CSV)
                ReportDownloadOptionCard(
                    title = "Pending Payments Report",
                    subtitle = "${filtered.count { !it.paymentStatus.equals("Paid", true) }} unpaid/partial orders",
                    icon = Icons.Rounded.PendingActions,
                    accent = SunsetCoral,
                    onCsv = {
                        val ok = PlatformUtils.exportPendingCsvAndShare(context, filtered, lockedState)
                        onToast(if (ok) "Pending Payments CSV exported" else "Export failed")
                        showDownloadSheet = false
                    },
                    onPdf = null
                )

                // 4. Dealer-wise Performance Summary (CSV — Distributors only)
                if (uiState.isDistributorOrAdmin) {
                    ReportDownloadOptionCard(
                        title = "Dealer-wise Performance Summary",
                        subtitle = "${uiState.dealers.size} assigned sub-dealers",
                        icon = Icons.Rounded.Group,
                        accent = ElectricViolet,
                        onCsv = {
                            val ok = PlatformUtils.exportDealerSummaryCsvAndShare(context, stateLockedOrders, uiState.dealers)
                            onToast(if (ok) "Dealer Summary CSV exported" else "Export failed")
                            showDownloadSheet = false
                        },
                        onPdf = null
                    )
                }

                // 5. Batch Export All Reports
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.horizontalGradient(listOf(BrandTeal, RoyalBlue, ElectricViolet)))
                        .clickable {
                            val ok = PlatformUtils.exportAllReportsBatch(
                                context = context,
                                orders = filtered,
                                dealers = uiState.dealers,
                                stateLabel = lockedState,
                                includeDealers = uiState.isDistributorOrAdmin
                            )
                            onToast(if (ok) "All reports bundled for sharing!" else "Batch export failed")
                            showDownloadSheet = false
                        }
                        .testTag("download_all_reports_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.FolderZip, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("Download All Reports (Batch CSV)", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportDownloadOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onCsv: () -> Unit,
    onPdf: (() -> Unit)?
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = accent.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.24f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = InkPrimary, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = onCsv,
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("CSV", color = accent, style = MaterialTheme.typography.labelMedium)
                }
                if (onPdf != null) {
                    Button(
                        onClick = onPdf,
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("PDF", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryColorCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = color
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
            Spacer(Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        }
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, accent: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.height(48.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(999.dp),
        color = if (selected) accent else Color.White.copy(alpha = 0.84f),
        border = BorderStroke(1.dp, if (selected) accent else Color(0xFFE1E8F0))
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = if (selected) Color.White else InkPrimary, maxLines = 1)
        }
    }
}
