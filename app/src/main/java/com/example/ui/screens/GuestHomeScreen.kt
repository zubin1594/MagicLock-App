package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.api.ApiConfig
import com.example.ui.components.BentoCard
import com.example.ui.components.GlassBackdrop
import com.example.ui.components.GlossyRedButton
import com.example.ui.components.IndianStateDropdown
import com.example.ui.components.MagicLockLogoMark
import com.example.ui.components.SquareShape0
import com.example.ui.components.SquareShape2
import com.example.ui.components.brutalTextFieldColors
import com.example.ui.components.neoBrutalShadow
import com.example.ui.state.AiLanguageOption
import com.example.ui.state.MainUiState
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrutalBackdropScrim
import com.example.ui.theme.BrutalBorderStrong
import com.example.ui.theme.CharcoalHigh
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CoolGrey
import com.example.ui.theme.GlossyRed
import com.example.ui.theme.ModalOpaqueBg
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WhatsAppGreen
import com.example.util.PlatformUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuestHomeScreen(
    uiState: MainUiState,
    onBackToLogin: () -> Unit,
    onSendAiMessage: (String) -> Unit,
    onSelectLanguage: (AiLanguageOption) -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val navPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var showWarrantySheet by remember { mutableStateOf(false) }
    var showRenewSheet by remember { mutableStateOf(false) }
    var showAiChat by remember { mutableStateOf(false) }

    BackHandler {
        if (showAiChat) showAiChat = false else onBackToLogin()
    }

    if (showAiChat) {
        AiAssistantScreen(
            uiState = uiState,
            onSendMessage = onSendAiMessage,
            onSelectLanguage = onSelectLanguage,
            onBackClick = { showAiChat = false }
        )
        return
    }

    val safePadding = WindowInsets.safeDrawing.asPaddingValues()

    GlassBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(safePadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(CharcoalSurface, SquareShape2)
                        .border(2.dp, BrutalBorderStrong, SquareShape2),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(onClick = onBackToLogin) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to login", tint = PureWhite)
                    }
                }
                Spacer(Modifier.width(12.dp))
                MagicLockLogoMark(size = 44.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("GUEST HUB", style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.ExtraBold)
                    Text("NO LOGIN REQUIRED", style = MaterialTheme.typography.labelSmall, color = NeonAqua)
                }
            }

            BentoCard(containerColor = BrandTeal, borderColor = NeonAqua) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("PROTECT YOUR HOME & SHOP", style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Register lock warranties, renew New India Assurance cover, or ask Magic Lock AI.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.88f)
                    )
                }
            }

            BrutalGuestCard("REGISTER WARRANTY", "Upload invoice photo via zero-permission Photo Picker", Icons.Rounded.GppGood, NeonAqua, "guest_warranty_card") { showWarrantySheet = true }
            BrutalGuestCard("RENEW INSURANCE", "Extend New India Assurance protection via Razorpay or PayU", Icons.Rounded.Shield, Color(0xFF38BDF8), "guest_renew_card") { showRenewSheet = true }
            BrutalGuestCard("MAGIC LOCK AI", "Instant answers in 6 Indian languages", Icons.Rounded.AutoAwesome, GlossyRed, "guest_ai_card") { showAiChat = true }

            BentoCard(borderColor = WhatsAppGreen, onClick = { PlatformUtils.openWhatsApp(context, ApiConfig.COMPANY_WHATSAPP, "Hi Magic Lock team, I need customer assistance.") }) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(44.dp).background(WhatsAppGreen, SquareShape2),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = ObsidianBg)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("WHATSAPP HELPLINE", style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.ExtraBold)
                        Text("+91 9167320962 • Mon–Sat 9:30 AM–7 PM", style = MaterialTheme.typography.bodySmall, color = CoolGrey)
                    }
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Open WhatsApp", tint = WhatsAppGreen)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showWarrantySheet) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var serial by remember { mutableStateOf("") }
        var state by remember { mutableStateOf("Maharashtra") }
        var invoiceUri by remember { mutableStateOf<Uri?>(null) }

        val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> invoiceUri = uri }

        ModalBottomSheet(
            onDismissRequest = { showWarrantySheet = false },
            containerColor = ModalOpaqueBg,
            scrimColor = BrutalBackdropScrim,
            shape = SquareShape0
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = navPad + 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("REGISTER WARRANTY", style = MaterialTheme.typography.headlineMedium, color = NeonAqua, fontWeight = FontWeight.ExtraBold)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("FULL NAME") }, singleLine = true, shape = SquareShape2, colors = brutalTextFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) }, label = { Text("MOBILE NUMBER (10 DIGITS)") }, singleLine = true, shape = SquareShape2, colors = brutalTextFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = serial, onValueChange = { serial = it }, label = { Text("LOCK SERIAL / SKU") }, singleLine = true, shape = SquareShape2, colors = brutalTextFieldColors(), modifier = Modifier.fillMaxWidth())
                IndianStateDropdown(selectedState = state, onStateSelected = { state = it })
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CharcoalHigh, SquareShape2)
                        .border(2.dp, NeonAqua, SquareShape2)
                        .clickable { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (invoiceUri != null) {
                        AsyncImage(model = invoiceUri, contentDescription = "Invoice", contentScale = ContentScale.Crop, modifier = Modifier.size(48.dp))
                    } else {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = NeonAqua)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (invoiceUri != null) "INVOICE ATTACHED" else "UPLOAD INVOICE PHOTO", style = MaterialTheme.typography.titleSmall, color = NeonAqua)
                        Text("Android Photo Picker", style = MaterialTheme.typography.bodySmall, color = CoolGrey)
                    }
                    if (invoiceUri != null) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = NeonAqua)
                }
                GlossyRedButton(
                    text = "Submit Warranty",
                    onClick = {
                        showWarrantySheet = false
                        onToast("Warranty submitted for $state")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showRenewSheet) {
        var policyNo by remember { mutableStateOf("") }
        var state by remember { mutableStateOf("Maharashtra") }
        var gateway by remember { mutableStateOf("Razorpay") }
        var txnId by remember { mutableStateOf("") }

        ModalBottomSheet(
            onDismissRequest = { showRenewSheet = false },
            containerColor = ModalOpaqueBg,
            scrimColor = BrutalBackdropScrim,
            shape = SquareShape0
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = navPad + 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("RENEW INSURANCE", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF38BDF8), fontWeight = FontWeight.ExtraBold)
                OutlinedTextField(value = policyNo, onValueChange = { policyNo = it }, label = { Text("POLICY / ORDER NUMBER") }, singleLine = true, shape = SquareShape2, colors = brutalTextFieldColors(), modifier = Modifier.fillMaxWidth())
                IndianStateDropdown(selectedState = state, onStateSelected = { state = it })
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("Razorpay", "PayU").forEach { gw ->
                        val selected = gateway == gw
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .background(if (selected) NeonAqua else CharcoalSurface, SquareShape2)
                                .border(2.dp, if (selected) PureWhite else BrutalBorderStrong, SquareShape2)
                                .clickable { gateway = gw },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(gw.uppercase(), color = if (selected) ObsidianBg else PureWhite, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
                OutlinedTextField(value = txnId, onValueChange = { txnId = it }, label = { Text("TRANSACTION REF ID") }, singleLine = true, shape = SquareShape2, colors = brutalTextFieldColors(), modifier = Modifier.fillMaxWidth())
                GlossyRedButton(
                    text = "Verify & Download PDF",
                    onClick = {
                        showRenewSheet = false
                        onToast("Renewal verified via $gateway ($state)")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun BrutalGuestCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    tag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = 4.dp, bottom = 4.dp)
            .neoBrutalShadow(4.dp, 4.dp, accent)
            .background(CharcoalSurface, SquareShape2)
            .border(2.dp, accent, SquareShape2)
            .clickable(onClick = onClick)
            .padding(16.dp)
            .testTag(tag)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(46.dp).background(accent, SquareShape2),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = ObsidianBg, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.ExtraBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = CoolGrey)
            }
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = accent)
        }
    }
}
