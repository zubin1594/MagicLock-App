package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.api.B2bLeadItem
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayCircleIconButton
import com.example.ui.components.ClayEmptyStateCard
import com.example.ui.components.ClayFilterChip
import com.example.ui.components.ClayPillShape
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.ClaySecondaryButton
import com.example.ui.components.ClayStatusPill
import com.example.ui.components.ClayTextField
import com.example.ui.components.ClayTopHeader
import com.example.ui.components.FrostedModalDefaults
import com.example.ui.i18n.AppLocale
import com.example.ui.i18n.AppStrings
import com.example.ui.state.MainUiState
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.FieryCrimson
import com.example.ui.theme.FieryOrange
import com.example.ui.theme.MonoCodeStyle
import com.example.util.PlatformUtils

private val B2B_STATUS_OPTIONS = listOf("New", "Contacted", "Follow-Up", "Closed Won", "Lost")

@Composable
fun B2bLeadsScreen(
    uiState: MainUiState,
    onOpenAlerts: () -> Unit,
    onRefresh: () -> Unit,
    onUpdateLeadStatus: (leadId: Int, status: String, dealAmount: Double, notes: String, onDone: () -> Unit) -> Unit,
    onBack: (() -> Unit)? = null
) {
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val context = LocalContext.current

    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("ALL") }
    var editingLead by remember { mutableStateOf<B2bLeadItem?>(null) }

    val leads = uiState.b2bLeads
    val filteredLeads = remember(leads, searchQuery, statusFilter) {
        val q = searchQuery.trim().lowercase()
        leads.filter { item ->
            val statusMatch = statusFilter == "ALL" || item.normalizedStatus.equals(statusFilter, ignoreCase = true)
            val queryMatch = q.isBlank() ||
                item.displayName.lowercase().contains(q) ||
                item.displayCode.lowercase().contains(q) ||
                item.displayPhone.lowercase().contains(q) ||
                item.displayState.lowercase().contains(q) ||
                item.companyName.orEmpty().lowercase().contains(q) ||
                item.displayRoutingLabel.lowercase().contains(q)
            statusMatch && queryMatch
        }
    }

    val totalAssigned = leads.size
    val followUpCount = leads.count { it.normalizedStatus.equals("Follow-Up", true) || it.normalizedStatus.equals("Contacted", true) }
    val wonCount = leads.count { it.normalizedStatus.equals("Closed Won", true) }
    val pipelineTotal = leads.sumOf { it.displayDealAmount }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("b2b_leads_list"),
            contentPadding = PaddingValues(bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                if (onBack != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ClayCircleIconButton(
                            icon = Icons.Rounded.ArrowBack,
                            contentDescription = s.back,
                            onClick = onBack,
                            testTag = "b2b_leads_back_button"
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.myAssignedLeadsTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.inkPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = s.myAssignedLeadsSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        ClayCircleIconButton(
                            icon = Icons.Rounded.Refresh,
                            contentDescription = s.refresh,
                            onClick = onRefresh,
                            testTag = "b2b_leads_refresh_button"
                        )
                    }
                } else {
                    ClayTopHeader(
                        title = s.myAssignedLeadsTitle,
                        subtitle = s.myAssignedLeadsSubtitle,
                        unreadCount = uiState.unreadBroadcastCount,
                        avatarModel = uiState.user?.effectivePhotoUrl ?: uiState.session.avatarUri,
                        onBellClick = onOpenAlerts,
                        trailing = {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ClayCircleIconButton(
                                    icon = Icons.Rounded.Refresh,
                                    contentDescription = s.refresh,
                                    onClick = onRefresh,
                                    testTag = "b2b_leads_refresh_button"
                                )
                            }
                        }
                    )
                }
            }

            // KPI Summary Strip
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        B2bKpiTile(
                            label = s.assignedLeadsKpi,
                            value = totalAssigned.toString(),
                            accent = palette.accentPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        B2bKpiTile(
                            label = s.followUpKpi,
                            value = followUpCount.toString(),
                            accent = FieryOrange,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        B2bKpiTile(
                            label = s.closedWonKpi,
                            value = wonCount.toString(),
                            accent = FieryCrimson,
                            modifier = Modifier.weight(1f)
                        )
                        B2bKpiTile(
                            label = s.pipelineValueKpi,
                            value = PlatformUtils.formatInr(pipelineTotal),
                            accent = palette.accentPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Search Bar & Status Chips
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ClayTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = "",
                        placeholder = s.searchB2bLeadsPlaceholder,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = palette.inkSecondary
                            )
                        },
                        testTag = "b2b_leads_search_input"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ClayFilterChip(
                            label = s.all,
                            selected = statusFilter == "ALL",
                            onClick = { statusFilter = "ALL" },
                            testTag = "b2b_filter_all"
                        )
                        B2B_STATUS_OPTIONS.forEach { st ->
                            ClayFilterChip(
                                label = localizedB2bStatus(st, s),
                                selected = statusFilter == st,
                                onClick = { statusFilter = st },
                                testTag = "b2b_filter_${st.lowercase().replace(" ", "_")}"
                            )
                        }
                    }
                }
            }

            if (filteredLeads.isEmpty()) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        ClayEmptyStateCard(
                            icon = Icons.Rounded.WorkOutline,
                            title = s.noB2bLeadsTitle,
                            subtitle = s.noB2bLeadsSubtitle,
                            actionText = s.refresh,
                            onAction = onRefresh
                        )
                    }
                }
            } else {
                itemsIndexed(
                    items = filteredLeads,
                    key = { idx, lead -> "b2b_${idx}_${lead.id}_${lead.displayCode}" }
                ) { _, lead ->
                    B2bLeadCard(
                        lead = lead,
                        onCall = {
                            if (lead.displayPhone.isNotBlank()) {
                                PlatformUtils.openDialer(context, lead.displayPhone)
                            }
                        },
                        onWhatsApp = {
                            if (lead.displayPhone.isNotBlank()) {
                                val msg = if (s.langCode == "hi") {
                                    "नमस्ते ${lead.displayName}, मैजिक लॉक B2B टीम से संपर्क कर रहे हैं। आपकी डीलरशिप/डिस्ट्रीब्यूटर पूछताछ (${lead.displayCode}) के संबंध में बात करनी है।"
                                } else {
                                    "Hello ${lead.displayName}, reaching out from Magic Lock B2B team regarding your inquiry (${lead.displayCode})."
                                }
                                PlatformUtils.openWhatsApp(context, lead.displayPhone, msg)
                            }
                        },
                        onUpdateStatusClick = { editingLead = lead },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
        }
    }

    val targetLead = editingLead
    if (targetLead != null) {
        UpdateB2bLeadBottomSheet(
            lead = targetLead,
            isLoading = uiState.isLoading,
            onDismiss = { editingLead = null },
            onSave = { status, dealAmount, notes ->
                onUpdateLeadStatus(targetLead.id, status, dealAmount, notes) {
                    editingLead = null
                }
            }
        )
    }
}

@Composable
private fun B2bKpiTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val palette = ClayTheme.colors
    ClayCard(
        elevation = 8.dp,
        contentPadding = PaddingValues(14.dp),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.inkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = accent,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun B2bLeadCard(
    lead: B2bLeadItem,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onUpdateStatusClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val (statusBg, statusFg) = b2bStatusColors(lead.normalizedStatus)

    ClayCard(
        elevation = 10.dp,
        contentPadding = PaddingValues(16.dp),
        modifier = modifier.fillMaxWidth(),
        testTag = "b2b_lead_card_${lead.id}"
    ) {
        // Row 1: Lead ID + Date/Time + Status Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lead.displayCode,
                    style = MonoCodeStyle,
                    color = palette.accentPrimary,
                    fontWeight = FontWeight.Bold
                )
                if (lead.displayDateTime.isNotBlank()) {
                    Text(
                        text = lead.displayDateTime,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.inkMuted
                    )
                }
            }
            ClayStatusPill(
                text = localizedB2bStatus(lead.normalizedStatus, s),
                backgroundColor = statusBg,
                contentColor = statusFg
            )
        }

        Spacer(Modifier.height(10.dp))

        // Row 2: Lead Name + Company
        Text(
            text = lead.displayName,
            style = MaterialTheme.typography.titleMedium,
            color = palette.inkPrimary,
            fontWeight = FontWeight.Bold
        )
        val company = lead.companyName.orEmpty().trim()
        if (company.isNotBlank()) {
            Text(
                text = company,
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary
            )
        }

        Spacer(Modifier.height(8.dp))

        // Row 3: State + Routing Label + Budget Slab Badges
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (lead.displayState.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .clip(ClayPillShape)
                        .background(palette.surfaceGlassHover)
                        .border(0.8.dp, palette.rimBorder, ClayPillShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = palette.accentPrimary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = lead.displayState,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.inkPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            ClayStatusPill(
                text = localizedRoutingLabel(lead.displayRoutingLabel, s),
                backgroundColor = palette.accentSoftBg,
                contentColor = palette.accentPrimary
            )

            if (lead.displayBudgetSlab.isNotBlank()) {
                ClayStatusPill(
                    text = "${s.budgetSlabLabel}: ${lead.displayBudgetSlab}",
                    backgroundColor = palette.warningPillBg,
                    contentColor = palette.warningPillFg
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Row 4: Phone & Deal Amount (₹)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.trackBg)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = lead.displayPhone.ifBlank { "—" },
                style = MonoCodeStyle,
                color = palette.inkPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${s.dealAmountLabel}: ",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.inkSecondary
                )
                Text(
                    text = PlatformUtils.formatInr(lead.displayDealAmount),
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.accentPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        val safeNotes = lead.notes.orEmpty().trim()
        if (safeNotes.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = safeNotes,
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.height(12.dp))

        // Row 5: 1-tap Call, 1-tap WhatsApp, Update Status
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ClaySecondaryButton(
                text = s.call,
                icon = Icons.Rounded.Call,
                onClick = onCall,
                enabled = lead.displayPhone.isNotBlank(),
                modifier = Modifier.weight(1f),
                testTag = "b2b_call_${lead.id}"
            )
            ClaySecondaryButton(
                text = s.whatsapp,
                icon = Icons.Rounded.Chat,
                contentColor = palette.accentPrimary,
                onClick = onWhatsApp,
                enabled = lead.displayPhone.isNotBlank(),
                modifier = Modifier.weight(1f),
                testTag = "b2b_wa_${lead.id}"
            )
        }

        Spacer(Modifier.height(8.dp))

        ClayPrimaryButton(
            text = s.updateStatusAction,
            icon = Icons.Rounded.EditNote,
            onClick = onUpdateStatusClick,
            modifier = Modifier.fillMaxWidth(),
            testTag = "b2b_update_${lead.id}"
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UpdateB2bLeadBottomSheet(
    lead: B2bLeadItem,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSave: (status: String, dealAmount: Double, notes: String) -> Unit
) {
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedStatus by remember(lead) { mutableStateOf(lead.normalizedStatus) }
    var amountText by remember(lead) {
        val amt = lead.displayDealAmount
        mutableStateOf(if (amt > 0.0) amt.toLong().toString() else "")
    }
    var notes by remember(lead) { mutableStateOf(lead.notes.orEmpty()) }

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = s.updateLeadSheetTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = palette.inkPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${lead.displayCode} · ${lead.displayName}",
                style = MaterialTheme.typography.bodySmall,
                color = palette.accentPrimary,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = s.selectLeadStatusLabel,
                style = MaterialTheme.typography.labelLarge,
                color = palette.inkSecondary
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                B2B_STATUS_OPTIONS.forEach { st ->
                    ClayFilterChip(
                        label = localizedB2bStatus(st, s),
                        selected = selectedStatus.equals(st, ignoreCase = true),
                        onClick = { selectedStatus = st },
                        testTag = "b2b_sheet_status_${st.lowercase().replace(" ", "_")}"
                    )
                }
            }

            ClayTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                label = s.dealAmountInputLabel,
                placeholder = "0",
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.CurrencyRupee,
                        contentDescription = null,
                        tint = palette.accentPrimary
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                testTag = "b2b_sheet_amount_input"
            )

            ClayTextField(
                value = notes,
                onValueChange = { notes = it },
                label = s.notesInputLabel,
                placeholder = s.notesPlaceholder,
                singleLine = false,
                maxLines = 4,
                testTag = "b2b_sheet_notes_input"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ClaySecondaryButton(
                    text = s.cancel,
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    testTag = "b2b_sheet_cancel"
                )
                ClayPrimaryButton(
                    text = s.saveLeadUpdate,
                    isLoading = isLoading,
                    enabled = !isLoading,
                    onClick = {
                        val parsed = amountText.toDoubleOrNull() ?: 0.0
                        onSave(selectedStatus, parsed, notes.trim())
                    },
                    modifier = Modifier.weight(1.4f),
                    testTag = "b2b_sheet_save"
                )
            }
        }
    }
}

@Composable
private fun b2bStatusColors(status: String): Pair<Color, Color> {
    val palette = ClayTheme.colors
    return when (status.trim().lowercase()) {
        "closed won" -> palette.accentSoftBg to palette.accentPrimary
        "follow-up" -> palette.warningPillBg to palette.warningPillFg
        "lost" -> palette.errorPillBg to palette.errorPillFg
        "contacted" -> palette.surfaceGlassHover to palette.inkPrimary
        else -> palette.accentSoftBg to FieryOrange
    }
}

private fun localizedB2bStatus(canonical: String, s: AppStrings): String = when (canonical.trim().lowercase()) {
    "contacted" -> s.statusContacted
    "follow-up", "followup", "follow_up" -> s.statusFollowUp
    "closed won", "closed_won", "won" -> s.statusClosedWon
    "lost" -> s.statusLost
    else -> s.statusNew
}

private fun localizedRoutingLabel(raw: String, s: AppStrings): String = when (raw.trim().lowercase()) {
    "state auto", "state_auto" -> s.routingStateAuto
    "personal link", "personal_link" -> s.routingPersonalLink
    "universal pool", "universal_pool" -> s.routingUniversalPool
    else -> raw
}
