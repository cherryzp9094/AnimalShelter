package com.cherryzp.animalshelter.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDate

class SearchFilterTest {
    @Test
    fun `최근 n일은 여는 날 기준으로 다시 재고 직접 고른 날짜는 그대로`() {
        val saved = SearchFilter(
            dateFrom = LocalDate(2026, 10, 29),
            dateTo = LocalDate(2026, 11, 4),
            recentDays = 7
        )
        val later = LocalDate(2026, 11, 10)
        assertEquals(
            saved.copy(dateFrom = LocalDate(2026, 11, 4), dateTo = later),
            saved.resolvedOn(later)
        )
        val picked = saved.copy(recentDays = null)
        assertEquals(picked, picked.resolvedOn(later))
    }
}
