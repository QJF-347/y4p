package org.whoismacy.mainconsumapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import orangemain.shared.generated.resources.Res
import orangemain.shared.generated.resources.add
import org.jetbrains.compose.resources.painterResource
import org.whoismacy.mainconsumapp.data.model.Product
import org.whoismacy.mainconsumapp.util.CurrencyFormatter

private val CardCornerRadius = 20.dp
private val CardHeight = 280.dp

@Composable
fun ProductCard(
    product: Product,
    onClick: (Product) -> Unit,
    modifier: Modifier = Modifier,
    quantityInCart: Int = 0,
) {
    val shape = RoundedCornerShape(CardCornerRadius)
    val inCart = quantityInCart > 0
    val maxedOut = quantityInCart >= product.stockQuantity
    val borderColor =
        if (inCart) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        } else {
            MaterialTheme.colorScheme.outlineVariant
        }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(CardHeight)
            .clip(shape)
            .clickable(enabled = !maxedOut) { onClick(product) },
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(width = 1.dp, color = borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ProductImageSection(
                product = product,
                quantityInCart = quantityInCart,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
            ProductDetailsSection(
                product = product,
                quantityInCart = quantityInCart,
                maxedOut = maxedOut,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ProductImageSection(
    product: Product,
    quantityInCart: Int,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        ProductImage(
            imageUrl = product.imageUrl,
            contentDescription = product.name,
            shape = RoundedCornerShape(topStart = CardCornerRadius, topEnd = CardCornerRadius),
            placeholderIconSize = 44.dp,
            modifier = Modifier.fillMaxSize(),
        )
        if (quantityInCart > 0) {
            CartQuantityBadge(
                quantity = quantityInCart,
                modifier = Modifier.align(Alignment.TopEnd).padding(10.dp),
            )
        }
    }
}

@Composable
private fun CartQuantityBadge(
    quantity: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
        shadowElevation = 2.dp,
    ) {
        Text(
            text = quantity.toString(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun ProductDetailsSection(
    product: Product,
    quantityInCart: Int,
    maxedOut: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = product.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = CurrencyFormatter.format(product.price),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                AddToCartButton(maxedOut = maxedOut)
            }

            StockLabel(
                stockQuantity = product.stockQuantity,
                quantityInCart = quantityInCart,
            )
        }
    }
}

@Composable
private fun AddToCartButton(maxedOut: Boolean) {
    val containerAlpha = if (maxedOut) 0.35f else 0.7f
    val iconAlpha = if (maxedOut) 0.35f else 1f
    val description = if (maxedOut) "Stock limit reached" else "Add to cart"

    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = containerAlpha)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(Res.drawable.add),
            contentDescription = description,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = iconAlpha),
            modifier = Modifier.size(18.dp),
        )
    }
}

private enum class StockTone {
    NORMAL,
    PRIMARY,
    ERROR,
}

private data class StockVisuals(
    val label: String,
    val tone: StockTone,
    val emphasize: Boolean,
)

private fun resolveStockVisuals(
    stockQuantity: Int,
    quantityInCart: Int,
): StockVisuals =
    when {
        stockQuantity <= 0 -> StockVisuals("Out of stock", StockTone.ERROR, emphasize = true)
        quantityInCart >= stockQuantity -> {
            StockVisuals("All $stockQuantity in cart · limit reached", StockTone.PRIMARY, emphasize = true)
        }
        stockQuantity <= 5 -> StockVisuals("Low stock · $stockQuantity left", StockTone.ERROR, emphasize = true)
        else -> StockVisuals("$stockQuantity in stock", StockTone.NORMAL, emphasize = false)
    }

@Composable
private fun StockLabel(
    stockQuantity: Int,
    quantityInCart: Int,
) {
    val visuals = resolveStockVisuals(stockQuantity, quantityInCart)
    val color =
        when (visuals.tone) {
            StockTone.PRIMARY -> MaterialTheme.colorScheme.primary
            StockTone.ERROR -> MaterialTheme.colorScheme.error
            StockTone.NORMAL -> MaterialTheme.colorScheme.onSurfaceVariant
        }
    val weight = if (visuals.emphasize) FontWeight.SemiBold else FontWeight.Normal

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.85f)),
        )
        Text(
            text = visuals.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = weight,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
