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
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.api.ApiConfig
import com.example.data.api.CreateDealerResponse
import com.example.data.api.OrderItem
import com.example.data.api.RenewOrderResponse
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayFilterChip
import com.example.ui.components.ClayIconBadge
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.ClaySecondaryButton
import com.example.ui.components.ClayTextField
import com.example.ui.components.FixedInsuranceChargeCard
import com.example.ui.components.FrostedModalDefaults
import com.example.ui.i18n.AppLocale
import com.example.ui.state.FIXED_INSURANCE_RENEWAL_AMOUNT_INR
import com.example.ui.theme.AccentDarkYellow
import com.example.ui.theme.AccentLime
import com.example.ui.theme.AccentNeon
import com.example.ui.theme.AccentOnGradient
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.FieryCrimson
import com.example.ui.theme.FieryOrange
import com.example.ui.theme.MonoCodeStyle
import com.example.util.PlatformUtils
import kotlinx.coroutines.launch

enum class QuickAction {
    NEW_ORDER,
    RENEW_INSURANCE,
    ADD_DEALER
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickActionSheet(
    isDistributor: Boolean = false,
    onDismiss: () -> Unit,
    onSelect: (QuickAction) -> Unit
) {
    val palette = ClayTheme.colors
    val s = AppLocale.strings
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
                text = s.quickActionsTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = palette.inkPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = s.quickActionsSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary
            )

            QuickActionTile(
                title = s.quickActionNewOrder,
                subtitle = s.quickActionNewOrderSub,
                icon = Icons.Rounded.AddShoppingCart,
                badgeColor = AccentNeon,
                testTag = "quick_action_new_order",
                onClick = { onSelect(QuickAction.NEW_ORDER) }
            )
            QuickActionTile(
                title = s.quickActionRenewInsurance,
                subtitle = s.quickActionRenewInsuranceSub,
                icon = Icons.Rounded.Shield,
                badgeColor = AccentLime,
                testTag = "quick_action_renew_insurance",
                onClick = { onSelect(QuickAction.RENEW_INSURANCE) }
            )
            if (isDistributor) {
                QuickActionTile(
                    title = s.quickActionAddDealer,
                    subtitle = s.quickActionAddDealerSub,
                    icon = Icons.Rounded.PersonAdd,
                    badgeColor = AccentDarkYellow,
                    testTag = "quick_action_add_dealer",
                    onClick = { onSelect(QuickAction.ADD_DEALER) }
                )
            }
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
 * Dealer & Distributor Insurance Renewal Sheet with compulsory Customer Email,
 * strictly read-only Fixed Charge ₹149 card, and official Razorpay Checkout.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RenewPolicySheet(
    orders: List<OrderItem>,
    preselected: OrderItem?,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onContinueToPay: (order: OrderItem, customerEmail: String) -> Unit
) {
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedOrder by remember(preselected, orders) { mutableStateOf(preselected ?: orders.firstOrNull()) }
    var customerEmail by remember(preselected, orders) {
        mutableStateOf((preselected ?: orders.firstOrNull())?.customerEmail.orEmpty())
    }

    val cleanEmail = customerEmail.trim()
    val isEmailValid = PlatformUtils.isValidEmail(cleanEmail)
    val selectedEligibility = remember(selectedOrder) {
        selectedOrder?.let { com.example.ui.state.InsuranceEligibilityChecker.evaluate(it) }
    }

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
                text = s.renewPolicyTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = palette.inkPrimary,
                fontWeight = FontWeight.Bold
            )

            if (orders.isEmpty()) {
                Text(
                    text = s.noOrdersToRenew,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary
                )
                ClaySecondaryButton(text = s.close, onClick = onDismiss, modifier = Modifier.fillMaxWidth())
            } else {
                Text(s.selectOrderLabel, style = MaterialTheme.typography.labelLarge, color = palette.inkSecondary)
                orders.take(8).forEach { order ->
                    val isSel = selectedOrder?.id == order.id
                    val elig = remember(order.id, order.orderDate, order.startDate, order.endDate) {
                        com.example.ui.state.InsuranceEligibilityChecker.evaluate(order)
                    }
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
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(order.customerName, style = MaterialTheme.typography.titleSmall, color = palette.inkPrimary, fontWeight = FontWeight.Bold)
                                Text("#${PlatformUtils.shortNumericOrderId(order.orderNumber, order.id)} · ${order.productName}", style = MaterialTheme.typography.bodySmall, color = palette.inkSecondary)
                                if (order.policyNumber.isNotBlank()) {
                                    Text(order.policyNumber, style = MonoCodeStyle, color = palette.accentPrimary)
                                }
                                if (!elig.isEligible) {
                                    val validSuffix = elig.validUntilDisplay.takeIf { it.isNotBlank() }?.let { " · Valid until $it" }.orEmpty()
                                    Text(
                                        text = if (isHi) "पहले से सक्रिय (1 वर्ष)$validSuffix" else "Already Active (1 Yr)$validSuffix",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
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

                if (selectedEligibility != null && !selectedEligibility.isEligible) {
                    ClayCard(
                        elevation = 4.dp,
                        highlighted = true,
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("renew_already_active_banner")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (isHi) "बीमा पहले से सक्रिय है" else "Already Active Insurance",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.accentPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isHi) {
                                    "इस ग्राहक की बीमा पॉलिसी पहले से 1 वर्ष के लिए सक्रिय है। बिक्री की तारीख से 1 वर्ष पूरा होने के बाद ही नवीनीकरण किया जा सकता है।"
                                } else {
                                    "This customer's insurance policy is already active for 1 year. Renewal can only be punched once 1 year is completed from the sale date."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkSecondary
                            )
                            val dateLine = buildString {
                                if (selectedEligibility.validUntilDisplay.isNotBlank()) {
                                    append(if (isHi) "मान्य तिथि: ${selectedEligibility.validUntilDisplay}" else "Valid Until: ${selectedEligibility.validUntilDisplay}")
                                }
                                if (selectedEligibility.eligibleDateDisplay.isNotBlank() &&
                                    selectedEligibility.eligibleDateDisplay != selectedEligibility.validUntilDisplay
                                ) {
                                    if (isNotEmpty()) append("  ·  ")
                                    append(if (isHi) "नवीनीकरण पात्र: ${selectedEligibility.eligibleDateDisplay}" else "Eligible On: ${selectedEligibility.eligibleDateDisplay}")
                                }
                            }
                            if (dateLine.isNotBlank()) {
                                Text(
                                    text = dateLine,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.inkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                } else {
                    ClayTextField(
                        value = customerEmail,
                        onValueChange = { customerEmail = it },
                        label = s.customerEmailForPdfLabel,
                        placeholder = "customer@example.com",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        isError = customerEmail.isNotEmpty() && !isEmailValid,
                        supportingText = if (customerEmail.isNotEmpty() && !isEmailValid) {
                            s.validEmailError
                        } else {
                            s.requiredRenewalEmailHint
                        },
                        testTag = "renew_email_input"
                    )

                    // Strictly non-editable / read-only Fixed Charge ₹149 card
                    FixedInsuranceChargeCard(testTag = "dealer_fixed_charge_card")
                }

                val isEligibleToRenew = selectedEligibility?.isEligible != false
                val valid = selectedOrder != null && isEmailValid && isEligibleToRenew

                if (isEligibleToRenew) {
                    ClayPrimaryButton(
                        text = if (isHi) {
                            "भुगतान जारी रखें (₹$FIXED_INSURANCE_RENEWAL_AMOUNT_INR)"
                        } else {
                            "Continue to Pay (₹$FIXED_INSURANCE_RENEWAL_AMOUNT_INR)"
                        },
                        icon = Icons.Rounded.Lock,
                        isLoading = isLoading,
                        enabled = !isLoading && valid,
                        onClick = {
                            selectedOrder?.let { ord ->
                                onContinueToPay(ord, cleanEmail)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "dealer_renew_pay_149_button"
                    )
                } else {
                    ClaySecondaryButton(
                        text = if (isHi) "ठीक है" else "OK",
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "dealer_renew_already_active_close_button"
                    )
                }
            }
        }
    }
}
