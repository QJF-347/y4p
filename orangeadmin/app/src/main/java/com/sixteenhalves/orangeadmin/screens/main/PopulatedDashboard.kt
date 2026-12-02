package com.sixteenhalves.orangeadmin.screens.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sixteenhalves.orangeadmin.R
import com.sixteenhalves.orangeadmin.domain.BranchOverview
import com.sixteenhalves.orangeadmin.domain.DashboardSummary
import com.sixteenhalves.orangeadmin.domain.TopSeller
import com.sixteenhalves.orangeadmin.utils.formatKes
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private val CardShape = RoundedCornerShape(24.dp)

@Composable
fun PopulatedDashboard(
    summary: DashboardSummary,
    branchOverviews: List<BranchOverview>,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            AnimatedDashboardItem(index = 0) {
                DashboardHeader()
            }
        }

        item {
            AnimatedDashboardItem(index = 1) {
                MainSalesCard(summary = summary)
            }
        }

        item {
            AnimatedDashboardItem(index = 2) {
                MetricGrid(
                    metrics =
                        listOf(
                            Metric(
                                title = "Orders Today",
                                value = summary.salesTodayCount.toString(),
                                iconRes = R.drawable.baseline_point_of_sale_24,
                            ),
                            Metric(
                                title = "Active Branches",
                                value = summary.branchesCount.toString(),
                                iconRes = R.drawable.outline_call_split_24,
                            ),
                            Metric(
                                title = "POS Devices",
                                value = summary.activeDevices.toString(),
                                iconRes = R.drawable.baseline_point_of_sale_24,
                            ),
                            Metric(
                                title = "Low Stock Items",
                                value = summary.lowStockItems.toString(),
                                iconRes = R.drawable.baseline_inventory_2_24,
                                isAlert = summary.lowStockItems > 0,
                            ),
                        ),
                )
            }
        }

        if (summary.pendingPayments > 0) {
            item {
                AnimatedDashboardItem(index = 3) {
                    PendingPaymentsCard(count = summary.pendingPayments)
                }
            }
        }

        val chartBranches =
            branchOverviews
                .filter { it.stats.todaySalesCents > 0 }
                .sortedByDescending { it.stats.todaySalesCents }
                .take(7)
        if (chartBranches.isNotEmpty()) {
            item {
                AnimatedDashboardItem(index = 4) {
                    BranchSalesChart(branches = chartBranches)
                }
            }
        }

        item {
            AnimatedDashboardItem(index = 5) {
                TopProductsList(topSellers = summary.topSellers)
            }
        }
    }
}

@Composable
private fun AnimatedDashboardItem(
    index: Int,
    content: @Composable () -> Unit,
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay((index * 90L).milliseconds)
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter =
            fadeIn(animationSpec = tween(500, easing = FastOutSlowInEasing)) +
                slideInVertically(
                    initialOffsetY = { it / 5 },
                    animationSpec = tween(500, easing = FastOutSlowInEasing),
                ),
    ) {
        content()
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

@Composable
private fun MainSalesCard(summary: DashboardSummary) {
    val colors = MaterialTheme.colorScheme
    val gradient =
        Brush.linearGradient(
            colors =
                listOf(
                    colors.primary,
                    lerp(colors.primary, colors.tertiary, 0.45f),
                ),
        )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = colors.primary),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Box(modifier = Modifier.background(gradient)) {
            // Soft decorative highlight for depth.
            Box(
                modifier =
                    Modifier
                        .offset(x = 240.dp, y = (-60).dp)
                        .size(180.dp)
                        .clip(CircleShape)
                        .background(colors.onPrimary.copy(alpha = 0.10f)),
            )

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
            }
        }
    }
}

private data class Metric(
    val title: String,
    val value: String,
    val iconRes: Int,
    val isAlert: Boolean = false,
)

@Composable
private fun MetricGrid(metrics: List<Metric>) {
    // Two compact rows of two cards, so the blocks line up on any screen width.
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
                        iconRes = metric.iconRes,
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
    iconRes: Int,
    modifier: Modifier = Modifier,
    isAlert: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val accent = if (isAlert) colors.error else colors.primary
    val tintBackground = if (isAlert) colors.errorContainer else colors.primaryContainer
    val tintContent = if (isAlert) colors.onErrorContainer else colors.onPrimaryContainer

    Card(
        modifier = modifier,
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Box(
                modifier =
                    Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(tintBackground),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = tintContent,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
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
    var startAnimation by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(500.milliseconds)
        startAnimation = true
    }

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
                    val animatedHeight by animateFloatAsState(
                        targetValue = if (startAnimation) targetHeight else 0f,
                        animationSpec = tween(durationMillis = 750, delayMillis = index * 45, easing = FastOutSlowInEasing),
                        label = "bar_anim_$index",
                    )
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
                                        .fillMaxHeight(fraction = animatedHeight.coerceIn(0.02f, 1f))
                                        .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                                        .background(
                                            if (isTop) {
                                                Brush.verticalGradient(
                                                    listOf(colors.primary, lerp(colors.primary, colors.tertiary, 0.4f)),
                                                )
                                            } else {
                                                Brush.verticalGradient(
                                                    listOf(
                                                        colors.primary.copy(alpha = 0.45f),
                                                        colors.primary.copy(alpha = 0.18f),
                                                    ),
                                                )
                                            },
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
