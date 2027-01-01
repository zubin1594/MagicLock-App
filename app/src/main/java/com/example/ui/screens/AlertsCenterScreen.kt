package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.api.BroadcastItem
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayCircleIconButton
import com.example.ui.components.ClayEmptyStateCard
import com.example.ui.components.ClaySecondaryButton
import com.example.ui.components.ClayStatusPill
import com.example.ui.i18n.AppLocale
import com.example.ui.theme.ClayTheme
import com.example.util.PlatformUtils

@Composable
fun AlertsCenterScreen(
    broadcasts: List<BroadcastItem>,
    onMarkRead: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"
    val unreadCount = broadcasts.count { !it.isRead }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ClayCircleIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = s.back,
                        onClick = onBack,
                        testTag = "alerts_back_button"
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = s.broadcastAlerts,
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.inkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isHi) "$unreadCount अपठित घोषणाएं" else "$unreadCount unread announcements",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                    }
                }
            }

            if (broadcasts.isEmpty()) {
                item {
                    ClayEmptyStateCard(
                        icon = Icons.Rounded.Campaign,
                        title = s.noAlertsTitle,
                        subtitle = s.noAlertsSubtitle,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            } else {
                itemsIndexed(broadcasts, key = { idx, alert -> "alert_${idx}_${alert.id}" }) { _, alert ->
                    ClayCard(
                        elevation = if (alert.isRead) 6.dp else 12.dp,
                        contentPadding = PaddingValues(18.dp),
                        onClick = { if (!alert.isRead) onMarkRead(alert.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = alert.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.inkPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            if (!alert.isRead) {
                                ClayStatusPill(
                                    text = if (alert.priority.equals("High", true)) {
                                        if (isHi) "अत्यावश्यक" else "Urgent"
                                    } else {
                                        s.leadStatusNew
                                    },
                                    backgroundColor = if (alert.priority.equals("High", true)) palette.errorPillBg else palette.accentSoftBg,
                                    contentColor = if (alert.priority.equals("High", true)) palette.errorPillFg else palette.accentPrimary
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = alert.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.inkSecondary
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = alert.createdAt,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.inkMuted
                        )
                        if (!alert.linkUrl.isNullOrBlank()) {
                            Spacer(Modifier.height(10.dp))
                            ClaySecondaryButton(
                                text = alert.linkLabel?.ifBlank { if (isHi) "लिंक खोलें" else "Open Link" }
                                    ?: if (isHi) "लिंक खोलें" else "Open Link",
                                icon = Icons.Rounded.OpenInNew,
                                onClick = {
                                    if (!alert.isRead) onMarkRead(alert.id)
                                    PlatformUtils.openUrl(context, alert.linkUrl)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
