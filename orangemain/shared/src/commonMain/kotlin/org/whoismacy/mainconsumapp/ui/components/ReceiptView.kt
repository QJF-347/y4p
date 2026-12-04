package org.whoismacy.mainconsumapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.whoismacy.mainconsumapp.data.model.PaymentMethod
import org.whoismacy.mainconsumapp.data.model.PaymentStatus
import org.whoismacy.mainconsumapp.data.model.Sale
import org.whoismacy.mainconsumapp.data.model.SaleItem
import org.whoismacy.mainconsumapp.util.CurrencyFormatter
import org.whoismacy.mainconsumapp.util.DateTimeUtil
import kotlin.math.roundToInt

private val ReceiptPaper = Color.White
private val ReceiptPanel = Color(0xFFF8F9FA)
private val ReceiptInk = Color(0xFF111827)
private val ReceiptMuted = Color(0xFF6B7280)
private val ReceiptHairline = Color(0xFFE5E7EB)

@Composable
fun ReceiptView(
    sale: Sale,
    items: List<SaleItem>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .background(ReceiptPaper)
                .padding(horizontal = 20.dp, vertical = 24.dp),
    ) {
        ReceiptHeader(sale = sale)

        Spacer(modifier = Modifier.height(20.dp))
        ReceiptMeta(sale = sale)

        Spacer(modifier = Modifier.height(18.dp))
        DashedDivider()
        Spacer(modifier = Modifier.height(14.dp))

        ItemsSection(items = items)

        Spacer(modifier = Modifier.height(14.dp))
        DashedDivider()
        Spacer(modifier = Modifier.height(14.dp))

        TotalsSection(sale = sale)

        Spacer(modifier = Modifier.height(14.dp))
        DashedDivider()
        Spacer(modifier = Modifier.height(14.dp))

        PaymentSection(sale = sale)

        Spacer(modifier = Modifier.height(22.dp))
        DashedDivider()
        Spacer(modifier = Modifier.height(18.dp))

        ReceiptFooter(itemCount = items.sumOf { it.quantity })
    }
}

@Composable
private fun ReceiptHeader(sale: Sale) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier =
                Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "O",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "ORANGEMAIN", // actual business name from the server
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp,
                color = ReceiptInk,
            )
            Text(
                text = "SALES RECEIPT",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.5.sp,
                color = ReceiptMuted,
            )
        }

        PaymentStatusChip(status = sale.paymentStatus)
    }
}

@Composable
private fun ReceiptMeta(sale: Sale) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(ReceiptPanel)
                .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MetaRow(label = "Receipt no.", value = sale.receiptNumber.ifBlank { "—" })
        MetaRow(label = "Date", value = DateTimeUtil.formatSimpleDateTime(sale.createdAt))
        MetaRow(
            label = "Cashier",
            value = sale.cashierName?.takeIf { it.isNotBlank() } ?: "—",
        )
    }
}

@Composable
private fun MetaRow(
    label: String,
    value: String,
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = ReceiptMuted,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = ReceiptInk,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun ItemsSection(items: List<SaleItem>) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "ITEMS (${items.sumOf { it.quantity }})",
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = ReceiptMuted,
        )
        Text(
            text = "AMOUNT",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = ReceiptMuted,
        )
    }

    if (items.isEmpty()) {
        Text(
            text = "No items on this receipt.",
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = ReceiptMuted,
        )
        return
    }

    items.forEach { item ->
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = item.productName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ReceiptInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${item.quantity} × ${CurrencyFormatter.format(item.unitPrice)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ReceiptMuted,
                )
            }
            Text(
                text = CurrencyFormatter.format(item.totalPrice),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = ReceiptInk,
            )
        }
    }
}

@Composable
private fun TotalsSection(sale: Sale) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AmountRow(label = "Subtotal", value = CurrencyFormatter.format(sale.subtotal))
        AmountRow(label = vatLabel(sale), value = CurrencyFormatter.format(sale.taxAmount))

        Spacer(modifier = Modifier.height(2.dp))

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            Text(
                text = "Total",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = ReceiptInk,
            )
            Text(
                text = CurrencyFormatter.format(sale.totalAmount),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
                color = ReceiptInk,
            )
        }
    }
}

@Composable
private fun PaymentSection(sale: Sale) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "PAYMENT",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = ReceiptMuted,
        )
        AmountRow(label = "Method", value = sale.paymentMethod.label())

        if (sale.paymentMethod == PaymentMethod.SPLIT) {
            AmountRow(label = "Cash", value = CurrencyFormatter.format(sale.cashAmount))
            AmountRow(
                label = "M-PESA",
                value = CurrencyFormatter.format((sale.totalAmount - sale.cashAmount).coerceAtLeast(0.0)),
            )
        } else {
            AmountRow(label = "Amount received", value = CurrencyFormatter.format(sale.amountReceived))
            if (sale.changeAmount > 0.0) {
                AmountRow(label = "Change", value = CurrencyFormatter.format(sale.changeAmount))
            }
        }

        sale.mpesaRef?.takeIf { it.isNotBlank() }?.let { ref ->
            AmountRow(label = "M-PESA ref.", value = ref)
        }
    }
}

@Composable
private fun AmountRow(
    label: String,
    value: String,
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = ReceiptMuted,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = ReceiptInk,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun PaymentStatusChip(status: PaymentStatus) {
    val (container, content, label) =
        when (status) {
            PaymentStatus.PAID -> Triple(Color(0xFFECFDF5), Color(0xFF047857), "PAID")
            PaymentStatus.PENDING -> Triple(Color(0xFFFFF7ED), Color(0xFFB45309), "PENDING")
            PaymentStatus.FAILED -> Triple(Color(0xFFFEF2F2), Color(0xFFB91C1C), "FAILED")
        }

    Box(
        modifier =
            Modifier
                .clip(RoundedCornerShape(50))
                .background(container)
                .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            color = content,
        )
    }
}

@Composable
private fun ReceiptFooter(itemCount: Int) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Thank you for shopping with us!",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = ReceiptInk,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text =
                if (itemCount == 1) {
                    "1 item · Keep this receipt for returns and records."
                } else {
                    "Keep this receipt for returns and records."
                },
            style = MaterialTheme.typography.bodySmall,
            color = ReceiptMuted,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun DashedDivider() {
    Canvas(modifier = Modifier.fillMaxWidth().height(1.dp)) {
        drawLine(
            color = ReceiptHairline,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = size.height,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f),
        )
    }
}

private fun PaymentMethod.label(): String =
    when (this) {
        PaymentMethod.CASH -> "Cash"
        PaymentMethod.MPESA -> "M-PESA"
        PaymentMethod.SPLIT -> "Cash + M-PESA"
    }

private fun vatLabel(sale: Sale): String {
    if (sale.subtotal <= 0.0 || sale.taxAmount <= 0.0) return "VAT"
    val rate = (sale.taxAmount / sale.subtotal * 1000).roundToInt() / 10.0
    val text = if (rate % 1.0 == 0.0) rate.toInt().toString() else rate.toString()
    return "VAT ($text%)"
}
