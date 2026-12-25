package com.cherryzp.animalshelter.model

import kotlinx.datetime.LocalDate

/** 공휴일표가 아는 기간. 해가 바뀌기 전에 다음 해 월력요항(한국천문연구원)을 보고 표와 함께 늘린다. */
private val KnownRange = LocalDate(2026, 11, 1)..LocalDate(2027, 12, 31)

/** 관공서 공휴일(대체공휴일 포함, 일요일은 요일로 따로 본다) — [KnownRange] 안. 월 * 100 + 일. */
private val Holidays: Map<Int, Set<Int>> = mapOf(
    2026 to setOf(1225),
    2027 to setOf(
        101,
        // 설날 연휴와 대체
        206, 207, 208, 209,
        301,
        // 노동절
        501, 503,
        // 어린이날, 부처님오신날
        505, 513,
        606,
        // 제헌절과 대체
        717, 719,
        // 광복절과 대체
        815, 816,
        // 추석 연휴
        914, 915, 916,
        // 개천절과 대체, 한글날과 대체
        1003, 1004, 1009, 1011,
        // 성탄절과 대체
        1225, 1227
    )
)

/** 이 날이 공휴일인가. 표에 없는 기간이면 null — "모른다"를 "아니다"로 답하지 않는다. */
fun LocalDate.isKoreanHoliday(): Boolean? {
    if (this !in KnownRange) return null
    return (month.ordinal + 1) * 100 + day in Holidays[year].orEmpty()
}
