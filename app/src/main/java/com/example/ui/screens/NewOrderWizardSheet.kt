package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.api.CreateOrderResponse
import com.example.data.api.ProductItem
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlossyRedButton
import com.example.ui.components.IndianStateDropdown
import com.example.ui.components.InrText
import com.example.ui.components.ProductThumb
import com.example.ui.components.SquareShape0
import com.example.ui.components.SquareShape2
import com.example.ui.components.brutalTextFieldColors
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrutalBackdropScrim
import com.example.ui.theme.BrutalBorder
import com.example.ui.theme.BrutalBorderStrong
import com.example.ui.theme.CharcoalHigh
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CoolGrey
import com.example.ui.theme.GlossyRed
import com.example.ui.theme.ModalOpaqueBg
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.NeonAquaSoft
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WhatsAppGreen
import com.example.util.PlatformUtils

private val PHONE_REGEX = Regex("^[0-9]{10}$")
private val AADHAAR_REGEX = Regex("^[0-9]{12}$")
private val PIN_REGEX = Regex("^[0-9]{6}$")
private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

/**
 * Dark Mode Neo-Brutalist New Order Wizard with:
 * - Solid opaque #0D0D10 surface + rgba(0,0,0,0.85) scrim
 * - Hard Step Blocking with strict KYC validation (10-digit phone, 12-digit Aadhaar, optional email w/ @, 6-digit PIN)
 * - Payment Mode strictly CASH or UPI only + Editable Custom "Amount Charged (₹)" field
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewOrderWizardSheet(
    products: List<ProductItem>,
    defaultState: String = "Maharashtra",
    onDismiss: () -> Unit,
    onCreateOrder: (
        product: ProductItem,
        quantity: Int,
        amountCharged: Double,
        customerName: String,
        customerPhone: String,
        customerEmail: String,
        customerAddress: String,
        customerCity: String,
        customerPin: String,
        customerState: String,
        customerAadhaar: String,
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
    val navPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var step by remember { mutableIntStateOf(1) }
    var selectedProduct by remember(products) { mutableStateOf(products.firstOrNull()) }
    var qty by remember { mutableIntStateOf(1) }

    // Step 2: Customer KYC + Address
    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var customerAadhaar by remember { mutableStateOf("") }
    var customerEmail by remember { mutableStateOf("") }
    var customerAddress by remember { mutableStateOf("") }
    var customerCity by remember { mutableStateOf("") }
    var customerPin by remember { mutableStateOf("") }
    var customerState by remember { mutableStateOf(defaultState.ifBlank { "Maharashtra" }) }
    var serialNumber by remember { mutableStateOf("") }
    var showStep2Errors by remember { mutableStateOf(false) }

    // Step 3: Payment Mode (CASH / UPI ONLY) + Custom Amount Charged
    var paymentMode by remember { mutableStateOf("CASH") }
    var paymentStatus by remember { mutableStateOf("Paid") }
    var customAmountText by remember { mutableStateOf("") }
    var paymentRef by remember { mutableStateOf("") }
    var amountError by remember { mutableStateOf<String?>(null) }

    var createdResult by remember { mutableStateOf<CreateOrderResponse?>(null) }

    // Validation predicates for hard step blocking
    val nameErr = if (showStep2Errors && customerName.trim().isEmpty()) "Customer name is required" else null
    val phoneErr = if (showStep2Errors && !PHONE_REGEX.matches(customerPhone)) "Enter strictly 10 numeric digits" else null
    val aadhaarErr = if (showStep2Errors && !AADHAAR_REGEX.matches(customerAadhaar)) "Enter strictly 12 numeric digits" else null
    val emailTrimmed = customerEmail.trim()
    val emailErr = if (showStep2Errors && emailTrimmed.isNotEmpty() && !EMAIL_REGEX.matches(emailTrimmed)) "Enter a valid email containing @ and domain" else null
    val addrErr = if (showStep2Errors && customerAddress.trim().isEmpty()) "Address is required" else null
    val cityErr = if (showStep2Errors && customerCity.trim().isEmpty()) "City is required" else null
    val pinErr = if (showStep2Errors && !PIN_REGEX.matches(customerPin)) "Enter strictly 6 numeric digits" else null
    val stateErr = if (showStep2Errors && customerState.trim().isEmpty()) "Select a state" else null

    fun isStep2Valid(): Boolean =
        customerName.trim().isNotEmpty() &&
            PHONE_REGEX.matches(customerPhone) &&
            AADHAAR_REGEX.matches(customerAadhaar) &&
            (emailTrimmed.isEmpty() || EMAIL_REGEX.matches(emailTrimmed)) &&
            customerAddress.trim().isNotEmpty() &&
            customerCity.trim().isNotEmpty() &&
            PIN_REGEX.matches(customerPin) &&
            customerState.trim().isNotEmpty()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ModalOpaqueBg,
        scrimColor = BrutalBackdropScrim,
        shape = SquareShape0,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .width(44.dp)
                    .height(4.dp)
                    .background(NeonAqua)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, BrutalBorderStrong, SquareShape0)
                .heightIn(max = 680.dp)
        ) {
            if (createdResult != null) {
                val res = createdResult!!
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                        .padding(bottom = navPad),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .background(NeonAquaSoft, SquareShape2)
                            .border(2.dp, NeonAqua, SquareShape2),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = NeonAqua, modifier = Modifier.size(34.dp))
                    }
                    Text("ORDER & POLICY ISSUED", style = MaterialTheme.typography.headlineMedium, color = PureWhite, fontWeight = FontWeight.ExtraBold)
                    Text("ORDER: ${res.orderNumber}\nPOLICY: ${res.policyNumber}", style = MaterialTheme.typography.bodyMedium, color = NeonAqua)
                    InrText(amount = res.amountCharged, color = PureWhite, fontSize = 26)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { PlatformUtils.openUrl(context, res.pdfUrl) },
                            shape = SquareShape2,
                            border = BorderStroke(2.dp, NeonAqua),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = NeonAqua, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("PDF", color = NeonAqua, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                PlatformUtils.openWhatsApp(
                                    context,
                                    customerPhone,
                                    "Your Magic Lock Order ${res.orderNumber} is confirmed! New India Assurance Policy: ${res.policyNumber}. PDF: ${res.pdfUrl}"
                                )
                            },
                            shape = SquareShape2,
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = ObsidianBg),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("WHATSAPP", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    GlossyRedButton(text = "Done", onClick = onDismiss, modifier = Modifier.fillMaxWidth())
                }
                return@ModalBottomSheet
            }

            // Header + Square Step Indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        when (step) {
                            1 -> "SELECT PRODUCT"
                            2 -> "CUSTOMER KYC"
                            else -> "PAYMENT & AMOUNT"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text("STEP $step OF 3", style = MaterialTheme.typography.labelSmall, color = NeonAqua)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..3).forEach { i ->
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (i == step) 26.dp else 12.dp)
                                .background(if (i <= step) (if (i == step) GlossyRed else NeonAqua) else BrutalBorderStrong)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(BrutalBorder)
            )

            // Body
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (step) {
                    1 -> {
                        if (products.isEmpty()) {
                            EmptyStateCard(
                                title = "NO PRODUCTS LOADED",
                                subtitle = "Ensure your live API (/products.php) returns products.",
                                icon = Icons.Rounded.Storefront,
                                accentColor = GlossyRed
                            )
                        } else {
                            products.forEach { prod ->
                                TactileProductSquareCard(
                                    product = prod,
                                    selected = selectedProduct?.id == prod.id,
                                    onSelect = { selectedProduct = prod }
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(CharcoalHigh, SquareShape2)
                                    .border(2.dp, BrutalBorderStrong, SquareShape2)
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text("QUANTITY", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { if (qty > 1) qty-- }) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity", tint = NeonAqua)
                                    }
                                    Text("$qty", style = MaterialTheme.typography.titleMedium, color = NeonAqua, modifier = Modifier.padding(horizontal = 10.dp))
                                    IconButton(onClick = { qty++ }) {
                                        Icon(Icons.Rounded.Add, contentDescription = "Increase quantity", tint = NeonAqua)
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        ValidatedField(
                            value = customerName,
                            onValueChange = { customerName = it },
                            label = "CUSTOMER FULL NAME *",
                            error = nameErr
                        )
                        ValidatedField(
                            value = customerPhone,
                            onValueChange = { raw -> customerPhone = raw.filter { it.isDigit() }.take(10) },
                            label = "PHONE NUMBER (10 DIGITS) *",
                            keyboardType = KeyboardType.Number,
                            error = phoneErr
                        )
                        ValidatedField(
                            value = customerAadhaar,
                            onValueChange = { raw -> customerAadhaar = raw.filter { it.isDigit() }.take(12) },
                            label = "AADHAAR NUMBER (12 DIGITS) *",
                            keyboardType = KeyboardType.Number,
                            error = aadhaarErr
                        )
                        ValidatedField(
                            value = customerEmail,
                            onValueChange = { customerEmail = it },
                            label = "EMAIL ADDRESS (OPTIONAL)",
                            keyboardType = KeyboardType.Email,
                            error = emailErr
                        )
                        ValidatedField(
                            value = customerAddress,
                            onValueChange = { customerAddress = it },
                            label = "INSTALLATION ADDRESS *",
                            singleLine = false,
                            error = addrErr
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            ValidatedField(
                                value = customerCity,
                                onValueChange = { customerCity = it },
                                label = "CITY *",
                                error = cityErr,
                                modifier = Modifier.weight(1f)
                            )
                            ValidatedField(
                                value = customerPin,
                                onValueChange = { raw -> customerPin = raw.filter { it.isDigit() }.take(6) },
                                label = "6-DIGIT PIN *",
                                keyboardType = KeyboardType.Number,
                                error = pinErr,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        IndianStateDropdown(
                            selectedState = customerState,
                            onStateSelected = { customerState = it },
                            label = "INDIAN STATE / UT *",
                            isError = stateErr != null
                        )
                        if (stateErr != null) {
                            Text(stateErr, color = GlossyRed, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                        ValidatedField(
                            value = serialNumber,
                            onValueChange = { serialNumber = it },
                            label = "LOCK SERIAL NUMBER (OPTIONAL)",
                            error = null
                        )
                    }

                    else -> {
                        val prod = selectedProduct
                        if (prod != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(BrandTeal.copy(alpha = 0.35f), SquareShape2)
                                    .border(2.dp, NeonAqua, SquareShape2)
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("${prod.name} × $qty", style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                                Text(
                                    "Catalog Total: ${PlatformUtils.formatInr(prod.price * qty)}  •  GST ${prod.gstPercent.toInt()}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NeonAqua
                                )
                            }
                        }

                        // Editable Custom Amount Charged Field
                        OutlinedTextField(
                            value = customAmountText,
                            onValueChange = { raw ->
                                customAmountText = raw.filter { it.isDigit() || it == '.' }
                                amountError = null
                            },
                            label = { Text("AMOUNT CHARGED (₹) *") },
                            isError = amountError != null,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = SquareShape2,
                            colors = brutalTextFieldColors(isError = amountError != null),
                            modifier = Modifier.fillMaxWidth().testTag("custom_amount_input")
                        )
                        if (amountError != null) {
                            Text(amountError!!, color = GlossyRed, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }

                        Text("PAYMENT MODE (SELECT ONE)", style = MaterialTheme.typography.labelSmall, color = CoolGrey, fontWeight = FontWeight.Bold)
                        // Strictly ONLY 2 square options: CASH and UPI
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("CASH", "UPI").forEach { mode ->
                                val selected = paymentMode == mode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .background(if (selected) NeonAqua else CharcoalSurface, SquareShape2)
                                        .border(2.dp, if (selected) PureWhite else BrutalBorderStrong, SquareShape2)
                                        .clickable { paymentMode = mode }
                                        .testTag("payment_mode_${mode.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        mode,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) ObsidianBg else PureWhite,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }

                        Text("PAYMENT STATUS", style = MaterialTheme.typography.labelSmall, color = CoolGrey, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("Paid", "Pending").forEach { st ->
                                val selected = paymentStatus == st
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .background(if (selected) BrandTeal else CharcoalSurface, SquareShape2)
                                        .border(2.dp, if (selected) NeonAqua else BrutalBorderStrong, SquareShape2)
                                        .clickable { paymentStatus = st },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(st.uppercase(), color = PureWhite, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (paymentMode == "UPI") {
                            OutlinedTextField(
                                value = paymentRef,
                                onValueChange = { paymentRef = it },
                                label = { Text("UPI UTR / REF (OPTIONAL)") },
                                singleLine = true,
                                shape = SquareShape2,
                                colors = brutalTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Sticky Solid Dark Footer CTA Bar respecting navigation bar inset
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianBg)
                    .border(2.dp, BrutalBorder, SquareShape0)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .padding(bottom = navPad)
            ) {
                if (step > 1) {
                    OutlinedButton(
                        onClick = { step-- },
                        shape = SquareShape2,
                        border = BorderStroke(2.dp, BrutalBorderStrong),
                        modifier = Modifier.height(50.dp)
                    ) {
                        Text("BACK", color = PureWhite, fontWeight = FontWeight.Bold)
                    }
                }
                GlossyRedButton(
                    text = when (step) {
                        1 -> "Continue to Customer KYC"
                        2 -> "Continue to Payment"
                        else -> "Confirm & Issue Order"
                    },
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    enabled = selectedProduct != null,
                    onClick = {
                        when (step) {
                            1 -> {
                                val prod = selectedProduct ?: return@GlossyRedButton
                                if (customAmountText.isBlank()) {
                                    customAmountText = (prod.price * qty).toInt().toString()
                                }
                                step = 2
                            }
                            2 -> {
                                showStep2Errors = true
                                if (isStep2Valid()) {
                                    val prod = selectedProduct ?: return@GlossyRedButton
                                    if (customAmountText.isBlank()) {
                                        customAmountText = (prod.price * qty).toInt().toString()
                                    }
                                    step = 3
                                }
                            }
                            else -> {
                                val prod = selectedProduct ?: return@GlossyRedButton
                                val amount = customAmountText.toDoubleOrNull()
                                if (amount == null || amount <= 0.0) {
                                    amountError = "Enter a valid positive amount in ₹"
                                    return@GlossyRedButton
                                }
                                onCreateOrder(
                                    prod, qty, amount,
                                    customerName, customerPhone, customerEmail,
                                    customerAddress, customerCity, customerPin,
                                    customerState, customerAadhaar,
                                    paymentMode, paymentStatus, paymentRef, serialNumber, ""
                                ) { resp -> createdResult = resp }
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "wizard_next_button"
                )
            }
        }
    }
}

@Composable
private fun ValidatedField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            isError = error != null,
            singleLine = singleLine,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = SquareShape2,
            colors = brutalTextFieldColors(isError = error != null),
            modifier = Modifier.fillMaxWidth()
        )
        if (error != null) {
            Spacer(Modifier.height(3.dp))
            Text(
                text = error.uppercase(),
                color = GlossyRed,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun TactileProductSquareCard(
    product: ProductItem,
    selected: Boolean,
    onSelect: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "prodScale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected || isPressed) NeonAquaSoft else CharcoalSurface,
        animationSpec = tween(140),
        label = "prodBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected || isPressed) NeonAqua else BrutalBorderStrong,
        animationSpec = tween(140),
        label = "prodBorder"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .background(bgColor, SquareShape2)
            .border(2.dp, borderColor, SquareShape2)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onSelect)
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box {
                ProductThumb(product.imageUrl, product.name, product.sku, size = 54.dp)
                this@Row.AnimatedVisibility(
                    visible = selected,
                    enter = scaleIn(),
                    exit = scaleOut(),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Box(
                        modifier = Modifier.size(20.dp).background(NeonAqua, SquareShape0),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = ObsidianBg, modifier = Modifier.size(14.dp))
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("SKU: ${product.sku}", style = MaterialTheme.typography.labelSmall, color = CoolGrey)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = NeonAqua, modifier = Modifier.size(12.dp))
                    Text("${product.warrantyMonths}M WARRANTY • ${PlatformUtils.formatInr(product.insuranceCoverAmount)}", style = MaterialTheme.typography.labelSmall, color = NeonAqua, maxLines = 1)
                }
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .background(if (selected) NeonAqua else CharcoalHigh, SquareShape2)
                    .border(1.dp, NeonAqua, SquareShape2)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = PlatformUtils.formatInr(product.price),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) ObsidianBg else PureWhite,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
