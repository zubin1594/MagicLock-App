package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.api.ApiConfig
import com.example.data.api.CreateOrderResponse
import com.example.data.api.ProductItem
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayCircleIconButton
import com.example.ui.components.ClayEmptyStateCard
import com.example.ui.components.ClayFilterChip
import com.example.ui.components.ClayIconBadge
import com.example.ui.components.ClayInputShape
import com.example.ui.components.ClayPillShape
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.ClaySecondaryButton
import com.example.ui.components.ClayStatusPill
import com.example.ui.components.ClayTextField
import com.example.ui.components.IndianStateDropdown
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import com.example.ui.components.ClayHeroShape
import com.example.ui.theme.AccentDarkYellow
import com.example.ui.theme.AccentLime
import com.example.ui.theme.AccentNeon
import com.example.ui.theme.AccentOnGradient
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrightNavyAccent
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SuccessGreen
import com.example.util.INDIAN_STATES_AND_UTS
import com.example.util.PlatformUtils
import kotlinx.coroutines.launch

/**
 * Dedicated Full-Screen 4-Step New Order Flow (NO ModalBottomSheet / drag slider):
 * - Step 1: Vertical stack of claymorphic cards (Product Image + Product Name + SKU + Price)
 *   with sticky floating bottom button labeled exactly "Continue to next step".
 * - Step 2 (KYC): Strict validation (Name, 10-digit Phone, 12-digit Aadhaar, optional email with '@',
 *   Address, City, 6-digit PIN, 28 Indian States & 8 UTs dropdown).
 * - Step 3 (Payment): ONLY Cash and UPI + editable Custom Amount (₹).
 * - Step 4 (Summary & Punch): Submits directly to POST /orders.php?action=create + simultaneous
 *   background GPS ping (activity_type="OrderPunch"), real loading spinner, inline HTTP error card,
 *   and Success Screen with order_number, policy_number, Download PDF, and Share PDF.
 */
@Composable
fun NewOrderScreen(
    products: List<ProductItem>,
    defaultState: String,
    baseUrl: String,
    authToken: String?,
    isLoading: Boolean,
    isSendingEmailPdf: Boolean = false,
    submitError: String?,
    onClearError: () -> Unit,
    onClose: () -> Unit,
    onRefreshProducts: () -> Unit,
    onToast: (String) -> Unit,
    onSendEmailPdf: (
        orderId: Int,
        orderNumber: String,
        policyNumber: String,
        customerEmail: String,
        pdfUrl: String,
        pdfToken: String
    ) -> Unit,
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
    val scope = rememberCoroutineScope()
    val palette = ClayTheme.colors
    val navPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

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

    BackHandler {
        when {
            createdResult != null -> onClose()
            step > 1 -> {
                onClearError()
                step--
            }
            else -> onClose()
        }
    }

    // Strict KYC validation
    val phoneDigits = customerPhone.filter { it.isDigit() }
    val aadhaarDigits = customerAadhaar.filter { it.isDigit() }
    val pinDigits = customerPin.filter { it.isDigit() }
    val emailTrimmed = customerEmail.trim()

    val isNameValid = customerName.trim().length >= 2
    val isPhoneValid = phoneDigits.length == 10
    val isAadhaarValid = aadhaarDigits.length == 12
    val isEmailValid = PlatformUtils.isValidEmail(emailTrimmed)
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .imePadding()
        ) {
            // Fixed Full-Screen Top Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ClayCircleIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    onClick = {
                        when {
                            createdResult != null -> onClose()
                            step > 1 -> {
                                onClearError()
                                step--
                            }
                            else -> onClose()
                        }
                    },
                    testTag = "new_order_back_button"
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (createdResult != null) "Order Confirmed" else "New Customer Order",
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    if (createdResult == null) {
                        Text(
                            text = when (step) {
                                1 -> "Step 1 of 4 · Select Magic Lock Product"
                                2 -> "Step 2 of 4 · Customer KYC Verification"
                                3 -> "Step 3 of 4 · Payment (Cash / UPI)"
                                else -> "Step 4 of 4 · Review & Punch Order"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.accentTeal,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Step Progress Bar
            if (createdResult == null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val activeBar = if (palette.isDark) BrightNavyAccent else RoyalNavy
                    (1..4).forEach { idx ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(ClayPillShape)
                                .background(if (idx <= step) activeBar else palette.inputSurface)
                        )
                    }
                }
            }

            // Main Step Content
            val done = createdResult
            if (done != null) {
                val pdfUrl = ApiConfig.insurancePdfUrl(done.pdfUrl, done.pdfToken, baseUrl)
                val clipboardManager = LocalClipboardManager.current
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .padding(bottom = navPad + 28.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Hero Confirmation Card
                    ClayCard(
                        shape = ClayHeroShape,
                        highlighted = true,
                        elevation = 16.dp,
                        contentPadding = PaddingValues(22.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .shadow(
                                        elevation = 14.dp,
                                        shape = CircleShape,
                                        ambientColor = palette.accentGlow,
                                        spotColor = palette.accentGlow
                                    )
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(listOf(AccentDarkYellow, AccentLime, AccentNeon))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = "Order punched",
                                    tint = AccentOnGradient,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                            Text(
                                text = "Order Punched!",
                                style = MaterialTheme.typography.headlineLarge,
                                color = palette.inkPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = PlatformUtils.formatInr(effectiveAmount),
                                style = MaterialTheme.typography.displayMedium,
                                color = palette.accentPrimary,
                                fontWeight = FontWeight.ExtraBold
                            )
                            ClayStatusPill(
                                text = "$paymentMode · $paymentStatus",
                                backgroundColor = palette.successPillBg,
                                contentColor = palette.successPillFg
                            )
                        }
                    }

                    // Order & Policy Reference Tiles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ClayCard(
                            elevation = 8.dp,
                            contentPadding = PaddingValues(14.dp),
                            onClick = {
                                clipboardManager.setText(AnnotatedString(done.orderNumber))
                                onToast("Order number copied")
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "ORDER NO.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.inkMuted,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "Copy order number",
                                    tint = palette.accentPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = done.orderNumber,
                                style = MonoCodeStyle,
                                color = palette.inkPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        ClayCard(
                            elevation = 8.dp,
                            contentPadding = PaddingValues(14.dp),
                            onClick = {
                                if (done.policyNumber.isNotBlank()) {
                                    clipboardManager.setText(AnnotatedString(done.policyNumber))
                                    onToast("Policy number copied")
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "POLICY NO.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.inkMuted,
                                    fontWeight = FontWeight.Bold
                                )
                                if (done.policyNumber.isNotBlank()) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = "Copy policy number",
                                        tint = palette.accentPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = done.policyNumber.ifBlank { "Generating" },
                                style = MonoCodeStyle,
                                color = if (done.policyNumber.isNotBlank()) palette.successText else palette.inkMuted,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Email Delivery Status Banner
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = palette.accentSoftBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ClayIconBadge(
                                icon = Icons.Rounded.MarkEmailRead,
                                backgroundColor = AccentLime,
                                iconTint = AccentOnGradient,
                                size = 38.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Email PDF Dispatched",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.accentPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Invoice & Insurance certificate queued for $emailTrimmed",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.inkSecondary
                                )
                            }
                        }
                    }

                    // Receipt Summary Card
                    ClayCard(elevation = 10.dp, contentPadding = PaddingValues(18.dp)) {
                        Text(
                            text = "Receipt Summary",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.inkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        SummaryRow("Product", "${selectedProduct?.name.orEmpty()} × $quantity")
                        SummaryRow("Customer", customerName.trim())
                        SummaryRow("Mobile", phoneDigits)
                        SummaryRow("City / State", "$customerCity, $customerState")
                        if (serialNumber.isNotBlank()) SummaryRow("Serial No.", serialNumber.trim())
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = palette.divider)
                        SummaryRow("Total Charged", PlatformUtils.formatInr(effectiveAmount))
                    }

                    // Crisp Action Buttons
                    ClayPrimaryButton(
                        text = if (isSendingEmailPdf) "Resending Email PDF..." else "Resend Email PDF",
                        icon = Icons.Rounded.Email,
                        isLoading = isSendingEmailPdf,
                        enabled = !isSendingEmailPdf,
                        onClick = {
                            onSendEmailPdf(
                                done.orderId,
                                done.orderNumber,
                                done.policyNumber,
                                emailTrimmed,
                                pdfUrl,
                                done.pdfToken
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "order_success_email_pdf"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ClaySecondaryButton(
                            text = "Download PDF",
                            icon = Icons.Rounded.Download,
                            enabled = pdfUrl.isNotBlank(),
                            onClick = {
                                val ok = PlatformUtils.downloadFileToStorage(
                                    context = context,
                                    url = pdfUrl,
                                    fileName = "MagicLock_Order_${done.orderNumber}.pdf",
                                    title = "Magic Lock Invoice ${done.orderNumber}",
                                    authToken = authToken
                                )
                                onToast(if (ok) "Downloading PDF to Downloads folder..." else "Opening PDF...")
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "order_success_download_pdf"
                        )
                        ClaySecondaryButton(
                            text = "Share PDF",
                            icon = Icons.Rounded.Share,
                            onClick = {
                                val msg = "Magic Lock Order Confirmed!\nOrder: ${done.orderNumber}\nPolicy: ${done.policyNumber}\nCustomer: $customerName\nAmount: ${PlatformUtils.formatInr(effectiveAmount)} ($paymentMode)" +
                                    if (pdfUrl.isNotBlank()) "\nPDF: $pdfUrl" else ""
                                scope.launch {
                                    if (pdfUrl.isNotBlank()) {
                                        PlatformUtils.downloadAndSharePdf(
                                            context = context,
                                            pdfUrl = pdfUrl,
                                            fileName = "MagicLock_Order_${done.orderNumber}.pdf",
                                            subject = "Magic Lock Invoice & Policy ${done.orderNumber}",
                                            authToken = authToken,
                                            fallbackMessage = msg
                                        )
                                    } else {
                                        val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(android.content.Intent.EXTRA_SUBJECT, "Magic Lock Order ${done.orderNumber}")
                                            putExtra(android.content.Intent.EXTRA_TEXT, msg)
                                        }
                                        context.startActivity(android.content.Intent.createChooser(shareIntent, "Share Order Details"))
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "order_success_share_pdf"
                        )
                    }
                    ClaySecondaryButton(
                        text = "Back to Dashboard",
                        onClick = onClose,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "order_success_done"
                    )
                }
            } else {
                when (step) {
                    // STEP 1: FULL-SCREEN VERTICAL STACK OF CLAY PRODUCT CARDS + STICKY FLOATING CTA
                    1 -> {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start = 20.dp,
                                    end = 20.dp,
                                    top = 4.dp,
                                    bottom = navPad + 110.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                if (products.isEmpty()) {
                                    item {
                                        ClayEmptyStateCard(
                                            icon = Icons.Rounded.Inventory2,
                                            title = "No live products loaded",
                                            subtitle = "Tap below to load live Magic Lock products from /products.php.",
                                            actionText = "Reload Products",
                                            onAction = onRefreshProducts
                                        )
                                    }
                                } else {
                                    items(products, key = { it.id }) { product ->
                                        val isSelected = selectedProduct?.id == product.id
                                        ProductSelectClayCard(
                                            product = product,
                                            isSelected = isSelected,
                                            quantity = if (isSelected) quantity else 1,
                                            onSelect = {
                                                selectedProduct = product
                                                quantity = 1
                                                customAmountText = product.price.toLong().toString()
                                            },
                                            onDecreaseQty = {
                                                if (quantity > 1) {
                                                    quantity--
                                                    customAmountText = (product.price * quantity).toLong().toString()
                                                }
                                            },
                                            onIncreaseQty = {
                                                quantity++
                                                customAmountText = (product.price * quantity).toLong().toString()
                                            }
                                        )
                                    }
                                }
                            }

                            // Sticky Floating Bottom Bar with EXACT button label: "Continue to next step"
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .background(palette.canvas)
                            ) {
                                HorizontalDivider(color = palette.divider)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp)
                                        .padding(top = 14.dp, bottom = navPad + 16.dp)
                                ) {
                                    ClayPrimaryButton(
                                        text = "Continue to next step",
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
                            }
                        }
                    }

                    // STEP 2: STRICT KYC VALIDATION
                    2 -> {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp, vertical = 4.dp)
                                .padding(bottom = navPad + 28.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            ClayCard(elevation = 10.dp, contentPadding = PaddingValues(18.dp)) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                                        label = "Email Address (For Invoice & Policy PDF) *",
                                        placeholder = "customer@example.com",
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                        isError = customerEmail.isNotEmpty() && !isEmailValid,
                                        supportingText = if (customerEmail.isNotEmpty() && !isEmailValid) {
                                            "Enter a valid email address for PDF delivery"
                                        } else {
                                            "Required — invoice & insurance PDF will be emailed here"
                                        },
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
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ClaySecondaryButton(
                                    text = "Back",
                                    onClick = { step = 1 },
                                    modifier = Modifier.weight(0.42f)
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
                    }

                    // STEP 3: PAYMENT (ONLY Cash and UPI + Editable Custom Amount ₹)
                    3 -> {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp, vertical = 4.dp)
                                .padding(bottom = navPad + 28.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "Select Payment Mode",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.inkPrimary,
                                fontWeight = FontWeight.Bold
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

                            ClayCard(elevation = 10.dp, contentPadding = PaddingValues(18.dp)) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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

                                    Text(
                                        text = "Payment Status",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = palette.inkPrimary,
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
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ClaySecondaryButton(
                                    text = "Back",
                                    onClick = { step = 2 },
                                    modifier = Modifier.weight(0.42f)
                                )
                                ClayPrimaryButton(
                                    text = "Review Summary",
                                    enabled = isPaymentStepValid,
                                    onClick = {
                                        onClearError()
                                        step = 4
                                    },
                                    modifier = Modifier.weight(1f),
                                    testTag = "wizard_step3_continue"
                                )
                            }
                        }
                    }

                    // STEP 4: SUMMARY & LIVE ORDER SUBMISSION (Bug Fixed — NO placeholder notice!)
                    else -> {
                        val prod = selectedProduct
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp, vertical = 4.dp)
                                .padding(bottom = navPad + 28.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            ClayCard(elevation = 12.dp, contentPadding = PaddingValues(18.dp)) {
                                Text(
                                    text = "Order & KYC Summary",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.inkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(12.dp))
                                SummaryRow("Product", "${prod?.name ?: ""} × $quantity")
                                SummaryRow("SKU", prod?.sku ?: "—")
                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = palette.divider)
                                SummaryRow("Customer", customerName.trim())
                                SummaryRow("Phone", phoneDigits)
                                SummaryRow("Aadhaar", "XXXX-XXXX-${aadhaarDigits.takeLast(4)}")
                                SummaryRow("Email (PDF Delivery)", emailTrimmed)
                                SummaryRow("Address", "$customerAddress, $customerCity, $customerState - $pinDigits")
                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = palette.divider)
                                SummaryRow("Payment Mode", "$paymentMode ($paymentStatus)")
                                if (paymentRef.isNotBlank()) SummaryRow("UPI Reference", paymentRef.trim())
                                if (serialNumber.isNotBlank()) SummaryRow("Serial No.", serialNumber.trim())
                                SummaryRow("Total Billed", PlatformUtils.formatInr(effectiveAmount))
                            }

                            if (!submitError.isNullOrBlank()) {
                                Surface(
                                    shape = ClayInputShape,
                                    color = palette.errorPillBg,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ErrorOutline,
                                            contentDescription = null,
                                            tint = palette.errorPillFg,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = submitError,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.errorPillFg,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ClaySecondaryButton(
                                    text = "Back",
                                    enabled = !isLoading,
                                    onClick = {
                                        onClearError()
                                        step = 3
                                    },
                                    modifier = Modifier.weight(0.42f)
                                )
                                ClayPrimaryButton(
                                    text = "Confirm & Punch Order",
                                    isLoading = isLoading,
                                    enabled = !isLoading && prod != null && isKycStepValid && isPaymentStepValid,
                                    onClick = {
                                        if (prod != null) {
                                            onClearError()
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
}

@Composable
private fun ProductSelectClayCard(
    product: ProductItem,
    isSelected: Boolean,
    quantity: Int,
    onSelect: () -> Unit,
    onDecreaseQty: () -> Unit,
    onIncreaseQty: () -> Unit
) {
    val palette = ClayTheme.colors
    val fallbackDrawable = remember(product.category, product.name) {
        val text = "${product.category} ${product.name}".lowercase()
        when {
            text.contains("shutter") -> R.drawable.img_lock_shutter_1798565652103
            text.contains("safe") || text.contains("locker") -> R.drawable.img_lock_safe_1798565652132
            text.contains("door") || text.contains("smart") || text.contains("mortise") || text.contains("finger") ->
                R.drawable.img_lock_smart_door_1798565651115
            else -> R.drawable.ic_magic_lock_logo
        }
    }

    ClayCard(
        elevation = if (isSelected) 16.dp else 8.dp,
        contentPadding = PaddingValues(16.dp),
        highlighted = isSelected,
        onClick = onSelect,
        testTag = "wizard_product_${product.id}",
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Tactile Clay Product Image Tile
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .shadow(
                        elevation = 6.dp,
                        shape = RoundedCornerShape(18.dp),
                        ambientColor = palette.shadowAmbient,
                        spotColor = palette.shadowSpot
                    )
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = product.imageUrl?.takeIf { it.isNotBlank() } ?: fallbackDrawable,
                    placeholder = painterResource(id = fallbackDrawable),
                    error = painterResource(id = fallbackDrawable),
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isSelected) palette.accentPrimary else palette.inkPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) AccentLime else palette.inputSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Selected",
                                tint = AccentOnGradient,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(3.dp))
                Text(
                    text = "${product.sku} · ${product.category.ifBlank { "Magic Lock" }}",
                    style = MonoCodeStyle,
                    color = palette.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = PlatformUtils.formatInr(product.price),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.accentPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${product.warrantyMonths}m Warranty",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accentTeal,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Inline Quantity Stepper when selected
        if (isSelected) {
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = palette.divider)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Order Quantity",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Subtotal: ${PlatformUtils.formatInr(product.price * quantity)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.accentTeal,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(palette.inputSurface)
                            .clickable(onClick = onDecreaseQty)
                            .testTag("qty_dec_${product.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "Decrease quantity",
                            tint = palette.accentPrimary
                        )
                    }
                    Text(
                        text = quantity.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.inkPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(palette.accentSoftBg)
                            .clickable(onClick = onIncreaseQty)
                            .testTag("qty_inc_${product.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Increase quantity",
                            tint = palette.accentPrimary
                        )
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
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val palette = ClayTheme.colors
    ClayCard(
        elevation = if (selected) 12.dp else 5.dp,
        contentPadding = PaddingValues(14.dp),
        highlighted = selected,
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
                backgroundColor = if (selected) AccentLime else palette.inputSurface,
                iconTint = if (selected) AccentOnGradient else palette.inkSecondary,
                size = 38.dp
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Selected",
                    tint = palette.successText,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = if (selected) palette.accentPrimary else palette.inkPrimary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = palette.inkSecondary
        )
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    val palette = ClayTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = palette.inkMuted)
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = palette.inkPrimary,
            fontWeight = FontWeight.SemiBold
        )
    }
}
