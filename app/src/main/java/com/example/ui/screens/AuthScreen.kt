package com.example.ui.screens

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
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import androidx.fragment.app.FragmentActivity
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayCircleIconButton
import com.example.ui.components.ClayHeroShape
import com.example.ui.components.ClayIconBadge
import com.example.ui.components.ClayInputShape
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.ClaySecondaryButton
import com.example.ui.components.ClayTextField
import com.example.ui.components.FrostedModalDefaults
import com.example.ui.components.FrostedModalDialog
import com.example.ui.components.MagicLockLogoTile
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.example.ui.i18n.AppLocale
import com.example.ui.theme.AccentCrimson
import com.example.ui.theme.AccentDeepRed
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.SuccessGreen

/**
 * Clean Unified Login Screen (Monochrome Peeled Glass — Light & Dark Mode ready).
 * Includes Dark/Light Mode toggle and visible "Login with Biometrics" / "Login with 4-Digit Passcode"
 * buttons whenever enabled/configured.
 */
@Composable
fun AuthScreen(
    isLoading: Boolean,
    errorMessage: String?,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    isBiometricEnabled: Boolean = false,
    isPasscodeEnabled: Boolean = false,
    onBiometricUnlocked: () -> Unit = {},
    onOpenPasscodeLogin: () -> Unit = {},
    onVerifyPasscode: (String) -> Boolean = { false },
    hasActiveSessionForQuickUnlock: Boolean = false,
    onToast: (String) -> Unit = {},
    onLogin: (String, String) -> Unit,
    onForgotPassword: (email: String, onResult: (Boolean, String) -> Unit) -> Unit,
    onResetPassword: (
        email: String,
        otp: String,
        newPassword: String,
        confirmPassword: String,
        onResult: (Boolean, String) -> Unit
    ) -> Unit = { _, _, _, _, cb -> cb(false, "Password reset is unavailable.") },
    onEnterGuestMode: () -> Unit
) {
    val context = LocalContext.current
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showForgotDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showGuestWarningDialog by remember { mutableStateOf(false) }

    val statusPad = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas)
            .imePadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = statusPad + 64.dp,
                    bottom = navPad + 28.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MagicLockLogoTile(size = 86.dp)
                    Text(
                        text = s.appTitle,
                        style = MaterialTheme.typography.displayMedium,
                        color = palette.accentPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (isHi) "magiclockdc.com • पार्टनर और ग्राहक पोर्टल" else "magiclockdc.com • Partner & Customer Portal",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkSecondary,
                        textAlign = TextAlign.Center
                    )
                }

                ClayCard(
                    shape = ClayHeroShape,
                    contentPadding = PaddingValues(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = s.signInTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = palette.inkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = s.signInSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.inkSecondary
                            )
                        }

                        ClayTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = s.emailLabel,
                            placeholder = "name@magiclockdc.com",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Email,
                                    contentDescription = null,
                                    tint = palette.inkMuted
                                )
                            },
                            testTag = "login_email_input"
                        )

                        ClayTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = s.passwordLabel,
                            placeholder = s.passwordLabel,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            visualTransformation = if (showPassword) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = palette.inkMuted
                                )
                            },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = if (showPassword) {
                                            if (isHi) "पासवर्ड छिपाएं" else "Hide password"
                                        } else {
                                            if (isHi) "पासवर्ड दिखाएं" else "Show password"
                                        },
                                        tint = palette.inkSecondary
                                    )
                                }
                            },
                            testTag = "login_password_input"
                        )

                        // Forgot Password? Link
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { showForgotDialog = true }
                                    .testTag("forgot_password_link"),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Text(
                                    text = s.forgotPassword,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.accentPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (!errorMessage.isNullOrBlank()) {
                            Surface(
                                shape = ClayInputShape,
                                color = palette.errorPillBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = errorMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.errorPillFg,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }

                        ClayPrimaryButton(
                            text = s.signInButton,
                            isLoading = isLoading,
                            enabled = !isLoading && email.isNotBlank() && password.isNotBlank(),
                            onClick = { onLogin(email, password) },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "login_submit_button"
                        )

                        // Clearly visible Biometrics & 4-Digit Passcode Login Buttons when configured
                        if (isBiometricEnabled || isPasscodeEnabled) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HorizontalDivider(modifier = Modifier.weight(1f), color = palette.divider)
                                Text(
                                    text = s.quickUnlockDivider,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.inkMuted,
                                    fontWeight = FontWeight.Bold
                                )
                                HorizontalDivider(modifier = Modifier.weight(1f), color = palette.divider)
                            }

                            if (isBiometricEnabled) {
                                ClaySecondaryButton(
                                    text = s.loginWithBiometrics,
                                    icon = Icons.Rounded.Fingerprint,
                                    contentColor = palette.accentPrimary,
                                    onClick = {
                                        val activity = context as? FragmentActivity
                                        if (activity != null && canUseBiometrics(context)) {
                                            showBiometricPrompt(
                                                activity = activity,
                                                title = if (isHi) "मैजिक लॉक अनलॉक करें" else "Unlock Magic Lock",
                                                subtitle = if (isHi) "जारी रखने के लिए फ़िंगरप्रिंट या फ़ेस से सत्यापित करें" else "Verify with Fingerprint or Face to continue",
                                                negativeButtonText = s.cancel,
                                                onSuccess = {
                                                    if (hasActiveSessionForQuickUnlock) {
                                                        onBiometricUnlocked()
                                                    } else {
                                                        onToast(
                                                            if (isHi) "बायोमेट्रिक सत्यापित। सेशन शुरू करने के लिए एक बार ईमेल और पासवर्ड से साइन इन करें।"
                                                            else "Biometrics verified. Sign in with Email & Password once to start a session."
                                                        )
                                                    }
                                                },
                                                onError = { err -> onToast(err) }
                                            )
                                        } else {
                                            onToast(
                                                if (isHi) "इस डिवाइस पर बायोमेट्रिक उपलब्ध या पंजीकृत नहीं है।"
                                                else "Biometric hardware is not available or enrolled on this device."
                                            )
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "login_biometrics_button"
                                )
                            }

                            if (isPasscodeEnabled) {
                                ClaySecondaryButton(
                                    text = s.loginWithPasscode,
                                    icon = Icons.Rounded.Pin,
                                    contentColor = palette.accentPrimary,
                                    onClick = { showPinDialog = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "login_passcode_button"
                                )
                            }
                        }
                    }
                }

                ClaySecondaryButton(
                    text = s.continueAsGuest,
                    icon = Icons.Rounded.PersonOutline,
                    onClick = { showGuestWarningDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "continue_guest_button"
                )
            }
        }

        // Top-Right Dark / Light Mode Toggle — rendered LAST with high zIndex so no scrollable
        // or glassmorphism layer can ever intercept clicks.
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .zIndex(10f)
                .padding(top = statusPad + 12.dp, end = 20.dp)
        ) {
            ClayCircleIconButton(
                icon = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                contentDescription = if (isDarkMode) {
                    if (isHi) "लाइट मोड पर स्विच करें" else "Switch to Light Mode"
                } else {
                    if (isHi) "डार्क मोड पर स्विच करें" else "Switch to Dark Mode"
                },
                iconTint = palette.accentPrimary,
                onClick = { onToggleDarkMode(!isDarkMode) },
                testTag = "login_theme_toggle"
            )
        }
    }

    if (showGuestWarningDialog) {
        GuestCustomerWarningDialog(
            onCancel = { showGuestWarningDialog = false },
            onContinue = {
                showGuestWarningDialog = false
                onEnterGuestMode()
            }
        )
    }

    if (showForgotDialog) {
        ForgotPasswordDialog(
            initialEmail = email,
            onDismiss = { showForgotDialog = false },
            onSendOtp = onForgotPassword,
            onResetPassword = onResetPassword,
            onResetComplete = { resetEmail ->
                email = resetEmail
                password = ""
                showForgotDialog = false
            }
        )
    }

    if (showPinDialog) {
        LoginPasscodeVerifyDialog(
            onDismiss = { showPinDialog = false },
            onVerify = { pin ->
                val ok = onVerifyPasscode(pin)
                if (ok) showPinDialog = false
                ok
            }
        )
    }
}

@Composable
private fun GuestCustomerWarningDialog(
    onCancel: () -> Unit,
    onContinue: () -> Unit
) {
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val accentGradient = Brush.linearGradient(
        0f to com.example.ui.theme.FieryOrange,
        0.52f to com.example.ui.theme.FieryCrimson,
        1f to com.example.ui.theme.FieryDarkRed
    )

    val titleColor = palette.inkPrimary
    val bodyColor = palette.inkSecondary
    val calloutBg = palette.warningPillBg
    val calloutBorder = palette.warningPillFg.copy(alpha = 0.55f)
    val calloutText = palette.warningPillFg

    FrostedModalDialog(
        onDismissRequest = onCancel,
        maxWidth = 420.dp,
        horizontalPadding = 22.dp,
        contentPadding = PaddingValues(24.dp),
        testTag = "guest_warning_dialog"
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(calloutBg)
                            .border(1.dp, calloutBorder, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = "Important guest notice",
                            tint = calloutText,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Text(
                        text = s.guestWarningTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = titleColor,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = s.guestWarningBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = bodyColor,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium
                    )

                    // High-contrast callout box for bold Dealer/Distributor instruction
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(calloutBg)
                            .border(1.2.dp, calloutBorder, RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = calloutText
                                    )
                                ) {
                                    append(s.guestWarningDealerBold)
                                }
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(Modifier.height(2.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = onCancel,
                            shape = RoundedCornerShape(14.dp),
                            color = palette.trackBg,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                palette.frameBorder
                            ),
                            modifier = Modifier
                                .weight(0.46f)
                                .height(48.dp)
                                .testTag("guest_warning_cancel")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = s.cancel,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = titleColor
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(accentGradient)
                                .border(
                                    1.dp,
                                    palette.accentRing.copy(alpha = 0.55f),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable(onClick = onContinue)
                                .testTag("guest_warning_continue"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = s.continueLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = androidx.compose.ui.graphics.Color.White
                            )
                        }
                    }
        }
    }
}

@Composable
private fun LoginPasscodeVerifyDialog(
    onDismiss: () -> Unit,
    onVerify: (String) -> Boolean
) {
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"
    var pin by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    FrostedModalDialog(
        onDismissRequest = onDismiss,
        maxWidth = 420.dp,
        contentPadding = PaddingValues(22.dp),
        testTag = "login_passcode_dialog"
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
                Text(
                    text = s.enterPasscodeTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.inkPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isHi) "एक्सेस सत्यापित करने के लिए अपना पासकोड दर्ज करें।" else "Verify your passcode to check access.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary,
                    textAlign = TextAlign.Center
                )
                ClayTextField(
                    value = pin,
                    onValueChange = { input ->
                        pin = input.filter { it.isDigit() }.take(4)
                        errorText = null
                    },
                    label = s.passcodeLock,
                    placeholder = "••••",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    isError = !errorText.isNullOrBlank(),
                    supportingText = errorText,
                    testTag = "login_passcode_dialog_input"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ClaySecondaryButton(
                        text = s.cancel,
                        onClick = onDismiss,
                        modifier = Modifier.weight(0.45f)
                    )
                    ClayPrimaryButton(
                        text = s.unlockLabel,
                        enabled = pin.length == 4,
                        onClick = {
                            if (!onVerify(pin)) {
                                errorText = if (isHi) "गलत पासकोड। पुनः प्रयास करें।" else "Incorrect passcode. Try again."
                                pin = ""
                            }
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "login_passcode_dialog_submit"
                    )
                }
        }
    }
}

@Composable
private fun ForgotPasswordDialog(
    initialEmail: String,
    onDismiss: () -> Unit,
    onSendOtp: (email: String, onResult: (Boolean, String) -> Unit) -> Unit,
    onResetPassword: (
        email: String,
        otp: String,
        newPassword: String,
        confirmPassword: String,
        onResult: (Boolean, String) -> Unit
    ) -> Unit,
    onResetComplete: (resetEmail: String) -> Unit
) {
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"
    var step by remember { mutableStateOf(1) } // 1 = Send OTP, 2 = Reset Password
    var resetEmail by remember { mutableStateOf(initialEmail) }
    var otp by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showNewPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    var isResending by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    val cleanEmail = resetEmail.trim()
    val emailValid = cleanEmail.isNotBlank() && cleanEmail.contains("@") && cleanEmail.contains(".")
    val passwordsMatch = confirmPassword.isEmpty() || newPassword == confirmPassword
    val canReset = !isSubmitting &&
        !isResending &&
        emailValid &&
        otp.length == 6 &&
        newPassword.length >= 6 &&
        newPassword == confirmPassword

    FrostedModalDialog(
        onDismissRequest = { if (!isSubmitting && !isResending) onDismiss() },
        dismissOnBackPress = !isSubmitting && !isResending,
        dismissOnClickOutside = !isSubmitting && !isResending,
        maxWidth = 460.dp,
        contentPadding = PaddingValues(22.dp),
        scrollable = true,
        testTag = "forgot_password_dialog"
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(AccentOrange, AccentCrimson, AccentDeepRed)
                                    )
                                )
                                .padding(10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (step == 1) Icons.Rounded.MarkEmailRead else Icons.Rounded.LockReset,
                                    contentDescription = null,
                                    tint = androidx.compose.ui.graphics.Color.White
                                )
                            }
                            Column {
                                Text(
                                    text = if (step == 1) s.forgotPasswordTitle else s.resetPasswordTitle,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = palette.inkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (step == 1) {
                                        if (isHi) "चरण 1 / 2 • OTP भेजें" else "Step 1 of 2 • Send OTP"
                                    } else {
                                        if (isHi) "चरण 2 / 2 • सत्यापित करें और अपडेट करें" else "Step 2 of 2 • Verify & update"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.inkSecondary
                                )
                            }
                        }
                        IconButton(
                            onClick = { if (!isSubmitting && !isResending) onDismiss() },
                            enabled = !isSubmitting && !isResending
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = s.close,
                                tint = palette.inkSecondary
                            )
                        }
                    }

                    // Step indicator bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ForgotStepPill(
                            label = if (isHi) "1. OTP भेजें" else "1. Send OTP",
                            active = step == 1,
                            completed = step > 1,
                            modifier = Modifier.weight(1f)
                        )
                        ForgotStepPill(
                            label = if (isHi) "2. पासवर्ड रीसेट" else "2. Reset Password",
                            active = step == 2,
                            completed = false,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (step == 1) {
                        Text(
                            text = s.forgotPasswordDesc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.inkSecondary
                        )

                        ClayTextField(
                            value = resetEmail,
                            onValueChange = {
                                resetEmail = it
                                errorMessage = null
                            },
                            label = if (isHi) "पंजीकृत ईमेल *" else "Registered Email *",
                            placeholder = "name@magiclockdc.com",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Email,
                                    contentDescription = null,
                                    tint = palette.inkMuted
                                )
                            },
                            testTag = "forgot_password_email_input"
                        )

                        val step1Error = errorMessage
                        if (!step1Error.isNullOrBlank()) {
                            Surface(
                                shape = ClayInputShape,
                                color = palette.errorPillBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = step1Error,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.errorPillFg,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ClaySecondaryButton(
                                text = s.cancel,
                                enabled = !isSubmitting,
                                onClick = onDismiss,
                                modifier = Modifier.weight(0.45f)
                            )
                            ClayPrimaryButton(
                                text = s.sendOtp,
                                isLoading = isSubmitting,
                                enabled = !isSubmitting && emailValid,
                                onClick = {
                                    errorMessage = null
                                    successMessage = null
                                    isSubmitting = true
                                    onSendOtp(cleanEmail) { ok, msg ->
                                        isSubmitting = false
                                        if (ok) {
                                            successMessage = msg
                                            errorMessage = null
                                            otp = ""
                                            newPassword = ""
                                            confirmPassword = ""
                                            step = 2
                                        } else {
                                            errorMessage = msg
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                testTag = "forgot_password_submit_button"
                            )
                        }
                    } else {
                        // Step 2: Success notice from Step 1
                        val step2Success = successMessage
                        if (!step2Success.isNullOrBlank()) {
                            Surface(
                                shape = ClayInputShape,
                                color = palette.successPillBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = SuccessGreen
                                    )
                                    Text(
                                        text = step2Success,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.successPillFg,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        Text(
                            text = if (isHi) "खाता: $cleanEmail" else "Account: $cleanEmail",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.inkPrimary,
                            fontWeight = FontWeight.SemiBold
                        )

                        ClayTextField(
                            value = otp,
                            onValueChange = { input ->
                                otp = input.filter { it.isDigit() }.take(6)
                                errorMessage = null
                            },
                            label = if (isHi) "6-अंकीय OTP *" else "6-Digit OTP *",
                            placeholder = if (isHi) "6-अंकीय कोड दर्ज करें" else "Enter 6-digit code",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Pin,
                                    contentDescription = null,
                                    tint = palette.inkMuted
                                )
                            },
                            supportingText = if (isHi) "${otp.length}/6 अंक दर्ज किए गए" else "${otp.length}/6 digits entered",
                            testTag = "reset_password_otp_input"
                        )

                        ClayTextField(
                            value = newPassword,
                            onValueChange = {
                                newPassword = it
                                errorMessage = null
                            },
                            label = if (isHi) "नया पासवर्ड *" else "New Password *",
                            placeholder = if (isHi) "कम से कम 6 अक्षर" else "Minimum 6 characters",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            visualTransformation = if (showNewPassword) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = palette.inkMuted
                                )
                            },
                            trailingIcon = {
                                IconButton(onClick = { showNewPassword = !showNewPassword }) {
                                    Icon(
                                        imageVector = if (showNewPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = if (showNewPassword) {
                                            if (isHi) "पासवर्ड छिपाएं" else "Hide password"
                                        } else {
                                            if (isHi) "पासवर्ड दिखाएं" else "Show password"
                                        },
                                        tint = palette.inkSecondary
                                    )
                                }
                            },
                            isError = newPassword.isNotEmpty() && newPassword.length < 6,
                            supportingText = if (newPassword.isNotEmpty() && newPassword.length < 6) {
                                if (isHi) "कम से कम 6 अक्षर होने चाहिए" else "Must be at least 6 characters"
                            } else null,
                            testTag = "reset_password_new_input"
                        )

                        ClayTextField(
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it
                                errorMessage = null
                            },
                            label = if (isHi) "पासवर्ड की पुष्टि करें *" else "Confirm Password *",
                            placeholder = if (isHi) "नया पासवर्ड दोबारा दर्ज करें" else "Re-enter new password",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            visualTransformation = if (showConfirmPassword) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = palette.inkMuted
                                )
                            },
                            trailingIcon = {
                                IconButton(onClick = { showConfirmPassword = !showConfirmPassword }) {
                                    Icon(
                                        imageVector = if (showConfirmPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = if (showConfirmPassword) {
                                            if (isHi) "पासवर्ड छिपाएं" else "Hide password"
                                        } else {
                                            if (isHi) "पासवर्ड दिखाएं" else "Show password"
                                        },
                                        tint = palette.inkSecondary
                                    )
                                }
                            },
                            isError = !passwordsMatch,
                            supportingText = if (!passwordsMatch) {
                                if (isHi) "पासवर्ड मेल नहीं खाते" else "Passwords do not match"
                            } else null,
                            testTag = "reset_password_confirm_input"
                        )

                        val step2Error = errorMessage
                        if (!step2Error.isNullOrBlank()) {
                            Surface(
                                shape = ClayInputShape,
                                color = palette.errorPillBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = step2Error,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.errorPillFg,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }

                        // Resend OTP row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(enabled = !isSubmitting && !isResending) {
                                        step = 1
                                        errorMessage = null
                                    }
                                    .padding(horizontal = 4.dp, vertical = 6.dp)
                                    .testTag("reset_password_change_email"),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = null,
                                        tint = palette.inkSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isHi) "ईमेल बदलें" else "Change email",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.inkSecondary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(enabled = !isSubmitting && !isResending) {
                                        errorMessage = null
                                        isResending = true
                                        onSendOtp(cleanEmail) { ok, msg ->
                                            isResending = false
                                            if (ok) {
                                                successMessage = msg
                                            } else {
                                                errorMessage = msg
                                            }
                                        }
                                    }
                                    .padding(horizontal = 6.dp, vertical = 6.dp)
                                    .testTag("reset_password_resend_otp"),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (isResending) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            color = palette.accentPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = null,
                                            tint = palette.accentPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = if (isResending) {
                                            if (isHi) "भेजा जा रहा है..." else "Sending..."
                                        } else {
                                            s.resendOtp
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.accentPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ClaySecondaryButton(
                                text = s.cancel,
                                enabled = !isSubmitting && !isResending,
                                onClick = onDismiss,
                                modifier = Modifier.weight(0.45f)
                            )
                            ClayPrimaryButton(
                                text = s.resetPasswordTitle,
                                isLoading = isSubmitting,
                                enabled = canReset,
                                onClick = {
                                    errorMessage = null
                                    isSubmitting = true
                                    onResetPassword(
                                        cleanEmail,
                                        otp,
                                        newPassword,
                                        confirmPassword
                                    ) { ok, msg ->
                                        isSubmitting = false
                                        if (ok) {
                                            onResetComplete(cleanEmail)
                                        } else {
                                            errorMessage = msg
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                testTag = "reset_password_submit_button"
                            )
                        }
                    }
        }
    }
}

@Composable
private fun ForgotStepPill(
    label: String,
    active: Boolean,
    completed: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = ClayTheme.colors
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .then(
                if (active) {
                    Modifier.background(
                        Brush.linearGradient(listOf(AccentOrange, AccentCrimson, AccentDeepRed))
                    )
                } else {
                    Modifier
                        .background(if (completed) palette.successPillBg else palette.trackBg)
                        .border(1.dp, palette.rimBorder, shape)
                }
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = when {
                active -> androidx.compose.ui.graphics.Color.White
                completed -> palette.successPillFg
                else -> palette.inkSecondary
            },
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}
