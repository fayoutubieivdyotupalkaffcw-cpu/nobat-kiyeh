package ir.nobatkiyeh.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InputParsingTest {
    @Test
    fun parsesPersianAndArabicDigitsAndGroupingSeparators() {
        assertEquals(123_456L, parseLocalizedLong("۱۲۳٬۴۵۶"))
        assertEquals(789, parseLocalizedInt("٧٨٩"))
    }

    @Test
    fun parsesLocalizedClockAndRejectsInvalidTime() {
        assertEquals(13 * 60 + 25, parseClock("۱۳:۲۵"))
        assertEquals(24 * 60, parseClock("24:00"))
        assertNull(parseClock("25:10"))
        assertNull(parseClock("9.30"))
    }
}
