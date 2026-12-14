package com.spendtracker.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Lightweight offline local preferences for optional monthly budget cap (integer pence)
 * and Light/Dark theme override.
 */
class BudgetPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "expense_logger_prefs",
        Context.MODE_PRIVATE,
    )

    private val _monthlyBudgetPence = MutableStateFlow(readBudgetPence())
    val monthlyBudgetPence: StateFlow<Long?> = _monthlyBudgetPence.asStateFlow()

    private val _darkThemeOverride = MutableStateFlow(readDarkThemeOverride())
    val darkThemeOverride: StateFlow<Boolean?> = _darkThemeOverride.asStateFlow()

    fun setMonthlyBudgetPence(budgetPence: Long?) {
        val editor = prefs.edit()
        if (budgetPence == null || budgetPence <= 0L) {
            editor.remove(KEY_BUDGET_PENCE)
            _monthlyBudgetPence.value = null
        } else {
            editor.putLong(KEY_BUDGET_PENCE, budgetPence)
            _monthlyBudgetPence.value = budgetPence
        }
        editor.apply()
    }

    fun setDarkThemeOverride(isDark: Boolean?) {
        val editor = prefs.edit()
        if (isDark == null) {
            editor.remove(KEY_DARK_THEME)
        } else {
            editor.putBoolean(KEY_DARK_THEME, isDark)
        }
        editor.apply()
        _darkThemeOverride.value = isDark
    }

    private fun readBudgetPence(): Long? =
        if (prefs.contains(KEY_BUDGET_PENCE)) {
            prefs.getLong(KEY_BUDGET_PENCE, 0L).takeIf { it > 0L }
        } else {
            null
        }

    private fun readDarkThemeOverride(): Boolean? =
        if (prefs.contains(KEY_DARK_THEME)) {
            prefs.getBoolean(KEY_DARK_THEME, false)
        } else {
            null
        }

    private companion object {
        const val KEY_BUDGET_PENCE = "monthly_budget_pence"
        const val KEY_DARK_THEME = "dark_theme_override"
    }
}
