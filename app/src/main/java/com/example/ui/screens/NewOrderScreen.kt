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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import com.example.ui.i18n.AppLocale
import com.example.ui.theme.AccentCrimson
import com.example.ui.theme.AccentDeepRed
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.MonoCodeStyle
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
    onCreateMultiOrder: (
        items: List<Pair<ProductItem, Int>>,
        totalAmount: Double,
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
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"
    val navPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var step by remember { mutableIntStateOf(1) }
    var multiProductMode by remember { mutableStateOf(false) }
    var selectedProduct by remember(products) { mutableStateOf(products.firstOrNull()) }
    var quantity by remember { mutableIntStateOf(1) }
    var selectedQuantities by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }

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

    val selectedOrderItems: List<Pair<ProductItem, Int>> = remember(multiProductMode, selectedProduct, quantity, selectedQuantities, products) {
        if (multiProductMode) {
            products.mapNotNull { prod ->
                val qty = selectedQuantities[prod.id] ?: 0
                if (qty > 0) prod to qty else null
            }
        } else {
            val single = selectedProduct
            if (single != null) listOf(single to quantity) else emptyList()
        }
    }

    val computedDefaultTotal = selectedOrderItems.sumOf { (prod, qty) -> prod.price * qty }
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
                    contentDescription = s.back,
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
                        text = if (createdResult != null) {
                            if (isHi) "ऑर्डर पुष्ट हुआ" else "Order Confirmed"
                        } else {
                            if (isHi) "नया ग्राहक ऑर्डर" else "New Customer Order"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    if (createdResult == null) {
                        Text(
                            text = when (step) {
                                1 -> if (isHi) "चरण 1 / 4 · मैजिक लॉक उत्पाद चुनें" else "Step 1 of 4 · Select Magic Lock Product"
                                2 -> if (isHi) "चरण 2 / 4 · ग्राहक KYC सत्यापन" else "Step 2 of 4 · Customer KYC Verification"
                                3 -> if (isHi) "चरण 3 / 4 · भुगतान (नकद / UPI)" else "Step 3 of 4 · Payment (Cash / UPI)"
                                else -> if (isHi) "चरण 4 / 4 · समीक्षा करें और ऑर्डर पंच करें" else "Step 4 of 4 · Review & Punch Order"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.accentPrimary,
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
                    val activeBar = palette.accentPrimary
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
                                        Brush.linearGradient(listOf(AccentOrange, AccentCrimson, AccentDeepRed))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = if (isHi) "ऑर्डर पंच हो गया" else "Order punched",
                                    tint = Color.White,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                            Text(
                                text = if (isHi) "ऑर्डर पंच हो गया!" else "Order Punched!",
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
                            val modeDisp = if (isHi && paymentMode == "Cash") "नकद" else paymentMode
                            val statusDisp = if (isHi) {
                                if (paymentStatus == "Paid") "भुगतान पूर्ण" else "लंबित"
                            } else paymentStatus
                            ClayStatusPill(
                                text = "$modeDisp · $statusDisp",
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
                        val shortOrderId = PlatformUtils.shortNumericOrderId(done.orderNumber, done.orderId)
                        ClayCard(
                            elevation = 8.dp,
                            contentPadding = PaddingValues(14.dp),
                            onClick = {
                                clipboardManager.setText(AnnotatedString(shortOrderId))
                                onToast(if (isHi) "ऑर्डर आईडी #$shortOrderId कॉपी हुई" else "Order ID #$shortOrderId copied")
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isHi) "ऑर्डर आईडी" else "ORDER ID",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.inkMuted,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = if (isHi) "ऑर्डर आईडी कॉपी करें" else "Copy order ID",
                                    tint = palette.accentPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "#$shortOrderId",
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
                                    onToast(if (isHi) "पॉलिसी नंबर कॉपी हुआ" else "Policy number copied")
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
                                    text = if (isHi) "पॉलिसी नं." else "POLICY NO.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.inkMuted,
                                    fontWeight = FontWeight.Bold
                                )
                                if (done.policyNumber.isNotBlank()) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = if (isHi) "पॉलिसी नंबर कॉपी करें" else "Copy policy number",
                                        tint = palette.accentPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = done.policyNumber.ifBlank { if (isHi) "बन रहा है" else "Generating" },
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
                                backgroundColor = AccentCrimson,
                                iconTint = Color.White,
                                size = 38.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isHi) "ईमेल PDF भेज दिया गया" else "Email PDF Dispatched",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.accentPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isHi) {
                                        "$emailTrimmed के लिए इनवॉइस और बीमा प्रमाणपत्र कतार में है"
                                    } else {
                                        "Invoice & Insurance certificate queued for $emailTrimmed"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.inkSecondary
                                )
                            }
                        }
                    }

                    // Receipt Summary Card
                    ClayCard(elevation = 10.dp, contentPadding = PaddingValues(18.dp)) {
                        Text(
                            text = if (isHi) "रसीद सारांश" else "Receipt Summary",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.inkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        if (selectedOrderItems.size > 1) {
                            selectedOrderItems.forEach { (itemProd, itemQty) ->
                                SummaryRow(itemProd.name, "× $itemQty (${PlatformUtils.formatInr(itemProd.price * itemQty)})")
                            }
                        } else {
                            val only = selectedOrderItems.firstOrNull()
                            SummaryRow(if (isHi) "उत्पाद" else "Product", "${only?.first?.name.orEmpty()} × ${only?.second ?: 1}")
                        }
                        SummaryRow(if (isHi) "ग्राहक" else "Customer", customerName.trim())
                        SummaryRow(if (isHi) "मोबाइल" else "Mobile", phoneDigits)
                        SummaryRow(if (isHi) "शहर / राज्य" else "City / State", "$customerCity, $customerState")
                        if (serialNumber.isNotBlank()) SummaryRow(if (isHi) "सीरियल नं." else "Serial No.", serialNumber.trim())
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = palette.divider)
                        SummaryRow(if (isHi) "कुल राशि" else "Total Charged", PlatformUtils.formatInr(effectiveAmount))
                    }

                    // Crisp Action Buttons
                    ClayPrimaryButton(
                        text = if (isSendingEmailPdf) {
                            if (isHi) "ईमेल PDF पुनः भेज रहे हैं..." else "Resending Email PDF..."
                        } else {
                            if (isHi) "ईमेल PDF पुनः भेजें" else "Resend Email PDF"
                        },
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
                            text = s.downloadPdf,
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
                                onToast(
                                    if (ok) {
                                        if (isHi) "डाउनलोड फ़ोल्डर में PDF सहेजी जा रही है..." else "Downloading PDF to Downloads folder..."
                                    } else {
                                        if (isHi) "PDF खुल रही है..." else "Opening PDF..."
                                    }
                                )
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "order_success_download_pdf"
                        )
                        ClaySecondaryButton(
                            text = s.sharePdf,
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
                                        context.startActivity(android.content.Intent.createChooser(shareIntent, if (isHi) "ऑर्डर विवरण साझा करें" else "Share Order Details"))
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "order_success_share_pdf"
                        )
                    }
                    ClaySecondaryButton(
                        text = if (isHi) "डैशबोर्ड पर वापस जाएं" else "Back to Dashboard",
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
                                if (products.isNotEmpty()) {
                                    item {
                                        ClayCard(
                                            elevation = 8.dp,
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            highlighted = multiProductMode,
                                            onClick = {
                                                val next = !multiProductMode
                                                multiProductMode = next
                                                val currentProduct = selectedProduct
                                                if (next && selectedQuantities.isEmpty() && currentProduct != null) {
                                                    selectedQuantities = mapOf(currentProduct.id to quantity)
                                                } else if (!next && selectedOrderItems.isNotEmpty()) {
                                                    selectedProduct = selectedOrderItems.first().first
                                                    quantity = selectedOrderItems.first().second
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            testTag = "multi_product_checkbox_card"
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Checkbox(
                                                        checked = multiProductMode,
                                                        onCheckedChange = { next ->
                                                            multiProductMode = next
                                                            val currentProduct = selectedProduct
                                                            if (next && selectedQuantities.isEmpty() && currentProduct != null) {
                                                                selectedQuantities = mapOf(currentProduct.id to quantity)
                                                            } else if (!next && selectedOrderItems.isNotEmpty()) {
                                                                selectedProduct = selectedOrderItems.first().first
                                                                quantity = selectedOrderItems.first().second
                                                            }
                                                        },
                                                        colors = CheckboxDefaults.colors(
                                                            checkedColor = palette.accentPrimary,
                                                            checkmarkColor = Color.White,
                                                            uncheckedColor = palette.inkSecondary
                                                        ),
                                                        modifier = Modifier.testTag("add_multiple_products_checkbox")
                                                    )
                                                    Column {
                                                        Text(
                                                            text = s.addMultipleProducts,
                                                            style = MaterialTheme.typography.titleSmall,
                                                            color = palette.inkPrimary,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        Text(
                                                            text = if (multiProductMode) {
                                                                if (isHi) "${selectedOrderItems.size} चयनित · ${PlatformUtils.formatInr(computedDefaultTotal)}"
                                                                else "${selectedOrderItems.size} selected · ${PlatformUtils.formatInr(computedDefaultTotal)}"
                                                            } else {
                                                                if (isHi) "एक ही ऑर्डर में कई उत्पाद पंच करें" else "Punch multiple products in one order"
                                                            },
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = palette.accentPrimary
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                if (products.isEmpty()) {
                                    item {
                                        ClayEmptyStateCard(
                                            icon = Icons.Rounded.Inventory2,
                                            title = if (isHi) "कोई लाइव उत्पाद लोड नहीं हुआ" else "No live products loaded",
                                            subtitle = if (isHi) "मैजिक लॉक के लाइव उत्पाद लोड करने के लिए नीचे टैप करें।" else "Tap below to load live Magic Lock products from /products.php.",
                                            actionText = if (isHi) "उत्पाद पुनः लोड करें" else "Reload Products",
                                            onAction = onRefreshProducts
                                        )
                                    }
                                } else {
                                    items(products, key = { it.id }) { product ->
                                        val isSelected = if (multiProductMode) {
                                            (selectedQuantities[product.id] ?: 0) > 0
                                        } else {
                                            selectedProduct?.id == product.id
                                        }
                                        val currentQty = if (multiProductMode) {
                                            selectedQuantities[product.id] ?: 1
                                        } else {
                                            if (isSelected) quantity else 1
                                        }
                                        ProductSelectClayCard(
                                            product = product,
                                            isSelected = isSelected,
                                            quantity = currentQty,
                                            onSelect = {
                                                if (multiProductMode) {
                                                    val updated = selectedQuantities.toMutableMap()
                                                    if (updated.containsKey(product.id)) {
                                                        updated.remove(product.id)
                                                    } else {
                                                        updated[product.id] = 1
                                                    }
                                                    selectedQuantities = updated
                                                    val sum = products.sumOf { p -> (updated[p.id] ?: 0) * p.price }
                                                    customAmountText = if (sum > 0.0) sum.toLong().toString() else ""
                                                } else {
                                                    selectedProduct = product
                                                    quantity = 1
                                                    customAmountText = product.price.toLong().toString()
                                                }
                                            },
                                            onDecreaseQty = {
                                                if (multiProductMode) {
                                                    val curr = selectedQuantities[product.id] ?: 1
                                                    val updated = selectedQuantities.toMutableMap()
                                                    if (curr > 1) updated[product.id] = curr - 1 else updated.remove(product.id)
                                                    selectedQuantities = updated
                                                    val sum = products.sumOf { p -> (updated[p.id] ?: 0) * p.price }
                                                    customAmountText = if (sum > 0.0) sum.toLong().toString() else ""
                                                } else if (quantity > 1) {
                                                    quantity--
                                                    customAmountText = (product.price * quantity).toLong().toString()
                                                }
                                            },
                                            onIncreaseQty = {
                                                if (multiProductMode) {
                                                    val curr = selectedQuantities[product.id] ?: 0
                                                    val updated = selectedQuantities.toMutableMap()
                                                    updated[product.id] = curr + 1
                                                    selectedQuantities = updated
                                                    val sum = products.sumOf { p -> (updated[p.id] ?: 0) * p.price }
                                                    customAmountText = sum.toLong().toString()
                                                } else {
                                                    quantity++
                                                    customAmountText = (product.price * quantity).toLong().toString()
                                                }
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
                                        text = s.continueNextStep,
                                        enabled = selectedOrderItems.isNotEmpty(),
                                        onClick = {
                                            if (computedDefaultTotal > 0.0) {
                                                customAmountText = computedDefaultTotal.toLong().toString()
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
                                        label = if (isHi) "ग्राहक का पूरा नाम *" else "Customer Full Name *",
                                        placeholder = if (isHi) "ग्राहक का नाम दर्ज करें" else "Enter customer name",
                                        isError = customerName.isNotEmpty() && !isNameValid,
                                        supportingText = if (customerName.isNotEmpty() && !isNameValid) {
                                            if (isHi) "पूरा नाम अनिवार्य है" else "Full name is compulsory"
                                        } else null,
                                        testTag = "kyc_name_input"
                                    )
                                    ClayTextField(
                                        value = customerPhone,
                                        onValueChange = { input -> customerPhone = input.filter { it.isDigit() }.take(10) },
                                        label = if (isHi) "मोबाइल नंबर (10 अंक) *" else "Mobile Number (10 digits) *",
                                        placeholder = if (isHi) "10-अंकों का मोबाइल नंबर" else "10-digit mobile number",
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        isError = customerPhone.isNotEmpty() && !isPhoneValid,
                                        supportingText = if (isHi) "${phoneDigits.length}/10 अंक आवश्यक" else "${phoneDigits.length}/10 digits required",
                                        testTag = "kyc_phone_input"
                                    )
                                    ClayTextField(
                                        value = customerAadhaar,
                                        onValueChange = { input -> customerAadhaar = input.filter { it.isDigit() }.take(12) },
                                        label = if (isHi) "आधार नंबर (12 अंक) *" else "Aadhaar Number (12 digits) *",
                                        placeholder = if (isHi) "12-अंकों का आधार नंबर" else "12-digit Aadhaar number",
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        isError = customerAadhaar.isNotEmpty() && !isAadhaarValid,
                                        supportingText = if (isHi) "${aadhaarDigits.length}/12 अंक आवश्यक" else "${aadhaarDigits.length}/12 digits required",
                                        testTag = "kyc_aadhaar_input"
                                    )
                                    ClayTextField(
                                        value = customerEmail,
                                        onValueChange = { customerEmail = it },
                                        label = if (isHi) "ईमेल पता (इनवॉइस और पॉलिसी PDF के लिए) *" else "Email Address (For Invoice & Policy PDF) *",
                                        placeholder = "customer@example.com",
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                        isError = customerEmail.isNotEmpty() && !isEmailValid,
                                        supportingText = if (customerEmail.isNotEmpty() && !isEmailValid) {
                                            if (isHi) "PDF डिलीवरी के लिए मान्य ईमेल पता दर्ज करें" else "Enter a valid email address for PDF delivery"
                                        } else {
                                            if (isHi) "आवश्यक — इनवॉइस और बीमा PDF यहाँ ईमेल की जाएगी" else "Required — invoice & insurance PDF will be emailed here"
                                        },
                                        testTag = "kyc_email_input"
                                    )
                                    ClayTextField(
                                        value = customerAddress,
                                        onValueChange = { customerAddress = it },
                                        label = if (isHi) "पूरा पता *" else "Street Address *",
                                        placeholder = if (isHi) "फ्लैट / बिल्डिंग / क्षेत्र" else "Flat / Building / Area",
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
                                            label = if (isHi) "शहर *" else "City *",
                                            placeholder = if (isHi) "शहर" else "City",
                                            isError = customerCity.isNotEmpty() && !isCityValid,
                                            modifier = Modifier.weight(1.1f),
                                            testTag = "kyc_city_input"
                                        )
                                        ClayTextField(
                                            value = customerPin,
                                            onValueChange = { input -> customerPin = input.filter { it.isDigit() }.take(6) },
                                            label = if (isHi) "पिन (6 अंक) *" else "PIN (6 digits) *",
                                            placeholder = "400001",
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            isError = customerPin.isNotEmpty() && !isPinValid,
                                            supportingText = "${pinDigits.length}/6",
                                            modifier = Modifier.weight(0.9f),
                                            testTag = "kyc_pin_input"
                                        )
                                    }
                                    IndianStateDropdown(
                                        label = if (isHi) "राज्य / केंद्र शासित प्रदेश *" else "State / Union Territory *",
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
                                    text = s.back,
                                    onClick = { step = 1 },
                                    modifier = Modifier.weight(0.42f)
                                )
                                ClayPrimaryButton(
                                    text = if (isHi) "भुगतान पर आगे बढ़ें" else "Continue to Payment",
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
                                text = if (isHi) "भुगतान माध्यम चुनें" else "Select Payment Mode",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.inkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                PaymentModeClayCard(
                                    title = if (isHi) "नकद" else "Cash",
                                    subtitle = if (isHi) "सीधी नकद रसीद" else "Direct cash receipt",
                                    icon = Icons.Rounded.Payments,
                                    selected = paymentMode == "Cash",
                                    onClick = { paymentMode = "Cash" },
                                    testTag = "payment_mode_cash",
                                    modifier = Modifier.weight(1f)
                                )
                                PaymentModeClayCard(
                                    title = "UPI",
                                    subtitle = if (isHi) "GPay / PhonePe / Paytm" else "GPay / PhonePe / Paytm",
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
                                        label = if (isHi) "कस्टम राशि (₹) *" else "Custom Amount (₹) *",
                                        placeholder = computedDefaultTotal.toLong().toString(),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        isError = customAmountText.isNotEmpty() && (parsedCustomAmount == null || parsedCustomAmount <= 0.0),
                                        supportingText = if (isHi) {
                                            "कैटलॉग उप-योग: ${PlatformUtils.formatInr(computedDefaultTotal)} — डीलर बिलिंग के लिए संपादन योग्य"
                                        } else {
                                            "Catalog subtotal: ${PlatformUtils.formatInr(computedDefaultTotal)} — editable for negotiated dealer billing"
                                        },
                                        testTag = "payment_custom_amount_input"
                                    )

                                    Text(
                                        text = if (isHi) "भुगतान स्थिति" else "Payment Status",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = palette.inkPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        ClayFilterChip(
                                            label = if (isHi) "भुगतान पूर्ण" else "Paid",
                                            selected = paymentStatus == "Paid",
                                            onClick = { paymentStatus = "Paid" }
                                        )
                                        ClayFilterChip(
                                            label = if (isHi) "लंबित" else "Pending",
                                            selected = paymentStatus == "Pending",
                                            onClick = { paymentStatus = "Pending" }
                                        )
                                    }

                                    if (paymentMode == "UPI") {
                                        ClayTextField(
                                            value = paymentRef,
                                            onValueChange = { paymentRef = it },
                                            label = if (isHi) "UPI ट्रांज़ैक्शन संदर्भ (वैकल्पिक)" else "UPI Transaction Reference (Optional)",
                                            placeholder = if (isHi) "UTR / संदर्भ आईडी" else "UTR / Reference ID",
                                            testTag = "payment_ref_input"
                                        )
                                    }

                                    ClayTextField(
                                        value = serialNumber,
                                        onValueChange = { serialNumber = it },
                                        label = if (isHi) "लॉक सीरियल नंबर (वैकल्पिक)" else "Lock Serial Number (Optional)",
                                        placeholder = if (isHi) "उदा. ML-2026-00412" else "e.g. ML-2026-00412",
                                        testTag = "order_serial_input"
                                    )

                                    ClayTextField(
                                        value = notes,
                                        onValueChange = { notes = it },
                                        label = if (isHi) "नोट्स (वैकल्पिक)" else "Notes (Optional)",
                                        placeholder = if (isHi) "इंस्टॉलेशन नोट्स या डिस्पैच विवरण" else "Installation notes or dispatch details",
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
                                    text = s.back,
                                    onClick = { step = 2 },
                                    modifier = Modifier.weight(0.42f)
                                )
                                ClayPrimaryButton(
                                    text = if (isHi) "सारांश देखें" else "Review Summary",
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
                                    text = if (isHi) "ऑर्डर और KYC सारांश" else "Order & KYC Summary",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.inkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(12.dp))
                                if (selectedOrderItems.size > 1) {
                                    selectedOrderItems.forEach { (itemProd, itemQty) ->
                                        SummaryRow("${itemProd.name} (${itemProd.sku})", "× $itemQty")
                                    }
                                } else {
                                    val only = selectedOrderItems.firstOrNull()
                                    SummaryRow(if (isHi) "उत्पाद" else "Product", "${only?.first?.name ?: ""} × ${only?.second ?: 1}")
                                    SummaryRow("SKU", only?.first?.sku ?: "—")
                                }
                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = palette.divider)
                                SummaryRow(if (isHi) "ग्राहक" else "Customer", customerName.trim())
                                SummaryRow(if (isHi) "फ़ोन" else "Phone", phoneDigits)
                                SummaryRow(if (isHi) "आधार" else "Aadhaar", "XXXX-XXXX-${aadhaarDigits.takeLast(4)}")
                                SummaryRow(if (isHi) "ईमेल (PDF डिलीवरी)" else "Email (PDF Delivery)", emailTrimmed)
                                SummaryRow(if (isHi) "पता" else "Address", "$customerAddress, $customerCity, $customerState - $pinDigits")
                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = palette.divider)
                                val modeLabel = if (isHi && paymentMode == "Cash") "नकद" else paymentMode
                                val statusLabel = if (isHi) (if (paymentStatus == "Paid") "भुगतान पूर्ण" else "लंबित") else paymentStatus
                                SummaryRow(if (isHi) "भुगतान माध्यम" else "Payment Mode", "$modeLabel ($statusLabel)")
                                if (paymentRef.isNotBlank()) SummaryRow(if (isHi) "UPI संदर्भ" else "UPI Reference", paymentRef.trim())
                                if (serialNumber.isNotBlank()) SummaryRow(if (isHi) "सीरियल नं." else "Serial No.", serialNumber.trim())
                                SummaryRow(if (isHi) "कुल बिल राशि" else "Total Billed", PlatformUtils.formatInr(effectiveAmount))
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
                                    text = s.back,
                                    enabled = !isLoading,
                                    onClick = {
                                        onClearError()
                                        step = 3
                                    },
                                    modifier = Modifier.weight(0.42f)
                                )
                                ClayPrimaryButton(
                                    text = if (isHi) "पुष्टि करें और ऑर्डर पंच करें" else "Confirm & Punch Order",
                                    isLoading = isLoading,
                                    enabled = !isLoading && selectedOrderItems.isNotEmpty() && isKycStepValid && isPaymentStepValid,
                                    onClick = {
                                        if (selectedOrderItems.isNotEmpty()) {
                                            onClearError()
                                            onCreateMultiOrder(
                                                selectedOrderItems, effectiveAmount,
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
    val isHi = AppLocale.strings.langCode == "hi"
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
                            .background(if (isSelected) AccentOrange else palette.inputSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = if (isHi) "चयनित" else "Selected",
                                tint = Color.White,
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
                        text = if (isHi) "${product.warrantyMonths} माह वारंटी" else "${product.warrantyMonths}m Warranty",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accentPrimary,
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
                        text = if (isHi) "ऑर्डर मात्रा" else "Order Quantity",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isHi) {
                            "उप-योग: ${PlatformUtils.formatInr(product.price * quantity)}"
                        } else {
                            "Subtotal: ${PlatformUtils.formatInr(product.price * quantity)}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.accentPrimary,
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
                            contentDescription = if (isHi) "मात्रा घटाएं" else "Decrease quantity",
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
                            contentDescription = if (isHi) "मात्रा बढ़ाएं" else "Increase quantity",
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
    val isHi = AppLocale.strings.langCode == "hi"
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
                backgroundColor = if (selected) AccentOrange else palette.inputSurface,
                iconTint = if (selected) Color.White else palette.inkSecondary,
                size = 38.dp
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = if (isHi) "चयनित" else "Selected",
                    tint = palette.accentPrimary,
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
