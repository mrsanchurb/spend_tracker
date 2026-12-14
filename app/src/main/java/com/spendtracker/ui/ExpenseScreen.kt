package com.spendtracker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.spendtracker.data.CategoryEntity
import com.spendtracker.data.CsvExporter
import com.spendtracker.data.DateFormatting
import com.spendtracker.data.ExpenseEntity
import com.spendtracker.data.MoneyFormat
import com.spendtracker.data.accentColor
import com.spendtracker.ui.components.AddExpenseBottomSheet
import com.spendtracker.ui.components.BorderedCard
import com.spendtracker.ui.components.BudgetProgressCanvas
import com.spendtracker.ui.components.CategoryDonutChart
import com.spendtracker.ui.components.ManageCategoriesSheet
import com.spendtracker.ui.components.MonthlyBudgetDialog
import com.spendtracker.ui.theme.ZincGeometry
import com.spendtracker.ui.theme.ZincShapeTokens
import com.spendtracker.ui.theme.ZincTheme
import com.spendtracker.ui.theme.hairlineBorder
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseScreen(
    uiState: ExpenseUiState,
    isDark: Boolean,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleCategoryFilter: (String) -> Unit,
    onClearCategoryFilter: () -> Unit,
    onSaveExpense: (existingId: Long?, amountPence: Long, categoryKey: String, timestampMillis: Long, note: String) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    onRestoreExpense: (ExpenseEntity) -> Unit,
    onAddCategory: (displayName: String, colorIndex: Int, onResult: (error: String?) -> Unit) -> Unit,
    onDeleteCategory: (CategoryEntity, onResult: (fallbackName: String?) -> Unit) -> Unit,
    onSaveBudget: (Long?) -> Unit,
) {
    val context = LocalContext.current
    val colors = ZincTheme.colors
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showAddSheet by remember { mutableStateOf(false) }
    var editingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var showCategoriesSheet by remember { mutableStateOf(false) }

    fun handleDeleteWithUndo(expense: ExpenseEntity) {
        val resolvedCategory = uiState.categoryForKey(expense.category)
        onDeleteExpense(expense)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val label = expense.note.ifBlank { resolvedCategory.displayName }
            val result = snackbarHostState.showSnackbar(
                message = "Deleted \"$label\" (${MoneyFormat.formatPence(expense.amountPence)})",
                actionLabel = "Undo",
                duration = SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) {
                onRestoreExpense(expense)
            }
        }
    }

    val selectedCategoryEntity = uiState.selectedCategoryKey?.let { uiState.categoryForKey(it) }

    Scaffold(
        containerColor = colors.background,
        contentColor = colors.primaryText,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = ZincShapeTokens.Card,
                    containerColor = colors.chipSelectedContainer,
                    contentColor = colors.chipSelectedContent,
                    actionColor = colors.chipSelectedContent,
                )
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingExpense = null
                    showAddSheet = true
                },
                shape = ZincShapeTokens.Card,
                containerColor = colors.chipSelectedContainer,
                contentColor = colors.chipSelectedContent,
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp,
                    focusedElevation = 0.dp,
                    hoveredElevation = 0.dp,
                ),
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "Add expense",
                    )
                },
                text = {
                    Text(
                        text = "Add Expense",
                        style = ZincTheme.typography.labelLarge,
                    )
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 96.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 1. Top Bar & Month Navigation
            item(key = "top_bar") {
                MonthTopBar(
                    monthTitle = uiState.activeMonth.displayTitle(),
                    isDark = isDark,
                    onPreviousMonth = onPreviousMonth,
                    onNextMonth = onNextMonth,
                    onManageCategories = { showCategoriesSheet = true },
                    onExportCsv = {
                        if (uiState.expenses.isEmpty()) {
                            scope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar("No expenses in ${uiState.activeMonth.displayTitle()} to export")
                            }
                        } else {
                            CsvExporter.shareMonthCsv(
                                context = context,
                                month = uiState.activeMonth,
                                expenses = uiState.expenses,
                            )
                        }
                    },
                    onToggleTheme = onToggleTheme,
                )
            }

            // 2. Monthly Overview & Interactive Canvas Chart
            item(key = "overview_card") {
                BorderedCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column {
                            Text(
                                text = "MONTHLY SPEND",
                                style = ZincTheme.typography.labelSmall,
                                color = colors.mutedText,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = MoneyFormat.formatPence(uiState.totalSpendPence),
                                style = ZincTheme.tabularTextStyles.monthlyTotal,
                                color = colors.primaryText,
                            )
                        }

                        Surface(
                            onClick = { showBudgetDialog = true },
                            shape = ZincShapeTokens.SelectionChip,
                            color = colors.background,
                            contentColor = colors.primaryText,
                            tonalElevation = ZincGeometry.CardTonalElevation,
                            shadowElevation = ZincGeometry.CardShadowElevation,
                            border = hairlineBorder(colors.border),
                        ) {
                            Text(
                                text = if (uiState.monthlyBudgetPence != null) {
                                    "Budget ${MoneyFormat.formatPence(uiState.monthlyBudgetPence)}"
                                } else {
                                    "Set budget"
                                },
                                style = ZincTheme.tabularTextStyles.legendAmount,
                                color = colors.mutedText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }

                    if (uiState.monthlyBudgetPence != null) {
                        Spacer(modifier = Modifier.height(14.dp))
                        BudgetProgressCanvas(
                            spentPence = uiState.totalSpendPence,
                            budgetPence = uiState.monthlyBudgetPence,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        val remainingPence = uiState.monthlyBudgetPence - uiState.totalSpendPence
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            val percentUsed = (uiState.totalSpendPence * 100L) / uiState.monthlyBudgetPence
                            Text(
                                text = "$percentUsed% of budget used",
                                style = ZincTheme.tabularTextStyles.legendAmount,
                                color = colors.mutedText,
                            )
                            Text(
                                text = if (remainingPence >= 0L) {
                                    "${MoneyFormat.formatPence(remainingPence)} left"
                                } else {
                                    "${MoneyFormat.formatPence(-remainingPence)} over"
                                },
                                style = ZincTheme.tabularTextStyles.legendAmount,
                                color = colors.mutedText,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(
                        thickness = ZincGeometry.BorderWidth,
                        color = colors.border,
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    CategoryDonutChart(
                        breakdown = uiState.categoryBreakdown,
                        totalSpendPence = uiState.totalSpendPence,
                        selectedCategoryKey = uiState.selectedCategoryKey,
                        onCategoryClick = onToggleCategoryFilter,
                    )
                }
            }

            // 3. Transaction History Header
            item(key = "transactions_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Transactions",
                            style = ZincTheme.typography.titleMedium,
                            color = colors.primaryText,
                        )
                        if (selectedCategoryEntity != null) {
                            Surface(
                                onClick = onClearCategoryFilter,
                                shape = ZincShapeTokens.SelectionChip,
                                color = colors.chipSelectedContainer,
                                contentColor = colors.chipSelectedContent,
                                tonalElevation = ZincGeometry.CardTonalElevation,
                                shadowElevation = ZincGeometry.CardShadowElevation,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = selectedCategoryEntity.displayName,
                                        style = ZincTheme.typography.labelSmall,
                                        color = colors.chipSelectedContent,
                                    )
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Clear filter",
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "${uiState.filteredExpenses.size} ${if (uiState.filteredExpenses.size == 1) "item" else "items"}",
                        style = ZincTheme.typography.labelMedium,
                        color = colors.mutedText,
                    )
                }
            }

            // 4. Transaction History Items or Empty State
            if (uiState.filteredExpenses.isEmpty()) {
                item(key = "empty_transactions") {
                    BorderedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = if (selectedCategoryEntity != null) {
                                    "No ${selectedCategoryEntity.displayName.lowercase()} expenses in ${uiState.activeMonth.displayTitle()}."
                                } else {
                                    "No expenses in ${uiState.activeMonth.displayTitle()} yet."
                                },
                                style = ZincTheme.typography.bodyMedium,
                                color = colors.mutedText,
                            )
                            Button(
                                onClick = {
                                    editingExpense = null
                                    showAddSheet = true
                                },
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
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Log an expense")
                            }
                        }
                    }
                }
            } else {
                itemsIndexed(
                    items = uiState.filteredExpenses,
                    key = { _, expense -> expense.id },
                ) { _, expense ->
                    val category = uiState.categoryForKey(expense.category)
                    SwipeableExpenseCard(
                        expense = expense,
                        category = category,
                        onClick = {
                            editingExpense = expense
                            showAddSheet = true
                        },
                        onDelete = { handleDeleteWithUndo(expense) },
                    )
                }
            }
        }
    }

    if (showAddSheet) {
        AddExpenseBottomSheet(
            categories = uiState.categories,
            editingExpense = editingExpense,
            onDismiss = {
                showAddSheet = false
                editingExpense = null
            },
            onManageCategories = { showCategoriesSheet = true },
            onSave = onSaveExpense,
            onDelete = if (editingExpense != null) {
                { expense -> handleDeleteWithUndo(expense) }
            } else {
                null
            },
        )
    }

    if (showCategoriesSheet) {
        ManageCategoriesSheet(
            categories = uiState.categories,
            onDismiss = { showCategoriesSheet = false },
            onAddCategory = onAddCategory,
            onDeleteCategory = { category ->
                onDeleteCategory(category) { fallbackName ->
                    if (fallbackName != null) {
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(
                                "Removed \"${category.displayName}\" (logs moved to $fallbackName)",
                            )
                        }
                    }
                }
            },
        )
    }

    if (showBudgetDialog) {
        MonthlyBudgetDialog(
            currentBudgetPence = uiState.monthlyBudgetPence,
            onDismiss = { showBudgetDialog = false },
            onSaveBudget = onSaveBudget,
        )
    }
}

@Composable
private fun MonthTopBar(
    monthTitle: String,
    isDark: Boolean,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onManageCategories: () -> Unit,
    onExportCsv: () -> Unit,
    onToggleTheme: () -> Unit,
) {
    val colors = ZincTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.weight(1f),
        ) {
            TopBarIconButton(
                onClick = onPreviousMonth,
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.ChevronLeft,
                        contentDescription = "Previous month",
                        modifier = Modifier.size(20.dp),
                    )
                },
            )

            Text(
                text = monthTitle,
                style = ZincTheme.typography.titleMedium,
                color = colors.primaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 8.dp),
            )

            TopBarIconButton(
                onClick = onNextMonth,
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = "Next month",
                        modifier = Modifier.size(20.dp),
                    )
                },
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            TopBarIconButton(
                onClick = onManageCategories,
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.Category,
                        contentDescription = "Manage categories",
                        modifier = Modifier.size(18.dp),
                    )
                },
            )

            TopBarIconButton(
                onClick = onExportCsv,
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.FileUpload,
                        contentDescription = "Export CSV",
                        modifier = Modifier.size(18.dp),
                    )
                },
            )

            TopBarIconButton(
                onClick = onToggleTheme,
                icon = {
                    Icon(
                        imageVector = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                        contentDescription = if (isDark) "Switch to light mode" else "Switch to dark mode",
                        modifier = Modifier.size(18.dp),
                    )
                },
            )
        }
    }
}

@Composable
private fun TopBarIconButton(
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    val colors = ZincTheme.colors
    Surface(
        onClick = onClick,
        shape = ZincShapeTokens.Button,
        color = colors.surface,
        contentColor = colors.primaryText,
        tonalElevation = ZincGeometry.CardTonalElevation,
        shadowElevation = ZincGeometry.CardShadowElevation,
        border = hairlineBorder(colors.border),
    ) {
        Box(
            modifier = Modifier.size(36.dp),
            contentAlignment = Alignment.Center,
        ) {
            icon()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableExpenseCard(
    expense: ExpenseEntity,
    category: CategoryEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = ZincTheme.colors
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else {
                false
            }
        },
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(ZincShapeTokens.Card)
                    .background(colors.chipSelectedContainer)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Delete",
                        tint = colors.chipSelectedContent,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Delete",
                        style = ZincTheme.typography.labelMedium,
                        color = colors.chipSelectedContent,
                    )
                }
            }
        },
    ) {
        BorderedCard(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(category.accentColor()),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = expense.note.ifBlank { category.displayName },
                        style = ZincTheme.typography.bodyMedium,
                        color = colors.primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${category.displayName} · ${DateFormatting.formatShortDate(expense.timestamp)}",
                        style = ZincTheme.typography.bodySmall,
                        color = colors.mutedText,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = MoneyFormat.formatPence(expense.amountPence),
                    style = ZincTheme.tabularTextStyles.transactionAmount,
                    color = colors.primaryText,
                )
            }
        }
    }
}
