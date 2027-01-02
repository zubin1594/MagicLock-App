package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.util.LeadCardColors
import com.example.util.LeadContactUtils
import com.example.util.LeadPriority
import com.example.util.LeadTimeUtils
import com.example.util.PlatformUtils

data class LeadCardDisplayModel(
    val id: Int,
    val code: String,
    val name: String,
    val phone: String,
    val location: String,
    val subtitle: String,
    val status: String,
    val priority: String,
    val dealAmount: Double,
    val createdAtRaw: String,
    val nextFollowupRaw: String,
    val notes: String,
    val callCount: Int = 0,
    val whatsappCount: Int = 0
)

/**
 * Prominent Red Card section highlighting leads whose follow-up date is today or overdue (IST).
 */
@Composable
fun DueTodayFollowupsSection(
    dueLeads: List<LeadCardDisplayModel>,
    onOpenLeadDetail: (Int) -> Unit,
    onCallLogged: (Int) -> Unit,
    onWhatsAppLogged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (dueLeads.isEmpty()) return

    val context = LocalContext.current
    val redPalette = LeadCardColors.dueTodayRedPalette

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("followups_due_today_section"),
        shape = RoundedCornerShape(22.dp),
        color = redPalette.containerColor,
        border = BorderStroke(1.5.dp, redPalette.borderColor)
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = "Follow-ups due today",
                        tint = redPalette.borderColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = "Follow-ups Due Today",
                            style = MaterialTheme.typography.titleMedium,
                            color = redPalette.borderColor,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Scheduled for today or overdue (IST)",
                            style = MaterialTheme.typography.labelSmall,
                            color = redPalette.mutedColor
                        )
                    }
                }
                Surface(
                    color = redPalette.borderColor,
                    shape = ClayPillShape
                ) {
                    Text(
                        text = "${dueLeads.size} Due",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            dueLeads.forEachIndexed { idx, lead ->
                if (idx > 0) {
                    HorizontalDivider(
                        color = redPalette.borderColor.copy(alpha = 0.22f),
                        thickness = 1.dp
                    )
                }
                val isOverdue = LeadTimeUtils.isFollowupOverdueIst(lead.nextFollowupRaw)
                val formattedPhone = LeadContactUtils.formatPhoneForDisplay(lead.phone)
                val followupIst = LeadTimeUtils.formatFollowupToIst(lead.nextFollowupRaw)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenLeadDetail(lead.id) }
                        .padding(vertical = 4.dp)
                        .testTag("due_today_item_${lead.id}"),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lead.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = redPalette.titleColor,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = formattedPhone,
                                style = MaterialTheme.typography.bodySmall,
                                color = redPalette.bodyColor,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Surface(
                            color = if (isOverdue) Color(0xFFC62828) else Color(0xFFFFCDD2),
                            shape = ClayPillShape
                        ) {
                            Text(
                                text = if (isOverdue) "OVERDUE" else "TODAY",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isOverdue) Color.White else Color(0xFFC62828),
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EventAvailable,
                            contentDescription = null,
                            tint = redPalette.borderColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = buildString {
                                append(followupIst.ifBlank { "Today (IST)" })
                                if (lead.location.isNotBlank()) {
                                    append(" • ").append(lead.location)
                                }
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = redPalette.bodyColor,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    CompactCallWhatsAppRow(
                        leadId = lead.id,
                        leadName = lead.name,
                        rawPhone = lead.phone,
                        testTagPrefix = "due_today",
                        onCallClick = {
                            if (LeadContactUtils.openDialer(context, lead.phone)) {
                                onCallLogged(lead.id)
                            }
                        },
                        onWhatsAppClick = {
                            val msg = "Namaste ${lead.name}, following up from Magic Lock regarding your dealership inquiry."
                            if (LeadContactUtils.openWhatsAppIndia(context, lead.phone, msg)) {
                                onWhatsAppLogged(lead.id)
                            }
                        },
                        onOpenDetailClick = { onOpenLeadDetail(lead.id) }
                    )
                }
            }
        }
    }
}

/**
 * Full-card tinted CRM lead card with high-contrast dark text, IST timestamps,
 * clearly displayed phone number, and compact Call + WhatsApp buttons.
 */
@Composable
fun ColorCodedCrmLeadCard(
    lead: LeadCardDisplayModel,
    onOpenDetail: () -> Unit,
    onCallLogged: () -> Unit,
    onWhatsAppLogged: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tint = LeadCardColors.resolve(
        status = lead.status,
        priority = lead.priority,
        nextFollowupAt = lead.nextFollowupRaw
    )
    val displayPhone = LeadContactUtils.formatPhoneForDisplay(lead.phone)
    val createdAtIst = LeadTimeUtils.formatToIst(lead.createdAtRaw)
    val followupIst = LeadTimeUtils.formatFollowupToIst(lead.nextFollowupRaw)
    val normPriority = LeadPriority.normalize(lead.priority)

    Surface(
        onClick = onOpenDetail,
        modifier = modifier
            .fillMaxWidth()
            .testTag("crm_lead_card_${lead.id}"),
        shape = RoundedCornerShape(22.dp),
        color = tint.containerColor,
        border = BorderStroke(1.5.dp, tint.borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Row 1: Lead Name + Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = lead.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = tint.titleColor,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            append(lead.code)
                            if (lead.subtitle.isNotBlank()) {
                                append(" • ").append(lead.subtitle)
                            }
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = tint.mutedColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        color = tint.badgeBgColor,
                        shape = ClayPillShape,
                        border = BorderStroke(1.dp, tint.borderColor.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = lead.status,
                            style = MaterialTheme.typography.labelSmall,
                            color = tint.badgeTextColor,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                    if (normPriority != LeadPriority.LOW) {
                        Surface(
                            color = tint.chipBgColor,
                            shape = ClayPillShape,
                            border = BorderStroke(1.dp, tint.borderColor.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = normPriority,
                                style = MaterialTheme.typography.labelSmall,
                                color = tint.accentColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            // Row 2: Prominent Phone Number + Deal Value
            Surface(
                color = tint.chipBgColor,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, tint.borderColor.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Phone,
                            contentDescription = "Phone number",
                            tint = tint.accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = displayPhone,
                            style = MaterialTheme.typography.bodyMedium,
                            color = tint.titleColor,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (lead.dealAmount > 0.0) {
                        Text(
                            text = PlatformUtils.formatInr(lead.dealAmount),
                            style = MaterialTheme.typography.titleSmall,
                            color = Color(0xFF2E7D32),
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // Row 3: Location & IST Timestamps
            if (lead.location.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = tint.mutedColor,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = lead.location,
                        style = MaterialTheme.typography.bodySmall,
                        color = tint.bodyColor,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (createdAtIst.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccessTime,
                        contentDescription = null,
                        tint = tint.mutedColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = createdAtIst,
                        style = MaterialTheme.typography.labelMedium,
                        color = tint.bodyColor,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (followupIst.isNotBlank()) {
                val isOverdue = LeadTimeUtils.isFollowupOverdueIst(lead.nextFollowupRaw)
                val isToday = LeadTimeUtils.isFollowupDueTodayIst(lead.nextFollowupRaw)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EventAvailable,
                        contentDescription = null,
                        tint = if (isOverdue || isToday) Color(0xFFC62828) else tint.accentColor,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = buildString {
                            append("Follow-up: ")
                            append(followupIst)
                            if (isOverdue) append(" (Overdue)")
                            else if (isToday) append(" (Today)")
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isOverdue || isToday) Color(0xFFC62828) else tint.titleColor,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (lead.notes.isNotBlank()) {
                Text(
                    text = lead.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = tint.mutedColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Row 4: Compact Direct Call & WhatsApp Buttons + Details chevron (48dp touch height)
            CompactCallWhatsAppRow(
                leadId = lead.id,
                leadName = lead.name,
                rawPhone = lead.phone,
                testTagPrefix = "lead_card",
                onCallClick = {
                    if (LeadContactUtils.openDialer(context, lead.phone)) {
                        onCallLogged()
                    }
                },
                onWhatsAppClick = {
                    val msg = "Namaste ${lead.name}, reaching out from Magic Lock regarding your dealership & product inquiry."
                    if (LeadContactUtils.openWhatsAppIndia(context, lead.phone, msg)) {
                        onWhatsAppLogged()
                    }
                },
                onOpenDetailClick = onOpenDetail
            )
        }
    }
}

@Composable
private fun CompactCallWhatsAppRow(
    leadId: Int,
    leadName: String,
    rawPhone: String,
    testTagPrefix: String,
    onCallClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    onOpenDetailClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onCallClick,
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF1B5E20),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("${testTagPrefix}_call_$leadId")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Call,
                    contentDescription = "Call $leadName",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Call",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }

        Surface(
            onClick = onWhatsAppClick,
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF128C7E),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("${testTagPrefix}_whatsapp_$leadId")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Chat,
                    contentDescription = "WhatsApp $leadName",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "WhatsApp",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }

        Surface(
            onClick = onOpenDetailClick,
            shape = RoundedCornerShape(12.dp),
            color = Color(0xF2FFFFFF),
            border = BorderStroke(1.dp, Color(0x33141619)),
            modifier = Modifier
                .height(48.dp)
                .testTag("${testTagPrefix}_open_$leadId")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Details",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF141619),
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Open lead details",
                    tint = Color(0xFF141619),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
