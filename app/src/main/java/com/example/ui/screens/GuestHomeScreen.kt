package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.api.ApiConfig
import com.example.data.api.GuestRenewInsuranceRequest
import com.example.data.api.GuestWarrantyRequest
import com.example.data.api.GuestWarrantyResponse
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayCircleIconButton
import com.example.ui.components.ClayFilterChip
import com.example.ui.components.ClayIconBadge
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.ClaySecondaryButton
import com.example.ui.components.ClayTextField
import com.example.ui.components.FixedInsuranceChargeCard
import com.example.ui.components.IndianStateDropdown
import com.example.ui.components.PaymentStatusBadge
import com.example.ui.i18n.AppLocale
import com.example.ui.state.AiLanguageOption
import com.example.ui.state.FIXED_INSURANCE_RENEWAL_AMOUNT_INR
import com.example.ui.state.MainUiState
import com.example.ui.state.RazorpayFlowOrigin
import com.example.ui.state.RazorpayUiState
import com.example.ui.state.RazorpayVerifiedReceipt
import com.example.ui.theme.AccentCrimson
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.SuccessGreen
import com.example.util.INDIAN_STATES_AND_UTS
import com.example.util.PlatformUtils
import kotlinx.coroutines.launch

private enum class GuestTab { WARRANTY, RENEW_INSURANCE, SURAKSHA }

/**
 * Guest Customer Mode (Tactile Clay Light & Dark Mode):
 * 1. Register Warranty (Website / Amazon / Flipkart -> /guest_warranty.php?action=register_warranty)
 * 2. Renew Insurance (KYC -> Fixed ₹149 Razorpay Checkout -> Verified Receipt & Policy PDF)
 * 3. Suraksha (Voice + Text AI Assistant via /ai_chat.php)
 */
@Composable
fun GuestHomeScreen(
    uiState: MainUiState,
    onBackToLogin: () -> Unit,
    onSubmitGuestWarranty: (GuestWarrantyRequest, (GuestWarrantyResponse) -> Unit) -> Unit,
    onPayGuestRenewal: (GuestRenewInsuranceRequest) -> Unit,
    onSendAiMessage: (String, Boolean) -> Unit,
    onConsumeAutoSpeak: (String) -> Unit,
    onSelectLanguage: (AiLanguageOption) -> Unit,
    onToast: (String) -> Unit
) {
    BackHandler(onBack = onBackToLogin)

    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"
    var activeTab by remember { mutableStateOf(GuestTab.WARRANTY) }
    val statusPad = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = statusPad, bottom = navPad),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ClayCircleIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = if (isHi) "साइन इन पर वापस जाएं" else "Back to sign in",
                onClick = onBackToLogin,
                testTag = "guest_back_button"
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = if (isHi) "ग्राहक पोर्टल" else "Customer Portal",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.inkPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isHi) "मैजिक लॉक वारंटी, बीमा और Ask Suraksha!!!" else "Magic Lock Warranty, Insurance & Ask Suraksha!!!",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ClayFilterChip(
                label = if (isHi) "वारंटी" else "Warranty",
                selected = activeTab == GuestTab.WARRANTY,
                onClick = { activeTab = GuestTab.WARRANTY },
                modifier = Modifier.weight(1f),
                testTag = "guest_tab_warranty"
            )
            ClayFilterChip(
                label = if (isHi) "बीमा" else "Insurance",
                selected = activeTab == GuestTab.RENEW_INSURANCE,
                onClick = { activeTab = GuestTab.RENEW_INSURANCE },
                modifier = Modifier.weight(1f),
                testTag = "guest_tab_insurance"
            )
            ClayFilterChip(
                label = s.askSurakshaTitle,
                selected = activeTab == GuestTab.SURAKSHA,
                onClick = { activeTab = GuestTab.SURAKSHA },
                modifier = Modifier.weight(1.25f),
                testTag = "guest_tab_ai"
            )
        }

        Spacer(Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            when (activeTab) {
                GuestTab.WARRANTY -> GuestWarrantyForm(
                    isLoading = uiState.isLoading,
                    onSubmit = onSubmitGuestWarranty
                )
                GuestTab.RENEW_INSURANCE -> GuestInsuranceRenewalFlow(
                    baseUrl = uiState.session.baseUrl,
                    isLoading = uiState.isLoading ||
                        uiState.razorpayState is RazorpayUiState.CreatingOrder ||
                        uiState.razorpayState is RazorpayUiState.Verifying,
                    razorpayState = uiState.razorpayState,
                    onToast = onToast,
                    onContinueToPay = onPayGuestRenewal
                )
                GuestTab.SURAKSHA -> AiAssistantScreen(
                    uiState = uiState,
                    embeddedInGuest = true,
                    onSendMessage = onSendAiMessage,
                    onConsumeAutoSpeak = onConsumeAutoSpeak,
                    onSelectLanguage = onSelectLanguage,
                    onToast = onToast
                )
            }
        }
    }
}

@Composable
private fun GuestWarrantyForm(
    isLoading: Boolean,
    onSubmit: (GuestWarrantyRequest, (GuestWarrantyResponse) -> Unit) -> Unit
) {
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"
    var channel by remember { mutableStateOf("Website") }
    var invoiceNumber by remember { mutableStateOf("") }
    var purchaseDate by remember { mutableStateOf("") }
    var productName by remember { mutableStateOf("") }
    var serialNumber by remember { mutableStateOf("") }
    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var customerEmail by remember { mutableStateOf("") }
    var customerAddress by remember { mutableStateOf("") }
    var customerCity by remember { mutableStateOf("") }
    var customerPin by remember { mutableStateOf("") }
    var customerState by remember { mutableStateOf("Maharashtra") }
    var confirmed by remember { mutableStateOf<GuestWarrantyResponse?>(null) }

    val phoneDigits = customerPhone.filter { it.isDigit() }
    val pinDigits = customerPin.filter { it.isDigit() }
    val emailTrim = customerEmail.trim()
    val emailOk = emailTrim.isEmpty() || emailTrim.contains("@")
    val isValid = invoiceNumber.trim().length >= 3 &&
        productName.trim().length >= 2 &&
        customerName.trim().length >= 2 &&
        phoneDigits.length == 10 &&
        emailOk &&
        customerAddress.trim().length >= 4 &&
        customerCity.trim().length >= 2 &&
        pinDigits.length == 6 &&
        customerState in INDIAN_STATES_AND_UTS

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 640.dp)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        val done = confirmed
        if (done != null) {
            ClayCard(elevation = 10.dp, contentPadding = PaddingValues(20.dp)) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ClayIconBadge(icon = Icons.Rounded.VerifiedUser, backgroundColor = SuccessGreen, size = 54.dp)
                    Text(
                        if (isHi) "वारंटी पंजीकृत हो गई!" else "Warranty Registered!",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    if (done.warrantyCode.isNotBlank()) {
                        Text(done.warrantyCode, style = MonoCodeStyle, color = palette.accentPrimary)
                    }
                    if (done.validUntil.isNotBlank()) {
                        Text(
                            if (isHi) "${done.validUntil} तक मान्य" else "Valid until ${done.validUntil}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.accentPrimary
                        )
                    }
                    ClaySecondaryButton(
                        text = if (isHi) "अन्य लॉक पंजीकृत करें" else "Register Another Lock",
                        onClick = { confirmed = null },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            return@Column
        }

        ClayCard(elevation = 10.dp, contentPadding = PaddingValues(18.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    if (isHi) "खरीद का माध्यम" else "Purchase Channel",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.inkPrimary,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Website", "Amazon", "Flipkart").forEach { src ->
                        val srcLabel = if (isHi && src == "Website") "वेबसाइट" else src
                        ClayFilterChip(
                            label = srcLabel,
                            selected = channel == src,
                            onClick = { channel = src },
                            modifier = Modifier.weight(1f),
                            testTag = "warranty_channel_${src.lowercase()}"
                        )
                    }
                }

                ClayTextField(
                    value = invoiceNumber,
                    onValueChange = { invoiceNumber = it },
                    label = if (isHi) "ऑर्डर / इनवॉइस नंबर *" else "Order / Invoice Number *",
                    placeholder = if (isHi) "$channel से ऑर्डर आईडी" else "Order ID from $channel",
                    testTag = "guest_warranty_invoice"
                )
                ClayTextField(
                    value = purchaseDate,
                    onValueChange = { purchaseDate = it },
                    label = if (isHi) "खरीद की तारीख (YYYY-MM-DD)" else "Purchase Date (YYYY-MM-DD)",
                    placeholder = "2026-12-30"
                )
                ClayTextField(
                    value = productName,
                    onValueChange = { productName = it },
                    label = if (isHi) "मैजिक लॉक मॉडल *" else "Magic Lock Model *",
                    placeholder = if (isHi) "उदा. स्मार्ट फिंगरप्रिंट डोर लॉक" else "e.g. Smart Fingerprint Door Lock"
                )
                ClayTextField(
                    value = serialNumber,
                    onValueChange = { serialNumber = it },
                    label = if (isHi) "लॉक सीरियल नंबर (वैकल्पिक)" else "Lock Serial Number (Optional)",
                    placeholder = if (isHi) "बॉक्स या लॉक बॉडी पर लिखा होता है" else "Found on box or lock body"
                )
                ClayTextField(
                    value = customerName,
                    onValueChange = { customerName = it },
                    label = if (isHi) "आपका पूरा नाम *" else "Your Full Name *",
                    placeholder = if (isHi) "पूरा नाम" else "Full name"
                )
                ClayTextField(
                    value = customerPhone,
                    onValueChange = { customerPhone = it.filter { c -> c.isDigit() }.take(10) },
                    label = if (isHi) "मोबाइल नंबर (10 अंक) *" else "Mobile Number (10 digits) *",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = if (isHi) "${phoneDigits.length}/10 अंक" else "${phoneDigits.length}/10 digits"
                )
                ClayTextField(
                    value = customerEmail,
                    onValueChange = { customerEmail = it },
                    label = if (isHi) "ईमेल (वैकल्पिक)" else "Email (Optional)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    isError = emailTrim.isNotEmpty() && !emailOk,
                    supportingText = if (emailTrim.isNotEmpty() && !emailOk) {
                        if (isHi) "'@' होना आवश्यक है" else "Must contain '@'"
                    } else null
                )
                ClayTextField(
                    value = customerAddress,
                    onValueChange = { customerAddress = it },
                    label = if (isHi) "पता *" else "Address *",
                    singleLine = false,
                    maxLines = 2
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ClayTextField(
                        value = customerCity,
                        onValueChange = { customerCity = it },
                        label = if (isHi) "शहर *" else "City *",
                        modifier = Modifier.weight(1.1f)
                    )
                    ClayTextField(
                        value = customerPin,
                        onValueChange = { customerPin = it.filter { c -> c.isDigit() }.take(6) },
                        label = if (isHi) "पिन (6 अंक) *" else "PIN (6 digits) *",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.9f)
                    )
                }
                IndianStateDropdown(
                    label = if (isHi) "राज्य / केंद्र शासित प्रदेश *" else "State / Union Territory *",
                    selectedState = customerState,
                    options = INDIAN_STATES_AND_UTS,
                    onSelect = { customerState = it }
                )

                ClayPrimaryButton(
                    text = if (isHi) "वारंटी पंजीकृत करें" else "Register Warranty",
                    isLoading = isLoading,
                    enabled = !isLoading && isValid,
                    onClick = {
                        onSubmit(
                            GuestWarrantyRequest(
                                purchaseChannel = channel,
                                invoiceNumber = invoiceNumber.trim(),
                                purchaseDate = purchaseDate.trim(),
                                productName = productName.trim(),
                                serialNumber = serialNumber.trim(),
                                customerName = customerName.trim(),
                                customerPhone = phoneDigits,
                                customerEmail = emailTrim,
                                customerAddress = customerAddress.trim(),
                                customerCity = customerCity.trim(),
                                customerPin = pinDigits,
                                customerState = customerState
                            )
                        ) { res -> confirmed = res }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "guest_register_warranty_button"
                )
            }
        }
    }
}

@Composable
private fun GuestInsuranceRenewalFlow(
    baseUrl: String,
    isLoading: Boolean,
    razorpayState: RazorpayUiState,
    onToast: (String) -> Unit,
    onContinueToPay: (GuestRenewInsuranceRequest) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"

    var existingPolicy by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var aadhaar by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("Maharashtra") }
    var verifiedReceipt by remember { mutableStateOf<RazorpayVerifiedReceipt?>(null) }

    LaunchedEffect(razorpayState) {
        if (razorpayState is RazorpayUiState.Success && razorpayState.receipt.origin == RazorpayFlowOrigin.GUEST) {
            verifiedReceipt = razorpayState.receipt
        }
    }

    val phoneDigits = phone.filter { it.isDigit() }
    val aadhaarDigits = aadhaar.filter { it.isDigit() }
    val pinDigits = pin.filter { it.isDigit() }
    val emailTrim = email.trim()
    val isEmailValid = PlatformUtils.isValidEmail(emailTrim)
    val formValid = existingPolicy.trim().length >= 3 &&
        name.trim().length >= 2 &&
        phoneDigits.length == 10 &&
        aadhaarDigits.length == 12 &&
        isEmailValid &&
        address.trim().length >= 4 &&
        city.trim().length >= 2 &&
        pinDigits.length == 6 &&
        state in INDIAN_STATES_AND_UTS

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 640.dp)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        val done = verifiedReceipt
        if (done != null) {
            val pdfUrl = ApiConfig.insurancePdfUrl(done.pdfUrl, done.pdfToken, baseUrl)
            ClayCard(elevation = 10.dp, contentPadding = PaddingValues(20.dp)) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ClayIconBadge(icon = Icons.Rounded.Shield, backgroundColor = AccentCrimson, size = 54.dp)
                    PaymentStatusBadge(status = done.paymentStatus)
                    Text(
                        if (isHi) "बीमा नवीनीकृत हो गया!" else "Insurance Renewed!",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    if (done.policyNumber.isNotBlank()) {
                        Text(
                            if (isHi) "पॉलिसी #${done.policyNumber}" else "Policy #${done.policyNumber}",
                            style = MonoCodeStyle,
                            color = palette.accentPrimary
                        )
                    }
                    Text(
                        text = if (isHi) "भुगतान आईडी: ${done.razorpayPaymentId}" else "Payment ID: ${done.razorpayPaymentId}",
                        style = MonoCodeStyle,
                        color = palette.inkPrimary
                    )
                    if (done.endDate.isNotBlank()) {
                        Text(
                            if (isHi) "${done.endDate} तक मान्य" else "Valid until ${done.endDate}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                    }
                    if (pdfUrl.isNotBlank()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ClayPrimaryButton(
                                text = s.downloadPdf,
                                icon = Icons.Rounded.Download,
                                onClick = {
                                    val tag = done.policyNumber.ifBlank { done.razorpayPaymentId }
                                    val ok = PlatformUtils.downloadFileToStorage(
                                        context = context,
                                        url = pdfUrl,
                                        fileName = "MagicLock_Policy_$tag.pdf",
                                        title = "Magic Lock Policy $tag"
                                    )
                                    onToast(
                                        if (ok) {
                                            if (isHi) "पॉलिसी PDF डाउनलोड हो रही है..." else "Downloading policy PDF..."
                                        } else {
                                            if (isHi) "पॉलिसी PDF खुल रही है..." else "Opening policy PDF..."
                                        }
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                            ClaySecondaryButton(
                                text = s.sharePdf,
                                icon = Icons.Rounded.Share,
                                onClick = {
                                    scope.launch {
                                        val tag = done.policyNumber.ifBlank { done.razorpayPaymentId }
                                        PlatformUtils.downloadAndSharePdf(
                                            context = context,
                                            pdfUrl = pdfUrl,
                                            fileName = "MagicLock_Policy_$tag.pdf",
                                            subject = "Magic Lock Policy $tag",
                                            fallbackMessage = "Magic Lock Renewed Policy #${done.policyNumber}\nPayment ID: ${done.razorpayPaymentId}\nValid until: ${done.endDate}\nPDF: $pdfUrl"
                                        )
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    ClaySecondaryButton(
                        text = if (isHi) "नया नवीनीकरण शुरू करें" else "Start New Renewal",
                        onClick = { verifiedReceipt = null },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "guest_start_new_renewal_button"
                    )
                }
            }
            return@Column
        }

        ClayCard(elevation = 10.dp, contentPadding = PaddingValues(18.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (isHi) "बीमा नवीनीकरण · पॉलिसी और ग्राहक विवरण" else "Insurance Renewal · Policy & Customer Details",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.accentPrimary,
                    fontWeight = FontWeight.Bold
                )

                ClayTextField(
                    value = existingPolicy,
                    onValueChange = { existingPolicy = it },
                    label = if (isHi) "मौजूदा पॉलिसी या ऑर्डर नंबर *" else "Existing Policy or Order Number *",
                    placeholder = "POL-... / ORD-...",
                    testTag = "guest_renew_policy_input"
                )
                ClayTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = if (isHi) "पूरा नाम *" else "Full Name *",
                    testTag = "guest_renew_name_input"
                )
                ClayTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                    label = if (isHi) "मोबाइल नंबर (10 अंक) *" else "Mobile Number (10 digits) *",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = if (isHi) "${phoneDigits.length}/10 अंक" else "${phoneDigits.length}/10 digits",
                    testTag = "guest_renew_phone_input"
                )
                ClayTextField(
                    value = aadhaar,
                    onValueChange = { aadhaar = it.filter { c -> c.isDigit() }.take(12) },
                    label = if (isHi) "आधार नंबर (12 अंक) *" else "Aadhaar Number (12 digits) *",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = if (isHi) "${aadhaarDigits.length}/12 अंक" else "${aadhaarDigits.length}/12 digits",
                    testTag = "guest_renew_aadhaar_input"
                )
                ClayTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = if (isHi) "ईमेल पता (पॉलिसी PDF के लिए) *" else "Email Address (For Policy PDF) *",
                    placeholder = "customer@example.com",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    isError = email.isNotEmpty() && !isEmailValid,
                    supportingText = if (email.isNotEmpty() && !isEmailValid) {
                        if (isHi) "मान्य ईमेल पता दर्ज करें" else "Enter a valid email address"
                    } else {
                        if (isHi) "आवश्यक — नवीनीकृत पॉलिसी PDF यहाँ ईमेल की जाएगी" else "Required — renewed policy PDF will be emailed here"
                    },
                    testTag = "guest_renew_email_input"
                )
                ClayTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = if (isHi) "पता *" else "Address *",
                    singleLine = false,
                    maxLines = 2,
                    testTag = "guest_renew_address_input"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ClayTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = if (isHi) "शहर *" else "City *",
                        modifier = Modifier.weight(1.1f),
                        testTag = "guest_renew_city_input"
                    )
                    ClayTextField(
                        value = pin,
                        onValueChange = { pin = it.filter { c -> c.isDigit() }.take(6) },
                        label = if (isHi) "पिन (6 अंक) *" else "PIN (6 digits) *",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.9f),
                        testTag = "guest_renew_pin_input"
                    )
                }
                IndianStateDropdown(
                    label = if (isHi) "राज्य / केंद्र शासित प्रदेश *" else "State / Union Territory *",
                    selectedState = state,
                    options = INDIAN_STATES_AND_UTS,
                    onSelect = { state = it }
                )

                // Strictly non-editable / read-only Fixed Charge ₹149 summary card
                FixedInsuranceChargeCard(testTag = "guest_fixed_charge_card")

                ClayPrimaryButton(
                    text = if (isHi) {
                        "भुगतान जारी रखें (₹$FIXED_INSURANCE_RENEWAL_AMOUNT_INR)"
                    } else {
                        "Continue to Pay (₹$FIXED_INSURANCE_RENEWAL_AMOUNT_INR)"
                    },
                    icon = Icons.Rounded.Lock,
                    isLoading = isLoading,
                    enabled = !isLoading && formValid,
                    onClick = {
                        onContinueToPay(
                            GuestRenewInsuranceRequest(
                                existingPolicyOrOrder = existingPolicy.trim(),
                                customerName = name.trim(),
                                customerPhone = phoneDigits,
                                customerAadhaar = aadhaarDigits,
                                customerEmail = emailTrim,
                                customerAddress = address.trim(),
                                customerCity = city.trim(),
                                customerPin = pinDigits,
                                customerState = state,
                                paymentMode = "Razorpay",
                                paymentRef = "PENDING",
                                premiumAmount = FIXED_INSURANCE_RENEWAL_AMOUNT_INR.toDouble()
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "guest_insurance_pay_149_button"
                )
            }
        }
    }
}
