package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Inventory2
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.api.ProductItem
import com.example.ui.components.BentoCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InrText
import com.example.ui.components.ProductThumb
import com.example.ui.components.SquareShape2
import com.example.ui.components.StatusPill
import com.example.ui.components.brutalTextFieldColors
import com.example.ui.theme.BrutalBorderStrong
import com.example.ui.theme.CharcoalHigh
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CoolGrey
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.NeonAquaBright
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.util.PlatformUtils
import java.util.Locale

@Composable
fun OrdersTabScreen(
    products: List<ProductItem>,
    onBack: () -> Unit,
    onQuickOrder: () -> Unit
) {
    BackHandler { onBack() }

    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = remember(products) { listOf("All") + products.map { it.category }.filter { it.isNotBlank() }.distinct() }
    val filtered = remember(products, search, selectedCategory) {
        products.filter { p ->
            (selectedCategory == "All" || p.category == selectedCategory) &&
                (search.isBlank() || p.name.contains(search, true) || p.sku.contains(search, true))
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .background(CharcoalSurface, SquareShape2)
                        .border(2.dp, BrutalBorderStrong, SquareShape2)
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = PureWhite
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        "PRODUCT CATALOG",
                        style = MaterialTheme.typography.headlineSmall,
                        color = PureWhite,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp
                    )
                    Text(
                        "${filtered.size} CERTIFIED MAGIC LOCK SKUS",
                        style = MaterialTheme.typography.labelSmall,
                        color = CoolGrey
                    )
                }
            }
        }
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search locks by name or SKU...", color = CoolGrey) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = NeonAqua) },
                singleLine = true,
                shape = SquareShape2,
                colors = brutalTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (categories.size > 1) {
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        val selected = selectedCategory == cat
                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { selectedCategory = cat },
                            shape = SquareShape2,
                            color = if (selected) NeonAqua else CharcoalHigh,
                            border = BorderStroke(2.dp, if (selected) PureWhite.copy(alpha = 0.4f) else BrutalBorderStrong)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            ) {
                                Text(
                                    cat.replace("Smart Door Locks", "Door Locks")
                                        .replace("Home & Office Safes", "Safes")
                                        .uppercase(Locale.US),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) Color.Black else PureWhite,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "NO PRODUCTS LOADED",
                    subtitle = if (products.isEmpty()) {
                        "Live catalog is empty or waiting for API sync."
                    } else {
                        "Try clearing your search or switching category."
                    },
                    icon = Icons.Rounded.Inventory2,
                    accentColor = NeonAqua
                )
            }
        } else {
            items(filtered, key = { it.id }) { prod ->
                BentoCard(
                    borderColor = BrutalBorderStrong,
                    shadowOffset = 3.dp,
                    onClick = onQuickOrder
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProductThumb(prod.imageUrl, prod.name, prod.sku, size = 68.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                prod.name.uppercase(Locale.US),
                                style = MaterialTheme.typography.titleSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                prod.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = CoolGrey,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill("${prod.warrantyMonths}M WARRANTY")
                                StatusPill("STOCK ${prod.stockQty}")
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "INSURANCE COVER: ${PlatformUtils.formatInr(prod.insuranceCoverAmount)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonAquaBright,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            InrText(prod.price, fontSize = 16, color = NeonAquaBright)
                            Text(
                                "MRP ${PlatformUtils.formatInr(prod.mrp)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CoolGrey
                            )
                        }
                    }
                }
            }
        }
    }
}
