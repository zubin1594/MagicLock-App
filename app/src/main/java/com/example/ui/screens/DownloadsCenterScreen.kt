package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.api.DownloadItem
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayCircleIconButton
import com.example.ui.components.ClayEmptyStateCard
import com.example.ui.components.ClayFilterChip
import com.example.ui.components.ClayIconBadge
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.ClaySecondaryButton
import com.example.ui.components.ClayStatusPill
import com.example.ui.i18n.AppLocale
import com.example.ui.theme.AccentCrimson
import com.example.ui.theme.AccentDeepRed
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.ClayTheme
import com.example.util.PlatformUtils

private val DOWNLOAD_CATEGORIES = listOf("All", "Videos", "Brochures", "PDF Manuals")

/**
 * Media & Docs Downloads Center (Profile -> Downloads):
 * Fetches cPanel hosted videos, brochures, and PDF manuals from GET ${BASE_URL}/downloads.php
 * and saves them directly to phone storage via Android DownloadManager.
 */
@Composable
fun DownloadsCenterScreen(
    downloads: List<DownloadItem>,
    isLoading: Boolean,
    authToken: String?,
    onRefresh: () -> Unit,
    onToast: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"
    var selectedCategory by remember { mutableStateOf("All") }

    LaunchedEffect(Unit) {
        if (downloads.isEmpty()) onRefresh()
    }

    val filtered = remember(downloads, selectedCategory) {
        if (selectedCategory == "All") downloads
        else downloads.filter { item ->
            val cat = "${item.category} ${item.fileType}".lowercase()
            when (selectedCategory) {
                "Videos" -> cat.contains("video") || cat.contains("mp4") || cat.contains("mov")
                "Brochures" -> cat.contains("brochure") || cat.contains("catalog") || cat.contains("flyer")
                "PDF Manuals" -> cat.contains("manual") || cat.contains("pdf") || cat.contains("guide")
                else -> true
            }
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
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        ClayCircleIconButton(
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = s.back,
                            onClick = onBack,
                            testTag = "downloads_back_button"
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = s.downloadsCenterTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = palette.inkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = s.downloadsCenterSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkSecondary
                            )
                        }
                    }
                    ClayCircleIconButton(
                        icon = Icons.Rounded.Refresh,
                        contentDescription = s.refresh,
                        onClick = onRefresh,
                        testTag = "downloads_refresh_button"
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DOWNLOAD_CATEGORIES.forEach { cat ->
                        val label = when (cat) {
                            "All" -> s.categoryAll
                            "Videos" -> s.categoryVideos
                            "Brochures" -> s.categoryBrochures
                            "PDF Manuals" -> s.categoryManuals
                            else -> cat
                        }
                        ClayFilterChip(
                            label = label,
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            testTag = "downloads_filter_${cat.lowercase().replace(" ", "_")}"
                        )
                    }
                }
            }

            if (isLoading && downloads.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = palette.accentPrimary)
                    }
                }
            } else if (filtered.isEmpty()) {
                item {
                    ClayEmptyStateCard(
                        icon = Icons.Rounded.FolderOpen,
                        title = s.noDownloadsTitle,
                        subtitle = s.noDownloadsSubtitle,
                        actionText = s.refresh,
                        onAction = onRefresh,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            } else {
                items(filtered, key = { "${it.id}_${it.fileUrl}" }) { item ->
                    val isVideo = item.fileType.equals("mp4", true) ||
                        item.category.contains("video", true) ||
                        item.fileUrl.endsWith(".mp4", true)
                    val isManual = item.category.contains("manual", true) || item.category.contains("guide", true)
                    val badgeColor = when {
                        isVideo -> AccentDeepRed
                        isManual -> AccentCrimson
                        else -> AccentOrange
                    }
                    val icon = when {
                        isVideo -> Icons.Rounded.PlayCircle
                        isManual -> Icons.Rounded.MenuBook
                        else -> Icons.Rounded.Description
                    }
                    val mime = when {
                        isVideo -> "video/mp4"
                        item.fileType.equals("jpg", true) || item.fileType.equals("png", true) -> "image/*"
                        else -> "application/pdf"
                    }
                    val ext = item.fileType.ifBlank { if (isVideo) "mp4" else "pdf" }
                    val fileName = "${item.title.take(32)}.$ext"

                    ClayCard(
                        elevation = 10.dp,
                        contentPadding = PaddingValues(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ClayIconBadge(
                                icon = icon,
                                backgroundColor = badgeColor,
                                iconTint = Color.White,
                                size = 44.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title.ifBlank { if (isHi) "मैजिक लॉक दस्तावेज़" else "Magic Lock Document" },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.inkPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (item.description.isNotBlank()) {
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = item.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.inkSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ClayStatusPill(
                                        text = item.category.ifBlank { ext.uppercase() },
                                        backgroundColor = palette.accentSoftBg,
                                        contentColor = palette.accentPrimary
                                    )
                                    if (item.fileSize.isNotBlank()) {
                                        ClayStatusPill(
                                            text = item.fileSize,
                                            backgroundColor = palette.inputSurface,
                                            contentColor = palette.inkSecondary
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ClayPrimaryButton(
                                text = s.downloadAction,
                                icon = Icons.Rounded.Download,
                                onClick = {
                                    val ok = PlatformUtils.downloadFileToStorage(
                                        context = context,
                                        url = item.fileUrl,
                                        fileName = fileName,
                                        title = item.title,
                                        mimeType = mime,
                                        authToken = authToken
                                    )
                                    onToast(
                                        if (ok) {
                                            if (isHi) "${item.title} डाउनलोड में सहेजा जा रहा है..."
                                            else "Saving ${item.title} to Downloads..."
                                        } else {
                                            if (isHi) "${item.title} खुल रहा है..."
                                            else "Opening ${item.title}..."
                                        }
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                testTag = "download_item_${item.id}"
                            )
                            ClaySecondaryButton(
                                text = s.openAction,
                                icon = Icons.Rounded.OpenInNew,
                                contentColor = palette.accentPrimary,
                                onClick = { PlatformUtils.openUrl(context, item.fileUrl) },
                                modifier = Modifier.weight(0.65f)
                            )
                        }
                    }
                }
            }
        }
    }
}
