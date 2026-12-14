package com.spendtracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.spendtracker.data.BudgetPreferences
import com.spendtracker.data.CategoryDao
import com.spendtracker.data.CategoryEntity
import com.spendtracker.data.DefaultCategories
import com.spendtracker.data.ExpenseDao
import com.spendtracker.data.ExpenseEntity
import com.spendtracker.data.MonthKey
import com.spendtracker.data.toCategoryKey
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CategoryBreakdownItem(
    val category: CategoryEntity,
    val totalPence: Long,
    val percentageInt: Int,
)

data class ExpenseUiState(
    val activeMonth: MonthKey = MonthKey.current(),
    val categories: List<CategoryEntity> = DefaultCategories,
    val categoryMap: Map<String, CategoryEntity> = DefaultCategories.associateBy { it.key },
    val expenses: List<ExpenseEntity> = emptyList(),
    val filteredExpenses: List<ExpenseEntity> = emptyList(),
    val categoryBreakdown: List<CategoryBreakdownItem> = emptyList(),
    val totalSpendPence: Long = 0L,
    val monthlyBudgetPence: Long? = null,
    val selectedCategoryKey: String? = null,
    val darkThemeOverride: Boolean? = null,
) {
    fun categoryForKey(key: String): CategoryEntity =
        categoryMap[key] ?: CategoryEntity(
            key = key,
            displayName = key.lowercase().replaceFirstChar { it.uppercase() },
            colorIndex = 5,
            sortOrder = Int.MAX_VALUE,
        )
}

@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseViewModel(
    private val expenseDao: ExpenseDao,
    private val categoryDao: CategoryDao,
    private val preferences: BudgetPreferences,
) : ViewModel() {

    private val activeMonth = MutableStateFlow(MonthKey.current())
    private val selectedCategoryKey = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            if (categoryDao.getAll().isEmpty()) {
                categoryDao.insertAll(DefaultCategories)
            }
        }
    }

    private val categoriesFlow = categoryDao.observeAll()

    private val monthExpenses = activeMonth.flatMapLatest { month ->
        expenseDao.observeExpensesForMonth(
            startOfMonthMillis = month.startMillis(),
            endOfMonthMillis = month.endMillis(),
        )
    }

    private val monthCategoryTotals = activeMonth.flatMapLatest { month ->
        expenseDao.observeCategoryTotalsForMonth(
            startOfMonthMillis = month.startMillis(),
            endOfMonthMillis = month.endMillis(),
        )
    }

    private val monthDataFlow = combine(
        activeMonth,
        categoriesFlow,
        monthExpenses,
        monthCategoryTotals,
        selectedCategoryKey,
    ) { month, rawCategories, expenses, categoryTotals, selectedKey ->
        val categories = rawCategories.ifEmpty { DefaultCategories }
        val categoryMap = categories.associateBy { it.key }
        val totalSpendPence = expenses.sumOf { it.amountPence }

        val breakdown = categoryTotals
            .filter { it.totalPence > 0L }
            .map { row ->
                val pct = if (totalSpendPence <= 0L) {
                    0
                } else {
                    (((row.totalPence * 100L) + (totalSpendPence / 2L)) / totalSpendPence)
                        .toInt()
                        .coerceIn(0, 100)
                }
                val resolvedCategory = categoryMap[row.category] ?: CategoryEntity(
                    key = row.category,
                    displayName = row.category.lowercase().replaceFirstChar { it.uppercase() },
                    colorIndex = 5,
                    sortOrder = Int.MAX_VALUE,
                )
                CategoryBreakdownItem(
                    category = resolvedCategory,
                    totalPence = row.totalPence,
                    percentageInt = pct,
                )
            }

        val activeFilter = selectedKey?.takeIf { filter ->
            breakdown.any { it.category.key == filter }
        }
        val filtered = if (activeFilter == null) {
            expenses
        } else {
            expenses.filter { it.category == activeFilter }
        }

        ExpenseUiState(
            activeMonth = month,
            categories = categories,
            categoryMap = categoryMap,
            expenses = expenses,
            filteredExpenses = filtered,
            categoryBreakdown = breakdown,
            totalSpendPence = totalSpendPence,
            selectedCategoryKey = activeFilter,
        )
    }

    val uiState: StateFlow<ExpenseUiState> = combine(
        monthDataFlow,
        preferences.monthlyBudgetPence,
        preferences.darkThemeOverride,
    ) { base, budgetPence, darkOverride ->
        base.copy(
            monthlyBudgetPence = budgetPence,
            darkThemeOverride = darkOverride,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = ExpenseUiState(
            monthlyBudgetPence = preferences.monthlyBudgetPence.value,
            darkThemeOverride = preferences.darkThemeOverride.value,
        ),
    )

    fun previousMonth() {
        selectedCategoryKey.value = null
        activeMonth.value = activeMonth.value.previous()
    }

    fun nextMonth() {
        selectedCategoryKey.value = null
        activeMonth.value = activeMonth.value.next()
    }

    fun toggleCategoryFilter(categoryKey: String) {
        selectedCategoryKey.value = if (selectedCategoryKey.value == categoryKey) null else categoryKey
    }

    fun clearCategoryFilter() {
        selectedCategoryKey.value = null
    }

    fun saveExpense(
        existingId: Long?,
        amountPence: Long,
        categoryKey: String,
        timestampMillis: Long,
        note: String,
    ) {
        if (amountPence <= 0L) return
        val trimmedNote = note.trim()
        val expenseMonth = MonthKey.fromTimestamp(timestampMillis)
        viewModelScope.launch {
            if (existingId != null && existingId > 0L) {
                expenseDao.update(
                    ExpenseEntity(
                        id = existingId,
                        amountPence = amountPence,
                        category = categoryKey,
                        timestamp = timestampMillis,
                        note = trimmedNote,
                    ),
                )
            } else {
                expenseDao.insert(
                    ExpenseEntity(
                        amountPence = amountPence,
                        category = categoryKey,
                        timestamp = timestampMillis,
                        note = trimmedNote,
                    ),
                )
            }
            if (activeMonth.value != expenseMonth) {
                selectedCategoryKey.value = null
                activeMonth.value = expenseMonth
            }
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            expenseDao.delete(expense)
        }
    }

    fun restoreExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            expenseDao.insert(expense)
        }
    }

    fun addCategory(
        displayName: String,
        colorIndex: Int,
        onResult: (errorMessage: String?) -> Unit = {},
    ) {
        val trimmed = displayName.trim()
        if (trimmed.isEmpty()) {
            onResult("Enter a category name")
            return
        }
        viewModelScope.launch {
            val existing = categoryDao.getAll()
            if (existing.any { it.displayName.equals(trimmed, ignoreCase = true) }) {
                onResult("\"$trimmed\" already exists")
                return@launch
            }
            val baseKey = toCategoryKey(trimmed)
            var candidateKey = baseKey
            var suffix = 2
            val existingKeys = existing.map { it.key }.toSet()
            while (candidateKey in existingKeys) {
                candidateKey = "${baseKey}_$suffix"
                suffix++
            }
            val nextSort = categoryDao.getMaxSortOrder() + 1
            categoryDao.insert(
                CategoryEntity(
                    key = candidateKey,
                    displayName = trimmed,
                    colorIndex = colorIndex,
                    sortOrder = nextSort,
                ),
            )
            onResult(null)
        }
    }

    fun deleteCategory(
        category: CategoryEntity,
        onResult: (fallbackName: String?) -> Unit = {},
    ) {
        viewModelScope.launch {
            val existing = categoryDao.getAll()
            val remaining = existing.filter { it.key != category.key }
            if (remaining.isEmpty()) {
                onResult(null)
                return@launch
            }
            val fallback = remaining.firstOrNull { it.key == "OTHER" } ?: remaining.first()
            expenseDao.reassignCategory(
                sourceCategoryKey = category.key,
                targetCategoryKey = fallback.key,
            )
            categoryDao.deleteByKey(category.key)
            if (selectedCategoryKey.value == category.key) {
                selectedCategoryKey.value = null
            }
            onResult(fallback.displayName)
        }
    }

    fun setMonthlyBudgetPence(budgetPence: Long?) {
        preferences.setMonthlyBudgetPence(budgetPence)
    }

    fun toggleTheme(currentlyDark: Boolean) {
        preferences.setDarkThemeOverride(!currentlyDark)
    }
}

class ExpenseViewModelFactory(
    private val expenseDao: ExpenseDao,
    private val categoryDao: CategoryDao,
    private val preferences: BudgetPreferences,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExpenseViewModel::class.java)) {
            return ExpenseViewModel(expenseDao, categoryDao, preferences) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
