package org.whoismacy.mainconsumapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class KeypadMode {
    /** Cash amounts: digits plus a decimal point. */
    Amount,

    /** Phone numbers: digits only. */
    Digits,
}

/**
 * The single keypad checkout uses for whatever field is active — cash received,
 * a split leg, or the customer's phone number.
 */
@Composable
fun PaymentKeypad(
    onNumberClick: (String) -> Unit,
    onClearClick: () -> Unit,
    onBackspaceClick: () -> Unit,
    mode: KeypadMode,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf(if (mode == KeypadMode.Amount) "." else null, "0", "⌫"),
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onClearClick, enabled = enabled) {
                Text("Clear all", style = MaterialTheme.typography.labelLarge)
            }
        }

        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { key ->
                    if (key == null) {
                        // Phone mode has no decimal key; keep the grid aligned.
                        Row(modifier = Modifier.weight(1f)) {}
                    } else {
                        ElevatedButton(
                            onClick = {
                                when (key) {
                                    "⌫" -> onBackspaceClick()
                                    else -> onNumberClick(key)
                                }
                            },
                            enabled = enabled,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.7f),
                            shape = RoundedCornerShape(14.dp),
                            elevation = ButtonDefaults.elevatedButtonElevation(
                                defaultElevation = 1.dp,
                                pressedElevation = 3.dp,
                            ),
                            colors = ButtonDefaults.elevatedButtonColors(
                                containerColor = if (key == "⌫") {
                                    MaterialTheme.colorScheme.secondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                contentColor = if (key == "⌫") {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            ),
                        ) {
                            Text(
                                text = key,
                                fontSize = if (key == "⌫") 20.sp else 24.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}
