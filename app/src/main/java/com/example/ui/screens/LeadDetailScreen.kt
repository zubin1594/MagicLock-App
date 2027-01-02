package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.api.B2bLeadItem
import com.example.data.api.LeadItem
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayCircleIconButton
import com.example.ui.components.ClayPillShape
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.theme.BrandBrightTeal
import com.example.ui.theme.BrandDeepTeal
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.util.FollowupNotificationScheduler
import com.example.util.LeadCardColors
import com.example.util.LeadContactUtils
import com.example.util.LeadPriority
import com.example.util.LeadTimeUtils
import com.example.util.PlatformUtils
import java.util.Calendar

private data class FollowupTimeSlot(val label: String, val hourIst: Int, val minuteIst: Int)

private val FOLLOWUP_TIME_SLOTS = listOf(
    FollowupTimeSlot("9:00 AM IST", 9, 0),
    FollowupTimeSlot("11:30 AM IST", 11, 30),
    FollowupTimeSlot("2:30 PM IST", 14, 30),
    FollowupTimeSlot("5:30 PM IST", 17, 30)
)

/**
 * Full-screen B2B Prospect & Meta Ads CRM Lead Detail screen.
 * Replaces bottom-sheet popups to eliminate sheet-resize/keyboard crashes and provides:
 * - IST timestamp display
 * - Prominent Phone Number + Direct Call & WhatsApp actions
 * - 3-tier Priority Toggle (High / Urgent, Moderate, Low / Normal) with live card-tint preview
 * - Follow-up Date & Time picker (IST) that schedules an Android local notification
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LeadDetailScreen(
    b2bLead: B2bLeadItem?,
    crmLead: LeadItem?,
    isSaving: Boolean,
    onBack: () -> Unit,
    onLogInteraction: (leadId: Int, type: String) -> Unit,
    onSave: (
        leadId: Int,
        status: String,
        priority: String,
        nextFollowupAt: String,
        dealAmount: Double,
        notes: String,
        onDone: () -> Unit
    ) -> Unit
) {
    BackHandler(onBack = onBack)

    val palette = ClayTheme.colors
    val context = LocalContext.current
    val navBottomPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val leadId = b2bLead?.id ?: crmLead?.id ?: 0
    if (leadId <= 0) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            ClayCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Lead details unavailable",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.inkPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                ClayPrimaryButton(
                    text = "Go Back",
                    onClick = onBack,
                    modifier = Modifier.testTag("lead_detail_empty_back")
                )
            }
        }
        return
    }

    val leadName = b2bLead?.displayName?.ifBlank { crmLead?.name.orEmpty() }
        ?: crmLead?.name.orEmpty().ifBlank { "CRM Lead" }
    val leadCode = b2bLead?.displayCode?.ifBlank { crmLead?.leadCode.orEmpty() }
        ?: crmLead?.leadCode.orEmpty().ifBlank { "LD-$leadId" }
    val rawPhone = b2bLead?.displayPhone?.ifBlank { crmLead?.effectivePhone.orEmpty() }
        ?: crmLead?.effectivePhone.orEmpty()
    val displayPhone = LeadContactUtils.formatPhoneForDisplay(rawPhone)
    val city = b2bLead?.city.orEmpty().ifBlank { crmLead?.city.orEmpty() }
    val state = b2bLead?.displayState.orEmpty().ifBlank { crmLead?.state.orEmpty() }
    val locationLabel = listOf(city, state).filter { it.isNotBlank() }.distinct().joinToString(", ")
    val companyName = b2bLead?.companyName.orEmpty()
    val email = b2bLead?.email.orEmpty()
    val routingLabel = b2bLead?.displayRoutingLabel ?: crmLead?.sourceTag.orEmpty().ifBlank { "Meta Ads" }
    val campaignOrBudget = b2bLead?.displayBudgetSlab?.ifBlank { crmLead?.adCampaign.orEmpty() }
        ?: crmLead?.adCampaign.orEmpty()
    val rawCreatedAt = b2bLead?.displayDateTime?.ifBlank { crmLead?.createdAt.orEmpty() }
        ?: crmLead?.createdAt.orEmpty()
    val createdAtIst = LeadTimeUtils.formatToIst(rawCreatedAt)

    val initialStatus = b2bLead?.normalizedStatus ?: crmLead?.status ?: "New"
    val initialPriority = LeadPriority.normalize(b2bLead?.priority ?: crmLead?.priority)
    val initialFollowup = b2bLead?.nextFollowupAt.orEmpty().ifBlank { crmLead?.nextFollowupAt.orEmpty() }
    val initialDealAmount = (b2bLead?.displayDealAmount ?: crmLead?.dealAmount ?: 0.0)
    val initialNotes = b2bLead?.notes.orEmpty().ifBlank { crmLead?.notes.orEmpty() }

    var selectedStatus by remember(leadId) { mutableStateOf(initialStatus) }
    var selectedPriority by remember(leadId) { mutableStateOf(initialPriority) }
    var followupStorageText by remember(leadId) { mutableStateOf(initialFollowup) }
    var selectedHourIst by remember(leadId) { mutableIntStateOf(9) }
    var selectedMinuteIst by remember(leadId) { mutableIntStateOf(0) }
    var dealAmountText by remember(leadId) {
        mutableStateOf(if (initialDealAmount > 0.0) initialDealAmount.toLong().toString() else "")
    }
    var notesText by remember(leadId) { mutableStateOf(initialNotes) }
    var showDatePicker by remember { mutableStateOf(false) }

    // Runtime notification permission launcher for Android 13+ (API 33+)
    var hasNotifPermission by remember {
        mutableStateOf(FollowupNotificationScheduler.hasNotificationPermission(context))
    }
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
    }

    fun requestNotifPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !FollowupNotificationScheduler.hasNotificationPermission(context)
        ) {
            runCatching { notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
        }
    }

    // Live full-card tint preview reflecting current status, priority & follow-up date
    val liveTint = LeadCardColors.resolve(
        status = selectedStatus,
        priority = selectedPriority,
        nextFollowupAt = followupStorageText
    )

    val statuses = listOf("New", "Contacted", "Follow-Up", "Closed Won", "Lost")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 12.dp,
                bottom = 28.dp + navBottomPad
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar with Back arrow
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ClayCircleIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        onClick = onBack,
                        modifier = Modifier.testTag("lead_detail_back_btn")
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Lead & Prospect Details",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.inkPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$leadCode • $routingLabel",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.inkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        color = liveTint.badgeBgColor,
                        shape = ClayPillShape,
                        border = BorderStroke(1.dp, liveTint.borderColor.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = liveTint.categoryLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = liveTint.badgeTextColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Color-coded Lead Header Card (Full Card Tint + High-Contrast Dark Text)
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lead_detail_header_card"),
                    shape = RoundedCornerShape(22.dp),
                    color = liveTint.containerColor,
                    border = BorderStroke(1.5.dp, liveTint.borderColor)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = leadName,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = liveTint.titleColor,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                if (companyName.isNotBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        modifier = Modifier.padding(top = 2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Business,
                                            contentDescription = null,
                                            tint = liveTint.mutedColor,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = companyName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = liveTint.bodyColor,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                            Surface(
                                color = liveTint.badgeBgColor,
                                shape = ClayPillShape,
                                border = BorderStroke(1.dp, liveTint.borderColor.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = selectedStatus,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = liveTint.badgeTextColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        // Prominent Phone Number Bar
                        Surface(
                            color = liveTint.chipBgColor,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, liveTint.borderColor.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Phone,
                                        contentDescription = "Phone number",
                                        tint = liveTint.accentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Phone Number",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = liveTint.mutedColor
                                        )
                                        Text(
                                            text = displayPhone,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = liveTint.titleColor,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                                if (initialDealAmount > 0.0) {
                                    Text(
                                        text = PlatformUtils.formatInr(initialDealAmount),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color(0xFF2E7D32),
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }

                        // Location, Campaign & IST Timestamp
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            if (locationLabel.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = liveTint.mutedColor,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = locationLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = liveTint.bodyColor,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                            if (campaignOrBudget.isNotBlank() || email.isNotBlank()) {
                                Text(
                                    text = listOf(campaignOrBudget, email)
                                        .filter { it.isNotBlank() }
                                        .joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = liveTint.mutedColor
                                )
                            }
                            if (createdAtIst.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AccessTime,
                                        contentDescription = null,
                                        tint = liveTint.accentColor,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Received: $createdAtIst",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = liveTint.bodyColor,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        // Direct Call & WhatsApp Action Buttons (48dp touch targets)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                onClick = {
                                    if (LeadContactUtils.openDialer(context, rawPhone)) {
                                        onLogInteraction(leadId, "call_attempted")
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF1B5E20),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("lead_detail_call_btn")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Call,
                                        contentDescription = "Call lead",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Call Now",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Surface(
                                onClick = {
                                    val msg = "Namaste $leadName, reaching out from Magic Lock regarding your dealership & product inquiry."
                                    if (LeadContactUtils.openWhatsAppIndia(context, rawPhone, msg)) {
                                        onLogInteraction(leadId, "whatsapp_sent")
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF128C7E),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("lead_detail_whatsapp_btn")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Chat,
                                        contentDescription = "WhatsApp lead",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "WhatsApp",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Priority Toggle Card (High / Urgent, Moderate, Low / Normal)
            item {
                ClayCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Flag,
                            contentDescription = null,
                            tint = BrandDeepTeal,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "Lead Priority",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.inkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Sets CRM card color tint & follow-up urgency",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.inkMuted
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LeadPriority.allOptions.forEach { option ->
                            val isSelected = selectedPriority == option
                            val (bg, border, textCol) = when (option) {
                                LeadPriority.HIGH -> Triple(
                                    if (isSelected) Color(0xFFC62828) else Color(0xFFFFEBEE),
                                    Color(0xFFC62828),
                                    if (isSelected) Color.White else Color(0xFFC62828)
                                )
                                LeadPriority.MODERATE -> Triple(
                                    if (isSelected) Color(0xFFF9A825) else Color(0xFFFFF8E1),
                                    Color(0xFFF9A825),
                                    if (isSelected) Color(0xFF141619) else Color(0xFF8D5B00)
                                )
                                else -> Triple(
                                    if (isSelected) Color(0xFF2E7D32) else Color(0xFFE8F5E9),
                                    Color(0xFF2E7D32),
                                    if (isSelected) Color.White else Color(0xFF2E7D32)
                                )
                            }
                            Surface(
                                onClick = { selectedPriority = option },
                                shape = ClayPillShape,
                                color = bg,
                                border = BorderStroke(1.5.dp, border),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("lead_priority_${option.lowercase().replace(Regex("[^a-z]"), "_")}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = textCol,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = textCol,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Pipeline Status Selector Card
            item {
                ClayCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Lead Status",
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        statuses.forEach { st ->
                            val isSelected = selectedStatus.equals(st, ignoreCase = true)
                            Surface(
                                onClick = { selectedStatus = st },
                                shape = ClayPillShape,
                                color = if (isSelected) BrandDeepTeal else palette.surfaceGlass,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) BrandDeepTeal else palette.frameBorder
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("lead_status_${st.lowercase().replace(" ", "_")}")
                            ) {
                                Text(
                                    text = st,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) Color.White else palette.inkPrimary,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Follow-up Date & Time (IST) + Local Notification Card
            item {
                ClayCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = BrandBrightTeal,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "Follow-up Date & Reminder (IST)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.inkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Triggers a local phone alert on the follow-up date",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.inkMuted
                                )
                            }
                        }
                        if (followupStorageText.isNotBlank()) {
                            Surface(
                                onClick = { followupStorageText = "" },
                                shape = ClayPillShape,
                                color = palette.surfaceGlass,
                                border = BorderStroke(1.dp, palette.frameBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("lead_followup_clear_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear follow-up date",
                                        tint = palette.inkMuted,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Clear",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.inkMuted,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Selected Follow-up IST Preview + Date Picker trigger
                    Surface(
                        onClick = {
                            requestNotifPermissionIfNeeded()
                            showDatePicker = true
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = if (followupStorageText.isNotBlank()) Color(0xFFFFF8E1) else palette.surfaceGlass,
                        border = BorderStroke(
                            1.dp,
                            if (followupStorageText.isNotBlank()) Color(0xFFF9A825) else palette.frameBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("lead_followup_date_picker_btn")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = "Pick follow-up date",
                                    tint = if (followupStorageText.isNotBlank()) Color(0xFF8D5B00) else BrandDeepTeal,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (followupStorageText.isNotBlank()) {
                                        LeadTimeUtils.formatFollowupToIst(followupStorageText)
                                    } else {
                                        "Tap to pick Follow-up Date (IST)"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (followupStorageText.isNotBlank()) Color(0xFF141619) else palette.inkMuted,
                                    fontWeight = if (followupStorageText.isNotBlank()) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "Select",
                                style = MaterialTheme.typography.labelLarge,
                                color = BrandDeepTeal,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Quick IST Follow-up Presets
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val applyOffset = { addDays: Int, hourIst: Int, minuteIst: Int ->
                            requestNotifPermissionIfNeeded()
                            val cal = Calendar.getInstance(LeadTimeUtils.IST_ZONE).apply {
                                add(Calendar.DAY_OF_YEAR, addDays)
                                set(Calendar.HOUR_OF_DAY, hourIst)
                                set(Calendar.MINUTE, minuteIst)
                                set(Calendar.SECOND, 0)
                                set(Calendar.MILLISECOND, 0)
                            }
                            selectedHourIst = hourIst
                            selectedMinuteIst = minuteIst
                            followupStorageText = LeadTimeUtils.formatMillisToStorageIst(cal.timeInMillis)
                            if (selectedStatus == "New" || selectedStatus == "Contacted") {
                                selectedStatus = "Follow-Up"
                            }
                        }

                        QuickFollowupChip("Today 5 PM", "preset_today_5pm") { applyOffset(0, 17, 0) }
                        QuickFollowupChip("Tomorrow 9 AM", "preset_tomorrow_9am") { applyOffset(1, 9, 0) }
                        QuickFollowupChip("+3 Days 9 AM", "preset_3days_9am") { applyOffset(3, 9, 0) }
                        QuickFollowupChip("+7 Days 9 AM", "preset_7days_9am") { applyOffset(7, 9, 0) }
                    }

                    // Reminder Time Slot Selector when a date is chosen
                    if (followupStorageText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Reminder Time (IST)",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.inkSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FOLLOWUP_TIME_SLOTS.forEach { slot ->
                                val active = selectedHourIst == slot.hourIst && selectedMinuteIst == slot.minuteIst
                                Surface(
                                    onClick = {
                                        selectedHourIst = slot.hourIst
                                        selectedMinuteIst = slot.minuteIst
                                        val dateKey = LeadTimeUtils.extractFollowupDateKeyIst(followupStorageText)
                                            ?: LeadTimeUtils.todayIstDateKey()
                                        followupStorageText = String.format(
                                            java.util.Locale.US,
                                            "%s %02d:%02d",
                                            dateKey,
                                            slot.hourIst,
                                            slot.minuteIst
                                        )
                                    },
                                    shape = ClayPillShape,
                                    color = if (active) BrandDeepTeal else palette.surfaceGlass,
                                    border = BorderStroke(1.dp, if (active) BrandDeepTeal else palette.frameBorder),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = slot.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (active) Color.White else palette.inkPrimary,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Allow notifications when prompted so follow-up reminders appear on time.",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarningAmber,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Deal Amount & Notes Card
            item {
                ClayCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = null,
                            tint = BrandDeepTeal,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Deal Value & Call Notes",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.inkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = dealAmountText,
                        onValueChange = { dealAmountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Deal Amount (₹)") },
                        placeholder = { Text("0") },
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.CurrencyRupee,
                                contentDescription = null,
                                tint = BrandDeepTeal
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandDeepTeal,
                            unfocusedBorderColor = palette.frameBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lead_detail_deal_amount_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = notesText,
                        onValueChange = { notesText = it },
                        label = { Text("Telecaller Call Summary & Notes") },
                        placeholder = { Text("Spoke with prospect, shared dealership slab & brochure...") },
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandDeepTeal,
                            unfocusedBorderColor = palette.frameBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lead_detail_notes_input")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    ClayPrimaryButton(
                        text = if (isSaving) "Saving..." else "Save Changes",
                        enabled = !isSaving,
                        onClick = {
                            if (followupStorageText.isNotBlank()) {
                                requestNotifPermissionIfNeeded()
                            }
                            onSave(
                                leadId,
                                selectedStatus,
                                selectedPriority,
                                followupStorageText.trim(),
                                dealAmountText.toDoubleOrNull() ?: 0.0,
                                notesText.trim(),
                                onBack
                            )
                        },
                        modifier = Modifier.testTag("lead_detail_save_btn")
                    )
                }
            }

            // Activity Timeline (Strictly IST)
            val timelineEvents = crmLead?.timeline.orEmpty()
            val lastCall = crmLead?.lastCallAt.orEmpty()
            val lastWa = crmLead?.lastWhatsappAt.orEmpty()
            if (timelineEvents.isNotEmpty() || lastCall.isNotBlank() || lastWa.isNotBlank()) {
                item {
                    ClayCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = BrandDeepTeal,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Recent Activity (IST)",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.inkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        if (lastCall.isNotBlank()) {
                            TimelineIstRow(
                                title = "Last Phone Call (${crmLead?.callCount ?: 1}x)",
                                timestampIst = LeadTimeUtils.formatToIst(lastCall, assumeUtcIfNoZone = false),
                                accent = SuccessGreen
                            )
                        }
                        if (lastWa.isNotBlank()) {
                            TimelineIstRow(
                                title = "Last WhatsApp Message (${crmLead?.whatsappCount ?: 1}x)",
                                timestampIst = LeadTimeUtils.formatToIst(lastWa, assumeUtcIfNoZone = false),
                                accent = Color(0xFF128C7E)
                            )
                        }
                        timelineEvents.take(10).forEach { ev ->
                            TimelineIstRow(
                                title = ev.summary.ifBlank { ev.eventType.ifBlank { "Activity logged" } },
                                timestampIst = LeadTimeUtils.formatToIst(ev.createdAt),
                                accent = BrandDeepTeal
                            )
                        }
                    }
                }
            }
        }
    }

    // Material 3 DatePickerDialog (converts selection directly to IST with chosen time slot)
    if (showDatePicker) {
        val initialMillis = remember(followupStorageText) {
            LeadTimeUtils.parseServerTimestamp(followupStorageText, assumeUtcIfNoZone = false)?.time
                ?: System.currentTimeMillis()
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val pickedUtcMillis = datePickerState.selectedDateMillis
                        if (pickedUtcMillis != null) {
                            val istMillis = LeadTimeUtils.buildIstMillisFromPicker(
                                utcDatePickerMillis = pickedUtcMillis,
                                hourOfDayIst = selectedHourIst,
                                minuteIst = selectedMinuteIst
                            )
                            followupStorageText = LeadTimeUtils.formatMillisToStorageIst(istMillis)
                            if (selectedStatus == "New" || selectedStatus == "Contacted") {
                                selectedStatus = "Follow-Up"
                            }
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Set Date", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun QuickFollowupChip(
    label: String,
    tag: String,
    onClick: () -> Unit
) {
    val palette = ClayTheme.colors
    Surface(
        onClick = onClick,
        shape = ClayPillShape,
        color = palette.surfaceGlass,
        border = BorderStroke(1.dp, palette.frameBorder),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(tag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = palette.inkPrimary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
        )
    }
}

@Composable
private fun TimelineIstRow(
    title: String,
    timestampIst: String,
    accent: Color
) {
    val palette = ClayTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .size(8.dp)
                .clip(CircleShape)
                .background(accent)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkPrimary,
                fontWeight = FontWeight.Medium
            )
            if (timestampIst.isNotBlank()) {
                Text(
                    text = timestampIst,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.inkMuted
                )
            }
        }
    }
}
