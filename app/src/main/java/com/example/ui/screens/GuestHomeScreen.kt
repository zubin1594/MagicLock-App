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
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.api.GuestRenewInsuranceResponse
import com.example.data.api.GuestWarrantyRequest
import com.example.data.api.GuestWarrantyResponse
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayCircleIconButton
import com.example.ui.components.ClayFilterChip
import com.example.ui.components.ClayIconBadge
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.ClaySecondaryButton
import com.example.ui.components.ClayTextField
import com.example.ui.components.IndianStateDropdown
import com.example.ui.state.AiLanguageOption
import com.example.ui.state.MainUiState
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.SuccessGreen
import com.example.util.INDIAN_STATES_AND_UTS
import com.example.util.PlatformUtils
import kotlinx.coroutines.launch

private enum class GuestTab { WARRANTY, RENEW_INSURANCE, SURAKSHA }

/**
 * Guest Customer Mode (Tactile Clay Light & Dark Mode):
 * 1. Register Warranty (Website / Amazon / Flipkart -> /guest_warranty.php?action=register_warranty)
 * 2. Renew Insurance (KYC -> Cash/UPI Payment -> Download PDF / Share PDF)
 * 3. Suraksha (Voice + Text AI Assistant via /ai_chat.php)
 */
@Composable
fun GuestHomeScreen(
    uiState: MainUiState,
    onBackToLogin: () -> Unit,
    onSubmitGuestWarranty: (GuestWarrantyRequest, (GuestWarrantyResponse) -> Unit) -> Unit,
    onSubmitGuestRenewal: (GuestRenewInsuranceRequest, (GuestRenewInsuranceResponse) -> Unit) -> Unit,
    onSendAiMessage: (String, Boolean) -> Unit,
    onConsumeAutoSpeak: (String) -> Unit,
    onSelectLanguage: (AiLanguageOption) -> Unit,
    onToast: (String) -> Unit
) {
    BackHandler(onBack = onBackToLogin)

    val palette = ClayTheme.colors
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
                contentDescription = "Back to sign in",
                onClick = onBackToLogin,
                testTag = "guest_back_button"
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = "Customer Portal",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.inkPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Magic Lock Warranty, Insurance & Ask Suraksha!!!",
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
                label = "Warranty",
                selected = activeTab == GuestTab.WARRANTY,
                onClick = { activeTab = GuestTab.WARRANTY },
                modifier = Modifier.weight(1f),
                testTag = "guest_tab_warranty"
            )
            ClayFilterChip(
                label = "Insurance",
                selected = activeTab == GuestTab.RENEW_INSURANCE,
                onClick = { activeTab = GuestTab.RENEW_INSURANCE },
                modifier = Modifier.weight(1f),
                testTag = "guest_tab_insurance"
            )
            ClayFilterChip(
                label = "Ask Suraksha!!!",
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
                    isLoading = uiState.isLoading,
                    onToast = onToast,
                    onSubmit = onSubmitGuestRenewal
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
                    Text("Warranty Registered!", style = MaterialTheme.typography.titleLarge, color = palette.inkPrimary, fontWeight = FontWeight.Bold)
                    if (done.warrantyCode.isNotBlank()) {
                        Text(done.warrantyCode, style = MonoCodeStyle, color = palette.accentPrimary)
                    }
                    if (done.validUntil.isNotBlank()) {
                        Text("Valid until ${done.validUntil}", style = MaterialTheme.typography.bodySmall, color = palette.accentTeal)
                    }
                    ClaySecondaryButton(
                        text = "Register Another Lock",
                        onClick = { confirmed = null },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            return@Column
        }

        ClayCard(elevation = 10.dp, contentPadding = PaddingValues(18.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Purchase Channel", style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Website", "Amazon", "Flipkart").forEach { src ->
                        ClayFilterChip(
                            label = src,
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
                    label = "Order / Invoice Number *",
                    placeholder = "Order ID from $channel",
                    testTag = "guest_warranty_invoice"
                )
                ClayTextField(
                    value = purchaseDate,
                    onValueChange = { purchaseDate = it },
                    label = "Purchase Date (YYYY-MM-DD)",
                    placeholder = "2026-12-30"
                )
                ClayTextField(
                    value = productName,
                    onValueChange = { productName = it },
                    label = "Magic Lock Model *",
                    placeholder = "e.g. Smart Fingerprint Door Lock"
                )
                ClayTextField(
                    value = serialNumber,
                    onValueChange = { serialNumber = it },
                    label = "Lock Serial Number (Optional)",
                    placeholder = "Found on box or lock body"
                )
                ClayTextField(
                    value = customerName,
                    onValueChange = { customerName = it },
                    label = "Your Full Name *",
                    placeholder = "Full name"
                )
                ClayTextField(
                    value = customerPhone,
                    onValueChange = { customerPhone = it.filter { c -> c.isDigit() }.take(10) },
                    label = "Mobile Number (10 digits) *",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = "${phoneDigits.length}/10 digits"
                )
                ClayTextField(
                    value = customerEmail,
                    onValueChange = { customerEmail = it },
                    label = "Email (Optional)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    isError = emailTrim.isNotEmpty() && !emailOk,
                    supportingText = if (emailTrim.isNotEmpty() && !emailOk) "Must contain '@'" else null
                )
                ClayTextField(
                    value = customerAddress,
                    onValueChange = { customerAddress = it },
                    label = "Address *",
                    singleLine = false,
                    maxLines = 2
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ClayTextField(
                        value = customerCity,
                        onValueChange = { customerCity = it },
                        label = "City *",
                        modifier = Modifier.weight(1.1f)
                    )
                    ClayTextField(
                        value = customerPin,
                        onValueChange = { customerPin = it.filter { c -> c.isDigit() }.take(6) },
                        label = "PIN (6 digits) *",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.9f)
                    )
                }
                IndianStateDropdown(
                    label = "State / Union Territory *",
                    selectedState = customerState,
                    options = INDIAN_STATES_AND_UTS,
                    onSelect = { customerState = it }
                )

                ClayPrimaryButton(
                    text = "Register Warranty",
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
    onToast: (String) -> Unit,
    onSubmit: (GuestRenewInsuranceRequest, (GuestRenewInsuranceResponse) -> Unit) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = ClayTheme.colors
    var step by remember { mutableIntStateOf(1) }
    var existingPolicy by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var aadhaar by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("Maharashtra") }

    var paymentMode by remember { mutableStateOf("UPI") }
    var amountText by remember { mutableStateOf("1499") }
    var paymentRef by remember { mutableStateOf("") }
    var renewed by remember { mutableStateOf<GuestRenewInsuranceResponse?>(null) }

    val phoneDigits = phone.filter { it.isDigit() }
    val aadhaarDigits = aadhaar.filter { it.isDigit() }
    val pinDigits = pin.filter { it.isDigit() }
    val emailTrim = email.trim()
    val isEmailValid = PlatformUtils.isValidEmail(emailTrim)
    val kycValid = existingPolicy.trim().length >= 3 &&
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
        val done = renewed
        if (done != null) {
            val pdfUrl = ApiConfig.insurancePdfUrl(done.pdfUrl, done.pdfToken, baseUrl)
            ClayCard(elevation = 10.dp, contentPadding = PaddingValues(20.dp)) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ClayIconBadge(icon = Icons.Rounded.Shield, backgroundColor = DeepTeal, size = 54.dp)
                    Text("Insurance Renewed!", style = MaterialTheme.typography.titleLarge, color = palette.inkPrimary, fontWeight = FontWeight.Bold)
                    Text("Policy #${done.policyNumber}", style = MonoCodeStyle, color = palette.accentPrimary)
                    if (done.endDate.isNotBlank()) {
                        Text("Valid until ${done.endDate}", style = MaterialTheme.typography.bodySmall, color = palette.inkSecondary)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (pdfUrl.isNotBlank()) {
                            ClayPrimaryButton(
                                text = "Download PDF",
                                icon = Icons.Rounded.Download,
                                onClick = {
                                    val ok = PlatformUtils.downloadFileToStorage(
                                        context = context,
                                        url = pdfUrl,
                                        fileName = "MagicLock_Policy_${done.policyNumber}.pdf",
                                        title = "Magic Lock Policy ${done.policyNumber}"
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
                                        subject = "Magic Lock Policy ${done.policyNumber}",
                                        fallbackMessage = "Magic Lock Renewed Policy #${done.policyNumber}\nValid until: ${done.endDate}\nPDF: $pdfUrl"
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    ClaySecondaryButton(
                        text = "Start New Renewal",
                        onClick = {
                            renewed = null
                            step = 1
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            return@Column
        }

        ClayCard(elevation = 10.dp, contentPadding = PaddingValues(18.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (step == 1) "Step 1 of 2 · Policy & KYC Verification" else "Step 2 of 2 · Payment (Cash / UPI)",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.accentPrimary,
                    fontWeight = FontWeight.Bold
                )

                if (step == 1) {
                    ClayTextField(
                        value = existingPolicy,
                        onValueChange = { existingPolicy = it },
                        label = "Existing Policy or Order Number *",
                        placeholder = "POL-... or ORD-..."
                    )
                    ClayTextField(value = name, onValueChange = { name = it }, label = "Full Name *")
                    ClayTextField(
                        value = phone,
                        onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                        label = "Mobile Number (10 digits) *",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        supportingText = "${phoneDigits.length}/10 digits"
                    )
                    ClayTextField(
                        value = aadhaar,
                        onValueChange = { aadhaar = it.filter { c -> c.isDigit() }.take(12) },
                        label = "Aadhaar Number (12 digits) *",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        supportingText = "${aadhaarDigits.length}/12 digits"
                    )
                    ClayTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = "Email Address (For Policy PDF) *",
                        placeholder = "customer@example.com",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        isError = email.isNotEmpty() && !isEmailValid,
                        supportingText = if (email.isNotEmpty() && !isEmailValid) {
                            "Enter a valid email address"
                        } else {
                            "Required — renewed policy PDF will be emailed here"
                        }
                    )
                    ClayTextField(value = address, onValueChange = { address = it }, label = "Address *", singleLine = false, maxLines = 2)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ClayTextField(value = city, onValueChange = { city = it }, label = "City *", modifier = Modifier.weight(1.1f))
                        ClayTextField(
                            value = pin,
                            onValueChange = { pin = it.filter { c -> c.isDigit() }.take(6) },
                            label = "PIN (6 digits) *",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(0.9f)
                        )
                    }
                    IndianStateDropdown(
                        label = "State / Union Territory *",
                        selectedState = state,
                        options = INDIAN_STATES_AND_UTS,
                        onSelect = { state = it }
                    )
                    ClayPrimaryButton(
                        text = "Continue to Payment",
                        enabled = kycValid,
                        onClick = { step = 2 },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "guest_renew_step1_continue"
                    )
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ClayFilterChip(label = "UPI", selected = paymentMode == "UPI", onClick = { paymentMode = "UPI" })
                        ClayFilterChip(label = "Cash", selected = paymentMode == "Cash", onClick = { paymentMode = "Cash" })
                    }
                    ClayTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = "Renewal Premium (₹) *",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    ClayTextField(
                        value = paymentRef,
                        onValueChange = { paymentRef = it },
                        label = if (paymentMode == "UPI") "UPI Transaction ID *" else "Receipt Note (Optional)"
                    )
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    val payOk = amt > 0.0 && (paymentMode == "Cash" || paymentRef.trim().length >= 3)

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        ClaySecondaryButton(text = "Back", onClick = { step = 1 }, modifier = Modifier.weight(0.45f))
                        ClayPrimaryButton(
                            text = "Renew Insurance",
                            isLoading = isLoading,
                            enabled = !isLoading && payOk,
                            onClick = {
                                onSubmit(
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
                                        paymentMode = paymentMode,
                                        paymentRef = paymentRef.trim(),
                                        premiumAmount = amt
                                    )
                                ) { res -> renewed = res }
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "guest_renew_submit_button"
                        )
                    }
                }
            }
        }
    }
}
