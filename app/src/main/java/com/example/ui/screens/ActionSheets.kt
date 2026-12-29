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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.api.OrderItem
import com.example.ui.components.IndianStateDropdown
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SunsetCoral

enum class QuickAction { NEW_ORDER, SERVICE_REQUEST, RENEW_INSURANCE, EXTEND_WARRANTY }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickActionSheet(
    onDismiss: () -> Unit,
    onSelect: (QuickAction) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White.copy(alpha = 0.96f),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Quick Actions", style = MaterialTheme.typography.headlineMedium, color = InkPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                ActionTile(
                    title = "New Order",
                    subtitle = "Punch & insure",
                    icon = Icons.Rounded.AddShoppingCart,
                    gradient = listOf(EmeraldMint, BrandTeal),
                    tag = "action_new_order",
                    onClick = { onSelect(QuickAction.NEW_ORDER) },
                    modifier = Modifier.weight(1f)
                )
                ActionTile(
                    title = "Service",
                    subtitle = "Repair ticket",
                    icon = Icons.Rounded.Build,
                    gradient = listOf(SunsetCoral, Color(0xFFEA580C)),
                    tag = "action_service",
                    onClick = { onSelect(QuickAction.SERVICE_REQUEST) },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                ActionTile(
                    title = "Renew Policy",
                    subtitle = "NIA annual cover",
                    icon = Icons.Rounded.Autorenew,
                    gradient = listOf(RoyalBlue, Color(0xFF0284C7)),
                    tag = "action_renew",
                    onClick = { onSelect(QuickAction.RENEW_INSURANCE) },
                    modifier = Modifier.weight(1f)
                )
                ActionTile(
                    title = "Warranty +",
                    subtitle = "Extend coverage",
                    icon = Icons.Rounded.Shield,
                    gradient = listOf(ElectricViolet, Color(0xFFE11D48)),
                    tag = "action_warranty",
                    onClick = { onSelect(QuickAction.EXTEND_WARRANTY) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradient: List<Color>,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(114.dp)
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .background(Brush.linearGradient(gradient))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.24f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(21.dp))
                }
                Spacer(Modifier.height(12.dp))
                Column {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.88f))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RenewPolicySheet(
    orders: List<OrderItem>,
    preselected: OrderItem?,
    onDismiss: () -> Unit,
    onRenew: (orderId: Int, gateway: String, txnId: String, amount: Double) -> Unit
) {
    val selectedOrder = preselected ?: orders.firstOrNull()
    var gateway by remember { mutableStateOf("Razorpay") }
    var txnId by remember { mutableStateOf("TXN_${System.currentTimeMillis() % 999999}") }
    var amount by remember { mutableStateOf("1299") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White.copy(alpha = 0.96f),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Renew Theft Insurance", style = MaterialTheme.typography.headlineMedium, color = RoyalBlue)
            selectedOrder?.let { ord ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFEFF6FF),
                    border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("${ord.orderNumber} • ${ord.customerName}", style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                        Text("Policy: ${ord.policyNumber} (${ord.insuranceType})", style = MaterialTheme.typography.bodySmall, color = RoyalBlue)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("Razorpay", "PayU").forEach { gw ->
                    Surface(
                        modifier = Modifier.weight(1f).height(48.dp).clickable { gateway = gw },
                        shape = RoundedCornerShape(14.dp),
                        color = if (gateway == gw) RoyalBlue else Color(0xFFEFF6FF),
                        border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.35f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(gw, color = if (gateway == gw) Color.White else RoyalBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Premium Amount (₹)") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = txnId, onValueChange = { txnId = it }, label = { Text("Gateway Transaction ID") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    val oid = selectedOrder?.id ?: return@Button
                    onRenew(oid, gateway, txnId, amount.toDoubleOrNull() ?: 1299.0)
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Renew Policy & Issue PDF", fontWeight = FontWeight.Bold) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleTicketSheet(
    title: String,
    accent: Color,
    buttonLabel: String,
    defaultState: String = "Maharashtra",
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var orderRef by remember { mutableStateOf("") }
    var state by remember { mutableStateOf(defaultState.ifBlank { "Maharashtra" }) }
    var notes by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White.copy(alpha = 0.96f),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.headlineMedium, color = accent)
            OutlinedTextField(value = orderRef, onValueChange = { orderRef = it }, label = { Text("Order / Serial Number") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
            IndianStateDropdown(selectedState = state, onStateSelected = { state = it })
            OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Issue or Extension Details") }, minLines = 3, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
            Button(
                onClick = { onSubmit("${orderRef.ifBlank { "Request" }} ($state)") },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text(buttonLabel, fontWeight = FontWeight.Bold) }
        }
    }
}
