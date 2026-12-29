package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.api.OrderItem
import com.example.ui.components.GlossyRedButton
import com.example.ui.components.IndianStateDropdown
import com.example.ui.components.SquareShape0
import com.example.ui.components.SquareShape2
import com.example.ui.components.brutalTextFieldColors
import com.example.ui.components.neoBrutalShadow
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrutalBackdropScrim
import com.example.ui.theme.BrutalBorderStrong
import com.example.ui.theme.CharcoalHigh
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CoolGrey
import com.example.ui.theme.GlossyRed
import com.example.ui.theme.ModalOpaqueBg
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite

enum class QuickAction { NEW_ORDER, SERVICE_REQUEST, RENEW_INSURANCE, EXTEND_WARRANTY }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickActionSheet(
    onDismiss: () -> Unit,
    onSelect: (QuickAction) -> Unit
) {
    val navPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ModalOpaqueBg,
        scrimColor = BrutalBackdropScrim,
        shape = SquareShape0,
        dragHandle = {
            Box(Modifier.padding(vertical = 10.dp).width(44.dp).height(4.dp).background(NeonAqua))
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = navPad + 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("QUICK ACTIONS", style = MaterialTheme.typography.headlineMedium, color = PureWhite, fontWeight = FontWeight.ExtraBold)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                BrutalActionTile("NEW ORDER", "Punch & insure", Icons.Rounded.AddShoppingCart, NeonAqua, "action_new_order", { onSelect(QuickAction.NEW_ORDER) }, Modifier.weight(1f))
                BrutalActionTile("SERVICE", "Repair ticket", Icons.Rounded.Build, GlossyRed, "action_service", { onSelect(QuickAction.SERVICE_REQUEST) }, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                BrutalActionTile("RENEW POLICY", "Annual NIA cover", Icons.Rounded.Autorenew, Color(0xFF38BDF8), "action_renew", { onSelect(QuickAction.RENEW_INSURANCE) }, Modifier.weight(1f))
                BrutalActionTile("WARRANTY +", "Extend coverage", Icons.Rounded.Shield, Color(0xFFFBBF24), "action_warranty", { onSelect(QuickAction.EXTEND_WARRANTY) }, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun BrutalActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(116.dp)
            .padding(end = 3.dp, bottom = 3.dp)
            .neoBrutalShadow(3.dp, 3.dp, accent)
            .background(CharcoalSurface, SquareShape2)
            .border(2.dp, accent, SquareShape2)
            .clickable(onClick = onClick)
            .padding(14.dp)
            .testTag(tag)
    ) {
        Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(accent, SquareShape2),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = ObsidianBg, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.ExtraBold)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = CoolGrey)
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
    val navPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val selectedOrder = preselected ?: orders.firstOrNull()
    var gateway by remember { mutableStateOf("Razorpay") }
    var txnId by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("1299") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ModalOpaqueBg,
        scrimColor = BrutalBackdropScrim,
        shape = SquareShape0,
        dragHandle = {
            Box(Modifier.padding(vertical = 10.dp).width(44.dp).height(4.dp).background(NeonAqua))
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = navPad + 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("RENEW POLICY", style = MaterialTheme.typography.headlineMedium, color = PureWhite, fontWeight = FontWeight.ExtraBold)
            selectedOrder?.let { ord ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CharcoalHigh, SquareShape2)
                        .border(2.dp, NeonAqua, SquareShape2)
                        .padding(12.dp)
                ) {
                    Text("${ord.orderNumber} • ${ord.customerName}", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                    Text("POLICY: ${ord.policyNumber} (${ord.insuranceType})", style = MaterialTheme.typography.bodySmall, color = NeonAqua)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("Razorpay", "PayU").forEach { gw ->
                    val selected = gateway == gw
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .background(if (selected) NeonAqua else CharcoalSurface, SquareShape2)
                            .border(2.dp, if (selected) PureWhite else BrutalBorderStrong, SquareShape2)
                            .clickable { gateway = gw },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(gw.uppercase(), color = if (selected) ObsidianBg else PureWhite, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
            OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("PREMIUM AMOUNT (₹)") }, singleLine = true, shape = SquareShape2, colors = brutalTextFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = txnId, onValueChange = { txnId = it }, label = { Text("TRANSACTION ID") }, singleLine = true, shape = SquareShape2, colors = brutalTextFieldColors(), modifier = Modifier.fillMaxWidth())
            GlossyRedButton(
                text = "Renew Policy & Issue PDF",
                enabled = selectedOrder != null && txnId.isNotBlank(),
                onClick = {
                    val oid = selectedOrder?.id ?: return@GlossyRedButton
                    onRenew(oid, gateway, txnId.trim(), amount.toDoubleOrNull() ?: 1299.0)
                },
                modifier = Modifier.fillMaxWidth()
            )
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
    val navPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var orderRef by remember { mutableStateOf("") }
    var state by remember { mutableStateOf(defaultState.ifBlank { "Maharashtra" }) }
    var notes by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ModalOpaqueBg,
        scrimColor = BrutalBackdropScrim,
        shape = SquareShape0,
        dragHandle = {
            Box(Modifier.padding(vertical = 10.dp).width(44.dp).height(4.dp).background(accent))
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = navPad + 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title.uppercase(), style = MaterialTheme.typography.headlineMedium, color = accent, fontWeight = FontWeight.ExtraBold)
            OutlinedTextField(value = orderRef, onValueChange = { orderRef = it }, label = { Text("ORDER / SERIAL NUMBER") }, singleLine = true, shape = SquareShape2, colors = brutalTextFieldColors(), modifier = Modifier.fillMaxWidth())
            IndianStateDropdown(selectedState = state, onStateSelected = { state = it })
            OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("DETAILS") }, minLines = 3, shape = SquareShape2, colors = brutalTextFieldColors(), modifier = Modifier.fillMaxWidth())
            GlossyRedButton(
                text = buttonLabel,
                onClick = { onSubmit("${orderRef.ifBlank { "Ticket" }} ($state)") },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
