package com.umrahcalc.pro.presentation.components

import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NumberFieldTest {

    @Test
    fun parseBigDecimal_allowsUpToTwoDecimals() {
        val result = parseBigDecimal("123.456", allowDecimal = true)
        assertEquals(BigDecimal("123.45").setScale(2), result)
    }

    @Test
    fun parseBigDecimal_rejectsDotOnlyInput() {
        val result = parseBigDecimal(".", allowDecimal = true)
        assertNull(result)
    }

    @Test
    fun parseBigDecimal_handlesBlankAsNull() {
        val result = parseBigDecimal("", allowDecimal = true)
        assertNull(result)
    }

    @Test
    fun parseBigDecimal_stripsDecimalWhenNotAllowed() {
        val result = parseBigDecimal("12.34", allowDecimal = false)
        assertEquals(BigDecimal("1234.00").setScale(2), result)
    }
}
