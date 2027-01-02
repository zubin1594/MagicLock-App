package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.api.CreateDealerResponse
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayCircleIconButton
import com.example.ui.components.ClayHeroShape
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.ClaySecondaryButton
import com.example.ui.components.ClayTextField
import com.example.ui.i18n.AppLocale
import com.example.ui.theme.ClayTheme
import com.example.util.PlatformUtils

/**
 * Dedicated standalone Full-Screen Add New Dealer form (replaces BottomSheet to prevent scroll/IME crashes).
 * Includes mandatory Password field with visibility toggle, inline validation & API error feedback,
 * double-tap protection, and smooth LazyColumn + imePadding() scrolling.
 */
@Composable
fun AddDealerScreen(
    distributorState: String,
    isLoading: Boolean,
    onBack: () -> Unit,
    onCreateDealer: (
        fullName: String,
        aadhaar: String,
        email: String,
        phone: String,
        password: String,
        pincode: String,
        district: String,
        state: String,
        onSuccess: (CreateDealerResponse) -> Unit,
        onError: (String) -> Unit
    ) -> Unit
) {
    val context = LocalContext.current
    val palette = ClayTheme.colors
    val colorScheme = MaterialTheme.colorScheme
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"
    val navPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val lockedState = distributorState.trim().ifBlank { "Maharashtra" }
    var fullName by remember { mutableStateOf("") }
    var aadhaar by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var pincode by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var submitError by remember { mutableStateOf<String?>(null) }
    var attemptedSubmit by remember { mutableStateOf(false) }

    val busy = isSubmitting || isLoading
    BackHandler(enabled = !busy, onBack = onBack)

    val cleanName = fullName.trim()
    val cleanEmail = email.trim()
    val cleanDistrict = district.trim()

    val isNameValid = cleanName.length >= 2
    val isAadhaarValid = aadhaar.length == 12 && aadhaar.all { it.isDigit() }
    val isEmailValid = PlatformUtils.isValidEmail(cleanEmail)
    val isPhoneValid = phone.length == 10 && phone.all { it.isDigit() }
    val isPasswordValid = password.length >= 6
    val isPinValid = pincode.length == 6 && pincode.all { it.isDigit() }
    val isDistrictValid = cleanDistrict.length >= 2

    fun firstValidationError(): String? = when {
        !isNameValid -> if (isHi) "कृपया डीलर का पूरा नाम (कम से कम 2 अक्षर) दर्ज करें।" else "Please enter the dealer's full name (at least 2 characters)."
        !isAadhaarValid -> if (isHi) "कृपया मान्य 12-अंकीय आधार नंबर दर्ज करें।" else "Please enter a valid 12-digit Aadhaar number."
        !isEmailValid -> if (isHi) "कृपया मान्य ईमेल पता दर्ज करें।" else "Please enter a valid email address."
        !isPhoneValid -> if (isHi) "कृपया मान्य 10-अंकीय मोबाइल नंबर दर्ज करें।" else "Please enter a valid 10-digit phone number."
        !isPasswordValid -> if (isHi) "कृपया कम से कम 6 अक्षरों का पासवर्ड दर्ज करें।" else "Please enter a password with at least 6 characters."
        !isPinValid -> if (isHi) "कृपया मान्य 6-अंकीय पिनकोड दर्ज करें।" else "Please enter a valid 6-digit pincode."
        !isDistrictValid -> if (isHi) "कृपया जिला / शहर दर्ज करें।" else "Please enter the dealer's district or city."
        else -> null
    }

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
            // Standalone Full-Page Header with Back Arrow
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ClayCircleIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = if (isHi) "वापस जाएं" else "Back",
                    onClick = { if (!busy) onBack() },
                    testTag = "add_dealer_back_button"
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.addDealerSheetTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = s.addDealerSheetSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 8.dp,
                    bottom = navPad + 36.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Inline Error Banner (never fail silently)
                if (!submitError.isNullOrBlank()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(colorScheme.errorContainer)
                                .border(1.dp, colorScheme.error.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                .padding(14.dp)
                                .testTag("add_dealer_error_banner"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = if (isHi) "त्रुटि" else "Error",
                                tint = colorScheme.onErrorContainer,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = submitError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onErrorContainer,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Dealer Identity & Login Credentials Card
                item {
                    ClayCard(
                        shape = ClayHeroShape,
                        elevation = 10.dp,
                        contentPadding = PaddingValues(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = if (isHi) "डीलर विवरण एवं लॉगिन" else "Dealer Details & Login Credentials",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.inkPrimary,
                                fontWeight = FontWeight.Bold
                            )

                            ClayTextField(
                                value = fullName,
                                onValueChange = {
                                    fullName = it
                                    if (submitError != null) submitError = null
                                },
                                label = s.fullNameLabel,
                                placeholder = "e.g. Rajesh Kumar",
                                isError = (attemptedSubmit || fullName.isNotEmpty()) && !isNameValid,
                                supportingText = if ((attemptedSubmit || fullName.isNotEmpty()) && !isNameValid) {
                                    if (isHi) "कम से कम 2 अक्षर दर्ज करें" else "Enter at least 2 characters"
                                } else null,
                                testTag = "add_dealer_name_input"
                            )

                            ClayTextField(
                                value = aadhaar,
                                onValueChange = { raw ->
                                    aadhaar = raw.filter(Char::isDigit).take(12)
                                    if (submitError != null) submitError = null
                                },
                                label = s.aadhaarLabel,
                                placeholder = s.aadhaarHint,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                isError = (attemptedSubmit || aadhaar.isNotEmpty()) && !isAadhaarValid,
                                supportingText = if ((attemptedSubmit || aadhaar.isNotEmpty()) && !isAadhaarValid) {
                                    if (isHi) "12 अंक आवश्यक (${aadhaar.length}/12)" else "12 digits required (${aadhaar.length}/12)"
                                } else {
                                    "${aadhaar.length}/12"
                                },
                                testTag = "add_dealer_aadhaar_input"
                            )

                            ClayTextField(
                                value = email,
                                onValueChange = {
                                    email = it
                                    if (submitError != null) submitError = null
                                },
                                label = "${s.emailLabel} *",
                                placeholder = "dealer@example.com",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                isError = (attemptedSubmit || email.isNotEmpty()) && !isEmailValid,
                                supportingText = if ((attemptedSubmit || email.isNotEmpty()) && !isEmailValid) {
                                    s.validEmailError
                                } else {
                                    if (isHi) "डीलर लॉगिन आईडी और वेलकम ईमेल के लिए उपयोग होगा" else "Used as Dealer Login ID & receives welcome email"
                                },
                                testTag = "add_dealer_email_input"
                            )

                            ClayTextField(
                                value = phone,
                                onValueChange = { raw ->
                                    phone = raw.filter(Char::isDigit).take(10)
                                    if (submitError != null) submitError = null
                                },
                                label = s.phone10Label,
                                placeholder = "9876543210",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                isError = (attemptedSubmit || phone.isNotEmpty()) && !isPhoneValid,
                                supportingText = if ((attemptedSubmit || phone.isNotEmpty()) && !isPhoneValid) {
                                    if (isHi) "10 अंक आवश्यक (${phone.length}/10)" else "10 digits required (${phone.length}/10)"
                                } else {
                                    "${phone.length}/10"
                                },
                                testTag = "add_dealer_phone_input"
                            )

                            // Mandatory Password Field with Show/Hide Eye Toggle (48.dp touch target)
                            ClayTextField(
                                value = password,
                                onValueChange = {
                                    password = it
                                    if (submitError != null) submitError = null
                                },
                                label = if (isHi) "पासवर्ड *" else "Password *",
                                placeholder = if (isHi) "कम से कम 6 अक्षर" else "Min. 6 characters",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = if (isHi) "पासवर्ड" else "Password",
                                        tint = palette.accentPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                trailingIcon = {
                                    IconButton(
                                        onClick = { passwordVisible = !passwordVisible },
                                        modifier = Modifier.testTag("add_dealer_password_toggle")
                                    ) {
                                        Icon(
                                            imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = if (passwordVisible) {
                                                if (isHi) "पासवर्ड छिपाएं" else "Hide password"
                                            } else {
                                                if (isHi) "पासवर्ड दिखाएं" else "Show password"
                                            },
                                            tint = palette.accentPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                },
                                isError = (attemptedSubmit || password.isNotEmpty()) && !isPasswordValid,
                                supportingText = if ((attemptedSubmit || password.isNotEmpty()) && !isPasswordValid) {
                                    if (isHi) "पासवर्ड कम से कम 6 अक्षरों का होना चाहिए" else "Password must be at least 6 characters"
                                } else {
                                    if (isHi) "डीलर लॉगिन के लिए अनिवार्य पासवर्ड" else "Required initial password for dealer login"
                                },
                                testTag = "add_dealer_password_input"
                            )
                        }
                    }
                }

                // Territory & Location Card
                item {
                    ClayCard(
                        elevation = 8.dp,
                        contentPadding = PaddingValues(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = if (isHi) "क्षेत्र और पता" else "Territory & Address",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.inkPrimary,
                                fontWeight = FontWeight.Bold
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ClayTextField(
                                    value = pincode,
                                    onValueChange = { raw ->
                                        pincode = raw.filter(Char::isDigit).take(6)
                                        if (submitError != null) submitError = null
                                    },
                                    label = s.pincodeLabel,
                                    placeholder = "400001",
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    isError = (attemptedSubmit || pincode.isNotEmpty()) && !isPinValid,
                                    supportingText = if ((attemptedSubmit || pincode.isNotEmpty()) && !isPinValid) {
                                        "${pincode.length}/6"
                                    } else null,
                                    modifier = Modifier.weight(0.9f),
                                    testTag = "add_dealer_pincode_input"
                                )
                                ClayTextField(
                                    value = district,
                                    onValueChange = {
                                        district = it
                                        if (submitError != null) submitError = null
                                    },
                                    label = s.districtLabel,
                                    placeholder = "Mumbai",
                                    isError = (attemptedSubmit || district.isNotEmpty()) && !isDistrictValid,
                                    supportingText = if ((attemptedSubmit || district.isNotEmpty()) && !isDistrictValid) {
                                        if (isHi) "आवश्यक" else "Required"
                                    } else null,
                                    modifier = Modifier.weight(1.1f),
                                    testTag = "add_dealer_district_input"
                                )
                            }

                            // State locked strictly to the logged-in Distributor's own State
                            ClayTextField(
                                value = lockedState,
                                onValueChange = {},
                                label = s.stateLockedLabel,
                                enabled = false,
                                readOnly = true,
                                supportingText = s.stateLockedHint,
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = s.stateLockedLabel,
                                        tint = palette.accentPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                testTag = "add_dealer_state_locked_input"
                            )

                            Text(
                                text = s.dealerCreatedEmailNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.inkMuted
                            )
                        }
                    }
                }

                // Submit & Cancel Actions
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ClayPrimaryButton(
                            text = if (busy) {
                                if (isHi) "डीलर बनाया जा रहा है..." else "Creating Dealer..."
                            } else {
                                s.createDealerSubmit
                            },
                            icon = Icons.Rounded.PersonAdd,
                            isLoading = busy,
                            enabled = !busy,
                            onClick = {
                                if (busy) return@ClayPrimaryButton
                                attemptedSubmit = true
                                val validationMsg = firstValidationError()
                                if (validationMsg != null) {
                                    submitError = validationMsg
                                    Toast.makeText(context, validationMsg, Toast.LENGTH_SHORT).show()
                                    return@ClayPrimaryButton
                                }
                                submitError = null
                                isSubmitting = true
                                onCreateDealer(
                                    cleanName,
                                    aadhaar,
                                    cleanEmail,
                                    phone,
                                    password,
                                    pincode,
                                    cleanDistrict,
                                    lockedState,
                                    { _ ->
                                        isSubmitting = false
                                        onBack()
                                    },
                                    { errMsg ->
                                        isSubmitting = false
                                        submitError = errMsg
                                        Toast.makeText(context, errMsg, Toast.LENGTH_LONG).show()
                                    }
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "add_dealer_submit_button"
                        )

                        ClaySecondaryButton(
                            text = s.cancel,
                            enabled = !busy,
                            onClick = onBack,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "add_dealer_cancel_button"
                        )

                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}
