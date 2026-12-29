package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.api.ProductItem
import com.example.ui.components.BentoCard
import com.example.ui.components.InrText
import com.example.ui.components.ProductThumb
import com.example.ui.components.StatusPill
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.RoyalBlue
import com.example.util.PlatformUtils

@Composable
fun OrdersTabScreen(
    products: List<ProductItem>,
    onBack: () -> Unit,
    onQuickOrder: () -> Unit
) {
    BackHandler { onBack() }

    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = remember(products) { listOf("All") + products.map { it.category }.distinct() }
    val filtered = remember(products, search, selectedCategory) {
        products.filter { p ->
            (selectedCategory == "All" || p.category == selectedCategory) &&
                (search.isBlank() || p.name.contains(search, true) || p.sku.contains(search, true))
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = InkPrimary)
                }
                Column {
                    Text("Product Catalog", style = MaterialTheme.typography.headlineMedium, color = InkPrimary)
                    Text("${filtered.size} certified Magic Lock SKUs", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                }
            }
        }
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search locks by name or SKU...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = RoyalBlue) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.take(3).forEach { cat ->
                    val selected = selectedCategory == cat
                    Surface(
                        modifier = Modifier.height(48.dp).clickable { selectedCategory = cat },
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) ElectricViolet else Color.White,
                        border = BorderStroke(1.dp, if (selected) ElectricViolet else Color(0xFFE1E8F0))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Text(
                                cat.replace("Smart Door Locks", "Door Locks").replace("Home & Office Safes", "Safes"),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else InkPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
        items(filtered, key = { it.id }) { prod ->
            BentoCard(onClick = onQuickOrder) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    ProductThumb(prod.imageUrl, prod.name, prod.sku, size = 68.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(prod.name, style = MaterialTheme.typography.titleSmall, color = InkPrimary, fontWeight = FontWeight.Bold)
                        Text(prod.description, style = MaterialTheme.typography.bodySmall, color = InkSecondary, maxLines = 2)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            StatusPill("${prod.warrantyMonths}m Warranty")
                            StatusPill("Stock ${prod.stockQty}")
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Insurance cover: ${PlatformUtils.formatInr(prod.insuranceCoverAmount)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldMint
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        InrText(prod.price, fontSize = 17, color = BrandTeal)
                        Text("MRP ${PlatformUtils.formatInr(prod.mrp)}", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                    }
                }
            }
        }
    }
}
