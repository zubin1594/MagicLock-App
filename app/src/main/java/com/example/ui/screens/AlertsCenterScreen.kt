package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.api.BroadcastItem
import com.example.ui.components.BentoCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.BerryRose
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.RoyalBlue
import com.example.util.PlatformUtils

@Composable
fun AlertsCenterScreen(
    broadcasts: List<BroadcastItem>,
    onMarkRead: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = InkPrimary)
                }
                Column {
                    Text("Broadcast Alerts", style = MaterialTheme.typography.headlineMedium, color = InkPrimary)
                    Text("${broadcasts.count { !it.isRead }} unread partner updates", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                }
            }
        }
        item {
            Image(
                painter = painterResource(id = R.drawable.img_broadcast_banner_1798565650847),
                contentDescription = "Magic Lock partner announcements banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(22.dp))
            )
        }
        items(broadcasts, key = { it.id }) { alert ->
            val border = if (!alert.isRead) BerryRose.copy(alpha = 0.38f) else BrandTeal.copy(alpha = 0.12f)
            BentoCard(borderColor = border) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(alert.priority)
                        Text(alert.createdAt, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                    }
                    Text(alert.title, style = MaterialTheme.typography.titleMedium, color = InkPrimary, fontWeight = FontWeight.Bold)
                    Text(alert.message, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!alert.linkUrl.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = { PlatformUtils.openUrl(context, alert.linkUrl) },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = RoyalBlue)
                                Spacer(Modifier.width(4.dp))
                                Text(alert.linkLabel ?: "Open", color = RoyalBlue)
                            }
                        }
                        if (!alert.isRead) {
                            Button(
                                onClick = { onMarkRead(alert.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Rounded.DoneAll, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Mark Read")
                            }
                        }
                    }
                }
            }
        }
    }
}
