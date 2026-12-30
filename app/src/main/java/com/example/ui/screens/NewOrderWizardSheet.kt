package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.api.ApiConfig
import com.example.data.api.CreateOrderResponse
import com.example.data.api.ProductItem
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayEmptyStateCard
import com.example.ui.components.ClayFilterChip
import com.example.ui.components.ClayIconBadge
import com.example.ui.components.ClayInputShape
import com.example.ui.components.ClayPillShape
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.ClaySecondaryButton
import com.example.ui.components.ClayTextField
import com.example.ui.components.IndianStateDropdown
import com.example.ui.theme.ClayCanvas
import com.example.ui.theme.ClayInputSurface
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SoftBlueTint
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WhatsAppGreen
import com.example.util.INDIAN_STATES_AND_UTS
import com.example.util.PlatformUtils

/**
 * 4-Step New Order Wizard with STRICT KYC Validation & Cash/UPI-Only Payment:
 * - Step 1: Live product selector (/products.php) + quantity
 * - Step 2 (KYC): Name (compulsory), Phone (10 digits), Aadhaar (12 digits),
 *   Email (optional, must contain '@' if filled), Address, City, 6-digit PIN, Indian States & UTs dropdown.
 *   "Continue" is strictly blocked until valid.
 * - Step 3 (Payment): ONLY Cash and UPI + editable Custom Amount (₹) field.
 * - Step 4: Summary -> Punch Order + background GPS ping + PDF/WhatsApp confirmation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewOrderWizardSheet(
    products: List<ProductItem>,
    defaultState: String,
    baseUrl: String,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onRefreshProducts: () -> Unit,
    onCreateOrder: (
        product: ProductItem,
        qty: Int,
        amountCharged: Double,
        name: String,
        phone: String,
        email: String,
        address: String,
        city: String,
        pin: String,
        state: String,
        aadhaar: String,
        paymentMode: String,
        paymentStatus: String,
        paymentRef: String,
        serialNumber: String,
        notes: String,
        onComplete: (CreateOrderResponse) -> Unit
    ) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var step by remember { mutableIntStateOf(1) }
    var selectedProduct by remember(products) { mutableStateOf(products.firstOrNull()) }
    var quantity by remember { mutableIntStateOf(1) }

    // Step 2 KYC state
    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var customerAadhaar by remember { mutableStateOf("") }
    var customerEmail by remember { mutableStateOf("") }
    var customerAddress by remember { mutableStateOf("") }
    var customerCity by remember { mutableStateOf("") }
    var customerPin by remember { mutableStateOf("") }
    var customerState by remember {
        mutableStateOf(defaultState.takeIf { it in INDIAN_STATES_AND_UTS } ?: "Maharashtra")
    }

    // Step 3 Payment state (ONLY Cash and UPI + editable Custom Amount ₹)
    var paymentMode by remember { mutableStateOf("UPI") }
    var paymentStatus by remember { mutableStateOf("Paid") }
    var customAmountText by remember { mutableStateOf("") }
    var paymentRef by remember { mutableStateOf("") }
    var serialNumber by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    var createdResult by remember { mutableStateOf<CreateOrderResponse?>(null) }

    // Strict KYC validation
    val phoneDigits = customerPhone.filter { it.isDigit() }
    val aadhaarDigits = customerAadhaar.filter { it.isDigit() }
    val pinDigits = customerPin.filter { it.isDigit() }
    val emailTrimmed = customerEmail.trim()

    val isNameValid = customerName.trim().length >= 2
    val isPhoneValid = phoneDigits.length == 10
    val isAadhaarValid = aadhaarDigits.length == 12
    val isEmailValid = emailTrimmed.isEmpty() || (emailTrimmed.contains("@") && emailTrimmed.indexOf("@") > 0 && emailTrimmed.indexOf("@") < emailTrimmed.lastIndex)
    val isAddressValid = customerAddress.trim().length >= 4
    val isCityValid = customerCity.trim().length >= 2
    val isPinValid = pinDigits.length == 6
    val isStateValid = customerState in INDIAN_STATES_AND_UTS

    val isKycStepValid = isNameValid && isPhoneValid && isAadhaarValid && isEmailValid &&
        isAddressValid && isCityValid && isPinValid && isStateValid

    val computedDefaultTotal = (selectedProduct?.price ?: 0.0) * quantity
    val parsedCustomAmount = customAmountText.toDoubleOrNull()
    val effectiveAmount = parsedCustomAmount ?: computedDefaultTotal
    val isPaymentStepValid = (paymentMode == "Cash" || paymentMode == "UPI") && effectiveAmount > 0.0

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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (createdResult != null) "Order Confirmed" else "New Customer Order",
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    if (createdResult == null) {
                        Text(
                            text = when (step) {
                                1 -> "Step 1 of 4 · Select Product"
                                2 -> "Step 2 of 4 · Customer KYC Verification"
                                3 -> "Step 3 of 4 · Payment (Cash / UPI)"
                                else -> "Step 4 of 4 · Review & Punch Order"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = DeepTeal,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close new order wizard",
                        tint = InkSecondary
                    )
                }
            }

            // Progress Pill Dots
            if (createdResult == null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (1..4).forEach { idx ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(ClayPillShape)
                                .background(if (idx <= step) RoyalNavy else ClayInputSurface)
                        )
                    }
                }
            }

            // Success Screen after Order Punch
            val done = createdResult
            if (done != null) {
                val pdfUrl = ApiConfig.insurancePdfUrl(done.pdfUrl, done.pdfToken, baseUrl)
                ClayCard(elevation = 10.dp, contentPadding = PaddingValues(20.dp)) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ClayIconBadge(
                            icon = Icons.Rounded.CheckCircle,
                            backgroundColor = SuccessGreen,
                            size = 56.dp
                        )
                        Text(
                            text = "Order Punched Successfully",
                            style = MaterialTheme.typography.titleLarge,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Order #${done.orderNumber}",
                            style = MonoCodeStyle,
                            color = RoyalNavy
                        )
                        if (done.policyNumber.isNotBlank()) {
                            Text(
                                text = "Insurance Policy: ${done.policyNumber}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DeepTeal,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (pdfUrl.isNotBlank()) {
                                ClayPrimaryButton(
                                    text = "Policy PDF",
                                    icon = Icons.Rounded.PictureAsPdf,
                                    onClick = { PlatformUtils.openUrl(context, pdfUrl) },
                                    modifier = Modifier.weight(1f),
                                    testTag = "order_success_pdf_button"
                                )
                            }
                            ClaySecondaryButton(
                                text = "WhatsApp",
                                icon = Icons.Rounded.Share,
                                contentColor = WhatsAppGreen,
                                onClick = {
                                    val msg = "Magic Lock Order Confirmed!\nOrder: ${done.orderNumber}\nPolicy: ${done.policyNumber}\nCustomer: $customerName\nAmount: ${PlatformUtils.formatInr(effectiveAmount)} ($paymentMode)" +
                                        if (pdfUrl.isNotBlank()) "\nPDF: $pdfUrl" else ""
                                    PlatformUtils.openWhatsApp(context, phoneDigits, msg)
                                },
                                modifier = Modifier.weight(1f),
                                testTag = "order_success_whatsapp_button"
                            )
                        }
                        ClaySecondaryButton(
                            text = "Done",
                            onClick = onDismiss,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                when (step) {
                    // STEP 1: LIVE PRODUCT SELECTOR
                    1 -> {
                        if (products.isEmpty()) {
                            ClayEmptyStateCard(
                                icon = Icons.Rounded.Inventory2,
                                title = "No live products loaded",
                                subtitle = "Tap below to fetch products from /products.php.",
                                actionText = "Reload Products",
                                onAction = onRefreshProducts
                            )
                        } else {
                            products.forEach { product ->
                                val isSelected = selectedProduct?.id == product.id
                                ClayCard(
                                    elevation = if (isSelected) 12.dp else 6.dp,
                                    contentPadding = PaddingValues(16.dp),
                                    onClick = {
                                        selectedProduct = product
                                        customAmountText = (product.price * quantity).toLong().toString()
                                    },
                                    testTag = "wizard_product_${product.id}",
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = product.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (isSelected) RoyalNavy else InkPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${product.sku} · ${product.category}",
                                                style = MonoCodeStyle,
                                                color = InkSecondary
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = "${PlatformUtils.formatInr(product.price)}  ·  ${product.warrantyMonths}m Warranty",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = DeepTeal,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) RoyalNavy else ClayInputSurface),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = "Selected",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Quantity Stepper
                            if (selectedProduct != null) {
                                ClayCard(elevation = 6.dp, contentPadding = PaddingValues(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("Quantity", style = MaterialTheme.typography.labelLarge, color = InkPrimary)
                                            Text(
                                                text = "Base total: ${PlatformUtils.formatInr(computedDefaultTotal)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = InkSecondary
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .size(48.dp)
                                                    .clip(CircleShape)
                                                    .background(ClayInputSurface)
                                                    .clickable {
                                                        if (quantity > 1) {
                                                            quantity--
                                                            customAmountText = ((selectedProduct?.price ?: 0.0) * quantity).toLong().toString()
                                                        }
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity", tint = RoyalNavy)
                                            }
                                            Text(
                                                text = quantity.toString(),
                                                style = MaterialTheme.typography.titleLarge,
                                                color = InkPrimary,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 14.dp)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .size(48.dp)
                                                    .clip(CircleShape)
                                                    .background(SoftBlueTint)
                                                    .clickable {
                                                        quantity++
                                                        customAmountText = ((selectedProduct?.price ?: 0.0) * quantity).toLong().toString()
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Rounded.Add, contentDescription = "Increase quantity", tint = RoyalNavy)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        ClayPrimaryButton(
                            text = "Continue to KYC",
                            enabled = selectedProduct != null,
                            onClick = {
                                if (customAmountText.isBlank() && selectedProduct != null) {
                                    customAmountText = (selectedProduct!!.price * quantity).toLong().toString()
                                }
                                step = 2
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "wizard_step1_continue"
                        )
                    }

                    // STEP 2: STRICT KYC VALIDATION
                    2 -> {
                        ClayTextField(
                            value = customerName,
                            onValueChange = { customerName = it },
                            label = "Customer Full Name *",
                            placeholder = "Enter customer name",
                            isError = customerName.isNotEmpty() && !isNameValid,
                            supportingText = if (customerName.isNotEmpty() && !isNameValid) "Full name is compulsory" else null,
                            testTag = "kyc_name_input"
                        )
                        ClayTextField(
                            value = customerPhone,
                            onValueChange = { input -> customerPhone = input.filter { it.isDigit() }.take(10) },
                            label = "Mobile Number (10 digits) *",
                            placeholder = "10-digit mobile number",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = customerPhone.isNotEmpty() && !isPhoneValid,
                            supportingText = "${phoneDigits.length}/10 digits required",
                            testTag = "kyc_phone_input"
                        )
                        ClayTextField(
                            value = customerAadhaar,
                            onValueChange = { input -> customerAadhaar = input.filter { it.isDigit() }.take(12) },
                            label = "Aadhaar Number (12 digits) *",
                            placeholder = "12-digit Aadhaar number",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = customerAadhaar.isNotEmpty() && !isAadhaarValid,
                            supportingText = "${aadhaarDigits.length}/12 digits required",
                            testTag = "kyc_aadhaar_input"
                        )
                        ClayTextField(
                            value = customerEmail,
                            onValueChange = { customerEmail = it },
                            label = "Email Address (Optional)",
                            placeholder = "customer@example.com",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            isError = emailTrimmed.isNotEmpty() && !isEmailValid,
                            supportingText = if (emailTrimmed.isNotEmpty() && !isEmailValid) "Must contain '@' if provided" else "Optional — leave blank or enter valid email",
                            testTag = "kyc_email_input"
                        )
                        ClayTextField(
                            value = customerAddress,
                            onValueChange = { customerAddress = it },
                            label = "Street Address *",
                            placeholder = "Flat / Building / Area",
                            singleLine = false,
                            maxLines = 2,
                            isError = customerAddress.isNotEmpty() && !isAddressValid,
                            testTag = "kyc_address_input"
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ClayTextField(
                                value = customerCity,
                                onValueChange = { customerCity = it },
                                label = "City *",
                                placeholder = "City",
                                isError = customerCity.isNotEmpty() && !isCityValid,
                                modifier = Modifier.weight(1.1f),
                                testTag = "kyc_city_input"
                            )
                            ClayTextField(
                                value = customerPin,
                                onValueChange = { input -> customerPin = input.filter { it.isDigit() }.take(6) },
                                label = "PIN (6 digits) *",
                                placeholder = "400001",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                isError = customerPin.isNotEmpty() && !isPinValid,
                                supportingText = "${pinDigits.length}/6",
                                modifier = Modifier.weight(0.9f),
                                testTag = "kyc_pin_input"
                            )
                        }
                        IndianStateDropdown(
                            label = "State / Union Territory *",
                            selectedState = customerState,
                            options = INDIAN_STATES_AND_UTS,
                            onSelect = { customerState = it },
                            testTag = "kyc_state_dropdown"
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ClaySecondaryButton(
                                text = "Back",
                                onClick = { step = 1 },
                                modifier = Modifier.weight(0.45f)
                            )
                            ClayPrimaryButton(
                                text = "Continue to Payment",
                                enabled = isKycStepValid,
                                onClick = { step = 3 },
                                modifier = Modifier.weight(1f),
                                testTag = "wizard_step2_continue"
                            )
                        }
                    }

                    // STEP 3: PAYMENT (ONLY Cash and UPI + Editable Custom Amount ₹)
                    3 -> {
                        Text(
                            text = "Select Payment Mode",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PaymentModeClayCard(
                                title = "Cash",
                                subtitle = "Direct cash receipt",
                                icon = Icons.Rounded.Payments,
                                selected = paymentMode == "Cash",
                                onClick = { paymentMode = "Cash" },
                                testTag = "payment_mode_cash",
                                modifier = Modifier.weight(1f)
                            )
                            PaymentModeClayCard(
                                title = "UPI",
                                subtitle = "GPay / PhonePe / Paytm",
                                icon = Icons.Rounded.AccountBalance,
                                selected = paymentMode == "UPI",
                                onClick = { paymentMode = "UPI" },
                                testTag = "payment_mode_upi",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        ClayTextField(
                            value = customAmountText,
                            onValueChange = { input ->
                                customAmountText = input.filter { it.isDigit() || it == '.' }
                            },
                            label = "Custom Amount (₹) *",
                            placeholder = computedDefaultTotal.toLong().toString(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            isError = customAmountText.isNotEmpty() && (parsedCustomAmount == null || parsedCustomAmount <= 0.0),
                            supportingText = "Catalog subtotal: ${PlatformUtils.formatInr(computedDefaultTotal)} — editable for negotiated dealer billing",
                            testTag = "payment_custom_amount_input"
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Payment Status",
                                style = MaterialTheme.typography.labelLarge,
                                color = InkPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                ClayFilterChip(
                                    label = "Paid",
                                    selected = paymentStatus == "Paid",
                                    onClick = { paymentStatus = "Paid" }
                                )
                                ClayFilterChip(
                                    label = "Pending",
                                    selected = paymentStatus == "Pending",
                                    onClick = { paymentStatus = "Pending" }
                                )
                            }
                        }

                        if (paymentMode == "UPI") {
                            ClayTextField(
                                value = paymentRef,
                                onValueChange = { paymentRef = it },
                                label = "UPI Transaction Reference (Optional)",
                                placeholder = "UTR / Reference ID",
                                testTag = "payment_ref_input"
                            )
                        }

                        ClayTextField(
                            value = serialNumber,
                            onValueChange = { serialNumber = it },
                            label = "Lock Serial Number (Optional)",
                            placeholder = "e.g. ML-2026-00412",
                            testTag = "order_serial_input"
                        )

                        ClayTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = "Notes (Optional)",
                            placeholder = "Installation notes or dispatch details",
                            singleLine = false,
                            maxLines = 2
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ClaySecondaryButton(
                                text = "Back",
                                onClick = { step = 2 },
                                modifier = Modifier.weight(0.45f)
                            )
                            ClayPrimaryButton(
                                text = "Review Summary",
                                enabled = isPaymentStepValid,
                                onClick = { step = 4 },
                                modifier = Modifier.weight(1f),
                                testTag = "wizard_step3_continue"
                            )
                        }
                    }

                    // STEP 4: SUMMARY & PUNCH ORDER
                    else -> {
                        val prod = selectedProduct
                        ClayCard(elevation = 8.dp, contentPadding = PaddingValues(18.dp)) {
                            Text(
                                text = "Order & KYC Summary",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(12.dp))
                            SummaryRow("Product", "${prod?.name ?: ""} × $quantity")
                            SummaryRow("SKU", prod?.sku ?: "—")
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = ClayInputSurface)
                            SummaryRow("Customer", customerName.trim())
                            SummaryRow("Phone", phoneDigits)
                            SummaryRow("Aadhaar", "XXXX-XXXX-${aadhaarDigits.takeLast(4)}")
                            if (emailTrimmed.isNotEmpty()) SummaryRow("Email", emailTrimmed)
                            SummaryRow("Address", "$customerAddress, $customerCity, $customerState - $pinDigits")
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = ClayInputSurface)
                            SummaryRow("Payment Mode", "$paymentMode ($paymentStatus)")
                            SummaryRow("Total Billed", PlatformUtils.formatInr(effectiveAmount))
                        }

                        Surface(
                            shape = ClayInputShape,
                            color = SoftBlueTint,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Punching this order submits directly to /orders.php and records an automatic background GPS check-in.",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalNavy,
                                modifier = Modifier.padding(12.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ClaySecondaryButton(
                                text = "Back",
                                onClick = { step = 3 },
                                modifier = Modifier.weight(0.42f)
                            )
                            ClayPrimaryButton(
                                text = "Punch Order",
                                isLoading = isLoading,
                                enabled = !isLoading && prod != null && isKycStepValid && isPaymentStepValid,
                                onClick = {
                                    if (prod != null) {
                                        onCreateOrder(
                                            prod, quantity, effectiveAmount,
                                            customerName, phoneDigits, emailTrimmed,
                                            customerAddress, customerCity, pinDigits, customerState, aadhaarDigits,
                                            paymentMode, paymentStatus, paymentRef, serialNumber, notes
                                        ) { res ->
                                            createdResult = res
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                testTag = "wizard_punch_order_button"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentModeClayCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    ClayCard(
        elevation = if (selected) 12.dp else 4.dp,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick,
        testTag = testTag,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ClayIconBadge(
                icon = icon,
                backgroundColor = if (selected) RoyalNavy else ClayInputSurface,
                iconTint = if (selected) Color.White else InkSecondary,
                size = 38.dp
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Selected",
                    tint = SuccessGreen,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = if (selected) RoyalNavy else InkPrimary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary
        )
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = InkMuted)
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = InkPrimary,
            fontWeight = FontWeight.SemiBold
        )
    }
}
