package com.sixteenhalves.orangeadmin.screens.main

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sixteenhalves.orangeadmin.R
import com.sixteenhalves.orangeadmin.domain.BranchDetail
import com.sixteenhalves.orangeadmin.domain.DeviceInfo
import com.sixteenhalves.orangeadmin.domain.InventoryProduct
import com.sixteenhalves.orangeadmin.domain.UiState
import com.sixteenhalves.orangeadmin.utils.formatKes
import com.sixteenhalves.orangeadmin.viewmodels.MainViewModel

@Composable
fun BranchDetailScreen(
    mainViewModel: MainViewModel,
    branchId: String,
    onAddDevice: () -> Unit,
    onAddInventory: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    canManage: Boolean = true,
) {
    val state by mainViewModel.branchDetail.collectAsStateWithLifecycle()

    LaunchedEffect(branchId) {
        mainViewModel.openBranch(branchId)
    }

    when (val current = state) {
        is UiState.Loading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        }

        is UiState.Failed -> {
            BranchDetailError(
                message = current.message,
                onRetry = { mainViewModel.openBranch(branchId) },
                onBack = onBack,
                modifier = modifier,
            )
        }

        is UiState.Empty -> {
            BranchDetailError(
                message = stringResource(R.string.bds_not_found_message),
                onRetry = { mainViewModel.openBranch(branchId) },
                onBack = onBack,
                modifier = modifier,
            )
        }

        is UiState.Ready -> {
            BranchDetailContent(
                detail = current.value,
                onAddDevice = onAddDevice,
                onAddInventory = onAddInventory,
                onRevokeDevice = { device -> mainViewModel.revokeDevice(branchId, device.id) },
                onDeleteDevice = { device -> mainViewModel.deleteDevice(branchId, device.id) },
                canManage = canManage,
                modifier = modifier,
            )
        }
    }
}


@Composable
private fun BranchDetailContent(
    detail: BranchDetail,
    onAddDevice: () -> Unit,
    onAddInventory: () -> Unit,
    onRevokeDevice: (DeviceInfo) -> Unit,
    onDeleteDevice: (DeviceInfo) -> Unit,
    canManage: Boolean,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 32.dp),
    ) {
        BranchHeader(detail)
        Spacer(modifier = Modifier.height(48.dp))

        SalesOverviewSection(detail)
        Spacer(modifier = Modifier.height(48.dp))

        InventoryInsightsSection(detail)
        Spacer(modifier = Modifier.height(48.dp))

        InventorySection(
            products = detail.products,
            onAddInventory = onAddInventory,
            canManage = canManage,
        )
        Spacer(modifier = Modifier.height(48.dp))

        DevicesSection(
            devices = detail.devices,
            onAddDevice = onAddDevice,
            onRevokeDevice = onRevokeDevice,
            onDeleteDevice = onDeleteDevice,
            canManage = canManage,
        )
        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
private fun BranchHeader(detail: BranchDetail) {
    val branch = detail.branch

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = branch.name,
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Black),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = branch.location.ifBlank { branch.code },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
            )
        }

        StatusIndicator(isActive = branch.isActive)
    }
}

@Composable
private fun SalesOverviewSection(detail: BranchDetail) {
    val stats = detail.stats

    SectionHeader(
        title = stringResource(R.string.bds_sales_overview),
        subtitle = stringResource(R.string.bds_sales_overview_subtitle),
    )
    Spacer(modifier = Modifier.height(20.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        MetricCard(
            title = stringResource(R.string.common_todays_sales),
            value = formatKes(stats.todaySalesCents),
            modifier = Modifier.weight(1f),
            isHero = true,
            iconRes = R.drawable.outline_bar_chart_24,
        )
        MetricCard(
            title = stringResource(R.string.bds_total_devices),
            value = stats.devicesCount.toString(),
            modifier = Modifier.weight(1f),
            iconRes = R.drawable.baseline_point_of_sale_24,
        )
    }
}

@Composable
private fun InventoryInsightsSection(detail: BranchDetail) {
    val products = detail.products
    val topSeller = detail.stats.topSellers.firstOrNull()
    val totalStock = products.sumOf { it.stock }
    val lowStockCount = products.count { it.isLowStock }

    SectionHeader(
        title = stringResource(R.string.bds_inventory_insights),
        subtitle = stringResource(R.string.bds_inventory_insights_subtitle),
    )
    Spacer(modifier = Modifier.height(20.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        InsightCard(
            title = stringResource(R.string.bds_total_stock),
            value = totalStock.toString(),
            subtitle = stringResource(R.string.bds_units_available),
            modifier = Modifier.weight(1f),
        )
        InsightCard(
            title = stringResource(R.string.common_low_stock),
            value = lowStockCount.toString(),
            subtitle = stringResource(R.string.bds_items_depleting),
            isAlert = true,
            modifier = Modifier.weight(1f),
        )
    }
    Spacer(modifier = Modifier.height(16.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        InsightCard(
            title = stringResource(R.string.bds_top_seller),
            value = topSeller?.name ?: "—",
            subtitle = topSeller?.let { pluralStringResource(R.plurals.bds_units_sold, it.quantitySold, it.quantitySold) } ?: stringResource(R.string.bds_no_sales_today),
            modifier = Modifier.weight(1f),
        )
        InsightCard(
            title = stringResource(R.string.bds_products),
            value = products.size.toString(),
            subtitle = stringResource(R.string.bds_in_catalog),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun BranchDetailError(
    message: String,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.outline_error_24),
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = stringResource(R.string.bds_not_found_title),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(32.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = onRetry,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp),
                    ) {
                        Text(stringResource(R.string.common_try_again), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                    Button(
                        onClick = onBack,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp),
                    ) {
                        Text(stringResource(R.string.bds_return), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    }
}

@Composable
private fun InventorySection(
    products: List<InventoryProduct>,
    onAddInventory: () -> Unit,
    canManage: Boolean,
) {
    SectionHeaderWithAction(
        title = stringResource(R.string.bds_inventory_management),
        subtitle = stringResource(R.string.bds_inventory_management_subtitle),
        showAction = canManage,
        iconRes = R.drawable.outline_add_24,
        contentDescription = stringResource(R.string.bds_add_item),
        onAction = onAddInventory,
    )
    Spacer(modifier = Modifier.height(20.dp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            if (products.isEmpty()) {
                Text(
                    text = stringResource(R.string.bds_no_products),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 16.dp),
                )
            } else {
                InventoryTableHeader()
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                    modifier = Modifier.padding(bottom = 4.dp),
                )

                products.forEachIndexed { index, item ->
                    InventoryProductRow(
                        product = item,
                        canManage = canManage,
                        onRestock = onAddInventory,
                    )
                    if (index < products.size - 1) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                    }
                }
            }
        }
    }
}

@Composable
private fun InventoryTableHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.bds_col_product),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stringResource(R.string.bds_col_stock),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(56.dp),
            textAlign = TextAlign.End,
        )
        Text(
            text = stringResource(R.string.bds_col_price),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(80.dp),
            textAlign = TextAlign.End,
        )
        Box(modifier = Modifier.width(88.dp)) {
            Text(
                text = stringResource(R.string.bds_col_action),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterEnd),
            )
        }
    }
}

@Composable
private fun InventoryProductRow(
    product: InventoryProduct,
    canManage: Boolean,
    onRestock: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = product.name,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = product.categoryName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
        Text(
            text = product.stock.toString(),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (product.isLowStock) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (product.isLowStock) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(56.dp),
            textAlign = TextAlign.Center,
        )
        Text(
            text = formatKes(product.priceCents),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(80.dp),
            textAlign = TextAlign.Center,
        )
        Box(modifier = Modifier.width(88.dp), contentAlignment = Alignment.CenterEnd) {
            if (canManage) {
                RestockButton(isLowStock = product.isLowStock, onClick = onRestock)
            }
        }
    }
}

@Composable
private fun RestockButton(
    isLowStock: Boolean,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        modifier = Modifier.height(36.dp),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = if (isLowStock) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
                contentColor = if (isLowStock) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer,
            ),
    ) {
        Text(stringResource(R.string.bds_restock), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
    }
}

@Composable
private fun DevicesSection(
    devices: List<DeviceInfo>,
    onAddDevice: () -> Unit,
    onRevokeDevice: (DeviceInfo) -> Unit,
    onDeleteDevice: (DeviceInfo) -> Unit,
    canManage: Boolean,
) {
    var pendingRevoke by remember { mutableStateOf<DeviceInfo?>(null) }
    var pendingDelete by remember { mutableStateOf<DeviceInfo?>(null) }

    SectionHeaderWithAction(
        title = stringResource(R.string.pds_pos_devices),
        subtitle = stringResource(R.string.bds_pos_devices_subtitle),
        showAction = canManage,
        iconRes = R.drawable.outline_add_24,
        contentDescription = stringResource(R.string.bds_add_device),
        onAction = onAddDevice,
    )
    Spacer(modifier = Modifier.height(20.dp))

    if (devices.isEmpty()) {
        EmptyDevicesCard(onAddDevice = onAddDevice)
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            devices.forEach { device ->
                DeviceCard(
                    device = device,
                    canManage = canManage,
                    onRequestRevoke = { pendingRevoke = device },
                    onRequestDelete = { pendingDelete = device },
                )
            }
        }
    }

    pendingRevoke?.let { device ->
        val fallbackName = stringResource(R.string.bds_pos_device_fallback)
        DestructiveConfirmationDialog(
            title = stringResource(R.string.bds_revoke_device_title),
            message = stringResource(R.string.bds_revoke_device_message, device.name.ifBlank { fallbackName }, device.code),
            confirmText = stringResource(R.string.bds_revoke),
            onConfirm = {
                pendingRevoke = null
                onRevokeDevice(device)
            },
            onDismiss = { pendingRevoke = null },
        )
    }

    pendingDelete?.let { device ->
        val fallbackName = stringResource(R.string.bds_pos_device_fallback)
        DestructiveConfirmationDialog(
            title = stringResource(R.string.bds_delete_device_title),
            message = stringResource(R.string.bds_delete_device_message, device.name.ifBlank { fallbackName }, device.code),
            confirmText = stringResource(R.string.common_delete),
            onConfirm = {
                pendingDelete = null
                onDeleteDevice(device)
            },
            onDismiss = { pendingDelete = null },
        )
    }
}

@Composable
private fun EmptyDevicesCard(onAddDevice: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.bds_no_devices_title),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.bds_no_devices_message),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.bds_no_devices_hint),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = onAddDevice,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp),
            ) {
                Text(stringResource(R.string.bds_add_pos_device), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
private fun DeviceCard(
    device: DeviceInfo,
    canManage: Boolean,
    onRequestRevoke: () -> Unit,
    onRequestDelete: () -> Unit,
) {
    val seen = lastSeenState(device.lastSeenAt)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.baseline_point_of_sale_24),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = device.name.ifBlank { stringResource(R.string.bds_pos_device_fallback) },
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = device.code,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = seen.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (seen.stale) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                DeviceStatusChip(isRevoked = device.isRevoked)
                if (canManage && !device.isRevoked) {
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(
                        onClick = onRequestRevoke,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.bds_revoke),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
                if (canManage && device.isRevoked) {
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(
                        onClick = onRequestDelete,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.common_delete),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeviceStatusChip(isRevoked: Boolean) {
    val chipColor = if (isRevoked) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
    val chipTextColor = if (isRevoked) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
    val label = if (isRevoked) stringResource(R.string.bds_revoked) else stringResource(R.string.common_active)

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(chipColor)
            .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = chipTextColor,
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String? = null,
    paddingBottom: Dp = 0.dp,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(bottom = paddingBottom),
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SectionHeaderWithAction(
    title: String,
    subtitle: String? = null,
    showAction: Boolean,
    iconRes: Int,
    contentDescription: String,
    onAction: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SectionHeader(
            title = title,
            subtitle = subtitle,
            paddingBottom = 0.dp,
        )
        if (showAction) {
            IconButton(
                onClick = onAction,
                modifier =
                    Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = contentDescription,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

@Composable
private fun StatusIndicator(isActive: Boolean) {
    val color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
    val text = if (isActive) stringResource(R.string.common_active) else stringResource(R.string.common_inactive)

    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
        Box(
            modifier =
                Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    isHero: Boolean = false,
    iconRes: Int? = null,
) {
    val containerColor = if (isHero) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val valueColor = if (isHero) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val labelColor = if (isHero) {
        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Column(modifier = Modifier.weight(1f).padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = labelColor,
                    )
                    if (iconRes != null) {
                        Icon(
                            painter = painterResource(id = iconRes),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = labelColor,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    color = valueColor,
                )
            }
        }
    }
}

@Composable
fun InsightCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    isAlert: Boolean = false,
) {
    val containerColor = if (isAlert) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainerLow
    val textColor = if (isAlert) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface
    val labelColor = if (isAlert) MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = labelColor,
                )
                // ── Trend icon placeholder ──
                Icon(
                    painter = painterResource(id = R.drawable.outline_bar_chart_24),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = labelColor.copy(alpha = 0.6f),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                color = textColor,
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = labelColor,
                )
            }
        }
    }
}

@Composable
private fun DestructiveConfirmationDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmText, color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_cancel))
            }
        },
    )
}
private data class LastSeenState(val label: String, val stale: Boolean)

@Composable
private fun lastSeenState(iso: String?): LastSeenState {
    if (iso.isNullOrBlank()) return LastSeenState(stringResource(R.string.bds_never_synced), stale = true)
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val seen =
            runCatching { java.time.OffsetDateTime.parse(iso).toInstant() }.getOrNull()
                ?: return LastSeenState(stringResource(R.string.bds_never_synced), stale = true)
        val minutes = java.time.Duration.between(seen, java.time.Instant.now()).toMinutes().coerceAtLeast(0)
        val label =
            when {
                minutes < 1 -> stringResource(R.string.bds_seen_just_now)
                minutes < 60 -> stringResource(R.string.bds_seen_minutes_ago, minutes)
                minutes < 24 * 60 -> stringResource(R.string.bds_seen_hours_ago, minutes / 60)
                else -> stringResource(R.string.bds_seen_days_ago, minutes / (24 * 60))
            }
        LastSeenState(label, stale = minutes >= 24 * 60)
    } else {
        LastSeenState(stringResource(R.string.common_active), stale = false)
    }
}
