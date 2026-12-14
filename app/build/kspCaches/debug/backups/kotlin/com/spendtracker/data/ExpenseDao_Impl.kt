package com.spendtracker.`data`

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class ExpenseDao_Impl(
  __db: RoomDatabase,
) : ExpenseDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfExpenseEntity: EntityInsertAdapter<ExpenseEntity>

  private val __deleteAdapterOfExpenseEntity: EntityDeleteOrUpdateAdapter<ExpenseEntity>

  private val __updateAdapterOfExpenseEntity: EntityDeleteOrUpdateAdapter<ExpenseEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfExpenseEntity = object : EntityInsertAdapter<ExpenseEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `expenses` (`id`,`amountPence`,`category`,`timestamp`,`note`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ExpenseEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.amountPence)
        statement.bindText(3, entity.category)
        statement.bindLong(4, entity.timestamp)
        statement.bindText(5, entity.note)
      }
    }
    this.__deleteAdapterOfExpenseEntity = object : EntityDeleteOrUpdateAdapter<ExpenseEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `expenses` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: ExpenseEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__updateAdapterOfExpenseEntity = object : EntityDeleteOrUpdateAdapter<ExpenseEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `expenses` SET `id` = ?,`amountPence` = ?,`category` = ?,`timestamp` = ?,`note` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: ExpenseEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.amountPence)
        statement.bindText(3, entity.category)
        statement.bindLong(4, entity.timestamp)
        statement.bindText(5, entity.note)
        statement.bindLong(6, entity.id)
      }
    }
  }

  public override suspend fun insert(expense: ExpenseEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfExpenseEntity.insertAndReturnId(_connection, expense)
    _result
  }

  public override suspend fun delete(expense: ExpenseEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfExpenseEntity.handle(_connection, expense)
  }

  public override suspend fun update(expense: ExpenseEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfExpenseEntity.handle(_connection, expense)
  }

  public override fun observeExpensesForMonth(startOfMonthMillis: Long, endOfMonthMillis: Long): Flow<List<ExpenseEntity>> {
    val _sql: String = """
        |
        |        SELECT * FROM expenses
        |        WHERE timestamp >= ? AND timestamp < ?
        |        ORDER BY timestamp DESC, id DESC
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("expenses")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, startOfMonthMillis)
        _argIndex = 2
        _stmt.bindLong(_argIndex, endOfMonthMillis)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfAmountPence: Int = getColumnIndexOrThrow(_stmt, "amountPence")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _result: MutableList<ExpenseEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ExpenseEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpAmountPence: Long
          _tmpAmountPence = _stmt.getLong(_columnIndexOfAmountPence)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpNote: String
          _tmpNote = _stmt.getText(_columnIndexOfNote)
          _item = ExpenseEntity(_tmpId,_tmpAmountPence,_tmpCategory,_tmpTimestamp,_tmpNote)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeCategoryTotalsForMonth(startOfMonthMillis: Long, endOfMonthMillis: Long): Flow<List<CategoryTotalRow>> {
    val _sql: String = """
        |
        |        SELECT category, SUM(amountPence) AS totalPence FROM expenses
        |        WHERE timestamp >= ? AND timestamp < ?
        |        GROUP BY category
        |        ORDER BY totalPence DESC
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("expenses")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, startOfMonthMillis)
        _argIndex = 2
        _stmt.bindLong(_argIndex, endOfMonthMillis)
        val _columnIndexOfCategory: Int = 0
        val _columnIndexOfTotalPence: Int = 1
        val _result: MutableList<CategoryTotalRow> = mutableListOf()
        while (_stmt.step()) {
          val _item: CategoryTotalRow
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpTotalPence: Long
          _tmpTotalPence = _stmt.getLong(_columnIndexOfTotalPence)
          _item = CategoryTotalRow(_tmpCategory,_tmpTotalPence)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun reassignCategory(sourceCategoryKey: String, targetCategoryKey: String) {
    val _sql: String = "UPDATE expenses SET category = ? WHERE category = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, targetCategoryKey)
        _argIndex = 2
        _stmt.bindText(_argIndex, sourceCategoryKey)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
