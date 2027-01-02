package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import com.example.data.api.OrderItem
import com.example.data.api.UserProfile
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
import com.example.ui.components.FrostedModalDefaults
import com.example.ui.components.statusPillColors
import com.example.ui.i18n.AppLocale
import com.example.ui.state.InsuranceEligibilityChecker
import com.example.ui.state.MainUiState
import com.example.ui.theme.AccentCrimson
import com.example.ui.theme.AccentDeepRed
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.KpiNumberStyle
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarmBrassDark
import com.example.util.PlatformUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    uiState: MainUiState,
    initialFilter: String = "All",
    onOpenAlerts: () -> Unit,
    onRenewOrder: (OrderItem) -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"
    val lockedState = uiState.user?.state?.ifBlank {
        if (isHi) "नियुक्त क्षेत्र" else "Assigned Territory"
    } ?: if (isHi) "नियुक्त क्षेत्र" else "Assigned Territory"

    var reportSection by remember {
        mutableStateOf(
            if (initialFilter == "Regular" || initialFilter == "Renewed") "INSURANCE" else "SALES"
        )
    }
    var filterMode by remember { mutableStateOf(initialFilter) }
    LaunchedEffect(initialFilter) {
        filterMode = initialFilter
        reportSection = if (initialFilter == "Regular" || initialFilter == "Renewed") "INSURANCE" else "SALES"
    }

    var fromDateMillis by remember { mutableStateOf<Long?>(null) }
    var toDateMillis by remember { mutableStateOf<Long?>(null) }
    var activeDatePicker by remember { mutableStateOf<String?>(null) } // "FROM" | "TO" | null
    var selectedDealerId by remember { mutableStateOf<Int?>(null) } // null = All Dealers
    var dealerDropdownExpanded by remember { mutableStateOf(false) }
    var showDownloadSheet by remember { mutableStateOf(false) }

    val selectedDealer = remember(selectedDealerId, uiState.subDealers) {
        selectedDealerId?.let { id -> uiState.subDealers.firstOrNull { it.id == id } }
    }
    val selectedDealerLabel = remember(selectedDealer, isHi) {
        selectedDealer?.fullName?.ifBlank { selectedDealer.userCode }
            ?: if (isHi) "सभी डीलर" else "All Dealers"
    }
    val exportScopeLabel = remember(lockedState, selectedDealer, selectedDealerLabel) {
        if (selectedDealer != null) "$lockedState · $selectedDealerLabel" else lockedState
    }

    val utcDateFmt = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
    }
    val fromDateStr = fromDateMillis?.let { utcDateFmt.format(Date(it)) }
    val toDateStr = toDateMillis?.let { utcDateFmt.format(Date(it)) }

    val dateRangeLabel = remember(fromDateStr, toDateStr, isHi) {
        when {
            fromDateStr != null && toDateStr != null ->
                if (isHi) "$fromDateStr से $toDateStr" else "$fromDateStr to $toDateStr"
            fromDateStr != null ->
                if (isHi) "$fromDateStr से" else "From $fromDateStr"
            toDateStr != null ->
                if (isHi) "$toDateStr तक" else "Until $toDateStr"
            else -> s.allDates
        }
    }

    val baseOrders = if (uiState.isDistributorOrAdmin) uiState.orders else uiState.scopedOrders

    val stateOrders = remember(baseOrders, uiState.isDistributorOrAdmin, selectedDealer, lockedState, fromDateStr, toDateStr) {
        baseOrders.filter { order ->
            if (uiState.isDistributorOrAdmin && selectedDealer != null) {
                val matchesById = order.createdBy == selectedDealer.id
                val matchesByName = order.createdBy <= 0 &&
                    selectedDealer.fullName.isNotBlank() &&
                    order.createdByName.equals(selectedDealer.fullName, ignoreCase = true)
                if (!matchesById && !matchesByName) return@filter false
            }
            val stateOk = order.customerState.isBlank() || order.customerState.equals(lockedState, ignoreCase = true)
            if (!stateOk) return@filter false
            val orderIso = order.orderDate.trim().take(10)
            if (fromDateStr != null && (orderIso.length < 10 || orderIso < fromDateStr)) return@filter false
            if (toDateStr != null && (orderIso.length < 10 || orderIso > toDateStr)) return@filter false
            true
        }
    }

    val regularPolicies = remember(stateOrders) { stateOrders.filter { it.insuranceType.equals("Regular", true) } }
    val renewedPolicies = remember(stateOrders) { stateOrders.filter { it.insuranceType.equals("Renewed", true) } }
    val pendingOrders = remember(stateOrders) { stateOrders.filter { !it.paymentStatus.equals("Paid", true) } }
    val insuranceOrders = remember(stateOrders) {
        stateOrders.filter { it.policyNumber.isNotBlank() || it.insuranceType.isNotBlank() }
    }

    val visibleOrders = remember(stateOrders, insuranceOrders, reportSection, filterMode) {
        when (reportSection) {
            "INSURANCE" -> when (filterMode) {
                "Regular" -> insuranceOrders.filter { it.insuranceType.equals("Regular", true) }
                "Renewed" -> insuranceOrders.filter { it.insuranceType.equals("Renewed", true) }
                else -> insuranceOrders
            }
            else -> when (filterMode) {
                "Pending" -> stateOrders.filter { !it.paymentStatus.equals("Paid", true) }
                else -> stateOrders
            }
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
            contentPadding = PaddingValues(bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ClayTopHeader(
                    title = s.reportsTitle,
                    subtitle = "${s.stateLockedPrefix}: $lockedState",
                    unreadCount = uiState.unreadBroadcastCount,
                    onBellClick = onOpenAlerts
                )
            }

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
                        color = palette.accentSoftBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = s.stateLockedPrefix,
                                tint = palette.accentPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${s.stateLockedPrefix}: $lockedState",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.accentPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = PlatformUtils.formatInr(stateOrders.sumOf { it.amountCharged }),
                        style = KpiNumberStyle,
                        color = palette.accentPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isHi) {
                            "${stateOrders.size} ऑर्डर · ${regularPolicies.size} नियमित · ${renewedPolicies.size} नवीनीकृत · ${pendingOrders.size} लंबित"
                        } else {
                            "${stateOrders.size} Orders · ${regularPolicies.size} Regular · ${renewedPolicies.size} Renewed · ${pendingOrders.size} Pending"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary
                    )

                    Spacer(Modifier.height(14.dp))
                    // Date Range Filter (From Date / To Date)
                    Text(
                        text = "${s.dateRangeFilter} ($dateRangeLabel)",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.inkPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ClaySecondaryButton(
                            text = fromDateStr ?: s.fromDate,
                            icon = Icons.Rounded.CalendarMonth,
                            onClick = { activeDatePicker = "FROM" },
                            modifier = Modifier.weight(1f),
                            testTag = "reports_from_date_button"
                        )
                        ClaySecondaryButton(
                            text = toDateStr ?: s.toDate,
                            icon = Icons.Rounded.CalendarMonth,
                            onClick = { activeDatePicker = "TO" },
                            modifier = Modifier.weight(1f),
                            testTag = "reports_to_date_button"
                        )
                    }
                    if (fromDateMillis != null || toDateMillis != null) {
                        Spacer(Modifier.height(6.dp))
                        ClaySecondaryButton(
                            text = s.clearDateFilter,
                            icon = Icons.Rounded.Close,
                            onClick = {
                                fromDateMillis = null
                                toDateMillis = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "reports_clear_dates_button"
                        )
                    }

                    // Distributor-only Select Dealer filter dropdown right below Date Range Filter
                    if (uiState.isDistributorOrAdmin) {
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = if (isHi) "डीलर चुनें" else "Select Dealer",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.inkPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(8.dp))
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                onClick = { dealerDropdownExpanded = true },
                                shape = ClayInputShape,
                                color = if (selectedDealer != null) palette.accentSoftBg else MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(
                                    width = if (selectedDealer != null) 1.5.dp else 1.dp,
                                    color = if (selectedDealer != null) palette.accentPrimary else palette.rimBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("reports_select_dealer_dropdown")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Groups,
                                            contentDescription = if (isHi) "डीलर चुनें" else "Select Dealer",
                                            tint = palette.accentPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = selectedDealerLabel,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = palette.inkPrimary,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val subtitle = selectedDealer?.let { d ->
                                                listOf(d.city, d.userCode).filter { it.isNotBlank() }.joinToString(" · ")
                                            } ?: if (isHi) {
                                                "${uiState.subDealers.size} उप-डीलर शामिल"
                                            } else {
                                                "All ${uiState.subDealers.size} sub-dealers"
                                            }
                                            if (subtitle.isNotBlank()) {
                                                Text(
                                                    text = subtitle,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.inkSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = if (isHi) "डीलर सूची खोलें" else "Open dealer filter",
                                        tint = palette.accentPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = dealerDropdownExpanded,
                                onDismissRequest = { dealerDropdownExpanded = false },
                                modifier = Modifier
                                    .widthIn(min = 240.dp, max = 360.dp)
                                    .background(FrostedModalDefaults.surfaceColor(palette.isDark))
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                text = if (isHi) "सभी डीलर" else "All Dealers",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (selectedDealerId == null) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selectedDealerId == null) palette.accentPrimary else palette.inkPrimary
                                            )
                                            Text(
                                                text = if (isHi) "सभी उप-डीलर ऑर्डर दिखाएं" else "Show all network orders",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.inkSecondary
                                            )
                                        }
                                    },
                                    trailingIcon = if (selectedDealerId == null) {
                                        {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = palette.accentPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    } else null,
                                    onClick = {
                                        selectedDealerId = null
                                        dealerDropdownExpanded = false
                                    },
                                    modifier = Modifier.testTag("reports_dealer_option_all")
                                )

                                uiState.subDealers.forEach { dealer ->
                                    val isChosen = selectedDealerId == dealer.id
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(
                                                    text = dealer.fullName.ifBlank { dealer.userCode.ifBlank { "Dealer #${dealer.id}" } },
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isChosen) palette.accentPrimary else palette.inkPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                val meta = listOf(dealer.city, dealer.userCode)
                                                    .filter { it.isNotBlank() }
                                                    .joinToString(" · ")
                                                if (meta.isNotBlank()) {
                                                    Text(
                                                        text = meta,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = palette.inkSecondary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        },
                                        trailingIcon = if (isChosen) {
                                            {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = palette.accentPrimary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        } else null,
                                        onClick = {
                                            selectedDealerId = dealer.id
                                            dealerDropdownExpanded = false
                                        },
                                        modifier = Modifier.testTag("reports_dealer_option_${dealer.id}")
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    ClayPrimaryButton(
                        text = s.downloadReports,
                        icon = Icons.Rounded.Download,
                        onClick = { showDownloadSheet = true },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "open_multi_report_sheet"
                    )
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Primary Report Type Switcher: BOTH Sales Report & Insurance Report
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ClayFilterChip(
                            label = "${s.salesReportTab} (${stateOrders.size})",
                            selected = reportSection == "SALES",
                            onClick = {
                                reportSection = "SALES"
                                if (filterMode == "Regular" || filterMode == "Renewed") filterMode = "All"
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "report_tab_sales"
                        )
                        ClayFilterChip(
                            label = "${s.insuranceReportTab} (${insuranceOrders.size})",
                            selected = reportSection == "INSURANCE",
                            onClick = {
                                reportSection = "INSURANCE"
                                if (filterMode == "Pending") filterMode = "All"
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "report_tab_insurance"
                        )
                    }

                    // Contextual Sub-Filters
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val subTabs = if (reportSection == "INSURANCE") {
                            listOf("All", "Regular", "Renewed")
                        } else {
                            listOf("All", "Pending")
                        }
                        subTabs.forEach { tab ->
                            val tabLabel = when (tab) {
                                "All" -> s.categoryAll
                                "Regular" -> s.filterRegular
                                "Renewed" -> s.filterRenewed
                                "Pending" -> s.filterPending
                                else -> tab
                            }
                            ClayFilterChip(
                                label = tabLabel,
                                selected = filterMode == tab,
                                onClick = { filterMode = tab },
                                modifier = Modifier.weight(1f),
                                testTag = "report_subtab_${tab.lowercase()}"
                            )
                        }
                    }
                }
            }

            if (visibleOrders.isEmpty()) {
                item {
                    ClayEmptyStateCard(
                        icon = Icons.Rounded.Assessment,
                        title = if (isHi) "$lockedState में कोई रिकॉर्ड नहीं मिला" else "No matching records in $lockedState",
                        subtitle = if (isHi) {
                            "आपके चुने गए दिनांक फ़िल्टर के अनुसार लाइव ${if (reportSection == "SALES") "बिक्री" else "बीमा"} रिकॉर्ड यहां दिखाई देंगे।"
                        } else {
                            "Live ${if (reportSection == "SALES") "sales" else "insurance"} records for your selected date filter will appear here."
                        },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            } else {
                itemsIndexed(visibleOrders, key = { idx, order -> "${reportSection}_${idx}_${order.id}_${order.orderNumber}" }) { _, order ->
                    val (pillBg, pillFg) = statusPillColors(order.paymentStatus)
                    val shortOrdId = PlatformUtils.shortNumericOrderId(order.orderNumber, order.id)
                    val statusLabel = when {
                        order.paymentStatus.equals("Paid", true) -> s.statusPaid
                        order.paymentStatus.equals("Pending", true) -> s.statusPending
                        else -> order.paymentStatus
                    }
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
                                Text(order.customerName, style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary, fontWeight = FontWeight.Bold)
                                val metaLine = if (reportSection == "INSURANCE") {
                                    "#$shortOrdId · ${order.policyNumber.ifBlank { order.insuranceType }}"
                                } else {
                                    "#$shortOrdId · ${order.productName.ifBlank { order.paymentMode }}"
                                }
                                Text(metaLine, style = MonoCodeStyle, color = palette.inkSecondary, maxLines = 1)
                                Text(
                                    text = "${order.orderDate.take(10)} · ${order.paymentMode}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.inkMuted
                                )
                            }
                            ClayStatusPill(text = statusLabel, backgroundColor = pillBg, contentColor = pillFg)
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
                                color = palette.accentPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            if (reportSection == "INSURANCE") {
                                val eligibility = remember(order.id, order.orderDate, order.startDate, order.endDate) {
                                    InsuranceEligibilityChecker.evaluate(order)
                                }
                                ClaySecondaryButton(
                                    text = if (eligibility.isEligible) {
                                        s.renewLabel
                                    } else {
                                        if (isHi) "सक्रिय (1 वर्ष)" else "Active (1 Yr)"
                                    },
                                    icon = if (eligibility.isEligible) Icons.Rounded.Shield else Icons.Rounded.VerifiedUser,
                                    contentColor = if (eligibility.isEligible) palette.accentPrimary else SuccessGreen,
                                    onClick = { onRenewOrder(order) },
                                    testTag = "report_renew_order_${order.id}"
                                )
                            } else {
                                ClayStatusPill(
                                    text = when {
                                        order.insuranceType.equals("Regular", true) -> s.filterRegular
                                        order.insuranceType.equals("Renewed", true) -> s.filterRenewed
                                        order.insuranceType.isBlank() -> if (isHi) "मानक" else "Standard"
                                        else -> order.insuranceType
                                    },
                                    backgroundColor = palette.accentSoftBg,
                                    contentColor = palette.accentPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDownloadSheet) {
        val exportDealers = if (selectedDealer != null) listOf(selectedDealer) else uiState.subDealers
        MultiReportDownloadSheet(
            stateLabel = exportScopeLabel,
            dateRangeLabel = dateRangeLabel,
            allOrders = stateOrders,
            regularOrders = regularPolicies,
            renewedOrders = renewedPolicies,
            pendingOrders = pendingOrders,
            dealers = exportDealers,
            isDistributor = uiState.isDistributorOrAdmin,
            onDismiss = { showDownloadSheet = false },
            onToast = onToast
        )
    }

    activeDatePicker?.let { mode ->
        val initialMillis = if (mode == "FROM") fromDateMillis else toDateMillis
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        val datePickerColors = DatePickerDefaults.colors(
            containerColor = FrostedModalDefaults.surfaceColor(palette.isDark)
        )
        DatePickerDialog(
            onDismissRequest = { activeDatePicker = null },
            shape = FrostedModalDefaults.DialogShape,
            colors = datePickerColors,
            confirmButton = {
                TextButton(
                    onClick = {
                        val picked = datePickerState.selectedDateMillis
                        if (picked != null) {
                            if (mode == "FROM") {
                                fromDateMillis = picked
                                val currentTo = toDateMillis
                                if (currentTo != null && picked > currentTo) {
                                    toDateMillis = picked
                                }
                            } else {
                                toDateMillis = picked
                                val currentFrom = fromDateMillis
                                if (currentFrom != null && picked < currentFrom) {
                                    fromDateMillis = picked
                                }
                            }
                        }
                        activeDatePicker = null
                    }
                ) {
                    Text(s.applyLabel, fontWeight = FontWeight.Bold, color = palette.accentPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { activeDatePicker = null }) {
                    Text(s.cancel, color = palette.inkSecondary)
                }
            }
        ) {
            DatePicker(state = datePickerState, colors = datePickerColors)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MultiReportDownloadSheet(
    stateLabel: String,
    dateRangeLabel: String,
    allOrders: List<OrderItem>,
    regularOrders: List<OrderItem>,
    renewedOrders: List<OrderItem>,
    pendingOrders: List<OrderItem>,
    dealers: List<UserProfile>,
    isDistributor: Boolean,
    onDismiss: () -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val exportFail = if (isHi) "निर्यात विफल रहा" else "Export failed"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = FrostedModalDefaults.SheetShape,
        containerColor = FrostedModalDefaults.surfaceColor(palette.isDark),
        contentColor = palette.inkPrimary,
        scrimColor = FrostedModalDefaults.ScrimColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "${s.downloadReports} ($stateLabel)",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.inkPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (isHi) {
                    "दिनांक फ़िल्टर: $dateRangeLabel · अलग-अलग या सभी रिपोर्ट एक साथ निर्यात करें।"
                } else {
                    "Date filter: $dateRangeLabel · Export individual reports or all at once."
                },
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary
            )

            ReportDownloadRow(
                title = s.salesReportTab,
                subtitle = if (isHi) "${allOrders.size} कुल ऑर्डर · CSV और PDF" else "${allOrders.size} total orders · CSV & PDF",
                icon = Icons.Rounded.ReceiptLong,
                badgeColor = AccentOrange,
                onCsv = {
                    val ok = PlatformUtils.exportOrdersCsvAndShare(context, allOrders, "$stateLabel ($dateRangeLabel)")
                    onToast(if (ok) (if (isHi) "बिक्री CSV तैयार है" else "Sales CSV ready") else exportFail)
                },
                onPdf = {
                    val ok = PlatformUtils.exportTablePdfAndShare(
                        context = context,
                        title = "Magic Lock Sales Report",
                        subtitle = "State: $stateLabel | Dates: $dateRangeLabel",
                        headers = listOf("Order", "Customer", "Product", "Mode", "Amount"),
                        rows = allOrders.map {
                            listOf(
                                "#${PlatformUtils.shortNumericOrderId(it.orderNumber, it.id)}",
                                it.customerName,
                                it.productName,
                                it.paymentMode,
                                PlatformUtils.formatInr(it.amountCharged)
                            )
                        },
                        filePrefix = "magiclock_sales"
                    )
                    onToast(if (ok) (if (isHi) "बिक्री PDF तैयार है" else "Sales PDF ready") else exportFail)
                }
            )

            ReportDownloadRow(
                title = if (isHi) "बीमा — नियमित" else "Insurance — Regular",
                subtitle = if (isHi) "${regularOrders.size} नियमित पॉलिसियाँ" else "${regularOrders.size} regular policies",
                icon = Icons.Rounded.Shield,
                badgeColor = AccentCrimson,
                onCsv = {
                    val ok = PlatformUtils.exportInsuranceCsvAndShare(context, regularOrders, "Regular", "$stateLabel ($dateRangeLabel)")
                    onToast(if (ok) (if (isHi) "नियमित बीमा CSV तैयार है" else "Regular Insurance CSV ready") else exportFail)
                },
                onPdf = {
                    val ok = PlatformUtils.exportTablePdfAndShare(
                        context = context,
                        title = "Insurance Report (Regular)",
                        subtitle = "State: $stateLabel | Dates: $dateRangeLabel",
                        headers = listOf("Policy", "Customer", "Order", "Valid Till", "Status"),
                        rows = regularOrders.map {
                            listOf(it.policyNumber, it.customerName, "#${PlatformUtils.shortNumericOrderId(it.orderNumber, it.id)}", it.endDate, it.paymentStatus)
                        },
                        filePrefix = "magiclock_insurance_regular"
                    )
                    onToast(if (ok) (if (isHi) "नियमित बीमा PDF तैयार है" else "Regular Insurance PDF ready") else exportFail)
                }
            )

            ReportDownloadRow(
                title = if (isHi) "बीमा — नवीनीकृत" else "Insurance — Renewed",
                subtitle = if (isHi) "${renewedOrders.size} नवीनीकृत पॉलिसियाँ" else "${renewedOrders.size} renewed policies",
                icon = Icons.Rounded.Shield,
                badgeColor = SuccessGreen,
                onCsv = {
                    val ok = PlatformUtils.exportInsuranceCsvAndShare(context, renewedOrders, "Renewed", "$stateLabel ($dateRangeLabel)")
                    onToast(if (ok) (if (isHi) "नवीनीकृत बीमा CSV तैयार है" else "Renewed Insurance CSV ready") else exportFail)
                },
                onPdf = {
                    val ok = PlatformUtils.exportTablePdfAndShare(
                        context = context,
                        title = "Insurance Report (Renewed)",
                        subtitle = "State: $stateLabel | Dates: $dateRangeLabel",
                        headers = listOf("Policy", "Customer", "Order", "Valid Till", "Status"),
                        rows = renewedOrders.map {
                            listOf(it.policyNumber, it.customerName, "#${PlatformUtils.shortNumericOrderId(it.orderNumber, it.id)}", it.endDate, it.paymentStatus)
                        },
                        filePrefix = "magiclock_insurance_renewed"
                    )
                    onToast(if (ok) (if (isHi) "नवीनीकृत बीमा PDF तैयार है" else "Renewed Insurance PDF ready") else exportFail)
                }
            )

            ReportDownloadRow(
                title = if (isHi) "लंबित भुगतान" else "Pending Payments",
                subtitle = if (isHi) "${pendingOrders.size} अवैतनिक ऑर्डर" else "${pendingOrders.size} unpaid orders",
                icon = Icons.Rounded.PendingActions,
                badgeColor = WarmBrassDark,
                onCsv = {
                    val ok = PlatformUtils.exportPendingCsvAndShare(context, pendingOrders, "$stateLabel ($dateRangeLabel)")
                    onToast(if (ok) (if (isHi) "लंबित भुगतान CSV तैयार है" else "Pending Payments CSV ready") else exportFail)
                },
                onPdf = {
                    val ok = PlatformUtils.exportTablePdfAndShare(
                        context = context,
                        title = "Pending Payments Report",
                        subtitle = "State: $stateLabel | Dates: $dateRangeLabel",
                        headers = listOf("Order", "Customer", "Phone", "Mode", "Due"),
                        rows = pendingOrders.map {
                            listOf("#${PlatformUtils.shortNumericOrderId(it.orderNumber, it.id)}", it.customerName, it.customerPhone, it.paymentMode, PlatformUtils.formatInr(it.amountCharged))
                        },
                        filePrefix = "magiclock_pending"
                    )
                    onToast(if (ok) (if (isHi) "लंबित भुगतान PDF तैयार है" else "Pending Payments PDF ready") else exportFail)
                }
            )

            if (isDistributor) {
                ReportDownloadRow(
                    title = if (isHi) "डीलर सारांश" else "Dealer Summary",
                    subtitle = if (isHi) "नेटवर्क में ${dealers.size} उप-डीलर" else "${dealers.size} sub-dealers in network",
                    icon = Icons.Rounded.Groups,
                    badgeColor = AccentDeepRed,
                    onCsv = {
                        val ok = PlatformUtils.exportDealerSummaryCsvAndShare(context, allOrders, dealers)
                        onToast(if (ok) (if (isHi) "डीलर सारांश CSV तैयार है" else "Dealer Summary CSV ready") else exportFail)
                    },
                    onPdf = {
                        val grouped = allOrders.groupBy { it.createdBy }
                        val ok = PlatformUtils.exportTablePdfAndShare(
                            context = context,
                            title = "Dealer Network Summary",
                            subtitle = "State: $stateLabel | Dates: $dateRangeLabel",
                            headers = listOf("Dealer", "Code", "City", "Orders", "Revenue"),
                            rows = dealers.map { d ->
                                val list = grouped[d.id].orEmpty()
                                listOf(d.fullName, d.userCode, d.city, list.size.toString(), PlatformUtils.formatInr(list.sumOf { it.amountCharged }))
                            },
                            filePrefix = "magiclock_dealer_summary"
                        )
                        onToast(if (ok) (if (isHi) "डीलर सारांश PDF तैयार है" else "Dealer Summary PDF ready") else exportFail)
                    }
                )
            }

            Spacer(Modifier.height(4.dp))
            ClayPrimaryButton(
                text = s.downloadAllReports,
                icon = Icons.Rounded.FolderZip,
                onClick = {
                    val ok = PlatformUtils.exportAllReportsBatch(
                        context = context,
                        orders = allOrders,
                        dealers = dealers,
                        stateLabel = stateLabel,
                        includeDealers = isDistributor
                    )
                    onToast(
                        if (ok) (if (isHi) "सभी रिपोर्ट डाउनलोड/शेयर के लिए तैयार हैं" else "All reports bundled for download/share")
                        else exportFail
                    )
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
    val palette = ClayTheme.colors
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
                    Text(title, style = MaterialTheme.typography.titleSmall, color = palette.inkPrimary, fontWeight = FontWeight.Bold)
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = palette.inkSecondary)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ClaySecondaryButton(text = "CSV", icon = Icons.Rounded.TableChart, onClick = onCsv)
                ClaySecondaryButton(text = "PDF", icon = Icons.Rounded.PictureAsPdf, contentColor = palette.accentPrimary, onClick = onPdf)
            }
        }
    }
}
