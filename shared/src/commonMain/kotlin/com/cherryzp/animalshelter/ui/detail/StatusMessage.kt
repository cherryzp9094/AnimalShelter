package com.cherryzp.animalshelter.ui.detail

import androidx.compose.runtime.Immutable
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
import com.cherryzp.animalshelter.ui.common.CLOSING_SOON_DAYS
import com.cherryzp.animalshelter.ui.common.UiText
import com.cherryzp.animalshelter.ui.common.pluralText
import com.cherryzp.animalshelter.ui.common.uiText
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number

/**
 * 상세 이름 아래의 상태 안내: 굵은 한 줄([title])과 그 아래 문장들([body], 띄어쓰기로 잇는다).
 * @property isNoticing 공고 기간이면 true(분홍 바탕), 아니면 false(베이지)
 */
@Immutable
data class StatusMessage(val title: UiText, val body: List<UiText>, val isNoticing: Boolean)

/** 상태 → 안내 문장. 값을 모르는 문장은 뺀다. [endReason]은 공식 값 그대로. */
fun AnimalStatus.toMessage(
    today: LocalDate,
    noticeEnd: LocalDate?,
    endReason: String?,
): StatusMessage = when (this) {
    is AnimalStatus.Noticing -> {
        val until = noticeEnd?.untilText(today)
        when {
            daysLeft <= 0 -> noticing(uiText(Res.string.status_message_today), until)

            daysLeft <= CLOSING_SOON_DAYS ->
                noticing(pluralText(Res.plurals.status_message_closing, daysLeft), until)

            else -> noticing(
                uiText(Res.string.status_message_noticing),
                pluralText(Res.plurals.status_message_days_left, daysLeft),
                until
            )
        }
    }

    AnimalStatus.Protecting -> StatusMessage(
        title = uiText(Res.string.status_message_protecting),
        body = listOfNotNull(
            // 공고 종료일이 없으면 "공고 기간이 끝났다"고 하지 않는다
            uiText(Res.string.status_message_period_over).takeIf { noticeEnd != null },
            uiText(Res.string.status_message_ask_adoption)
        ),
        isNoticing = false
    )

    is AnimalStatus.Ended -> StatusMessage(
        title = uiText(Res.string.status_message_ended),
        body = listOfNotNull(
            (endReason ?: reason)?.let { uiText(Res.string.status_message_reason, it) }
        ),
        isNoticing = false
    )

    is AnimalStatus.Unknown -> StatusMessage(
        title = raw?.let { UiText.Raw(it) } ?: uiText(Res.string.status_unknown),
        body = listOf(uiText(Res.string.status_message_ask)),
        isNoticing = false
    )
}

private fun noticing(title: UiText, vararg body: UiText?) =
    StatusMessage(title, listOfNotNull(*body), isNoticing = true)

/** "1월 1일까지예요." — 올해와 해가 다르면 연도를 붙인다. */
private fun LocalDate.untilText(today: LocalDate): UiText = if (year == today.year) {
    uiText(Res.string.status_message_until, month.number, day)
} else {
    uiText(Res.string.status_message_until_year, year, month.number, day)
}
