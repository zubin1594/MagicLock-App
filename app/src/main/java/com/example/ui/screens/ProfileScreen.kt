package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.zIndex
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
import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import java.util.Calendar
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
import com.example.ui.components.FacebookBrandLogo
import com.example.ui.components.FrostedModalDefaults
import com.example.ui.components.FrostedModalDialog
import com.example.ui.components.InstagramBrandLogo
import com.example.ui.components.SocialChannelLogoButton
import com.example.ui.components.WhatsAppBrandLogo
import com.example.ui.components.YouTubeBrandLogo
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

    val isHi = s.langCode == "hi"
    val avatarModel: Any? = ApiConfig.resolveMediaUrl(user?.effectivePhotoUrl, uiState.session.baseUrl)
        ?: uiState.session.avatarUri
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
                    title = s.profileTitle,
                    subtitle = user?.role ?: s.partnerDesk,
                    unreadCount = uiState.unreadBroadcastCount,
                    onBellClick = onOpenAlerts
                )
            }

            // Profile Identity Header Card (Top profile picture is display-only; photo editing is strictly in Edit Profile)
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
                                .border(1.5.dp, palette.accentRing, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (avatarModel != null) {
                                AsyncImage(
                                    model = avatarModel,
                                    contentDescription = s.profileTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = s.profileTitle,
                                    tint = palette.accentPrimary,
                                    modifier = Modifier.size(34.dp)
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
                                val stateVal = user?.state.orEmpty()
                                if (stateVal.isNotBlank()) {
                                    ClayStatusPill(
                                        text = stateVal,
                                        backgroundColor = palette.trackBg,
                                        contentColor = palette.inkSecondary
                                    )
                                }
                            }
                        }
                    }

                    val codeVal = user?.userCode.orEmpty()
                    if (codeVal.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Partner ID: $codeVal  ·  ${user?.phone.orEmpty()}",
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
                                        onToast(s.idSavedSuccess)
                                    } else {
                                        onToast(s.idSaveFailed)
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
                                        onToast(s.idSaveFailed)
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
                                    text = if (uiState.isDarkMode) s.darkMode else s.lightMode,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.inkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = s.appearanceSection,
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
                            text = s.securitySection,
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
                                        text = s.biometricUnlock,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = palette.inkPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (biometricAvailable) s.biometricSubtitle else (if (isHi) "इस डिवाइस पर सेटअप नहीं है" else "Not enrolled on this device"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.inkSecondary
                                    )
                                }
                            }
                            Switch(
                                checked = uiState.session.isBiometricEnabled,
                                onCheckedChange = { wantEnable ->
                                    if (wantEnable && !biometricAvailable) {
                                        onToast(if (isHi) "कृपया पहले फ़ोन सेटिंग्स में फ़िंगरप्रिंट या फ़ेस अनलॉक जोड़ें।" else "Enroll Fingerprint or Face in device settings first.")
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
                                        text = s.passcodePin,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = palette.inkPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = s.passcodeSubtitle,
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
                                text = s.changePin,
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
                        title = s.editProfile,
                        subtitle = s.editProfileSubtitle,
                        icon = Icons.Rounded.Edit,
                        testTag = "profile_edit_button",
                        onClick = onOpenEditProfile
                    )
                    ProfileActionRow(
                        title = s.customizeDashboard,
                        subtitle = s.customizeDashboardSubtitle,
                        icon = Icons.Rounded.DashboardCustomize,
                        testTag = "profile_customize_dashboard_button",
                        onClick = { showCustomizeDashboard = true }
                    )
                    ProfileActionRow(
                        title = s.downloadsTitle,
                        subtitle = s.downloadsSubtitle,
                        icon = Icons.Rounded.DownloadForOffline,
                        testTag = "profile_downloads_button",
                        onClick = onOpenDownloads
                    )
                    ProfileActionRow(
                        title = s.changePassword,
                        subtitle = s.changePasswordSubtitle,
                        icon = Icons.Rounded.LockReset,
                        testTag = "profile_change_password_button",
                        onClick = { showChangePassword = true }
                    )
                    ProfileActionRow(
                        title = s.broadcastAlerts,
                        subtitle = if (isHi) "${uiState.unreadBroadcastCount} अपठित सूचनाएँ" else "${uiState.unreadBroadcastCount} unread · Company announcements",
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
                        text = s.officialChannelsSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SocialChannelLogoButton(
                            label = "Instagram",
                            logo = { InstagramBrandLogo(size = 24.dp) },
                            onClick = { PlatformUtils.openUrl(context, ApiConfig.COMPANY_INSTAGRAM) },
                            modifier = Modifier.weight(1f),
                            testTag = "profile_instagram"
                        )
                        SocialChannelLogoButton(
                            label = "Facebook",
                            logo = { FacebookBrandLogo(size = 24.dp) },
                            onClick = { PlatformUtils.openUrl(context, ApiConfig.COMPANY_FACEBOOK) },
                            modifier = Modifier.weight(1f),
                            testTag = "profile_facebook"
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SocialChannelLogoButton(
                            label = "YouTube",
                            logo = { YouTubeBrandLogo(size = 24.dp) },
                            onClick = { PlatformUtils.openUrl(context, ApiConfig.COMPANY_YOUTUBE) },
                            modifier = Modifier.weight(1f),
                            testTag = "profile_youtube"
                        )
                        SocialChannelLogoButton(
                            label = s.whatsapp,
                            logo = { WhatsAppBrandLogo(size = 24.dp) },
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
                            text = s.lockAppNow,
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
        FrostedModalDialog(
            onDismissRequest = { showLogoutConfirm = false },
            maxWidth = 420.dp,
            contentPadding = PaddingValues(22.dp),
            testTag = "logout_confirm_dialog"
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
                        if (isHi) {
                            "${s.signOutConfirmBody}\n\nनोट: बिना साइन आउट किए स्क्रीन लॉक करने के लिए \"${s.lockAppNow}\" उपयोग करें।"
                        } else {
                            "${s.signOutConfirmBody}\n\nNote: To just lock the screen without signing out, use \"Lock App\". Quick unlock (Biometrics / 4-Digit Passcode) will remain saved unless your server session expires."
                        }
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
    val palette = ClayTheme.colors
    val colorScheme = MaterialTheme.colorScheme
    val accentStart = com.example.ui.theme.FieryOrange
    val accentMid = com.example.ui.theme.FieryCrimson
    val accentEnd = com.example.ui.theme.FieryDarkRed
    val accentGradient = Brush.linearGradient(
        0f to accentStart,
        0.55f to accentMid,
        1f to accentEnd
    )
    val accentStrong = if (palette.isDark) colorScheme.primary else accentMid
    val accentOnWhite = accentMid

    val partnerCode = user.userCode.ifBlank { "ML-${user.id.coerceAtLeast(1001)}" }
    val roleLabel = user.role.ifBlank { "DEALER" }.uppercase()
    val fullNameLabel = user.fullName.ifBlank { "Magic Lock Partner" }
    val bloodGroupLabel = user.safeBloodGroup.ifBlank { "—" }
    val issueYear = remember { Calendar.getInstance().get(Calendar.YEAR) }
    val issueDateLabel = remember(issueYear) { "01 JAN $issueYear" }
    val locationLabel = listOf(user.city, user.state)
        .filter { it.isNotBlank() }
        .joinToString(", ")
        .ifBlank { "India" }

    val qrBitmap by produceState<Bitmap?>(
        initialValue = QrCodeUtil.getCachedQrBitmap(QrCodeUtil.MAGIC_LOCK_WEBSITE_URL, 260)
    ) {
        if (value == null) {
            value = withContext(Dispatchers.Default) {
                QrCodeUtil.generateQrBitmap(QrCodeUtil.MAGIC_LOCK_WEBSITE_URL, 260)
            }
        }
    }

    val holderShape = RoundedCornerShape(22.dp)
    val cardShape = RoundedCornerShape(14.dp)

    ClayCard(
        shape = ClayHeroShape,
        elevation = 14.dp,
        contentPadding = PaddingValues(16.dp),
        modifier = modifier
    ) {
        // Section header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Badge,
                    contentDescription = null,
                    tint = palette.accentPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = s.digitalIdTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.inkPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            ClayStatusPill(
                text = user.role.ifBlank { "Partner" },
                backgroundColor = palette.accentSoftBg,
                contentColor = accentStrong
            )
        }

        Spacer(Modifier.height(10.dp))

        // Centered Hanging Portrait ID Badge (standard 5.4 x 8.56 cm aspect ratio)
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Woven lanyard ribbon + metallic/frosted strap clip looping down into punch-hole
                LanyardStrapAndClip(
                    accentStart = accentStart,
                    accentMid = accentMid,
                    isDark = palette.isDark,
                    modifier = Modifier
                        .zIndex(2f)
                        .offset(y = 20.dp)
                )

                // Glossy translucent plastic ID holder sleeve
                Box(
                    modifier = Modifier
                        .zIndex(1f)
                        .fillMaxWidth(0.84f)
                        .widthIn(max = 266.dp)
                        .shadow(
                            elevation = if (palette.isDark) 20.dp else 14.dp,
                            shape = holderShape,
                            ambientColor = palette.accentGlow,
                            spotColor = Color.Black.copy(alpha = if (palette.isDark) 0.85f else 0.30f)
                        )
                        .clip(holderShape)
                        .background(
                            Brush.linearGradient(
                                0f to Color(0xFFF3F4F6),
                                0.35f to Color(0xFFE5E7EB),
                                0.65f to Color(0xFFF9FAFB),
                                1f to Color(0xFFD1D5DB)
                            )
                        )
                        .border(
                            width = 1.4.dp,
                            brush = Brush.linearGradient(
                                0f to Color.White.copy(alpha = 0.95f),
                                0.5f to Color(0xFFC4C8CE),
                                1f to Color.White.copy(alpha = 0.85f)
                            ),
                            shape = holderShape
                        )
                        .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 10.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Top punch-hole slot cutout where lanyard strap clip locks in
                        Box(
                            modifier = Modifier
                                .padding(top = 2.dp, bottom = 8.dp)
                                .width(52.dp)
                                .height(13.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (palette.isDark) Color(0xFF0E0E10) else Color(0xFFD6D8DD)
                                )
                                .border(
                                    1.dp,
                                    Color.Black.copy(alpha = 0.20f),
                                    RoundedCornerShape(999.dp)
                                )
                        )

                        // Actual Portrait ID Card (exact 5.4 x 8.56 cm ratio = 0.631f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(54f / 85.6f)
                                .shadow(
                                    elevation = 4.dp,
                                    shape = cardShape,
                                    ambientColor = Color.Black.copy(alpha = 0.12f),
                                    spotColor = Color.Black.copy(alpha = 0.16f)
                                )
                                .clip(cardShape)
                                .background(
                                    Brush.verticalGradient(
                                        0f to Color(0xFFFFFFFF),
                                        0.6f to Color(0xFFFCFCFD),
                                        1f to Color(0xFFF3F4F6)
                                    )
                                )
                                .border(0.8.dp, Color(0x1F000000), cardShape)
                        ) {
                            // Diagonal slanted bottom theme accent band (matches reference badge)
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height
                                // Main slanted band rising cleanly left -> right
                                val bandPath = Path().apply {
                                    moveTo(0f, h * 0.60f)
                                    lineTo(w, h * 0.525f)
                                    lineTo(w, h)
                                    lineTo(0f, h)
                                    close()
                                }
                                drawPath(path = bandPath, brush = accentGradient)

                                // Subtle lighter geometric accent sheen slice at top-right of band
                                val accentEdgePath = Path().apply {
                                    moveTo(0f, h * 0.60f)
                                    lineTo(w, h * 0.525f)
                                    lineTo(w, h * 0.536f)
                                    lineTo(0f, h * 0.611f)
                                    close()
                                }
                                drawPath(
                                    path = accentEdgePath,
                                    color = Color.White.copy(alpha = 0.28f)
                                )

                                // Soft translucent diagonal polygon depth facet inside bottom band
                                val facetPath = Path().apply {
                                    moveTo(w * 0.42f, h)
                                    lineTo(w, h * 0.64f)
                                    lineTo(w, h)
                                    close()
                                }
                                drawPath(
                                    path = facetPath,
                                    color = Color.Black.copy(alpha = 0.14f)
                                )

                                // Twin up-chevron graphic motif in top-right (matching Image 2)
                                val chX = w - 24.dp.toPx()
                                val chBaseY = 26.dp.toPx()
                                val chW = 7.dp.toPx()
                                val chH = 4.8.dp.toPx()
                                listOf(0f, 8.dp.toPx()).forEach { dy ->
                                    val tri = Path().apply {
                                        moveTo(chX, chBaseY + dy - chH)
                                        lineTo(chX + chW, chBaseY + dy)
                                        lineTo(chX - chW, chBaseY + dy)
                                        close()
                                    }
                                    drawPath(path = tri, color = accentOnWhite)
                                }

                                // Twin down-chevron graphic motif mid-left beside photo (matching Image 2)
                                val lcX = 24.dp.toPx()
                                val lcBaseY = h * 0.40f
                                val lcW = 6.2.dp.toPx()
                                val lcH = 4.4.dp.toPx()
                                listOf(0f, 7.5.dp.toPx()).forEach { dy ->
                                    val tri = Path().apply {
                                        moveTo(lcX - lcW, lcBaseY + dy)
                                        lineTo(lcX + lcW, lcBaseY + dy)
                                        lineTo(lcX, lcBaseY + dy + lcH)
                                        close()
                                    }
                                    drawPath(path = tri, color = accentOnWhite)
                                }
                            }

                            // Card Foreground Content
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // 1. TOP SECTION: Magic Lock logo + Brand + AUTHORIZED PARTNER ID
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(end = 22.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.White)
                                            .border(1.dp, accentOnWhite.copy(alpha = 0.28f), RoundedCornerShape(8.dp))
                                            .padding(2.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_magic_lock_logo),
                                            contentDescription = "Magic Lock logo",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "MAGIC LOCK",
                                            fontSize = 13.sp,
                                            letterSpacing = 1.2.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF111111),
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "AUTHORIZED PARTNER ID",
                                            fontSize = 7.2.sp,
                                            letterSpacing = 0.7.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = accentOnWhite,
                                            maxLines = 1
                                        )
                                    }
                                }

                                Spacer(Modifier.height(10.dp))

                                // 2. CENTER PROFILE AREA: Photo + corner accent triangle + Name + Role
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier.size(96.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        // Corner accent triangle peeking behind top-right of photo (Image 2 signature)
                                        Canvas(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .align(Alignment.TopEnd)
                                                .offset(x = 6.dp, y = (-6).dp)
                                        ) {
                                            val tri = Path().apply {
                                                moveTo(0f, 0f)
                                                lineTo(size.width, 0f)
                                                lineTo(size.width, size.height)
                                                close()
                                            }
                                            drawPath(path = tri, color = accentOnWhite)
                                        }

                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .shadow(4.dp, RoundedCornerShape(8.dp))
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color.White)
                                                .border(1.5.dp, accentOnWhite.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                                .padding(2.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(Color(0xFFF1F5F9)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (avatarModel != null) {
                                                    AsyncImage(
                                                        model = avatarModel,
                                                        contentDescription = "Partner profile photo",
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                } else {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Person,
                                                        contentDescription = "Partner placeholder",
                                                        tint = accentOnWhite,
                                                        modifier = Modifier.size(48.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(8.dp))

                                    Text(
                                        text = fullNameLabel,
                                        fontSize = 15.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF111111),
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )

                                    Spacer(Modifier.height(3.dp))

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(accentOnWhite.copy(alpha = 0.12f))
                                            .border(0.8.dp, accentOnWhite.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
                                            .padding(horizontal = 10.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = roleLabel,
                                            fontSize = 8.5.sp,
                                            letterSpacing = 1.0.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = accentOnWhite,
                                            maxLines = 1
                                        )
                                    }
                                }

                                // Push partner details cleanly onto the slanted bottom theme band
                                Spacer(Modifier.weight(1f))

                                // 3. SLANTED BOTTOM BAND CONTENT (Bold high-contrast text + Blood Group + QR Code ONLY — NO Valid Upto)
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${s.idPartnerIdLabel}: $partnerCode",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.2.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.4.sp,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    if (user.email.isNotBlank()) {
                                        Text(
                                            text = user.email,
                                            fontSize = 9.2.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Bottom
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(end = 8.dp),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            if (user.phone.isNotBlank()) {
                                                Text(
                                                    text = "${s.idPhoneLabel}: ${user.phone}",
                                                    fontFamily = FontFamily.Monospace,
                                                    fontSize = 8.8.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(
                                                text = "${s.idBloodGroupLabel}: $bloodGroupLabel",
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = locationLabel,
                                                fontSize = 9.2.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "ISSUED: $issueDateLabel",
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 7.6.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White.copy(alpha = 0.92f),
                                                maxLines = 1
                                            )
                                        }

                                        // QR Code ONLY (no barcode, no signature, no hologram)
                                        val resolvedQr = qrBitmap
                                        if (resolvedQr != null) {
                                            val qrImage = remember(resolvedQr) { resolvedQr.asImageBitmap() }
                                            Box(
                                                modifier = Modifier
                                                    .size(54.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color.White)
                                                    .padding(3.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Image(
                                                    bitmap = qrImage,
                                                    contentDescription = s.idScanToVerify,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Subtle glossy diagonal plastic sleeve highlight sheen
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val sheen = Path().apply {
                                    moveTo(0f, 0f)
                                    lineTo(size.width * 0.42f, 0f)
                                    lineTo(0f, size.height * 0.56f)
                                    close()
                                }
                                drawPath(
                                    path = sheen,
                                    brush = Brush.linearGradient(
                                        0f to Color.White.copy(alpha = 0.22f),
                                        1f to Color.Transparent
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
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

/**
 * Woven lanyard ribbon + frosted metallic clip extending smoothly down into the
 * top center punch-hole slot of the vertical portrait ID badge holder.
 */
@Composable
private fun LanyardStrapAndClip(
    accentStart: Color,
    accentMid: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        // Woven lanyard ribbon with subtle theme trim edges
        Box(
            modifier = Modifier
                .width(30.dp)
                .height(34.dp)
                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                .background(
                    Brush.horizontalGradient(
                        0f to Color(0xFF27272A),
                        0.5f to Color(0xFF52525B),
                        1f to Color(0xFF27272A)
                    )
                )
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Fine woven fabric crosshatch texture
                var y = 3.dp.toPx()
                while (y < size.height) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.08f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                    y += 3.5.dp.toPx()
                }
                // Thin global theme accent edge stitch lines
                drawLine(
                    color = accentStart.copy(alpha = 0.85f),
                    start = Offset(2.5.dp.toPx(), 0f),
                    end = Offset(2.5.dp.toPx(), size.height),
                    strokeWidth = 1.4.dp.toPx()
                )
                drawLine(
                    color = accentMid.copy(alpha = 0.85f),
                    start = Offset(size.width - 2.5.dp.toPx(), 0f),
                    end = Offset(size.width - 2.5.dp.toPx(), size.height),
                    strokeWidth = 1.4.dp.toPx()
                )
            }
        }

        // Frosted silver metallic strap buckle clamp
        Box(
            modifier = Modifier
                .width(38.dp)
                .height(17.dp)
                .shadow(4.dp, RoundedCornerShape(4.dp))
                .clip(RoundedCornerShape(4.dp))
                .background(
                    Brush.linearGradient(
                        0f to Color(0xFFFFFFFF),
                        0.5f to Color(0xFFD4D4D8),
                        1f to Color(0xFFA1A1AA)
                    )
                )
                .border(
                    0.8.dp,
                    if (isDark) Color.White.copy(alpha = 0.55f) else Color(0xFF9CA3AF),
                    RoundedCornerShape(4.dp)
                )
        )

        // Snap-loop strap tongue dipping cleanly down into the holder punch-hole slot
        Box(
            modifier = Modifier
                .offset(y = (-2).dp)
                .width(15.dp)
                .height(22.dp)
                .shadow(3.dp, RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp))
                .clip(RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp))
                .background(
                    Brush.horizontalGradient(
                        0f to Color(0xFFE4E4E7),
                        0.5f to Color(0xFFFFFFFF),
                        1f to Color(0xFFD4D4D8)
                    )
                )
                .border(
                    0.7.dp,
                    Color(0xFF9CA3AF),
                    RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp)
                )
        )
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
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    val mismatch = confirmPin.length == 4 && pin != confirmPin
    val valid = pin.length == 4 && confirmPin.length == 4 && pin == confirmPin

    FrostedModalDialog(
        onDismissRequest = onDismiss,
        maxWidth = 420.dp,
        contentPadding = PaddingValues(22.dp),
        testTag = "setup_pin_dialog"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = s.setupPinTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = palette.inkPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = s.setupPinSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary
            )
            ClayTextField(
                value = pin,
                onValueChange = { pin = it.filter { c -> c.isDigit() }.take(4) },
                label = if (isHi) "नया 4-अंकों का PIN *" else "New 4-Digit PIN *",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                visualTransformation = PasswordVisualTransformation(),
                testTag = "setup_pin_input"
            )
            ClayTextField(
                value = confirmPin,
                onValueChange = { confirmPin = it.filter { c -> c.isDigit() }.take(4) },
                label = if (isHi) "4-अंकों के PIN की पुष्टि करें *" else "Confirm 4-Digit PIN *",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                visualTransformation = PasswordVisualTransformation(),
                isError = mismatch,
                supportingText = if (mismatch) {
                    if (isHi) "PIN मेल नहीं खाते" else "PINs do not match"
                } else {
                    if (isHi) "${confirmPin.length}/4 अंक" else "${confirmPin.length}/4 digits"
                },
                testTag = "setup_pin_confirm_input"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ClaySecondaryButton(
                    text = s.cancel,
                    onClick = onDismiss,
                    modifier = Modifier.weight(0.48f)
                )
                ClayPrimaryButton(
                    text = s.save,
                    enabled = valid,
                    onClick = { onConfirmPin(pin) },
                    modifier = Modifier.weight(1f),
                    testTag = "setup_pin_save_button"
                )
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
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var picked by remember(selectedIds) { mutableStateOf(selectedIds) }

    val options = if (isTelecaller) {
        listOf(
            DashboardWidgetIds.TOTAL_LEADS to (s.totalLeadsKpi to (if (isHi) "सभी सिंक की गई लीड्स" else "All synced Meta Ads leads")),
            DashboardWidgetIds.UNATTENDED_LEADS to (s.unattendedKpi to (if (isHi) "नई अनछुई पूछताछ" else "New untouched enquiries")),
            DashboardWidgetIds.FOLLOWUP_DUE to (s.navFollowUps to (if (isHi) "निर्धारित कॉल बैक" else "Scheduled callbacks pending")),
            DashboardWidgetIds.CLOSED_LEADS to (s.convertedKpi to (if (isHi) "सफलतापूर्वक कन्वर्ट लीड्स" else "Successfully converted leads")),
            DashboardWidgetIds.CALLS_LOGGED to ((if (isHi) "लॉग की गई कॉल्स" else "Calls Logged") to (if (isHi) "कुल आउटबाउंड कॉल्स" else "Total outbound calls attempted")),
            DashboardWidgetIds.CONVERSION_RATE to ((if (isHi) "कन्वर्ज़न दर" else "Conversion Rate") to (if (isHi) "कुल लीड्स का सफल प्रतिशत" else "Closed percentage of total leads"))
        )
    } else {
        listOf(
            DashboardWidgetIds.TOTAL_SALES to (s.kpiTotalSales to (if (isHi) "ऑर्डर से कुल लाइव बिक्री" else "Live revenue across orders")),
            DashboardWidgetIds.TOTAL_ORDERS to (s.kpiTotalOrders to (if (isHi) "पंच किए गए ऑर्डर की संख्या" else "Count of punched orders")),
            DashboardWidgetIds.TOP_PRODUCT to (s.kpiTopProduct to (if (isHi) "सबसे अधिक बिकने वाला उत्पाद" else "Most-ordered Magic Lock SKU")),
            DashboardWidgetIds.PENDING_PAYMENTS to (s.kpiPendingPayments to (if (isHi) "बकाया भुगतान राशि" else "Unpaid balance due")),
            DashboardWidgetIds.INSURANCE_RENEWED to (s.kpiInsuranceRenewed to (if (isHi) "नवीनीकृत न्यू इंडिया पॉलिसी" else "Renewed New India policies")),
            DashboardWidgetIds.MONTHLY_TARGET to (s.kpiMonthlyTarget to (if (isHi) "मासिक लक्ष्य की प्रगति" else "Progress against monthly quota"))
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = FrostedModalDefaults.SheetShape,
        containerColor = FrostedModalDefaults.surfaceColor(palette.isDark),
        contentColor = palette.inkPrimary,
        scrimColor = FrostedModalDefaults.ScrimColor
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
                text = s.customizeDashboard,
                style = MaterialTheme.typography.headlineMedium,
                color = palette.inkPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (isHi) "डैशबोर्ड पर दिखाने के लिए 4 से 6 विजेट चुनें (${picked.size}/6 चुने गए)।" else "Select between 4 and 6 KPI widgets to display on your dashboard (${picked.size}/6 selected).",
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
                                    contentDescription = s.apply,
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
                text = "${s.save} (${picked.size})",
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
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var current by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }

    val mismatch = confirm.isNotEmpty() && newPass != confirm
    val valid = current.isNotBlank() && newPass.length >= 6 && newPass == confirm

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = FrostedModalDefaults.SheetShape,
        containerColor = FrostedModalDefaults.surfaceColor(palette.isDark),
        contentColor = palette.inkPrimary,
        scrimColor = FrostedModalDefaults.ScrimColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(s.changePassword, style = MaterialTheme.typography.headlineMedium, color = palette.inkPrimary, fontWeight = FontWeight.Bold)
            ClayTextField(
                value = current,
                onValueChange = { current = it },
                label = "${s.currentPasswordLabel} *",
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )
            ClayTextField(
                value = newPass,
                onValueChange = { newPass = it },
                label = "${s.newPasswordLabel} *",
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )
            ClayTextField(
                value = confirm,
                onValueChange = { confirm = it },
                label = "${s.confirmPasswordLabel} *",
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                isError = mismatch,
                supportingText = if (mismatch) (if (isHi) "पासवर्ड मेल नहीं खाते" else "Passwords do not match") else null
            )
            ClayPrimaryButton(
                text = s.updatePasswordButton,
                isLoading = isLoading,
                enabled = !isLoading && valid,
                onClick = { onSubmit(current, newPass, confirm) },
                modifier = Modifier.fillMaxWidth(),
                testTag = "submit_change_password_button"
            )
        }
    }
}
