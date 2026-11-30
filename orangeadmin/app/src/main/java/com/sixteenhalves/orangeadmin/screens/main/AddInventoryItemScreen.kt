package com.sixteenhalves.orangeadmin.screens.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sixteenhalves.orangeadmin.R
import com.sixteenhalves.orangeadmin.components.shared.SharedTextField
import com.sixteenhalves.orangeadmin.domain.Branch
import com.sixteenhalves.orangeadmin.domain.UiState
import com.sixteenhalves.orangeadmin.utils.InventoryInput
import com.sixteenhalves.orangeadmin.utils.formatKes
import com.sixteenhalves.orangeadmin.viewmodels.MainViewModel

// region ── Main Screen ──────────────────────────────────────────────────────────

@Composable
fun AddInventoryItemScreen(
    mainViewModel: MainViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    initialBranchId: String? = null,
    canManage: Boolean = true,
) {
    var itemName by remember { mutableStateOf("") }
    var itemCategory by remember { mutableStateOf("") }
    var initialQuantity by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var selectedBranchId by remember { mutableStateOf(initialBranchId) }

    val branchesState by mainViewModel.branches.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        mainViewModel.refreshBranches()
    }

    val branches: List<Branch> =
        ((branchesState as? UiState.Ready)?.value ?: emptyList()).map { it.branch }
    val selectedBranch: Branch? =
        branches.firstOrNull { it.id == selectedBranchId } ?: branches.firstOrNull()

    val priceCents = InventoryInput.priceCentsOrNull(price)
    val parsedQuantity = InventoryInput.quantityOrDefault(initialQuantity)
    val showPriceError = price.isNotBlank() && priceCents == null
    val showQuantityError = initialQuantity.isNotBlank() && parsedQuantity == null
    val formValid =
        itemName.isNotBlank() && selectedBranch != null && priceCents != null && parsedQuantity != null

    val onSaveAction = {
        if (canManage && selectedBranch != null && priceCents != null && parsedQuantity != null && itemName.isNotBlank()) {
            mainViewModel.createProduct(
                branchId = selectedBranch.id,
                name = itemName.trim(),
                categoryName = itemCategory.trim().ifBlank { null },
                priceCents = priceCents,
                stock = parsedQuantity,
                onCreated = onBack,
            )
        }
    }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
    ) {
        TopFormBar(
            onBack = onBack,
            canSave = canManage && formValid,
            onSave = onSaveAction,
        )

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            BranchSection(
                branches = branches,
                selectedBranch = selectedBranch,
                onBranchSelected = { selectedBranchId = it },
            )

            ProductDetailsSection(
                itemName = itemName,
                onItemNameChange = { itemName = it },
                itemCategory = itemCategory,
                onItemCategoryChange = { itemCategory = it },
            )

            PricingStockSection(
                price = price,
                onPriceChange = { price = it },
                showPriceError = showPriceError,
                initialQuantity = initialQuantity,
                onQuantityChange = { initialQuantity = it },
                showQuantityError = showQuantityError,
                priceCents = priceCents,
                parsedQuantity = parsedQuantity,
            )

            Button(
                onClick = onSaveAction,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                enabled = canManage && formValid,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.baseline_add_circle_outline_24),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Add to Branch Catalog",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            }

            // Bottom breathing clearance for keyboard and navigation bars
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun TopFormBar(
    onBack: () -> Unit,
    canSave: Boolean,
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
            modifier = Modifier.weight(1f),
        ) {
            IconButton(
                onClick = onBack,
                modifier =
                    Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.outline_arrow_back_24),
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = "New Product",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Catalog Inventory",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        FilledTonalButton(
            onClick = onSave,
            enabled = canSave,
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Icon(
                painter = painterResource(id = R.drawable.outline_check_24),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Save",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ModernCard(
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
        ) {
            content()
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BranchSection(
    branches: List<Branch>,
    selectedBranch: Branch?,
    onBranchSelected: (String) -> Unit,
) {
    Column {
        SectionHeader(
            title = "Target Branch",
            subtitle = "Where this stock will be allocated",
        )

        ModernCard {
            var branchExpanded by remember { mutableStateOf(false) }

            ExposedDropdownMenuBox(
                expanded = branchExpanded,
                onExpandedChange = { if (branches.isNotEmpty()) branchExpanded = it },
            ) {
                OutlinedTextField(
                    value = selectedBranch?.name ?: "Select a Branch",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Branch Location") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = branchExpanded)
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors =
                        OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                        ),
                    modifier =
                        Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                )
                androidx.compose.material3.DropdownMenu(
                    expanded = branchExpanded,
                    onDismissRequest = { branchExpanded = false },
                ) {
                    branches.forEach { branch ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(
                                        text = branch.name,
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                    )
                                    if (branch.location.isNotBlank()) {
                                        Text(
                                            text = branch.location,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            },
                            onClick = {
                                onBranchSelected(branch.id)
                                branchExpanded = false
                            },
                        )
                    }
                }
            }

            if (branches.isEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                FieldError(message = "Create a branch first before adding products.")
            }
        }
    }
}

// endregion

// region ── Section 2 — Product Details ──────────────────────────────────────────

@Composable
private fun ProductDetailsSection(
    itemName: String,
    onItemNameChange: (String) -> Unit,
    itemCategory: String,
    onItemCategoryChange: (String) -> Unit,
) {
    Column {
        SectionHeader(
            title = "Product Details",
            subtitle = "Identify your inventory item",
        )

        ModernCard {
            SharedTextField(
                value = itemName,
                onValueChange = onItemNameChange,
                label = "Item Name *",
                placeHolderText = "e.g. Navel Oranges, Grade A",
            )

            Spacer(modifier = Modifier.height(16.dp))

            SharedTextField(
                value = itemCategory,
                onValueChange = onItemCategoryChange,
                label = "Category (Optional)",
                placeHolderText = "e.g. Fresh Produce, Dairy",
            )
        }
    }
}

// endregion

// region ── Section 3 — Pricing & Stock ──────────────────────────────────────────

@Composable
private fun PricingStockSection(
    price: String,
    onPriceChange: (String) -> Unit,
    showPriceError: Boolean,
    initialQuantity: String,
    onQuantityChange: (String) -> Unit,
    showQuantityError: Boolean,
    priceCents: Long?,
    parsedQuantity: Int?,
) {
    Column {
        SectionHeader(
            title = "Pricing & Inventory",
            subtitle = "Set unit price and opening stock levels",
        )

        ModernCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    SharedTextField(
                        value = price,
                        onValueChange = onPriceChange,
                        label = "Price *",
                        placeHolderText = "0.00",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                    if (showPriceError) {
                        Spacer(modifier = Modifier.height(6.dp))
                        FieldError(message = "Enter valid price > 0")
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    SharedTextField(
                        value = initialQuantity,
                        onValueChange = onQuantityChange,
                        label = "Quantity *",
                        placeHolderText = "0",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                    if (showQuantityError) {
                        Spacer(modifier = Modifier.height(6.dp))
                        FieldError(message = "Enter valid whole count")
                    }
                }
            }

            // Real-time batch valuation preview
            val totalValueCents =
                if (priceCents != null && parsedQuantity != null && parsedQuantity > 0) {
                    priceCents * parsedQuantity
                } else {
                    null
                }

            AnimatedVisibility(
                visible = totalValueCents != null,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                totalValueCents?.let { total ->
                    Spacer(modifier = Modifier.height(24.dp))
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Initial Batch Value",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Text(
                                text = formatKes(total),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                }
            }
        }
    }
}

// endregion

// region ── Error Helper ─────────────────────────────────────────────────────────

@Composable
private fun FieldError(message: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 4.dp, start = 2.dp),
    ) {
        Icon(
            painter = painterResource(id = R.drawable.outline_error_outline_24),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(15.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.error,
        )
    }
}

// endregion
