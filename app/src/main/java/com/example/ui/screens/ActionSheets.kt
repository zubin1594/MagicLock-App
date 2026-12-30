package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.ui.components.IndianStateDropdown
import com.example.ui.theme.ClayCanvas
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarmBrass
import com.example.ui.theme.WarmBrassDark
import com.example.ui.theme.WhatsAppGreen
import com.example.util.INDIAN_STATES_AND_UTS
import com.example.util.PlatformUtils

enum class QuickAction {
    NEW_ORDER,
    NEW_SERVICE,
    RENEW_INSURANCE,
    EXTEND_WARRANTY
}

/**
 * Tactile Clay `+` Quick Action Menu:
 * New Order, New Service, Renew Insurance, Extend Warranty.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickActionSheet(
    onDismiss: () -> Unit,
    onSelect: (QuickAction) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ClayCanvas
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
                color = InkPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Choose a live workflow to launch",
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary
            )

            QuickActionTile(
                title = "New Order",
                subtitle = "Select product, verify customer KYC, record Cash/UPI",
                icon = Icons.Rounded.AddShoppingCart,
                badgeColor = RoyalNavy,
                testTag = "quick_action_new_order",
                onClick = { onSelect(QuickAction.NEW_ORDER) }
            )
            QuickActionTile(
                title = "New Service",
                subtitle = "Log installation or repair ticket via /services.php",
                icon = Icons.Rounded.Build,
                badgeColor = WarmBrassDark,
                testTag = "quick_action_new_service",
                onClick = { onSelect(QuickAction.NEW_SERVICE) }
            )
            QuickActionTile(
                title = "Renew Insurance",
                subtitle = "Renew New India Assurance policy & generate PDF",
                icon = Icons.Rounded.Shield,
                badgeColor = DeepTeal,
                testTag = "quick_action_renew_insurance",
                onClick = { onSelect(QuickAction.RENEW_INSURANCE) }
            )
            QuickActionTile(
                title = "Extend Warranty",
                subtitle = "Activate extended Magic Lock product warranty",
                icon = Icons.Rounded.VerifiedUser,
                badgeColor = SuccessGreen,
                testTag = "quick_action_extend_warranty",
                onClick = { onSelect(QuickAction.EXTEND_WARRANTY) }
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
                iconTint = Color.White,
                size = 44.dp
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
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
    }
}

/**
 * Dealer Insurance Renewal Bottom Sheet (/orders.php?action=renew).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RenewPolicySheet(
    orders: List<OrderItem>,
    preselected: OrderItem?,
    baseUrl: String,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onRenew: (orderId: Int, paymentMode: String, txnId: String, amount: Double, onDone: (RenewOrderResponse) -> Unit) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedOrder by remember(preselected, orders) { mutableStateOf(preselected ?: orders.firstOrNull()) }
    var paymentMode by remember { mutableStateOf("UPI") }
    var txnId by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("1499") }
    var result by remember { mutableStateOf<RenewOrderResponse?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ClayCanvas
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
                color = InkPrimary,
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
                        Text("Policy Renewed", style = MaterialTheme.typography.titleLarge, color = InkPrimary, fontWeight = FontWeight.Bold)
                        Text(done.policyNumber, style = MonoCodeStyle, color = DeepTeal)
                        if (done.endDate.isNotBlank()) {
                            Text("Valid until ${done.endDate}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (pdfUrl.isNotBlank()) {
                                ClayPrimaryButton(
                                    text = "Download PDF",
                                    icon = Icons.Rounded.PictureAsPdf,
                                    onClick = { PlatformUtils.openUrl(context, pdfUrl) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            ClaySecondaryButton(
                                text = "WhatsApp",
                                icon = Icons.Rounded.Share,
                                contentColor = WhatsAppGreen,
                                onClick = {
                                    PlatformUtils.openWhatsApp(
                                        context,
                                        selectedOrder?.customerPhone ?: ApiConfig.COMPANY_WHATSAPP,
                                        "Magic Lock Renewed Policy: ${done.policyNumber}\nValid Until: ${done.endDate}\nPDF: $pdfUrl"
                                    )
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
                    color = InkSecondary
                )
                ClaySecondaryButton(text = "Close", onClick = onDismiss, modifier = Modifier.fillMaxWidth())
            } else {
                Text("Select Order", style = MaterialTheme.typography.labelLarge, color = InkSecondary)
                orders.take(8).forEach { order ->
                    val isSel = selectedOrder?.id == order.id
                    ClayCard(
                        elevation = if (isSel) 10.dp else 4.dp,
                        contentPadding = PaddingValues(14.dp),
                        onClick = { selectedOrder = order },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(order.customerName, style = MaterialTheme.typography.titleSmall, color = InkPrimary, fontWeight = FontWeight.Bold)
                                Text("${order.orderNumber} · ${order.productName}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                            }
                            if (isSel) {
                                ClayIconBadge(icon = Icons.Rounded.CheckCircle, backgroundColor = RoyalNavy, size = 28.dp)
                            }
                        }
                    }
                }

                Text("Payment Mode", style = MaterialTheme.typography.labelLarge, color = InkSecondary)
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
                val valid = selectedOrder != null && parsedAmt > 0.0 && (paymentMode == "Cash" || txnId.trim().length >= 3)

                ClayPrimaryButton(
                    text = "Confirm Insurance Renewal",
                    isLoading = isLoading,
                    enabled = !isLoading && valid,
                    onClick = {
                        selectedOrder?.let { ord ->
                            onRenew(ord.id, paymentMode, txnId.trim(), parsedAmt) { res ->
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

/**
 * Live Service Ticket & Extend Warranty Bottom Sheet connected to /services.php.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceTicketSheet(
    isExtendWarranty: Boolean,
    defaultState: String,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        requestType: String,
        orderOrSerial: String,
        customerName: String,
        customerPhone: String,
        customerCity: String,
        customerState: String,
        issue: String,
        extensionYears: Int,
        onDone: () -> Unit
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var orderOrSerial by remember { mutableStateOf("") }
    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var customerCity by remember { mutableStateOf("") }
    var customerState by remember {
        mutableStateOf(defaultState.takeIf { it in INDIAN_STATES_AND_UTS } ?: "Maharashtra")
    }
    var issue by remember { mutableStateOf("") }
    var extensionYears by remember { mutableIntStateOf(1) }

    val phoneDigits = customerPhone.filter { it.isDigit() }
    val isValid = orderOrSerial.trim().length >= 3 &&
        customerName.trim().length >= 2 &&
        phoneDigits.length == 10 &&
        customerCity.trim().length >= 2 &&
        customerState in INDIAN_STATES_AND_UTS &&
        (isExtendWarranty || issue.trim().length >= 4)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ClayCanvas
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
                text = if (isExtendWarranty) "Extend Warranty" else "New Service Request",
                style = MaterialTheme.typography.headlineMedium,
                color = InkPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Submits directly to Magic Lock /services.php",
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary
            )

            ClayTextField(
                value = orderOrSerial,
                onValueChange = { orderOrSerial = it },
                label = "Order Number or Lock Serial *",
                placeholder = "e.g. ORD-8492 or ML-SERIAL-01",
                testTag = "service_ref_input"
            )
            ClayTextField(
                value = customerName,
                onValueChange = { customerName = it },
                label = "Customer Name *",
                placeholder = "Full name",
                testTag = "service_name_input"
            )
            ClayTextField(
                value = customerPhone,
                onValueChange = { customerPhone = it.filter { c -> c.isDigit() }.take(10) },
                label = "Customer Mobile (10 digits) *",
                placeholder = "10-digit number",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                supportingText = "${phoneDigits.length}/10 digits",
                testTag = "service_phone_input"
            )
            ClayTextField(
                value = customerCity,
                onValueChange = { customerCity = it },
                label = "City *",
                placeholder = "City",
                testTag = "service_city_input"
            )
            IndianStateDropdown(
                label = "State / Union Territory *",
                selectedState = customerState,
                options = INDIAN_STATES_AND_UTS,
                onSelect = { customerState = it }
            )

            if (isExtendWarranty) {
                Text("Warranty Extension Duration", style = MaterialTheme.typography.labelLarge, color = InkSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(1, 2, 3).forEach { yr ->
                        ClayFilterChip(
                            label = "+$yr Year${if (yr > 1) "s" else ""}",
                            selected = extensionYears == yr,
                            onClick = { extensionYears = yr }
                        )
                    }
                }
            }

            ClayTextField(
                value = issue,
                onValueChange = { issue = it },
                label = if (isExtendWarranty) "Remarks (Optional)" else "Issue Description *",
                placeholder = if (isExtendWarranty) "Additional warranty notes" else "Describe lock issue or installation request",
                singleLine = false,
                maxLines = 3,
                testTag = "service_issue_input"
            )

            ClayPrimaryButton(
                text = if (isExtendWarranty) "Submit Warranty Extension" else "Submit Service Request",
                isLoading = isLoading,
                enabled = !isLoading && isValid,
                containerTop = if (isExtendWarranty) DeepTeal else RoyalNavy,
                containerBottom = if (isExtendWarranty) DeepTeal else RoyalNavy,
                onClick = {
                    onSubmit(
                        if (isExtendWarranty) "ExtendWarranty" else "Service",
                        orderOrSerial,
                        customerName,
                        phoneDigits,
                        customerCity,
                        customerState,
                        issue.ifBlank { "Extended warranty (+$extensionYears yr)" },
                        if (isExtendWarranty) extensionYears else 0,
                        onDismiss
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "submit_service_button"
            )
        }
    }
}
