package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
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
import androidx.compose.ui.unit.dp
import com.example.data.api.CreateOrderResponse
import com.example.data.api.ProductItem
import com.example.ui.components.InrText
import com.example.ui.components.ProductThumb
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
    var step by remember { mutableIntStateOf(1) }
    var selectedProduct by remember { mutableStateOf(products.firstOrNull()) }
    var qty by remember { mutableIntStateOf(1) }
    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var customerEmail by remember { mutableStateOf("") }
    var customerAddress by remember { mutableStateOf("") }
    var customerCity by remember { mutableStateOf("Mumbai") }
    var customerPin by remember { mutableStateOf("400001") }
    var customerState by remember { mutableStateOf("Maharashtra") }
    var customerAadhaar by remember { mutableStateOf("") }
    var paymentMode by remember { mutableStateOf("UPI") }
    var paymentStatus by remember { mutableStateOf("Paid") }
    var paymentRef by remember { mutableStateOf("") }
    var serialNumber by remember { mutableStateOf("") }
    var createdResult by remember { mutableStateOf<CreateOrderResponse?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (createdResult != null) {
                val res = createdResult!!
                Column(
                    modifier = Modifier.fillMaxWidth(),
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
                }
                return@Column
            }

            // Step indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("New Order • Step $step / 4", style = MaterialTheme.typography.titleLarge, color = InkPrimary, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    (1..4).forEach { i ->
                        val activeColor = listOf(EmeraldMint, RoyalBlue, VibrantIndigo, ElectricViolet)[i - 1]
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

            when (step) {
                1 -> {
                    Text("Select Magic Lock Product", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                    products.forEach { prod ->
                        val selected = selectedProduct?.id == prod.id
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedProduct = prod },
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) EmeraldMintSoft else Color.White,
                            border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) EmeraldMint else CardBorder)
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                ProductThumb(prod.imageUrl, prod.name, prod.sku, size = 48.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(prod.name, style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                                    Text("Cover ${PlatformUtils.formatInr(prod.insuranceCoverAmount)} • ${prod.warrantyMonths}m warranty", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                                }
                                InrText(prod.price, fontSize = 15, color = BrandTeal)
                            }
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Quantity", style = MaterialTheme.typography.titleSmall)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (qty > 1) qty-- }) { Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity") }
                            Text("$qty", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 8.dp))
                            IconButton(onClick = { qty++ }) { Icon(Icons.Rounded.Add, contentDescription = "Increase quantity") }
                        }
                    }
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
                    OutlinedTextField(value = customerState, onValueChange = { customerState = it }, label = { Text("State") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = serialNumber, onValueChange = { serialNumber = it }, label = { Text("Lock Serial Number (Optional)") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                }
                4 -> {
                    val prod = selectedProduct
                    if (prod != null) {
                        val sub = prod.price * qty
                        val gst = sub * (prod.gstPercent / 100.0)
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFFEEF2FF),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${prod.name} × $qty", style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                                Text("Subtotal: ${PlatformUtils.formatInr(sub)} + GST (${prod.gstPercent.toInt()}%): ${PlatformUtils.formatInr(gst)}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                                InrText(amount = sub + gst, fontSize = 24, color = VibrantIndigo)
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

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                if (step > 1) {
                    OutlinedButton(onClick = { step-- }, modifier = Modifier.weight(1f).height(50.dp)) {
                        Text("Back")
                    }
                }
                Button(
                    onClick = {
                        if (step < 4) {
                            step++
                        } else {
                            val prod = selectedProduct ?: return@Button
                            onCreateOrder(
                                prod, qty, customerName.ifBlank { "Walk-in Customer" },
                                customerPhone.ifBlank { "9800000000" }, customerEmail, customerAddress,
                                customerCity, customerPin, customerState, customerAadhaar,
                                paymentMode, paymentStatus, paymentRef, serialNumber, ""
                            ) { resp -> createdResult = resp }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (step == 4) BrandTeal else VibrantIndigo),
                    modifier = Modifier.weight(1f).height(50.dp).testTag("wizard_next_button")
                ) {
                    Text(if (step < 4) "Continue" else "Submit Order & Insure", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
