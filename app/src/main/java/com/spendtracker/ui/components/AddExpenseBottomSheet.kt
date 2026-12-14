package com.spendtracker.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.spendtracker.data.CategoryEntity
import com.spendtracker.data.DateFormatting
import com.spendtracker.data.DefaultExpensePresets
import com.spendtracker.data.ExpenseEntity
import com.spendtracker.data.MoneyFormat
import com.spendtracker.data.accentColor
import com.spendtracker.ui.theme.ZincGeometry
import com.spendtracker.ui.theme.ZincShapeTokens
import com.spendtracker.ui.theme.ZincTheme
import com.spendtracker.ui.theme.hairlineBorder

/**
 * Quick Expense Entry modal bottom sheet for logging new expenses or editing existing ones.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddExpenseBottomSheet(
    categories: List<CategoryEntity>,
    editingExpense: ExpenseEntity?,
    onDismiss: () -> Unit,
    onManageCategories: () -> Unit,
    onSave: (existingId: Long?, amountPence: Long, categoryKey: String, timestampMillis: Long, note: String) -> Unit,
    onDelete: ((ExpenseEntity) -> Unit)? = null,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colors = ZincTheme.colors

    var amountText by remember(editingExpense) {
        mutableStateOf(
            editingExpense?.let { MoneyFormat.formatPencePlain(it.amountPence) } ?: "",
        )
    }
    var selectedCategoryKey by remember(editingExpense) {
        mutableStateOf(
            editingExpense?.category ?: categories.firstOrNull()?.key ?: "OTHER",
        )
    }
    var selectedTimestamp by remember(editingExpense) {
        mutableLongStateOf(editingExpense?.timestamp ?: System.currentTimeMillis())
    }
    var noteText by remember(editingExpense) {
        mutableStateOf(editingExpense?.note ?: "")
    }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(categories) {
        if (categories.isNotEmpty() && categories.none { it.key == selectedCategoryKey }) {
            selectedCategoryKey = categories.first().key
        }
    }

    val parsedPence = MoneyFormat.parseDecimalToPence(amountText)
    val canSave = parsedPence != null && parsedPence > 0L

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colors.primaryText,
        unfocusedBorderColor = colors.border,
        focusedTextColor = colors.primaryText,
        unfocusedTextColor = colors.primaryText,
        cursorColor = colors.primaryText,
        focusedLabelColor = colors.primaryText,
        unfocusedLabelColor = colors.mutedText,
        focusedPlaceholderColor = colors.mutedText,
        unfocusedPlaceholderColor = colors.mutedText,
        focusedPrefixColor = colors.mutedText,
        unfocusedPrefixColor = colors.mutedText,
        focusedContainerColor = colors.background,
        unfocusedContainerColor = colors.background,
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = ZincShapeTokens.BottomSheet,
        containerColor = colors.surface,
        contentColor = colors.primaryText,
        tonalElevation = ZincGeometry.CardTonalElevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = if (editingExpense == null) "Log Expense" else "Edit Expense",
                style = ZincTheme.typography.headlineSmall,
                color = colors.primaryText,
            )

            // Amount input (converted immediately to integer pence)
            OutlinedTextField(
                value = amountText,
                onValueChange = { raw ->
                    amountText = MoneyFormat.sanitizeAmountInput(raw)
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Amount") },
                placeholder = { Text("0.00") },
                prefix = {
                    Text(
                        text = "£ ",
                        style = ZincTheme.tabularTextStyles.currencyHeadline,
                    )
                },
                textStyle = ZincTheme.tabularTextStyles.currencyHeadline,
                singleLine = true,
                shape = ZincShapeTokens.Input,
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next,
                ),
            )

            // Quick-tap preset chips
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Quick presets",
                    style = ZincTheme.typography.labelMedium,
                    color = colors.mutedText,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DefaultExpensePresets.forEach { preset ->
                        val matchesPreset = noteText.equals(preset.note, ignoreCase = true)
                        ZincSelectionChip(
                            label = preset.label,
                            selected = matchesPreset,
                            onClick = {
                                noteText = preset.note
                                if (categories.any { it.key == preset.categoryKey }) {
                                    selectedCategoryKey = preset.categoryKey
                                }
                            },
                        )
                    }
                }
            }

            // Category selection chips + Manage button
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Category",
                        style = ZincTheme.typography.labelMedium,
                        color = colors.mutedText,
                    )
                    Text(
                        text = "+ Add / Delete",
                        style = ZincTheme.typography.labelMedium,
                        color = colors.primaryText,
                        modifier = Modifier
                            .clip(ZincShapeTokens.SelectionChip)
                            .clickable(onClick = onManageCategories)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    categories.forEach { category ->
                        ZincSelectionChip(
                            label = category.displayName,
                            selected = selectedCategoryKey == category.key,
                            dotColor = category.accentColor(),
                            onClick = { selectedCategoryKey = category.key },
                        )
                    }
                }
            }

            // Date selector defaulting to today
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Date",
                    style = ZincTheme.typography.labelMedium,
                    color = colors.mutedText,
                )
                Surface(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = ZincShapeTokens.Input,
                    color = colors.background,
                    contentColor = colors.primaryText,
                    tonalElevation = ZincGeometry.CardTonalElevation,
                    shadowElevation = ZincGeometry.CardShadowElevation,
                    border = hairlineBorder(colors.border),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = "Select date",
                                tint = colors.mutedText,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = DateFormatting.formatFullDate(selectedTimestamp),
                                style = ZincTheme.typography.bodyMedium,
                                color = colors.primaryText,
                            )
                        }
                        Text(
                            text = "Change",
                            style = ZincTheme.typography.labelMedium,
                            color = colors.mutedText,
                        )
                    }
                }
            }

            // Optional short note
            OutlinedTextField(
                value = noteText,
                onValueChange = { if (it.length <= 80) noteText = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Note (optional)") },
                placeholder = { Text("e.g. Morning coffee") },
                singleLine = true,
                shape = ZincShapeTokens.Input,
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Primary action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (editingExpense != null && onDelete != null) {
                    OutlinedButton(
                        onClick = {
                            onDelete(editingExpense)
                            onDismiss()
                        },
                        shape = ZincShapeTokens.Button,
                        border = hairlineBorder(colors.border),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = colors.primaryText,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Delete expense",
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Delete")
                    }
                }

                Button(
                    onClick = {
                        if (parsedPence != null && parsedPence > 0L) {
                            onSave(
                                editingExpense?.id,
                                parsedPence,
                                selectedCategoryKey,
                                selectedTimestamp,
                                noteText,
                            )
                            onDismiss()
                        }
                    },
                    enabled = canSave,
                    modifier = Modifier.weight(1f),
                    shape = ZincShapeTokens.Button,
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp,
                        disabledElevation = 0.dp,
                    ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.chipSelectedContainer,
                        contentColor = colors.chipSelectedContent,
                        disabledContainerColor = colors.border,
                        disabledContentColor = colors.mutedText,
                    ),
                ) {
                    Text(
                        text = if (editingExpense == null) {
                            if (parsedPence != null && parsedPence > 0L) {
                                "Add ${MoneyFormat.formatPence(parsedPence)}"
                            } else {
                                "Add Expense"
                            }
                        } else {
                            "Save Changes"
                        },
                        style = ZincTheme.typography.labelLarge,
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateFormatting.localMillisToUtcMidnight(selectedTimestamp),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            shape = ZincShapeTokens.Card,
            tonalElevation = ZincGeometry.CardTonalElevation,
            colors = DatePickerDefaults.colors(
                containerColor = colors.surface,
            ),
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { utcMillis ->
                            selectedTimestamp = DateFormatting.utcMidnightToLocalTimestamp(utcMillis)
                        }
                        showDatePicker = false
                    },
                ) {
                    Text("Done", color = colors.primaryText)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = colors.mutedText)
                }
            },
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = colors.surface,
                    titleContentColor = colors.mutedText,
                    headlineContentColor = colors.primaryText,
                    weekdayContentColor = colors.mutedText,
                    dayContentColor = colors.primaryText,
                    selectedDayContainerColor = colors.chipSelectedContainer,
                    selectedDayContentColor = colors.chipSelectedContent,
                    todayDateBorderColor = colors.primaryText,
                    todayContentColor = colors.primaryText,
                ),
            )
        }
    }
}
