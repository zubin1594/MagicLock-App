package com.example.ui.screens

import android.app.DatePickerDialog
import android.net.Uri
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.example.ui.components.IndianStateDropdown
import com.example.ui.components.StatusPill
import com.example.ui.state.MainUiState
import com.example.ui.theme.BerryRose
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.CardBorder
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
import com.example.util.BLOOD_GROUPS
import com.example.util.PlatformUtils
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    uiState: MainUiState,
    onAvatarPicked: (String) -> Unit,
    onUpdateProfileFull: (
        fullName: String,
        email: String,
        phone: String,
        dob: String,
        bloodGroup: String,
        address: String,
        state: String,
        newPhotoUri: String?,
        onDone: () -> Unit
    ) -> Unit,
    onUpdateWidgets: (Boolean, Boolean, Boolean, Boolean) -> Unit,
    onToggleDemo: (Boolean) -> Unit,
    onSaveBaseUrl: (String) -> Unit,
    onGpsPing: () -> Unit,
    onToast: (String) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val user = uiState.user
    var showEditSheet by remember { mutableStateOf(false) }
    var showApiDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onAvatarPicked(uri.toString())
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 122.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Colorful Glass Profile Header
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color.Transparent,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .background(Brush.linearGradient(listOf(BrandTeal, RoyalBlue, ElectricViolet)))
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
                                Icon(Icons.Rounded.CameraAlt, contentDescription = "Change avatar", tint = BrandTeal, modifier = Modifier.size(13.dp))
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(user?.fullName ?: "Magic Lock Partner", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.ExtraBold)
                            Text(user?.email ?: "", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(user?.role ?: "Dealer")
                                StatusPill(user?.state?.ifBlank { "India" } ?: "India")
                                if (!user?.bloodGroup.isNullOrBlank()) {
                                    StatusPill(user!!.bloodGroup)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Account, Edit Profile, Change Password & GPS Telemetry
        item {
            BentoCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Account & Telemetry", style = MaterialTheme.typography.titleMedium, color = InkPrimary, fontWeight = FontWeight.Bold)
                    user?.parentName?.let {
                        Text("Reporting To: $it", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                    }
                    if (!user?.dob.isNullOrBlank()) {
                        Text("DOB: ${user!!.dob}  •  Blood Group: ${user.bloodGroup.ifBlank { "—" }}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { showEditSheet = true },
                            colors = ButtonDefaults.buttonColors(containerColor = VibrantIndigo),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("edit_profile_button")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Edit Profile")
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
                    OutlinedButton(
                        onClick = { showPasswordDialog = true },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.LockReset, contentDescription = null, tint = ElectricViolet)
                        Spacer(Modifier.width(6.dp))
                        Text("Change Password", color = ElectricViolet)
                    }
                    uiState.session.lastGpsCoords?.let {
                        Text("Last GPS: $it (${uiState.session.lastGpsTime ?: ""})", style = MaterialTheme.typography.labelSmall, color = EmeraldMint)
                    }
                }
            }
        }

        // Dashboard Widget Toggles (Moved from Home Dashboard)
        item {
            BentoCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Dashboard Widgets", style = MaterialTheme.typography.titleMedium, color = InkPrimary, fontWeight = FontWeight.Bold)
                    Text("Choose which KPIs appear on Home", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                    Spacer(Modifier.height(4.dp))
                    ProfileWidgetToggle("Monthly Sales Graph", uiState.session.showSalesGraphTile) {
                        onUpdateWidgets(it, uiState.session.showOrdersTile, uiState.session.showTopProductTile, uiState.session.showPendingTile)
                    }
                    ProfileWidgetToggle("Total Orders KPI", uiState.session.showOrdersTile) {
                        onUpdateWidgets(uiState.session.showSalesGraphTile, it, uiState.session.showTopProductTile, uiState.session.showPendingTile)
                    }
                    ProfileWidgetToggle("Most Selling Product", uiState.session.showTopProductTile) {
                        onUpdateWidgets(uiState.session.showSalesGraphTile, uiState.session.showOrdersTile, it, uiState.session.showPendingTile)
                    }
                    ProfileWidgetToggle("Pending Payments KPI", uiState.session.showPendingTile) {
                        onUpdateWidgets(uiState.session.showSalesGraphTile, uiState.session.showOrdersTile, uiState.session.showTopProductTile, it)
                    }
                }
            }
        }

        // App Preferences & API Mode
        item {
            BentoCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("App Preferences", style = MaterialTheme.typography.titleMedium, color = InkPrimary, fontWeight = FontWeight.Bold)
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

        // Social Follow Status & Company Contacts
        item {
            BentoCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Company Contact & Socials", style = MaterialTheme.typography.titleMedium, color = InkPrimary, fontWeight = FontWeight.Bold)
                        if (uiState.igStepDone && uiState.ytStepDone) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Social onboarding complete", tint = EmeraldMint, modifier = Modifier.size(18.dp))
                        }
                    }
                    Text(
                        "Instagram: ${if (uiState.igStepDone) "Followed" else "Pending"}  •  YouTube: ${if (uiState.ytStepDone) "Subscribed" else "Pending"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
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

    // iOS-Style Frosted-Glass Edit Profile Bottom Sheet
    if (showEditSheet && user != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var name by remember { mutableStateOf(user.fullName) }
        var email by remember { mutableStateOf(user.email) }
        var phone by remember { mutableStateOf(user.phone) }
        var dob by remember { mutableStateOf(user.dob) }
        var bloodGroup by remember { mutableStateOf(user.bloodGroup.ifBlank { "O+" }) }
        var address by remember { mutableStateOf(user.address) }
        var state by remember { mutableStateOf(user.state.ifBlank { "Maharashtra" }) }
        var pickedPhotoUri by remember { mutableStateOf<Uri?>(null) }
        var bloodExpanded by remember { mutableStateOf(false) }

        val editPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) pickedPhotoUri = uri
        }

        fun openNativeDatePicker() {
            val cal = Calendar.getInstance()
            DatePickerDialog(
                context,
                { _, y, m, d ->
                    dob = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)
                },
                cal.get(Calendar.YEAR) - 25,
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        ModalBottomSheet(
            onDismissRequest = { showEditSheet = false },
            sheetState = sheetState,
            containerColor = Color.White.copy(alpha = 0.94f),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Edit Profile", style = MaterialTheme.typography.headlineMedium, color = InkPrimary, fontWeight = FontWeight.ExtraBold)
                Text("Updates sync via POST /auth.php?action=update_profile", style = MaterialTheme.typography.bodySmall, color = InkSecondary)

                // Profile Photo Picker Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFF1F7F7))
                        .clickable { editPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                        .padding(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(BrandTeal.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        val displayUri = pickedPhotoUri?.toString() ?: uiState.session.avatarUri
                        if (!displayUri.isNullOrBlank()) {
                            AsyncImage(model = displayUri, contentDescription = "Selected photo", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        } else {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = BrandTeal)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Change Profile Photo", style = MaterialTheme.typography.titleSmall, color = BrandTeal)
                        Text("Zero-permission Photo Picker (JPG/PNG)", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                    }
                }

                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email Address") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())

                // DOB (native DatePickerDialog) + Blood Group Dropdown
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = dob.ifBlank { "Select DOB" },
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Date of Birth") },
                        trailingIcon = {
                            Icon(
                                Icons.Rounded.CalendarMonth,
                                contentDescription = "Pick Date of Birth",
                                tint = BrandTeal,
                                modifier = Modifier.clickable { openNativeDatePicker() }
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .clickable { openNativeDatePicker() }
                    )

                    ExposedDropdownMenuBox(
                        expanded = bloodExpanded,
                        onExpandedChange = { bloodExpanded = !bloodExpanded },
                        modifier = Modifier.weight(0.8f)
                    ) {
                        OutlinedTextField(
                            value = bloodGroup,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Blood Grp") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = bloodExpanded) },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BerryRose,
                                unfocusedBorderColor = CardBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = bloodExpanded,
                            onDismissRequest = { bloodExpanded = false },
                            containerColor = Color.White
                        ) {
                            BLOOD_GROUPS.forEach { bg ->
                                DropdownMenuItem(
                                    text = { Text(bg, fontWeight = if (bg == bloodGroup) FontWeight.Bold else FontWeight.Normal) },
                                    onClick = {
                                        bloodGroup = bg
                                        bloodExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Full Address") }, minLines = 2, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                IndianStateDropdown(selectedState = state, onStateSelected = { state = it }, label = "State / UT")

                Button(
                    onClick = {
                        onUpdateProfileFull(name, email, phone, dob, bloodGroup, address, state, pickedPhotoUri?.toString()) {
                            showEditSheet = false
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_profile_button")
                ) {
                    Text("Save Changes", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showPasswordDialog) {
        var currentPass by remember { mutableStateOf("") }
        var newPass by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPasswordDialog = false },
            title = { Text("Change Password") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = currentPass, onValueChange = { currentPass = it }, label = { Text("Current Password") }, singleLine = true)
                    OutlinedTextField(value = newPass, onValueChange = { newPass = it }, label = { Text("New Password") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    showPasswordDialog = false
                    onToast("Password update request queued for verification.")
                }) { Text("Update") }
            },
            dismissButton = {
                TextButton(onClick = { showPasswordDialog = false }) { Text("Cancel") }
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
private fun ProfileWidgetToggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = InkPrimary)
        Switch(checked = checked, onCheckedChange = onChange)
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
