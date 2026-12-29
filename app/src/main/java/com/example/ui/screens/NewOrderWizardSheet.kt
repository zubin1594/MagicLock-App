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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.api.CreateOrderResponse
import com.example.data.api.ProductItem
import com.example.ui.components.IndianStateDropdown
import com.example.ui.components.InrText
import com.example.ui.components.ProductThumb
import com.example.ui.theme.AccentAqua
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.CardBorder
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.EmeraldMintSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.VibrantIndigo
import com.example.ui.theme.WhatsAppGreen
import com.example.util.PlatformUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewOrderWizardSheet(
    products: List<ProductItem>,
    defaultState: String = "Maharashtra",
    onDismiss: () -> Unit,
    onCreateOrder: (
        product: ProductItem,
        quantity: Int,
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
    var step by remember { mutableIntStateOf(1) }
    var selectedProduct by remember { mutableStateOf(products.firstOrNull()) }
    var qty by remember { mutableIntStateOf(1) }
    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var customerEmail by remember { mutableStateOf("") }
    var customerAddress by remember { mutableStateOf("") }
    var customerCity by remember { mutableStateOf("Mumbai") }
    var customerPin by remember { mutableStateOf("400001") }
    var customerState by remember { mutableStateOf(defaultState.ifBlank { "Maharashtra" }) }
    var customerAadhaar by remember { mutableStateOf("") }
    var paymentMode by remember { mutableStateOf("UPI") }
    var paymentStatus by remember { mutableStateOf("Paid") }
    var paymentRef by remember { mutableStateOf("") }
    var serialNumber by remember { mutableStateOf("") }
    var createdResult by remember { mutableStateOf<CreateOrderResponse?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White.copy(alpha = 0.96f),
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 640.dp)
        ) {
            if (createdResult != null) {
                val res = createdResult!!
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(EmeraldMintSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldMint, modifier = Modifier.size(36.dp))
                    }
                    Text("Order & Insurance Issued!", style = MaterialTheme.typography.headlineMedium, color = InkPrimary)
                    Text("Order: ${res.orderNumber}\nPolicy: ${res.policyNumber}", style = MaterialTheme.typography.bodyMedium, color = RoyalBlue)
                    InrText(amount = res.amountCharged, color = BrandTeal, fontSize = 26)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { PlatformUtils.openUrl(context, res.pdfUrl) },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("View PDF", color = RoyalBlue)
                        }
                        Button(
                            onClick = {
                                PlatformUtils.openWhatsApp(
                                    context,
                                    customerPhone,
                                    "Your Magic Lock Order ${res.orderNumber} is confirmed! New India Assurance Policy: ${res.policyNumber}. PDF: ${res.pdfUrl}"
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("WhatsApp")
                        }
                    }
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("Done") }
                    Spacer(Modifier.height(12.dp))
                }
                return@ModalBottomSheet
            }

            // Header + Progress dots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        when (step) {
                            1 -> "Select Product"
                            2 -> "Customer KYC"
                            3 -> "Installation Address"
                            else -> "Payment & Issue"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text("Step $step of 4", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    (1..4).forEach { i ->
                        val activeColor = listOf(BrandTeal, RoyalBlue, VibrantIndigo, ElectricViolet)[i - 1]
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (i == step) 22.dp else 10.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(if (i <= step) activeColor else CardBorder)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Scrollable Body
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (step) {
                    1 -> {
                        products.forEach { prod ->
                            TactileProductOptionCard(
                                product = prod,
                                selected = selectedProduct?.id == prod.id,
                                onSelect = { selectedProduct = prod }
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFF2F8F8),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text("Order Quantity", style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { if (qty > 1) qty-- }) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity", tint = BrandTeal)
                                    }
                                    Text("$qty", style = MaterialTheme.typography.titleMedium, color = BrandTeal, modifier = Modifier.padding(horizontal = 8.dp))
                                    IconButton(onClick = { qty++ }) {
                                        Icon(Icons.Rounded.Add, contentDescription = "Increase quantity", tint = BrandTeal)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    2 -> {
                        OutlinedTextField(value = customerName, onValueChange = { customerName = it }, label = { Text("Customer Full Name") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = customerPhone, onValueChange = { customerPhone = it }, label = { Text("Mobile Number") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = customerEmail, onValueChange = { customerEmail = it }, label = { Text("Email (for PDF copy)") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = customerAadhaar, onValueChange = { customerAadhaar = it }, label = { Text("Customer Aadhaar (12 digits)") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                    }
                    3 -> {
                        OutlinedTextField(value = customerAddress, onValueChange = { customerAddress = it }, label = { Text("Installation Address") }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(value = customerCity, onValueChange = { customerCity = it }, label = { Text("City") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f))
                            OutlinedTextField(value = customerPin, onValueChange = { customerPin = it }, label = { Text("PIN") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f))
                        }
                        IndianStateDropdown(
                            selectedState = customerState,
                            onStateSelected = { customerState = it },
                            label = "Customer State / UT"
                        )
                        OutlinedTextField(value = serialNumber, onValueChange = { serialNumber = it }, label = { Text("Lock Serial Number (Optional)") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                    }
                    4 -> {
                        val prod = selectedProduct
                        if (prod != null) {
                            val sub = prod.price * qty
                            val gst = sub * (prod.gstPercent / 100.0)
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color(0xFFE6F8F6),
                                border = BorderStroke(1.dp, AccentAqua.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("${prod.name} × $qty", style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                                    Text("Subtotal: ${PlatformUtils.formatInr(sub)} + GST (${prod.gstPercent.toInt()}%): ${PlatformUtils.formatInr(gst)}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                                    InrText(amount = sub + gst, fontSize = 24, color = BrandTeal)
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("UPI", "Cash", "Card", "Bank").forEach { mode ->
                                Surface(
                                    modifier = Modifier.weight(1f).height(48.dp).clickable { paymentMode = mode },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (paymentMode == mode) VibrantIndigo else Color.White,
                                    border = BorderStroke(1.dp, if (paymentMode == mode) VibrantIndigo else CardBorder)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(mode, color = if (paymentMode == mode) Color.White else InkPrimary, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("Paid", "Pending", "Partial").forEach { st ->
                                Surface(
                                    modifier = Modifier.weight(1f).height(48.dp).clickable { paymentStatus = st },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (paymentStatus == st) EmeraldMint else Color.White,
                                    border = BorderStroke(1.dp, if (paymentStatus == st) EmeraldMint else CardBorder)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(st, color = if (paymentStatus == st) Color.White else InkPrimary, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                        OutlinedTextField(value = paymentRef, onValueChange = { paymentRef = it }, label = { Text("Payment Ref / UTR (Optional)") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            // Sticky Frosted-Glass Footer CTA Bar
            Surface(
                color = Color.White.copy(alpha = 0.92f),
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, Color(0xFFE1ECEB)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    if (step > 1) {
                        OutlinedButton(onClick = { step-- }, modifier = Modifier.height(50.dp)) {
                            Text("Back")
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.horizontalGradient(listOf(BrandTeal, AccentAqua)))
                            .clickable(enabled = selectedProduct != null) {
                                if (step < 4) {
                                    step++
                                } else {
                                    val prod = selectedProduct ?: return@clickable
                                    onCreateOrder(
                                        prod, qty, customerName.ifBlank { "Walk-in Customer" },
                                        customerPhone.ifBlank { "9800000000" }, customerEmail, customerAddress,
                                        customerCity, customerPin, customerState, customerAadhaar,
                                        paymentMode, paymentStatus, paymentRef, serialNumber, ""
                                    ) { resp -> createdResult = resp }
                                }
                            }
                            .testTag("wizard_next_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = when (step) {
                                    1 -> "Continue to Customer KYC"
                                    4 -> "Submit Order & Insure"
                                    else -> "Continue"
                                },
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

/**
 * Lightweight 60fps tactile product card with instant aqua-teal color shift,
 * subtle press scale (0.98f), glowing border, highlighted price badge, and animated check pop.
 */
@Composable
private fun TactileProductOptionCard(
    product: ProductItem,
    selected: Boolean,
    onSelect: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "prodScale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected || isPressed) Color(0xFFE6F8F6) else Color.White,
        animationSpec = tween(150),
        label = "prodBg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isPressed -> AccentAqua
            selected -> BrandTeal
            else -> CardBorder
        },
        animationSpec = tween(150),
        label = "prodBorder"
    )
    val priceBg by animateColorAsState(
        targetValue = if (selected) BrandTeal else Color(0xFFEEF6F5),
        animationSpec = tween(150),
        label = "priceBg"
    )
    val priceFg by animateColorAsState(
        targetValue = if (selected) Color.White else BrandTeal,
        animationSpec = tween(150),
        label = "priceFg"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onSelect
            ),
        shape = RoundedCornerShape(20.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
        shadowElevation = if (selected) 4.dp else 1.dp
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                ProductThumb(product.imageUrl, product.name, product.sku, size = 56.dp)
                this@Row.AnimatedVisibility(
                    visible = selected,
                    enter = scaleIn(spring(dampingRatio = 0.55f)),
                    exit = scaleOut(),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = "Selected",
                            tint = BrandTeal,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    product.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "SKU: ${product.sku}",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSecondary
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = EmeraldMint, modifier = Modifier.size(12.dp))
                    Text(
                        "${product.warrantyMonths}m warranty • Cover ${PlatformUtils.formatInr(product.insuranceCoverAmount)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldMint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = priceBg
            ) {
                Text(
                    text = PlatformUtils.formatInr(product.price),
                    style = MaterialTheme.typography.labelLarge,
                    color = priceFg,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}
