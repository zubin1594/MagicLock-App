package com.example.ui.screens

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ui.components.BentoCard
import com.example.ui.components.MagicLockLogoMark
import com.example.ui.theme.AccentAqua
import com.example.ui.theme.BerryRose
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.CardBorder
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElectricVioletSoft
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.StatusUrgentBg
import com.example.ui.theme.StatusUrgentFg
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.SunsetCoralSoft
import com.example.ui.theme.VibrantIndigo
import com.example.ui.theme.VibrantIndigoSoft

@Composable
fun AuthScreen(
    demoMode: Boolean,
    baseUrl: String,
    isLoading: Boolean,
    errorMessage: String?,
    onLogin: (String, String) -> Unit,
    onToggleDemo: (Boolean) -> Unit,
    onSaveBaseUrl: (String) -> Unit,
    onEnterGuestMode: () -> Unit
) {
    var email by remember { mutableStateOf("rajesh.dist@magiclockdc.com") }
    var password by remember { mutableStateOf("magiclock123") }
    var showPassword by remember { mutableStateOf(false) }
    var showApiDialog by remember { mutableStateOf(false) }

    val safePadding = WindowInsets.safeDrawing.asPaddingValues()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFEEF2FF),
                        Color(0xFFE6FAF8),
                        Color(0xFFFFF4ED)
                    )
                )
            )
    ) {
        // Decorative colorful ambient orbs
        Box(
            modifier = Modifier
                .size(210.dp)
                .align(Alignment.TopEnd)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(ElectricViolet.copy(alpha = 0.16f), Color.Transparent)
                    )
                )
        )
        Box(
            modifier = Modifier
                .size(180.dp)
                .align(Alignment.BottomStart)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(SunsetCoral.copy(alpha = 0.14f), Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(safePadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 500.dp)) {
                // Top Brand Header + API Settings
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MagicLockLogoMark(size = 48.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Magic Lock",
                                style = MaterialTheme.typography.titleLarge,
                                color = InkPrimary,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Smart Security & Insurance Portal",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                    }
                    IconButton(
                        onClick = { showApiDialog = true },
                        modifier = Modifier.testTag("api_settings_button")
                    ) {
                        Icon(
                            Icons.Rounded.Settings,
                            contentDescription = "Configure API URL",
                            tint = VibrantIndigo
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Colorful Hero Banner Card
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color.Transparent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(BrandTeal, RoyalBlue, ElectricViolet)
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.2f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = AccentAqua, modifier = Modifier.size(13.dp))
                                    Text(
                                        "New India Assurance Partner",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "Unified Partner Portal",
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Sign in with your Magic Lock account — auto-detects Distributor, Dealer & Telecaller access.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Main Login Bento Card
                BentoCard(elevation = 4.dp) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        // Demo Mode Switch Strip
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (demoMode) Color(0xFFE6FAF2) else VibrantIndigoSoft,
                            border = BorderStroke(1.dp, if (demoMode) EmeraldMint.copy(alpha = 0.3f) else VibrantIndigo.copy(alpha = 0.2f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        Icons.Rounded.CloudDone,
                                        contentDescription = null,
                                        tint = if (demoMode) EmeraldMint else VibrantIndigo,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            if (demoMode) "Demo / Offline Preview" else "Live Hostinger API",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = InkPrimary
                                        )
                                        Text(
                                            if (demoMode) "Test all flows instantly" else baseUrl.removePrefix("https://").trimEnd('/'),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkSecondary,
                                            maxLines = 1
                                        )
                                    }
                                }
                                Switch(
                                    checked = demoMode,
                                    onCheckedChange = onToggleDemo,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = EmeraldMint
                                    ),
                                    modifier = Modifier.testTag("demo_mode_switch")
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        if (demoMode) {
                            Text(
                                "Quick Demo Accounts",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RoleQuickChip(
                                    label = "Distributor",
                                    accent = VibrantIndigo,
                                    softBg = VibrantIndigoSoft,
                                    selected = email.contains("dist"),
                                    onClick = { email = "rajesh.dist@magiclockdc.com"; password = "demo" },
                                    modifier = Modifier.weight(1f)
                                )
                                RoleQuickChip(
                                    label = "Dealer",
                                    accent = SunsetCoral,
                                    softBg = SunsetCoralSoft,
                                    selected = email.contains("dealer"),
                                    onClick = { email = "amit.dealer@magiclockdc.com"; password = "demo" },
                                    modifier = Modifier.weight(1f)
                                )
                                RoleQuickChip(
                                    label = "Telecaller",
                                    accent = ElectricViolet,
                                    softBg = ElectricVioletSoft,
                                    selected = email.contains("tele"),
                                    onClick = { email = "priya.tele@magiclockdc.com"; password = "demo" },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                        }

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Registered Email") },
                            leadingIcon = { Icon(Icons.Rounded.MailOutline, contentDescription = null, tint = RoyalBlue) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = VibrantIndigo,
                                unfocusedBorderColor = CardBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_email_input")
                        )

                        Spacer(Modifier.height(12.dp))

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = ElectricViolet) },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = "Toggle password visibility",
                                        tint = InkSecondary
                                    )
                                }
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = VibrantIndigo,
                                unfocusedBorderColor = CardBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_password_input")
                        )

                        if (!errorMessage.isNullOrBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = StatusUrgentBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = errorMessage,
                                    color = StatusUrgentFg,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        Button(
                            onClick = { onLogin(email, password) },
                            enabled = !isLoading,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VibrantIndigo,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("login_submit_button")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(22.dp)
                                )
                            } else {
                                Text("Sign In Securely", style = MaterialTheme.typography.labelLarge)
                                Spacer(Modifier.width(8.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Colorful Guest Mode Card (Violet -> Royal Blue -> Sky Cyan)
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onEnterGuestMode)
                        .testTag("guest_mode_button")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(ElectricViolet, BerryRose, SunsetCoral)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.White.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        "Guest / Customer Mode",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "Warranty, Insurance Renewal & Gemini AI",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Open Guest Mode",
                                tint = Color.White
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showApiDialog) {
        ApiUrlDialog(
            currentUrl = baseUrl,
            onDismiss = { showApiDialog = false },
            onSave = {
                onSaveBaseUrl(it)
                showApiDialog = false
            }
        )
    }
}

@Composable
private fun RoleQuickChip(
    label: String,
    accent: Color,
    softBg: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent else softBg,
        border = BorderStroke(1.dp, if (selected) accent else accent.copy(alpha = 0.35f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else accent,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ApiUrlDialog(
    currentUrl: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var draft by remember { mutableStateOf(currentUrl) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Hostinger REST API v1 URL", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    "Connect directly to your live Vanilla PHP backend.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    label = { Text("Base URL") },
                    placeholder = { Text("https://magiclockdc.com/api/v1/") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(draft) },
                colors = ButtonDefaults.buttonColors(containerColor = SkyCyan)
            ) { Text("Save Endpoint") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
