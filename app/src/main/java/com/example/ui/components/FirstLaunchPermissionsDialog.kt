package com.example.ui.components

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.AppLocale

/**
 * Play-Policy-compliant First-Launch Permission Rationale Dialog:
 * Clearly explains why Magic Lock requests Location, Camera, and Microphone at runtime,
 * while photos use Android's zero-permission Photo Picker.
 */
@Composable
fun FirstLaunchPermissionsDialog(
    onAllowClick: () -> Unit,
    onNotNowClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isHi = AppLocale.strings.langCode == "hi"

    FrostedModalDialog(
        onDismissRequest = onNotNowClick,
        maxWidth = 420.dp,
        testTag = "first_launch_permissions_dialog"
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colorScheme.primaryContainer)
                    .border(1.dp, colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = if (isHi) "ऐप अनुमतियाँ" else "App Permissions",
                    tint = colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(28.dp)
                )
            }

            Text(
                text = if (isHi) "आवश्यक ऐप अनुमतियाँ" else "Enable App Permissions",
                style = MaterialTheme.typography.titleLarge,
                color = colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = if (isHi) {
                    "मैजिक लॉक की सभी सुविधाओं के सुचारू उपयोग के लिए कृपया निम्न अनुमतियाँ दें:"
                } else {
                    "Magic Lock uses these permissions to power live tracking, voice help, and profile updates:"
                },
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .border(1.dp, colorScheme.outlineVariant.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PermissionRationaleRow(
                    icon = Icons.Rounded.LocationOn,
                    title = if (isHi) "लोकेशन (GPS)" else "Location",
                    description = if (isHi) "क्षेत्र सत्यापन और लाइव डीलर मैप के लिए" else "Territory verification & live dealer check-ins"
                )
                PermissionRationaleRow(
                    icon = Icons.Rounded.CameraAlt,
                    title = if (isHi) "कैमरा" else "Camera",
                    description = if (isHi) "प्रोफ़ाइल फ़ोटो और दस्तावेज़ कैप्चर के लिए" else "Capture profile photos and verification documents"
                )
                PermissionRationaleRow(
                    icon = Icons.Rounded.Mic,
                    title = if (isHi) "माइक्रोफ़ोन" else "Microphone",
                    description = if (isHi) "Ask Suraksha!!! वॉइस असिस्टेंट के लिए" else "Speak directly with Ask Suraksha!!! AI assistant"
                )
                PermissionRationaleRow(
                    icon = Icons.Rounded.PhotoLibrary,
                    title = if (isHi) "फ़ोटो और गैलरी" else "Photos & Gallery",
                    description = if (isHi) "सुरक्षित Android Photo Picker द्वारा चयन (कोई अतिरिक्त स्टोरेज अनुमति नहीं)" else "Uses Android's built-in privacy-safe Photo Picker automatically"
                )
            }

            Spacer(Modifier.height(2.dp))

            ClayPrimaryButton(
                text = if (isHi) "अनुमति दें" else "Continue & Allow",
                onClick = onAllowClick,
                modifier = Modifier.fillMaxWidth(),
                testTag = "first_launch_permissions_allow"
            )

            ClaySecondaryButton(
                text = if (isHi) "अभी नहीं" else "Not Now",
                onClick = onNotNowClick,
                modifier = Modifier.fillMaxWidth(),
                testTag = "first_launch_permissions_later"
            )
        }
    }
}

@Composable
private fun PermissionRationaleRow(
    icon: ImageVector,
    title: String,
    description: String
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colorScheme.primary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = description,
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant
            )
        }
    }
}
