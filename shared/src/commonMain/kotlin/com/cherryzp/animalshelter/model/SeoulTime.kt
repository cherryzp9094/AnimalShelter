package com.cherryzp.animalshelter.model

import kotlin.time.Clock
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.UtcOffset
import kotlinx.datetime.asTimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn

/**
 * 서울 시간(UTC+9 고정, D2). Wasm/JS에는 시간대 DB가 없어 `TimeZone.of("Asia/Seoul")`을 쓰지 않는다.
 * 한국은 1988년 뒤 일광절약시간이 없으므로 고정 오프셋이 정확하다.
 */
val SeoulTimeZone: TimeZone = UtcOffset(hours = 9).asTimeZone()

/** 서울 기준 오늘. 상태 판정의 `today`로 넘긴다. */
fun Clock.todayInSeoul(): LocalDate = todayIn(SeoulTimeZone)

/**
 * 서울 기준 오늘을 구독할 때 한 번, 그 뒤 서울 자정마다 낸다. 화면으로 돌아오면(`WhileSubscribed` 재구독) 다시 읽는다.
 * 자정까지 기다렸는데 시계가 가지 않았으면 멈춘다 — 고정 시계에서 끝없이 돌지 않게.
 */
fun Clock.seoulTodayStream(): Flow<LocalDate> = flow {
    while (true) {
        val now = now()
        val today = now.toLocalDateTime(SeoulTimeZone).date
        emit(today)
        val midnight = today.plus(1, DateTimeUnit.DAY).atStartOfDayIn(SeoulTimeZone)
        delay(midnight - now)
        if (now() <= now) return@flow
    }
}.distinctUntilChanged()
