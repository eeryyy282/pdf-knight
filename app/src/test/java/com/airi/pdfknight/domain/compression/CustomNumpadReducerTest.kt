package com.airi.pdfknight.domain.compression

import org.junit.Assert.assertEquals
import org.junit.Test

class CustomNumpadReducerTest {

    @Test
    fun appendDigit_appendsValidDigitsAndReplacesLeadingZero() {
        var value = ""
        value = CustomNumpadReducer.appendDigit(value, '0')
        assertEquals("0", value)

        value = CustomNumpadReducer.appendDigit(value, '0')
        assertEquals("0", value)

        value = CustomNumpadReducer.appendDigit(value, '5')
        assertEquals("5", value)

        value = CustomNumpadReducer.appendDigit(value, '0')
        assertEquals("50", value)

        assertEquals("50", CustomNumpadReducer.appendDigit(value, 'a'))
    }

    @Test
    fun appendDigit_capsIntegerAndDecimalLengths() {
        var value = "12345"
        assertEquals("12345", CustomNumpadReducer.appendDigit(value, '6'))

        value = CustomNumpadReducer.appendDecimalSeparator("12")
        assertEquals("12,", value)

        value = CustomNumpadReducer.appendDigit(value, '3')
        value = CustomNumpadReducer.appendDigit(value, '4')
        assertEquals("12,34", value)

        assertEquals("12,34", CustomNumpadReducer.appendDigit(value, '5'))
    }

    @Test
    fun appendDecimalSeparator_handlesEmptyAndDuplicateSeparators() {
        assertEquals("0,", CustomNumpadReducer.appendDecimalSeparator(""))
        assertEquals("12,", CustomNumpadReducer.appendDecimalSeparator("12"))
        assertEquals("12,", CustomNumpadReducer.appendDecimalSeparator("12,"))
        assertEquals("12,5", CustomNumpadReducer.appendDecimalSeparator("12,5"))
        assertEquals("12.5", CustomNumpadReducer.appendDecimalSeparator("12.5"))
    }

    @Test
    fun backspaceAndClear_removeCharactersCleanly() {
        assertEquals("", CustomNumpadReducer.backspace(""))
        assertEquals("", CustomNumpadReducer.backspace("5"))
        assertEquals("0", CustomNumpadReducer.backspace("0,"))
        assertEquals("35", CustomNumpadReducer.backspace("350"))
        assertEquals("", CustomNumpadReducer.clear())
    }
}
