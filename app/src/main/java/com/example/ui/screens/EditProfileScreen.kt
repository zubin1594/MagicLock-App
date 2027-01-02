package com.example.ui.screens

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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.example.data.api.UserProfile
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayCircleIconButton
import com.example.ui.components.ClayFilterChip
import com.example.ui.components.ClayHeroShape
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.ClaySecondaryButton
import com.example.ui.components.ClayTextField
import com.example.ui.components.PhotoCropRotateDialog
import com.example.ui.components.PickedProfilePhoto
import com.example.ui.components.copyAndDecodePickedPhoto
import com.example.ui.i18n.AppLocale
import com.example.ui.theme.BrandBrightTeal
import com.example.ui.theme.BrandDeepTeal
import com.example.ui.theme.BrandMutedTeal
import com.example.ui.theme.ClayTheme
import com.example.util.BLOOD_GROUPS
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Dedicated standalone Full-Screen Edit Profile Page (NO ModalBottomSheet).
 * Includes BackHandler and header back button.
 */
@Composable
fun EditProfileScreen(
    user: UserProfile,
    currentAvatarUri: String?,
    isLoading: Boolean,
    onBack: () -> Unit,
    onSave: (
        fullName: String,
        email: String,
        phone: String,
        dob: String,
        bloodGroup: String,
        address: String,
        state: String,
        newPhotoUri: String?
    ) -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val navPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var name by remember(user.id) { mutableStateOf(user.fullName) }
    var phone by remember(user.id) { mutableStateOf(user.phone) }
    var dob by remember(user.id) { mutableStateOf(user.safeDob) }
    var bloodGroup by remember(user.id) { mutableStateOf(user.safeBloodGroup) }
    var address by remember(user.id) { mutableStateOf(user.address) }
    var pickedPhotoUri by remember(user.id, currentAvatarUri) { mutableStateOf(currentAvatarUri) }
    var pendingCropPhoto by remember { mutableStateOf<PickedProfilePhoto?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val decodedResult = withContext(Dispatchers.IO) {
                    copyAndDecodePickedPhoto(context, uri, maxDim = 1080)
                }
                decodedResult.onSuccess { pickedPhoto ->
                    pendingCropPhoto = pickedPhoto
                }.onFailure { err ->
                    Log.e("ProfilePhoto", "Failed to load", err)
                    val detail = err.localizedMessage?.takeIf { it.isNotBlank() }
                        ?: err.message?.takeIf { it.isNotBlank() }
                        ?: err::class.java.simpleName
                    Toast.makeText(context, "Photo error: $detail", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val isHi = s.langCode == "hi"
    val avatarModel: Any? = pickedPhotoUri
        ?: com.example.data.api.ApiConfig.resolveMediaUrl(user.effectivePhotoUrl)
    val isNameValid = name.trim().length >= 2
    val phoneDigits = phone.filter { it.isDigit() }
    val isPhoneValid = phoneDigits.length == 10

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .imePadding()
        ) {
            // Standalone Full-Page Header with Back Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ClayCircleIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to profile",
                    onClick = onBack,
                    testTag = "edit_profile_back_button"
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.editProfile,
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = s.editProfileSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .padding(bottom = navPad + 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Avatar Picker Card
                ClayCard(
                    shape = ClayHeroShape,
                    contentPadding = PaddingValues(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(palette.accentSoftBg)
                                .border(1.5.dp, palette.accentRing, CircleShape)
                                .clickable {
                                    picker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (avatarModel != null) {
                                AsyncImage(
                                    model = avatarModel,
                                    contentDescription = "Profile photo preview",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = "Pick profile photo",
                                    tint = palette.accentPrimary,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(BrandDeepTeal, BrandMutedTeal, BrandBrightTeal))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CameraAlt,
                                    contentDescription = "Change photo",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = s.changeProfilePhoto,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.inkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            ClaySecondaryButton(
                                text = s.changeProfilePhoto,
                                icon = Icons.Rounded.CameraAlt,
                                onClick = {
                                    picker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "edit_profile_photo_button"
                            )
                        }
                    }
                }

                // Editable Fields Card
                ClayCard(
                    contentPadding = PaddingValues(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ClayTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = s.fullNameLabel,
                            isError = name.isNotEmpty() && !isNameValid,
                            supportingText = if (name.isNotEmpty() && !isNameValid) {
                                if (isHi) "कम से कम 2 अक्षर दर्ज करें" else "Enter at least 2 characters"
                            } else null,
                            testTag = "edit_profile_name_input"
                        )
                        ClayTextField(
                            value = user.email,
                            onValueChange = {},
                            label = s.emailLabel,
                            enabled = false,
                            readOnly = true,
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = s.readOnlyAdminNote,
                                    tint = palette.inkMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            supportingText = s.readOnlyAdminNote,
                            testTag = "edit_profile_email_readonly"
                        )
                        ClayTextField(
                            value = phone,
                            onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                            label = s.phone10Label,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = phone.isNotEmpty() && !isPhoneValid,
                            supportingText = if (isHi) "${phoneDigits.length}/10 अंक आवश्यक" else "${phoneDigits.length}/10 digits required",
                            testTag = "edit_profile_phone_input"
                        )
                        ClayTextField(
                            value = dob,
                            onValueChange = { dob = it },
                            label = "${s.dobLabel} (YYYY-MM-DD)",
                            placeholder = "1992-05-14",
                            testTag = "edit_profile_dob_input"
                        )

                        Text(
                            text = s.bloodGroupLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.inkSecondary,
                            modifier = Modifier.padding(start = 4.dp)
                        )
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

                        ClayTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = s.addressLabel,
                            singleLine = false,
                            maxLines = 3,
                            testTag = "edit_profile_address_input"
                        )
                        ClayTextField(
                            value = user.state.ifBlank { "—" },
                            onValueChange = {},
                            label = s.stateLockedLabel,
                            enabled = false,
                            readOnly = true,
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = s.readOnlyAdminNote,
                                    tint = palette.inkMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            supportingText = s.readOnlyAdminNote,
                            testTag = "edit_profile_state_readonly"
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))
                ClayPrimaryButton(
                    text = s.saveProfile,
                    icon = Icons.Rounded.Save,
                    isLoading = isLoading,
                    enabled = !isLoading && isNameValid && isPhoneValid,
                    onClick = {
                        onSave(
                            name.trim(),
                            user.email,
                            phoneDigits,
                            dob.trim(),
                            bloodGroup.trim(),
                            address.trim(),
                            user.state,
                            pickedPhotoUri
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "save_profile_button"
                )
            }
        }
    }

    val cropPhoto = pendingCropPhoto
    if (cropPhoto != null) {
        PhotoCropRotateDialog(
            initialBitmap = cropPhoto.bitmap,
            cacheFilePath = cropPhoto.cacheFilePath,
            onCancel = { pendingCropPhoto = null },
            onCropped = { croppedUri ->
                pickedPhotoUri = croppedUri.toString()
                pendingCropPhoto = null
            }
        )
    }
}
