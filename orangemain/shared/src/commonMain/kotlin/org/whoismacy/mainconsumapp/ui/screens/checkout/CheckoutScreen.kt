package org.whoismacy.mainconsumapp.ui.screens.checkout

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import orangemain.shared.generated.resources.Res
import orangemain.shared.generated.resources.arrow_left
import orangemain.shared.generated.resources.close
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import org.whoismacy.mainconsumapp.data.model.CartItem
import org.whoismacy.mainconsumapp.data.model.PaymentMethod
import org.whoismacy.mainconsumapp.data.model.Sale
import org.whoismacy.mainconsumapp.data.model.SaleItem
import org.whoismacy.mainconsumapp.ui.components.KeypadMode
import org.whoismacy.mainconsumapp.ui.components.PaymentKeypad
import org.whoismacy.mainconsumapp.ui.components.ReceiptView
import org.whoismacy.mainconsumapp.util.CurrencyFormatter
import kotlin.math.roundToLong

@Composable
fun CheckoutScreen(
    totalAmount: Double,
    onNavigateBack: () -> Unit,
    onNavigateHome: () -> Unit,
    viewModel: CheckoutViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(totalAmount) { viewModel.initialize(totalAmount) }

    if (state.showReceipt && state.completedSale != null) {
        CheckoutReceiptDialog(
            sale = state.completedSale!!,
            cartItems = state.cartItems,
            onDismiss = {
                viewModel.hideReceipt()
                // The sale is paid for: return the till to the home screen.
                onNavigateHome()
            },
        )
    }

    val tender = remember(state, totalAmount) { tenderOf(state, totalAmount) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isCompact = maxWidth < 600.dp

        Column(modifier = Modifier.fillMaxSize()) {
            CheckoutTopBar(
                totalAmount = totalAmount,
                itemCount = state.cartItems.sumOf { it.quantity },
                onNavigateBack = onNavigateBack,
            )

            if (isCompact) {
                CompactCheckout(
                    state = state,
                    tender = tender,
                    totalAmount = totalAmount,
                    viewModel = viewModel,
                )
            } else {
                ExpandedCheckout(
                    state = state,
                    tender = tender,
                    totalAmount = totalAmount,
                    viewModel = viewModel,
                )
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/* Layout                                                              */
/* ------------------------------------------------------------------ */

@Composable
private fun ExpandedCheckout(
    state: CheckoutState,
    tender: Tender,
    totalAmount: Double,
    viewModel: CheckoutViewModel,
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        OrderSummaryPanel(
            state = state,
            tender = tender,
            totalAmount = totalAmount,
            modifier = Modifier.weight(0.85f).fillMaxHeight(),
        )
        PaymentPanel(
            state = state,
            tender = tender,
            totalAmount = totalAmount,
            viewModel = viewModel,
            modifier = Modifier.weight(1.15f).fillMaxHeight(),
        )
    }
}

@Composable
private fun CompactCheckout(
    state: CheckoutState,
    tender: Tender,
    totalAmount: Double,
    viewModel: CheckoutViewModel,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PaymentMethodSelector(
            selected = state.selectedPaymentMethod,
            isOnline = state.isOnline,
            onSelect = viewModel::setPaymentMethod,
        )
        PaymentPane(
            state = state,
            tender = tender,
            totalAmount = totalAmount,
            viewModel = viewModel,
        )
        PaymentKeypadFor(state, viewModel)
        if (state.paymentStatus != null || state.paymentError != null) {
            StatusBanner(state = state)
        }
        PaymentActionButton(
            state = state,
            tender = tender,
            totalAmount = totalAmount,
            viewModel = viewModel,
        )
    }
}

@Composable
private fun CheckoutTopBar(
    totalAmount: Double,
    itemCount: Int,
    onNavigateBack: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onNavigateBack) {
            Icon(painter = painterResource(Res.drawable.arrow_left), contentDescription = "Back")
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Payment",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = if (itemCount == 1) "1 item" else "$itemCount items",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "TOTAL DUE",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = CurrencyFormatter.format(totalAmount),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
    HorizontalDivider()
}

/* ------------------------------------------------------------------ */
/* Order summary                                                       */
/* ------------------------------------------------------------------ */

@Composable
private fun OrderSummaryPanel(
    state: CheckoutState,
    tender: Tender,
    totalAmount: Double,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text(
                text = "Order summary",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(12.dp))

            if (state.cartItems.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No items in this order",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.cartItems, key = { it.product.id }) { item ->
                        OrderLine(item)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = "Total",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = CurrencyFormatter.format(totalAmount),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Spacer(Modifier.height(12.dp))
            TenderBreakdown(state = state, tender = tender, totalAmount = totalAmount)
        }
    }
}

@Composable
private fun OrderLine(item: CartItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.product.name,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${item.quantity} × ${CurrencyFormatter.format(item.product.price)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = CurrencyFormatter.format(item.totalPrice),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun TenderBreakdown(
    state: CheckoutState,
    tender: Tender,
    totalAmount: Double,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            when (state.selectedPaymentMethod) {
                PaymentMethod.CASH -> {
                    SummaryRow(
                        label = "Cash received",
                        value = if (tender.amountReceived > 0.0) {
                            CurrencyFormatter.format(tender.amountReceived)
                        } else {
                            "—"
                        },
                    )
                    SummaryRow(
                        label = if (tender.canCompleteCash) "Change" else "Short by",
                        value = CurrencyFormatter.format(
                            if (tender.canCompleteCash) tender.change else tender.shortfall
                        ),
                        emphasize = tender.canCompleteCash,
                    )
                }

                PaymentMethod.MPESA -> {
                    SummaryRow("M-PESA", CurrencyFormatter.format(totalAmount))
                    SummaryRow(
                        label = "Number",
                        value = formatPhone(tender.phoneDigits).ifBlank { "—" },
                    )
                }

                PaymentMethod.SPLIT -> {
                    SummaryRow("Cash", CurrencyFormatter.format(tender.splitCash))
                    SummaryRow("M-PESA", CurrencyFormatter.format(tender.splitMpesa), emphasize = true)
                    SummaryRow(
                        label = "Number",
                        value = formatPhone(tender.phoneDigits).ifBlank { "—" },
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, emphasize: Boolean = false) {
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
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (emphasize) FontWeight.Bold else FontWeight.Medium,
            color = if (emphasize) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        )
    }
}

/* ------------------------------------------------------------------ */
/* Payment panel                                                       */
/* ------------------------------------------------------------------ */

@Composable
private fun PaymentPanel(
    state: CheckoutState,
    tender: Tender,
    totalAmount: Double,
    viewModel: CheckoutViewModel,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PaymentMethodSelector(
            selected = state.selectedPaymentMethod,
            isOnline = state.isOnline,
            onSelect = viewModel::setPaymentMethod,
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            PaymentPane(
                state = state,
                tender = tender,
                totalAmount = totalAmount,
                viewModel = viewModel,
            )
        }

        PaymentKeypadFor(state, viewModel)
        if (state.paymentStatus != null || state.paymentError != null) {
            StatusBanner(state = state)
        }
        PaymentActionButton(
            state = state,
            tender = tender,
            totalAmount = totalAmount,
            viewModel = viewModel,
        )
    }
}

@Composable
private fun PaymentMethodSelector(
    selected: PaymentMethod,
    isOnline: Boolean,
    onSelect: (PaymentMethod) -> Unit,
) {
    // Both M-PESA tenders settle through the backend, so they need internet.
    val methods = listOf(
        Triple(PaymentMethod.CASH, "Cash", true),
        Triple(PaymentMethod.MPESA, "M-PESA", isOnline),
        Triple(PaymentMethod.SPLIT, "Split", isOnline),
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            methods.forEachIndexed { index, (method, label, enabled) ->
                SegmentedButton(
                    selected = selected == method,
                    onClick = { onSelect(method) },
                    enabled = enabled,
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = methods.size),
                ) {
                    Text(label, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        if (!isOnline) {
            Text(
                text = "No internet connection — M-PESA needs internet. Take cash instead.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun PaymentPane(
    state: CheckoutState,
    tender: Tender,
    totalAmount: Double,
    viewModel: CheckoutViewModel,
) {
    when (state.selectedPaymentMethod) {
        PaymentMethod.CASH -> CashPane(
            state = state,
            tender = tender,
            totalAmount = totalAmount,
            viewModel = viewModel,
        )

        PaymentMethod.MPESA -> MpesaPane(
            state = state,
            totalAmount = totalAmount,
            viewModel = viewModel,
        )

        PaymentMethod.SPLIT -> SplitPane(
            state = state,
            totalAmount = totalAmount,
            viewModel = viewModel,
        )
    }
}

@Composable
private fun CashPane(
    state: CheckoutState,
    tender: Tender,
    totalAmount: Double,
    viewModel: CheckoutViewModel,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Amount received",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        AmountField(
            label = "Cash",
            text = state.amountReceivedText,
            focused = state.keypadTarget == KeypadTarget.CASH_RECEIVED,
            onClick = { viewModel.setKeypadTarget(KeypadTarget.CASH_RECEIVED) },
        )

        QuickTenderRow(
            totalAmount = totalAmount,
            onPick = { viewModel.onAmountReceivedChanged(amountInputText(it)) },
        )

        TenderOutcomeCard(tender = tender)
    }
}

@Composable
private fun MpesaPane(
    state: CheckoutState,
    totalAmount: Double,
    viewModel: CheckoutViewModel,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AmountField(
            label = "Charging to M-PESA",
            text = amountInputText(totalAmount),
            display = CurrencyFormatter.format(totalAmount),
            focused = false,
            onClick = null,
        )
        Text(
            text = "Customer's M-PESA number",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        AmountField(
            label = "Phone",
            text = state.phoneNumberText,
            display = formatPhone(state.phoneNumberText),
            focused = state.keypadTarget == KeypadTarget.MPESA_PHONE,
            onClick = { viewModel.setKeypadTarget(KeypadTarget.MPESA_PHONE) },
        )
        Text(
            text = "Must be 10 digits, e.g. 0712345678. " +
                "The customer will get an STK prompt to authorise the payment.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SplitPane(
    state: CheckoutState,
    totalAmount: Double,
    viewModel: CheckoutViewModel,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AmountField(
                label = "Cash",
                text = state.splitCashText,
                focused = state.keypadTarget == KeypadTarget.SPLIT_CASH,
                onClick = { viewModel.setKeypadTarget(KeypadTarget.SPLIT_CASH) },
                modifier = Modifier.weight(1f),
            )
            AmountField(
                label = "M-PESA",
                text = state.splitMpesaText,
                focused = state.keypadTarget == KeypadTarget.SPLIT_MPESA,
                onClick = { viewModel.setKeypadTarget(KeypadTarget.SPLIT_MPESA) },
                modifier = Modifier.weight(1f),
            )
        }

        Text(
            text = "Customer's M-PESA number",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        AmountField(
            label = "Phone",
            text = state.phoneNumberText,
            display = formatPhone(state.phoneNumberText),
            focused = state.keypadTarget == KeypadTarget.MPESA_PHONE,
            onClick = { viewModel.setKeypadTarget(KeypadTarget.MPESA_PHONE) },
        )

        Text(
            text = "Editing one side fills the other from the ${CurrencyFormatter.format(totalAmount)} total. " +
                "The M-PESA leg must be a whole number of shillings.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AmountField(
    label: String,
    text: String,
    focused: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    display: String? = null,
) {
    val body: @Composable () -> Unit = {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = display ?: if (text.isBlank()) "KES 0.00" else "KES $text",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }

    val shape = RoundedCornerShape(14.dp)
    val border = BorderStroke(
        width = if (focused) 2.dp else 1.dp,
        color = if (focused) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outlineVariant
        },
    )
    val color = if (focused) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    }

    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = shape,
            color = color,
            border = border,
            modifier = modifier,
            content = body,
        )
    } else {
        Surface(
            shape = shape,
            color = color,
            border = border,
            modifier = modifier,
            content = body,
        )
    }
}

@Composable
private fun QuickTenderRow(totalAmount: Double, onPick: (Double) -> Unit) {
    val amounts = quickTenderAmounts(totalAmount)
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        amounts.forEach { amount ->
            FilterChip(
                selected = false,
                onClick = { onPick(amount) },
                label = { Text(CurrencyFormatter.format(amount)) },
            )
        }
    }
}

@Composable
private fun TenderOutcomeCard(tender: Tender) {
    val complete = tender.canCompleteCash
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (complete) {
            MaterialTheme.colorScheme.tertiaryContainer
        } else {
            MaterialTheme.colorScheme.errorContainer
        },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (complete) "Change due" else "Short by",
                style = MaterialTheme.typography.labelLarge,
                color = if (complete) {
                    MaterialTheme.colorScheme.onTertiaryContainer
                } else {
                    MaterialTheme.colorScheme.onErrorContainer
                },
            )
            Text(
                text = CurrencyFormatter.format(if (complete) tender.change else tender.shortfall),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = if (complete) {
                    MaterialTheme.colorScheme.onTertiaryContainer
                } else {
                    MaterialTheme.colorScheme.onErrorContainer
                },
            )
        }
    }
}

/* ------------------------------------------------------------------ */
/* Keypad, status, action                                              */
/* ------------------------------------------------------------------ */

@Composable
private fun PaymentKeypadFor(state: CheckoutState, viewModel: CheckoutViewModel) {
    val target = state.keypadTarget
    val mode = if (target == KeypadTarget.MPESA_PHONE) KeypadMode.Digits else KeypadMode.Amount

    val replace = state.replaceOnNextKey
    val cashBase = if (replace) "" else state.amountReceivedText
    val phoneBase = if (replace) "" else state.phoneNumberText
    val splitCashBase = if (replace) "" else state.splitCashText
    val splitMpesaBase = if (replace) "" else state.splitMpesaText

    PaymentKeypad(
        mode = mode,
        enabled = !state.isProcessing,
        onNumberClick = { char ->
            when (target) {
                KeypadTarget.CASH_RECEIVED ->
                    appendAmount(cashBase, char)?.let(viewModel::onAmountReceivedChanged)

                KeypadTarget.MPESA_PHONE ->
                    if (char != ".") {
                        appendPhone(phoneBase, char)?.let(viewModel::onPhoneNumberChanged)
                    }

                KeypadTarget.SPLIT_CASH ->
                    appendAmount(splitCashBase, char)?.let(viewModel::onSplitCashChanged)

                KeypadTarget.SPLIT_MPESA ->
                    appendAmount(splitMpesaBase, char)?.let(viewModel::onSplitMpesaChanged)
            }
        },
        onBackspaceClick = {
            when (target) {
                KeypadTarget.CASH_RECEIVED ->
                    viewModel.onAmountReceivedChanged(dropLast(state.amountReceivedText))

                KeypadTarget.MPESA_PHONE ->
                    viewModel.onPhoneNumberChanged(dropLast(state.phoneNumberText))

                KeypadTarget.SPLIT_CASH ->
                    viewModel.onSplitCashChanged(dropLast(state.splitCashText))

                KeypadTarget.SPLIT_MPESA ->
                    viewModel.onSplitMpesaChanged(dropLast(state.splitMpesaText))
            }
        },
        onClearClick = {
            when (target) {
                KeypadTarget.CASH_RECEIVED -> viewModel.onAmountReceivedChanged("")
                KeypadTarget.MPESA_PHONE -> viewModel.onPhoneNumberChanged("")
                KeypadTarget.SPLIT_CASH -> viewModel.onSplitCashChanged("")
                KeypadTarget.SPLIT_MPESA -> viewModel.onSplitMpesaChanged("")
            }
        },
    )
}

@Composable
private fun StatusBanner(state: CheckoutState) {
    val isError = state.paymentError != null
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (isError) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.primaryContainer
        },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (state.isProcessing) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            }
            Text(
                text = state.paymentError ?: state.paymentStatus.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = if (isError) {
                    MaterialTheme.colorScheme.onErrorContainer
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                },
            )
        }
    }
}

@Composable
private fun PaymentActionButton(
    state: CheckoutState,
    tender: Tender,
    totalAmount: Double,
    viewModel: CheckoutViewModel,
) {
    val label = when (state.selectedPaymentMethod) {
        PaymentMethod.CASH ->
            if (!tender.canCompleteCash) "SHORT BY ${CurrencyFormatter.format(tender.shortfall)}"
            else "COMPLETE SALE"

        PaymentMethod.MPESA -> "SEND M-PESA REQUEST"

        PaymentMethod.SPLIT ->
            if (state.pendingSplitSale != null) "RETRY M-PESA LEG"
            else "CHARGE CASH ${CurrencyFormatter.format(tender.splitCash)} + M-PESA ${CurrencyFormatter.format(tender.splitMpesa)}"
    }

    val enabled = !state.isProcessing && when (state.selectedPaymentMethod) {
        PaymentMethod.CASH -> tender.canCompleteCash
        PaymentMethod.MPESA -> state.isOnline && tender.canSendStk
        PaymentMethod.SPLIT -> state.isOnline && (tender.canSplit || state.pendingSplitSale != null)
    }

    Button(
        onClick = {
            when (state.selectedPaymentMethod) {
                PaymentMethod.CASH -> viewModel.completeCashSale(totalAmount)
                PaymentMethod.MPESA -> viewModel.sendStkPush(totalAmount)
                PaymentMethod.SPLIT ->
                    if (state.pendingSplitSale != null) viewModel.retrySplitStk()
                    else viewModel.sendSplitSale(totalAmount)
            }
        },
        modifier = Modifier.fillMaxWidth().height(56.dp),
        enabled = enabled,
    ) {
        if (state.isProcessing) {
            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
        } else {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

/* ------------------------------------------------------------------ */
/* Receipt                                                            */
/* ------------------------------------------------------------------ */

@Composable
private fun CheckoutReceiptDialog(
    sale: Sale,
    cartItems: List<CartItem>,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .fillMaxHeight(0.9f)
                .padding(16.dp),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(painter = painterResource(Res.drawable.close), contentDescription = "Close")
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                ) {
                    ReceiptView(
                        sale = sale,
                        items = cartItems.map { cartItem ->
                            SaleItem(
                                id = "",
                                saleId = sale.id,
                                productId = cartItem.product.id,
                                productName = cartItem.product.name,
                                quantity = cartItem.quantity,
                                unitPrice = cartItem.product.price,
                                totalPrice = cartItem.product.price * cartItem.quantity,
                            )
                        },
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    OutlinedButton(
                        onClick = { /* Print action */ },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Print")
                    }
                    Button(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Done")
                    }
                }
            }
        }
    }
}

private const val MPESA_PHONE_DIGITS = 10

private data class Tender(
    val amountReceived: Double,
    val change: Double,
    val shortfall: Double,
    val canCompleteCash: Boolean,
    val phoneDigits: String,
    val canSendStk: Boolean,
    val splitCash: Double,
    val splitMpesa: Double,
    val canSplit: Boolean,
)

private fun tenderOf(state: CheckoutState, totalAmount: Double): Tender {
    val amountReceived = state.amountReceivedText.toDoubleOrNull() ?: 0.0
    val splitCash = state.splitCashText.toDoubleOrNull() ?: 0.0
    val splitMpesa = (totalAmount - splitCash).coerceAtLeast(0.0)
    val splitMpesaCents = (splitMpesa * 100).roundToLong()
    val phoneDigits = state.phoneNumberText.filter { it.isDigit() }
    val canSendStk = phoneDigits.length == MPESA_PHONE_DIGITS
    return Tender(
        amountReceived = amountReceived,
        change = (amountReceived - totalAmount).coerceAtLeast(0.0),
        shortfall = (totalAmount - amountReceived).coerceAtLeast(0.0),
        canCompleteCash = amountReceived > 0.0 && amountReceived >= totalAmount,
        phoneDigits = phoneDigits,
        canSendStk = canSendStk,
        splitCash = splitCash,
        splitMpesa = splitMpesa,
        canSplit = splitCash > 0.0 && splitCash < totalAmount &&
            splitMpesaCents >= 100 && splitMpesaCents % 100 == 0L && canSendStk,
    )
}

private fun quickTenderAmounts(totalAmount: Double): List<Double> {
    val rounded = listOf(totalAmount, roundUp(totalAmount, 100), roundUp(totalAmount, 500), roundUp(totalAmount, 1000))
    return rounded.distinct().sorted().take(4)
}

private fun roundUp(amount: Double, step: Int): Double {
    val cents = (amount * 100).roundToLong()
    val stepCents = step * 100L
    val up = ((cents + stepCents - 1) / stepCents) * stepCents
    return up / 100.0
}

private fun appendAmount(current: String, char: String): String? {
    if (char == ".") {
        if (current.contains('.')) return null
        return if (current.isEmpty()) "0." else current + "."
    }
    if (!char[0].isDigit()) return null
    val dot = current.indexOf('.')
    if (dot >= 0 && current.length - dot > 2) return null
    val digits = current.count { it.isDigit() }
    if (digits >= 9) return null
    return current + char
}

private fun appendPhone(current: String, char: String): String? {
    if (!char[0].isDigit()) return null
    val next = current + char
    return if (next.filter { it.isDigit() }.length > MPESA_PHONE_DIGITS) null else next
}

private fun dropLast(text: String): String = if (text.isEmpty()) text else text.dropLast(1)

private fun formatPhone(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    if (digits.isEmpty()) return ""
    return when {
        digits.length <= 4 -> digits
        digits.length <= 7 -> digits.take(4) + " " + digits.drop(4)
        else -> digits.take(4) + " " + digits.substring(4, 7) + " " + digits.drop(7)
    }
}
