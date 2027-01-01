package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.location.Geocoder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.api.LocationPingRecord
import com.example.data.api.OrderItem
import com.example.data.api.UserProfile
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayCircleIconButton
import com.example.ui.components.ClayEmptyStateCard
import com.example.ui.components.ClayPillShape
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.ClaySecondaryButton
import com.example.ui.components.ClaySectionHeader
import com.example.ui.components.ClayStatusPill
import com.example.ui.components.ClayTextField
import com.example.ui.components.ClayTopHeader
import com.example.ui.components.PaperReceiptOrderCard
import com.example.ui.i18n.AppLocale
import com.example.ui.state.MainUiState
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.FieryCrimson
import com.example.ui.theme.FieryOrange
import com.example.ui.theme.MonoCodeStyle
import com.example.util.PlatformUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.tan

@Composable
fun DealersNetworkScreen(
    uiState: MainUiState,
    onOpenAlerts: () -> Unit,
    onRefresh: () -> Unit,
    onOpenAddDealer: () -> Unit,
    onRenewOrder: (OrderItem) -> Unit,
    onSendEmailPdf: (OrderItem, String) -> Unit,
    onToast: (String) -> Unit
) {
    var selectedDealerId by remember { mutableStateOf<Int?>(null) }
    val selectedDealer = remember(selectedDealerId, uiState.subDealers) {
        selectedDealerId?.let { id -> uiState.subDealers.firstOrNull { it.id == id } }
    }

    if (selectedDealer != null) {
        DealerDetailScreen(
            dealer = selectedDealer,
            uiState = uiState,
            onBack = { selectedDealerId = null },
            onRenewOrder = onRenewOrder,
            onSendEmailPdf = onSendEmailPdf,
            onToast = onToast
        )
    } else {
        DealersListScreen(
            uiState = uiState,
            onOpenAlerts = onOpenAlerts,
            onRefresh = onRefresh,
            onOpenAddDealer = onOpenAddDealer,
            onSelectDealer = { selectedDealerId = it.id }
        )
    }
}

@Composable
private fun DealersListScreen(
    uiState: MainUiState,
    onOpenAlerts: () -> Unit,
    onRefresh: () -> Unit,
    onOpenAddDealer: () -> Unit,
    onSelectDealer: (UserProfile) -> Unit
) {
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    var searchQuery by remember { mutableStateOf("") }

    val subDealers = uiState.subDealers
    val filteredDealers = remember(subDealers, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) subDealers
        else subDealers.filter { d ->
            d.fullName.lowercase().contains(q) ||
                d.userCode.lowercase().contains(q) ||
                d.phone.lowercase().contains(q) ||
                d.email.lowercase().contains(q) ||
                d.state.lowercase().contains(q) ||
                d.address.lowercase().contains(q)
        }
    }

    val dealerIds = remember(subDealers) { subDealers.map { it.id }.toSet() }
    val subDealerOrdersCount = remember(uiState.orders, dealerIds) {
        uiState.orders.count { it.createdBy in dealerIds }
    }
    val activeGpsCount = remember(subDealers, uiState.dealerLocations) {
        subDealers.count { d ->
            val loc = findLatestLocationForDealer(d, uiState.dealerLocations)
            hasValidCoordinates(loc?.latitude, loc?.longitude) || hasValidCoordinates(d.latitude, d.longitude)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dealers_network_list"),
        contentPadding = PaddingValues(bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ClayTopHeader(
                title = s.dealersTabTitle,
                subtitle = s.dealersTabSubtitle,
                unreadCount = uiState.unreadBroadcastCount,
                avatarModel = uiState.user?.effectivePhotoUrl ?: uiState.session.avatarUri,
                onBellClick = onOpenAlerts,
                trailing = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ClayCircleIconButton(
                            icon = Icons.Rounded.Refresh,
                            contentDescription = s.refresh,
                            onClick = onRefresh,
                            testTag = "dealers_refresh_button"
                        )
                        ClayCircleIconButton(
                            icon = Icons.Rounded.PersonAdd,
                            contentDescription = s.addDealerButton,
                            onClick = onOpenAddDealer,
                            iconTint = palette.accentPrimary,
                            testTag = "dealers_add_header_button"
                        )
                    }
                }
            )
        }

        // Summary KPI strip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DealerMetricBox(
                    label = s.totalDealersKpi,
                    value = subDealers.size.toString(),
                    modifier = Modifier.weight(1f)
                )
                DealerMetricBox(
                    label = s.activeGpsKpi,
                    value = activeGpsCount.toString(),
                    modifier = Modifier.weight(1f)
                )
                DealerMetricBox(
                    label = s.networkOrdersKpi,
                    value = subDealerOrdersCount.toString(),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Search + Add Dealer CTA
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ClayTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = "",
                    placeholder = s.searchDealersPlaceholder,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = palette.inkSecondary
                        )
                    },
                    testTag = "dealers_search_input"
                )
                ClayPrimaryButton(
                    text = s.addDealerButton,
                    icon = Icons.Rounded.Add,
                    onClick = onOpenAddDealer,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "dealers_add_cta_button"
                )
            }
        }

        if (filteredDealers.isEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    ClayEmptyStateCard(
                        icon = Icons.Rounded.Storefront,
                        title = s.noDealersTitle,
                        subtitle = s.noDealersSubtitle,
                        actionText = s.addDealerButton,
                        onAction = onOpenAddDealer
                    )
                }
            }
        } else {
            itemsIndexed(
                items = filteredDealers,
                key = { idx, dealer -> "dealer_${idx}_${dealer.id}_${dealer.userCode}" }
            ) { _, dealer ->
                val dealerOrders = remember(uiState.orders, dealer.id, dealer.fullName) {
                    ordersForDealer(dealer, uiState.orders)
                }
                val liveLoc = remember(uiState.dealerLocations, dealer.id, dealer.fullName) {
                    findLatestLocationForDealer(dealer, uiState.dealerLocations)
                }
                val hasCoords = hasValidCoordinates(liveLoc?.latitude, liveLoc?.longitude) ||
                    hasValidCoordinates(dealer.latitude, dealer.longitude)
                DealerDirectoryCard(
                    dealer = dealer,
                    ordersCount = dealerOrders.size,
                    totalSales = dealerOrders.sumOf { it.amountCharged },
                    hasLiveGps = hasCoords,
                    locationLabel = buildDeduplicatedAddress(
                        liveLoc?.city,
                        liveLoc?.state,
                        if (liveLoc == null) dealer.city else null,
                        if (liveLoc == null) dealer.state else null
                    ).ifBlank { dealer.state },
                    onClick = { onSelectDealer(dealer) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
    }
}

@Composable
private fun DealerMetricBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val palette = ClayTheme.colors
    ClayCard(
        elevation = 8.dp,
        contentPadding = PaddingValues(12.dp),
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
            color = palette.accentPrimary,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun DealerDirectoryCard(
    dealer: UserProfile,
    ordersCount: Int,
    totalSales: Double,
    hasLiveGps: Boolean,
    locationLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = ClayTheme.colors
    val s = AppLocale.strings

    ClayCard(
        elevation = 10.dp,
        contentPadding = PaddingValues(16.dp),
        onClick = onClick,
        testTag = "dealer_card_${dealer.id}",
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DealerAvatar(photoUrl = dealer.effectivePhotoUrl, size = 50.dp)

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = dealer.fullName.ifBlank { "Dealer #${dealer.id}" },
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.inkPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (hasLiveGps) {
                        ClayStatusPill(
                            text = s.liveGpsBadge,
                            backgroundColor = palette.accentSoftBg,
                            contentColor = palette.accentPrimary
                        )
                    }
                }
                Text(
                    text = listOf(dealer.userCode, dealer.phone).filter { it.isNotBlank() }.joinToString(" · "),
                    style = MonoCodeStyle,
                    color = palette.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (locationLabel.isNotBlank()) {
                    Row(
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
                            text = locationLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.inkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = s.dealerDetailTitle,
                tint = palette.inkSecondary
            )
        }

        Spacer(Modifier.height(10.dp))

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
                text = "${s.kpiTotalOrders}: $ordersCount",
                style = MaterialTheme.typography.labelMedium,
                color = palette.inkPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = PlatformUtils.formatInr(totalSales),
                style = MaterialTheme.typography.titleSmall,
                color = palette.accentPrimary,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun DealerDetailScreen(
    dealer: UserProfile,
    uiState: MainUiState,
    onBack: () -> Unit,
    onRenewOrder: (OrderItem) -> Unit,
    onSendEmailPdf: (OrderItem, String) -> Unit,
    onToast: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val dealerOrders = remember(uiState.orders, dealer.id, dealer.fullName) {
        ordersForDealer(dealer, uiState.orders)
    }
    val totalSales = remember(dealerOrders) { dealerOrders.sumOf { it.amountCharged } }
    val latestLoc = remember(uiState.dealerLocations, dealer.id, dealer.fullName) {
        findLatestLocationForDealer(dealer, uiState.dealerLocations)
    }

    val (resolvedLat, resolvedLng, isLiveGps) = remember(latestLoc, dealer.latitude, dealer.longitude) {
        when {
            hasValidCoordinates(latestLoc?.latitude, latestLoc?.longitude) ->
                Triple<Double?, Double?, Boolean>(latestLoc?.latitude, latestLoc?.longitude, true)
            hasValidCoordinates(dealer.latitude, dealer.longitude) ->
                Triple<Double?, Double?, Boolean>(dealer.latitude, dealer.longitude, true)
            else ->
                Triple<Double?, Double?, Boolean>(null, null, false)
        }
    }

    var reverseGeocodedAddress by remember(resolvedLat, resolvedLng) { mutableStateOf<String?>(null) }
    LaunchedEffect(resolvedLat, resolvedLng) {
        val lat = resolvedLat
        val lng = resolvedLng
        if (lat != null && lng != null) {
            reverseGeocodedAddress = withContext(Dispatchers.IO) {
                reverseGeocodeCleanAddress(context, lat, lng)
            }
        } else {
            reverseGeocodedAddress = null
        }
    }

    val cleanAddressText = remember(reverseGeocodedAddress, latestLoc, dealer) {
        val fromGeo = reverseGeocodedAddress?.trim().orEmpty()
        val fromPing = if (latestLoc != null) {
            buildDeduplicatedAddress(latestLoc.addressLabel, latestLoc.city, latestLoc.state)
        } else ""
        val fromProfile = buildDeduplicatedAddress(dealer.address, dealer.city, dealer.state)
        when {
            fromGeo.isNotBlank() -> fromGeo
            fromPing.isNotBlank() -> fromPing
            fromProfile.isNotBlank() -> fromProfile
            else -> ""
        }
    }

    val lastSeenTimestamp = remember(latestLoc, dealer.lastSeenAt) {
        latestLoc?.effectiveTimestamp?.takeIf { it.isNotBlank() }
            ?: dealer.lastSeenAt?.trim()?.takeIf { it.isNotEmpty() }.orEmpty()
    }

    val coordsAndTimeLine = remember(resolvedLat, resolvedLng, lastSeenTimestamp) {
        val coordsStr = if (resolvedLat != null && resolvedLng != null) {
            "${String.format(Locale.US, "%.5f", resolvedLat)}, ${String.format(Locale.US, "%.5f", resolvedLng)}"
        } else ""
        listOf(coordsStr, lastSeenTimestamp)
            .filter { it.isNotBlank() }
            .joinToString("  ·  ")
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dealer_detail_screen"),
        contentPadding = PaddingValues(bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Header with Back Button
        item {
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
                    testTag = "dealer_detail_back_button"
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = dealer.fullName.ifBlank { s.dealerDetailTitle },
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.inkPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = listOf(dealer.userCode, dealer.state).filter { it.isNotBlank() }.joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Dealer Profile & Quick Contact Card
        item {
            ClayCard(
                elevation = 10.dp,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.padding(horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    DealerAvatar(photoUrl = dealer.effectivePhotoUrl, size = 58.dp)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = dealer.fullName,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.inkPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (dealer.userCode.isNotBlank()) {
                            Text(
                                text = dealer.userCode,
                                style = MonoCodeStyle,
                                color = palette.accentPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (dealer.email.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Rounded.Email, null, tint = palette.inkMuted, modifier = Modifier.size(13.dp))
                                Text(
                                    text = dealer.email,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.inkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ClaySecondaryButton(
                        text = s.call,
                        icon = Icons.Rounded.Call,
                        onClick = { PlatformUtils.openDialer(context, dealer.phone) },
                        enabled = dealer.phone.isNotBlank(),
                        modifier = Modifier.weight(1f),
                        testTag = "dealer_detail_call"
                    )
                    ClaySecondaryButton(
                        text = s.whatsapp,
                        icon = Icons.Rounded.Chat,
                        contentColor = palette.accentPrimary,
                        onClick = { PlatformUtils.openWhatsAppChat(context, dealer.phone) },
                        enabled = dealer.phone.isNotBlank(),
                        modifier = Modifier.weight(1f),
                        testTag = "dealer_detail_whatsapp"
                    )
                }
            }
        }

        // Live Location Map Preview Card with 4-sided soft fade vignette blending seamlessly into card
        item {
            ClayCard(
                elevation = 12.dp,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.padding(horizontal = 20.dp)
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
                            imageVector = Icons.Rounded.Map,
                            contentDescription = null,
                            tint = palette.accentPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = s.liveLocationPreviewTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.inkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    ClayStatusPill(
                        text = if (isLiveGps) s.liveGpsBadge else s.territoryAreaBadge,
                        backgroundColor = palette.accentSoftBg,
                        contentColor = palette.accentPrimary
                    )
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = cleanAddressText.ifBlank {
                        if (s.isHi) "लोकेशन अभी साझा नहीं की गई है" else "Location not shared yet"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkPrimary,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (coordsAndTimeLine.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = coordsAndTimeLine,
                        style = MonoCodeStyle,
                        color = palette.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.height(10.dp))

                FadedLeafletMapPreview(
                    latitude = resolvedLat,
                    longitude = resolvedLng,
                    isDark = palette.isDark,
                    blendColor = if (palette.isDark) Color(0xFF0C0C0C) else Color(0xFFFFFFFF),
                    tapHint = s.tapMapToOpenDirections,
                    notSharedLabel = if (s.isHi) "लोकेशन अभी साझा नहीं की गई है" else "Location not shared yet",
                    onOpenExternalMaps = {
                        val lat = resolvedLat
                        val lng = resolvedLng
                        if (lat != null && lng != null) {
                            openInGoogleMaps(context, lat, lng)
                        }
                    }
                )
            }
        }

        // Punched Orders Header + Totals Strip
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ClaySectionHeader(
                    title = "${s.dealerPunchedOrdersTitle} (${dealerOrders.size})"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DealerMetricBox(
                        label = s.kpiTotalOrders,
                        value = dealerOrders.size.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    DealerMetricBox(
                        label = s.kpiTotalSales,
                        value = PlatformUtils.formatInr(totalSales),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (dealerOrders.isEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    ClayEmptyStateCard(
                        icon = Icons.Rounded.ReceiptLong,
                        title = s.noOrdersTitle,
                        subtitle = s.dealerNoOrdersYet
                    )
                }
            }
        } else {
            itemsIndexed(
                items = dealerOrders,
                key = { idx, order -> "dord_${idx}_${order.id}_${order.orderNumber}" }
            ) { _, order ->
                PaperReceiptOrderCard(
                    order = order,
                    baseUrl = uiState.session.baseUrl,
                    isSendingEmailPdf = uiState.isSendingEmailPdf,
                    onEmailPdf = { pdfUrl -> onSendEmailPdf(order, pdfUrl) },
                    onDownloadPdf = { pdfUrl ->
                        val shortId = PlatformUtils.shortNumericOrderId(order.orderNumber, order.id)
                        val ok = PlatformUtils.downloadFileToStorage(
                            context = context,
                            url = pdfUrl,
                            fileName = "MagicLock_Order_$shortId.pdf",
                            title = "Magic Lock Order #$shortId",
                            authToken = uiState.session.token
                        )
                        onToast(if (ok) s.downloadPdf else s.loading)
                    },
                    onSharePdf = { pdfUrl ->
                        val shortId = PlatformUtils.shortNumericOrderId(order.orderNumber, order.id)
                        scope.launch {
                            PlatformUtils.downloadAndSharePdf(
                                context = context,
                                pdfUrl = pdfUrl,
                                fileName = "MagicLock_Order_$shortId.pdf",
                                subject = "Magic Lock Order #$shortId",
                                authToken = uiState.session.token,
                                fallbackMessage = "Magic Lock Order #$shortId · ${order.customerName} · ${PlatformUtils.formatInr(order.amountCharged)}\n$pdfUrl"
                            )
                        }
                    },
                    onRenew = { onRenewOrder(order) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
    }
}

private data class SlippyTileAnchor(
    val centerX: Int,
    val centerY: Int,
    val fracX: Float,
    val fracY: Float
)

/**
 * Native Compose Slippy Map tile renderer (zero WebView / zero Chromium errors).
 * Loads CartoDB Dark Matter (@2x) in Dark Mode and CartoDB Voyager (@2x) in Light Mode
 * with automatic OpenStreetMap fallback, sub-pixel coordinate centering, pulsing orange/crimson
 * marker pin, explicit 200.dp height, and a subtle outer 15%–18% 4-side edge fade vignette.
 */
@Composable
private fun FadedLeafletMapPreview(
    latitude: Double?,
    longitude: Double?,
    isDark: Boolean,
    blendColor: Color,
    tapHint: String,
    notSharedLabel: String,
    onOpenExternalMaps: () -> Unit
) {
    val palette = ClayTheme.colors
    val context = LocalContext.current
    val hasValidCoords = hasValidCoordinates(latitude, longitude)

    val darkTileFilter = remember(isDark) {
        if (isDark) {
            // Boost Dark Matter road & label legibility slightly so map stays crisp on #0C0C0C
            ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        1.22f, 0f, 0f, 0f, 8f,
                        0f, 1.22f, 0f, 0f, 8f,
                        0f, 0f, 1.22f, 0f, 8f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
        } else {
            null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (isDark) Color(0xFF141416) else Color(0xFFEAECEF))
            .border(1.dp, palette.rimBorder, RoundedCornerShape(18.dp))
            .testTag("dealer_live_map_preview")
    ) {
        if (hasValidCoords && latitude != null && longitude != null) {
            val zoom = 14
            val tileCount = 1 shl zoom
            val tileSizeDp = 256.dp

            val tileAnchor = remember(latitude, longitude) {
                val clampedLat = latitude.coerceIn(-85.05112878, 85.05112878)
                val xFloat = (longitude + 180.0) / 360.0 * tileCount
                val latRad = Math.toRadians(clampedLat)
                val yFloat = (1.0 - ln(tan(latRad) + 1.0 / cos(latRad)) / Math.PI) / 2.0 * tileCount
                val cx = floor(xFloat).toInt()
                val cy = floor(yFloat).toInt()
                SlippyTileAnchor(
                    centerX = cx,
                    centerY = cy,
                    fracX = (xFloat - cx).toFloat(),
                    fracY = (yFloat - cy).toFloat()
                )
            }
            val centerTileX = tileAnchor.centerX
            val centerTileY = tileAnchor.centerY
            val shiftX = tileSizeDp * (0.5f - tileAnchor.fracX)
            val shiftY = tileSizeDp * (0.5f - tileAnchor.fracY)

            // 3x3 retina Slippy Map tile grid centered exactly on (latitude, longitude)
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .requiredSize(tileSizeDp * 3)
                        .offset(x = shiftX, y = shiftY)
                ) {
                    for (dy in -1..1) {
                        Row {
                            for (dx in -1..1) {
                                val tx = Math.floorMod(centerTileX + dx, tileCount)
                                val ty = (centerTileY + dy).coerceIn(0, tileCount - 1)
                                val sub = when (Math.floorMod(tx + ty, 4)) {
                                    0 -> "a"
                                    1 -> "b"
                                    2 -> "c"
                                    else -> "d"
                                }
                                val primaryUrl = if (isDark) {
                                    "https://$sub.basemaps.cartocdn.com/dark_all/$zoom/$tx/$ty@2x.png"
                                } else {
                                    "https://$sub.basemaps.cartocdn.com/rastertiles/voyager/$zoom/$tx/$ty@2x.png"
                                }
                                val osmFallbackUrl = "https://tile.openstreetmap.org/$zoom/$tx/$ty.png"

                                var useOsmFallback by remember(primaryUrl) { mutableStateOf(false) }
                                val activeUrl = if (useOsmFallback) osmFallbackUrl else primaryUrl

                                val req = remember(activeUrl) {
                                    ImageRequest.Builder(context)
                                        .data(activeUrl)
                                        .addHeader("User-Agent", "MagicLockDealerApp/1.0 (https://magiclockdc.com)")
                                        .crossfade(true)
                                        .build()
                                }

                                AsyncImage(
                                    model = req,
                                    contentDescription = null,
                                    contentScale = ContentScale.FillBounds,
                                    colorFilter = if (!useOsmFallback) darkTileFilter else null,
                                    onError = {
                                        if (!useOsmFallback) {
                                            useOsmFallback = true
                                        }
                                    },
                                    modifier = Modifier.requiredSize(tileSizeDp)
                                )
                            }
                        }
                    }
                }
            }

            // Animated fiery orange-to-crimson GPS marker pin anchored at exact coordinate center
            val pulseTransition = rememberInfiniteTransition(label = "dealerMapPinPulse")
            val pulseScaleState = pulseTransition.animateFloat(
                initialValue = 0.85f,
                targetValue = 1.9f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1700, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "dealerMapPulseScale"
            )
            val pulseAlphaState = pulseTransition.animateFloat(
                initialValue = 0.55f,
                targetValue = 0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1700, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "dealerMapPulseAlpha"
            )

            Box(
                modifier = Modifier.align(Alignment.Center),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .graphicsLayer {
                            val s = pulseScaleState.value
                            scaleX = s
                            scaleY = s
                            alpha = pulseAlphaState.value
                        }
                        .clip(CircleShape)
                        .background(FieryOrange)
                )
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .shadow(6.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(FieryOrange, FieryCrimson)))
                        .border(2.5.dp, Color.White, CircleShape)
                )
            }

            // 4-sided edge vignette fading ONLY the outer 15%–18% so the middle 65%–70% stays crystal clear
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.00f to blendColor.copy(alpha = 0.90f),
                            0.16f to Color.Transparent,
                            0.82f to Color.Transparent,
                            1.00f to blendColor.copy(alpha = 0.92f)
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0.00f to blendColor.copy(alpha = 0.88f),
                            0.15f to Color.Transparent,
                            0.85f to Color.Transparent,
                            1.00f to blendColor.copy(alpha = 0.88f)
                        )
                    )
            )

            // Full-map tap target + crisp Google Maps pill
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(onClick = onOpenExternalMaps),
                contentAlignment = Alignment.BottomCenter
            ) {
                Row(
                    modifier = Modifier
                        .padding(bottom = 10.dp)
                        .clip(ClayPillShape)
                        .background(if (palette.isDark) Color(0xCC0E0E10) else Color(0xEBFFFFFF))
                        .border(1.dp, palette.accentRing.copy(alpha = 0.72f), ClayPillShape)
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = FieryOrange,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = tapHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            // Clean native empty/fallback state when coordinates are missing or WebView fails
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                palette.accentSoftBg.copy(alpha = 0.45f),
                                blendColor
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(palette.accentSoftBg)
                            .border(1.dp, palette.accentRing.copy(alpha = 0.65f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = FieryOrange,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        text = notSharedLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun DealerAvatar(
    photoUrl: String?,
    size: androidx.compose.ui.unit.Dp
) {
    val palette = ClayTheme.colors
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(palette.accentSoftBg)
            .border(1.5.dp, palette.accentRing.copy(alpha = 0.65f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (!photoUrl.isNullOrBlank()) {
            AsyncImage(
                model = photoUrl,
                contentDescription = "Dealer photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = null,
                tint = FieryCrimson,
                modifier = Modifier.size(size * 0.52f)
            )
        }
    }
}

private fun ordersForDealer(dealer: UserProfile, allOrders: List<OrderItem>): List<OrderItem> {
    return allOrders.filter { order ->
        (dealer.id > 0 && order.createdBy == dealer.id) ||
            (dealer.fullName.isNotBlank() && order.createdByName.equals(dealer.fullName, ignoreCase = true))
    }
}

private fun hasValidCoordinates(lat: Double?, lng: Double?): Boolean {
    if (lat == null || lng == null) return false
    if (!lat.isFinite() || !lng.isFinite()) return false
    if (lat !in -90.0..90.0 || lng !in -180.0..180.0) return false
    return !(lat == 0.0 && lng == 0.0)
}

/**
 * Joins address / city / state parts while removing duplicate comma-separated tokens
 * (case-insensitively) so "Mumbai, Maharashtra" is never duplicated twice.
 */
private fun buildDeduplicatedAddress(vararg rawParts: String?): String {
    val seen = LinkedHashSet<String>()
    val result = mutableListOf<String>()
    rawParts.forEach { raw ->
        raw.orEmpty()
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .forEach { token ->
                val key = token.lowercase(Locale.US)
                if (seen.add(key)) {
                    result.add(token)
                }
            }
    }
    return result.joinToString(", ")
}

@Suppress("DEPRECATION")
private fun reverseGeocodeCleanAddress(context: Context, lat: Double, lng: Double): String? {
    if (!Geocoder.isPresent()) return null
    return runCatching {
        val geocoder = Geocoder(context, Locale.getDefault())
        val address = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            var resolved: android.location.Address? = null
            val latch = java.util.concurrent.CountDownLatch(1)
            geocoder.getFromLocation(lat, lng, 1) { list ->
                resolved = list.firstOrNull()
                latch.countDown()
            }
            latch.await(2500, java.util.concurrent.TimeUnit.MILLISECONDS)
            resolved
        } else {
            geocoder.getFromLocation(lat, lng, 1)?.firstOrNull()
        } ?: return null

        val streetOrArea = address.subLocality?.takeIf { it.isNotBlank() }
            ?: address.thoroughfare?.takeIf { it.isNotBlank() }
            ?: address.featureName?.takeIf { it.isNotBlank() && it != address.locality }
        val city = address.locality ?: address.subAdminArea
        val state = address.adminArea
        buildDeduplicatedAddress(streetOrArea, city, state).ifBlank {
            buildDeduplicatedAddress(address.getAddressLine(0))
        }.takeIf { it.isNotBlank() }
    }.getOrNull()
}

private fun findLatestLocationForDealer(
    dealer: UserProfile,
    locations: List<LocationPingRecord>
): LocationPingRecord? {
    val matches = locations.filter { loc ->
        (dealer.id > 0 && loc.userId == dealer.id) ||
            (dealer.fullName.isNotBlank() && loc.userName.equals(dealer.fullName, ignoreCase = true))
    }
    return matches.firstOrNull { hasValidCoordinates(it.latitude, it.longitude) } ?: matches.firstOrNull()
}

private fun openInGoogleMaps(context: Context, lat: Double, lng: Double) {
    val geoUri = Uri.parse("geo:$lat,$lng?q=$lat,$lng")
    val mapIntent = Intent(Intent.ACTION_VIEW, geoUri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching {
        context.startActivity(mapIntent)
    }.onFailure {
        val webUri = Uri.parse("https://maps.google.com/?q=$lat,$lng")
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, webUri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
}
