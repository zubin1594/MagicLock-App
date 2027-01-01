package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.api.ApiConfig
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayHeroShape
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.ClayStatusPill
import com.example.ui.components.FrostedModalDialog
import com.example.ui.components.MagicLockLogoTile
import com.example.ui.i18n.AppLocale
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.InstagramRose
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.YouTubeRed
import com.example.util.PlatformUtils

/**
 * Compulsory First-Login ONLY Social Gate (persisted synchronously per user.id & email):
 * User follows Instagram & subscribes YouTube once; subsequent logins skip directly to Dashboard.
 */
@Composable
fun SocialOnboardingGateDialog(
    userName: String,
    igDone: Boolean,
    ytDone: Boolean,
    onIgConfirmed: () -> Unit,
    onYtConfirmed: () -> Unit
) {
    val context = LocalContext.current
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"

    FrostedModalDialog(
        onDismissRequest = {},
        dismissOnBackPress = false,
        dismissOnClickOutside = false,
        maxWidth = 460.dp,
        contentPadding = PaddingValues(22.dp),
        scrollable = true,
        testTag = "social_onboarding_dialog"
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
                    MagicLockLogoTile(size = 64.dp)

                    Text(
                        text = if (isHi) "स्वागत है, ${userName.substringBefore(" ")}!" else "Welcome, ${userName.substringBefore(" ")}!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.inkPrimary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = if (isHi) {
                            "प्रथम लॉगिन सेटअप (केवल एक बार): अपना वर्कस्पेस अनलॉक करने के लिए Magic Lock को Instagram पर फ़ॉलो और YouTube पर सब्सक्राइब करें।"
                        } else {
                            "One-time first login setup: follow Magic Lock on Instagram and subscribe on YouTube to unlock your workspace."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkSecondary,
                        textAlign = TextAlign.Center
                    )

                    SocialStepCard(
                        stepNumber = "1",
                        title = if (isHi) "Instagram पर Magic Lock फ़ॉलो करें" else "Follow Magic Lock on Instagram",
                        subtitle = "@magiclockdc",
                        accentColor = InstagramRose,
                        completed = igDone,
                        buttonLabel = s.followInstagram,
                        doneLabel = s.doneLabel,
                        testTag = "social_gate_instagram_button",
                        onAction = {
                            PlatformUtils.openUrl(context, ApiConfig.COMPANY_INSTAGRAM)
                            onIgConfirmed()
                        }
                    )

                    SocialStepCard(
                        stepNumber = "2",
                        title = if (isHi) "YouTube पर सब्सक्राइब करें" else "Subscribe on YouTube",
                        subtitle = "@magiclockdc",
                        accentColor = YouTubeRed,
                        completed = ytDone,
                        buttonLabel = s.subscribeYoutube,
                        doneLabel = s.doneLabel,
                        testTag = "social_gate_youtube_button",
                        onAction = {
                            PlatformUtils.openUrl(context, ApiConfig.COMPANY_YOUTUBE)
                            onYtConfirmed()
                        }
                    )

                    Spacer(Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            tint = palette.accentPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isHi) "केवल पहली बार लॉगिन पर दिखाया जाता है" else "Shown once on first login only",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.inkSecondary
                        )
                    }
        }
    }
}

@Composable
private fun SocialStepCard(
    stepNumber: String,
    title: String,
    subtitle: String,
    accentColor: Color,
    completed: Boolean,
    buttonLabel: String,
    doneLabel: String,
    testTag: String,
    onAction: () -> Unit
) {
    val palette = ClayTheme.colors
    ClayCard(
        elevation = 6.dp,
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (completed) SuccessGreen else accentColor),
                        contentAlignment = Alignment.Center
                    ) {
                        if (completed) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = doneLabel,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Text(
                                text = stepNumber,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.inkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                    }
                }
                if (completed) {
                    ClayStatusPill(
                        text = doneLabel,
                        backgroundColor = palette.successPillBg,
                        contentColor = palette.successPillFg
                    )
                }
            }

            if (!completed) {
                ClayPrimaryButton(
                    text = buttonLabel,
                    icon = if (stepNumber == "2") Icons.Rounded.PlayArrow else Icons.Rounded.OpenInNew,
                    containerTop = accentColor,
                    containerBottom = accentColor.copy(alpha = 0.88f),
                    onClick = onAction,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = testTag
                )
            }
        }
    }
}
