package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.api.OrderItem
import com.example.ui.components.BentoCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InrText
import com.example.ui.components.StatusPill
import com.example.ui.state.MainUiState
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.RoyalBlue
import com.example.util.PlatformUtils

@Composable
fun ReportsScreen(
    uiState: MainUiState,
    onRenewOrder: (OrderItem) -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    var insuranceFilter by remember { mutableStateOf("All") }
    var paymentFilter by remember { mutableStateOf("All") }
    var stateFilter by remember { mutableStateOf("All") }

    val states = remember(uiState.orders) {
        listOf("All") + uiState.orders.map { it.customerState }.filter { it.isNotBlank() }.distinct()
    }
    val filtered = remember(uiState.scopedOrders, insuranceFilter, paymentFilter, stateFilter) {
        uiState.scopedOrders.filter { o ->
            (insuranceFilter == "All" || o.insuranceType.equals(insuranceFilter, true)) &&
                (paymentFilter == "All" || o.paymentStatus.equals(paymentFilter, true)) &&
                (stateFilter == "All" || o.customerState.equals(stateFilter, true))
        }
    }
    val revenue = remember(filtered) { filtered.sumOf { it.amountCharged } }
    val renewedCount = remember(filtered) { filtered.count { it.insuranceType.equals("Renewed", true) } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Reports & Export", style = MaterialTheme.typography.headlineMedium, color = InkPrimary)
                    Text("Filter orders, insurance & CSV export", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                }
                Button(
                    onClick = {
                        val ok = PlatformUtils.exportOrdersCsvAndShare(context, filtered)
                        onToast(if (ok) "CSV ready to share!" else "Could not export CSV")
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                    modifier = Modifier.height(48.dp).testTag("export_csv_button")
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("CSV")
                }
            }
        }

        // Colorful Trio Summary Strip
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                SummaryColorCard("Revenue", PlatformUtils.formatInr(revenue), RoyalBlue, Modifier.weight(1.3f))
                SummaryColorCard("Records", "${filtered.size}", ElectricViolet, Modifier.weight(0.9f))
                SummaryColorCard("Renewed", "$renewedCount", EmeraldMint, Modifier.weight(0.9f))
            }
        }

        // Filter Rows
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Insurance Type", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Regular", "Renewed").forEach { item ->
                        FilterPill(item, insuranceFilter == item, RoyalBlue) { insuranceFilter = item }
                    }
                }
                Text("Payment Status", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Paid", "Pending", "Partial").forEach { item ->
                        FilterPill(item, paymentFilter == item, EmeraldMint) { paymentFilter = item }
                    }
                }
                Text("State", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    states.forEach { st ->
                        FilterPill(st, stateFilter == st, ElectricViolet) { stateFilter = st }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No matching records",
                    subtitle = "Try clearing one of the filters above.",
                    icon = Icons.Rounded.Assessment,
                    accentColor = RoyalBlue
                )
            }
        } else {
            items(filtered, key = { it.id }) { order ->
                BentoCard(onClick = { onRenewOrder(order) }) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${order.orderNumber} • ${order.customerName}", style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                            Text("${order.productName} (${order.customerState})", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                            Spacer(Modifier.height(5.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(order.paymentStatus)
                                StatusPill(order.insuranceType)
                            }
                        }
                        InrText(order.amountCharged, fontSize = 16, color = BrandTeal)
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryColorCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = color
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
            Spacer(Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        }
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, accent: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.height(48.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(999.dp),
        color = if (selected) accent else Color.White,
        border = BorderStroke(1.dp, if (selected) accent else Color(0xFFE1E8F0))
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = if (selected) Color.White else InkPrimary, maxLines = 1)
        }
    }
}
