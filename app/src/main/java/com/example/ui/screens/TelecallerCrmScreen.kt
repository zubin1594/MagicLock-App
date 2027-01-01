package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.api.LeadItem
import com.example.data.local.DashboardWidgetIds
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayEmptyStateCard
import com.example.ui.components.ClayFilterChip
import com.example.ui.components.ClayIconBadge
import com.example.ui.components.ClayInputShape
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.ClaySecondaryButton
import com.example.ui.components.ClayStatusPill
import com.example.ui.components.ClayTextField
import com.example.ui.components.ClayTopHeader
import com.example.ui.components.FrostedModalDefaults
import com.example.ui.components.Techy3DBarChartCard
import com.example.ui.components.statusPillColors
import com.example.ui.i18n.AppLocale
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
import java.util.Calendar
import java.util.Locale

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

private val LEAD_FILTERS = listOf("All", "New", "Contacted", "Follow-Up", "Closed Won", "Lost")

private data class TelecallerKpiSpec(
    val id: String,
    val label: String,
    val displayValue: String,
    val icon: ImageVector,
    val badgeBg: Color
)

private fun isNewStatus(raw: String): Boolean =
    raw.equals("New", true) || raw.equals("Unattended", true) || raw.isBlank()

private fun isContactedStatus(raw: String): Boolean =
    raw.equals("Contacted", true) || raw.equals("Attended", true)

private fun isFollowUpStatus(raw: String): Boolean =
    raw.equals("Follow-Up", true) || raw.equals("Follow-up Due", true) ||
        raw.equals("Follow_up_Due", true) || raw.equals("Follow Up", true) || raw.equals("Followup", true)

private fun isClosedWonStatus(raw: String): Boolean =
    raw.equals("Closed Won", true) || raw.equals("Closed_Won", true) ||
        raw.equals("Closed", true) || raw.equals("Won", true)

private fun isLostStatus(raw: String): Boolean =
    raw.equals("Lost", true) || raw.equals("Closed Lost", true) || raw.equals("Closed_Lost", true)

/**
 * Telecaller Meta Ads CRM (role = Telecaller) powered by /b2b_leads.php:
 * - Techy 3D Lead Pipeline Chart (interactive tap tooltips)
 * - Customizable 4–6 KPI Widgets configured from Profile
 * - Direct Call (tel:) & WhatsApp (wa.me) auto-logging right in front of Lead Name
 * - Status, Deal Amount (₹), Follow-up & Notes updates via /b2b_leads.php?action=update_lead_status
 */
@Composable
fun TelecallerCrmScreen(
    uiState: MainUiState,
    followUpsOnly: Boolean,
    onOpenAlerts: () -> Unit,
    onRefreshLeads: () -> Unit,
    onLogInteraction: (leadId: Int, type: String) -> Unit,
    onUpdateLead: (leadId: Int, status: String, nextFollowup: String, notes: String, dealAmount: Double, onDone: () -> Unit) -> Unit
) {
    val context = LocalContext.current
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"
    var selectedFilter by remember(followUpsOnly) {
        mutableStateOf(if (followUpsOnly) "Follow-Up" else "All")
    }
    var searchQuery by remember { mutableStateOf("") }
    var activeLead by remember { mutableStateOf<LeadItem?>(null) }

    val allLeads = uiState.leads
    val totalCount = allLeads.size
    val unattendedCount = allLeads.count { isNewStatus(it.status) }
    val attendedCount = allLeads.count { isContactedStatus(it.status) }
    val followupDueCount = allLeads.count {
        isFollowUpStatus(it.status) ||
            (it.nextFollowupAt.isNotBlank() && !isClosedWonStatus(it.status) && !isLostStatus(it.status))
    }
    val closedCount = allLeads.count { isClosedWonStatus(it.status) }
    val callsLoggedCount = allLeads.sumOf { if (it.callCount > 0) it.callCount else if (it.callAttempted) 1 else 0 }
    val conversionPct = if (totalCount > 0) ((closedCount * 100) / totalCount) else 0

    val allKpis = mapOf(
        DashboardWidgetIds.TOTAL_LEADS to TelecallerKpiSpec(
            id = DashboardWidgetIds.TOTAL_LEADS,
            label = if (isHi) "कुल लीड्स" else "Total Leads",
            displayValue = totalCount.toString(),
            icon = Icons.Rounded.Groups,
            badgeBg = AccentOrange
        ),
        DashboardWidgetIds.UNATTENDED_LEADS to TelecallerKpiSpec(
            id = DashboardWidgetIds.UNATTENDED_LEADS,
            label = if (isHi) "अनदेखी" else "Unattended",
            displayValue = unattendedCount.toString(),
            icon = Icons.Rounded.NotificationsActive,
            badgeBg = ErrorCrimson
        ),
        DashboardWidgetIds.FOLLOWUP_DUE to TelecallerKpiSpec(
            id = DashboardWidgetIds.FOLLOWUP_DUE,
            label = if (isHi) "फ़ॉलो-अप बाकी" else "Follow-up Due",
            displayValue = followupDueCount.toString(),
            icon = Icons.Rounded.Schedule,
            badgeBg = WarmBrassDark
        ),
        DashboardWidgetIds.CLOSED_LEADS to TelecallerKpiSpec(
            id = DashboardWidgetIds.CLOSED_LEADS,
            label = if (isHi) "बंद लीड्स" else "Closed Leads",
            displayValue = closedCount.toString(),
            icon = Icons.Rounded.CheckCircle,
            badgeBg = SuccessGreen
        ),
        DashboardWidgetIds.CALLS_LOGGED to TelecallerKpiSpec(
            id = DashboardWidgetIds.CALLS_LOGGED,
            label = if (isHi) "कॉल लॉग" else "Calls Logged",
            displayValue = callsLoggedCount.toString(),
            icon = Icons.Rounded.PhoneInTalk,
            badgeBg = AccentCrimson
        ),
        DashboardWidgetIds.CONVERSION_RATE to TelecallerKpiSpec(
            id = DashboardWidgetIds.CONVERSION_RATE,
            label = if (isHi) "रूपांतरण" else "Conversion",
            displayValue = "$conversionPct%",
            icon = Icons.Rounded.Percent,
            badgeBg = AccentDeepRed
        )
    )

    val visibleWidgets = uiState.session.telecallerWidgets.mapNotNull { allKpis[it] }

    val funnelSeries = remember(totalCount, unattendedCount, attendedCount, followupDueCount, closedCount, isHi) {
        if (totalCount == 0) emptyList()
        else listOf(
            (if (isHi) "नई" else "New") to unattendedCount.toFloat(),
            (if (isHi) "संपर्कित" else "Attended") to attendedCount.toFloat(),
            (if (isHi) "फ़ॉलो-अप" else "Follow-up") to followupDueCount.toFloat(),
            (if (isHi) "बंद" else "Closed") to closedCount.toFloat()
        )
    }

    val filteredLeads = remember(allLeads, selectedFilter, searchQuery, followUpsOnly) {
        allLeads.filter { lead ->
            val matchesFilter = when (selectedFilter) {
                "All" -> true
                "New" -> isNewStatus(lead.status)
                "Contacted" -> isContactedStatus(lead.status)
                "Follow-Up" -> isFollowUpStatus(lead.status) ||
                    (lead.nextFollowupAt.isNotBlank() && !isClosedWonStatus(lead.status) && !isLostStatus(lead.status))
                "Closed Won" -> isClosedWonStatus(lead.status)
                "Lost" -> isLostStatus(lead.status)
                else -> lead.status.equals(selectedFilter, true)
            }
            val q = searchQuery.trim().lowercase(Locale.US)
            val matchesSearch = q.isEmpty() ||
                lead.name.lowercase(Locale.US).contains(q) ||
                lead.phone.contains(q) ||
                lead.city.lowercase(Locale.US).contains(q) ||
                lead.state.lowercase(Locale.US).contains(q) ||
                lead.adCampaign.lowercase(Locale.US).contains(q)
            matchesFilter && matchesSearch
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
                    title = if (followUpsOnly) s.followUpsTitle else s.metaAdsCrmTitle,
                    subtitle = "${uiState.user?.fullName ?: s.roleTelecaller} · ${s.roleTelecaller}",
                    unreadCount = uiState.unreadBroadcastCount,
                    onBellClick = onOpenAlerts
                )
            }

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
                            Text(
                                text = s.retry,
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.accentPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable(onClick = onRefreshLeads)
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Techy 3D Lead Pipeline Chart
            if (!followUpsOnly) {
                item {
                    Techy3DBarChartCard(
                        title = if (isHi) "3D Meta Ads लीड फ़नल" else "3D Meta Ads Lead Funnel",
                        subtitle = if (isHi) "लाइव पाइपलाइन वितरण · देखने के लिए बार टैप करें" else "Live pipeline distribution · tap bars to inspect",
                        headlineMetric = if (isHi) "$conversionPct% बंद" else "$conversionPct% Closed",
                        series = funnelSeries,
                        valueFormatter = { if (isHi) "${it.toInt()} लीड्स" else "${it.toInt()} leads" },
                        emptyMessage = if (isHi) "अभी तक कोई लीड असाइन नहीं की गई है" else "No leads assigned yet",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    )
                }
            }

            // Customizable 4–6 Telecaller KPI Widgets
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    visibleWidgets.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { spec ->
                                TelecallerKpiTile(
                                    label = spec.label,
                                    value = spec.displayValue,
                                    icon = spec.icon,
                                    badgeBg = spec.badgeBg,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            // Search Input
            item {
                ClayTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = "",
                    placeholder = if (isHi) "लीड नाम, फ़ोन, शहर या Meta Ad खोजें..." else "Search lead name, phone, city, or Meta Ad...",
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = palette.inkMuted
                        )
                    },
                    modifier = Modifier.padding(horizontal = 20.dp),
                    testTag = "crm_search_input"
                )
            }

            // Filter Chips: All, Unattended, Attended, Follow-up Due, Closed
            if (!followUpsOnly) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LEAD_FILTERS.forEach { filter ->
                            val filterLabel = when (filter) {
                                "All" -> s.categoryAll
                                "New" -> s.statusNew
                                "Contacted" -> s.statusContacted
                                "Follow-Up" -> s.statusFollowUp
                                "Closed Won" -> s.statusClosedWon
                                "Lost" -> s.statusLost
                                else -> filter
                            }
                            ClayFilterChip(
                                label = filterLabel,
                                selected = selectedFilter == filter,
                                onClick = { selectedFilter = filter },
                                testTag = "crm_filter_${filter.lowercase().replace(" ", "_")}"
                            )
                        }
                    }
                }
            }

            // Lead Cards List
            if (filteredLeads.isEmpty()) {
                item {
                    ClayEmptyStateCard(
                        icon = Icons.Rounded.PhoneInTalk,
                        title = if (followUpsOnly) {
                            if (isHi) "कोई फ़ॉलो-अप बाकी नहीं" else "No follow-ups due"
                        } else {
                            if (isHi) "अभी तक कोई लीड असाइन नहीं है" else "No leads assigned yet"
                        },
                        subtitle = if (isHi) "जैसे ही आपको नई लीड्स असाइन होंगी, वे यहाँ दिखाई देंगी।" else "Assigned leads matching this filter will appear here automatically.",
                        actionText = if (isHi) "लीड्स रिफ़्रेश करें" else "Refresh Leads",
                        onAction = onRefreshLeads,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            } else {
                itemsIndexed(filteredLeads, key = { idx, lead -> "lead_${idx}_${lead.id}" }) { _, lead ->
                    LeadClayCard(
                        lead = lead,
                        onCallClick = {
                            onLogInteraction(lead.id, "call_attempted")
                            PlatformUtils.openDialer(context, lead.phone)
                        },
                        onWhatsAppClick = {
                            onLogInteraction(lead.id, "whatsapp_sent")
                            PlatformUtils.openWhatsApp(
                                context = context,
                                phone = lead.phone,
                                message = "Hello ${lead.name}, thank you for enquiring about Magic Lock smart security locks! How can we assist you today?"
                            )
                        },
                        onOpenSummary = { activeLead = lead },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    )
                }
            }
        }
    }

    // Follow-up Summary Bottom Sheet
    val selectedLead = activeLead?.let { current ->
        uiState.leads.find { it.id == current.id } ?: current
    }
    if (selectedLead != null) {
        LeadFollowupSummarySheet(
            lead = selectedLead,
            isLoading = uiState.isLoading,
            onDismiss = { activeLead = null },
            onQuickCall = {
                onLogInteraction(selectedLead.id, "call_attempted")
                PlatformUtils.openDialer(context, selectedLead.phone)
            },
            onQuickWhatsApp = {
                onLogInteraction(selectedLead.id, "whatsapp_sent")
                PlatformUtils.openWhatsApp(
                    context = context,
                    phone = selectedLead.phone,
                    message = "Hello ${selectedLead.name}, following up from Magic Lock (magiclockdc.com) regarding your enquiry."
                )
            },
            onSaveUpdate = { status, nextFollowup, notes, dealAmount ->
                onUpdateLead(selectedLead.id, status, nextFollowup, notes, dealAmount) {
                    activeLead = null
                }
            }
        )
    }
}

@Composable
private fun TelecallerKpiTile(
    label: String,
    value: String,
    icon: ImageVector,
    badgeBg: Color,
    modifier: Modifier = Modifier
) {
    val palette = ClayTheme.colors
    ClayCard(
        elevation = 10.dp,
        contentPadding = PaddingValues(14.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = value,
                    style = KpiNumberStyle,
                    color = palette.accentPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            ClayIconBadge(
                icon = icon,
                backgroundColor = badgeBg,
                iconTint = Color.White,
                size = 38.dp
            )
        }
    }
}

@Composable
private fun LeadClayCard(
    lead: LeadItem,
    onCallClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    onOpenSummary: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"
    val (pillBg, pillFg) = statusPillColors(lead.status)
    val localizedLeadStatus = when {
        lead.status.equals("Unattended", true) -> if (isHi) "अनदेखी" else "Unattended"
        lead.status.equals("Attended", true) -> if (isHi) "संपर्कित" else "Attended"
        lead.status.equals("Follow-up Due", true) || lead.status.equals("Follow_up_Due", true) ->
            if (isHi) "फ़ॉलो-अप बाकी" else "Follow-up Due"
        lead.status.equals("Closed", true) -> if (isHi) "बंद" else "Closed"
        else -> lead.status
    }

    ClayCard(
        elevation = 12.dp,
        contentPadding = PaddingValues(16.dp),
        onClick = onOpenSummary,
        testTag = "lead_card_${lead.id}",
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lead.name.ifBlank { if (isHi) "अनाम लीड" else "Unnamed Lead" },
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.inkPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = lead.phone,
                    style = MonoCodeStyle,
                    color = palette.accentPrimary
                )
            }

            Spacer(Modifier.width(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(palette.accentSoftBg)
                        .clickable(onClick = onCallClick)
                        .testTag("lead_call_${lead.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = "${s.callAction} ${lead.name}",
                        tint = palette.accentPrimary,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(palette.whatsAppBg)
                        .clickable(onClick = onWhatsAppClick)
                        .testTag("lead_whatsapp_${lead.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Chat,
                        contentDescription = "${s.whatsappAction} ${lead.name}",
                        tint = palette.whatsAppText,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = palette.inkMuted,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    text = listOf(lead.city, lead.state).filter { it.isNotBlank() }.joinToString(", ").ifBlank { if (isHi) "भारत" else "India" },
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            ClayStatusPill(
                text = localizedLeadStatus,
                backgroundColor = pillBg,
                contentColor = pillFg
            )
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = ClayInputShape,
                color = palette.inputSurface
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Campaign,
                        contentDescription = null,
                        tint = palette.accentPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = lead.adCampaign.ifBlank { lead.sourceTag.ifBlank { "Meta Ads" } },
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accentPrimary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (lead.nextFollowupAt.isNotBlank()) {
                Text(
                    text = if (isHi) "अगला: ${lead.nextFollowupAt}" else "Next: ${lead.nextFollowupAt}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accentBrass,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LeadFollowupSummarySheet(
    lead: LeadItem,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onQuickCall: () -> Unit,
    onQuickWhatsApp: () -> Unit,
    onSaveUpdate: (status: String, nextFollowup: String, notes: String, dealAmount: Double) -> Unit
) {
    val context = LocalContext.current
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var status by remember(lead.id, lead.status) {
        mutableStateOf(
            when {
                isNewStatus(lead.status) -> "New"
                isContactedStatus(lead.status) -> "Contacted"
                isFollowUpStatus(lead.status) -> "Follow-Up"
                isClosedWonStatus(lead.status) -> "Closed Won"
                isLostStatus(lead.status) -> "Lost"
                else -> lead.status
            }
        )
    }
    var dealAmountInput by remember(lead.id, lead.dealAmount) {
        mutableStateOf(if (lead.dealAmount > 0.0) lead.dealAmount.toLong().toString() else "")
    }
    var nextFollowup by remember(lead.id, lead.nextFollowupAt) { mutableStateOf(lead.nextFollowupAt) }
    var notes by remember(lead.id, lead.notes) { mutableStateOf(lead.notes) }

    fun localizeStatus(raw: String): String = when {
        isNewStatus(raw) -> s.statusNew
        isContactedStatus(raw) -> s.statusContacted
        isFollowUpStatus(raw) -> s.statusFollowUp
        isClosedWonStatus(raw) -> s.statusClosedWon
        isLostStatus(raw) -> s.statusLost
        else -> raw
    }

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
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = lead.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${lead.phone} · ${lead.city.ifBlank { if (isHi) "भारत" else "India" }}",
                        style = MonoCodeStyle,
                        color = palette.inkSecondary
                    )
                }
                ClayStatusPill(
                    text = localizeStatus(status),
                    backgroundColor = statusPillColors(status).first,
                    contentColor = statusPillColors(status).second
                )
            }

            ClayCard(elevation = 8.dp, contentPadding = PaddingValues(16.dp)) {
                Text(
                    text = if (isHi) "संपर्क सारांश" else "Interaction Summary",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.inkPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (isHi) "कॉल प्रयास" else "Call Attempted", style = MaterialTheme.typography.labelMedium, color = palette.inkSecondary)
                        Text(
                            text = if (lead.callAttempted) {
                                if (isHi) "हाँ · ${lead.callCount.coerceAtLeast(1)}x (${lead.lastCallAt.ifBlank { "लॉग" }})"
                                else "Yes · ${lead.callCount.coerceAtLeast(1)}x (${lead.lastCallAt.ifBlank { "Logged" }})"
                            } else {
                                if (isHi) "अभी तक कोई कॉल नहीं" else "No calls yet"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (lead.callAttempted) palette.successText else palette.inkMuted,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    ClayStatusPill(
                        text = if (lead.callAttempted) s.yesLabel else s.noLabel,
                        backgroundColor = if (lead.callAttempted) palette.successPillBg else palette.warningPillBg,
                        contentColor = if (lead.callAttempted) palette.successPillFg else palette.warningPillFg
                    )
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = palette.divider)
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (isHi) "WhatsApp भेजा गया" else "WhatsApp Sent", style = MaterialTheme.typography.labelMedium, color = palette.inkSecondary)
                        Text(
                            text = if (lead.whatsappSent) {
                                if (isHi) "हाँ · ${lead.lastWhatsappAt.ifBlank { "लॉग" }}"
                                else "Yes · ${lead.lastWhatsappAt.ifBlank { "Logged" }}"
                            } else {
                                if (isHi) "अभी तक नहीं भेजा गया" else "Not sent yet"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (lead.whatsappSent) palette.whatsAppText else palette.inkMuted,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    ClayStatusPill(
                        text = if (lead.whatsappSent) s.yesLabel else s.noLabel,
                        backgroundColor = if (lead.whatsappSent) palette.successPillBg else palette.warningPillBg,
                        contentColor = if (lead.whatsappSent) palette.successPillFg else palette.warningPillFg
                    )
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ClayPrimaryButton(
                        text = if (isHi) "अभी कॉल करें" else "Call Now",
                        icon = Icons.Rounded.Call,
                        onClick = onQuickCall,
                        modifier = Modifier.weight(1f),
                        testTag = "sheet_call_button"
                    )
                    ClaySecondaryButton(
                        text = s.whatsappAction,
                        icon = Icons.Rounded.Chat,
                        contentColor = palette.whatsAppText,
                        onClick = onQuickWhatsApp,
                        modifier = Modifier.weight(1f),
                        testTag = "sheet_whatsapp_button"
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = s.updateLeadStatusTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.inkPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("New", "Contacted", "Follow-Up", "Closed Won", "Lost").forEach { option ->
                        ClayFilterChip(
                            label = localizeStatus(option),
                            selected = status.equals(option, true),
                            onClick = { status = option }
                        )
                    }
                }
            }

            ClayTextField(
                value = dealAmountInput,
                onValueChange = { dealAmountInput = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = s.dealAmountInputLabel,
                placeholder = "0",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                testTag = "crm_deal_amount_input"
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isHi) "अगली फ़ॉलो-अप दिनांक और समय" else "Next Follow-up Date & Time",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.inkPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                ClaySecondaryButton(
                    text = nextFollowup.ifBlank { if (isHi) "फ़ॉलो-अप दिनांक और समय चुनें" else "Pick Follow-up Date & Time" },
                    icon = Icons.Rounded.Event,
                    onClick = {
                        val cal = Calendar.getInstance()
                        DatePickerDialog(
                            context,
                            { _, y, m, d ->
                                TimePickerDialog(
                                    context,
                                    { _, hh, mm ->
                                        nextFollowup = String.format(
                                            Locale.US,
                                            "%04d-%02d-%02d %02d:%02d",
                                            y, m + 1, d, hh, mm
                                        )
                                    },
                                    cal.get(Calendar.HOUR_OF_DAY),
                                    cal.get(Calendar.MINUTE),
                                    false
                                ).show()
                            },
                            cal.get(Calendar.YEAR),
                            cal.get(Calendar.MONTH),
                            cal.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "followup_datetime_picker"
                )
            }

            ClayTextField(
                value = notes,
                onValueChange = { notes = it },
                label = if (isHi) "फ़ॉलो-अप नोट्स" else "Follow-up Notes",
                placeholder = if (isHi) "ग्राहक की आवश्यकता, लॉक मॉडल रुचि, कॉलबैक नोट्स..." else "Customer requirement, lock model interest, callback notes...",
                singleLine = false,
                maxLines = 4,
                testTag = "followup_notes_input"
            )

            ClayPrimaryButton(
                text = if (isHi) "लीड अपडेट सहेजें" else "Save Lead Update",
                isLoading = isLoading,
                onClick = {
                    val parsedDeal = dealAmountInput.trim().toDoubleOrNull() ?: 0.0
                    onSaveUpdate(status, nextFollowup, notes, parsedDeal)
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "save_followup_button"
            )

            if (lead.timeline.isNotEmpty()) {
                ClayCard(elevation = 6.dp, contentPadding = PaddingValues(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = palette.accentPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isHi) "गतिविधि टाइमलाइन" else "Activity Timeline",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.inkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    lead.timeline.forEachIndexed { idx, event ->
                        if (idx > 0) {
                            Spacer(Modifier.height(8.dp))
                            HorizontalDivider(color = palette.divider)
                            Spacer(Modifier.height(8.dp))
                        }
                        Text(
                            text = event.summary.ifBlank { event.eventType },
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkPrimary,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = listOf(event.actorName, event.createdAt).filter { it.isNotBlank() }.joinToString(" · "),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.inkMuted
                        )
                    }
                }
            }
        }
    }
}
