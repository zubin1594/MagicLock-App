package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.api.ApiConfig
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.CardWhite
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.EmeraldMintSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InstagramRose
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.YouTubeRed
import com.example.util.PlatformUtils

@Composable
fun SocialOnboardingGateDialog(
    userName: String,
    igDone: Boolean,
    ytDone: Boolean,
    onIgConfirmed: () -> Unit,
    onYtConfirmed: () -> Unit
) {
    val context = LocalContext.current

    Dialog(
        onDismissRequest = { /* Compulsory onboarding gate — non-dismissible */ },
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false, usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(28.dp),
            color = CardWhite
        ) {
            Column {
                // Vibrant header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(BrandTeal, RoyalBlue, ElectricViolet)))
                        .padding(22.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                            Text(
                                "Quick Partner Onboarding",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Welcome ${userName.substringBefore(" ")}! Complete both official Magic Lock channels once to unlock your dashboard.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Step 1: Instagram
                    SocialStepCard(
                        stepNumber = "1",
                        title = "Follow @magiclockdc on Instagram",
                        subtitle = "New lock launches & partner schemes",
                        accent = InstagramRose,
                        done = igDone,
                        buttonLabel = "Follow on Instagram",
                        testTag = "social_ig_button",
                        onClick = {
                            PlatformUtils.openUrl(context, ApiConfig.COMPANY_INSTAGRAM)
                            onIgConfirmed()
                        }
                    )

                    // Step 2: YouTube
                    SocialStepCard(
                        stepNumber = "2",
                        title = "Subscribe to Magic Lock on YouTube",
                        subtitle = "Installation guides & warranty demos",
                        accent = YouTubeRed,
                        done = ytDone,
                        buttonLabel = "Subscribe on YouTube",
                        testTag = "social_yt_button",
                        enabled = igDone,
                        onClick = {
                            PlatformUtils.openUrl(context, ApiConfig.COMPANY_YOUTUBE)
                            onYtConfirmed()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SocialStepCard(
    stepNumber: String,
    title: String,
    subtitle: String,
    accent: Color,
    done: Boolean,
    buttonLabel: String,
    testTag: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (done) EmeraldMintSoft else accent.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, if (done) EmeraldMint.copy(alpha = 0.4f) else accent.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (done) EmeraldMint else accent),
                    contentAlignment = Alignment.Center
                ) {
                    if (done) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Completed", tint = Color.White, modifier = Modifier.size(18.dp))
                    } else {
                        Text(stepNumber, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                }
            }
            if (!done) {
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onClick,
                    enabled = enabled,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag(testTag)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(buttonLabel, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
