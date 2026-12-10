package com.sixteenhalves.orangeadmin.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sixteenhalves.orangeadmin.R
import com.sixteenhalves.orangeadmin.domain.InventoryProduct
import com.sixteenhalves.orangeadmin.domain.UiState
import com.sixteenhalves.orangeadmin.utils.formatKes
import com.sixteenhalves.orangeadmin.viewmodels.MainViewModel

@Composable
fun BranchAddInventoryScreen(
    mainViewModel: MainViewModel,
    branchId: String,
    onBack: () -> Unit,
    onAddNewItem: () -> Unit,
    modifier: Modifier = Modifier,
    canManage: Boolean = true,
) {
    val detailState by mainViewModel.branchDetail.collectAsStateWithLifecycle()

    LaunchedEffect(branchId) {
        mainViewModel.openBranch(branchId)
    }

    val products: List<InventoryProduct> =
        ((detailState as? UiState.Ready)?.value)?.products.orEmpty()
    val branchName: String =
        ((detailState as? UiState.Ready)?.value)?.branch?.name.orEmpty()

    val quantities = remember { mutableStateMapOf<String, Int>() }
    val deletedItems = remember { mutableStateListOf<String>() }
    val serverStock = remember { mutableStateMapOf<String, Int>() }
    var saving by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(products) {
        val productIds = products.map { it.id }.toSet()
        deletedItems.removeAll { it !in productIds }
        quantities.keys.toList().forEach { id -> if (id !in productIds) quantities.remove(id) }
        serverStock.keys.toList().forEach { id -> if (id !in productIds) serverStock.remove(id) }
        products.forEach { product ->
            val known = serverStock[product.id]
            if (known == null || known != product.stock) {
                serverStock[product.id] = product.stock
                quantities[product.id] = product.stock
            }
        }
    }

    val displayItems =
        remember(products, deletedItems.size) {
            products.filter { it.id !in deletedItems }
        }

    val filteredItems =
        remember(displayItems, searchQuery) {
            if (searchQuery.isBlank()) {
                displayItems
            } else {
                val q = searchQuery.trim()
                displayItems.filter { item ->
                    item.name.contains(q, ignoreCase = true) ||
                        item.categoryName.contains(q, ignoreCase = true)
                }
            }
        }

    val modifiedCount by remember(products) {
        derivedStateOf {
            val restockedCount =
                products.count { it.id !in deletedItems && (quantities[it.id] ?: it.stock) != it.stock }
            restockedCount + deletedItems.size
        }
    }

    val hasChanges by remember {
        derivedStateOf { modifiedCount > 0 }
    }

    val onSave = {
        val restocks =
            products
                .filter { it.id !in deletedItems }
                .mapNotNull { product ->
                    val quantity = quantities[product.id] ?: product.stock
                    if (quantity != product.stock) product.id to quantity else null
                }.toMap()
        val baseline =
            restocks.keys
                .mapNotNull { id -> serverStock[id]?.let { id to it } }
                .toMap()
        saving = true
        mainViewModel.saveInventoryChanges(
            branchId = branchId,
            baseline = baseline,
            restocks = restocks,
            deletions = deletedItems.toSet(),
        ) { success ->
            saving = false
            if (success) onBack()
        }
    }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface),
    ) {
        // ── Top Bar with Prominent Save Button ──
        TopInventoryBar(
            branchName = branchName,
            canManage = canManage,
            hasChanges = hasChanges,
            modifiedCount = modifiedCount,
            saving = saving,
            onBack = onBack,
            onAddNewItem = onAddNewItem,
            onSave = onSave,
        )

        when (val current = detailState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            is UiState.Failed -> {
                FailedStateView(
                    message = current.message,
                    onRetry = { mainViewModel.openBranch(branchId) },
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
            }

            is UiState.Empty -> {
                EmptyStateView(
                    title = stringResource(R.string.bai_no_products_title),
                    message = stringResource(R.string.bai_no_products_message),
                    canManage = canManage,
                    onAddNewItem = onAddNewItem,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
            }

            is UiState.Ready -> {
                if (displayItems.isEmpty()) {
                    EmptyStateView(
                        title = stringResource(R.string.bai_empty_title),
                        message = stringResource(R.string.bai_empty_message),
                        canManage = canManage,
                        onAddNewItem = onAddNewItem,
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                    )
                } else {
                    // ── Search Field ──
                    InventorySearchBar(
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                    )

                    // ── Product List ──
                    if (filteredItems.isEmpty()) {
                        SearchEmptyView(
                            query = searchQuery,
                            onClearSearch = { searchQuery = "" },
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                        )
                    } else {
                        LazyColumn(
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .imePadding(),
                            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 48.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            items(filteredItems, key = { it.id }) { item ->
                                val currentQty = quantities[item.id] ?: item.stock
                                InventoryAdjustmentCard(
                                    item = item,
                                    currentQuantity = currentQty,
                                    originalStock = item.stock,
                                    canManage = canManage,
                                    onQuantityChange = { quantities[item.id] = it.coerceAtLeast(0) },
                                    onReset = { quantities[item.id] = item.stock.coerceAtLeast(0) },
                                    onDelete = { deletedItems.add(item.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// endregion

// region ── Top Bar ─────────────────────────────────────────────────────────────

@Composable
private fun TopInventoryBar(
    branchName: String,
    canManage: Boolean,
    hasChanges: Boolean,
    modifiedCount: Int,
    saving: Boolean,
    onBack: () -> Unit,
    onAddNewItem: () -> Unit,
    onSave: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f, fill = false),
        ) {
            IconButton(
                onClick = onBack,
                modifier =
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.outline_arrow_back_24),
                    contentDescription = stringResource(R.string.common_back),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = stringResource(R.string.common_inventory),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (branchName.isNotBlank()) {
                    Text(
                        text = branchName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        if (canManage) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                TextButton(
                    onClick = onAddNewItem,
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(
                        text = stringResource(R.string.bai_new_product),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Button(
                    onClick = onSave,
                    enabled = hasChanges && !saving,
                    shape = RoundedCornerShape(12.dp),
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                        ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.height(38.dp),
                ) {
                    if (saving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    } else {
                        Text(
                            text = if (hasChanges) stringResource(R.string.bai_save_count, modifiedCount) else stringResource(R.string.common_save),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
        }
    }
}

// endregion

// region ── Search Bar ───────────────────────────────────────────────────────────

@Composable
private fun InventorySearchBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current

    OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        placeholder = { Text(stringResource(R.string.bai_search)) },
        leadingIcon = {
            Icon(
                painter = painterResource(id = R.drawable.baseline_search_24),
                contentDescription = stringResource(R.string.bai_search),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        },
        trailingIcon = {
            if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { onSearchQueryChange("") }) {
                    Icon(
                        painter = painterResource(id = R.drawable.baseline_close_24),
                        contentDescription = stringResource(R.string.bai_clear),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        },
        singleLine = true,
        shape = CircleShape,
        colors =
            OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
            ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        modifier = modifier.fillMaxWidth(),
    )
}

// endregion

// region ── Inventory Adjustment Card ──────────────────────────────────────────

@Composable
private fun InventoryAdjustmentCard(
    item: InventoryProduct,
    currentQuantity: Int,
    originalStock: Int,
    canManage: Boolean,
    onQuantityChange: (Int) -> Unit,
    onReset: () -> Unit,
    onDelete: () -> Unit,
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    val isModified = currentQuantity != originalStock
    val diff = currentQuantity - originalStock
    val focusManager = LocalFocusManager.current
    var rawText by remember(currentQuantity) { mutableStateOf(currentQuantity.toString()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors =
            CardDefaults.cardColors(
                containerColor =
                    if (isModified) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.12f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
            // Header Row: Item Title, Price, Delete Option
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (item.categoryName.isNotBlank()) {
                            Text(
                                text = item.categoryName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "  •  ",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            )
                        }
                        Text(
                            text = formatKes(item.priceCents),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }

                if (canManage) {
                    IconButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.outline_delete_forever_24),
                            contentDescription = stringResource(R.string.bai_remove_item),
                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }

            // Diff Row: Was -> Now & Reset
            if (isModified) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = stringResource(R.string.bai_stock_diff, originalStock, currentQuantity, if (diff > 0) "+$diff" else "$diff"),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                    TextButton(
                        onClick = onReset,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        modifier = Modifier.height(32.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.bai_reset),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }

            // Adjustment Row: - stepper, direct input field, + stepper
            if (canManage) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Quick - Button
                    IconButton(
                        onClick = {
                            val newQty = (currentQuantity - 1).coerceAtLeast(0)
                            onQuantityChange(newQty)
                        },
                        enabled = currentQuantity > 0,
                        modifier =
                            Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (currentQuantity > 0) {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.4f)
                                    },
                                ),
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.outline_remove_24),
                            contentDescription = stringResource(R.string.bai_decrease),
                            tint =
                                if (currentQuantity > 0) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                                },
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    // Highly visible numeric TextField filling full available width (with comfortable height & padding)
                    OutlinedTextField(
                        value = rawText,
                        onValueChange = { input ->
                            val digitsOnly = input.filter { it.isDigit() }.take(6)
                            rawText = digitsOnly
                            if (digitsOnly.isNotEmpty()) {
                                val qty = digitsOnly.toIntOrNull()?.coerceAtLeast(0) ?: 0
                                onQuantityChange(qty)
                            }
                        },
                        singleLine = true,
                        textStyle =
                            MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface,
                            ),
                        keyboardOptions =
                            KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done,
                            ),
                        keyboardActions =
                            KeyboardActions(
                                onDone = {
                                    if (rawText.isBlank()) {
                                        rawText = "0"
                                        onQuantityChange(0)
                                    }
                                    focusManager.clearFocus()
                                },
                            ),
                        shape = RoundedCornerShape(14.dp),
                        colors =
                            OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            ),
                        modifier =
                            Modifier
                                .weight(1f)
                                .height(60.dp),
                    )

                    // Quick + Button
                    IconButton(
                        onClick = {
                            val newQty = (currentQuantity + 1).coerceAtLeast(0)
                            onQuantityChange(newQty)
                        },
                        modifier =
                            Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.baseline_add_circle_outline_24),
                            contentDescription = stringResource(R.string.bai_increase),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = pluralStringResource(R.plurals.bai_stock_units, currentQuantity, currentQuantity),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = {
                Icon(
                    painter = painterResource(id = R.drawable.outline_delete_forever_24),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(32.dp),
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.bai_remove_confirm_title, item.name),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.bai_remove_confirm_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete()
                        showDeleteDialog = false
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) {
                    Text(stringResource(R.string.common_remove), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.common_cancel), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            },
        )
    }
}

// endregion

// region ── Empty & Error States ─────────────────────────────────────────────────

@Composable
private fun EmptyStateView(
    title: String,
    message: String,
    canManage: Boolean,
    onAddNewItem: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (canManage) {
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onAddNewItem,
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(stringResource(R.string.bai_add_product))
            }
        }
    }
}

@Composable
private fun SearchEmptyView(
    query: String,
    onClearSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(id = R.drawable.baseline_search_24),
            contentDescription = null,
            modifier = Modifier.size(44.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.bai_no_search_results, query),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(6.dp))
        TextButton(onClick = onClearSearch) {
            Text(stringResource(R.string.bai_clear_search))
        }
    }
}

@Composable
private fun FailedStateView(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(id = R.drawable.outline_error_outline_24),
            contentDescription = null,
            modifier = Modifier.size(52.dp),
            tint = MaterialTheme.colorScheme.error,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.bai_load_failed),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = onRetry, shape = RoundedCornerShape(12.dp)) {
            Text(stringResource(R.string.common_try_again))
        }
    }
}

// endregion
