package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.api.B2bLeadItem
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayCircleIconButton
import com.example.ui.components.ClayHeroShape
import com.example.ui.components.ClayPillShape
import com.example.ui.components.ColorCodedCrmLeadCard
import com.example.ui.components.DueTodayFollowupsSection
import com.example.ui.components.LeadCardDisplayModel
import com.example.ui.i18n.AppLocale
import com.example.ui.state.MainUiState
import com.example.ui.theme.BrandBrightTeal
import com.example.ui.theme.BrandDeepTeal
import com.example.ui.theme.ClayTheme
import com.example.util.LeadTimeUtils
import com.example.util.PlatformUtils

/**
 * Telecaller Dashboard / Assigned B2B Leads Screen.
 * - Highlights "Follow-ups Due Today" (today + overdue in IST) in a prominent Red Card at the top
 * - Displays all timestamps strictly in IST
 * - Displays Phone Number + compact Call & WhatsApp buttons on every card
 * - Uses full-card color tints (Green / Red / Amber) with dark high-contrast text
 * - Opens standalone full-screen LeadDetailScreen instead of a modal popup
 */
@Composable
fun B2bLeadsScreen(
    uiState: MainUiState,
    onOpenAlerts: () -> Unit,
    onRefresh: () -> Unit,
    onOpenLeadDetail: (leadId: Int) -> Unit,
    onLogInteraction: (leadId: Int, type: String) -> Unit,
    onBack: (() -> Unit)? = null
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    val palette = ClayTheme.colors
    val s = AppLocale.strings
    var statusFilter by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        if (uiState.b2bLeads.isEmpty() && !uiState.isLoadingB2bLeads) {
            onRefresh()
        }
    }

    val statusTabs = listOf("All", "New", "Contacted", "Follow-Up", "Closed Won", "Lost")

    val allDisplayLeads = remember(uiState.b2bLeads, uiState.leads) {
        val crmById = uiState.leads.associateBy { it.id }
        uiState.b2bLeads.map { b2b ->
            val crm = crmById[b2b.id]
            b2b.toDisplayModel(
                callCount = crm?.callCount ?: 0,
                whatsappCount = crm?.whatsappCount ?: 0
            )
        }
    }

    // Automatically detect leads due today or overdue in IST (excluding Closed Won / Lost)
    val dueTodayLeads = remember(allDisplayLeads) {
        allDisplayLeads.filter { lead ->
            val st = lead.status.lowercase()
            st != "closed won" && st != "lost" &&
                LeadTimeUtils.isFollowupDueTodayOrOverdueIst(lead.nextFollowupRaw)
        }
    }

    val filtered = remember(allDisplayLeads, statusFilter, searchQuery) {
        val q = searchQuery.trim().lowercase()
        allDisplayLeads.filter { lead ->
            val statusOk = statusFilter == "All" || lead.status.equals(statusFilter, ignoreCase = true)
            val queryOk = q.isEmpty() ||
                lead.name.lowercase().contains(q) ||
                lead.phone.lowercase().contains(q) ||
                lead.location.lowercase().contains(q) ||
                lead.code.lowercase().contains(q) ||
                lead.subtitle.lowercase().contains(q)
            statusOk && queryOk
        }
    }

    val totalAssigned = uiState.b2bLeads.size
    val totalClosedWon = uiState.b2bLeads.count { it.normalizedStatus.equals("Closed Won", true) }
    val totalDealValue = uiState.b2bLeads
        .filter { it.normalizedStatus.equals("Closed Won", true) || it.displayDealAmount > 0.0 }
        .sumOf { it.displayDealAmount }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 126.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (onBack != null) {
                            ClayCircleIconButton(
                                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = s.back,
                                onClick = onBack,
                                modifier = Modifier.testTag("b2b_back_btn")
                            )
                        }
                        Column {
                            Text(
                                text = s.navMyB2bLeads,
                                style = MaterialTheme.typography.headlineMedium,
                                color = palette.inkPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Assigned B2B Prospects • All Times in IST",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkMuted
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ClayCircleIconButton(
                            icon = Icons.Rounded.Refresh,
                            contentDescription = "Refresh leads",
                            onClick = onRefresh,
                            modifier = Modifier.testTag("b2b_refresh_btn")
                        )
                        ClayCircleIconButton(
                            icon = Icons.Rounded.Notifications,
                            contentDescription = "Alerts",
                            onClick = onOpenAlerts,
                            badgeCount = uiState.unreadBroadcastCount,
                            modifier = Modifier.testTag("b2b_alerts_btn")
                        )
                    }
                }
            }

            // Prominent Red Card: Follow-ups Due Today (IST) at very top of Dashboard
            if (dueTodayLeads.isNotEmpty()) {
                item {
                    DueTodayFollowupsSection(
                        dueLeads = dueTodayLeads,
                        onOpenLeadDetail = onOpenLeadDetail,
                        onCallLogged = { id -> onLogInteraction(id, "call_attempted") },
                        onWhatsAppLogged = { id -> onLogInteraction(id, "whatsapp_sent") }
                    )
                }
            }

            // Brand Orange-to-Dark-Red KPI Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(ClayHeroShape)
                        .background(
                            Brush.linearGradient(
                                listOf(BrandBrightTeal, BrandDeepTeal, Color(0xFF7F1010))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "MY ASSIGNED B2B PIPELINE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = PlatformUtils.formatInr(totalDealValue),
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.18f),
                                shape = ClayPillShape
                            ) {
                                Text(
                                    text = "$totalAssigned Leads",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            B2bBannerMetric(
                                label = "Due Today",
                                value = "${dueTodayLeads.size}",
                                modifier = Modifier.weight(1f)
                            )
                            B2bBannerMetric(
                                label = "Pending / New",
                                value = "${uiState.b2bLeads.count { it.normalizedStatus == "New" }}",
                                modifier = Modifier.weight(1f)
                            )
                            B2bBannerMetric(
                                label = "Closed Won",
                                value = "$totalClosedWon",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Search Field
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search name, phone, city, state or code...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search leads",
                            tint = palette.inkMuted
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandDeepTeal,
                        unfocusedBorderColor = palette.frameBorder,
                        focusedContainerColor = palette.surfaceGlass,
                        unfocusedContainerColor = palette.surfaceGlass
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("b2b_search_input")
                )
            }

            // Status Filter Chips
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(statusTabs) { st ->
                        val selected = statusFilter == st
                        Surface(
                            onClick = { statusFilter = st },
                            shape = ClayPillShape,
                            color = if (selected) BrandDeepTeal else palette.surfaceGlass,
                            border = BorderStroke(
                                1.dp,
                                if (selected) BrandDeepTeal else palette.frameBorder
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("b2b_filter_${st.lowercase().replace(" ", "_")}")
                        ) {
                            Text(
                                text = st,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else palette.inkPrimary,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            // Loading / Empty / List
            if (uiState.isLoadingB2bLeads && uiState.b2bLeads.isEmpty()) {
                item {
                    ClayCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(color = BrandDeepTeal, strokeWidth = 3.dp)
                            Spacer(modifier = Modifier.size(12.dp))
                            Text(
                                text = "Loading assigned B2B leads...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.inkSecondary
                            )
                        }
                    }
                }
            } else if (filtered.isEmpty()) {
                item {
                    ClayCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkOutline,
                                contentDescription = null,
                                tint = BrandDeepTeal,
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = if (uiState.b2bLeads.isEmpty()) "No leads assigned yet" else "No matching leads found",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.inkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = uiState.dataError ?: "Pull or tap Refresh to fetch your assigned B2B prospects.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkMuted
                            )
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { lead ->
                    ColorCodedCrmLeadCard(
                        lead = lead,
                        onOpenDetail = { onOpenLeadDetail(lead.id) },
                        onCallLogged = { onLogInteraction(lead.id, "call_attempted") },
                        onWhatsAppLogged = { onLogInteraction(lead.id, "whatsapp_sent") }
                    )
                }
            }
        }
    }
}

@Composable
private fun B2bBannerMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Color.White.copy(alpha = 0.16f),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun B2bLeadItem.toDisplayModel(
    callCount: Int,
    whatsappCount: Int
): LeadCardDisplayModel {
    val loc = listOf(city.orEmpty(), displayState)
        .filter { it.isNotBlank() }
        .distinct()
        .joinToString(", ")
    val sub = listOf(companyName.orEmpty(), displayRoutingLabel, displayBudgetSlab)
        .filter { it.isNotBlank() }
        .joinToString(" • ")
    return LeadCardDisplayModel(
        id = id,
        code = displayCode,
        name = displayName,
        phone = displayPhone,
        location = loc,
        subtitle = sub,
        status = normalizedStatus,
        priority = normalizedPriority,
        dealAmount = displayDealAmount,
        createdAtRaw = displayDateTime,
        nextFollowupRaw = nextFollowupAt.orEmpty(),
        notes = notes.orEmpty(),
        callCount = callCount,
        whatsappCount = whatsappCount
    )
}
