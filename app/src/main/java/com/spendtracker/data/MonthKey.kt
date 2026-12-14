package com.spendtracker.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Calendar-based month identifier compatible with minSdk 24 without core library desugaring.
 * [monthZeroBased] uses [Calendar.JANUARY] (0) through [Calendar.DECEMBER] (11).
 */
data class MonthKey(
    val year: Int,
    val monthZeroBased: Int,
) {
    fun previous(): MonthKey =
        if (monthZeroBased == Calendar.JANUARY) {
            MonthKey(year - 1, Calendar.DECEMBER)
        } else {
            MonthKey(year, monthZeroBased - 1)
        }

    fun next(): MonthKey =
        if (monthZeroBased == Calendar.DECEMBER) {
            MonthKey(year + 1, Calendar.JANUARY)
        } else {
            MonthKey(year, monthZeroBased + 1)
        }

    /**
     * Inclusive start epoch milliseconds for this month in the device's local timezone.
     */
    fun startMillis(): Long {
        val cal = Calendar.getInstance()
        cal.set(year, monthZeroBased, 1, 0, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    /**
     * Exclusive end epoch milliseconds (start of the following month) in the device's local timezone.
     */
    fun endMillis(): Long = next().startMillis()

    fun displayTitle(): String {
        val cal = Calendar.getInstance()
        cal.set(year, monthZeroBased, 1, 12, 0, 0)
        return SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time)
    }

    fun fileSlug(): String {
        val monthOneBased = monthZeroBased + 1
        val padded = if (monthOneBased < 10) "0$monthOneBased" else "$monthOneBased"
        return "$year-$padded"
    }

    companion object {
        fun current(): MonthKey {
            val cal = Calendar.getInstance()
            return MonthKey(
                year = cal.get(Calendar.YEAR),
                monthZeroBased = cal.get(Calendar.MONTH),
            )
        }

        fun fromTimestamp(timestampMillis: Long): MonthKey {
            val cal = Calendar.getInstance()
            cal.timeInMillis = timestampMillis
            return MonthKey(
                year = cal.get(Calendar.YEAR),
                monthZeroBased = cal.get(Calendar.MONTH),
            )
        }
    }
}

object DateFormatting {
    fun formatShortDate(timestampMillis: Long): String =
        SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(timestampMillis))

    fun formatFullDate(timestampMillis: Long): String =
        SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault()).format(Date(timestampMillis))

    fun formatIsoDate(timestampMillis: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(timestampMillis))

    /**
     * Converts a local timestamp to UTC midnight millis as expected by Material 3 DatePicker.
     */
    fun localMillisToUtcMidnight(localMillis: Long): Long {
        val local = Calendar.getInstance().apply { timeInMillis = localMillis }
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                local.get(Calendar.YEAR),
                local.get(Calendar.MONTH),
                local.get(Calendar.DAY_OF_MONTH),
                0,
                0,
                0,
            )
            set(Calendar.MILLISECOND, 0)
        }
        return utc.timeInMillis
    }

    /**
     * Converts UTC midnight millis from Material 3 DatePicker into a local midday timestamp
     * preserving the selected calendar date cleanly across timezone offsets.
     */
    fun utcMidnightToLocalTimestamp(utcMidnightMillis: Long): Long {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcMidnightMillis
        }
        val now = Calendar.getInstance()
        val local = Calendar.getInstance().apply {
            set(
                utc.get(Calendar.YEAR),
                utc.get(Calendar.MONTH),
                utc.get(Calendar.DAY_OF_MONTH),
                now.get(Calendar.HOUR_OF_DAY),
                now.get(Calendar.MINUTE),
                now.get(Calendar.SECOND),
            )
            set(Calendar.MILLISECOND, 0)
        }
        return local.timeInMillis
    }
}
