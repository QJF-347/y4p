package org.whoismacy.mainconsumapp.ui.screens.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import orangemain.shared.generated.resources.Res
import orangemain.shared.generated.resources.close
import orangemain.shared.generated.resources.receipt
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import org.whoismacy.mainconsumapp.data.model.PaymentMethod
import org.whoismacy.mainconsumapp.data.model.PaymentStatus
import org.whoismacy.mainconsumapp.data.model.Sale
import org.whoismacy.mainconsumapp.data.model.SaleItem
import org.whoismacy.mainconsumapp.ui.components.ReceiptView
import org.whoismacy.mainconsumapp.ui.components.SearchBar
import org.whoismacy.mainconsumapp.util.CurrencyFormatter
import org.whoismacy.mainconsumapp.util.DateTimeUtil

private val CompactBreakpoint = 600.dp

@Composable
fun HistoryScreen(viewModel: HistoryViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()

    BoxWithConstraints(
        modifier =
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
    ) {
        val isCompact = maxWidth < CompactBreakpoint

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            HistoryHeader(
                filteredCount = state.filteredSales.size,
                totalCount = state.allSales.size,
            )

            if (!state.isOnline && state.pendingMpesaCount > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                OfflinePendingNotice(count = state.pendingMpesaCount)
            }

            Spacer(modifier = Modifier.height(10.dp))

            DailySummarySection(
                summary = state.dailySummary,
                isCompact = isCompact,
            )

            Spacer(modifier = Modifier.height(8.dp))

            HistoryFilterBar(
                searchQuery = state.searchQuery,
                dateFilter = state.dateFilter,
                sortOrder = state.sortOrder,
                onSearchQueryChanged = viewModel::onSearchQueryChanged,
                onDateFilterChanged = viewModel::onDateFilterChanged,
                onSortOrderChanged = viewModel::onSortOrderChanged,
            )

            Spacer(modifier = Modifier.height(8.dp))

            HistoryListContent(
                state = state,
                onSelectSale = viewModel::selectSale,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
        }
    }

    val selectedSale = state.selectedSale
    if (state.isDetailShowing && selectedSale != null) {
        ReceiptDetailDialog(
            sale = selectedSale,
            items = state.selectedSaleItems,
            onDismiss = viewModel::dismissDetail,
        )
    }
}

@Composable
private fun HistoryHeader(
    filteredCount: Int,
    totalCount: Int,
) {
    val subtitle =
        if (filteredCount == totalCount) {
            "${pluralizeCount(totalCount, "transaction")} recorded"
        } else {
            "Showing $filteredCount of ${pluralizeCount(totalCount, "transaction")}"
        }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Sales History",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun OfflinePendingNotice(count: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.errorContainer,
    ) {
        Text(
            text = "No internet connection — ${pluralizeCount(count, "pending M-PESA sale")} " +
                "can't be confirmed until you're back online.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        )
    }
}

private data class SummaryMetric(
    val label: String,
    val value: String,
    val highlighted: Boolean = false,
)

@Composable
private fun DailySummarySection(
    summary: DailySummary,
    isCompact: Boolean,
) {
    val totalMetric =
        SummaryMetric(
            label = "Today · ${pluralizeCount(summary.totalSales, "sale")}",
            value = CurrencyFormatter.format(summary.totalRevenue),
            highlighted = true,
        )
    val cashMetric =
        SummaryMetric(
            label = "Cash · ${summary.cashSales}",
            value = CurrencyFormatter.format(summary.cashRevenue),
        )
    val mpesaMetric =
        SummaryMetric(
            label = "M-PESA · ${summary.mpesaSales}",
            value = CurrencyFormatter.format(summary.mpesaRevenue),
        )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        if (isCompact) {
            CompactSummaryContent(
                totalMetric = totalMetric,
                cashMetric = cashMetric,
                mpesaMetric = mpesaMetric,
            )
        } else {
            ExpandedSummaryContent(
                metrics = listOf(totalMetric, cashMetric, mpesaMetric),
            )
        }
    }
}

@Composable
private fun CompactSummaryContent(
    totalMetric: SummaryMetric,
    cashMetric: SummaryMetric,
    mpesaMetric: SummaryMetric,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = totalMetric.label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = totalMetric.value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompactBreakdownItem(
                metric = cashMetric,
                modifier = Modifier.weight(1f),
            )
            VerticalDivider(
                modifier = Modifier.padding(horizontal = 10.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
            )
            CompactBreakdownItem(
                metric = mpesaMetric,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun CompactBreakdownItem(
    metric: SummaryMetric,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = metric.label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = metric.value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ExpandedSummaryContent(metrics: List<SummaryMetric>) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        metrics.forEachIndexed { index, metric ->
            if (index > 0) {
                VerticalDivider(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = metric.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = metric.value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color =
                        if (metric.highlighted) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun HistoryFilterBar(
    searchQuery: String,
    dateFilter: DateFilter,
    sortOrder: SortOrder,
    onSearchQueryChanged: (String) -> Unit,
    onDateFilterChanged: (DateFilter) -> Unit,
    onSortOrderChanged: (SortOrder) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SearchBar(
            query = searchQuery,
            onQueryChange = onSearchQueryChanged,
            placeholder = "Search receipt #, method, or ref",
        )

        Spacer(modifier = Modifier.height(2.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(DateFilter.entries, key = { it.name }) { filter ->
                    FilterChip(
                        selected = dateFilter == filter,
                        onClick = { onDateFilterChanged(filter) },
                        label = { Text(filter.label) },
                    )
                }
            }

            SortOrderSelector(
                selected = sortOrder,
                onSelected = onSortOrderChanged,
            )
        }
    }
}

@Composable
private fun SortOrderSelector(
    selected: SortOrder,
    onSelected: (SortOrder) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        FilterChip(
            selected = selected != SortOrder.NEWEST_FIRST,
            onClick = { expanded = true },
            label = { Text("Sort: ${selected.label}") },
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            SortOrder.entries.forEach { order ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = order.label,
                            fontWeight = if (order == selected) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelected(order)
                    },
                )
            }
        }
    }
}

@Composable
private fun HistoryListContent(
    state: HistoryState,
    onSelectSale: (Sale) -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        state.isLoading -> {
            Box(modifier = modifier, contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        state.filteredSales.isEmpty() -> {
            EmptyHistoryState(
                hasFilters = state.searchQuery.isNotBlank() || state.dateFilter != DateFilter.ALL,
                modifier = modifier,
            )
        }

        else -> {
            LazyColumn(
                modifier = modifier,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(state.filteredSales, key = { it.id }) { sale ->
                    SaleItemRow(
                        sale = sale,
                        onClick = { onSelectSale(sale) },
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyHistoryState(
    hasFilters: Boolean,
    modifier: Modifier = Modifier,
) {
    val title = if (hasFilters) "No matching transactions" else "No sales yet"
    val subtitle =
        if (hasFilters) {
            "Try clearing your search or choosing another date range"
        } else {
            "Completed orders from the POS will appear here"
        }

    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun SaleItemRow(
    sale: Sale,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp, pressedElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SaleRowHeader(sale = sale)
            SaleMessageBanner(message = buildSaleMessage(sale))
            SaleRowFooter(sale = sale)
        }
    }
}

@Composable
private fun SaleRowHeader(sale: Sale) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "#${sale.receiptNumber}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = DateTimeUtil.formatSimpleDateTime(sale.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = CurrencyFormatter.format(sale.totalAmount),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            StatusBadge(status = sale.paymentStatus)
        }
    }
}

@Composable
private fun SaleMessageBanner(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun SaleRowFooter(sale: Sale) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FlowRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            PaymentMethodChips(sale = sale)

            if (!sale.cashierName.isNullOrBlank()) {
                MetaChip(label = "Cashier: ${sale.cashierName}")
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        SyncStatusChip(synced = sale.synced)
    }
}

@Composable
private fun PaymentMethodChips(sale: Sale) {
    when (sale.paymentMethod) {
        PaymentMethod.SPLIT -> {
            MetaChip(label = "Split", emphasized = true)
            MetaChip(label = "Cash: ${CurrencyFormatter.format(sale.cashAmount)}")
            MetaChip(label = "M-PESA: ${CurrencyFormatter.format(sale.totalAmount - sale.cashAmount)}")
        }

        PaymentMethod.MPESA -> {
            MetaChip(label = "M-PESA", emphasized = true)
        }

        PaymentMethod.CASH -> {
            MetaChip(label = "Cash", emphasized = true)
        }
    }
}

@Composable
private fun MetaChip(
    label: String,
    emphasized: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val containerColor =
        if (emphasized) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        }
    val textColor =
        if (emphasized) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = containerColor,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (emphasized) FontWeight.SemiBold else FontWeight.Medium,
            color = textColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun SyncStatusChip(synced: Boolean) {
    val label = if (synced) "Synced" else "Pending sync"
    val tint = if (synced) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(tint),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
        )
    }
}

private enum class StatusTone {
    PAID,
    FAILED,
    PENDING,
}

@Composable
private fun StatusBadge(
    status: PaymentStatus,
    modifier: Modifier = Modifier,
) {
    val (tone, label) =
        when (status) {
            PaymentStatus.PAID -> StatusTone.PAID to "Paid"
            PaymentStatus.FAILED -> StatusTone.FAILED to "Failed"
            PaymentStatus.PENDING -> StatusTone.PENDING to "Pending"
        }
    val (bgColor, textColor) = statusColors(tone)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(100.dp),
        color = bgColor,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(textColor),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = textColor,
            )
        }
    }
}

@Composable
private fun statusColors(tone: StatusTone): Pair<Color, Color> =
    when (tone) {
        StatusTone.PAID -> {
            MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        }

        StatusTone.FAILED -> {
            MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
        }

        StatusTone.PENDING -> {
            MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        }
    }

@Composable
private fun ReceiptDetailDialog(
    sale: Sale,
    items: List<SaleItem>,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Card(
            modifier =
                Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 520.dp)
                    .fillMaxHeight(0.88f)
                    .padding(vertical = 16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Receipt #${sale.receiptNumber}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = DateTimeUtil.formatSimpleDateTime(sale.createdAt),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            painter = painterResource(Res.drawable.close),
                            contentDescription = "Close",
                        )
                    }
                }

                HorizontalDivider()

                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        ReceiptView(sale = sale, items = items)
                    }
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                    ) {
                        Text("Close", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

private fun buildSaleMessage(sale: Sale): String {
    val refSuffix = sale.mpesaRef?.takeIf { it.isNotBlank() }?.let { " · Ref: $it" } ?: ""
    return when (sale.paymentStatus) {
        PaymentStatus.FAILED -> "Payment failed$refSuffix"
        PaymentStatus.PENDING -> "Awaiting payment confirmation$refSuffix"
        PaymentStatus.PAID -> buildPaidSaleMessage(sale, refSuffix)
    }
}

private fun buildPaidSaleMessage(
    sale: Sale,
    refSuffix: String,
): String =
    when (sale.paymentMethod) {
        PaymentMethod.CASH -> {
            if (sale.changeAmount > 0.0) {
                "Tendered ${CurrencyFormatter.format(sale.amountReceived)} · " +
                    "Change ${CurrencyFormatter.format(sale.changeAmount)}"
            } else {
                "Paid in full via Cash"
            }
        }

        PaymentMethod.MPESA -> {
            val ref = sale.mpesaRef?.takeIf { it.isNotBlank() }
            if (ref != null) "M-PESA transaction confirmed · Ref: $ref" else "Paid via M-PESA"
        }

        PaymentMethod.SPLIT -> {
            val cash = CurrencyFormatter.format(sale.cashAmount)
            val mpesa = CurrencyFormatter.format(sale.totalAmount - sale.cashAmount)
            "Split payment: Cash $cash + M-PESA $mpesa$refSuffix"
        }
    }

private fun pluralizeCount(
    count: Int,
    singular: String,
    plural: String = "${singular}s",
): String = "$count ${if (count == 1) singular else plural}"
