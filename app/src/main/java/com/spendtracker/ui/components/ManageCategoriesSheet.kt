package com.spendtracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.spendtracker.data.CategoryEntity
import com.spendtracker.data.accentColor
import com.spendtracker.ui.theme.DarkCategoryAccentPalette
import com.spendtracker.ui.theme.LightCategoryAccentPalette
import com.spendtracker.ui.theme.ZincGeometry
import com.spendtracker.ui.theme.ZincShapeTokens
import com.spendtracker.ui.theme.ZincTheme

/**
 * Modal bottom sheet for adding custom expense categories and deleting existing ones.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ManageCategoriesSheet(
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onAddCategory: (displayName: String, colorIndex: Int, onResult: (error: String?) -> Unit) -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colors = ZincTheme.colors
    val palette = if (colors.isDark) DarkCategoryAccentPalette else LightCategoryAccentPalette

    var newCategoryName by remember { mutableStateOf("") }
    var selectedColorIndex by remember(categories.size) {
        mutableIntStateOf(categories.size % palette.size)
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }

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
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Manage Categories",
                    style = ZincTheme.typography.headlineSmall,
                    color = colors.primaryText,
                )
                Text(
                    text = "Add custom categories or remove ones you don't need.",
                    style = ZincTheme.typography.bodySmall,
                    color = colors.mutedText,
                )
            }

            // Add category form
            BorderedCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = colors.background,
            ) {
                Text(
                    text = "New Category",
                    style = ZincTheme.typography.labelMedium,
                    color = colors.mutedText,
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = newCategoryName,
                        onValueChange = {
                            if (it.length <= 28) {
                                newCategoryName = it
                                errorMessage = null
                            }
                        },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("e.g. Subscriptions, Gym") },
                        singleLine = true,
                        shape = ZincShapeTokens.Input,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.primaryText,
                            unfocusedBorderColor = colors.border,
                            focusedTextColor = colors.primaryText,
                            unfocusedTextColor = colors.primaryText,
                            cursorColor = colors.primaryText,
                            focusedPlaceholderColor = colors.mutedText,
                            unfocusedPlaceholderColor = colors.mutedText,
                            focusedContainerColor = colors.surface,
                            unfocusedContainerColor = colors.surface,
                        ),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done,
                        ),
                    )

                    Button(
                        onClick = {
                            onAddCategory(newCategoryName, selectedColorIndex) { error ->
                                if (error == null) {
                                    newCategoryName = ""
                                    errorMessage = null
                                } else {
                                    errorMessage = error
                                }
                            }
                        },
                        enabled = newCategoryName.isNotBlank(),
                        modifier = Modifier.height(54.dp),
                        shape = ZincShapeTokens.Button,
                        contentPadding = PaddingValues(horizontal = 14.dp),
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
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "Add category",
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add")
                    }
                }

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = errorMessage!!,
                        style = ZincTheme.typography.bodySmall,
                        color = colors.primaryText,
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Chart & dot colour",
                    style = ZincTheme.typography.labelSmall,
                    color = colors.mutedText,
                )
                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    palette.forEachIndexed { index, swatchColor ->
                        val isSelected = selectedColorIndex == index
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(swatchColor)
                                .then(
                                    if (isSelected) {
                                        Modifier.border(2.dp, colors.primaryText, CircleShape)
                                    } else {
                                        Modifier
                                    },
                                )
                                .clickable { selectedColorIndex = index },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = "Selected colour",
                                    tint = if (colors.isDark) Color(0xFF09090B) else Color(0xFFFFFFFF),
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Existing categories list
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Your Categories (${categories.size})",
                    style = ZincTheme.typography.labelMedium,
                    color = colors.mutedText,
                )

                BorderedCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(0.dp),
                ) {
                    val canDelete = categories.size > 1
                    categories.forEachIndexed { index, category ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(category.accentColor()),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = category.displayName,
                                style = ZincTheme.typography.bodyMedium,
                                color = colors.primaryText,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(
                                onClick = { onDeleteCategory(category) },
                                enabled = canDelete,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Delete ${category.displayName}",
                                    tint = if (canDelete) colors.mutedText else colors.border,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        if (index < categories.lastIndex) {
                            HorizontalDivider(
                                thickness = ZincGeometry.BorderWidth,
                                color = colors.border,
                            )
                        }
                    }
                }

                Text(
                    text = "Deleting a category keeps your logs by moving them to Other (or the first remaining category).",
                    style = ZincTheme.typography.bodySmall,
                    color = colors.mutedText,
                )
            }
        }
    }
}
