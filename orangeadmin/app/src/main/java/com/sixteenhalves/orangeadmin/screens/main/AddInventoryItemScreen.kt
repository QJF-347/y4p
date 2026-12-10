package com.sixteenhalves.orangeadmin.screens.main

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.DropdownMenu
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.sixteenhalves.orangeadmin.R
import com.sixteenhalves.orangeadmin.components.shared.SharedTextField
import com.sixteenhalves.orangeadmin.domain.Branch
import com.sixteenhalves.orangeadmin.domain.UiState
import com.sixteenhalves.orangeadmin.utils.InventoryInput
import com.sixteenhalves.orangeadmin.utils.formatKes
import com.sixteenhalves.orangeadmin.viewmodels.MainViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var imageBytes by remember { mutableStateOf<ByteArray?>(null) }
    var imageMimeType by remember { mutableStateOf("image/jpeg") }
    var imageLink by remember { mutableStateOf("") }
    var imageError by remember { mutableStateOf<String?>(null) }

    // The picked file is read here so the view model only ever sees bytes.
    val imagePicker =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri == null) return@rememberLauncherForActivityResult
            imageError = null
            imageLink = ""
            imageUri = uri
            scope.launch {
                val loaded =
                    withContext(Dispatchers.IO) {
                        runCatching {
                            val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
                            mime to context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        }.getOrNull()
                    }
                val bytes = loaded?.second
                if (bytes == null) {
                    imageUri = null
                    imageBytes = null
                    imageError = context.getString(R.string.aii_image_read_error)
                    return@launch
                }
                if (bytes.size > MAX_IMAGE_BYTES) {
                    imageUri = null
                    imageBytes = null
                    imageError = context.getString(R.string.aii_image_too_large)
                    return@launch
                }
                imageMimeType = loaded.first
                imageBytes = bytes
            }
        }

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
                imageUrl = imageLink.trim().ifBlank { null },
                imageBytes = imageBytes,
                imageMimeType = imageMimeType,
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

            ProductImageSection(
                imageUri = imageUri,
                imageLink = imageLink,
                onImageLinkChange = {
                    imageLink = it
                    imageUri = null
                    imageBytes = null
                    imageError = null
                },
                imageError = imageError,
                onPickImage = { imagePicker.launch("image/*") },
                onClearImage = {
                    imageUri = null
                    imageBytes = null
                    imageLink = ""
                    imageError = null
                },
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
                Text(
                    text = stringResource(R.string.aii_add_to_catalog),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            }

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
                    contentDescription = stringResource(R.string.common_back),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = stringResource(R.string.bai_new_product),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.aii_catalog_inventory),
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
            Text(
                text = stringResource(R.string.common_save),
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
            title = stringResource(R.string.aii_target_branch),
            subtitle = stringResource(R.string.aii_target_branch_subtitle),
        )

        ModernCard {
            var branchExpanded by remember { mutableStateOf(false) }

            ExposedDropdownMenuBox(
                expanded = branchExpanded,
                onExpandedChange = { if (branches.isNotEmpty()) branchExpanded = it },
            ) {
                OutlinedTextField(
                    value = selectedBranch?.name ?: stringResource(R.string.aii_select_branch),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.aii_branch_location)) },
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
                DropdownMenu(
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
                FieldError(message = stringResource(R.string.aii_create_branch_first))
            }
        }
    }
}

@Composable
private fun ProductDetailsSection(
    itemName: String,
    onItemNameChange: (String) -> Unit,
    itemCategory: String,
    onItemCategoryChange: (String) -> Unit,
) {
    Column {
        SectionHeader(
            title = stringResource(R.string.aii_product_details),
            subtitle = stringResource(R.string.aii_product_details_subtitle),
        )

        ModernCard {
            SharedTextField(
                value = itemName,
                onValueChange = onItemNameChange,
                label = stringResource(R.string.aii_item_name_label),
                placeHolderText = stringResource(R.string.aii_item_name_placeholder),
            )

            Spacer(modifier = Modifier.height(16.dp))

            SharedTextField(
                value = itemCategory,
                onValueChange = onItemCategoryChange,
                label = stringResource(R.string.aii_category_label),
                placeHolderText = stringResource(R.string.aii_category_placeholder),
            )
        }
    }
}

private const val MAX_IMAGE_BYTES = 2 * 1024 * 1024

@Composable
private fun ProductImageSection(
    imageUri: Uri?,
    imageLink: String,
    onImageLinkChange: (String) -> Unit,
    imageError: String?,
    onPickImage: () -> Unit,
    onClearImage: () -> Unit,
) {
    Column {
        SectionHeader(
            title = stringResource(R.string.aii_product_image),
            subtitle = stringResource(R.string.aii_product_image_subtitle),
        )

        ModernCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier =
                        Modifier
                            .size(88.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center,
                ) {
                    // Sits underneath the photo, so it is also the failed-load fallback.
                    Icon(
                        painter = painterResource(id = R.drawable.baseline_cloud_upload_24),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp),
                    )
                    val preview = imageUri ?: imageLink.trim().ifBlank { null }
                    if (preview != null) {
                        AsyncImage(
                            model = preview,
                            contentDescription = stringResource(R.string.aii_image_preview_desc),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    FilledTonalButton(
                        onClick = onPickImage,
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.aii_choose_image),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                    if (imageUri != null || imageLink.isNotBlank()) {
                        TextButton(onClick = onClearImage) { Text(stringResource(R.string.common_remove)) }
                    }
                    Text(
                        text = stringResource(R.string.aii_image_formats_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            SharedTextField(
                value = imageLink,
                onValueChange = onImageLinkChange,
                label = stringResource(R.string.aii_image_link_label),
                placeHolderText = "https://…",
            )

            if (imageError != null) {
                Spacer(modifier = Modifier.height(6.dp))
                FieldError(message = imageError)
            }
        }
    }
}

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
            title = stringResource(R.string.aii_pricing_inventory),
            subtitle = stringResource(R.string.aii_pricing_inventory_subtitle),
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
                        label = stringResource(R.string.aii_price_label),
                        placeHolderText = "0.00",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                    if (showPriceError) {
                        Spacer(modifier = Modifier.height(6.dp))
                        FieldError(message = stringResource(R.string.aii_price_error))
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    SharedTextField(
                        value = initialQuantity,
                        onValueChange = onQuantityChange,
                        label = stringResource(R.string.aii_quantity_label),
                        placeHolderText = "0",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                    if (showQuantityError) {
                        Spacer(modifier = Modifier.height(6.dp))
                        FieldError(message = stringResource(R.string.aii_quantity_error))
                    }
                }
            }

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
                                text = stringResource(R.string.aii_initial_batch_value),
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
