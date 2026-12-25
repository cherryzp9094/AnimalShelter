package com.cherryzp.animalshelter.ui.shelter

import com.cherryzp.animalshelter.fake.testShelterInfo
import com.cherryzp.animalshelter.model.TimeRange
import com.cherryzp.animalshelter.resources.Res
import com.cherryzp.animalshelter.resources.closed_unknown
import com.cherryzp.animalshelter.resources.hours_all_day
import com.cherryzp.animalshelter.resources.hours_range
import com.cherryzp.animalshelter.resources.today_adoption
import com.cherryzp.animalshelter.resources.today_call_first
import com.cherryzp.animalshelter.resources.today_closed
import com.cherryzp.animalshelter.resources.today_holiday_unsure
import com.cherryzp.animalshelter.resources.today_hours
import com.cherryzp.animalshelter.resources.today_is_closed
import com.cherryzp.animalshelter.resources.weekday_hours
import com.cherryzp.animalshelter.resources.weekend_hours
import com.cherryzp.animalshelter.resources.weekend_unknown
import com.cherryzp.animalshelter.ui.common.uiText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate

/** 오늘 운영시간 부분(브리핑 B7). 2026-11-04는 수요일, 11-07은 토요일. */
class ShelterHoursTest {
    private val wednesday = LocalDate(2026, 11, 4)
    private val saturday = LocalDate(2026, 11, 7)
    private val info = testShelterInfo().copy(
        weekdayHours = TimeRange("09:00", "18:00"),
        weekdayAdoptionHours = TimeRange("13:00", "15:00"),
        weekendHours = TimeRange("10:00", "17:00"),
        weekendAdoptionHours = null,
        closedDay = "일요일"
    )

    private val callFirst = uiText(Res.string.today_call_first)

    private fun range(start: String, end: String) = uiText(Res.string.hours_range, start, end)

    @Test
    fun `평일은 평일 값, 운영·분양·휴무 순`() {
        assertEquals(
            listOf(
                uiText(Res.string.today_hours, range("09:00", "18:00")),
                uiText(Res.string.today_adoption, range("13:00", "15:00")),
                uiText(Res.string.today_closed, "일요일"),
                callFirst
            ),
            info.todayParts(wednesday)
        )
    }

    @Test
    fun `오늘 줄의 휴무일도 +를 쉼표로(F9)`() {
        assertEquals(
            uiText(Res.string.today_closed, "일요일, 공휴일"),
            info.copy(closedDay = "일요일+공휴일").todayParts(wednesday)[2]
        )
    }

    @Test
    fun `주말은 주말 값, 빠진 분양 시간은 뺀다`() {
        assertEquals(
            listOf(
                uiText(Res.string.today_hours, range("10:00", "17:00")),
                uiText(Res.string.today_closed, "일요일"),
                callFirst
            ),
            info.todayParts(saturday)
        )
    }

    @Test
    fun `00시~24시는 24시간`() {
        val allDay = info.copy(weekdayHours = TimeRange("00:00", "24:00"))
        assertEquals(
            uiText(Res.string.today_hours, uiText(Res.string.hours_all_day)),
            allDay.todayParts(wednesday).first()
        )
    }

    @Test
    fun `쉬는 요일이면 24시간 보호소도 쉬는 날이라고만`() {
        val sunday = LocalDate(2026, 11, 8)
        val allDay = info.copy(weekendHours = TimeRange("00:00", "24:00"))
        assertEquals(
            listOf(uiText(Res.string.today_is_closed, "일요일"), callFirst),
            allDay.todayParts(sunday)
        )
    }

    @Test
    fun `공휴일 - 공휴일 휴무면 쉬는 날, 연중무휴면 시간, 모르면 전화 확인`() {
        val christmas = LocalDate(2026, 12, 25)
        assertEquals(
            listOf(uiText(Res.string.today_is_closed, "공휴일"), callFirst),
            info.copy(closedDay = "일요일+공휴일").todayParts(christmas)
        )
        assertEquals(
            uiText(Res.string.today_hours, range("09:00", "18:00")),
            info.copy(closedDay = "연중무휴").todayParts(christmas).first()
        )
        val unsure = listOf(uiText(Res.string.today_holiday_unsure))
        assertEquals(unsure, info.todayParts(christmas))
        assertEquals(unsure, info.copy(closedDay = null).todayParts(christmas))
    }

    @Test
    fun `공휴일표가 없는 해에는 오늘이라고 하지 않는다`() {
        val later = LocalDate(2028, 1, 5) // 수요일
        assertEquals(
            uiText(Res.string.weekday_hours, range("09:00", "18:00")),
            info.todayParts(later).first()
        )
        assertEquals(
            uiText(Res.string.weekend_hours, range("10:00", "17:00")),
            info.todayParts(LocalDate(2028, 1, 8)).first()
        )
    }

    @Test
    fun `쉬는 날과 주말 시간을 모르면 모른다고 적는다`() {
        assertEquals(
            listOf(
                uiText(Res.string.today_hours, range("09:00", "18:00")),
                uiText(Res.string.today_adoption, range("13:00", "15:00")),
                uiText(Res.string.closed_unknown),
                callFirst
            ),
            info.copy(closedDay = null).todayParts(wednesday)
        )
        assertEquals(
            listOf(
                uiText(Res.string.weekend_unknown),
                uiText(Res.string.today_closed, "일요일")
            ),
            info.copy(weekendHours = null).todayParts(saturday)
        )
    }

    @Test
    fun `값이 하나도 없으면 빈 목록`() {
        val empty = info.copy(
            weekdayHours = null,
            weekdayAdoptionHours = null,
            weekendHours = null,
            closedDay = "  "
        )
        assertTrue(empty.todayParts(wednesday).isEmpty())
        assertTrue(empty.todayParts(saturday).isEmpty())
    }
}
