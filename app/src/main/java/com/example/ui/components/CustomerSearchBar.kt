package com.example.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.data.api.ApiConfig
import com.example.data.api.OrderItem
import com.example.ui.i18n.AppLocale
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.FieryCrimson
import com.example.ui.theme.FieryDarkRed
import com.example.ui.theme.FieryOrange
import com.example.ui.theme.MonoCodeStyle
import com.example.util.PlatformUtils

enum class VoiceSearchLocale(val code: String, val label: String) {
    EN_IN("en-IN", "EN-IN"),
    HI_IN("hi-IN", "HI-IN")
}

/**
 * Real-time client-side filter over live customer/order records from /orders.php.
 * Matches Customer Name, Mobile Number, Order ID (short numeric & full),
 * New India Assurance Policy Number, or Locality (city/state/address/pin).
 */
fun filterCustomersByQuery(orders: List<OrderItem>, rawQuery: String): List<OrderItem> {
    val q = rawQuery.trim().lowercase()
    if (q.isEmpty()) return emptyList()
    return orders.filter { o ->
        val shortOrd = PlatformUtils.shortNumericOrderId(o.orderNumber, o.id).lowercase()
        o.customerName.lowercase().contains(q) ||
            o.customerPhone.lowercase().contains(q) ||
            o.orderNumber.lowercase().contains(q) ||
            shortOrd.contains(q) ||
            o.policyNumber.lowercase().contains(q) ||
            o.customerCity.lowercase().contains(q) ||
            o.customerState.lowercase().contains(q) ||
            o.customerAddress.lowercase().contains(q) ||
            o.customerPin.lowercase().contains(q) ||
            o.productName.lowercase().contains(q)
    }
}

/**
 * Sticky Global Customer Search Bar with native Android SpeechRecognizer voice input
 * supporting Indian English (en-IN) and Hindi (hi-IN).
 * Styled as a monochrome 4-corner peeled-glass pill with animated Orange+Dark Red listening pulse.
 */
@Composable
fun CustomerVoiceSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    isListening: Boolean,
    onListeningChange: (Boolean) -> Unit,
    voiceLocale: VoiceSearchLocale,
    onToggleVoiceLocale: () -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"

    val recognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull()
        } else null
    }

    DisposableEffect(recognizer) {
        onDispose {
            runCatching { recognizer?.destroy() }
        }
    }

    fun startVoiceRecognition() {
        val sr = recognizer
        if (sr == null) {
            onToast(
                if (isHi) "इस डिवाइस पर वॉइस खोज उपलब्ध नहीं है। कृपया टाइप करें।"
                else "Voice search is unavailable on this device. Please type your query."
            )
            return
        }
        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                onListeningChange(true)
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                onListeningChange(false)
            }
            override fun onError(error: Int) {
                onListeningChange(false)
                val msg = when (error) {
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                        if (isHi) "माइक्रोफ़ोन अनुमति अस्वीकृत। कृपया माइक एक्सेस चालू करें।"
                        else "Microphone permission denied. Please enable mic access."
                    SpeechRecognizer.ERROR_NO_MATCH ->
                        if (isHi) "समझ नहीं आया। दोबारा बोलने के लिए माइक टैप करें।"
                        else "Didn't catch that. Tap mic to speak again."
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                        if (isHi) "वॉइस खोज में नेटवर्क त्रुटि। कृपया टाइप करें।"
                        else "Network error during voice search. Please try typing."
                    else ->
                        if (isHi) "वॉइस खोज रुक गई। पुनः प्रयास के लिए माइक टैप करें।"
                        else "Voice search stopped. Tap mic to retry."
                }
                onToast(msg)
            }
            override fun onResults(results: Bundle?) {
                onListeningChange(false)
                val spoken = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                    .orEmpty()
                if (spoken.isNotBlank()) {
                    onQueryChange(spoken)
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                    .orEmpty()
                if (partial.isNotBlank()) {
                    onQueryChange(partial)
                }
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, voiceLocale.code)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, voiceLocale.code)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_PROMPT, if (isHi) "ग्राहक खोजें (${voiceLocale.label})" else "Search customer (${voiceLocale.label})")
        }
        runCatching {
            sr.startListening(intent)
            onListeningChange(true)
        }.onFailure {
            onListeningChange(false)
            onToast(
                if (isHi) "वॉइस खोज शुरू नहीं हो सकी। कृपया टाइप करें।"
                else "Could not start voice search. Please type instead."
            )
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceRecognition()
        } else {
            onListeningChange(false)
            onToast(
                if (isHi) "माइक्रोफ़ोन अनुमति अस्वीकृत। ग्राहक खोजने के लिए टाइप करें।"
                else "Microphone permission denied. Type to search customers."
            )
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "voiceSearchPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "voicePulseScale"
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 0.16f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "voicePulseAlpha"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (isListening) 16.dp else 10.dp,
                    shape = ClayPillShape,
                    ambientColor = if (isListening) palette.accentGlow else palette.shadowAmbient,
                    spotColor = if (isListening) palette.accentGlow else palette.shadowSpot,
                    clip = false
                )
                .clip(ClayPillShape)
                .background(palette.surfaceGlass)
                .peeledCornerGlints(
                    glintColor = palette.cornerGlint,
                    topHighlight = palette.innerTopHighlight,
                    bottomBevel = palette.innerBottomBevel,
                    peelShadow = palette.peelShadow,
                    cornerRadiusDp = 999.dp
                )
                .border(
                    width = if (isListening) 1.5.dp else 1.dp,
                    color = if (isListening) FieryOrange else palette.rimBorder,
                    shape = ClayPillShape
                )
                .padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search customers",
                    tint = if (query.isNotBlank() || isListening) palette.accentPrimary else palette.inkMuted,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (query.isEmpty()) {
                        Text(
                            text = s.searchCustomerPlaceholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.inkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        cursorBrush = SolidColor(FieryOrange),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = palette.inkPrimary,
                            fontWeight = FontWeight.Medium
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("global_customer_search_input")
                    )
                }

                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier.testTag("global_search_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = palette.inkSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Voice Search Mic Button with Orange + Dark Red pulsing ring
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isListening) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .graphicsLayer {
                                    scaleX = pulseScale
                                    scaleY = pulseScale
                                    alpha = pulseAlpha
                                }
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(FieryOrange, FieryCrimson, FieryDarkRed))
                                )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                if (isListening) {
                                    Brush.linearGradient(listOf(FieryOrange, FieryCrimson, FieryDarkRed))
                                } else {
                                    Brush.linearGradient(listOf(palette.trackBg, palette.trackBg))
                                }
                            )
                            .border(
                                width = 1.dp,
                                color = if (isListening) Color.White.copy(alpha = 0.4f) else palette.rimBorder,
                                shape = CircleShape
                            )
                            .clickable {
                                if (isListening) {
                                    runCatching { recognizer?.stopListening() }
                                    onListeningChange(false)
                                } else {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) startVoiceRecognition()
                                    else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                            .testTag("global_voice_search_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                            contentDescription = if (isListening) "Stop voice search" else "Voice search",
                            tint = if (isListening) Color.White else palette.accentPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        // Compact "Listening..." pill + EN-IN / HI-IN toggle when voice is active
        AnimatedVisibility(
            visible = isListening || query.isNotBlank(),
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (isListening) {
                    Surface(
                        shape = ClayPillShape,
                        color = FieryCrimson,
                        modifier = Modifier.border(0.8.dp, FieryOrange, ClayPillShape)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                            Text(
                                text = if (isHi) "सुन रहा है (${voiceLocale.label})..." else "Listening (${voiceLocale.label})...",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    Text(
                        text = if (isHi) "लाइव ग्राहक खोज" else "Live Customer Search",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.inkMuted,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Voice language switcher chip (EN-IN / HI-IN)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(ClayPillShape)
                        .background(palette.surfaceGlass)
                        .border(1.dp, palette.rimBorder, ClayPillShape)
                        .clickable(onClick = onToggleVoiceLocale)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("voice_locale_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${if (isHi) "माइक" else "Mic"}: ${voiceLocale.label}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = palette.accentPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * Live Customer Search Results Overlay with peeled-glass result cards
 * and Call, View Details Modal, and Policy PDF quick-action buttons.
 */
@Composable
fun LiveCustomerSearchResultsOverlay(
    query: String,
    matches: List<OrderItem>,
    baseUrl: String,
    authToken: String,
    isSendingEmailPdf: Boolean,
    onClearSearch: () -> Unit,
    onEmailPdf: (OrderItem, String) -> Unit,
    onRenewOrder: (OrderItem) -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"
    var detailOrder by remember { mutableStateOf<OrderItem?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isHi) "\"$query\" के लिए ${matches.size} परिणाम" else "${matches.size} match${if (matches.size == 1) "" else "es"} for \"$query\"",
                style = MaterialTheme.typography.labelLarge,
                color = palette.inkPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(ClayPillShape)
                    .background(palette.surfaceGlass)
                    .border(1.dp, palette.rimBorder, ClayPillShape)
                    .clickable(onClick = onClearSearch)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("search_overlay_close_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = if (isHi) "खोज हटाएं" else "Clear search",
                        tint = palette.inkPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (isHi) "हटाएं" else "Clear",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (matches.isEmpty()) {
            ClayEmptyStateCard(
                icon = Icons.Rounded.Search,
                title = if (isHi) "कोई ग्राहक नहीं मिला" else "No matching customers",
                subtitle = if (isHi) {
                    "ग्राहक के नाम, मोबाइल नंबर, शॉर्ट ऑर्डर आईडी, पॉलिसी नंबर या शहर से खोजें।"
                } else {
                    "Try searching by customer name, mobile number, short Order ID, New India Assurance policy number, or city/area."
                },
                actionText = if (isHi) "डैशबोर्ड पर वापस जाएं" else "Back to Dashboard",
                onAction = onClearSearch
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 128.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(matches, key = { it.id }) { order ->
                    val resolvedPdfUrl = remember(order.pdfUrl, order.pdfToken, baseUrl) {
                        ApiConfig.insurancePdfUrl(order.pdfUrl, order.pdfToken, baseUrl)
                    }
                    val shortOrdId = PlatformUtils.shortNumericOrderId(order.orderNumber, order.id)
                    val (statusBg, statusFg) = statusPillColors(order.paymentStatus)
                    val localizedStatus = when {
                        order.paymentStatus.equals("Paid", true) -> s.statusPaid
                        order.paymentStatus.equals("Pending", true) -> s.statusPending
                        else -> order.paymentStatus
                    }

                    ClayCard(
                        elevation = 12.dp,
                        contentPadding = PaddingValues(16.dp),
                        onClick = { detailOrder = order },
                        testTag = "search_result_card_${order.id}",
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = order.customerName.ifBlank { if (isHi) "ग्राहक" else "Customer" },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.inkPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${order.customerPhone.ifBlank { if (isHi) "फ़ोन नहीं" else "No phone" }}  ·  #$shortOrdId",
                                    style = MonoCodeStyle,
                                    color = palette.inkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            ClayStatusPill(
                                text = if (order.policyNumber.isNotBlank()) {
                                    "${if (isHi) "बीमित" else "Insured"} · $localizedStatus"
                                } else localizedStatus,
                                backgroundColor = statusBg,
                                contentColor = statusFg
                            )
                        }

                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = order.productName.ifBlank { if (isHi) "मैजिक लॉक उत्पाद" else "Magic Lock Product" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.inkPrimary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val metaLine = listOfNotNull(
                            order.orderDate.take(10).takeIf { it.isNotBlank() }?.let { if (isHi) "स्थापित $it" else "Installed $it" },
                            order.paymentMode.takeIf { it.isNotBlank() },
                            order.customerCity.takeIf { it.isNotBlank() }
                        ).joinToString("  ·  ")
                        if (metaLine.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = metaLine,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (order.policyNumber.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${if (isHi) "पॉलिसी" else "Policy"}: ${order.policyNumber}",
                                style = MonoCodeStyle.copy(fontSize = 11.5.sp),
                                color = palette.accentPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(color = palette.divider, thickness = 1.dp)
                        Spacer(Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = PlatformUtils.formatInr(order.amountCharged),
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.accentPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Call Button
                                ClayCircleIconButton(
                                    icon = Icons.Rounded.Call,
                                    contentDescription = "${s.callAction} ${order.customerName}",
                                    iconTint = FieryOrange,
                                    onClick = {
                                        val digits = order.customerPhone.filter { it.isDigit() || it == '+' }
                                        if (digits.length >= 6) {
                                            runCatching {
                                                context.startActivity(
                                                    Intent(Intent.ACTION_DIAL, Uri.parse("tel:$digits"))
                                                )
                                            }.onFailure {
                                                onToast(if (isHi) "डायलर नहीं खुल सका" else "Unable to open dialer")
                                            }
                                        } else {
                                            onToast(if (isHi) "इस रिकॉर्ड में मान्य फ़ोन नंबर नहीं है" else "No valid phone number on this record")
                                        }
                                    },
                                    testTag = "search_call_${order.id}"
                                )
                                // View Details Modal Button
                                ClayCircleIconButton(
                                    icon = Icons.Rounded.Visibility,
                                    contentDescription = if (isHi) "ग्राहक विवरण देखें" else "View customer details",
                                    onClick = { detailOrder = order },
                                    testTag = "search_details_${order.id}"
                                )
                                // Download/View Policy PDF Button
                                ClayCircleIconButton(
                                    icon = Icons.Rounded.Download,
                                    contentDescription = s.policyPdf,
                                    onClick = {
                                        if (resolvedPdfUrl.isNotBlank()) {
                                            val ok = PlatformUtils.downloadFileToStorage(
                                                context = context,
                                                url = resolvedPdfUrl,
                                                fileName = "MagicLock_Policy_$shortOrdId.pdf",
                                                title = "Magic Lock Policy #$shortOrdId",
                                                authToken = authToken
                                            )
                                            onToast(
                                                if (ok) (if (isHi) "पॉलिसी PDF डाउनलोड हो रहा है..." else "Downloading Policy PDF...")
                                                else (if (isHi) "पॉलिसी PDF खुल रहा है..." else "Opening Policy PDF...")
                                            )
                                        } else {
                                            onToast(
                                                if (isHi) "#$shortOrdId के लिए पॉलिसी PDF अभी तैयार नहीं है"
                                                else "Policy PDF is not generated yet for #$shortOrdId"
                                            )
                                        }
                                    },
                                    testTag = "search_pdf_${order.id}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    detailOrder?.let { selected ->
        CustomerDetailsModal(
            order = selected,
            baseUrl = baseUrl,
            authToken = authToken,
            isSendingEmailPdf = isSendingEmailPdf,
            onDismiss = { detailOrder = null },
            onEmailPdf = { url -> onEmailPdf(selected, url) },
            onRenew = {
                detailOrder = null
                onRenewOrder(selected)
            },
            onToast = onToast
        )
    }
}

@Composable
private fun CustomerDetailsModal(
    order: OrderItem,
    baseUrl: String,
    authToken: String,
    isSendingEmailPdf: Boolean,
    onDismiss: () -> Unit,
    onEmailPdf: (String) -> Unit,
    onRenew: () -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"
    val shortOrdId = PlatformUtils.shortNumericOrderId(order.orderNumber, order.id)
    val resolvedPdfUrl = remember(order.pdfUrl, order.pdfToken, baseUrl) {
        ApiConfig.insurancePdfUrl(order.pdfUrl, order.pdfToken, baseUrl)
    }
    val (statusBg, statusFg) = statusPillColors(order.paymentStatus)
    val localizedStatus = when {
        order.paymentStatus.equals("Paid", true) -> s.statusPaid
        order.paymentStatus.equals("Pending", true) -> s.statusPending
        else -> order.paymentStatus
    }

    FrostedModalDialog(
        onDismissRequest = onDismiss,
        maxWidth = 520.dp,
        verticalPadding = 32.dp,
        contentPadding = PaddingValues(20.dp),
        scrollable = true,
        testTag = "customer_details_modal"
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = order.customerName.ifBlank { if (isHi) "ग्राहक" else "Customer" },
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.inkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${if (isHi) "ऑर्डर" else "Order"} #$shortOrdId · ${order.orderDate.take(10)}",
                                style = MonoCodeStyle,
                                color = palette.inkSecondary
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = s.close,
                                tint = palette.inkSecondary
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ClayStatusPill(localizedStatus, statusBg, statusFg)
                        if (order.policyNumber.isNotBlank()) {
                            ClayStatusPill(
                                text = if (isHi) "NIA बीमित (${order.insuranceType})" else "NIA Insured (${order.insuranceType})",
                                backgroundColor = palette.accentSoftBg,
                                contentColor = palette.accentPrimary
                            )
                        }
                    }

                    HorizontalDivider(color = palette.divider, thickness = 1.dp)

                    DetailKV(if (isHi) "मोबाइल" else "Mobile", order.customerPhone.ifBlank { "—" })
                    DetailKV(if (isHi) "ईमेल" else "Email", order.customerEmail.ifBlank { "—" })
                    DetailKV(if (isHi) "उत्पाद" else "Product", order.productName.ifBlank { "—" })
                    DetailKV(if (isHi) "राशि" else "Amount", "${PlatformUtils.formatInr(order.amountCharged)} (${order.paymentMode})")
                    DetailKV(
                        if (isHi) "पता / क्षेत्र" else "Locality",
                        listOf(order.customerAddress, order.customerCity, order.customerState, order.customerPin)
                            .filter { it.isNotBlank() }
                            .joinToString(", ")
                            .ifBlank { "—" }
                    )
                    if (order.customerAadhaarMasked.isNotBlank()) {
                        DetailKV(if (isHi) "केवाईसी / आधार" else "KYC / Aadhaar", order.customerAadhaarMasked)
                    }
                    if (order.policyNumber.isNotBlank()) {
                        DetailKV(if (isHi) "पॉलिसी संख्या" else "Policy No.", order.policyNumber)
                    }
                    if (order.endDate.isNotBlank()) {
                        DetailKV(if (isHi) "मान्य तिथि" else "Valid Until", order.endDate)
                    }

                    Spacer(Modifier.height(4.dp))
                    ClayPrimaryButton(
                        text = if (isHi) "ग्राहक को कॉल करें" else "Call Customer",
                        icon = Icons.Rounded.Call,
                        onClick = {
                            val digits = order.customerPhone.filter { it.isDigit() || it == '+' }
                            if (digits.length >= 6) {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$digits")))
                            } else onToast(if (isHi) "मान्य फ़ोन नंबर नहीं है" else "No valid phone number")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ClaySecondaryButton(
                            text = s.policyPdf,
                            icon = Icons.Rounded.Download,
                            onClick = {
                                if (resolvedPdfUrl.isNotBlank()) {
                                    PlatformUtils.downloadFileToStorage(
                                        context = context,
                                        url = resolvedPdfUrl,
                                        fileName = "MagicLock_Policy_$shortOrdId.pdf",
                                        title = "Magic Lock Policy #$shortOrdId",
                                        authToken = authToken
                                    )
                                    onToast(if (isHi) "पॉलिसी PDF डाउनलोड हो रहा है..." else "Downloading Policy PDF...")
                                } else onToast(if (isHi) "पॉलिसी PDF अभी उपलब्ध नहीं है" else "Policy PDF not yet available")
                            },
                            modifier = Modifier.weight(1f)
                        )
                        ClaySecondaryButton(
                            text = s.emailPdf,
                            icon = Icons.Rounded.Email,
                            enabled = !isSendingEmailPdf,
                            onClick = { onEmailPdf(resolvedPdfUrl) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    ClaySecondaryButton(
                        text = s.renewInsurance,
                        icon = Icons.Rounded.Shield,
                        contentColor = palette.accentPrimary,
                        onClick = onRenew,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

@Composable
private fun DetailKV(label: String, value: String) {
    val palette = ClayTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = palette.inkSecondary)
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = palette.inkPrimary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
