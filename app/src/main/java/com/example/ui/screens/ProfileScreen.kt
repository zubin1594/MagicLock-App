package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.api.ApiConfig
import com.example.data.api.UserProfile
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayFilterChip
import com.example.ui.components.ClayHeroShape
import com.example.ui.components.ClayIconBadge
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.ClaySecondaryButton
import com.example.ui.components.ClayStatusPill
import com.example.ui.components.ClayTextField
import com.example.ui.components.ClayTopHeader
import com.example.ui.components.IndianStateDropdown
import com.example.ui.state.MainUiState
import com.example.ui.theme.ClayCanvas
import com.example.ui.theme.ClayInputSurface
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.FacebookBlue
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InstagramRose
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SoftBlueTint
import com.example.ui.theme.WarmBrassDark
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.YouTubeRed
import com.example.util.BLOOD_GROUPS
import com.example.util.INDIAN_STATES_AND_UTS
import com.example.util.PlatformUtils

/**
 * Profile Screen (Stitch Tactile Clay):
 * - Edit Profile (Photo via Android Photo Picker, Name, Email, Phone, DOB, Blood Group, Address, State)
 * - Change Password (/auth.php?action=change_password)
 * - Company Contact (Instagram, Facebook, YouTube, WhatsApp +91 9167320962)
 * - Broadcast Alerts (/broadcasts.php)
 * - Logout
 * Strictly NO "App Preferences" and NO manual "Sync GPS" button.
 */
@Composable
fun ProfileScreen(
    uiState: MainUiState,
    onOpenAlerts: () -> Unit,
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
    onChangePassword: (current: String, newPass: String, confirm: String, onDone: () -> Unit) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val user = uiState.user
    var showEditProfile by remember { mutableStateOf(false) }
    var showChangePassword by remember { mutableStateOf(false) }

    // Zero-permission Android Photo Picker (Google Play compliant)
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAvatarPicked(uri.toString())
        }
    }

    val avatarModel: Any? = uiState.session.avatarUri ?: user?.avatarUrl

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(bottom = 112.dp),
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

            // Profile Identity Card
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
                                .background(SoftBlueTint)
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
                                    tint = RoyalNavy,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(RoyalNavy),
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
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = user?.email.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ClayStatusPill(
                                    text = user?.role ?: "Partner",
                                    backgroundColor = SoftBlueTint,
                                    contentColor = RoyalNavy
                                )
                                if (!user?.state.isNullOrBlank()) {
                                    ClayStatusPill(
                                        text = user!!.state,
                                        backgroundColor = ClayInputSurface,
                                        contentColor = InkSecondary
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
                            color = InkSecondary
                        )
                    }
                }
            }

            // Account Actions: Edit Profile, Change Password, Broadcast Alerts
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProfileActionRow(
                        title = "Edit Profile",
                        subtitle = "Photo, Name, Email, Phone, DOB, Blood Group, Address, State",
                        icon = Icons.Rounded.Edit,
                        badgeColor = RoyalNavy,
                        testTag = "profile_edit_button",
                        onClick = { showEditProfile = true }
                    )
                    ProfileActionRow(
                        title = "Change Password",
                        subtitle = "Update your Magic Lock account password",
                        icon = Icons.Rounded.LockReset,
                        badgeColor = DeepTeal,
                        testTag = "profile_change_password_button",
                        onClick = { showChangePassword = true }
                    )
                    ProfileActionRow(
                        title = "Broadcast Alerts",
                        subtitle = "${uiState.unreadBroadcastCount} unread · Company announcements",
                        icon = Icons.Rounded.Campaign,
                        badgeColor = WarmBrassDark,
                        testTag = "profile_broadcasts_button",
                        onClick = onOpenAlerts
                    )
                }
            }

            // Company Contact (IG / FB / YT / WhatsApp +91 9167320962)
            item {
                ClayCard(
                    elevation = 10.dp,
                    contentPadding = PaddingValues(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Text(
                        text = "Company Contact & Social",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Official Magic Lock support (${ApiConfig.COMPANY_WHATSAPP_DISPLAY})",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                    Spacer(Modifier.height(14.dp))

                    ClayPrimaryButton(
                        text = "WhatsApp Support (${ApiConfig.COMPANY_WHATSAPP_DISPLAY})",
                        icon = Icons.Rounded.Chat,
                        containerTop = WhatsAppGreen,
                        containerBottom = WhatsAppGreen,
                        onClick = {
                            PlatformUtils.openWhatsApp(
                                context,
                                ApiConfig.COMPANY_WHATSAPP,
                                "Hello Magic Lock Support, I need assistance."
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "profile_whatsapp_support"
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
                    ClaySecondaryButton(
                        text = "YouTube Channel (@magiclockdc)",
                        icon = Icons.Rounded.PlayCircle,
                        contentColor = YouTubeRed,
                        onClick = { PlatformUtils.openUrl(context, ApiConfig.COMPANY_YOUTUBE) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "profile_youtube"
                    )
                }
            }

            // Logout
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    ClaySecondaryButton(
                        text = "Sign Out",
                        icon = Icons.AutoMirrored.Rounded.Logout,
                        contentColor = ErrorCrimson,
                        onClick = onLogout,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "profile_logout_button"
                    )
                }
            }
        }
    }

    if (showEditProfile && user != null) {
        EditProfileSheet(
            user = user,
            currentAvatarUri = uiState.session.avatarUri,
            isLoading = uiState.isLoading,
            onDismiss = { showEditProfile = false },
            onSave = { n, e, p, dob, bg, addr, st, uri ->
                onUpdateProfileFull(n, e, p, dob, bg, addr, st, uri) {
                    showEditProfile = false
                }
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
}

@Composable
private fun ProfileActionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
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
                ClayIconBadge(icon = icon, backgroundColor = badgeColor, size = 42.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = InkPrimary, fontWeight = FontWeight.Bold)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = InkMuted
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditProfileSheet(
    user: UserProfile,
    currentAvatarUri: String?,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, String, String?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(user.fullName) }
    var email by remember { mutableStateOf(user.email) }
    var phone by remember { mutableStateOf(user.phone) }
    var dob by remember { mutableStateOf(user.dob) }
    var bloodGroup by remember { mutableStateOf(user.bloodGroup) }
    var address by remember { mutableStateOf(user.address) }
    var state by remember { mutableStateOf(user.state.takeIf { it in INDIAN_STATES_AND_UTS } ?: "Maharashtra") }
    var pickedPhotoUri by remember { mutableStateOf(currentAvatarUri) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pickedPhotoUri = uri.toString()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ClayCanvas
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Edit Profile", style = MaterialTheme.typography.headlineMedium, color = InkPrimary, fontWeight = FontWeight.Bold)

            ClaySecondaryButton(
                text = if (pickedPhotoUri != null) "Change Profile Photo" else "Pick Profile Photo",
                icon = Icons.Rounded.CameraAlt,
                onClick = {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier.fillMaxWidth()
            )

            ClayTextField(value = name, onValueChange = { name = it }, label = "Full Name *")
            ClayTextField(
                value = email,
                onValueChange = { email = it },
                label = "Email *",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )
            ClayTextField(
                value = phone,
                onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                label = "Phone (10 digits) *",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            ClayTextField(
                value = dob,
                onValueChange = { dob = it },
                label = "Date of Birth (YYYY-MM-DD)",
                placeholder = "1992-05-14"
            )

            Text("Blood Group", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BLOOD_GROUPS.take(4).forEach { bg ->
                    ClayFilterChip(
                        label = bg,
                        selected = bloodGroup == bg,
                        onClick = { bloodGroup = bg },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BLOOD_GROUPS.drop(4).forEach { bg ->
                    ClayFilterChip(
                        label = bg,
                        selected = bloodGroup == bg,
                        onClick = { bloodGroup = bg },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            ClayTextField(value = address, onValueChange = { address = it }, label = "Address", singleLine = false, maxLines = 2)
            IndianStateDropdown(
                label = "State / Union Territory",
                selectedState = state,
                options = INDIAN_STATES_AND_UTS,
                onSelect = { state = it }
            )

            ClayPrimaryButton(
                text = "Save Profile",
                isLoading = isLoading,
                enabled = !isLoading && name.trim().length >= 2 && email.contains("@"),
                onClick = { onSave(name, email, phone, dob, bloodGroup, address, state, pickedPhotoUri) },
                modifier = Modifier.fillMaxWidth(),
                testTag = "save_profile_button"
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
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var current by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }

    val mismatch = confirm.isNotEmpty() && newPass != confirm
    val valid = current.isNotBlank() && newPass.length >= 6 && newPass == confirm

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ClayCanvas
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Change Password", style = MaterialTheme.typography.headlineMedium, color = InkPrimary, fontWeight = FontWeight.Bold)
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
