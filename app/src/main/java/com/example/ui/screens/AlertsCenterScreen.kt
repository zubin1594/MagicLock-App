package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.api.BroadcastItem
import com.example.ui.components.BentoCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SquareShape2
import com.example.ui.components.StatusPill
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrutalBorderStrong
import com.example.ui.theme.CharcoalHigh
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CoolGrey
import com.example.ui.theme.GlossyRed
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.NeonAquaBright
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StatusInfoFg
import com.example.util.PlatformUtils
import java.util.Locale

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
            .background(ObsidianBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .background(CharcoalSurface, SquareShape2)
                        .border(2.dp, BrutalBorderStrong, SquareShape2)
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = PureWhite
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        "BROADCAST ALERTS",
                        style = MaterialTheme.typography.headlineSmall,
                        color = PureWhite,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp
                    )
                    Text(
                        "${broadcasts.count { !it.isRead }} UNREAD PARTNER UPDATES",
                        style = MaterialTheme.typography.labelSmall,
                        color = CoolGrey
                    )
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
                    .border(2.dp, NeonAqua, SquareShape2)
            )
        }
        if (broadcasts.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "NO BROADCAST ALERTS",
                    subtitle = "Official notices from Magic Lock HQ will appear here.",
                    icon = Icons.Rounded.NotificationsOff,
                    accentColor = NeonAqua
                )
            }
        } else {
            items(broadcasts, key = { it.id }) { alert ->
                val border = if (!alert.isRead) GlossyRed else BrutalBorderStrong
                BentoCard(borderColor = border, shadowOffset = 3.dp) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(alert.priority)
                            Text(
                                alert.createdAt.uppercase(Locale.US),
                                style = MaterialTheme.typography.labelSmall,
                                color = CoolGrey
                            )
                        }
                        Text(
                            alert.title.uppercase(Locale.US),
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            alert.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CoolGrey
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!alert.linkUrl.isNullOrBlank()) {
                                Surface(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clickable { PlatformUtils.openUrl(context, alert.linkUrl) },
                                    shape = SquareShape2,
                                    color = CharcoalHigh,
                                    border = BorderStroke(2.dp, StatusInfoFg)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.OpenInNew,
                                            contentDescription = null,
                                            tint = StatusInfoFg,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            (alert.linkLabel ?: "OPEN").uppercase(Locale.US),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = StatusInfoFg,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                            if (!alert.isRead) {
                                Surface(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clickable { onMarkRead(alert.id) },
                                    shape = SquareShape2,
                                    color = BrandTeal,
                                    border = BorderStroke(2.dp, NeonAquaBright)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.DoneAll,
                                            contentDescription = null,
                                            tint = PureWhite,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            "MARK READ",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = PureWhite,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
