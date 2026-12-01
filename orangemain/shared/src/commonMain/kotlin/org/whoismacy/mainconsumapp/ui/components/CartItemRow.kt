package org.whoismacy.mainconsumapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import orangemain.shared.generated.resources.Res
import orangemain.shared.generated.resources.add
import orangemain.shared.generated.resources.delete
import orangemain.shared.generated.resources.remove
import org.jetbrains.compose.resources.painterResource
import org.whoismacy.mainconsumapp.data.model.CartItem
import org.whoismacy.mainconsumapp.util.CurrencyFormatter

@Composable
fun CartItemRow(
    item: CartItem,
    onIncreaseQuantity: (CartItem) -> Unit,
    onDecreaseQuantity: (CartItem) -> Unit,
    onSetQuantity: (CartItem, Int) -> Unit,
    onRemoveItem: (CartItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.product.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${CurrencyFormatter.format(item.product.price)} each",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = CurrencyFormatter.format(item.totalPrice),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.size(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuantityStepper(
                    quantity = item.quantity,
                    maxQuantity = item.product.stockQuantity,
                    onIncrease = { onIncreaseQuantity(item) },
                    onDecrease = { onDecreaseQuantity(item) },
                    onSetQuantity = { quantity -> onSetQuantity(item, quantity) }
                )

                if (item.quantity >= item.product.stockQuantity) {
                    Text(
                        text = "Max ${item.product.stockQuantity} in stock",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = { onRemoveItem(item) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.delete),
                        contentDescription = "Remove item",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * Quantity control for one cart line. The +/- buttons step by one, and tapping
 * the number turns it into a field so the cashier can type a target quantity
 * directly (clamped to the stock on hand).
 */
@Composable
private fun QuantityStepper(
    quantity: Int,
    maxQuantity: Int,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onSetQuantity: (Int) -> Unit
) {
    val canIncrease = quantity < maxQuantity
    var fieldValue by remember { mutableStateOf(TextFieldValue(quantity.toString())) }
    var isFocused by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current

    // Mirror changes made with the +/- buttons (or a stock cap) whenever the
    // cashier is not mid-typing in the field.
    LaunchedEffect(quantity, isFocused) {
        if (!isFocused && fieldValue.text != quantity.toString()) {
            fieldValue = TextFieldValue(quantity.toString())
        }
    }

    // Stepping moves focus out of the field first, so the number shown follows
    // the new quantity instead of the value the cashier was typing.
    fun step(action: () -> Unit) {
        focusManager.clearFocus()
        action()
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 2.dp)
        ) {
            IconButton(
                onClick = { step(onDecrease) },
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    painter = painterResource(Res.drawable.remove),
                    contentDescription = "Decrease quantity",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }

            BasicTextField(
                value = fieldValue,
                onValueChange = { new ->
                    val digits = new.text.filter { it.isDigit() }.take(4)
                    val typed = digits.toIntOrNull()
                    if (typed == null) {
                        // Let the field be cleared mid-edit; it snaps back to the
                        // current quantity when focus leaves.
                        fieldValue = TextFieldValue("", TextRange(0))
                    } else {
                        // Never show a quantity the cart cannot hold: zero and
                        // anything above the stock on hand are clamped as typed.
                        val clamped = typed.coerceIn(1, maxQuantity.coerceAtLeast(1)).toString()
                        fieldValue = TextFieldValue(clamped, TextRange(clamped.length))
                        onSetQuantity(clamped.toInt())
                    }
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = {
                    keyboard?.hide()
                    focusManager.clearFocus()
                }),
                modifier = Modifier
                    .widthIn(min = 48.dp)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        RoundedCornerShape(8.dp)
                    )
                    .onFocusChanged { focusState ->
                        isFocused = focusState.isFocused
                        // Select the whole number so the first key replaces it.
                        if (focusState.isFocused) {
                            fieldValue = fieldValue.copy(
                                selection = TextRange(0, fieldValue.text.length)
                            )
                        }
                    }
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            )

            IconButton(
                onClick = { step(onIncrease) },
                enabled = canIncrease,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    painter = painterResource(Res.drawable.add),
                    contentDescription = "Increase quantity",
                    tint = if (canIncrease) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                    },
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
