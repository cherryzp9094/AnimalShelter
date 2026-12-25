package com.cherryzp.animalshelter.ui.common

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** 사진이 연달아 안 받아질 때만 목록 위에 알린다. */
class PhotoFailuresTest {
    @Test
    fun `서로 다른 세 장이 실패하면 알리고 하나라도 받으면 거둔다`() {
        val failures = PhotoFailures()
        failures.record("A", loaded = false)
        failures.record("A", loaded = false)
        failures.record("B", loaded = false)
        assertFalse(failures.isFailing)

        failures.record("C", loaded = false)
        assertTrue(failures.isFailing)

        failures.record("D", loaded = true)
        assertFalse(failures.isFailing)
    }
}
