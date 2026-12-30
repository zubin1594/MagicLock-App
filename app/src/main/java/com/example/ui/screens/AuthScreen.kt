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
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayHeroShape
import com.example.ui.components.ClayIconBadge
import com.example.ui.components.ClayInputShape
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.ClaySecondaryButton
import com.example.ui.components.ClayTextField
import com.example.ui.components.MagicLockLogoTile
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.SuccessGreen

/**
 * Clean Unified Login Screen (Stitch Tactile Clay — Light & Dark Mode ready).
 * Strictly NO role selection tabs and NO demo login toggles.
 * Includes Forgot Password? modal wired to POST /auth.php?action=forgot_password.
 */
@Composable
fun AuthScreen(
    isLoading: Boolean,
    errorMessage: String?,
    onLogin: (String, String) -> Unit,
    onForgotPassword: (email: String, onResult: (Boolean, String) -> Unit) -> Unit,
    onEnterGuestMode: () -> Unit
) {
    val palette = ClayTheme.colors
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showForgotDialog by remember { mutableStateOf(false) }

    val statusPad = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(
                start = 20.dp,
                end = 20.dp,
                top = statusPad + 28.dp,
                bottom = navPad + 28.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MagicLockLogoTile(size = 88.dp)
                Text(
                    text = "Magic Lock",
                    style = MaterialTheme.typography.displayMedium,
                    color = palette.accentPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "magiclockdc.com • Partner & Customer Portal",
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
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Sign in to your account",
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.inkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Enter your registered credentials to continue.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.inkSecondary
                        )
                    }

                    ClayTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = "Email",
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
                        label = "Password",
                        placeholder = "Enter password",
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
                                    contentDescription = if (showPassword) "Hide password" else "Show password",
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
                                text = "Forgot Password?",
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
                        text = "Sign In",
                        isLoading = isLoading,
                        enabled = !isLoading && email.isNotBlank() && password.isNotBlank(),
                        onClick = { onLogin(email, password) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "login_submit_button"
                    )
                }
            }

            ClaySecondaryButton(
                text = "Continue as Guest Customer",
                icon = Icons.Rounded.PersonOutline,
                onClick = onEnterGuestMode,
                modifier = Modifier.fillMaxWidth(),
                testTag = "continue_guest_button"
            )
        }
    }

    if (showForgotDialog) {
        ForgotPasswordDialog(
            initialEmail = email,
            isLoading = isLoading,
            onDismiss = { showForgotDialog = false },
            onSubmit = onForgotPassword
        )
    }
}

@Composable
private fun ForgotPasswordDialog(
    initialEmail: String,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, (Boolean, String) -> Unit) -> Unit
) {
    val palette = ClayTheme.colors
    var resetEmail by remember { mutableStateOf(initialEmail) }
    var statusSuccess by remember { mutableStateOf<Boolean?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        ClayCard(
            shape = ClayHeroShape,
            contentPadding = PaddingValues(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (statusSuccess == true) {
                    ClayIconBadge(icon = Icons.Rounded.MarkEmailRead, backgroundColor = SuccessGreen, size = 54.dp)
                    Text(
                        text = "Reset Email Sent",
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = statusMessage ?: "Check your inbox for reset instructions.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkSecondary,
                        textAlign = TextAlign.Center
                    )
                    ClayPrimaryButton(
                        text = "Back to Sign In",
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        text = "Reset Password",
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.inkPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Enter your registered Magic Lock email address and we'll send password reset instructions.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkSecondary,
                        modifier = Modifier.fillMaxWidth()
                    )
                    ClayTextField(
                        value = resetEmail,
                        onValueChange = { resetEmail = it },
                        label = "Registered Email *",
                        placeholder = "name@magiclockdc.com",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        testTag = "forgot_password_email_input"
                    )
                    if (statusSuccess == false && !statusMessage.isNullOrBlank()) {
                        Surface(
                            shape = ClayInputShape,
                            color = palette.errorPillBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = statusMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.errorPillFg,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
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
                            text = "Send Reset",
                            isLoading = isLoading,
                            enabled = !isLoading && resetEmail.trim().contains("@"),
                            onClick = {
                                onSubmit(resetEmail) { ok, msg ->
                                    statusSuccess = ok
                                    statusMessage = msg
                                }
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "forgot_password_submit_button"
                        )
                    }
                }
            }
        }
    }
}
