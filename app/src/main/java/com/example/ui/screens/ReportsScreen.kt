package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.api.OrderItem
import com.example.ui.components.BentoCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlossyRedButton
import com.example.ui.components.InrText
import com.example.ui.components.SectionHeader
import com.example.ui.components.SquareShape0
import com.example.ui.components.SquareShape2
import com.example.ui.components.StatusPill
import com.example.ui.components.neoBrutalShadow
import com.example.ui.state.MainUiState
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrutalBackdropScrim
import com.example.ui.theme.BrutalBorder
import com.example.ui.theme.BrutalBorderStrong
import com.example.ui.theme.CharcoalHigh
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CoolGrey
import com.example.ui.theme.GlossyRed
import com.example.ui.theme.GlossyRedSoft
import com.example.ui.theme.ModalOpaqueBg
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.NeonAquaBright
import com.example.ui.theme.NeonAquaSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StatusInfoFg
import com.example.ui.theme.StatusWarnFg
import com.example.ui.theme.TabularStyle
import com.example.util.PlatformUtils
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    uiState: MainUiState,
    onRenewOrder: (OrderItem) -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val navPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val lockedState = uiState.user?.state?.takeIf { it.isNotBlank() } ?: "UNASSIGNED"
    var insuranceFilter by remember { mutableStateOf("All") }
    var paymentFilter by remember { mutableStateOf("All") }
    var showDownloadSheet by remember { mutableStateOf(false) }

    // Locked strictly to the logged-in user's assigned state from live /api/v1/auth.php
    val stateLockedOrders = remember(uiState.scopedOrders, lockedState) {
        if (lockedState == "UNASSIGNED") uiState.scopedOrders
        else uiState.scopedOrders.filter { it.customerState.equals(lockedState, ignoreCase = true) }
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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "REPORTS & EXPORT",
                        style = MaterialTheme.typography.headlineSmall,
                        color = PureWhite,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp
                    )
                    Text(
                        "SCOPED TO ASSIGNED STATE",
                        style = MaterialTheme.typography.labelSmall,
                        color = CoolGrey
                    )
                }
                Spacer(Modifier.width(10.dp))
                GlossyRedButton(
                    text = "EXPORT",
                    icon = Icons.Rounded.Download,
                    onClick = { showDownloadSheet = true },
                    testTag = "download_reports_button"
                )
            }
        }

        // Locked State Block (non-editable)
        item {
            BentoCard(
                containerColor = NeonAquaSoft,
                borderColor = NeonAqua,
                shadowOffset = 3.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(BrandTeal, SquareShape2)
                            .border(2.dp, NeonAqua, SquareShape2),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Lock,
                            contentDescription = "State locked",
                            tint = PureWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "ASSIGNED STATE: ${lockedState.uppercase(Locale.US)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = NeonAquaBright,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            "Locked to your account profile — cannot switch states",
                            style = MaterialTheme.typography.bodySmall,
                            color = CoolGrey
                        )
                    }
                }
            }
        }

        // Brutalist Trio Summary Strip
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SummaryBrutalCard(
                    label = "REVENUE",
                    value = PlatformUtils.formatInr(revenue),
                    accent = NeonAqua,
                    modifier = Modifier.weight(1.35f)
                )
                SummaryBrutalCard(
                    label = "RECORDS",
                    value = "${filtered.size}",
                    accent = StatusInfoFg,
                    modifier = Modifier.weight(0.85f)
                )
                SummaryBrutalCard(
                    label = "RENEWED",
                    value = "$renewedCount",
                    accent = GlossyRed,
                    modifier = Modifier.weight(0.85f)
                )
            }
        }

        // Square Filter Controls (Insurance Type & Payment Status)
        item {
            BentoCard(borderColor = BrutalBorderStrong, shadowOffset = 3.dp) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "INSURANCE TYPE",
                        style = MaterialTheme.typography.labelSmall,
                        color = CoolGrey,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf("All", "Regular", "Renewed").forEach { item ->
                            BrutalFilterButton(
                                label = item,
                                selected = insuranceFilter == item,
                                accent = StatusInfoFg,
                                modifier = Modifier.weight(1f),
                                onClick = { insuranceFilter = item }
                            )
                        }
                    }
                    Text(
                        "PAYMENT STATUS",
                        style = MaterialTheme.typography.labelSmall,
                        color = CoolGrey,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf("All", "Paid", "Pending", "Partial").forEach { item ->
                            BrutalFilterButton(
                                label = item,
                                selected = paymentFilter == item,
                                accent = NeonAquaBright,
                                modifier = Modifier.weight(1f),
                                onClick = { paymentFilter = item }
                            )
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "State Ledger (${filtered.size})",
                accentColor = NeonAqua
            )
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "NO MATCHING RECORDS",
                    subtitle = if (stateLockedOrders.isEmpty()) {
                        "No live orders recorded in $lockedState yet."
                    } else {
                        "Adjust the insurance or payment filters above."
                    },
                    icon = Icons.Rounded.Assessment,
                    accentColor = NeonAqua
                )
            }
        } else {
            items(filtered, key = { it.id }) { order ->
                BentoCard(
                    borderColor = BrutalBorderStrong,
                    shadowOffset = 3.dp,
                    onClick = { onRenewOrder(order) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${order.orderNumber} • ${order.customerName.uppercase(Locale.US)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${order.productName} (${order.customerCity})",
                                style = MaterialTheme.typography.bodySmall,
                                color = CoolGrey,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(order.paymentStatus)
                                StatusPill(order.insuranceType)
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        InrText(order.amountCharged, fontSize = 16, color = NeonAquaBright)
                    }
                }
            }
        }
    }

    if (showDownloadSheet) {
        ModalBottomSheet(
            onDismissRequest = { showDownloadSheet = false },
            containerColor = ModalOpaqueBg,
            scrimColor = BrutalBackdropScrim,
            shape = SquareShape0,
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 6.dp)
                        .width(48.dp)
                        .height(4.dp)
                        .background(NeonAqua)
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ModalOpaqueBg)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = navPad + 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "DOWNLOAD REPORTS",
                        style = MaterialTheme.typography.headlineSmall,
                        color = PureWhite,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp
                    )
                    Text(
                        "Export $lockedState live records in CSV or PDF format.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CoolGrey
                    )
                }

                // 1. Full Sales & Orders Report (CSV / PDF)
                ReportDownloadOptionCard(
                    title = "Full Sales & Orders Report",
                    subtitle = "${filtered.size} orders • ${PlatformUtils.formatInr(revenue)}",
                    icon = Icons.Rounded.ReceiptLong,
                    accent = NeonAqua,
                    onCsv = {
                        val ok = PlatformUtils.exportOrdersCsvAndShare(context, filtered, lockedState)
                        onToast(if (ok) "SALES CSV EXPORTED" else "EXPORT FAILED")
                        showDownloadSheet = false
                    },
                    onPdf = {
                        val ok = PlatformUtils.exportTablePdfAndShare(
                            context = context,
                            title = "Magic Lock Sales Report",
                            subtitle = "State: $lockedState (${filtered.size} orders)",
                            headers = listOf("Order", "Customer", "Product", "Status", "Amount"),
                            rows = filtered.map {
                                listOf(
                                    it.orderNumber,
                                    it.customerName,
                                    it.productName,
                                    it.paymentStatus,
                                    PlatformUtils.formatInr(it.amountCharged)
                                )
                            },
                            filePrefix = "magiclock_sales"
                        )
                        onToast(if (ok) "SALES PDF EXPORTED" else "EXPORT FAILED")
                        showDownloadSheet = false
                    }
                )

                // 2. Insurance Policies Report (CSV / PDF)
                ReportDownloadOptionCard(
                    title = "Insurance Policies Report",
                    subtitle = "Regular vs. Renewed ($renewedCount renewed)",
                    icon = Icons.Rounded.Shield,
                    accent = StatusInfoFg,
                    onCsv = {
                        val ok = PlatformUtils.exportInsuranceCsvAndShare(context, filtered, lockedState)
                        onToast(if (ok) "INSURANCE CSV EXPORTED" else "EXPORT FAILED")
                        showDownloadSheet = false
                    },
                    onPdf = {
                        val ok = PlatformUtils.exportTablePdfAndShare(
                            context = context,
                            title = "Magic Lock Insurance Policies",
                            subtitle = "Regular vs Renewed • $lockedState",
                            headers = listOf("Policy", "Type", "Customer", "Cover", "Valid Till"),
                            rows = filtered.map {
                                listOf(
                                    it.policyNumber,
                                    it.insuranceType,
                                    it.customerName,
                                    PlatformUtils.formatInr(it.coverageAmount),
                                    it.endDate
                                )
                            },
                            filePrefix = "magiclock_insurance"
                        )
                        onToast(if (ok) "INSURANCE PDF EXPORTED" else "EXPORT FAILED")
                        showDownloadSheet = false
                    }
                )

                // 3. Pending Payments Report (CSV)
                ReportDownloadOptionCard(
                    title = "Pending Payments Report",
                    subtitle = "${filtered.count { !it.paymentStatus.equals("Paid", true) }} unpaid/partial orders",
                    icon = Icons.Rounded.PendingActions,
                    accent = StatusWarnFg,
                    onCsv = {
                        val ok = PlatformUtils.exportPendingCsvAndShare(context, filtered, lockedState)
                        onToast(if (ok) "PENDING PAYMENTS CSV EXPORTED" else "EXPORT FAILED")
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
                        accent = GlossyRed,
                        onCsv = {
                            val ok = PlatformUtils.exportDealerSummaryCsvAndShare(
                                context,
                                stateLockedOrders,
                                uiState.dealers
                            )
                            onToast(if (ok) "DEALER SUMMARY CSV EXPORTED" else "EXPORT FAILED")
                            showDownloadSheet = false
                        },
                        onPdf = null
                    )
                }

                // 5. Batch Export All Reports
                GlossyRedButton(
                    text = "DOWNLOAD ALL REPORTS (BATCH CSV)",
                    icon = Icons.Rounded.FolderZip,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "download_all_reports_button",
                    onClick = {
                        val ok = PlatformUtils.exportAllReportsBatch(
                            context = context,
                            orders = filtered,
                            dealers = uiState.dealers,
                            stateLabel = lockedState,
                            includeDealers = uiState.isDistributorOrAdmin
                        )
                        onToast(if (ok) "ALL REPORTS BUNDLED FOR SHARING" else "BATCH EXPORT FAILED")
                        showDownloadSheet = false
                    }
                )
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
        shape = SquareShape2,
        color = CharcoalSurface,
        border = BorderStroke(2.dp, accent.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .neoBrutalShadow(3.dp, 3.dp, Color.Black)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(CharcoalHigh, SquareShape2)
                    .border(2.dp, accent, SquareShape2),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title.uppercase(Locale.US),
                    style = MaterialTheme.typography.labelLarge,
                    color = PureWhite,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = CoolGrey,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    modifier = Modifier
                        .height(48.dp)
                        .clickable(onClick = onCsv),
                    shape = SquareShape2,
                    color = CharcoalHigh,
                    border = BorderStroke(2.dp, accent)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "CSV",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                if (onPdf != null) {
                    Surface(
                        modifier = Modifier
                            .height(48.dp)
                            .clickable(onClick = onPdf),
                        shape = SquareShape2,
                        color = accent,
                        border = BorderStroke(2.dp, PureWhite.copy(alpha = 0.2f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Rounded.PictureAsPdf,
                                contentDescription = null,
                                tint = if (accent == GlossyRed) PureWhite else Color.Black,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                "PDF",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (accent == GlossyRed) PureWhite else Color.Black,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryBrutalCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .padding(end = 3.dp, bottom = 3.dp)
            .neoBrutalShadow(3.dp, 3.dp, Color.Black),
        shape = SquareShape2,
        color = if (accent == GlossyRed) GlossyRedSoft else CharcoalSurface,
        border = BorderStroke(2.dp, accent)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                value,
                style = TabularStyle.copy(
                    fontSize = 16.sp,
                    color = PureWhite,
                    fontWeight = FontWeight.ExtraBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BrutalFilterButton(
    label: String,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick),
        shape = SquareShape2,
        color = if (selected) accent else CharcoalHigh,
        border = BorderStroke(2.dp, if (selected) PureWhite.copy(alpha = 0.4f) else BrutalBorder)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
            Text(
                label.uppercase(Locale.US),
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) Color.Black else CoolGrey,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
        }
    }
}
