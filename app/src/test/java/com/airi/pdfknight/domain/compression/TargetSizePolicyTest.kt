package com.airi.pdfknight.domain.compression

import com.airi.pdfknight.domain.model.InvalidTargetSizeException
import com.airi.pdfknight.domain.model.TargetSizeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class TargetSizePolicyTest {

    @Test
    fun presetKbValues_convertToExactConservativeDecimalBytes() {
        val expected = listOf(200_000L, 500_000L, 1_000_000L, 2_000_000L)
        val actual = TargetSizePolicy.PRESET_KB_VALUES.map { kb ->
            TargetSizePolicy.toConservativeTargetBytes(kb.toDouble(), TargetSizeUnit.KB)
        }
        assertEquals(expected, actual)
    }

    @Test
    fun customDecimalMb_convertsToConservativeDecimalBytes() {
        assertEquals(
            1_500_000L,
            TargetSizePolicy.toConservativeTargetBytes(1.5, TargetSizeUnit.MB),
        )
        assertEquals(
            250_000L,
            TargetSizePolicy.toConservativeTargetBytes(0.25, TargetSizeUnit.MB),
        )
    }

    @Test
    fun minimumFloorBoundary_allowsExactlyTenKb() {
        assertEquals(
            10_000L,
            TargetSizePolicy.toConservativeTargetBytes(10.0, TargetSizeUnit.KB),
        )
    }

    @Test
    fun invalidInputs_throwInvalidTargetSizeException() {
        val invalidCases = listOf(
            0.0 to TargetSizeUnit.KB,
            -5.0 to TargetSizeUnit.KB,
            -1.5 to TargetSizeUnit.MB,
            Double.NaN to TargetSizeUnit.KB,
            Double.POSITIVE_INFINITY to TargetSizeUnit.MB,
            Double.NEGATIVE_INFINITY to TargetSizeUnit.KB,
            Double.MAX_VALUE to TargetSizeUnit.KB,
            1e16 to TargetSizeUnit.KB,
            1.0 to TargetSizeUnit.KB,
            9.99 to TargetSizeUnit.KB,
            0.009 to TargetSizeUnit.MB,
        )

        for (invalid in invalidCases) {
            assertThrows(InvalidTargetSizeException::class.java) {
                TargetSizePolicy.toConservativeTargetBytes(invalid.first, invalid.second)
            }
        }
    }

    @Test
    fun acceptanceWindow_returnsNinetyToNinetySixPercentBounds() {
        val twoHundredKbWindow = TargetSizePolicy.acceptanceWindow(200_000L)
        assertEquals(180_000L, twoHundredKbWindow.first)
        assertEquals(192_000L, twoHundredKbWindow.last)

        val oneMbWindow = TargetSizePolicy.acceptanceWindow(1_000_000L)
        assertEquals(900_000L, oneMbWindow.first)
        assertEquals(960_000L, oneMbWindow.last)
    }

    @Test
    fun acceptanceWindow_nonPositiveLimit_throwsInvalidTargetSizeException() {
        assertThrows(InvalidTargetSizeException::class.java) {
            TargetSizePolicy.acceptanceWindow(0L)
        }
        assertThrows(InvalidTargetSizeException::class.java) {
            TargetSizePolicy.acceptanceWindow(-100L)
        }
    }
}
