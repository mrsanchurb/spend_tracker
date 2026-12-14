package com.spendtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.spendtracker.data.BudgetPreferences
import com.spendtracker.data.ExpenseDatabase
import com.spendtracker.ui.ExpenseScreen
import com.spendtracker.ui.ExpenseViewModel
import com.spendtracker.ui.ExpenseViewModelFactory
import com.spendtracker.ui.theme.ZincTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = ExpenseDatabase.getInstance(applicationContext)
        val preferences = BudgetPreferences(applicationContext)
        val viewModelFactory = ExpenseViewModelFactory(
            expenseDao = database.expenseDao(),
            categoryDao = database.categoryDao(),
            preferences = preferences,
        )

        setContent {
            val viewModel: ExpenseViewModel = viewModel(factory = viewModelFactory)
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            val systemDark = isSystemInDarkTheme()
            val isDark = uiState.darkThemeOverride ?: systemDark

            ZincTheme(darkTheme = isDark) {
                val backgroundArgb = ZincTheme.colors.background.toArgb()
                SideEffect {
                    enableEdgeToEdge(
                        statusBarStyle = if (isDark) {
                            SystemBarStyle.dark(backgroundArgb)
                        } else {
                            SystemBarStyle.light(backgroundArgb, backgroundArgb)
                        },
                        navigationBarStyle = if (isDark) {
                            SystemBarStyle.dark(backgroundArgb)
                        } else {
                            SystemBarStyle.light(backgroundArgb, backgroundArgb)
                        },
                    )
                }

                ExpenseScreen(
                    uiState = uiState,
                    isDark = isDark,
                    onPreviousMonth = viewModel::previousMonth,
                    onNextMonth = viewModel::nextMonth,
                    onToggleTheme = { viewModel.toggleTheme(isDark) },
                    onToggleCategoryFilter = viewModel::toggleCategoryFilter,
                    onClearCategoryFilter = viewModel::clearCategoryFilter,
                    onSaveExpense = viewModel::saveExpense,
                    onDeleteExpense = viewModel::deleteExpense,
                    onRestoreExpense = viewModel::restoreExpense,
                    onAddCategory = viewModel::addCategory,
                    onDeleteCategory = viewModel::deleteCategory,
                    onSaveBudget = viewModel::setMonthlyBudgetPence,
                )
            }
        }
    }
}
