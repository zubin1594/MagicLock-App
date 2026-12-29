package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.api.ApiConfig
import com.example.ui.components.SquareShape2
import com.example.ui.components.neoBrutalShadow
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.CharcoalHigh
import com.example.ui.theme.CoolGrey
import com.example.ui.theme.GlossyRed
import com.example.ui.theme.InstagramRose
import com.example.ui.theme.ModalOpaqueBg
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.PureWhite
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
        onDismissRequest = { /* Compulsory onboarding gate */ },
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false, usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .neoBrutalShadow(5.dp, 5.dp, NeonAqua)
                .background(ModalOpaqueBg, SquareShape2)
                .border(2.dp, NeonAqua, SquareShape2)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BrandTeal)
                        .padding(18.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = NeonAqua, modifier = Modifier.size(22.dp))
                            Text(
                                "PARTNER ONBOARDING",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Welcome ${userName.substringBefore(" ")}! Complete both official channels once to unlock the portal.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.9f)
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BrutalSocialStep(
                        step = "01",
                        title = "FOLLOW @MAGICLOCKDC",
                        subtitle = "Instagram — launches & partner schemes",
                        accent = InstagramRose,
                        done = igDone,
                        buttonLabel = "OPEN INSTAGRAM",
                        tag = "social_ig_button",
                        onClick = {
                            PlatformUtils.openUrl(context, ApiConfig.COMPANY_INSTAGRAM)
                            onIgConfirmed()
                        }
                    )
                    BrutalSocialStep(
                        step = "02",
                        title = "SUBSCRIBE ON YOUTUBE",
                        subtitle = "Installation videos & warranty demos",
                        accent = GlossyRed,
                        done = ytDone,
                        enabled = igDone,
                        buttonLabel = "OPEN YOUTUBE",
                        tag = "social_yt_button",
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
private fun BrutalSocialStep(
    step: String,
    title: String,
    subtitle: String,
    accent: Color,
    done: Boolean,
    buttonLabel: String,
    tag: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CharcoalHigh, SquareShape2)
            .border(2.dp, if (done) NeonAqua else accent, SquareShape2)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(if (done) NeonAqua else accent, SquareShape2),
                contentAlignment = Alignment.Center
            ) {
                if (done) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Done", tint = ModalOpaqueBg, modifier = Modifier.size(18.dp))
                } else {
                    Text(step, color = PureWhite, fontWeight = FontWeight.ExtraBold)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.ExtraBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = CoolGrey)
            }
        }
        if (!done) {
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onClick,
                enabled = enabled,
                shape = SquareShape2,
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = PureWhite),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag(tag)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(buttonLabel, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
