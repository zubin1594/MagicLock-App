package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.api.ApiConfig
import com.example.ui.i18n.AppLocale
import com.example.ui.state.FIXED_INSURANCE_RENEWAL_AMOUNT_INR
import com.example.ui.state.RazorpayFlowOrigin
import com.example.ui.state.RazorpayUiState
import com.example.ui.state.RazorpayVerifiedReceipt
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.MonoCodeStyle
import com.example.util.PlatformUtils
import kotlinx.coroutines.launch

/**
 * Strictly non-editable / read-only Fixed Charge ₹149 summary card for Insurance Renewal
 * across both Guest Mode and Dealer/Distributor login.
 */
@Composable
fun FixedInsuranceChargeCard(
    modifier: Modifier = Modifier,
    testTag: String = "fixed_insurance_charge_card"
) {
    val palette = ClayTheme.colors
    val colorScheme = MaterialTheme.colorScheme
    val isHi = AppLocale.strings.langCode == "hi"

    ClayCard(
        elevation = 6.dp,
        highlighted = true,
        contentPadding = PaddingValues(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colorScheme.primary.copy(alpha = 0.14f))
                            .border(1.dp, colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = if (isHi) "निश्चित शुल्क लॉक" else "Fixed charge locked",
                            tint = colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (isHi) "निश्चित शुल्क (Fixed Charge)" else "Fixed Charge",
                            style = MaterialTheme.typography.titleSmall,
                            color = colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isHi) "बीमा नवीनीकरण शुल्क · अपरिवर्तनीय" else "Insurance Renewal Fee · Non-editable",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(colorScheme.primaryContainer)
                        .border(1.dp, colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("fixed_charge_amount_badge")
                ) {
                    Text(
                        text = "₹$FIXED_INSURANCE_RENEWAL_AMOUNT_INR",
                        style = MaterialTheme.typography.titleLarge,
                        color = colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .border(1.dp, colorScheme.outlineVariant.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = if (isHi) "सुरक्षित Razorpay भुगतान" else "Secure Razorpay payment",
                    tint = colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (isHi) {
                        "UPI, कार्ड या नेटबैंकिंग द्वारा Razorpay के माध्यम से सुरक्षित भुगतान"
                    } else {
                        "Secured by Razorpay · UPI, Cards & NetBanking"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Compact status pill for PAID / PENDING / FAILED using MaterialTheme.colorScheme tokens.
 */
@Composable
fun PaymentStatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val normalized = status.trim().uppercase().ifBlank { "PENDING" }
    val isPaid = normalized in setOf("PAID", "COMPLETED", "SUCCESS", "VERIFIED")
    val isFailed = normalized in setOf("FAILED", "CANCELLED", "DECLINED")

    val container = when {
        isPaid -> colorScheme.primaryContainer
        isFailed -> colorScheme.errorContainer
        else -> colorScheme.secondaryContainer
    }
    val content = when {
        isPaid -> colorScheme.onPrimaryContainer
        isFailed -> colorScheme.onErrorContainer
        else -> colorScheme.onSecondaryContainer
    }
    val border = when {
        isPaid -> colorScheme.primary.copy(alpha = 0.45f)
        isFailed -> colorScheme.error.copy(alpha = 0.45f)
        else -> colorScheme.outline.copy(alpha = 0.45f)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(container)
            .border(1.dp, border, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = normalized,
            style = MaterialTheme.typography.labelSmall,
            color = content,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

/**
 * Unified Frosted Glass Razorpay Payment Status Dialog rendered at app root so both
 * Guest Mode and Authenticated Dealer/Distributor flows get identical crisp modals
 * without losing underlying form state on failure or cancellation.
 */
@Composable
fun RazorpayPaymentStatusDialog(
    state: RazorpayUiState,
    baseUrl: String,
    authToken: String?,
    isSendingEmailPdf: Boolean,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    onSuccessDismissed: (RazorpayVerifiedReceipt) -> Unit,
    onSendEmailPdf: (orderId: Int, policyNumber: String, customerEmail: String, pdfUrl: String, pdfToken: String) -> Unit,
    onToast: (String) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    when (state) {
        RazorpayUiState.Idle,
        is RazorpayUiState.ReadyToLaunch,
        is RazorpayUiState.AwaitingCheckout -> Unit

        is RazorpayUiState.CreatingOrder -> {
            FrostedModalDialog(
                onDismissRequest = {},
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                maxWidth = 360.dp,
                testTag = "razorpay_creating_order_dialog"
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator(
                        color = colorScheme.primary,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(38.dp)
                    )
                    Text(
                        text = if (isHi) "Razorpay चेकआउट तैयार हो रहा है..." else "Preparing Razorpay Checkout...",
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (isHi) "निश्चित बीमा नवीनीकरण शुल्क ₹$FIXED_INSURANCE_RENEWAL_AMOUNT_INR" else "Fixed Insurance Renewal Charge ₹$FIXED_INSURANCE_RENEWAL_AMOUNT_INR",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        is RazorpayUiState.Verifying -> {
            FrostedModalDialog(
                onDismissRequest = {},
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                maxWidth = 380.dp,
                testTag = "razorpay_verifying_dialog"
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator(
                        color = colorScheme.primary,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(38.dp)
                    )
                    Text(
                        text = if (isHi) "भुगतान सत्यापित किया जा रहा है..." else "Verifying Payment...",
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    if (state.paymentId.isNotBlank()) {
                        Text(
                            text = state.paymentId,
                            style = MonoCodeStyle,
                            color = colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                    }
                    Text(
                        text = if (isHi) "कृपया प्रतीक्षा करें, सर्वर से रसीद कन्फर्म हो रही है।" else "Please wait while we verify your payment signature with the server.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        is RazorpayUiState.Error -> {
            FrostedModalDialog(
                onDismissRequest = onDismiss,
                maxWidth = 420.dp,
                testTag = "razorpay_error_dialog"
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(colorScheme.errorContainer)
                            .border(1.dp, colorScheme.error.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = if (isHi) "भुगतान त्रुटि" else "Payment failed",
                            tint = colorScheme.onErrorContainer,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    PaymentStatusBadge(status = state.statusBadge)

                    Text(
                        text = if (isHi) "भुगतान पूरा नहीं हो सका" else "Payment Not Completed",
                        style = MaterialTheme.typography.titleLarge,
                        color = colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 180.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .border(1.dp, colorScheme.outlineVariant.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp)
                    ) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurface,
                            textAlign = TextAlign.Start,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("razorpay_error_message_text")
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    if (state.canRetry) {
                        ClayPrimaryButton(
                            text = if (isHi) "भुगतान पुनः प्रयास करें (₹$FIXED_INSURANCE_RENEWAL_AMOUNT_INR)" else "Retry Payment (₹$FIXED_INSURANCE_RENEWAL_AMOUNT_INR)",
                            icon = Icons.Rounded.Refresh,
                            onClick = onRetry,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "razorpay_retry_payment_button"
                        )
                    }

                    ClaySecondaryButton(
                        text = if (isHi) "विवरण पर वापस जाएं" else "Back to Form",
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "razorpay_error_dismiss_button"
                    )
                }
            }
        }

        is RazorpayUiState.AlreadyActiveInsurance -> {
            FrostedModalDialog(
                onDismissRequest = onDismiss,
                maxWidth = 420.dp,
                testTag = "razorpay_already_active_dialog"
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(colorScheme.primaryContainer)
                            .border(1.dp, colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = if (isHi) "बीमा पहले से सक्रिय है" else "Already Active Insurance",
                            tint = colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Text(
                        text = if (isHi) "बीमा पहले से सक्रिय है" else "Already Active Insurance",
                        style = MaterialTheme.typography.titleLarge,
                        color = colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("already_active_insurance_title")
                    )

                    Text(
                        text = if (isHi) {
                            "इस ग्राहक की बीमा पॉलिसी पहले से 1 वर्ष के लिए सक्रिय है। बिक्री की तारीख से 1 वर्ष पूरा होने के बाद ही नवीनीकरण किया जा सकता है।"
                        } else {
                            "This customer's insurance policy is already active for 1 year. Renewal can only be punched once 1 year is completed from the sale date."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("already_active_insurance_message")
                    )

                    val hasPolicyMeta = state.customerName.isNotBlank() ||
                        state.policyNumber.isNotBlank() ||
                        state.validUntil.isNotBlank() ||
                        state.eligibleDate.isNotBlank()

                    if (hasPolicyMeta) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                .border(1.dp, colorScheme.outlineVariant.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (state.customerName.isNotBlank()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (isHi) "ग्राहक" else "Customer",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = state.customerName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            if (state.policyNumber.isNotBlank()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (isHi) "पॉलिसी नंबर" else "Policy Number",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = state.policyNumber,
                                        style = MonoCodeStyle,
                                        color = colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            if (state.validUntil.isNotBlank()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (isHi) "मान्य तिथि तक" else "Valid Until",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = state.validUntil,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.testTag("already_active_valid_until")
                                    )
                                }
                            }
                            if (state.eligibleDate.isNotBlank() && state.eligibleDate != state.validUntil) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (isHi) "नवीनीकरण पात्र तिथि" else "Renewal Eligible On",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = state.eligibleDate,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.testTag("already_active_eligible_date")
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    ClayPrimaryButton(
                        text = if (isHi) "ठीक है" else "OK",
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "already_active_insurance_ok_button"
                    )
                }
            }
        }

        is RazorpayUiState.Success -> {
            val receipt = state.receipt
            val pdfUrl = ApiConfig.insurancePdfUrl(receipt.pdfUrl, receipt.pdfToken, baseUrl)
            FrostedModalDialog(
                onDismissRequest = { onSuccessDismissed(receipt) },
                maxWidth = 440.dp,
                testTag = "razorpay_success_dialog"
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(colorScheme.primaryContainer)
                            .border(1.dp, colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = if (isHi) "भुगतान सफल" else "Payment verified",
                            tint = colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    PaymentStatusBadge(status = receipt.paymentStatus)

                    Text(
                        text = if (isHi) "बीमा नवीनीकरण सफल!" else "Insurance Renewed!",
                        style = MaterialTheme.typography.titleLarge,
                        color = colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    // Receipt Summary Box with Razorpay Payment ID
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .border(1.dp, colorScheme.outlineVariant.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isHi) "Razorpay भुगतान आईडी" else "Razorpay Payment ID",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = receipt.razorpayPaymentId,
                                    style = MonoCodeStyle,
                                    color = colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("razorpay_receipt_payment_id")
                                )
                            }
                            IconButton(
                                onClick = {
                                    runCatching {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        cm?.setPrimaryClip(ClipData.newPlainText("Payment ID", receipt.razorpayPaymentId))
                                        onToast(s.copied)
                                    }
                                },
                                modifier = Modifier.testTag("razorpay_copy_payment_id")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = if (isHi) "भुगतान आईडी कॉपी करें" else "Copy Payment ID",
                                    tint = colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isHi) "भुगतान राशि" else "Amount Paid",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "₹${receipt.amountInr}",
                                style = MaterialTheme.typography.titleSmall,
                                color = colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (receipt.policyNumber.isNotBlank()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isHi) "पॉलिसी नंबर" else "Policy Number",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = receipt.policyNumber,
                                    style = MonoCodeStyle,
                                    color = colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (receipt.endDate.isNotBlank()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = s.validUntilPrefix,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = receipt.endDate,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    if (receipt.origin == RazorpayFlowOrigin.DEALER && PlatformUtils.isValidEmail(receipt.customerEmail)) {
                        ClayPrimaryButton(
                            text = if (isSendingEmailPdf) s.emailSending else s.emailPdf,
                            icon = Icons.Rounded.Email,
                            isLoading = isSendingEmailPdf,
                            enabled = !isSendingEmailPdf,
                            onClick = {
                                onSendEmailPdf(
                                    receipt.orderId ?: 0,
                                    receipt.policyNumber,
                                    receipt.customerEmail,
                                    pdfUrl,
                                    receipt.pdfToken
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "razorpay_receipt_email_pdf"
                        )
                    }

                    if (pdfUrl.isNotBlank()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ClaySecondaryButton(
                                text = s.downloadPdf,
                                icon = Icons.Rounded.Download,
                                onClick = {
                                    val fileTag = receipt.policyNumber.ifBlank { receipt.razorpayPaymentId }
                                    val ok = PlatformUtils.downloadFileToStorage(
                                        context = context,
                                        url = pdfUrl,
                                        fileName = "MagicLock_Policy_$fileTag.pdf",
                                        title = "Magic Lock Policy $fileTag",
                                        authToken = if (receipt.origin == RazorpayFlowOrigin.DEALER) authToken else null
                                    )
                                    onToast(if (ok) s.downloadPdf else s.loading)
                                },
                                modifier = Modifier.weight(1f),
                                testTag = "razorpay_receipt_download_pdf"
                            )
                            ClaySecondaryButton(
                                text = s.sharePdf,
                                icon = Icons.Rounded.Share,
                                onClick = {
                                    scope.launch {
                                        val fileTag = receipt.policyNumber.ifBlank { receipt.razorpayPaymentId }
                                        PlatformUtils.downloadAndSharePdf(
                                            context = context,
                                            pdfUrl = pdfUrl,
                                            fileName = "MagicLock_Policy_$fileTag.pdf",
                                            subject = "Magic Lock Renewed Policy $fileTag",
                                            authToken = if (receipt.origin == RazorpayFlowOrigin.DEALER) authToken else null,
                                            fallbackMessage = "Magic Lock Renewed Policy: ${receipt.policyNumber}\nPayment ID: ${receipt.razorpayPaymentId}\nAmount: ₹${receipt.amountInr}\nPDF: $pdfUrl"
                                        )
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                testTag = "razorpay_receipt_share_pdf"
                            )
                        }
                    }

                    ClayPrimaryButton(
                        text = if (isHi) "पूर्ण" else "Done",
                        onClick = { onSuccessDismissed(receipt) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "razorpay_receipt_done_button"
                    )
                }
            }
        }
    }
}
