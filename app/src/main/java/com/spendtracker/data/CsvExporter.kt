package com.spendtracker.data

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File

/**
 * Exports a month's expenses to a local `.csv` file and launches Android's
 * native share sheet (`Intent.ACTION_SEND`) without any network access.
 */
object CsvExporter {
    fun buildCsvContent(expenses: List<ExpenseEntity>): String {
        val builder = StringBuilder()
        builder.appendLine("Date,Category,Amount (GBP),Amount (Pence),Note")
        expenses.forEach { expense ->
            val date = DateFormatting.formatIsoDate(expense.timestamp)
            val category = escapeCsvField(expense.category)
            val amountGbp = MoneyFormat.formatPencePlain(expense.amountPence)
            val escapedNote = escapeCsvField(expense.note)
            builder.appendLine("$date,$category,$amountGbp,${expense.amountPence},$escapedNote")
        }
        return builder.toString()
    }

    fun shareMonthCsv(
        context: Context,
        month: MonthKey,
        expenses: List<ExpenseEntity>,
    ) {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, "expenses-${month.fileSlug()}.csv")
        file.writeText(buildCsvContent(expenses), Charsets.UTF_8)

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Expenses - ${month.displayTitle()}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val chooser = Intent.createChooser(sendIntent, "Export ${month.displayTitle()} CSV")
        context.startActivity(chooser)
    }

    private fun escapeCsvField(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        if (!needsQuotes) return value
        return "\"${value.replace("\"", "\"\"")}\""
    }
}
