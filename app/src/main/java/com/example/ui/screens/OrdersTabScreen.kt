package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.api.ProductItem
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayCircleIconButton
import com.example.ui.components.ClayEmptyStateCard
import com.example.ui.components.ClayFilterChip
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.ClayStatusPill
import com.example.ui.components.ClayTextField
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.OnSuccessContainer
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SuccessContainer
import com.example.util.PlatformUtils
import java.util.Locale

@Composable
fun OrdersTabScreen(
    products: List<ProductItem>,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onQuickOrder: () -> Unit
) {
    BackHandler(onBack = onBack)

    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = remember(products) {
        listOf("All") + products.map { it.category }.filter { it.isNotBlank() }.distinct()
    }

    val filtered = remember(products, query, selectedCategory) {
        products.filter { p ->
            val catOk = selectedCategory == "All" || p.category.equals(selectedCategory, true)
            val q = query.trim().lowercase(Locale.US)
            val qOk = q.isEmpty() || p.name.lowercase(Locale.US).contains(q) || p.sku.lowercase(Locale.US).contains(q)
            catOk && qOk
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ClayCircleIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to dashboard",
                        onClick = onBack,
                        testTag = "catalog_back_button"
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Magic Lock Catalog",
                            style = MaterialTheme.typography.headlineMedium,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${products.size} live products from /products.php",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }
            }

            item {
                ClayTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = "",
                    placeholder = "Search SKU or lock name...",
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = InkMuted) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            if (categories.size > 1) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { cat ->
                            ClayFilterChip(
                                label = cat,
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat }
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    ClayEmptyStateCard(
                        icon = Icons.Rounded.Inventory2,
                        title = "No catalog items loaded",
                        subtitle = "Live inventory from /products.php will appear here.",
                        actionText = "Refresh Catalog",
                        onAction = onRefresh,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            } else {
                items(filtered, key = { it.id }) { product ->
                    ClayCard(
                        elevation = 10.dp,
                        contentPadding = PaddingValues(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = product.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${product.sku} · ${product.category}",
                                    style = MonoCodeStyle,
                                    color = InkSecondary
                                )
                            }
                            if (product.insuranceEligible) {
                                ClayStatusPill(
                                    text = "Insured",
                                    backgroundColor = SuccessContainer,
                                    contentColor = OnSuccessContainer
                                )
                            }
                        }
                        if (product.description.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = product.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = PlatformUtils.formatInr(product.price),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = RoyalNavy,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${product.warrantyMonths}m Warranty · Stock ${product.stockQty}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DeepTeal
                                )
                            }
                            ClayPrimaryButton(
                                text = "Punch Order",
                                icon = Icons.Rounded.AddShoppingCart,
                                onClick = onQuickOrder
                            )
                        }
                    }
                }
            }
        }
    }
}
