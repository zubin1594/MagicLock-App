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
 * Distributor "Add Dealer" Frosted Glass Form (/auth.php?action=create_dealer)
 * State is auto-filled and locked/read-only to the logged-in Distributor's own State.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDealerSheet(
    distributorState: String,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onCreateDealer: (
        fullName: String,
        aadhaar: String,
        email: String,
        phone: String,
        pincode: String,
        district: String,
        state: String,
        onDone: (CreateDealerResponse) -> Unit
    ) -> Unit
) {
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val lockedState = distributorState.ifBlank { "Maharashtra" }
    var fullName by remember { mutableStateOf("") }
    var aadhaar by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var pincode by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var createdResult by remember { mutableStateOf<CreateDealerResponse?>(null) }

    val cleanEmail = email.trim()
    val emailValid = PlatformUtils.isValidEmail(cleanEmail)
    val aadhaarValid = aadhaar.length == 12 && aadhaar.all { it.isDigit() }
    val phoneValid = phone.length == 10 && phone.all { it.isDigit() }
    val pinValid = pincode.length == 6 && pincode.all { it.isDigit() }
    val formValid = fullName.trim().length >= 2 &&
        aadhaarValid &&
        emailValid &&
        phoneValid &&
        pinValid &&
        district.trim().length >= 2 &&
        lockedState.isNotBlank()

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = s.addDealerSheetTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = palette.inkPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = s.addDealerSheetSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary
            )

            val created = createdResult
            if (created != null) {
                ClayCard(elevation = 8.dp, contentPadding = PaddingValues(18.dp)) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ClayIconBadge(
                            icon = Icons.Rounded.CheckCircle,
                            backgroundColor = FieryOrange,
                            iconTint = Color.White,
                            size = 52.dp
                        )
                        Text(
                            text = created.dealer?.fullName?.ifBlank { fullName.trim() } ?: fullName.trim(),
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.inkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        val code = created.dealer?.userCode.orEmpty()
                        if (code.isNotBlank()) {
                            Text(
                                text = code,
                                style = MonoCodeStyle,
                                color = palette.accentPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = s.dealerCreatedEmailNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                        ClayPrimaryButton(
                            text = s.close,
                            onClick = onDismiss,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "add_dealer_done_close"
                        )
                    }
                }
            } else {
                ClayTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = s.fullNameLabel,
                    placeholder = "Rajesh Sharma",
                    testTag = "add_dealer_name_input"
                )
                ClayTextField(
                    value = aadhaar,
                    onValueChange = { aadhaar = it.filter(Char::isDigit).take(12) },
                    label = s.aadhaarLabel,
                    placeholder = s.aadhaarHint,
                    isError = aadhaar.isNotEmpty() && !aadhaarValid,
                    supportingText = if (aadhaar.isNotEmpty() && !aadhaarValid) "${aadhaar.length}/12" else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    testTag = "add_dealer_aadhaar_input"
                )
                ClayTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "${s.emailLabel} *",
                    placeholder = "dealer@example.com",
                    isError = email.isNotEmpty() && !emailValid,
                    supportingText = if (email.isNotEmpty() && !emailValid) s.validEmailError else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    testTag = "add_dealer_email_input"
                )
                ClayTextField(
                    value = phone,
                    onValueChange = { phone = it.filter(Char::isDigit).take(10) },
                    label = s.phone10Label,
                    placeholder = "9876543210",
                    isError = phone.isNotEmpty() && !phoneValid,
                    supportingText = if (phone.isNotEmpty() && !phoneValid) "${phone.length}/10" else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    testTag = "add_dealer_phone_input"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ClayTextField(
                        value = pincode,
                        onValueChange = { pincode = it.filter(Char::isDigit).take(6) },
                        label = s.pincodeLabel,
                        placeholder = "400001",
                        isError = pincode.isNotEmpty() && !pinValid,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.9f),
                        testTag = "add_dealer_pincode_input"
                    )
                    ClayTextField(
                        value = district,
                        onValueChange = { district = it },
                        label = s.districtLabel,
                        placeholder = "Mumbai",
                        modifier = Modifier.weight(1.1f),
                        testTag = "add_dealer_district_input"
                    )
                }

                // State locked strictly to the logged-in Distributor's own State
                ClayTextField(
                    value = lockedState,
                    onValueChange = {},
                    label = s.stateLockedLabel,
                    enabled = false,
                    readOnly = true,
                    supportingText = s.stateLockedHint,
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = s.stateLockedLabel,
                            tint = palette.accentPrimary
                        )
                    },
                    testTag = "add_dealer_state_locked_input"
                )

                Text(
                    text = s.dealerCreatedEmailNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.inkMuted
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ClaySecondaryButton(
                        text = s.cancel,
                        onClick = onDismiss,
                        modifier = Modifier.weight(0.85f),
                        testTag = "add_dealer_cancel_button"
                    )
                    ClayPrimaryButton(
                        text = s.createDealerSubmit,
                        icon = Icons.Rounded.PersonAdd,
                        isLoading = isLoading,
                        enabled = !isLoading && formValid,
                        onClick = {
                            onCreateDealer(
                                fullName.trim(),
                                aadhaar,
                                cleanEmail,
                                phone,
                                pincode,
                                district.trim(),
                                lockedState
                            ) { res ->
                                createdResult = res
                            }
                        },
                        modifier = Modifier.weight(1.45f),
                        testTag = "add_dealer_submit_button"
                    )
                }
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
                                if (order.policyNumber.isNotBlank()) {
                                    Text(order.policyNumber, style = MonoCodeStyle, color = palette.accentPrimary)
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

                val valid = selectedOrder != null && isEmailValid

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
            }
        }
    }
}
