package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.unit.dp
import com.example.data.api.OrderItem
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayEmptyStateCard
import com.example.ui.components.ClayFilterChip
import com.example.ui.components.ClayHeroShape
import com.example.ui.components.ClayIconBadge
import com.example.ui.components.ClayInputShape
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.ClaySecondaryButton
import com.example.ui.components.ClayStatusPill
import com.example.ui.components.ClayTopHeader
import com.example.ui.components.statusPillColors
import com.example.ui.state.MainUiState
import com.example.ui.theme.ClayCanvas
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.KpiNumberStyle
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SoftBlueTint
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarmBrassDark
import com.example.util.PlatformUtils

/**
 * Reports Tab (Stitch Tactile Clay):
 * - Territory state strictly locked to `user.state`.
 * - Multi-report download sheet: Sales, Insurance Regular, Insurance Renewed,
 *   Pending Payments, Dealer Summary, and Download All.
 */
@Composable
fun ReportsScreen(
    uiState: MainUiState,
    onOpenAlerts: () -> Unit,
    onRenewOrder: (OrderItem) -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val lockedState = uiState.user?.state?.ifBlank { "Assigned Territory" } ?: "Assigned Territory"

    // Lock report scope to user's assigned state when orders specify a state
    val stateOrders = remember(uiState.scopedOrders, lockedState) {
        val exact = uiState.scopedOrders.filter {
            it.customerState.isBlank() || it.customerState.equals(lockedState, ignoreCase = true)
        }
        exact
    }

    var filterMode by remember { mutableStateOf("All") }
    var showDownloadSheet by remember { mutableStateOf(false) }

    val regularPolicies = remember(stateOrders) { stateOrders.filter { it.insuranceType.equals("Regular", true) } }
    val renewedPolicies = remember(stateOrders) { stateOrders.filter { it.insuranceType.equals("Renewed", true) } }
    val pendingOrders = remember(stateOrders) { stateOrders.filter { !it.paymentStatus.equals("Paid", true) } }

    val visibleOrders = remember(stateOrders, filterMode) {
        when (filterMode) {
            "Regular" -> stateOrders.filter { it.insuranceType.equals("Regular", true) }
            "Renewed" -> stateOrders.filter { it.insuranceType.equals("Renewed", true) }
            "Pending" -> stateOrders.filter { !it.paymentStatus.equals("Paid", true) }
            else -> stateOrders
        }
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ClayTopHeader(
                    title = "Reports & Exports",
                    subtitle = "Territory locked to $lockedState",
                    unreadCount = uiState.unreadBroadcastCount,
                    onBellClick = onOpenAlerts
                )
            }

            // Locked State Banner + Multi-Report Export Hero Card
            item {
                ClayCard(
                    shape = ClayHeroShape,
                    elevation = 14.dp,
                    contentPadding = PaddingValues(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Surface(
                        shape = ClayInputShape,
                        color = SoftBlueTint
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "State locked",
                                tint = RoyalNavy,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "State Locked: $lockedState",
                                style = MaterialTheme.typography.labelMedium,
                                color = RoyalNavy,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = PlatformUtils.formatInr(stateOrders.sumOf { it.amountCharged }),
                        style = KpiNumberStyle,
                        color = RoyalNavy,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${stateOrders.size} Orders · ${regularPolicies.size} Regular · ${renewedPolicies.size} Renewed · ${pendingOrders.size} Pending",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )

                    Spacer(Modifier.height(16.dp))
                    ClayPrimaryButton(
                        text = "Download Reports",
                        icon = Icons.Rounded.Download,
                        onClick = { showDownloadSheet = true },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "open_multi_report_sheet"
                    )
                }
            }

            // Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All", "Regular", "Renewed", "Pending").forEach { tab ->
                        ClayFilterChip(
                            label = tab,
                            selected = filterMode == tab,
                            onClick = { filterMode = tab },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (visibleOrders.isEmpty()) {
                item {
                    ClayEmptyStateCard(
                        icon = Icons.Rounded.Assessment,
                        title = "No matching records in $lockedState",
                        subtitle = "Live order and insurance policy records for your state will populate here.",
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            } else {
                items(visibleOrders, key = { it.id }) { order ->
                    val (pillBg, pillFg) = statusPillColors(order.paymentStatus)
                    ClayCard(
                        elevation = 10.dp,
                        contentPadding = PaddingValues(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(order.customerName, style = MaterialTheme.typography.titleMedium, color = InkPrimary, fontWeight = FontWeight.Bold)
                                Text("${order.orderNumber} · ${order.insuranceType}", style = MonoCodeStyle, color = InkSecondary)
                            }
                            ClayStatusPill(text = order.paymentStatus, backgroundColor = pillBg, contentColor = pillFg)
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = PlatformUtils.formatInr(order.amountCharged),
                                style = MaterialTheme.typography.titleMedium,
                                color = RoyalNavy,
                                fontWeight = FontWeight.Bold
                            )
                            ClaySecondaryButton(
                                text = "Renew",
                                icon = Icons.Rounded.Shield,
                                contentColor = DeepTeal,
                                onClick = { onRenewOrder(order) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDownloadSheet) {
        MultiReportDownloadSheet(
            stateLabel = lockedState,
            allOrders = stateOrders,
            regularOrders = regularPolicies,
            renewedOrders = renewedPolicies,
            pendingOrders = pendingOrders,
            dealers = uiState.dealers,
            isDistributor = uiState.isDistributorOrAdmin,
            onDismiss = { showDownloadSheet = false },
            onToast = onToast
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MultiReportDownloadSheet(
    stateLabel: String,
    allOrders: List<OrderItem>,
    regularOrders: List<OrderItem>,
    renewedOrders: List<OrderItem>,
    pendingOrders: List<OrderItem>,
    dealers: List<com.example.data.api.UserProfile>,
    isDistributor: Boolean,
    onDismiss: () -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ClayCanvas
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Download Reports ($stateLabel)",
                style = MaterialTheme.typography.headlineMedium,
                color = InkPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Choose an individual report or export all files at once.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary
            )

            ReportDownloadRow(
                title = "Sales Report",
                subtitle = "${allOrders.size} total orders · CSV & PDF",
                icon = Icons.Rounded.ReceiptLong,
                badgeColor = RoyalNavy,
                onCsv = {
                    val ok = PlatformUtils.exportOrdersCsvAndShare(context, allOrders, stateLabel)
                    onToast(if (ok) "Sales CSV ready" else "Export failed")
                },
                onPdf = {
                    val ok = PlatformUtils.exportTablePdfAndShare(
                        context = context,
                        title = "Magic Lock Sales Report",
                        subtitle = "State: $stateLabel",
                        headers = listOf("Order", "Customer", "Product", "Mode", "Amount"),
                        rows = allOrders.map {
                            listOf(it.orderNumber, it.customerName, it.productName, it.paymentMode, PlatformUtils.formatInr(it.amountCharged))
                        },
                        filePrefix = "magiclock_sales"
                    )
                    onToast(if (ok) "Sales PDF ready" else "Export failed")
                }
            )

            ReportDownloadRow(
                title = "Insurance — Regular",
                subtitle = "${regularOrders.size} regular policies",
                icon = Icons.Rounded.Shield,
                badgeColor = DeepTeal,
                onCsv = {
                    val ok = PlatformUtils.exportInsuranceCsvAndShare(context, regularOrders, "Regular", stateLabel)
                    onToast(if (ok) "Regular Insurance CSV ready" else "Export failed")
                },
                onPdf = {
                    val ok = PlatformUtils.exportTablePdfAndShare(
                        context = context,
                        title = "Insurance Report (Regular)",
                        subtitle = "State: $stateLabel",
                        headers = listOf("Policy", "Customer", "Order", "Valid Till", "Status"),
                        rows = regularOrders.map {
                            listOf(it.policyNumber, it.customerName, it.orderNumber, it.endDate, it.paymentStatus)
                        },
                        filePrefix = "magiclock_insurance_regular"
                    )
                    onToast(if (ok) "Regular Insurance PDF ready" else "Export failed")
                }
            )

            ReportDownloadRow(
                title = "Insurance — Renewed",
                subtitle = "${renewedOrders.size} renewed policies",
                icon = Icons.Rounded.Shield,
                badgeColor = SuccessGreen,
                onCsv = {
                    val ok = PlatformUtils.exportInsuranceCsvAndShare(context, renewedOrders, "Renewed", stateLabel)
                    onToast(if (ok) "Renewed Insurance CSV ready" else "Export failed")
                },
                onPdf = {
                    val ok = PlatformUtils.exportTablePdfAndShare(
                        context = context,
                        title = "Insurance Report (Renewed)",
                        subtitle = "State: $stateLabel",
                        headers = listOf("Policy", "Customer", "Order", "Valid Till", "Status"),
                        rows = renewedOrders.map {
                            listOf(it.policyNumber, it.customerName, it.orderNumber, it.endDate, it.paymentStatus)
                        },
                        filePrefix = "magiclock_insurance_renewed"
                    )
                    onToast(if (ok) "Renewed Insurance PDF ready" else "Export failed")
                }
            )

            ReportDownloadRow(
                title = "Pending Payments",
                subtitle = "${pendingOrders.size} unpaid orders",
                icon = Icons.Rounded.PendingActions,
                badgeColor = WarmBrassDark,
                onCsv = {
                    val ok = PlatformUtils.exportPendingCsvAndShare(context, pendingOrders, stateLabel)
                    onToast(if (ok) "Pending Payments CSV ready" else "Export failed")
                },
                onPdf = {
                    val ok = PlatformUtils.exportTablePdfAndShare(
                        context = context,
                        title = "Pending Payments Report",
                        subtitle = "State: $stateLabel",
                        headers = listOf("Order", "Customer", "Phone", "Mode", "Due"),
                        rows = pendingOrders.map {
                            listOf(it.orderNumber, it.customerName, it.customerPhone, it.paymentMode, PlatformUtils.formatInr(it.amountCharged))
                        },
                        filePrefix = "magiclock_pending"
                    )
                    onToast(if (ok) "Pending Payments PDF ready" else "Export failed")
                }
            )

            if (isDistributor) {
                ReportDownloadRow(
                    title = "Dealer Summary",
                    subtitle = "${dealers.size} sub-dealers in network",
                    icon = Icons.Rounded.Groups,
                    badgeColor = ErrorCrimson,
                    onCsv = {
                        val ok = PlatformUtils.exportDealerSummaryCsvAndShare(context, allOrders, dealers)
                        onToast(if (ok) "Dealer Summary CSV ready" else "Export failed")
                    },
                    onPdf = {
                        val grouped = allOrders.groupBy { it.createdBy }
                        val ok = PlatformUtils.exportTablePdfAndShare(
                            context = context,
                            title = "Dealer Network Summary",
                            subtitle = "State: $stateLabel",
                            headers = listOf("Dealer", "Code", "City", "Orders", "Revenue"),
                            rows = dealers.map { d ->
                                val list = grouped[d.id].orEmpty()
                                listOf(d.fullName, d.userCode, d.city, list.size.toString(), PlatformUtils.formatInr(list.sumOf { it.amountCharged }))
                            },
                            filePrefix = "magiclock_dealer_summary"
                        )
                        onToast(if (ok) "Dealer Summary PDF ready" else "Export failed")
                    }
                )
            }

            Spacer(Modifier.height(4.dp))
            ClayPrimaryButton(
                text = "Download All Reports",
                icon = Icons.Rounded.FolderZip,
                onClick = {
                    val ok = PlatformUtils.exportAllReportsBatch(
                        context = context,
                        orders = allOrders,
                        dealers = dealers,
                        stateLabel = stateLabel,
                        includeDealers = isDistributor
                    )
                    onToast(if (ok) "All reports bundled for download/share" else "Export failed")
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "download_all_reports_button"
            )
        }
    }
}

@Composable
private fun ReportDownloadRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeColor: Color,
    onCsv: () -> Unit,
    onPdf: () -> Unit
) {
    ClayCard(elevation = 6.dp, contentPadding = PaddingValues(14.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                ClayIconBadge(icon = icon, backgroundColor = badgeColor, size = 38.dp)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = InkPrimary, fontWeight = FontWeight.Bold)
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ClaySecondaryButton(text = "CSV", icon = Icons.Rounded.TableChart, onClick = onCsv)
                ClaySecondaryButton(text = "PDF", icon = Icons.Rounded.PictureAsPdf, contentColor = DeepTeal, onClick = onPdf)
            }
        }
    }
}
