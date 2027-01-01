package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.api.ApiConfig
import com.example.data.api.OrderItem
import com.example.data.api.RenewOrderResponse
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayFilterChip
import com.example.ui.components.ClayIconBadge
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.ClaySecondaryButton
import com.example.ui.components.ClayTextField
import com.example.ui.components.FrostedModalDefaults
import com.example.ui.theme.AccentDarkYellow
import com.example.ui.theme.AccentLime
import com.example.ui.theme.AccentNeon
import com.example.ui.theme.AccentOnGradient
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.SuccessGreen
import com.example.util.PlatformUtils
import kotlinx.coroutines.launch

/**
 * Clean 2-Option Quick Action Menu:
 * Strictly ONLY New Order and Renew Insurance (Extend Warranty & New Service removed).
 */
enum class QuickAction {
    NEW_ORDER,
    RENEW_INSURANCE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickActionSheet(
    onDismiss: () -> Unit,
    onSelect: (QuickAction) -> Unit
) {
    val palette = ClayTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = FrostedModalDefaults.SheetShape,
        containerColor = FrostedModalDefaults.surfaceColor(palette.isDark),
        contentColor = palette.inkPrimary,
        scrimColor = FrostedModalDefaults.ScrimColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Quick Actions",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.inkPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Start a live Magic Lock order or insurance renewal",
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary
            )

            QuickActionTile(
                title = "New Order",
                subtitle = "Full-screen product catalog, KYC verification, Email PDF & Cash/UPI billing",
                icon = Icons.Rounded.AddShoppingCart,
                badgeColor = AccentNeon,
                testTag = "quick_action_new_order",
                onClick = { onSelect(QuickAction.NEW_ORDER) }
            )
            QuickActionTile(
                title = "Renew Insurance",
                subtitle = "Renew New India Assurance policy & email/download PDF",
                icon = Icons.Rounded.Shield,
                badgeColor = AccentLime,
                testTag = "quick_action_renew_insurance",
                onClick = { onSelect(QuickAction.RENEW_INSURANCE) }
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    val palette = ClayTheme.colors
    ClayCard(
        elevation = 8.dp,
        contentPadding = PaddingValues(16.dp),
        onClick = onClick,
        testTag = testTag,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            ClayIconBadge(
                icon = icon,
                backgroundColor = badgeColor,
                iconTint = AccentOnGradient,
                size = 46.dp
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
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
    }
}

/**
 * Dealer Insurance Renewal Sheet (/orders.php?action=renew) with compulsory Customer Email,
 * automated Email PDF delivery, Download PDF & clean system Share PDF.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RenewPolicySheet(
    orders: List<OrderItem>,
    preselected: OrderItem?,
    baseUrl: String,
    authToken: String?,
    isLoading: Boolean,
    isSendingEmailPdf: Boolean = false,
    onDismiss: () -> Unit,
    onToast: (String) -> Unit,
    onSendEmailPdf: (orderId: Int, policyNumber: String, customerEmail: String, pdfUrl: String, pdfToken: String) -> Unit,
    onRenew: (
        orderId: Int,
        paymentMode: String,
        txnId: String,
        amount: Double,
        customerEmail: String,
        onDone: (RenewOrderResponse) -> Unit
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = ClayTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedOrder by remember(preselected, orders) { mutableStateOf(preselected ?: orders.firstOrNull()) }
    var customerEmail by remember(preselected, orders) {
        mutableStateOf((preselected ?: orders.firstOrNull())?.customerEmail.orEmpty())
    }
    var paymentMode by remember { mutableStateOf("UPI") }
    var txnId by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("1499") }
    var result by remember { mutableStateOf<RenewOrderResponse?>(null) }

    val cleanEmail = customerEmail.trim()
    val isEmailValid = PlatformUtils.isValidEmail(cleanEmail)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = FrostedModalDefaults.SheetShape,
        containerColor = FrostedModalDefaults.surfaceColor(palette.isDark),
        contentColor = palette.inkPrimary,
        scrimColor = FrostedModalDefaults.ScrimColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Renew Insurance Policy",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.inkPrimary,
                fontWeight = FontWeight.Bold
            )

            val done = result
            if (done != null) {
                val pdfUrl = ApiConfig.insurancePdfUrl(done.pdfUrl, done.pdfToken, baseUrl)
                ClayCard(elevation = 8.dp, contentPadding = PaddingValues(18.dp)) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ClayIconBadge(icon = Icons.Rounded.CheckCircle, backgroundColor = SuccessGreen, size = 52.dp)
                        Text("Policy Renewed", style = MaterialTheme.typography.titleLarge, color = palette.inkPrimary, fontWeight = FontWeight.Bold)
                        Text(done.policyNumber, style = MonoCodeStyle, color = palette.accentPrimary)
                        if (done.endDate.isNotBlank()) {
                            Text("Valid until ${done.endDate}", style = MaterialTheme.typography.bodySmall, color = palette.inkSecondary)
                        }
                        Text(
                            text = "Renewal PDF emailed to $cleanEmail",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.accentPrimary,
                            fontWeight = FontWeight.SemiBold
                        )

                        ClayPrimaryButton(
                            text = if (isSendingEmailPdf) "Emailing PDF..." else "Email PDF",
                            icon = Icons.Rounded.Email,
                            isLoading = isSendingEmailPdf,
                            enabled = !isSendingEmailPdf,
                            onClick = {
                                onSendEmailPdf(
                                    selectedOrder?.id ?: 0,
                                    done.policyNumber,
                                    cleanEmail,
                                    pdfUrl,
                                    done.pdfToken
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "renew_success_email_pdf"
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (pdfUrl.isNotBlank()) {
                                ClaySecondaryButton(
                                    text = "Download PDF",
                                    icon = Icons.Rounded.Download,
                                    onClick = {
                                        val ok = PlatformUtils.downloadFileToStorage(
                                            context = context,
                                            url = pdfUrl,
                                            fileName = "MagicLock_Policy_${done.policyNumber}.pdf",
                                            title = "Magic Lock Policy ${done.policyNumber}",
                                            authToken = authToken
                                        )
                                        onToast(if (ok) "Downloading policy PDF..." else "Opening policy PDF...")
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            ClaySecondaryButton(
                                text = "Share PDF",
                                icon = Icons.Rounded.Share,
                                onClick = {
                                    scope.launch {
                                        PlatformUtils.downloadAndSharePdf(
                                            context = context,
                                            pdfUrl = pdfUrl,
                                            fileName = "MagicLock_Policy_${done.policyNumber}.pdf",
                                            subject = "Magic Lock Renewed Policy ${done.policyNumber}",
                                            authToken = authToken,
                                            fallbackMessage = "Magic Lock Renewed Policy: ${done.policyNumber}\nValid Until: ${done.endDate}\nPDF: $pdfUrl"
                                        )
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        ClaySecondaryButton(text = "Close", onClick = onDismiss, modifier = Modifier.fillMaxWidth())
                    }
                }
            } else if (orders.isEmpty()) {
                Text(
                    text = "No existing orders available for renewal. Punch an order first.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary
                )
                ClaySecondaryButton(text = "Close", onClick = onDismiss, modifier = Modifier.fillMaxWidth())
            } else {
                Text("Select Order", style = MaterialTheme.typography.labelLarge, color = palette.inkSecondary)
                orders.take(8).forEach { order ->
                    val isSel = selectedOrder?.id == order.id
                    ClayCard(
                        elevation = if (isSel) 10.dp else 4.dp,
                        contentPadding = PaddingValues(14.dp),
                        highlighted = isSel,
                        onClick = {
                            selectedOrder = order
                            if (order.customerEmail.isNotBlank()) {
                                customerEmail = order.customerEmail
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(order.customerName, style = MaterialTheme.typography.titleSmall, color = palette.inkPrimary, fontWeight = FontWeight.Bold)
                                Text("#${PlatformUtils.shortNumericOrderId(order.orderNumber, order.id)} · ${order.productName}", style = MaterialTheme.typography.bodySmall, color = palette.inkSecondary)
                            }
                            if (isSel) {
                                ClayIconBadge(
                                    icon = Icons.Rounded.CheckCircle,
                                    backgroundColor = AccentLime,
                                    iconTint = AccentOnGradient,
                                    size = 28.dp
                                )
                            }
                        }
                    }
                }

                ClayTextField(
                    value = customerEmail,
                    onValueChange = { customerEmail = it },
                    label = "Customer Email (For Policy PDF) *",
                    placeholder = "customer@example.com",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    isError = customerEmail.isNotEmpty() && !isEmailValid,
                    supportingText = if (customerEmail.isNotEmpty() && !isEmailValid) {
                        "Enter a valid email address"
                    } else {
                        "Required — renewed insurance PDF will be emailed here"
                    },
                    testTag = "renew_email_input"
                )

                Text("Payment Mode", style = MaterialTheme.typography.labelLarge, color = palette.inkSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ClayFilterChip(label = "UPI", selected = paymentMode == "UPI", onClick = { paymentMode = "UPI" })
                    ClayFilterChip(label = "Cash", selected = paymentMode == "Cash", onClick = { paymentMode = "Cash" })
                }

                ClayTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = "Renewal Amount (₹) *",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    testTag = "renew_amount_input"
                )

                ClayTextField(
                    value = txnId,
                    onValueChange = { txnId = it },
                    label = if (paymentMode == "UPI") "UPI Transaction ID *" else "Receipt Reference (Optional)",
                    placeholder = "UTR / Receipt reference",
                    testTag = "renew_txn_input"
                )

                val parsedAmt = amountText.toDoubleOrNull() ?: 0.0
                val valid = selectedOrder != null && isEmailValid && parsedAmt > 0.0 &&
                    (paymentMode == "Cash" || txnId.trim().length >= 3)

                ClayPrimaryButton(
                    text = "Confirm Insurance Renewal",
                    isLoading = isLoading,
                    enabled = !isLoading && valid,
                    onClick = {
                        selectedOrder?.let { ord ->
                            onRenew(ord.id, paymentMode, txnId.trim(), parsedAmt, cleanEmail) { res ->
                                result = res
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "confirm_renew_button"
                )
            }
        }
    }
}
