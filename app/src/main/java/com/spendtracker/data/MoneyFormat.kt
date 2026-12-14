package com.spendtracker.data

import kotlin.math.abs

/**
 * Pure integer `Long` currency parsing and formatting helpers.
 * Never uses `Float` or `Double` for money storage or arithmetic.
 */
object MoneyFormat {
    private const val MAX_POUNDS = Long.MAX_VALUE / 100L - 1L

    /**
     * Sanitizes user input in a currency field to digits and at most one decimal point
     * with at most two fractional digits.
     */
    fun sanitizeAmountInput(raw: String): String {
        val cleaned = raw.trim().removePrefix("£")
        val builder = StringBuilder()
        var dotSeen = false
        var decimals = 0
        for (ch in cleaned) {
            when {
                ch.isDigit() -> {
                    if (!dotSeen) {
                        if (builder.length < 10) {
                            builder.append(ch)
                        }
                    } else if (decimals < 2) {
                        builder.append(ch)
                        decimals++
                    }
                }
                ch == '.' && !dotSeen -> {
                    dotSeen = true
                    builder.append(ch)
                }
            }
        }
        return builder.toString()
    }

    /**
     * Parses a decimal currency string (e.g. "12.50", "12.5", "12", ".75") directly
     * into integer pence using integer arithmetic only. Returns null if invalid or empty.
     */
    fun parseDecimalToPence(raw: String): Long? {
        val trimmed = raw.trim().removePrefix("£")
        if (trimmed.isEmpty() || trimmed == ".") return null

        val parts = trimmed.split('.')
        if (parts.size > 2) return null

        val poundsPart = parts[0]
        val pencePart = parts.getOrElse(1) { "" }

        if (poundsPart.any { !it.isDigit() } || pencePart.any { !it.isDigit() }) return null
        if (pencePart.length > 2) return null

        val pounds = if (poundsPart.isEmpty()) 0L else poundsPart.toLongOrNull() ?: return null
        if (pounds > MAX_POUNDS) return null

        val pence = when (pencePart.length) {
            0 -> 0L
            1 -> (pencePart[0] - '0') * 10L
            2 -> ((pencePart[0] - '0') * 10L) + (pencePart[1] - '0')
            else -> return null
        }

        return pounds * 100L + pence
    }

    /**
     * Formats integer pence as a GBP currency string with thousands separators (e.g. "£1,250.00").
     */
    fun formatPence(amountPence: Long): String {
        val sign = if (amountPence < 0L) "-" else ""
        val absolute = abs(amountPence)
        val pounds = absolute / 100L
        val pence = absolute % 100L

        val poundsStr = formatWithThousandsSeparator(pounds)
        val penceStr = if (pence < 10L) "0$pence" else "$pence"
        return "${sign}£$poundsStr.$penceStr"
    }

    /**
     * Formats integer pence as a plain decimal string suitable for editing or CSV export (e.g. "12.50").
     */
    fun formatPencePlain(amountPence: Long): String {
        val sign = if (amountPence < 0L) "-" else ""
        val absolute = abs(amountPence)
        val pounds = absolute / 100L
        val pence = absolute % 100L
        val penceStr = if (pence < 10L) "0$pence" else "$pence"
        return "$sign$pounds.$penceStr"
    }

    private fun formatWithThousandsSeparator(value: Long): String {
        val digits = value.toString()
        if (digits.length <= 3) return digits
        val builder = StringBuilder(digits.length + digits.length / 3)
        val remainder = digits.length % 3
        for (i in digits.indices) {
            if (i > 0 && (i - remainder) % 3 == 0) {
                builder.append(',')
            }
            builder.append(digits[i])
        }
        return builder.toString()
    }
}
