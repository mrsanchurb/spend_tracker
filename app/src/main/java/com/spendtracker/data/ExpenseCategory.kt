package com.spendtracker.data

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.spendtracker.ui.theme.DarkCategoryAccentPalette
import com.spendtracker.ui.theme.LightCategoryAccentPalette
import com.spendtracker.ui.theme.ZincTheme

/**
 * Local Room entity representing an expense category (default or user-created).
 * [key] matches the `category` string stored in the `expenses` table.
 */
@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey
    val key: String,
    val displayName: String,
    val colorIndex: Int,
    val sortOrder: Int,
)

/**
 * Default seed categories matching SPEC.md.
 */
val DefaultCategories: List<CategoryEntity> = listOf(
    CategoryEntity(key = "FOOD", displayName = "Food", colorIndex = 0, sortOrder = 0),
    CategoryEntity(key = "GROCERIES", displayName = "Groceries", colorIndex = 1, sortOrder = 1),
    CategoryEntity(key = "TRANSPORT", displayName = "Transport", colorIndex = 2, sortOrder = 2),
    CategoryEntity(key = "UTILITIES", displayName = "Utilities", colorIndex = 3, sortOrder = 3),
    CategoryEntity(key = "ENTERTAINMENT", displayName = "Entertainment", colorIndex = 4, sortOrder = 4),
    CategoryEntity(key = "OTHER", displayName = "Other", colorIndex = 5, sortOrder = 5),
)

/**
 * Quick-tap expense presets shown inside the Quick Expense Entry sheet.
 */
data class ExpensePreset(
    val label: String,
    val note: String,
    val categoryKey: String,
)

val DefaultExpensePresets = listOf(
    ExpensePreset("Coffee", "Coffee", "FOOD"),
    ExpensePreset("Bus Ticket", "Bus ticket", "TRANSPORT"),
    ExpensePreset("Groceries", "Groceries", "GROCERIES"),
    ExpensePreset("Lunch", "Lunch", "FOOD"),
    ExpensePreset("Utility Bill", "Utility bill", "UTILITIES"),
    ExpensePreset("Cinema", "Cinema", "ENTERTAINMENT"),
)

@Composable
fun categoryAccentColor(colorIndex: Int): Color {
    val palette = if (ZincTheme.colors.isDark) {
        DarkCategoryAccentPalette
    } else {
        LightCategoryAccentPalette
    }
    val safeIndex = ((colorIndex % palette.size) + palette.size) % palette.size
    return palette[safeIndex]
}

@Composable
fun CategoryEntity.accentColor(): Color = categoryAccentColor(colorIndex)

/**
 * Builds a clean uppercase storage key from a user-entered category name.
 */
fun toCategoryKey(displayName: String): String {
    val cleaned = displayName.trim()
        .uppercase()
        .replace(Regex("[^A-Z0-9]+"), "_")
        .trim('_')
    return cleaned.ifEmpty { "CUSTOM" }
}
