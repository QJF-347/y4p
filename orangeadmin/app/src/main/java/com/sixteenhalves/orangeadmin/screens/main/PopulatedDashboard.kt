package com.sixteenhalves.orangeadmin.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sixteenhalves.orangeadmin.R
import com.sixteenhalves.orangeadmin.domain.BranchOverview
import com.sixteenhalves.orangeadmin.domain.DashboardSummary
import com.sixteenhalves.orangeadmin.domain.TopSeller
import com.sixteenhalves.orangeadmin.utils.formatKes
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val CardShape = RoundedCornerShape(24.dp)

@Composable
fun PopulatedDashboard(
    summary: DashboardSummary,
    branchOverviews: List<BranchOverview>,
    modifier: Modifier = Modifier,
) {
    var showTodayStats by rememberSaveable { mutableStateOf(false) }
    val hasSalesToday = summary.salesTodayCount > 0

    if (showTodayStats && hasSalesToday) {
        TodayStatsSheet(
            summary = summary,
            branchOverviews = branchOverviews,
            onDismiss = { showTodayStats = false },
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            DashboardHeader()
        }

        item {
            MainSalesCard(
                summary = summary,
                onClick = { if (hasSalesToday) showTodayStats = true },
            )
        }

        item {
            MetricGrid(
                metrics =
                    listOf(
                        Metric(
                            title = "Orders Today",
                            value = summary.salesTodayCount.toString(),
                        ),
                        Metric(
                            title = "Active Branches",
                            value = summary.branchesCount.toString(),
                        ),
                        Metric(
                            title = "POS Devices",
                            value = summary.activeDevices.toString(),
                        ),
                        Metric(
                            title = "Low Stock Items",
                            value = summary.lowStockItems.toString(),
                            isAlert = summary.lowStockItems > 0,
                        ),
                    ),
            )
        }

        if (summary.pendingPayments > 0) {
            item {
                PendingPaymentsCard(count = summary.pendingPayments)
            }
        }

        val chartBranches =
            branchOverviews
                .filter { it.stats.todaySalesCents > 0 }
                .sortedByDescending { it.stats.todaySalesCents }
                .take(7)
        if (chartBranches.isNotEmpty()) {
            item {
                BranchSalesChart(branches = chartBranches)
            }
        }

        item {
            TopProductsList(topSellers = summary.topSellers)
        }
    }
}

@Composable
private fun DashboardHeader() {
    Column(modifier = Modifier.padding(bottom = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Dashboard",
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Black),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Pill(
                text = "TODAY",
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Here's what's happening with your stores today.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TodayStatsSheet(
    summary: DashboardSummary,
    branchOverviews: List<BranchOverview>,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 24.dp, end = 24.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column {
                Text(
                    text = "Today's stats",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = todayLabel(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            SheetSalesCard(summary = summary, branchOverviews = branchOverviews)

            if (summary.pendingPayments > 0) {
                PendingPaymentsCard(count = summary.pendingPayments)
            }

            BranchBreakdownCard(branches = branchOverviews)

            TopProductsList(topSellers = summary.topSellers)
        }
    }
}

@Composable
private fun SheetSalesCard(
    summary: DashboardSummary,
    branchOverviews: List<BranchOverview>,
) {
    val colors = MaterialTheme.colorScheme
    val branchesSelling = branchOverviews.count { it.stats.todaySalesCents > 0 }
    val averageOrderCents =
        if (summary.salesTodayCount > 0) summary.salesTodayCents / summary.salesTodayCount else 0L

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = colors.primary),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Sales today",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.onPrimary.copy(alpha = 0.85f),
                )
                Pill(
                    text = "${summary.salesTodayCount} orders",
                    containerColor = colors.onPrimary.copy(alpha = 0.18f),
                    contentColor = colors.onPrimary,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = formatKes(summary.salesTodayCents),
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Black),
                color = colors.onPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SheetStat(
                    label = "Average order",
                    value = formatKes(averageOrderCents),
                    modifier = Modifier.weight(1f),
                )
                SheetStat(
                    label = "Branches selling",
                    value = branchesSelling.toString(),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun SheetStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier =
            modifier
                .clip(RoundedCornerShape(16.dp))
                .background(colors.onPrimary.copy(alpha = 0.12f))
                .padding(14.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
            color = colors.onPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onPrimary.copy(alpha = 0.8f),
        )
    }
}

@Composable
private fun BranchBreakdownCard(branches: List<BranchOverview>) {
    val colors = MaterialTheme.colorScheme
    val selling =
        branches
            .filter { it.stats.todaySalesCents > 0 }
            .sortedByDescending { it.stats.todaySalesCents }

    if (selling.isEmpty()) return

    val maxSale = selling.maxOfOrNull { it.stats.todaySalesCents.toFloat() }?.coerceAtLeast(1f) ?: 1f

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                text = "By branch",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = colors.onSurface,
            )

            selling.forEachIndexed { index, overview ->
                Column(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = overview.branch.name,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text =
                                    if (overview.stats.salesCount == 1) {
                                        "1 order"
                                    } else {
                                        "${overview.stats.salesCount} orders"
                                    },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = formatKes(overview.stats.todaySalesCents),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                            color = colors.onSurface,
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(colors.surfaceContainerHigh),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth(
                                        fraction = (overview.stats.todaySalesCents.toFloat() / maxSale).coerceIn(0.04f, 1f),
                                    )
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(if (index == 0) colors.primary else colors.primary.copy(alpha = 0.45f)),
                        )
                    }
                }
            }
        }
    }
}

private fun todayLabel(): String =
    SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(Date())

@Composable
private fun MainSalesCard(
    summary: DashboardSummary,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme

    Card(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .clickable(enabled = summary.salesTodayCount > 0, onClick = onClick),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = colors.primary),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Box {
            Column(modifier = Modifier.padding(28.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Sales Today",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.onPrimary.copy(alpha = 0.85f),
                    )
                    Pill(
                        text = "${summary.salesTodayCount} orders",
                        containerColor = colors.onPrimary.copy(alpha = 0.18f),
                        contentColor = colors.onPrimary,
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = formatKes(summary.salesTodayCents),
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Black),
                    color = colors.onPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Collected across ${summary.branchesCount} active ${if (summary.branchesCount == 1) "branch" else "branches"}",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onPrimary.copy(alpha = 0.85f),
                )

                if (summary.salesTodayCount > 0) {
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        modifier =
                            Modifier
                                .clip(RoundedCornerShape(50))
                                .background(colors.onPrimary.copy(alpha = 0.14f))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.outline_bar_chart_24),
                            contentDescription = null,
                            tint = colors.onPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Tap for today's breakdown",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.onPrimary,
                        )
                    }
                }
            }
        }
    }
}

private data class Metric(
    val title: String,
    val value: String,
    val isAlert: Boolean = false,
)

@Composable
private fun MetricGrid(metrics: List<Metric>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        metrics.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                row.forEach { metric ->
                    SecondaryMetricCard(
                        title = metric.title,
                        value = metric.value,
                        isAlert = metric.isAlert,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
                if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SecondaryMetricCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    isAlert: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val accent = if (isAlert) colors.error else colors.primary

    Card(
        modifier = modifier,
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PendingPaymentsCard(count: Int) {
    val colors = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = colors.tertiaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.onTertiaryContainer.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.baseline_point_of_sale_24),
                    contentDescription = null,
                    tint = colors.onTertiaryContainer,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Pending Payments",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.onTertiaryContainer,
                )
                Text(
                    text = if (count == 1) "1 payment awaiting confirmation" else "$count payments awaiting confirmation",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onTertiaryContainer.copy(alpha = 0.8f),
                )
            }
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                color = colors.onTertiaryContainer,
            )
        }
    }
}

@Composable
private fun BranchSalesChart(branches: List<BranchOverview>) {
    val colors = MaterialTheme.colorScheme
    val maxSale = branches.maxOfOrNull { it.stats.todaySalesCents.toFloat() } ?: 1f
    val maxIndex = branches.indexOfFirst { it.stats.todaySalesCents.toFloat() == maxSale }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Sales by Branch",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = colors.onSurface,
                )
                Pill(
                    text = "TODAY",
                    containerColor = colors.surfaceContainerHigh,
                    contentColor = colors.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Row(
                modifier = Modifier.fillMaxWidth().height(180.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                branches.forEachIndexed { index, overview ->
                    val sale = overview.stats.todaySalesCents.toFloat()
                    val targetHeight = if (maxSale > 0) sale / maxSale else 0f
                    val isTop = index == maxIndex

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    ) {
                        Box(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            Box(
                                modifier =
                                    Modifier
                                        .width(22.dp)
                                        .fillMaxHeight(fraction = targetHeight.coerceIn(0.02f, 1f))
                                        .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                                        .background(
                                            if (isTop) colors.primary else colors.primary.copy(alpha = 0.45f),
                                        ),
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = overview.branch.name,
                            style =
                                MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isTop) FontWeight.Bold else FontWeight.Medium,
                                ),
                            color = if (isTop) colors.onSurface else colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopProductsList(topSellers: List<TopSeller>) {
    val colors = MaterialTheme.colorScheme
    val maxSold = topSellers.maxOfOrNull { it.quantitySold }?.coerceAtLeast(1) ?: 1

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                text = "Top Products",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = colors.onSurface,
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (topSellers.isEmpty()) {
                Text(
                    text = "No sales recorded yet today.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            } else {
                topSellers.forEachIndexed { index, product ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (index == 0) colors.primary else colors.surfaceContainerHigh,
                                    ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                                color = if (index == 0) colors.onPrimary else colors.onSurfaceVariant,
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = product.name,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(colors.surfaceContainerHigh),
                            ) {
                                Box(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth(fraction = (product.quantitySold.toFloat() / maxSold).coerceIn(0.04f, 1f))
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(if (index == 0) colors.primary else colors.primary.copy(alpha = 0.45f)),
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${product.quantitySold}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = colors.onSurface,
                            )
                            Text(
                                text = "sold",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }

                    if (index < topSellers.size - 1) {
                        HorizontalDivider(color = colors.onSurface.copy(alpha = 0.06f))
                    }
                }
            }
        }
    }
}

@Composable
private fun Pill(
    text: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
) {
    Box(
        modifier =
            Modifier
                .clip(RoundedCornerShape(50))
                .background(containerColor)
                .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = contentColor,
        )
    }
}
