package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.api.ApiConfig
import com.example.ui.components.BentoCard
import com.example.ui.components.GlassBackdrop
import com.example.ui.components.IndianStateDropdown
import com.example.ui.components.MagicLockLogoMark
import com.example.ui.state.AiLanguageOption
import com.example.ui.state.MainUiState
import com.example.ui.theme.BerryRose
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.EmeraldMintSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.RoyalBlue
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
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackToLogin) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to login", tint = InkPrimary)
                }
                MagicLockLogoMark(size = 42.dp)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Guest Customer Hub", style = MaterialTheme.typography.titleMedium, color = InkPrimary, fontWeight = FontWeight.Bold)
                    Text("No login required", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                }
            }

            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color.Transparent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .background(Brush.linearGradient(listOf(BrandTeal, RoyalBlue, ElectricViolet)))
                        .padding(20.dp)
                ) {
                    Column {
                        Text("Protect Your Home & Shop", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Register lock warranties with invoice photos, renew theft insurance instantly, or ask Magic Lock AI.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }
            }

            GuestActionCard(
                title = "Register Product Warranty",
                subtitle = "Upload invoice photo via secure Photo Picker & lock in up to 36 months cover",
                icon = Icons.Rounded.GppGood,
                gradient = listOf(EmeraldMint, BrandTeal),
                tag = "guest_warranty_card",
                onClick = { showWarrantySheet = true }
            )

            GuestActionCard(
                title = "Renew Theft Insurance",
                subtitle = "Extend New India Assurance protection via Razorpay or PayU with instant PDF",
                icon = Icons.Rounded.Shield,
                gradient = listOf(RoyalBlue, Color(0xFF0284C7)),
                tag = "guest_renew_card",
                onClick = { showRenewSheet = true }
            )

            GuestActionCard(
                title = "Ask Magic Lock AI",
                subtitle = "Instant answers in English, Hindi, Marathi, Gujarati, Tamil & Hinglish",
                icon = Icons.Rounded.AutoAwesome,
                gradient = listOf(ElectricViolet, BerryRose),
                tag = "guest_ai_card",
                onClick = { showAiChat = true }
            )

            BentoCard(onClick = { PlatformUtils.openWhatsApp(context, ApiConfig.COMPANY_WHATSAPP, "Hi Magic Lock team, I need customer assistance.") }) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(WhatsAppGreen.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = WhatsAppGreen)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("WhatsApp Helpline", style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                        Text("+91 9167320962 • Mon–Sat 9:30 AM–7 PM", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                    }
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Open WhatsApp", tint = WhatsAppGreen)
                }
            }
        }
    }

    if (showWarrantySheet) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var serial by remember { mutableStateOf("") }
        var state by remember { mutableStateOf("Maharashtra") }
        var invoiceUri by remember { mutableStateOf<Uri?>(null) }

        val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            invoiceUri = uri
        }

        ModalBottomSheet(
            onDismissRequest = { showWarrantySheet = false },
            containerColor = Color.White.copy(alpha = 0.96f),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Register Warranty", style = MaterialTheme.typography.headlineMedium, color = EmeraldMint)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Mobile Number") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = serial, onValueChange = { serial = it }, label = { Text("Lock Serial / SKU") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                IndianStateDropdown(selectedState = state, onStateSelected = { state = it })

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = EmeraldMintSoft,
                    border = BorderStroke(1.dp, EmeraldMint.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (invoiceUri != null) {
                            AsyncImage(
                                model = invoiceUri,
                                contentDescription = "Selected invoice photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        } else {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = EmeraldMint)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (invoiceUri != null) "Invoice Photo Attached" else "Upload Invoice Photo", style = MaterialTheme.typography.titleSmall, color = EmeraldMint)
                            Text("Zero-permission Android Photo Picker", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        }
                        if (invoiceUri != null) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldMint)
                        }
                    }
                }

                Button(
                    onClick = {
                        showWarrantySheet = false
                        onToast("Warranty request submitted for ${name.ifBlank { "your Magic Lock" }} ($state)!")
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) { Text("Submit Warranty Registration", fontWeight = FontWeight.Bold) }
            }
        }
    }

    if (showRenewSheet) {
        var policyNo by remember { mutableStateOf("NIA-ML-26-") }
        var state by remember { mutableStateOf("Maharashtra") }
        var gateway by remember { mutableStateOf("Razorpay") }
        var txnId by remember { mutableStateOf("") }

        ModalBottomSheet(
            onDismissRequest = { showRenewSheet = false },
            containerColor = Color.White.copy(alpha = 0.96f),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Renew Theft Insurance", style = MaterialTheme.typography.headlineMedium, color = RoyalBlue)
                OutlinedTextField(value = policyNo, onValueChange = { policyNo = it }, label = { Text("Policy / Order Number") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                IndianStateDropdown(selectedState = state, onStateSelected = { state = it })
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("Razorpay", "PayU").forEach { gw ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { gateway = gw },
                            shape = RoundedCornerShape(14.dp),
                            color = if (gateway == gw) RoyalBlue else Color(0xFFEFF6FF),
                            border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.4f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(gw, color = if (gateway == gw) Color.White else RoyalBlue, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                OutlinedTextField(value = txnId, onValueChange = { txnId = it }, label = { Text("Transaction Reference ID") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        showRenewSheet = false
                        onToast("Renewal verified via $gateway for $policyNo ($state)!")
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) { Text("Verify & Download PDF", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun GuestActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    gradient: List<Color>,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Box(
            modifier = Modifier
                .background(Brush.linearGradient(gradient))
                .padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(2.dp))
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
                }
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = Color.White)
            }
        }
    }
}
