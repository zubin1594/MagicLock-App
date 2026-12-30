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
import com.example.ui.components.MagicLockLogoTile
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InstagramRose
import com.example.ui.theme.OnSuccessContainer
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.YouTubeRed
import com.example.util.PlatformUtils

/**
 * Compulsory First-Login Social Gate:
 * User must Follow Magic Lock on Instagram & Subscribe on YouTube before accessing workspace.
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

    Dialog(
        onDismissRequest = { /* Compulsory gate: cannot dismiss until both actions are completed */ },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(RoyalNavy.copy(alpha = 0.45f))
                .padding(horizontal = 20.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            ClayCard(
                shape = ClayHeroShape,
                contentPadding = PaddingValues(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    MagicLockLogoTile(size = 64.dp)

                    Text(
                        text = "Welcome, ${userName.substringBefore(" ")}!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Complete these two quick steps to stay updated on Magic Lock launches, dealer schemes, and installation guides.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        textAlign = TextAlign.Center
                    )

                    // Step 1: Instagram
                    SocialStepCard(
                        stepNumber = "1",
                        title = "Follow Magic Lock on Instagram",
                        subtitle = "@magiclockdc",
                        accentColor = InstagramRose,
                        completed = igDone,
                        buttonLabel = "Follow Instagram",
                        testTag = "social_gate_instagram_button",
                        onAction = {
                            PlatformUtils.openUrl(context, ApiConfig.COMPANY_INSTAGRAM)
                            onIgConfirmed()
                        }
                    )

                    // Step 2: YouTube
                    SocialStepCard(
                        stepNumber = "2",
                        title = "Subscribe on YouTube",
                        subtitle = "@magiclockdc",
                        accentColor = YouTubeRed,
                        completed = ytDone,
                        buttonLabel = "Subscribe YouTube",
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
                            tint = RoyalNavy,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Unlocks automatically once both steps are complete",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }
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
    accentColor: Color,
    completed: Boolean,
    buttonLabel: String,
    testTag: String,
    onAction: () -> Unit
) {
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
                                contentDescription = "Completed",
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
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }
                if (completed) {
                    ClayStatusPill(
                        text = "Done",
                        backgroundColor = SuccessContainer,
                        contentColor = OnSuccessContainer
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
