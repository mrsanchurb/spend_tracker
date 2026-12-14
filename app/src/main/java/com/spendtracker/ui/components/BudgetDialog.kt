package com.spendtracker.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.spendtracker.data.MoneyFormat
import com.spendtracker.ui.theme.ZincShapeTokens
import com.spendtracker.ui.theme.ZincTheme
import com.spendtracker.ui.theme.hairlineBorder

/**
 * Crisp Zinc-styled dialog for setting or clearing the optional monthly budget cap.
 */
@Composable
fun MonthlyBudgetDialog(
    currentBudgetPence: Long?,
    onDismiss: () -> Unit,
    onSaveBudget: (Long?) -> Unit,
) {
    val colors = ZincTheme.colors
    var inputText by remember(currentBudgetPence) {
        mutableStateOf(
            currentBudgetPence?.let { MoneyFormat.formatPencePlain(it) } ?: "",
        )
    }
    val parsedPence = MoneyFormat.parseDecimalToPence(inputText)

    Dialog(onDismissRequest = onDismiss) {
        BorderedCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Monthly Budget Cap",
                style = ZincTheme.typography.titleMedium,
                color = colors.primaryText,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Optional spending limit shown as a progress bar.",
                style = ZincTheme.typography.bodySmall,
                color = colors.mutedText,
            )
            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = MoneyFormat.sanitizeAmountInput(it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Budget amount") },
                placeholder = { Text("e.g. 500.00") },
                prefix = { Text("£ ", style = ZincTheme.tabularTextStyles.currencyHeadline) },
                textStyle = ZincTheme.tabularTextStyles.currencyHeadline,
                singleLine = true,
                shape = ZincShapeTokens.Input,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.primaryText,
                    unfocusedBorderColor = colors.border,
                    focusedTextColor = colors.primaryText,
                    unfocusedTextColor = colors.primaryText,
                    cursorColor = colors.primaryText,
                    focusedLabelColor = colors.primaryText,
                    unfocusedLabelColor = colors.mutedText,
                    focusedContainerColor = colors.background,
                    unfocusedContainerColor = colors.background,
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Done,
                ),
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (currentBudgetPence != null) {
                    OutlinedButton(
                        onClick = {
                            onSaveBudget(null)
                            onDismiss()
                        },
                        shape = ZincShapeTokens.Button,
                        border = hairlineBorder(colors.border),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = colors.mutedText,
                        ),
                    ) {
                        Text("Clear")
                    }
                } else {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = ZincShapeTokens.Button,
                        border = hairlineBorder(colors.border),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = colors.mutedText,
                        ),
                    ) {
                        Text("Cancel")
                    }
                }

                Button(
                    onClick = {
                        onSaveBudget(parsedPence?.takeIf { it > 0L })
                        onDismiss()
                    },
                    enabled = inputText.isEmpty() || (parsedPence != null && parsedPence > 0L),
                    modifier = Modifier.weight(1f),
                    shape = ZincShapeTokens.Button,
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp,
                    ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.chipSelectedContainer,
                        contentColor = colors.chipSelectedContent,
                    ),
                ) {
                    Text("Save Budget")
                }
            }
        }
    }
}
