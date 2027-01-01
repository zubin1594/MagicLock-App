package com.example.ui.screens

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayHeroShape
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.ClaySecondaryButton
import com.example.ui.components.MagicLockLogoTile
import com.example.ui.i18n.AppLocale
import com.example.ui.theme.AccentCrimson
import com.example.ui.theme.AccentDeepRed
import com.example.ui.theme.AccentOnGradient
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.ClayTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Monochrome Peeled-Glass App Lock Screen:
 * - Supports Android BiometricPrompt (Fingerprint / Face) when enabled & available.
 * - Supports 4-Digit Passcode (PIN) with salted SHA-256 verification.
 * - Includes "Use Email & Password" fallback to sign in fresh.
 */
@Composable
fun AppLockScreen(
    userName: String,
    isBiometricEnabled: Boolean,
    isPasscodeEnabled: Boolean,
    onVerifyPasscode: (String) -> Boolean,
    onBiometricUnlocked: () -> Unit,
    onFallbackPasswordLogin: () -> Unit
) {
    val context = LocalContext.current
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"
    val scope = rememberCoroutineScope()
    val statusPad = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var enteredPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var autoPrompted by remember { mutableStateOf(false) }
    val shakeOffset = remember { Animatable(0f) }

    val biometricAvailable = remember(context) {
        val manager = BiometricManager.from(context)
        manager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.BIOMETRIC_WEAK
        ) == BiometricManager.BIOMETRIC_SUCCESS
    }

    val launchBiometric = remember(context, biometricAvailable, onBiometricUnlocked, isHi, isPasscodeEnabled) {
        {
            val activity = context as? FragmentActivity
            if (activity != null && biometricAvailable) {
                errorMessage = null
                val executor = ContextCompat.getMainExecutor(context)
                val prompt = BiometricPrompt(
                    activity,
                    executor,
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                            onBiometricUnlocked()
                        }

                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                            if (errorCode != BiometricPrompt.ERROR_USER_CANCELED &&
                                errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON
                            ) {
                                errorMessage = errString.toString()
                            }
                        }

                        override fun onAuthenticationFailed() {
                            errorMessage = if (isHi) {
                                "बायोमेट्रिक पहचान नहीं हुई। कृपया पुनः प्रयास करें।"
                            } else {
                                "Biometric not recognized. Try again."
                            }
                        }
                    }
                )
                val info = BiometricPrompt.PromptInfo.Builder()
                    .setTitle(if (isHi) "मैजिक लॉक अनलॉक करें" else "Unlock Magic Lock")
                    .setSubtitle(
                        if (isHi) "जारी रखने के लिए फ़िंगरप्रिंट या फ़ेस से सत्यापित करें"
                        else "Verify with Fingerprint or Face to continue"
                    )
                    .setNegativeButtonText(
                        if (isPasscodeEnabled) {
                            if (isHi) "पासकोड उपयोग करें" else "Use Passcode"
                        } else {
                            s.cancel
                        }
                    )
                    .build()
                prompt.authenticate(info)
            } else if (!biometricAvailable) {
                errorMessage = if (isHi) {
                    "इस डिवाइस पर बायोमेट्रिक प्रमाणीकरण उपलब्ध नहीं है।"
                } else {
                    "Biometric authentication is unavailable on this device."
                }
            }
        }
    }

    LaunchedEffect(isBiometricEnabled, biometricAvailable) {
        if (isBiometricEnabled && biometricAvailable && !autoPrompted) {
            autoPrompted = true
            launchBiometric()
        }
    }

    fun triggerError(msg: String) {
        errorMessage = msg
        enteredPin = ""
        scope.launch {
            shakeOffset.snapTo(0f)
            shakeOffset.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 360
                    (-18f) at 60
                    18f at 120
                    (-14f) at 180
                    14f at 240
                    (-8f) at 300
                    0f at 360
                }
            )
        }
    }

    fun onDigitPressed(digit: String) {
        if (enteredPin.length >= 4) return
        errorMessage = null
        val updated = enteredPin + digit
        enteredPin = updated
        if (updated.length == 4) {
            val ok = onVerifyPasscode(updated)
            if (!ok) {
                triggerError(
                    if (isHi) "गलत 4-अंकीय पासकोड। कृपया पुनः प्रयास करें।"
                    else "Incorrect 4-digit passcode. Please try again."
                )
            }
        }
    }

    val firstName = userName.trim().substringBefore(" ").ifBlank { if (isHi) "पार्टनर" else "Partner" }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas)
            .padding(
                start = 20.dp,
                end = 20.dp,
                top = statusPad + 24.dp,
                bottom = navPad + 24.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            MagicLockLogoTile(size = 80.dp)

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "${s.welcomeBack}, $firstName",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.inkPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = when {
                        isPasscodeEnabled && isBiometricEnabled ->
                            if (isHi) "अपना 4-अंकीय पासकोड दर्ज करें या बायोमेट्रिक्स उपयोग करें"
                            else "Enter your 4-digit passcode or use Biometrics"
                        isPasscodeEnabled ->
                            if (isHi) "अनलॉक करने के लिए अपना 4-अंकीय पासकोड दर्ज करें"
                            else "Enter your 4-digit passcode to unlock"
                        else ->
                            if (isHi) "अनलॉक करने के लिए फ़िंगरप्रिंट या फ़ेस से सत्यापित करें"
                            else "Verify with Fingerprint or Face to unlock"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary,
                    textAlign = TextAlign.Center
                )
            }

            if (isPasscodeEnabled) {
                ClayCard(
                    shape = ClayHeroShape,
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // 4-Digit Passcode Dot Indicators
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                        ) {
                            repeat(4) { index ->
                                val filled = index < enteredPin.length
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .then(
                                            if (filled) {
                                                Modifier.shadow(
                                                    elevation = 8.dp,
                                                    shape = CircleShape,
                                                    ambientColor = palette.accentGlow,
                                                    spotColor = palette.accentGlow
                                                )
                                            } else Modifier
                                        )
                                        .clip(CircleShape)
                                        .background(
                                            brush = if (filled) {
                                                Brush.linearGradient(listOf(AccentOrange, AccentCrimson, AccentDeepRed))
                                            } else {
                                                Brush.linearGradient(listOf(palette.trackBg, palette.trackBg))
                                            }
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (filled) Color.Transparent else palette.rimBorder,
                                            shape = CircleShape
                                        )
                                )
                            }
                        }

                        val errPin = errorMessage
                        if (!errPin.isNullOrBlank()) {
                            Text(
                                text = errPin,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.errorText,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                        }

                        // Monochrome Numeric Keypad
                        val rows = listOf(
                            listOf("1", "2", "3"),
                            listOf("4", "5", "6"),
                            listOf("7", "8", "9")
                        )
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            rows.forEach { row ->
                                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                                    row.forEach { digit ->
                                        KeypadDigitButton(
                                            digit = digit,
                                            onClick = { onDigitPressed(digit) }
                                        )
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                                // Bottom-left slot: Biometric shortcut if enabled
                                if (isBiometricEnabled && biometricAvailable) {
                                    KeypadIconButton(
                                        onClick = launchBiometric,
                                        contentDescription = s.unlockWithBiometrics,
                                        testTag = "app_lock_biometric_key"
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Fingerprint,
                                            contentDescription = s.unlockWithBiometrics,
                                            tint = palette.accentPrimary,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.size(68.dp))
                                }

                                KeypadDigitButton(
                                    digit = "0",
                                    onClick = { onDigitPressed("0") }
                                )

                                KeypadIconButton(
                                    onClick = {
                                        if (enteredPin.isNotEmpty()) {
                                            enteredPin = enteredPin.dropLast(1)
                                            errorMessage = null
                                        }
                                    },
                                    contentDescription = if (isHi) "अंक हटाएं" else "Delete digit",
                                    testTag = "app_lock_backspace_key"
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                        contentDescription = if (isHi) "अंक हटाएं" else "Delete digit",
                                        tint = palette.inkSecondary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                ClayCard(
                    shape = ClayHeroShape,
                    contentPadding = PaddingValues(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .shadow(12.dp, CircleShape, ambientColor = palette.accentGlow, spotColor = palette.accentGlow)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(AccentOrange, AccentCrimson, AccentDeepRed))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Fingerprint,
                                contentDescription = null,
                                tint = AccentOnGradient,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                        val errBio = errorMessage
                        if (!errBio.isNullOrBlank()) {
                            Text(
                                text = errBio,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.errorText,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                        }
                        ClayPrimaryButton(
                            text = s.unlockWithBiometrics,
                            icon = Icons.Rounded.Fingerprint,
                            onClick = launchBiometric,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "app_lock_biometric_button"
                        )
                    }
                }
            }

            ClaySecondaryButton(
                text = s.useEmailPassword,
                icon = Icons.Rounded.LockReset,
                onClick = onFallbackPasswordLogin,
                modifier = Modifier.fillMaxWidth(),
                testTag = "app_lock_password_fallback"
            )
        }
    }
}

@Composable
private fun KeypadDigitButton(
    digit: String,
    onClick: () -> Unit
) {
    val palette = ClayTheme.colors
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(68.dp)
            .clip(CircleShape)
            .background(palette.surfaceGlass)
            .border(1.dp, palette.rimBorder, CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = palette.accentPrimary.copy(alpha = 0.2f)),
                onClick = onClick
            )
            .testTag("pin_key_$digit"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = digit,
            style = MaterialTheme.typography.headlineSmall,
            color = palette.inkPrimary,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun KeypadIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    testTag: String,
    content: @Composable () -> Unit
) {
    val palette = ClayTheme.colors
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(68.dp)
            .clip(CircleShape)
            .background(palette.trackBg)
            .border(1.dp, palette.rimBorder, CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = palette.accentPrimary.copy(alpha = 0.2f)),
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

internal fun canUseBiometrics(context: android.content.Context): Boolean {
    val manager = BiometricManager.from(context)
    return manager.canAuthenticate(
        BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.BIOMETRIC_WEAK
    ) == BiometricManager.BIOMETRIC_SUCCESS
}

internal fun showBiometricPrompt(
    activity: FragmentActivity,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    title: String = "Unlock Magic Lock",
    subtitle: String = "Verify with Fingerprint or Face to continue",
    negativeButtonText: String = "Cancel"
) {
    val executor = ContextCompat.getMainExecutor(activity)
    val prompt = BiometricPrompt(
        activity,
        executor,
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                if (errorCode != BiometricPrompt.ERROR_USER_CANCELED &&
                    errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON
                ) {
                    onError(errString.toString())
                }
            }

            override fun onAuthenticationFailed() {
                onError("Biometric not recognized. Try again.")
            }
        }
    )
    val info = BiometricPrompt.PromptInfo.Builder()
        .setTitle(title)
        .setSubtitle(subtitle)
        .setNegativeButtonText(negativeButtonText)
        .build()
    prompt.authenticate(info)
}
