package com.airi.pdfknight.domain.compression

/**
 * Pure deterministic input reducer for the in-app custom target size keypad.
 */
object CustomNumpadReducer {
    private const val MAX_INTEGER_DIGITS = 5
    private const val MAX_DECIMAL_DIGITS = 2

    fun appendDigit(current: String, digit: Char): String {
        if (digit !in '0'..'9') return current

        val separatorIndex = current.indexOfAny(charArrayOf(',', '.'))
        if (separatorIndex >= 0) {
            val decimalPart = current.substring(separatorIndex + 1)
            if (decimalPart.length >= MAX_DECIMAL_DIGITS) {
                return current
            }
            return current + digit
        }

        if (current == "0") {
            return if (digit == '0') current else digit.toString()
        }

        if (current.length >= MAX_INTEGER_DIGITS) {
            return current
        }

        return current + digit
    }

    fun appendDecimalSeparator(current: String): String {
        if (current.isEmpty()) return "0,"
        if (current.contains(',') || current.contains('.')) return current
        return "$current,"
    }

    fun backspace(current: String): String {
        if (current.isEmpty()) return ""
        return current.dropLast(1)
    }

    fun clear(): String = ""
}
