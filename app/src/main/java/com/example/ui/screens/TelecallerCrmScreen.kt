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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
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
import com.example.data.api.LeadItem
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

/**
 * Meta Ads CRM & Follow-Ups Screen (Telecaller Role).
 * - Full-card color-coding (Green: Contacted/Closed, Red: Pending/Missed/Overdue/High, Amber: Moderate/Follow-Up)
 * - Prominent "Follow-ups Due Today" Red Card at the top
 * - Strictly IST timestamps, phone numbers, and compact Call + WhatsApp buttons on every card
 * - Opens standalone full-screen LeadDetailScreen on card tap (no modal popup crash)
 */
@Composable
fun TelecallerCrmScreen(
    uiState: MainUiState,
    followUpsOnly: Boolean,
    onOpenAlerts: () -> Unit,
    onRefreshLeads: () -> Unit,
    onOpenLeadDetail: (leadId: Int) -> Unit,
    onLogInteraction: (leadId: Int, type: String) -> Unit
) {
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    var selectedFilter by remember(followUpsOnly) {
        mutableStateOf(if (followUpsOnly) "Due Today" else "All")
    }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        if (uiState.leads.isEmpty() && !uiState.isRefreshing) {
            onRefreshLeads()
        }
    }

    val allDisplayLeads = remember(uiState.leads) {
        uiState.leads.map { it.toDisplayModel() }
    }

    val dueTodayLeads = remember(allDisplayLeads) {
        allDisplayLeads.filter { lead ->
            val st = lead.status.lowercase()
            st != "closed won" && st != "lost" &&
                LeadTimeUtils.isFollowupDueTodayOrOverdueIst(lead.nextFollowupRaw)
        }
    }

    val baseLeads = remember(allDisplayLeads, followUpsOnly) {
        if (followUpsOnly) {
            allDisplayLeads.filter { lead ->
                val st = lead.status.lowercase()
                st == "follow-up" || lead.nextFollowupRaw.isNotBlank()
            }
        } else {
            allDisplayLeads
        }
    }

    val filterTabs = remember(followUpsOnly) {
        if (followUpsOnly) {
            listOf("Due Today", "All Scheduled", "Upcoming")
        } else {
            listOf("All", "New", "Contacted", "Follow-Up", "Closed Won", "Lost")
        }
    }

    val filteredLeads = remember(baseLeads, selectedFilter, searchQuery, followUpsOnly) {
        val q = searchQuery.trim().lowercase()
        baseLeads.filter { lead ->
            val tabOk = if (followUpsOnly) {
                when (selectedFilter) {
                    "Due Today" -> {
                        val st = lead.status.lowercase()
                        st != "closed won" && st != "lost" &&
                            LeadTimeUtils.isFollowupDueTodayOrOverdueIst(lead.nextFollowupRaw)
                    }
                    "Upcoming" -> {
                        val key = LeadTimeUtils.extractFollowupDateKeyIst(lead.nextFollowupRaw)
                        key != null && key > LeadTimeUtils.todayIstDateKey()
                    }
                    else -> true
                }
            } else {
                selectedFilter == "All" || lead.status.equals(selectedFilter, ignoreCase = true)
            }
            val queryOk = q.isEmpty() ||
                lead.name.lowercase().contains(q) ||
                lead.phone.lowercase().contains(q) ||
                lead.location.lowercase().contains(q) ||
                lead.code.lowercase().contains(q) ||
                lead.subtitle.lowercase().contains(q)
            tabOk && queryOk
        }
    }

    val contactedOrClosedCount = allDisplayLeads.count {
        val st = it.status.lowercase()
        st == "contacted" || st == "closed won"
    }
    val pendingCount = allDisplayLeads.count {
        val st = it.status.lowercase()
        st == "new" || st == "unattended" || st == "lost"
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 126.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (followUpsOnly) s.navFollowUps else "Meta Ads CRM",
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.inkPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (followUpsOnly) {
                                "Scheduled Callbacks & Reminders (IST)"
                            } else {
                                "Color-Coded Telecaller Funnel • IST"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkMuted
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ClayCircleIconButton(
                            icon = Icons.Rounded.Refresh,
                            contentDescription = "Refresh CRM leads",
                            onClick = onRefreshLeads,
                            modifier = Modifier.testTag("crm_refresh_btn")
                        )
                        ClayCircleIconButton(
                            icon = Icons.Rounded.Notifications,
                            contentDescription = "Alerts",
                            onClick = onOpenAlerts,
                            badgeCount = uiState.unreadBroadcastCount,
                            modifier = Modifier.testTag("crm_alerts_btn")
                        )
                    }
                }
            }

            // Prominent "Follow-ups Due Today" Red Highlight Section at Top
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

            // CRM Summary Header Banner (Off-White + Orange-to-Dark-Red theme)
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
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (followUpsOnly) "FOLLOW-UP TRACKER" else "CRM LEAD FUNNEL",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${allDisplayLeads.size} Total",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CrmStatTile(
                                label = "Due Today",
                                value = "${dueTodayLeads.size}",
                                modifier = Modifier.weight(1f)
                            )
                            CrmStatTile(
                                label = "Contacted / Won",
                                value = "$contactedOrClosedCount",
                                modifier = Modifier.weight(1f)
                            )
                            CrmStatTile(
                                label = "Pending",
                                value = "$pendingCount",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Color Legend for instant visual scanning
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ColorLegendPill("Contacted/Closed", Color(0xFFE8F5E9), Color(0xFF2E7D32))
                            ColorLegendPill("Pending/Due", Color(0xFFFFEBEE), Color(0xFFC62828))
                            ColorLegendPill("Moderate", Color(0xFFFFF8E1), Color(0xFF8D5B00))
                        }
                    }
                }
            }

            // Search Field
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search lead name, phone, city or campaign...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search CRM leads",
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
                        .testTag("crm_search_input")
                )
            }

            // Filter Pills
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(filterTabs) { tab ->
                        val active = selectedFilter == tab
                        Surface(
                            onClick = { selectedFilter = tab },
                            shape = ClayPillShape,
                            color = if (active) BrandDeepTeal else palette.surfaceGlass,
                            border = BorderStroke(1.dp, if (active) BrandDeepTeal else palette.frameBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("crm_filter_${tab.lowercase().replace(" ", "_")}")
                        ) {
                            Text(
                                text = tab,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) Color.White else palette.inkPrimary,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            // Loading / Empty / Color-Coded Lead Cards
            if (uiState.isRefreshing && allDisplayLeads.isEmpty()) {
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
                                text = "Syncing Meta Ads CRM leads...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.inkSecondary
                            )
                        }
                    }
                }
            } else if (filteredLeads.isEmpty()) {
                item {
                    ClayCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Groups,
                                contentDescription = null,
                                tint = BrandDeepTeal,
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = if (followUpsOnly) {
                                    "No follow-ups scheduled for this filter"
                                } else if (allDisplayLeads.isEmpty()) {
                                    "No leads assigned yet"
                                } else {
                                    "No leads match your current filter"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.inkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = uiState.dataError ?: "Tap any lead to set a follow-up date and local reminder.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkMuted
                            )
                        }
                    }
                }
            } else {
                items(filteredLeads, key = { it.id }) { lead ->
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
private fun CrmStatTile(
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

@Composable
private fun ColorLegendPill(
    label: String,
    bgColor: Color,
    textColor: Color
) {
    Surface(
        color = bgColor,
        shape = ClayPillShape,
        border = BorderStroke(1.dp, textColor.copy(alpha = 0.55f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

private fun LeadItem.toDisplayModel(): LeadCardDisplayModel {
    val loc = listOf(city, state)
        .filter { it.isNotBlank() }
        .distinct()
        .joinToString(", ")
    val sub = listOf(sourceTag, adCampaign)
        .filter { it.isNotBlank() }
        .distinct()
        .joinToString(" • ")
    return LeadCardDisplayModel(
        id = id,
        code = leadCode.ifBlank { "LD-${id.coerceAtLeast(1)}" },
        name = name.ifBlank { "CRM Lead" },
        phone = effectivePhone,
        location = loc,
        subtitle = sub,
        status = status.ifBlank { "New" },
        priority = priority,
        dealAmount = dealAmount,
        createdAtRaw = createdAt,
        nextFollowupRaw = nextFollowupAt,
        notes = notes,
        callCount = callCount,
        whatsappCount = whatsappCount
    )
}
