package com.cherryzp.animalshelter.ui.shelter

import com.cherryzp.animalshelter.model.ShelterInfo
import com.cherryzp.animalshelter.model.TimeRange
import com.cherryzp.animalshelter.model.isKoreanHoliday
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
import com.cherryzp.animalshelter.ui.common.UiText
import com.cherryzp.animalshelter.ui.common.uiText
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

// 보호소 운영시간 문구(브리핑 B7, 순수 함수). 상세의 보호소 카드와 보호소 정보 화면이 같이 쓴다.

/** 운영·분양 시간 한 칸: `00:00~24:00`이면 "24시간", 아니면 "09:00~18:00". */
fun TimeRange.toUiText(): UiText =
    if (isAllDay) uiText(Res.string.hours_all_day) else uiText(Res.string.hours_range, start, end)

/** 토·일이면 주말 값을 쓴다. 공휴일은 [todayParts]가 따로 본다. */
fun LocalDate.isWeekend(): Boolean =
    dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY

/** `closedDay` 원문이 쓰는 요일 이름. */
private val WeekdayNames = mapOf(
    DayOfWeek.MONDAY to "월요일",
    DayOfWeek.TUESDAY to "화요일",
    DayOfWeek.WEDNESDAY to "수요일",
    DayOfWeek.THURSDAY to "목요일",
    DayOfWeek.FRIDAY to "금요일",
    DayOfWeek.SATURDAY to "토요일",
    DayOfWeek.SUNDAY to "일요일"
)
private const val HOLIDAY = "공휴일"
private const val ALWAYS_OPEN = "연중무휴"

/**
 * 오늘(서울) 요약의 부분. 화면이 " · "로 잇는다. 값이 하나도 없으면 빈 목록.
 * - 오늘이 쉬는 요일·공휴일이면 운영시간을 내지 않고 "오늘은 쉬는 날이에요(일요일)" — 시간이 24시간이어도 같다.
 * - 공휴일인데 공휴일에 쉬는지 모르면 시간 대신 전화 확인을 권한다.
 * - 공휴일표가 없는 해([isKoreanHoliday]가 null)에는 "오늘"이라고 하지 않고 "평일 09:00~18:00"으로.
 * - 쉬는 날·주말 시간을 모르면 모른다고 적는다. 끝에는 늘 전화 확인을 붙인다(자료가 몇 년 된 곳이 있다).
 */
fun ShelterInfo.todayParts(today: LocalDate): List<UiText> {
    val closed = closedDay?.split('+')?.map { it.trim() }?.filter { it.isNotEmpty() }.orEmpty()
    val anyHours = listOfNotNull(
        weekdayHours,
        weekendHours,
        weekdayAdoptionHours,
        weekendAdoptionHours
    ).isNotEmpty()
    if (!anyHours && closed.isEmpty()) return emptyList()

    val callFirst = uiText(Res.string.today_call_first)
    val weekday = WeekdayNames.getValue(today.dayOfWeek)
    if (weekday in closed) return listOf(uiText(Res.string.today_is_closed, weekday), callFirst)

    val holiday = today.isKoreanHoliday()
    if (holiday == true && HOLIDAY in closed) {
        return listOf(uiText(Res.string.today_is_closed, HOLIDAY), callFirst)
    }
    if (holiday == true && ALWAYS_OPEN !in closed) {
        return listOf(uiText(Res.string.today_holiday_unsure))
    }

    val weekend = today.isWeekend()
    val hoursLabel = when {
        holiday != null -> Res.string.today_hours
        weekend -> Res.string.weekend_hours
        else -> Res.string.weekday_hours
    }
    val hours = if (weekend) weekendHours else weekdayHours
    val adoption = if (weekend) weekendAdoptionHours else weekdayAdoptionHours
    val weekendUnknown = weekend && hours == null
    return buildList {
        hours?.let { add(uiText(hoursLabel, it.toUiText())) }
        if (weekendUnknown) add(uiText(Res.string.weekend_unknown))
        adoption?.let { add(uiText(Res.string.today_adoption, it.toUiText())) }
        add(
            when {
                closed.isEmpty() -> uiText(Res.string.closed_unknown)
                closed == listOf(ALWAYS_OPEN) -> UiText.Raw(ALWAYS_OPEN)
                else -> uiText(Res.string.today_closed, closed.joinToString(", "))
            }
        )
        if (!weekendUnknown) add(callFirst)
    }
}
