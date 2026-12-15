package io.github.ahmadrahahleh91.formx.material3

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

internal class FormMoneyParsingTest {
    @Test fun parsesExactMinorUnits() {
        assertEquals(FormMoney(1234L, "USD"), parseFormMoney("12.34", "USD"))
        assertEquals(FormMoney(-25L, "USD"), parseFormMoney("-0.25", "USD"))
        assertEquals(FormMoney(500L, "USD"), parseFormMoney("5", "USD"))
    }
    @Test fun rejectsUnrepresentableAmounts() {
        assertNull(parseFormMoney("12.345", "USD"))
        assertNull(parseFormMoney("999999999999999999999", "USD"))
        assertNull(parseFormMoney("abc", "USD"))
    }
}
