package com.spendtracker.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class CategoryTotalRow(
    val category: String,
    val totalPence: Long,
)

@Dao
interface ExpenseDao {
    @Query(
        """
        SELECT * FROM expenses
        WHERE timestamp >= :startOfMonthMillis AND timestamp < :endOfMonthMillis
        ORDER BY timestamp DESC, id DESC
        """,
    )
    fun observeExpensesForMonth(
        startOfMonthMillis: Long,
        endOfMonthMillis: Long,
    ): Flow<List<ExpenseEntity>>

    @Query(
        """
        SELECT category, SUM(amountPence) AS totalPence FROM expenses
        WHERE timestamp >= :startOfMonthMillis AND timestamp < :endOfMonthMillis
        GROUP BY category
        ORDER BY totalPence DESC
        """,
    )
    fun observeCategoryTotalsForMonth(
        startOfMonthMillis: Long,
        endOfMonthMillis: Long,
    ): Flow<List<CategoryTotalRow>>

    @Query("UPDATE expenses SET category = :targetCategoryKey WHERE category = :sourceCategoryKey")
    suspend fun reassignCategory(sourceCategoryKey: String, targetCategoryKey: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: ExpenseEntity): Long

    @Update
    suspend fun update(expense: ExpenseEntity)

    @Delete
    suspend fun delete(expense: ExpenseEntity)
}
