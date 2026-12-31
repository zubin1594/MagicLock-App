package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.Image
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.api.ApiConfig
import com.example.data.api.UserProfile
import com.example.data.local.DashboardWidgetIds
import com.example.ui.components.AccentGradientIconBadge
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayHeroShape
import com.example.ui.components.ClayIconBadge
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.ClaySecondaryButton
import com.example.ui.components.ClayStatusPill
import com.example.ui.components.ClayTextField
import com.example.ui.components.ClayTopHeader
import com.example.ui.components.ClayFilterChip
import com.example.ui.i18n.AppLocale
import com.example.ui.state.MainUiState
import com.example.ui.theme.BrandBrightTeal
import com.example.ui.theme.BrandDeepTeal
import com.example.ui.theme.BrandMutedTeal
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.FacebookBlue
import com.example.ui.theme.InstagramRose
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.YouTubeRed
import com.example.util.PlatformUtils
import com.example.util.QrCodeUtil
import kotlinx.coroutines.launch

/**
 * Profile Screen (Monochrome Peeled Glassmorphism Dark/Light Mode):
 * - Pitch Black Dark / Minimal Light Mode Toggle
 * - Sleek Magic Lock Digital ID Card preview + "Share ID Card PDF" generator
 * - Security & App Lock: Biometric Unlock + 4-Digit Passcode (PIN)
 * - Edit Profile opens dedicated full-screen EditProfileScreen (no bottom sheet)
 */
@Composable
fun ProfileScreen(
    uiState: MainUiState,
    onOpenAlerts: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenEditProfile: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onSelectAppLanguage: (String) -> Unit = {},
    onToggleBiometric: (Boolean) -> Unit,
    onEnablePasscode: (String) -> Unit,
    onDisablePasscode: () -> Unit,
    onUpdateDashboardWidgets: (isTelecaller: Boolean, widgets: List<String>) -> Unit,
    onAvatarPicked: (String) -> Unit,
    onChangePassword: (current: String, newPass: String, confirm: String, onDone: () -> Unit) -> Unit,
    onToast: (String) -> Unit,
    onLockApp: () -> Unit = {},
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val user = uiState.user

    var showChangePassword by remember { mutableStateOf(false) }
    var showCustomizeDashboard by remember { mutableStateOf(false) }
    var showSetupPinDialog by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var isSharingIdPdf by remember { mutableStateOf(false) }
    var isDownloadingIdPdf by remember { mutableStateOf(false) }

    val biometricAvailable = remember(context) {
        BiometricManager.from(context).canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.BIOMETRIC_WEAK
        ) == BiometricManager.BIOMETRIC_SUCCESS
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAvatarPicked(uri.toString())
        }
    }

    val avatarModel: Any? = uiState.session.avatarUri ?: user?.avatarUrl
    val currentWidgets = if (uiState.isTelecaller) uiState.session.telecallerWidgets else uiState.session.dealerWidgets

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ClayTopHeader(
                    title = "Profile",
                    subtitle = user?.role ?: "Magic Lock Partner",
                    unreadCount = uiState.unreadBroadcastCount,
                    onBellClick = onOpenAlerts
                )
            }

            // Profile Identity Header Card
            item {
                ClayCard(
                    shape = ClayHeroShape,
                    elevation = 14.dp,
                    contentPadding = PaddingValues(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(74.dp)
                                .clip(CircleShape)
                                .background(palette.accentSoftBg)
                                .border(1.5.dp, palette.accentRing, CircleShape)
                                .clickable {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (avatarModel != null) {
                                AsyncImage(
                                    model = avatarModel,
                                    contentDescription = "Profile photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = "Select profile photo",
                                    tint = palette.accentPrimary,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(BrandDeepTeal, BrandMutedTeal, BrandBrightTeal))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CameraAlt,
                                    contentDescription = "Change photo",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }

                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = user?.fullName?.ifBlank { "Magic Lock User" } ?: "Magic Lock User",
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.inkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = user?.email.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkSecondary
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ClayStatusPill(
                                    text = user?.role ?: "Partner",
                                    backgroundColor = palette.accentSoftBg,
                                    contentColor = palette.accentPrimary
                                )
                                if (!user?.state.isNullOrBlank()) {
                                    ClayStatusPill(
                                        text = user!!.state,
                                        backgroundColor = palette.trackBg,
                                        contentColor = palette.inkSecondary
                                    )
                                }
                            }
                        }
                    }

                    if (!user?.userCode.isNullOrBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Partner ID: ${user!!.userCode}  ·  ${user.phone}",
                            style = MonoCodeStyle,
                            color = palette.inkSecondary
                        )
                    }
                }
            }

            // Sleek Magic Lock Digital ID Card Preview + Download ID + Share ID
            if (user != null) {
                item {
                    DigitalIdCardSection(
                        user = user,
                        avatarModel = avatarModel,
                        isSharing = isSharingIdPdf,
                        isDownloading = isDownloadingIdPdf,
                        onDownloadPdf = {
                            if (!isDownloadingIdPdf) {
                                isDownloadingIdPdf = true
                                scope.launch {
                                    val savedName = PlatformUtils.saveDigitalIdCardPdfToDownloads(
                                        context = context,
                                        user = user,
                                        avatarUri = uiState.session.avatarUri
                                    )
                                    isDownloadingIdPdf = false
                                    if (savedName != null) {
                                        onToast("ID Card saved to Downloads: $savedName")
                                    } else {
                                        onToast("Could not save Digital ID Card PDF.")
                                    }
                                }
                            }
                        },
                        onSharePdf = {
                            if (!isSharingIdPdf) {
                                isSharingIdPdf = true
                                scope.launch {
                                    val ok = PlatformUtils.generateAndShareDigitalIdCardPdf(
                                        context = context,
                                        user = user,
                                        avatarUri = uiState.session.avatarUri
                                    )
                                    isSharingIdPdf = false
                                    if (!ok) {
                                        onToast("Could not generate Digital ID Card PDF.")
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    )
                }
            }

            // Appearance (Pitch Black Dark / Minimal Light)
            item {
                ClayCard(
                    elevation = 10.dp,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            AccentGradientIconBadge(
                                icon = if (uiState.isDarkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                size = 42.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (uiState.isDarkMode) "Pitch Black (Dark)" else "Minimal Light",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.inkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Monochrome peeled-glass theme",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.inkSecondary
                                )
                            }
                        }
                        Switch(
                            checked = uiState.isDarkMode,
                            onCheckedChange = onToggleDarkMode,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = BrandDeepTeal,
                                uncheckedThumbColor = palette.inkPrimary,
                                uncheckedTrackColor = palette.trackBg
                            ),
                            modifier = Modifier.testTag("profile_dark_mode_switch")
                        )
                    }
                }
            }

            // App Language Toggle (English / हिन्दी)
            item {
                ClayCard(
                    elevation = 10.dp,
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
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
                            ClayIconBadge(
                                icon = Icons.Rounded.Language,
                                backgroundColor = palette.accentSoftBg,
                                iconTint = palette.accentPrimary,
                                size = 40.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = s.languageSection,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.inkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = s.languageSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.inkSecondary
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ClayFilterChip(
                            label = "English",
                            selected = uiState.session.appLanguage != "hi",
                            onClick = { onSelectAppLanguage("en") },
                            modifier = Modifier.weight(1f),
                            testTag = "profile_lang_en"
                        )
                        ClayFilterChip(
                            label = "हिन्दी (Hindi)",
                            selected = uiState.session.appLanguage == "hi",
                            onClick = { onSelectAppLanguage("hi") },
                            modifier = Modifier.weight(1f),
                            testTag = "profile_lang_hi"
                        )
                    }
                }
            }

            // Security & App Lock Card (Biometric Unlock + 4-Digit Passcode)
            item {
                ClayCard(
                    elevation = 10.dp,
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Security & App Lock",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.inkPrimary,
                            fontWeight = FontWeight.Bold
                        )

                        // Biometric Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                ClayIconBadge(
                                    icon = Icons.Rounded.Fingerprint,
                                    backgroundColor = palette.accentSoftBg,
                                    iconTint = palette.accentPrimary,
                                    size = 40.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Biometric Unlock",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = palette.inkPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (biometricAvailable) "Use Fingerprint or Face on open" else "Not enrolled on this device",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.inkSecondary
                                    )
                                }
                            }
                            Switch(
                                checked = uiState.session.isBiometricEnabled,
                                onCheckedChange = { wantEnable ->
                                    if (wantEnable && !biometricAvailable) {
                                        onToast("Enroll Fingerprint or Face in device settings first.")
                                    } else {
                                        onToggleBiometric(wantEnable)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = BrandDeepTeal,
                                    uncheckedThumbColor = palette.inkPrimary,
                                    uncheckedTrackColor = palette.trackBg
                                ),
                                modifier = Modifier.testTag("profile_biometric_switch")
                            )
                        }

                        HorizontalDivider(color = palette.divider)

                        // 4-Digit Passcode Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                ClayIconBadge(
                                    icon = Icons.Rounded.Pin,
                                    backgroundColor = palette.accentSoftBg,
                                    iconTint = palette.accentPrimary,
                                    size = 40.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "4-Digit Passcode (PIN)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = palette.inkPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (uiState.session.isPasscodeEnabled) "Passcode lock is active" else "Lock app with a 4-digit PIN",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.inkSecondary
                                    )
                                }
                            }
                            Switch(
                                checked = uiState.session.isPasscodeEnabled,
                                onCheckedChange = { wantEnable ->
                                    if (wantEnable) {
                                        showSetupPinDialog = true
                                    } else {
                                        onDisablePasscode()
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = BrandDeepTeal,
                                    uncheckedThumbColor = palette.inkPrimary,
                                    uncheckedTrackColor = palette.trackBg
                                ),
                                modifier = Modifier.testTag("profile_passcode_switch")
                            )
                        }

                        if (uiState.session.isPasscodeEnabled) {
                            ClaySecondaryButton(
                                text = "Change 4-Digit PIN",
                                icon = Icons.Rounded.Pin,
                                onClick = { showSetupPinDialog = true },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "profile_change_pin_button"
                            )
                        }
                    }
                }
            }

            // Workspace & Account Actions
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProfileActionRow(
                        title = "Edit Profile",
                        subtitle = "Full-page editor · Photo, Name, Email, Phone, Address, State",
                        icon = Icons.Rounded.Edit,
                        testTag = "profile_edit_button",
                        onClick = onOpenEditProfile
                    )
                    ProfileActionRow(
                        title = "Customize Dashboard",
                        subtitle = "${currentWidgets.size} of 6 KPI widgets active on your home screen",
                        icon = Icons.Rounded.DashboardCustomize,
                        testTag = "profile_customize_dashboard_button",
                        onClick = { showCustomizeDashboard = true }
                    )
                    ProfileActionRow(
                        title = "Downloads (Media & Docs)",
                        subtitle = "Official Magic Lock videos, brochures & PDF manuals",
                        icon = Icons.Rounded.DownloadForOffline,
                        testTag = "profile_downloads_button",
                        onClick = onOpenDownloads
                    )
                    ProfileActionRow(
                        title = "Change Password",
                        subtitle = "Update your Magic Lock account password",
                        icon = Icons.Rounded.LockReset,
                        testTag = "profile_change_password_button",
                        onClick = { showChangePassword = true }
                    )
                    ProfileActionRow(
                        title = "Broadcast Alerts",
                        subtitle = "${uiState.unreadBroadcastCount} unread · Company announcements",
                        icon = Icons.Rounded.Campaign,
                        testTag = "profile_broadcasts_button",
                        onClick = onOpenAlerts
                    )
                }
            }

            // Official Social Channels
            item {
                ClayCard(
                    elevation = 10.dp,
                    contentPadding = PaddingValues(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Text(
                        text = s.officialChannelsTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Follow updates, product launches & tutorials on magiclockdc.com",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ClaySecondaryButton(
                            text = "Instagram",
                            icon = Icons.Rounded.Public,
                            contentColor = InstagramRose,
                            onClick = { PlatformUtils.openUrl(context, ApiConfig.COMPANY_INSTAGRAM) },
                            modifier = Modifier.weight(1f),
                            testTag = "profile_instagram"
                        )
                        ClaySecondaryButton(
                            text = "Facebook",
                            icon = Icons.Rounded.ThumbUp,
                            contentColor = FacebookBlue,
                            onClick = { PlatformUtils.openUrl(context, ApiConfig.COMPANY_FACEBOOK) },
                            modifier = Modifier.weight(1f),
                            testTag = "profile_facebook"
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ClaySecondaryButton(
                            text = "YouTube",
                            icon = Icons.Rounded.PlayCircle,
                            contentColor = YouTubeRed,
                            onClick = { PlatformUtils.openUrl(context, ApiConfig.COMPANY_YOUTUBE) },
                            modifier = Modifier.weight(1f),
                            testTag = "profile_youtube"
                        )
                        ClaySecondaryButton(
                            text = "WhatsApp",
                            icon = Icons.Rounded.Chat,
                            contentColor = WhatsAppGreen,
                            onClick = { PlatformUtils.openWhatsAppChat(context, ApiConfig.COMPANY_WHATSAPP) },
                            modifier = Modifier.weight(1f),
                            testTag = "profile_whatsapp"
                        )
                    }
                }
            }

            // Lock App (keeps session & quick unlock intact) + Sign Out
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (uiState.session.hasAppLockConfigured) {
                        ClaySecondaryButton(
                            text = "Lock App",
                            icon = Icons.Rounded.Lock,
                            contentColor = palette.accentPrimary,
                            onClick = onLockApp,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "profile_lock_app_button"
                        )
                    }
                    ClaySecondaryButton(
                        text = s.signOut,
                        icon = Icons.AutoMirrored.Rounded.Logout,
                        contentColor = palette.errorText,
                        onClick = { showLogoutConfirm = true },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "profile_logout_button"
                    )
                }
            }
        }
    }

    if (showCustomizeDashboard) {
        CustomizeDashboardSheet(
            isTelecaller = uiState.isTelecaller,
            selectedIds = currentWidgets,
            onDismiss = { showCustomizeDashboard = false },
            onSave = { updated ->
                onUpdateDashboardWidgets(uiState.isTelecaller, updated)
                showCustomizeDashboard = false
            }
        )
    }

    if (showChangePassword) {
        ChangePasswordSheet(
            isLoading = uiState.isLoading,
            onDismiss = { showChangePassword = false },
            onSubmit = { curr, newP, conf ->
                onChangePassword(curr, newP, conf) {
                    showChangePassword = false
                }
            }
        )
    }

    if (showSetupPinDialog) {
        SetupPasscodeDialog(
            onDismiss = { showSetupPinDialog = false },
            onConfirmPin = { pin ->
                onEnablePasscode(pin)
                showSetupPinDialog = false
            }
        )
    }
    if (showLogoutConfirm) {
        Dialog(onDismissRequest = { showLogoutConfirm = false }) {
            ClayCard(
                shape = ClayHeroShape,
                contentPadding = PaddingValues(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = s.signOutConfirmTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (uiState.session.hasAppLockConfigured) {
                            "${s.signOutConfirmBody}\n\nNote: To just lock the screen without signing out, use \"Lock App\". Quick unlock (Biometrics / 4-Digit Passcode) will remain saved unless your server session expires."
                        } else {
                            s.signOutConfirmBody
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ClaySecondaryButton(
                            text = s.cancel,
                            onClick = { showLogoutConfirm = false },
                            modifier = Modifier.weight(1f),
                            testTag = "logout_confirm_cancel"
                        )
                        ClayPrimaryButton(
                            text = s.signOut,
                            onClick = {
                                showLogoutConfirm = false
                                onLogout()
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "logout_confirm_yes"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DigitalIdCardSection(
    user: UserProfile,
    avatarModel: Any?,
    isSharing: Boolean,
    isDownloading: Boolean,
    onDownloadPdf: () -> Unit,
    onSharePdf: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppLocale.strings
    val qrBitmap = remember {
        QrCodeUtil.generateQrBitmap(QrCodeUtil.MAGIC_LOCK_WEBSITE_URL, 240)
    }
    val palette = ClayTheme.colors
    val cardShape = RoundedCornerShape(22.dp)

    ClayCard(
        shape = ClayHeroShape,
        elevation = 14.dp,
        contentPadding = PaddingValues(18.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Badge,
                    contentDescription = null,
                    tint = palette.accentPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Magic Lock Digital ID Card",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.inkPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            ClayStatusPill(
                text = user.role.ifBlank { "Partner" },
                backgroundColor = palette.accentSoftBg,
                contentColor = palette.accentPrimary
            )
        }

        Spacer(Modifier.height(12.dp))

        // Sleek Pitch-Black Printable ID Preview
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(Color(0xFF0A0A0A))
                .border(1.dp, Color(0x33FFFFFF), cardShape)
        ) {
            // Magic Lock deep teal -> muted teal -> aqua header strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            0f to BrandDeepTeal,
                            0.58f to BrandMutedTeal,
                            1f to BrandBrightTeal
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "MAGIC LOCK",
                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.2.sp),
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "AUTHORIZED DIGITAL ID • magiclockdc.com",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = Color(0xFFE6FFFC)
                    )
                }
                Text(
                    text = user.userCode.ifBlank { "ML-${user.id}" },
                    style = MonoCodeStyle.copy(fontSize = 11.sp),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .border(1.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (avatarModel != null) {
                            AsyncImage(
                                model = avatarModel,
                                contentDescription = "ID card photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = BrandDeepTeal,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user.fullName.ifBlank { "Magic Lock Partner" },
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFF5F5F5),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = listOf(user.city, user.state).filter { it.isNotBlank() }.joinToString(", ").ifBlank { "India" },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFA1A1AA),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = user.phone.ifBlank { "—" },
                            style = MonoCodeStyle.copy(fontSize = 11.sp),
                            color = BrandBrightTeal
                        )
                    }
                }

                HorizontalDivider(color = Color(0x332ED1C6))

                // Compact ID details preview covering all 9 required fields + QR code
                IdPreviewRow("Area / City", user.city.ifBlank { "—" }, "Aadhaar", formatAadhaarCompact(user.aadhaar))
                IdPreviewRow("State", user.state.ifBlank { "—" }, "Email", user.email.ifBlank { "—" })
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text(
                            text = "FULL ADDRESS",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = Color(0xFF71717A),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = user.address.ifBlank { "—" },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE4E4E7),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "SCAN TO VERIFY • magiclockdc.com",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                            color = BrandBrightTeal,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (qrBitmap != null) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White)
                                .padding(3.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "QR code linking to magiclockdc.com",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ClaySecondaryButton(
                text = if (isDownloading) "Saving..." else s.downloadId,
                icon = Icons.Rounded.Download,
                enabled = !isDownloading && !isSharing,
                onClick = onDownloadPdf,
                modifier = Modifier.weight(1f),
                testTag = "download_id_card_pdf_button"
            )
            ClayPrimaryButton(
                text = if (isSharing) "PDF..." else s.shareId,
                icon = Icons.Rounded.Share,
                isLoading = isSharing,
                enabled = !isSharing && !isDownloading,
                onClick = onSharePdf,
                modifier = Modifier.weight(1f),
                testTag = "share_id_card_pdf_button"
            )
        }
    }
}

@Composable
private fun IdPreviewRow(
    labelLeft: String,
    valueLeft: String,
    labelRight: String,
    valueRight: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = labelLeft.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = Color(0xFF71717A),
                fontWeight = FontWeight.Bold
            )
            Text(
                text = valueLeft,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFE4E4E7),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = labelRight.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = Color(0xFF71717A),
                fontWeight = FontWeight.Bold
            )
            Text(
                text = valueRight,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFE4E4E7),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatAadhaarCompact(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    return if (digits.length == 12) {
        "${digits.substring(0, 4)} ${digits.substring(4, 8)} ${digits.substring(8, 12)}"
    } else {
        raw.ifBlank { "—" }
    }
}

@Composable
private fun ProfileActionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    val palette = ClayTheme.colors
    ClayCard(
        elevation = 8.dp,
        contentPadding = PaddingValues(16.dp),
        onClick = onClick,
        testTag = testTag,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                ClayIconBadge(
                    icon = icon,
                    backgroundColor = palette.accentSoftBg,
                    iconTint = palette.accentPrimary,
                    size = 42.dp
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary, fontWeight = FontWeight.Bold)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.inkSecondary)
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = palette.inkMuted
            )
        }
    }
}

@Composable
private fun SetupPasscodeDialog(
    onDismiss: () -> Unit,
    onConfirmPin: (String) -> Unit
) {
    val palette = ClayTheme.colors
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    val mismatch = confirmPin.length == 4 && pin != confirmPin
    val valid = pin.length == 4 && confirmPin.length == 4 && pin == confirmPin

    Dialog(onDismissRequest = onDismiss) {
        ClayCard(
            shape = ClayHeroShape,
            contentPadding = PaddingValues(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Set 4-Digit Passcode",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.inkPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Stored securely using salted SHA-256 hashing on this device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary
                )
                ClayTextField(
                    value = pin,
                    onValueChange = { pin = it.filter { c -> c.isDigit() }.take(4) },
                    label = "New 4-Digit PIN *",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    testTag = "setup_pin_input"
                )
                ClayTextField(
                    value = confirmPin,
                    onValueChange = { confirmPin = it.filter { c -> c.isDigit() }.take(4) },
                    label = "Confirm 4-Digit PIN *",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    isError = mismatch,
                    supportingText = if (mismatch) "PINs do not match" else "${confirmPin.length}/4 digits",
                    testTag = "setup_pin_confirm_input"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ClaySecondaryButton(
                        text = "Cancel",
                        onClick = onDismiss,
                        modifier = Modifier.weight(0.48f)
                    )
                    ClayPrimaryButton(
                        text = "Enable PIN",
                        enabled = valid,
                        onClick = { onConfirmPin(pin) },
                        modifier = Modifier.weight(1f),
                        testTag = "setup_pin_save_button"
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomizeDashboardSheet(
    isTelecaller: Boolean,
    selectedIds: List<String>,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    val palette = ClayTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var picked by remember(selectedIds) { mutableStateOf(selectedIds) }

    val options = if (isTelecaller) {
        listOf(
            DashboardWidgetIds.TOTAL_LEADS to ("Total Leads" to "All synced Meta Ads leads"),
            DashboardWidgetIds.UNATTENDED_LEADS to ("Unattended Leads" to "New untouched enquiries"),
            DashboardWidgetIds.FOLLOWUP_DUE to ("Follow-up Due" to "Scheduled callbacks pending"),
            DashboardWidgetIds.CLOSED_LEADS to ("Closed Leads" to "Successfully converted leads"),
            DashboardWidgetIds.CALLS_LOGGED to ("Calls Logged" to "Total outbound calls attempted"),
            DashboardWidgetIds.CONVERSION_RATE to ("Conversion Rate" to "Closed percentage of total leads")
        )
    } else {
        listOf(
            DashboardWidgetIds.TOTAL_SALES to ("Total Sales" to "Live revenue across orders"),
            DashboardWidgetIds.TOTAL_ORDERS to ("Total Orders" to "Count of punched orders"),
            DashboardWidgetIds.TOP_PRODUCT to ("Top Product" to "Most-ordered Magic Lock SKU"),
            DashboardWidgetIds.PENDING_PAYMENTS to ("Pending Payments" to "Unpaid balance due"),
            DashboardWidgetIds.INSURANCE_RENEWED to ("Insurance Renewed" to "Renewed New India policies"),
            DashboardWidgetIds.MONTHLY_TARGET to ("Monthly Target" to "Progress against monthly quota")
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surfaceSheet
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Customize Dashboard KPIs",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.inkPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Select between 4 and 6 KPI widgets to display on your dashboard (${picked.size}/6 selected).",
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary
            )

            options.forEach { (id, pair) ->
                val isSelected = id in picked
                ClayCard(
                    elevation = if (isSelected) 10.dp else 4.dp,
                    contentPadding = PaddingValues(14.dp),
                    highlighted = isSelected,
                    onClick = {
                        picked = if (isSelected) {
                            if (picked.size > 4) picked - id else picked
                        } else {
                            if (picked.size < 6) picked + id else picked
                        }
                    },
                    testTag = "widget_toggle_$id",
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(pair.first, style = MaterialTheme.typography.titleSmall, color = palette.inkPrimary, fontWeight = FontWeight.Bold)
                            Text(pair.second, style = MaterialTheme.typography.bodySmall, color = palette.inkSecondary)
                        }
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) Brush.linearGradient(listOf(BrandDeepTeal, BrandMutedTeal, BrandBrightTeal))
                                    else Brush.linearGradient(listOf(palette.trackBg, palette.trackBg))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            ClayPrimaryButton(
                text = "Save Dashboard Layout (${picked.size} Widgets)",
                enabled = picked.size in 4..6,
                onClick = { onSave(picked) },
                modifier = Modifier.fillMaxWidth(),
                testTag = "save_dashboard_widgets_button"
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChangePasswordSheet(
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit
) {
    val palette = ClayTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var current by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }

    val mismatch = confirm.isNotEmpty() && newPass != confirm
    val valid = current.isNotBlank() && newPass.length >= 6 && newPass == confirm

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surfaceSheet
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Change Password", style = MaterialTheme.typography.headlineMedium, color = palette.inkPrimary, fontWeight = FontWeight.Bold)
            ClayTextField(
                value = current,
                onValueChange = { current = it },
                label = "Current Password *",
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )
            ClayTextField(
                value = newPass,
                onValueChange = { newPass = it },
                label = "New Password (min 6 chars) *",
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )
            ClayTextField(
                value = confirm,
                onValueChange = { confirm = it },
                label = "Confirm New Password *",
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                isError = mismatch,
                supportingText = if (mismatch) "Passwords do not match" else null
            )
            ClayPrimaryButton(
                text = "Update Password",
                isLoading = isLoading,
                enabled = !isLoading && valid,
                onClick = { onSubmit(current, newPass, confirm) },
                modifier = Modifier.fillMaxWidth(),
                testTag = "submit_change_password_button"
            )
        }
    }
}
