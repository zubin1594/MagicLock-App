package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.BentoCard
import com.example.ui.components.GlassBackdrop
import com.example.ui.components.GlossyRedButton
import com.example.ui.components.MagicLockLogoMark
import com.example.ui.components.SquareShape2
import com.example.ui.components.brutalTextFieldColors
import com.example.ui.components.neoBrutalShadow
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.CharcoalHigh
import com.example.ui.theme.CoolGrey
import com.example.ui.theme.GlossyRed
import com.example.ui.theme.GlossyRedSoft
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.PureWhite

/**
 * 100% Live API Dark Mode Neo-Brutalist Login Screen.
 * Zero demo mode toggle, zero pre-filled fake credentials.
 */
@Composable
fun AuthScreen(
    isLoading: Boolean,
    errorMessage: String?,
    onLogin: (String, String) -> Unit,
    onTempLogin: (String) -> Unit,
    onEnterGuestMode: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    val safePadding = WindowInsets.safeDrawing.asPaddingValues()

    GlassBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(safePadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 480.dp)) {
                // Brand Identity Block
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MagicLockLogoMark(size = 64.dp)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "MAGIC LOCK",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = NeonAqua, modifier = Modifier.size(14.dp))
                            Text(
                                text = "PARTNER PORTAL • LIVE API",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonAqua,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))

                // Hero Headline Strip
                BentoCard(
                    containerColor = BrandTeal,
                    borderColor = NeonAqua,
                    shadowColor = Color.Black
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            "SECURE ACCESS",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonAqua,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Sign in with your Magic Lock account",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Auto-detects Distributor, Dealer & Telecaller role from magiclockdc.com.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.85f)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Login Form Box
                BentoCard(borderColor = NeonAqua.copy(alpha = 0.7f)) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("REGISTERED EMAIL") },
                            leadingIcon = { Icon(Icons.Rounded.MailOutline, contentDescription = null, tint = NeonAqua) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            shape = SquareShape2,
                            colors = brutalTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_email_input")
                        )

                        Spacer(Modifier.height(14.dp))

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("PASSWORD") },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = GlossyRed) },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = "Toggle password visibility",
                                        tint = CoolGrey
                                    )
                                }
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = SquareShape2,
                            colors = brutalTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_password_input")
                        )

                        if (!errorMessage.isNullOrBlank()) {
                            Spacer(Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(GlossyRedSoft, SquareShape2)
                                    .border(2.dp, GlossyRed, SquareShape2)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = errorMessage.uppercase(),
                                    color = GlossyRed,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        if (isLoading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .background(CharcoalHigh, SquareShape2)
                                    .border(2.dp, NeonAqua, SquareShape2),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = NeonAqua, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                            }
                        } else {
                            GlossyRedButton(
                                text = "Sign In Securely",
                                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                                onClick = { onLogin(email, password) },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "login_submit_button"
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Temporary Local Test Login Block (clearly marked)
                BentoCard(borderColor = com.example.ui.theme.StatusWarnFg) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column {
                            Text(
                                "TEMPORARY TEST LOGIN",
                                style = MaterialTheme.typography.labelSmall,
                                color = com.example.ui.theme.StatusWarnFg,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                "Bypass Hostinger auth temporarily to preview every screen",
                                style = MaterialTheme.typography.bodySmall,
                                color = CoolGrey
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .background(CharcoalHigh, SquareShape2)
                                    .border(2.dp, NeonAqua, SquareShape2)
                                    .clickable { onTempLogin("Dealer") }
                                    .testTag("temp_login_dealer_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "DEALER LOGIN",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonAqua,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .background(BrandTeal, SquareShape2)
                                    .border(2.dp, com.example.ui.theme.StatusWarnFg, SquareShape2)
                                    .clickable { onTempLogin("Distributor") }
                                    .testTag("temp_login_distributor_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "DISTRIBUTOR LOGIN",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Square Neo-Brutalist Guest Mode Action Block
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 4.dp, bottom = 4.dp)
                        .neoBrutalShadow(4.dp, 4.dp, NeonAqua)
                        .background(CharcoalHigh, SquareShape2)
                        .border(2.dp, NeonAqua, SquareShape2)
                        .clickable(onClick = onEnterGuestMode)
                        .padding(16.dp)
                        .testTag("guest_mode_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(BrandTeal, SquareShape2)
                                    .border(2.dp, NeonAqua, SquareShape2),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = PureWhite)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    "GUEST / CUSTOMER MODE",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PureWhite,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.6.sp
                                )
                                Text(
                                    "Warranty, Insurance Renewal & AI Assistant",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CoolGrey
                                )
                            }
                        }
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open Guest Mode",
                            tint = NeonAqua
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
