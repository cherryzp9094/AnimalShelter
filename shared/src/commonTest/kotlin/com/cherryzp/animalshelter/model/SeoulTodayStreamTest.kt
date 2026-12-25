package com.cherryzp.animalshelter.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class SeoulTodayStreamTest {
    @Test
    fun `서울 자정에 날짜가 바뀌고, 멈춘 시계에서는 한 번만 낸다`() = runTest {
        val start = Instant.parse("2026-12-25T14:59:00Z") // 서울 23:59
        val moving = object : Clock {
            override fun now(): Instant = start + currentTime.milliseconds
        }
        assertEquals(
            listOf(LocalDate(2026, 12, 25), LocalDate(2026, 12, 26)),
            moving.seoulTodayStream().take(2).toList()
        )
        val frozen = object : Clock {
            override fun now(): Instant = start
        }
        assertEquals(listOf(LocalDate(2026, 12, 25)), frozen.seoulTodayStream().toList())
    }
}
