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
import androidx.compose.foundation.lazy.items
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
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SoftBlueTint
import com.example.util.PlatformUtils

@Composable
fun AlertsCenterScreen(
    broadcasts: List<BroadcastItem>,
    onMarkRead: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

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
                        contentDescription = "Back",
                        onClick = onBack,
                        testTag = "alerts_back_button"
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Broadcast Alerts",
                            style = MaterialTheme.typography.headlineMedium,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${broadcasts.count { !it.isRead }} unread announcements",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }
            }

            if (broadcasts.isEmpty()) {
                item {
                    ClayEmptyStateCard(
                        icon = Icons.Rounded.Campaign,
                        title = "No broadcast alerts",
                        subtitle = "Official Magic Lock announcements from /broadcasts.php will appear here.",
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            } else {
                items(broadcasts, key = { it.id }) { alert ->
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
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            if (!alert.isRead) {
                                ClayStatusPill(
                                    text = if (alert.priority.equals("High", true)) "Urgent" else "New",
                                    backgroundColor = if (alert.priority.equals("High", true)) ErrorContainer else SoftBlueTint,
                                    contentColor = if (alert.priority.equals("High", true)) ErrorCrimson else RoyalNavy
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = alert.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = alert.createdAt,
                            style = MaterialTheme.typography.labelSmall,
                            color = InkMuted
                        )
                        if (!alert.linkUrl.isNullOrBlank()) {
                            Spacer(Modifier.height(10.dp))
                            ClaySecondaryButton(
                                text = alert.linkLabel?.ifBlank { "Open Link" } ?: "Open Link",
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
