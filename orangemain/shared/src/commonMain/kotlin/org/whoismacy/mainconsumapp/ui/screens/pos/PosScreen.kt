package org.whoismacy.mainconsumapp.ui.screens.pos

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import orangemain.shared.generated.resources.Res
import orangemain.shared.generated.resources.shopping_cart
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import org.whoismacy.mainconsumapp.data.model.CartItem
import org.whoismacy.mainconsumapp.data.model.Product
import org.whoismacy.mainconsumapp.ui.components.CartItemRow
import org.whoismacy.mainconsumapp.ui.components.ProductCard
import org.whoismacy.mainconsumapp.ui.components.SearchBar
import org.whoismacy.mainconsumapp.util.CurrencyFormatter
import kotlin.math.roundToInt

@Composable
fun PosScreen(
    onNavigateToCheckout: (Double) -> Unit,
    viewModel: PosViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()

    var selectedCategory by remember { mutableStateOf<String?>(null) }

    val categories =
        remember(state.products) {
            state.products
                .map { it.category }
                .distinct()
                .sorted()
        }
    val visibleProducts =
        remember(state.products, selectedCategory) {
            val category = selectedCategory
            if (category == null) state.products else state.products.filter { it.category == category }
        }
    val quantitiesByProduct =
        remember(state.cartItems) {
            state.cartItems.associate { it.product.id to it.quantity }
        }
    val itemCount = state.cartItems.sumOf { it.quantity }

    BoxWithConstraints(
        modifier =
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
    ) {
        val isCompact = maxWidth < 600.dp

        if (isCompact) {
            CompactPosLayout(
                state = state,
                products = visibleProducts,
                categories = categories,
                selectedCategory = selectedCategory,
                quantitiesByProduct = quantitiesByProduct,
                itemCount = itemCount,
                onCategorySelected = { selectedCategory = it },
                onSearchQueryChanged = viewModel::onSearchQueryChanged,
                onAddToCart = viewModel::addToCart,
                onIncreaseQuantity = viewModel::increaseQuantity,
                onDecreaseQuantity = viewModel::decreaseQuantity,
                onSetQuantity = viewModel::setQuantity,
                onRemoveItem = viewModel::removeFromCart,
                onClearCart = viewModel::clearCart,
                onNavigateToCheckout = onNavigateToCheckout,
            )
        } else {
            ExpandedPosLayout(
                state = state,
                products = visibleProducts,
                categories = categories,
                selectedCategory = selectedCategory,
                quantitiesByProduct = quantitiesByProduct,
                onCategorySelected = { selectedCategory = it },
                onSearchQueryChanged = viewModel::onSearchQueryChanged,
                onAddToCart = viewModel::addToCart,
                onIncreaseQuantity = viewModel::increaseQuantity,
                onDecreaseQuantity = viewModel::decreaseQuantity,
                onSetQuantity = viewModel::setQuantity,
                onRemoveItem = viewModel::removeFromCart,
                onClearCart = viewModel::clearCart,
                onNavigateToCheckout = onNavigateToCheckout,
            )
        }
    }
}

@Composable
private fun CompactPosLayout(
    state: PosState,
    products: List<Product>,
    categories: List<String>,
    selectedCategory: String?,
    quantitiesByProduct: Map<String, Int>,
    itemCount: Int,
    onCategorySelected: (String?) -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onAddToCart: (Product) -> Unit,
    onIncreaseQuantity: (CartItem) -> Unit,
    onDecreaseQuantity: (CartItem) -> Unit,
    onSetQuantity: (CartItem, Int) -> Unit,
    onRemoveItem: (CartItem) -> Unit,
    onClearCart: () -> Unit,
    onNavigateToCheckout: (Double) -> Unit,
) {
    var selectedTab by remember { mutableStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        PosTabSelector(
            selectedTab = selectedTab,
            cartCount = itemCount,
            onSelect = { selectedTab = it },
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (selectedTab == 0) {
                Box(modifier = Modifier.fillMaxSize()) {
                    ProductCatalogContent(
                        state = state,
                        products = products,
                        categories = categories,
                        selectedCategory = selectedCategory,
                        quantitiesByProduct = quantitiesByProduct,
                        onCategorySelected = onCategorySelected,
                        onSearchQueryChanged = onSearchQueryChanged,
                        onAddToCart = onAddToCart,
                        bottomContentPadding = 104.dp,
                        modifier = Modifier.fillMaxSize(),
                    )

                    if (state.cartItems.isNotEmpty()) {
                        FloatingCartBar(
                            itemCount = itemCount,
                            totalAmount = state.totalAmount,
                            onReview = { selectedTab = 1 },
                            modifier =
                                Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .padding(16.dp),
                        )
                    }
                }
            } else {
                CartContent(
                    state = state,
                    onIncreaseQuantity = onIncreaseQuantity,
                    onDecreaseQuantity = onDecreaseQuantity,
                    onSetQuantity = onSetQuantity,
                    onRemoveItem = onRemoveItem,
                    onClearCart = onClearCart,
                    onNavigateToCheckout = onNavigateToCheckout,
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun ExpandedPosLayout(
    state: PosState,
    products: List<Product>,
    categories: List<String>,
    selectedCategory: String?,
    quantitiesByProduct: Map<String, Int>,
    onCategorySelected: (String?) -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onAddToCart: (Product) -> Unit,
    onIncreaseQuantity: (CartItem) -> Unit,
    onDecreaseQuantity: (CartItem) -> Unit,
    onSetQuantity: (CartItem, Int) -> Unit,
    onRemoveItem: (CartItem) -> Unit,
    onClearCart: () -> Unit,
    onNavigateToCheckout: (Double) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ProductCatalogContent(
            state = state,
            products = products,
            categories = categories,
            selectedCategory = selectedCategory,
            quantitiesByProduct = quantitiesByProduct,
            onCategorySelected = onCategorySelected,
            onSearchQueryChanged = onSearchQueryChanged,
            onAddToCart = onAddToCart,
            showHeader = true,
            bottomContentPadding = 8.dp,
            modifier = Modifier.weight(1.6f).fillMaxHeight(),
        )

        CartContent(
            state = state,
            onIncreaseQuantity = onIncreaseQuantity,
            onDecreaseQuantity = onDecreaseQuantity,
            onSetQuantity = onSetQuantity,
            onRemoveItem = onRemoveItem,
            onClearCart = onClearCart,
            onNavigateToCheckout = onNavigateToCheckout,
            elevated = true,
            modifier = Modifier.weight(1f).fillMaxHeight(),
        )
    }
}

@Composable
private fun PosTabSelector(
    selectedTab: Int,
    cartCount: Int,
    onSelect: (Int) -> Unit,
) {
    SingleChoiceSegmentedButtonRow(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        SegmentedButton(
            selected = selectedTab == 0,
            onClick = { onSelect(0) },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
        ) {
            Text("Products", fontWeight = FontWeight.SemiBold)
        }
        SegmentedButton(
            selected = selectedTab == 1,
            onClick = { onSelect(1) },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("Cart", fontWeight = FontWeight.SemiBold)
                if (cartCount > 0) {
                    Badge { Text(cartCount.toString()) }
                }
            }
        }
    }
}

@Composable
private fun FloatingCartBar(
    itemCount: Int,
    totalAmount: Double,
    onReview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 10.dp,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "$itemCount item${if (itemCount > 1) "s" else ""} in cart",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = CurrencyFormatter.format(totalAmount),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Button(
                onClick = onReview,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            ) {
                Text("Review order", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun ProductCatalogContent(
    state: PosState,
    products: List<Product>,
    categories: List<String>,
    selectedCategory: String?,
    quantitiesByProduct: Map<String, Int>,
    onCategorySelected: (String?) -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onAddToCart: (Product) -> Unit,
    modifier: Modifier = Modifier,
    showHeader: Boolean = false,
    bottomContentPadding: androidx.compose.ui.unit.Dp = 16.dp,
) {
    Column(modifier = modifier) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            if (showHeader) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column {
                        Text(
                            text = "Catalog",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text =
                                if (state.isLoading) {
                                    "Loading products…"
                                } else {
                                    "${products.size} product${if (products.size == 1) "" else "s"} available"
                                },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            SearchBar(
                query = state.searchQuery,
                onQueryChange = onSearchQueryChanged,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (categories.size > 1) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { onCategorySelected(null) },
                        label = { Text("All") },
                    )
                }
                items(categories, key = { it }) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { onCategorySelected(category) },
                        label = { Text(category) },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            products.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text =
                            if (state.products.isEmpty()) {
                                "No products available"
                            } else {
                                "No products match this search"
                            },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 148.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding =
                        PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = bottomContentPadding,
                        ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(products, key = { it.id }) { product ->
                        ProductCard(
                            product = product,
                            onClick = { onAddToCart(it) },
                            quantityInCart = quantitiesByProduct[product.id] ?: 0,
                        )
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------------
// Cart
// ------------------------------------------------------------------

@Composable
private fun CartContent(
    state: PosState,
    onIncreaseQuantity: (CartItem) -> Unit,
    onDecreaseQuantity: (CartItem) -> Unit,
    onSetQuantity: (CartItem, Int) -> Unit,
    onRemoveItem: (CartItem) -> Unit,
    onClearCart: () -> Unit,
    onNavigateToCheckout: (Double) -> Unit,
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
) {
    var showClearConfirm by remember { mutableStateOf(false) }
    val itemCount = state.cartItems.sumOf { it.quantity }

    val content: @Composable () -> Unit = {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(if (elevated) 16.dp else 0.dp),
        ) {
            CartHeader(
                itemCount = itemCount,
                onClearClick =
                    if (itemCount > 0) {
                        { showClearConfirm = true }
                    } else {
                        null
                    },
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (state.cartItems.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    EmptyCart()
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(state.cartItems, key = { it.product.id }) { item ->
                        CartItemRow(
                            item = item,
                            onIncreaseQuantity = { onIncreaseQuantity(it) },
                            onDecreaseQuantity = { onDecreaseQuantity(it) },
                            onSetQuantity = { cartItem, quantity -> onSetQuantity(cartItem, quantity) },
                            onRemoveItem = { onRemoveItem(it) },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OrderTotals(state = state)

            Spacer(modifier = Modifier.height(12.dp))

            ChargeButton(
                totalAmount = state.totalAmount,
                enabled = state.cartItems.isNotEmpty(),
                onClick = { onNavigateToCheckout(state.totalAmount) },
            )
        }
    }

    if (elevated) {
        Card(
            modifier = modifier,
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            content()
        }
    } else {
        Box(modifier = modifier) { content() }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear cart?") },
            text = {
                Text(
                    "This removes all $itemCount item${if (itemCount > 1) "s" else ""} " +
                        "from the current order. This can't be undone.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearConfirm = false
                        onClearCart()
                    },
                ) {
                    Text(
                        text = "Clear cart",
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun CartHeader(
    itemCount: Int,
    onClearClick: (() -> Unit)?,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "Current order",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        if (itemCount > 0) {
            Badge { Text(itemCount.toString()) }
        }
        Spacer(modifier = Modifier.weight(1f))
        if (onClearClick != null) {
            TextButton(
                onClick = onClearClick,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "Clear",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
    Text(
        text =
            if (itemCount == 0) {
                "No items yet"
            } else {
                "$itemCount item${if (itemCount > 1) "s" else ""} · tax included at checkout"
            },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun EmptyCart() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .size(72.dp)
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = CircleShape,
                    ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(Res.drawable.shopping_cart),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(30.dp),
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Your cart is empty",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Tap a product to start a new order",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun OrderTotals(state: PosState) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TotalRow(label = "Subtotal", value = CurrencyFormatter.format(state.subtotal))
            TotalRow(
                label = "Tax (${(state.taxRate * 100).roundToInt()}%)",
                value = CurrencyFormatter.format(state.taxAmount),
            )
            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = "Total",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = CurrencyFormatter.format(state.totalAmount),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun TotalRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun ChargeButton(
    totalAmount: Double,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier =
            Modifier
                .fillMaxWidth()
                .height(56.dp),
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
    ) {
        Text(
            text = "Charge ${CurrencyFormatter.format(totalAmount)}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
        )
    }
}
