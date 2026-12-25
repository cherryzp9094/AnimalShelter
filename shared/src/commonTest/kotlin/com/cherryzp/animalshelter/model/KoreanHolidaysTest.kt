package com.cherryzp.animalshelter.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.datetime.LocalDate

class KoreanHolidaysTest {
    @Test
    fun `공휴일·대체공휴일은 true, 평일은 false`() {
        assertEquals(true, LocalDate(2026, 12, 25).isKoreanHoliday())
        assertEquals(false, LocalDate(2026, 12, 24).isKoreanHoliday())
        assertEquals(true, LocalDate(2027, 2, 9).isKoreanHoliday())
        assertEquals(true, LocalDate(2027, 12, 27).isKoreanHoliday())
        assertEquals(false, LocalDate(2027, 12, 31).isKoreanHoliday())
    }

    @Test
    fun `표가 없는 기간은 모른다`() {
        assertNull(LocalDate(2026, 10, 3).isKoreanHoliday())
        assertNull(LocalDate(2028, 1, 1).isKoreanHoliday())
    }
}
