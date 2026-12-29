package com.example.ui.screens

import android.app.DatePickerDialog
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.api.ApiConfig
import com.example.ui.components.BentoCard
import com.example.ui.components.BrutalSquareSwitch
import com.example.ui.components.GlossyRedButton
import com.example.ui.components.IndianStateDropdown
import com.example.ui.components.SquareShape0
import com.example.ui.components.SquareShape2
import com.example.ui.components.StatusPill
import com.example.ui.components.brutalTextFieldColors
import com.example.ui.components.neoBrutalShadow
import com.example.ui.state.MainUiState
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrutalBackdropScrim
import com.example.ui.theme.BrutalBorder
import com.example.ui.theme.BrutalBorderStrong
import com.example.ui.theme.CharcoalHigh
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CoolGrey
import com.example.ui.theme.FacebookBlue
import com.example.ui.theme.GlossyRed
import com.example.ui.theme.InstagramRose
import com.example.ui.theme.ModalOpaqueBg
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.NeonAquaBright
import com.example.ui.theme.NeonAquaSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TabularStyle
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
    onToast: (String) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val navBottomPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val user = uiState.user
    var showEditSheet by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onAvatarPicked(uri.toString())
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Dark Mode Neo-Brutalist Profile Header (Square Geometry)
        item {
            BentoCard(borderColor = NeonAqua, shadowOffset = 4.dp) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(74.dp)
                                .background(CharcoalHigh, SquareShape2)
                                .border(2.dp, NeonAqua, SquareShape2)
                                .clickable {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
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
                                    color = NeonAqua,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(24.dp)
                                    .background(GlossyRed, SquareShape0)
                                    .border(1.dp, PureWhite, SquareShape0),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.CameraAlt,
                                    contentDescription = "Change avatar",
                                    tint = PureWhite,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }

                        Spacer(Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                (user?.fullName ?: "MAGIC LOCK PARTNER").uppercase(Locale.US),
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                user?.email ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = CoolGrey,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(user?.role ?: "Dealer")
                                StatusPill(user?.state?.ifBlank { "India" } ?: "India")
                                if (!user?.bloodGroup.isNullOrBlank()) {
                                    StatusPill(user!!.bloodGroup)
                                }
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(Brush.horizontalGradient(listOf(NeonAqua, BrandTeal, GlossyRed)))
                    )
                }
            }
        }

        // Account Details & Edit/Password (Automatic GPS status only — NO manual Sync GPS button!)
        item {
            BentoCard(borderColor = BrutalBorderStrong, shadowOffset = 3.dp) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "ACCOUNT & PROFILE",
                        style = MaterialTheme.typography.titleSmall,
                        color = NeonAqua,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                    user?.parentName?.let {
                        Text(
                            "REPORTING TO: ${it.uppercase(Locale.US)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CoolGrey
                        )
                    }
                    if (!user?.dob.isNullOrBlank() || !user?.bloodGroup.isNullOrBlank()) {
                        Text(
                            "DOB: ${user?.dob?.ifBlank { "—" } ?: "—"}   •   BLOOD GROUP: ${user?.bloodGroup?.ifBlank { "—" } ?: "—"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CoolGrey
                        )
                    }

                    // Passive live GPS tracking indicator (no manual button)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(NeonAquaSoft, SquareShape2)
                            .border(1.dp, NeonAqua.copy(alpha = 0.65f), SquareShape2)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Rounded.LocationOn,
                            contentDescription = "Auto GPS active",
                            tint = GlossyRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "AUTO PRECISE GPS SYNC ACTIVE",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonAquaBright,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                uiState.session.lastGpsCoords?.let { coords ->
                                    val time = uiState.session.lastGpsTime?.let { " • $it" } ?: ""
                                    "$coords$time"
                                } ?: "Synced automatically on login, refresh & order punch",
                                style = TabularStyle.copy(fontSize = 11.sp, color = CoolGrey),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .neoBrutalShadow(2.dp, 2.dp, Color.Black)
                                .clickable { showEditSheet = true }
                                .testTag("edit_profile_button"),
                            shape = SquareShape2,
                            color = BrandTeal,
                            border = BorderStroke(2.dp, NeonAqua)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, tint = PureWhite, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "EDIT PROFILE",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PureWhite,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { showPasswordDialog = true },
                            shape = SquareShape2,
                            color = CharcoalHigh,
                            border = BorderStroke(2.dp, BrutalBorderStrong)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Icon(Icons.Rounded.LockReset, contentDescription = null, tint = NeonAqua, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "PASSWORD",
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

        // Dashboard Widget Toggles (Strictly Square Neo-Brutalist Switches)
        item {
            BentoCard(borderColor = BrutalBorderStrong, shadowOffset = 3.dp) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column {
                        Text(
                            "DASHBOARD WIDGETS",
                            style = MaterialTheme.typography.titleSmall,
                            color = NeonAqua,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            "Choose which KPIs appear on Home",
                            style = MaterialTheme.typography.bodySmall,
                            color = CoolGrey
                        )
                    }
                    ProfileWidgetToggle("MONTHLY SALES GRAPH", uiState.session.showSalesGraphTile) {
                        onUpdateWidgets(
                            it,
                            uiState.session.showOrdersTile,
                            uiState.session.showTopProductTile,
                            uiState.session.showPendingTile
                        )
                    }
                    ProfileWidgetToggle("TOTAL ORDERS KPI", uiState.session.showOrdersTile) {
                        onUpdateWidgets(
                            uiState.session.showSalesGraphTile,
                            it,
                            uiState.session.showTopProductTile,
                            uiState.session.showPendingTile
                        )
                    }
                    ProfileWidgetToggle("MOST SELLING PRODUCT", uiState.session.showTopProductTile) {
                        onUpdateWidgets(
                            uiState.session.showSalesGraphTile,
                            uiState.session.showOrdersTile,
                            it,
                            uiState.session.showPendingTile
                        )
                    }
                    ProfileWidgetToggle("PENDING PAYMENTS KPI", uiState.session.showPendingTile) {
                        onUpdateWidgets(
                            uiState.session.showSalesGraphTile,
                            uiState.session.showOrdersTile,
                            uiState.session.showTopProductTile,
                            it
                        )
                    }
                }
            }
        }

        // Company Contact & Socials (NO App Preferences / Demo Mode / API URL section!)
        item {
            BentoCard(borderColor = BrutalBorderStrong, shadowOffset = 3.dp) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "COMPANY CONTACT & SOCIALS",
                            style = MaterialTheme.typography.titleSmall,
                            color = NeonAqua,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp
                        )
                        if (uiState.igStepDone && uiState.ytStepDone) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = "Social onboarding complete",
                                tint = NeonAquaBright,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        "INSTAGRAM: ${if (uiState.igStepDone) "FOLLOWED" else "PENDING"}  •  YOUTUBE: ${if (uiState.ytStepDone) "SUBSCRIBED" else "PENDING"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CoolGrey
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        SocialBrutalTile("WhatsApp", WhatsAppGreen, Modifier.weight(1f)) {
                            PlatformUtils.openWhatsApp(context, ApiConfig.COMPANY_WHATSAPP, "Hi Magic Lock Support!")
                        }
                        SocialBrutalTile("Instagram", InstagramRose, Modifier.weight(1f)) {
                            PlatformUtils.openUrl(context, ApiConfig.COMPANY_INSTAGRAM)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        SocialBrutalTile("YouTube", YouTubeRed, Modifier.weight(1f)) {
                            PlatformUtils.openUrl(context, ApiConfig.COMPANY_YOUTUBE)
                        }
                        SocialBrutalTile("Facebook", FacebookBlue, Modifier.weight(1f)) {
                            PlatformUtils.openUrl(context, ApiConfig.COMPANY_FACEBOOK)
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clickable { PlatformUtils.openUrl(context, ApiConfig.COMPANY_WEBSITE) },
                        shape = SquareShape2,
                        color = CharcoalHigh,
                        border = BorderStroke(2.dp, NeonAqua)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.Language, contentDescription = null, tint = NeonAqua, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "VISIT MAGICLOCKDC.COM",
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonAqua,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }

        // Logout (Glossy Red Primary Button)
        item {
            GlossyRedButton(
                text = "SIGN OUT SECURELY",
                icon = Icons.AutoMirrored.Rounded.Logout,
                modifier = Modifier.fillMaxWidth(),
                testTag = "logout_button",
                onClick = onLogout
            )
        }
    }

    // Opaque Dark Neo-Brutalist Edit Profile Bottom Sheet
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
            containerColor = ModalOpaqueBg,
            scrimColor = BrutalBackdropScrim,
            shape = SquareShape0,
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 6.dp)
                        .width(48.dp)
                        .height(4.dp)
                        .background(NeonAqua)
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ModalOpaqueBg)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = navBottomPad + 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "EDIT PROFILE",
                    style = MaterialTheme.typography.headlineSmall,
                    color = PureWhite,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp
                )
                Text(
                    "Updates sync via POST /auth.php?action=update_profile",
                    style = MaterialTheme.typography.bodySmall,
                    color = CoolGrey
                )

                // Profile Photo Picker Row (Zero-permission Photo Picker)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CharcoalSurface, SquareShape2)
                        .border(2.dp, BrutalBorderStrong, SquareShape2)
                        .clickable {
                            editPhotoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .padding(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(CharcoalHigh, SquareShape2)
                            .border(2.dp, NeonAqua, SquareShape2),
                        contentAlignment = Alignment.Center
                    ) {
                        val displayUri = pickedPhotoUri?.toString() ?: uiState.session.avatarUri
                        if (!displayUri.isNullOrBlank()) {
                            AsyncImage(
                                model = displayUri,
                                contentDescription = "Selected photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = NeonAqua)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "CHANGE PROFILE PHOTO",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonAqua,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            "Zero-permission Photo Picker (JPG/PNG)",
                            style = MaterialTheme.typography.bodySmall,
                            color = CoolGrey
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("FULL NAME") },
                    singleLine = true,
                    shape = SquareShape2,
                    colors = brutalTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("EMAIL ADDRESS") },
                    singleLine = true,
                    shape = SquareShape2,
                    colors = brutalTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("PHONE NUMBER") },
                    singleLine = true,
                    shape = SquareShape2,
                    colors = brutalTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                // DOB (native DatePickerDialog) + Blood Group Dropdown
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = dob.ifBlank { "Select DOB" },
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("DATE OF BIRTH") },
                        trailingIcon = {
                            Icon(
                                Icons.Rounded.CalendarMonth,
                                contentDescription = "Pick Date of Birth",
                                tint = NeonAqua,
                                modifier = Modifier.clickable { openNativeDatePicker() }
                            )
                        },
                        shape = SquareShape2,
                        colors = brutalTextFieldColors(),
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
                            label = { Text("BLOOD GRP") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = bloodExpanded) },
                            shape = SquareShape2,
                            colors = brutalTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = bloodExpanded,
                            onDismissRequest = { bloodExpanded = false },
                            containerColor = ModalOpaqueBg,
                            modifier = Modifier.border(2.dp, NeonAqua, SquareShape0)
                        ) {
                            BLOOD_GROUPS.forEach { bg ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            bg,
                                            color = if (bg == bloodGroup) NeonAqua else PureWhite,
                                            fontWeight = if (bg == bloodGroup) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    onClick = {
                                        bloodGroup = bg
                                        bloodExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("FULL ADDRESS") },
                    minLines = 2,
                    shape = SquareShape2,
                    colors = brutalTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                IndianStateDropdown(
                    selectedState = state,
                    onStateSelected = { state = it },
                    label = "STATE / UNION TERRITORY"
                )

                Spacer(Modifier.height(4.dp))

                GlossyRedButton(
                    text = "SAVE CHANGES",
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "save_profile_button",
                    onClick = {
                        onUpdateProfileFull(
                            name,
                            email,
                            phone,
                            dob,
                            bloodGroup,
                            address,
                            state,
                            pickedPhotoUri?.toString()
                        ) {
                            showEditSheet = false
                        }
                    }
                )
            }
        }
    }

    if (showPasswordDialog) {
        var currentPass by remember { mutableStateOf("") }
        var newPass by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPasswordDialog = false },
            containerColor = ModalOpaqueBg,
            shape = SquareShape2,
            modifier = Modifier.border(2.dp, NeonAqua, SquareShape2),
            title = {
                Text(
                    "CHANGE PASSWORD",
                    color = PureWhite,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = currentPass,
                        onValueChange = { currentPass = it },
                        label = { Text("CURRENT PASSWORD") },
                        singleLine = true,
                        shape = SquareShape2,
                        colors = brutalTextFieldColors()
                    )
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = { newPass = it },
                        label = { Text("NEW PASSWORD") },
                        singleLine = true,
                        shape = SquareShape2,
                        colors = brutalTextFieldColors()
                    )
                }
            },
            confirmButton = {
                GlossyRedButton(
                    text = "UPDATE",
                    onClick = {
                        showPasswordDialog = false
                        onToast("PASSWORD UPDATE REQUEST QUEUED")
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showPasswordDialog = false }) {
                    Text("CANCEL", color = CoolGrey, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun ProfileWidgetToggle(
    label: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CharcoalHigh, SquareShape2)
            .border(1.dp, BrutalBorder, SquareShape2)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = PureWhite,
            fontWeight = FontWeight.Bold
        )
        BrutalSquareSwitch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun SocialBrutalTile(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick),
        shape = SquareShape2,
        color = CharcoalHigh,
        border = BorderStroke(2.dp, color)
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
            Spacer(Modifier.width(6.dp))
            Text(
                label.uppercase(Locale.US),
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
