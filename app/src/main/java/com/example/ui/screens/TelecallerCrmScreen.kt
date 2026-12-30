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
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.api.LeadItem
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
import com.example.ui.components.statusPillColors
import com.example.ui.state.MainUiState
import com.example.ui.theme.ClayCanvas
import com.example.ui.theme.ClayInputSurface
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.KpiNumberStyle
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.OnSuccessContainer
import com.example.ui.theme.OnWarningContainer
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SoftBlueTint
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarmBrass
import com.example.ui.theme.WarmBrassDark
import com.example.ui.theme.WarningContainer
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppSoft
import com.example.util.PlatformUtils
import java.util.Calendar
import java.util.Locale

private val LEAD_FILTERS = listOf("All", "Unattended", "Attended", "Follow-up Due", "Closed")

/**
 * Telecaller Meta Ads CRM (role = Telecaller).
 * Supports both Leads tab (all filters + search) and Follow-ups tab (defaulting to Follow-up Due queue).
 */
@Composable
fun TelecallerCrmScreen(
    uiState: MainUiState,
    followUpsOnly: Boolean,
    onOpenAlerts: () -> Unit,
    onRefreshLeads: () -> Unit,
    onLogInteraction: (leadId: Int, type: String) -> Unit,
    onUpdateLead: (leadId: Int, status: String, nextFollowup: String, notes: String, onDone: () -> Unit) -> Unit
) {
    val context = LocalContext.current
    var selectedFilter by remember(followUpsOnly) {
        mutableStateOf(if (followUpsOnly) "Follow-up Due" else "All")
    }
    var searchQuery by remember { mutableStateOf("") }
    var activeLead by remember { mutableStateOf<LeadItem?>(null) }

    val allLeads = uiState.leads
    val totalCount = allLeads.size
    val unattendedCount = allLeads.count { it.status.equals("Unattended", true) }
    val followupDueCount = allLeads.count {
        it.status.equals("Follow-up Due", true) || it.status.equals("Follow_up_Due", true) ||
            (it.nextFollowupAt.isNotBlank() && !it.status.equals("Closed", true))
    }
    val closedCount = allLeads.count { it.status.equals("Closed", true) }

    val filteredLeads = remember(allLeads, selectedFilter, searchQuery, followUpsOnly) {
        allLeads.filter { lead ->
            val matchesFilter = when (selectedFilter) {
                "All" -> true
                "Follow-up Due" -> lead.status.equals("Follow-up Due", true) ||
                    lead.status.equals("Follow_up_Due", true) ||
                    (lead.nextFollowupAt.isNotBlank() && !lead.status.equals("Closed", true))
                else -> lead.status.equals(selectedFilter, true)
            }
            val q = searchQuery.trim().lowercase(Locale.US)
            val matchesSearch = q.isEmpty() ||
                lead.name.lowercase(Locale.US).contains(q) ||
                lead.phone.contains(q) ||
                lead.city.lowercase(Locale.US).contains(q) ||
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
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ClayTopHeader(
                    title = if (followUpsOnly) "Follow-up Queue" else "Meta Ads CRM",
                    subtitle = "${uiState.user?.fullName ?: "Telecaller"} · Telecaller",
                    unreadCount = uiState.unreadBroadcastCount,
                    onBellClick = onOpenAlerts
                )
            }

            if (!uiState.dataError.isNullOrBlank()) {
                item {
                    Surface(
                        shape = ClayInputShape,
                        color = ErrorContainer,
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
                                color = ErrorCrimson,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Retry",
                                style = MaterialTheme.typography.labelMedium,
                                color = RoyalNavy,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable(onClick = onRefreshLeads)
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // 4 Telecaller KPIs: Total, Unattended, Follow-up Due, Closed
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TelecallerKpiTile(
                            label = "Total Leads",
                            count = totalCount,
                            icon = Icons.Rounded.Groups,
                            badgeBg = RoyalNavy,
                            modifier = Modifier.weight(1f)
                        )
                        TelecallerKpiTile(
                            label = "Unattended",
                            count = unattendedCount,
                            icon = Icons.Rounded.NotificationsActive,
                            badgeBg = ErrorCrimson,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TelecallerKpiTile(
                            label = "Follow-up Due",
                            count = followupDueCount,
                            icon = Icons.Rounded.Schedule,
                            badgeBg = WarmBrassDark,
                            modifier = Modifier.weight(1f)
                        )
                        TelecallerKpiTile(
                            label = "Closed",
                            count = closedCount,
                            icon = Icons.Rounded.CheckCircle,
                            badgeBg = SuccessGreen,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Search Input
            item {
                ClayTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = "",
                    placeholder = "Search lead name, phone, city, or Meta Ad...",
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = InkMuted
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
                            ClayFilterChip(
                                label = filter,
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
                        title = if (followUpsOnly) "No follow-ups due" else "No Meta Ads leads found",
                        subtitle = "Live leads from /leads.php matching this filter will appear here.",
                        actionText = "Refresh Leads",
                        onAction = onRefreshLeads,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            } else {
                items(filteredLeads, key = { it.id }) { lead ->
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
            onSaveUpdate = { status, nextFollowup, notes ->
                onUpdateLead(selectedLead.id, status, nextFollowup, notes) {
                    activeLead = null
                }
            }
        )
    }
}

@Composable
private fun TelecallerKpiTile(
    label: String,
    count: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    badgeBg: Color,
    modifier: Modifier = Modifier
) {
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
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = count.toString(),
                    style = KpiNumberStyle,
                    color = RoyalNavy,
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

/**
 * Lead Card with direct Call (tel:) and WhatsApp (wa.me) buttons right in front of the name,
 * Meta Ad tag, Phone, City, and Status pill.
 */
@Composable
private fun LeadClayCard(
    lead: LeadItem,
    onCallClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    onOpenSummary: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (pillBg, pillFg) = statusPillColors(lead.status)

    ClayCard(
        elevation = 12.dp,
        contentPadding = PaddingValues(16.dp),
        onClick = onOpenSummary,
        testTag = "lead_card_${lead.id}",
        modifier = modifier
    ) {
        // Top Row: Name + Direct Call & WhatsApp buttons right in front of the name
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lead.name.ifBlank { "Unnamed Lead" },
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = lead.phone,
                    style = MonoCodeStyle,
                    color = RoyalNavy
                )
            }

            Spacer(Modifier.width(8.dp))

            // Direct Call & WhatsApp buttons (>= 48dp touch target) right beside the lead name
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(SoftBlueTint)
                        .clickable(onClick = onCallClick)
                        .testTag("lead_call_${lead.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = "Call ${lead.name}",
                        tint = RoyalNavy,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(WhatsAppSoft)
                        .clickable(onClick = onWhatsAppClick)
                        .testTag("lead_whatsapp_${lead.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Chat,
                        contentDescription = "WhatsApp ${lead.name}",
                        tint = WhatsAppGreen,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // City + Meta Ad Tag + Status Pill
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
                    tint = InkMuted,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    text = listOf(lead.city, lead.state).filter { it.isNotBlank() }.joinToString(", ").ifBlank { "India" },
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            ClayStatusPill(
                text = lead.status,
                backgroundColor = pillBg,
                contentColor = pillFg
            )
        }

        Spacer(Modifier.height(8.dp))

        // Meta Ad Tag & Interaction Telemetry Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = ClayInputShape,
                color = ClayInputSurface
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Campaign,
                        contentDescription = null,
                        tint = DeepTeal,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = lead.adCampaign.ifBlank { lead.sourceTag.ifBlank { "Meta Ads" } },
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepTeal,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (lead.nextFollowupAt.isNotBlank()) {
                Text(
                    text = "Next: ${lead.nextFollowupAt}",
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmBrassDark,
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
    onSaveUpdate: (status: String, nextFollowup: String, notes: String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var status by remember(lead.id, lead.status) { mutableStateOf(lead.status) }
    var nextFollowup by remember(lead.id, lead.nextFollowupAt) { mutableStateOf(lead.nextFollowupAt) }
    var notes by remember(lead.id, lead.notes) { mutableStateOf(lead.notes) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ClayCanvas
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
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = lead.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${lead.phone} · ${lead.city.ifBlank { "India" }}",
                        style = MonoCodeStyle,
                        color = InkSecondary
                    )
                }
                ClayStatusPill(
                    text = status,
                    backgroundColor = statusPillColors(status).first,
                    contentColor = statusPillColors(status).second
                )
            }

            // Call & WhatsApp Interaction Status Summary
            ClayCard(elevation = 8.dp, contentPadding = PaddingValues(16.dp)) {
                Text(
                    text = "Interaction Summary",
                    style = MaterialTheme.typography.titleSmall,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Call Attempted", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                        Text(
                            text = if (lead.callAttempted) {
                                "Yes · ${lead.callCount.coerceAtLeast(1)}x (${lead.lastCallAt.ifBlank { "Logged" }})"
                            } else "No calls yet",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (lead.callAttempted) SuccessGreen else InkMuted,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    ClayStatusPill(
                        text = if (lead.callAttempted) "Yes" else "No",
                        backgroundColor = if (lead.callAttempted) SuccessContainer else WarningContainer,
                        contentColor = if (lead.callAttempted) OnSuccessContainer else OnWarningContainer
                    )
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = ClayInputSurface)
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("WhatsApp Sent", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                        Text(
                            text = if (lead.whatsappSent) {
                                "Yes · ${lead.lastWhatsappAt.ifBlank { "Logged" }}"
                            } else "Not sent yet",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (lead.whatsappSent) WhatsAppGreen else InkMuted,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    ClayStatusPill(
                        text = if (lead.whatsappSent) "Yes" else "No",
                        backgroundColor = if (lead.whatsappSent) SuccessContainer else WarningContainer,
                        contentColor = if (lead.whatsappSent) OnSuccessContainer else OnWarningContainer
                    )
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ClayPrimaryButton(
                        text = "Call Now",
                        icon = Icons.Rounded.Call,
                        onClick = onQuickCall,
                        modifier = Modifier.weight(1f),
                        testTag = "sheet_call_button"
                    )
                    ClaySecondaryButton(
                        text = "WhatsApp",
                        icon = Icons.Rounded.Chat,
                        contentColor = WhatsAppGreen,
                        onClick = onQuickWhatsApp,
                        modifier = Modifier.weight(1f),
                        testTag = "sheet_whatsapp_button"
                    )
                }
            }

            // Status Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Update Lead Status",
                    style = MaterialTheme.typography.labelLarge,
                    color = InkPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Unattended", "Attended", "Follow-up Due", "Closed").forEach { option ->
                        ClayFilterChip(
                            label = option,
                            selected = status.equals(option, true),
                            onClick = { status = option }
                        )
                    }
                }
            }

            // Next Follow-up Date & Time Picker
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Next Follow-up Date & Time",
                    style = MaterialTheme.typography.labelLarge,
                    color = InkPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                ClaySecondaryButton(
                    text = nextFollowup.ifBlank { "Pick Follow-up Date & Time" },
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

            // Notes
            ClayTextField(
                value = notes,
                onValueChange = { notes = it },
                label = "Follow-up Notes",
                placeholder = "Customer requirement, lock model interest, callback notes...",
                singleLine = false,
                maxLines = 4,
                testTag = "followup_notes_input"
            )

            ClayPrimaryButton(
                text = "Save Follow-up Update",
                isLoading = isLoading,
                onClick = { onSaveUpdate(status, nextFollowup, notes) },
                modifier = Modifier.fillMaxWidth(),
                testTag = "save_followup_button"
            )

            // Timeline
            if (lead.timeline.isNotEmpty()) {
                ClayCard(elevation = 6.dp, contentPadding = PaddingValues(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = RoyalNavy,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Activity Timeline",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    lead.timeline.forEachIndexed { idx, event ->
                        if (idx > 0) {
                            Spacer(Modifier.height(8.dp))
                            HorizontalDivider(color = ClayInputSurface)
                            Spacer(Modifier.height(8.dp))
                        }
                        Text(
                            text = event.summary.ifBlank { event.eventType },
                            style = MaterialTheme.typography.bodySmall,
                            color = InkPrimary,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = listOf(event.actorName, event.createdAt).filter { it.isNotBlank() }.joinToString(" · "),
                            style = MaterialTheme.typography.labelSmall,
                            color = InkMuted
                        )
                    }
                }
            }
        }
    }
}
