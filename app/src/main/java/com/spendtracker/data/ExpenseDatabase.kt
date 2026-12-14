package com.spendtracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [ExpenseEntity::class, CategoryEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class ExpenseDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        @Volatile
        private var instance: ExpenseDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `categories` (
                        `key` TEXT NOT NULL,
                        `displayName` TEXT NOT NULL,
                        `colorIndex` INTEGER NOT NULL,
                        `sortOrder` INTEGER NOT NULL,
                        PRIMARY KEY(`key`)
                    )
                    """.trimIndent(),
                )
                seedDefaultCategoriesSql(db)
            }
        }

        private fun seedDefaultCategoriesSql(db: SupportSQLiteDatabase) {
            DefaultCategories.forEach { cat ->
                db.execSQL(
                    "INSERT OR IGNORE INTO `categories` (`key`, `displayName`, `colorIndex`, `sortOrder`) VALUES (?, ?, ?, ?)",
                    arrayOf<Any>(cat.key, cat.displayName, cat.colorIndex, cat.sortOrder),
                )
            }
        }

        fun getInstance(context: Context): ExpenseDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ExpenseDatabase::class.java,
                    "expense_logger.db",
                )
                    .addMigrations(MIGRATION_1_2)
                    .addCallback(
                        object : Callback() {
                            override fun onCreate(db: SupportSQLiteDatabase) {
                                super.onCreate(db)
                                seedDefaultCategoriesSql(db)
                            }
                        },
                    )
                    .build()
                    .also { instance = it }
            }
    }
}
