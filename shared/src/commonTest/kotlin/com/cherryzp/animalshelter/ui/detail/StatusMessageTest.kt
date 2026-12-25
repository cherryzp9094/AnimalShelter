package com.cherryzp.animalshelter.ui.detail

import com.cherryzp.animalshelter.model.AnimalStatus
import com.cherryzp.animalshelter.resources.Res
import com.cherryzp.animalshelter.resources.status_message_ask
import com.cherryzp.animalshelter.resources.status_message_ask_adoption
import com.cherryzp.animalshelter.resources.status_message_closing
import com.cherryzp.animalshelter.resources.status_message_days_left
import com.cherryzp.animalshelter.resources.status_message_ended
import com.cherryzp.animalshelter.resources.status_message_noticing
import com.cherryzp.animalshelter.resources.status_message_period_over
import com.cherryzp.animalshelter.resources.status_message_protecting
import com.cherryzp.animalshelter.resources.status_message_reason
import com.cherryzp.animalshelter.resources.status_message_today
import com.cherryzp.animalshelter.resources.status_message_until
import com.cherryzp.animalshelter.resources.status_message_until_year
import com.cherryzp.animalshelter.resources.status_unknown
import com.cherryzp.animalshelter.ui.common.UiText
import com.cherryzp.animalshelter.ui.common.pluralText
import com.cherryzp.animalshelter.ui.common.uiText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDate

/** 상세의 상태 안내 문장(03 2.3) — 상태마다 하나씩. */
class StatusMessageTest {
    private val today = LocalDate(2026, 12, 22)

    private fun AnimalStatus.message(end: LocalDate? = null, reason: String? = null) =
        toMessage(today, end, reason)

    @Test
    fun `공고중이면 남은 날과 끝나는 날, 해가 다르면 연도를 붙인다`() {
        assertEquals(
            StatusMessage(
                uiText(Res.string.status_message_noticing),
                listOf(
                    pluralText(Res.plurals.status_message_days_left, 10),
                    uiText(Res.string.status_message_until_year, 2027, 1, 1)
                ),
                isNoticing = true
            ),
            AnimalStatus.Noticing(10).message(LocalDate(2027, 1, 1))
        )
    }

    @Test
    fun `마감이 사흘 안이면 남은 날을 앞에 쓴다`() {
        listOf(1, 3).forEach { days ->
            assertEquals(
                StatusMessage(
                    pluralText(Res.plurals.status_message_closing, days),
                    listOf(uiText(Res.string.status_message_until, 12, 22 + days)),
                    isNoticing = true
                ),
                AnimalStatus.Noticing(days).message(LocalDate(2026, 12, 22 + days))
            )
        }
    }

    @Test
    fun `오늘 끝나면 오늘이라고 쓴다`() {
        assertEquals(
            StatusMessage(
                uiText(Res.string.status_message_today),
                listOf(uiText(Res.string.status_message_until, 12, 22)),
                isNoticing = true
            ),
            AnimalStatus.Noticing(0).message(today)
        )
    }

    @Test
    fun `보호중이면 공고가 끝났음과 입양 확인을 안내한다`() {
        assertEquals(
            StatusMessage(
                uiText(Res.string.status_message_protecting),
                listOf(
                    uiText(Res.string.status_message_period_over),
                    uiText(Res.string.status_message_ask_adoption)
                ),
                isNoticing = false
            ),
            AnimalStatus.Protecting.message(LocalDate(2026, 12, 1))
        )
    }

    @Test
    fun `보호중인데 종료일을 모르면 공고가 끝났다고 하지 않는다`() {
        assertEquals(
            listOf<UiText>(uiText(Res.string.status_message_ask_adoption)),
            AnimalStatus.Protecting.message().body
        )
    }

    @Test
    fun `종료면 공식 사유를 그대로 쓰고 없으면 줄을 뺀다`() {
        val ended = AnimalStatus.Ended("반환")
        assertEquals(
            StatusMessage(
                uiText(Res.string.status_message_ended),
                listOf(uiText(Res.string.status_message_reason, "반환")),
                isNoticing = false
            ),
            ended.message()
        )
        assertEquals(
            listOf<UiText>(uiText(Res.string.status_message_reason, "주인 반환")),
            ended.message(reason = "주인 반환").body
        )
        assertEquals(emptyList(), AnimalStatus.Ended(null).message().body)
    }

    @Test
    fun `모르는 상태는 원문을 그대로 쓴다`() {
        val ask = listOf(uiText(Res.string.status_message_ask))
        assertEquals(
            StatusMessage(UiText.Raw("이송중"), ask, isNoticing = false),
            AnimalStatus.Unknown("이송중").message()
        )
        assertEquals(
            StatusMessage(uiText(Res.string.status_unknown), ask, isNoticing = false),
            AnimalStatus.Unknown(null).message()
        )
    }
}
