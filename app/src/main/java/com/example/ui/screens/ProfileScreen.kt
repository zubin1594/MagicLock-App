package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.ui.components.StatusPill
import com.example.ui.state.MainUiState
import com.example.ui.theme.BerryRose
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.FacebookBlue
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InstagramRose
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.VibrantIndigo
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.YouTubeRed
import com.example.util.PlatformUtils

@Composable
fun ProfileScreen(
    uiState: MainUiState,
    onAvatarPicked: (String) -> Unit,
    onUpdateProfile: (String, String, String, String) -> Unit,
    onToggleDemo: (Boolean) -> Unit,
    onSaveBaseUrl: (String) -> Unit,
    onGpsPing: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val user = uiState.user
    var showEditDialog by remember { mutableStateOf(false) }
    var showApiDialog by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onAvatarPicked(uri.toString())
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Colorful Profile Header
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color.Transparent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .background(Brush.linearGradient(listOf(BerryRose, ElectricViolet, VibrantIndigo)))
                        .padding(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.25f))
                                .clickable {
                                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (!uiState.session.avatarUri.isNullOrBlank()) {
                                AsyncImage(
                                    model = uiState.session.avatarUri,
                                    contentDescription = "Profile photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(
                                    text = user?.fullName?.firstOrNull()?.uppercase() ?: "M",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = Color.White
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = "Change avatar", tint = BerryRose, modifier = Modifier.size(13.dp))
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(user?.fullName ?: "Magic Lock Partner", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.ExtraBold)
                            Text(user?.email ?: "", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.88f))
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(user?.role ?: "Dealer")
                                StatusPill(user?.userCode ?: "ML-ID")
                            }
                        }
                    }
                }
            }
        }

        // Actions Card
        item {
            BentoCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Account & Telemetry", style = MaterialTheme.typography.titleMedium, color = InkPrimary, fontWeight = FontWeight.Bold)
                    user?.parentName?.let {
                        Text("Reporting To: $it", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { showEditDialog = true }, modifier = Modifier.weight(1f).height(48.dp)) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, tint = VibrantIndigo)
                            Spacer(Modifier.width(6.dp))
                            Text("Edit Profile", color = VibrantIndigo)
                        }
                        Button(
                            onClick = onGpsPing,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("profile_gps_button")
                        ) {
                            Icon(Icons.Rounded.GpsFixed, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Sync GPS")
                        }
                    }
                    uiState.session.lastGpsCoords?.let {
                        Text("Last GPS: $it (${uiState.session.lastGpsTime ?: ""})", style = MaterialTheme.typography.labelSmall, color = EmeraldMint)
                    }
                }
            }
        }

        // API Mode Card
        item {
            BentoCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Demo / Offline Preview", style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                            Text(if (uiState.session.demoMode) "Using sample records" else "Connected to Hostinger API", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        }
                        Switch(checked = uiState.session.demoMode, onCheckedChange = onToggleDemo)
                    }
                    OutlinedButton(onClick = { showApiDialog = true }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Icon(Icons.Rounded.CloudSync, contentDescription = null, tint = RoyalBlue)
                        Spacer(Modifier.width(6.dp))
                        Text("Configure API URL", color = RoyalBlue)
                    }
                }
            }
        }

        // Official Socials & Support
        item {
            BentoCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Magic Lock Official Channels", style = MaterialTheme.typography.titleMedium, color = InkPrimary, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        SocialChip("WhatsApp", WhatsAppGreen, Modifier.weight(1f)) {
                            PlatformUtils.openWhatsApp(context, ApiConfig.COMPANY_WHATSAPP, "Hi Magic Lock Support!")
                        }
                        SocialChip("Instagram", InstagramRose, Modifier.weight(1f)) {
                            PlatformUtils.openUrl(context, ApiConfig.COMPANY_INSTAGRAM)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        SocialChip("YouTube", YouTubeRed, Modifier.weight(1f)) {
                            PlatformUtils.openUrl(context, ApiConfig.COMPANY_YOUTUBE)
                        }
                        SocialChip("Facebook", FacebookBlue, Modifier.weight(1f)) {
                            PlatformUtils.openUrl(context, ApiConfig.COMPANY_FACEBOOK)
                        }
                    }
                    OutlinedButton(
                        onClick = { PlatformUtils.openUrl(context, ApiConfig.COMPANY_WEBSITE) },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Language, contentDescription = null, tint = BrandTeal)
                        Spacer(Modifier.width(6.dp))
                        Text("Visit magiclockdc.com", color = BrandTeal)
                    }
                }
            }
        }

        // Logout
        item {
            Button(
                onClick = onLogout,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BerryRose),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("logout_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Sign Out Securely", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showEditDialog && user != null) {
        var name by remember { mutableStateOf(user.fullName) }
        var phone by remember { mutableStateOf(user.phone) }
        var city by remember { mutableStateOf(user.city) }
        var state by remember { mutableStateOf(user.state) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true)
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, singleLine = true)
                    OutlinedTextField(value = state, onValueChange = { state = it }, label = { Text("State") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateProfile(name, phone, city, state)
                    showEditDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showApiDialog) {
        ApiUrlDialog(
            currentUrl = uiState.session.baseUrl,
            onDismiss = { showApiDialog = false },
            onSave = {
                onSaveBaseUrl(it)
                showApiDialog = false
            }
        )
    }
}

@Composable
private fun SocialChip(label: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.height(48.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Icon(
                if (label == "WhatsApp") Icons.Rounded.SupportAgent else Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.Bold)
        }
    }
}
