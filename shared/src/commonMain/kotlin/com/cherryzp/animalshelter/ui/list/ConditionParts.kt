package com.cherryzp.animalshelter.ui.list

import com.cherryzp.animalshelter.model.AnimalKind
import com.cherryzp.animalshelter.model.NoticeState
import com.cherryzp.animalshelter.model.SearchFilter
import com.cherryzp.animalshelter.model.SortOrder
import com.cherryzp.animalshelter.model.showsEndedByDeath
import com.cherryzp.animalshelter.resources.Res
import com.cherryzp.animalshelter.resources.chip_include_deaths
import com.cherryzp.animalshelter.resources.condition_all_regions
import com.cherryzp.animalshelter.resources.date_default
import com.cherryzp.animalshelter.resources.date_last_30
import com.cherryzp.animalshelter.resources.date_last_7
import com.cherryzp.animalshelter.resources.date_range
import com.cherryzp.animalshelter.resources.kind_other
import com.cherryzp.animalshelter.resources.state_protect
import com.cherryzp.animalshelter.ui.common.QuickDate
import com.cherryzp.animalshelter.ui.common.UiText
import com.cherryzp.animalshelter.ui.common.formatShortDate
import com.cherryzp.animalshelter.ui.common.quickDateOf
import com.cherryzp.animalshelter.ui.common.toUiText
import com.cherryzp.animalshelter.ui.common.uiText
import kotlinx.datetime.LocalDate

/**
 * 조건 한 줄 요약의 조각: (기타 축종) · 품종 · 지역 · 접수일 · 상태 · 성별 · 중성화 순. 지역과 접수일은 늘 있다 —
 * 고르지 않았으면 "전국", "최근 1개월"(API 기본 기간이라 안 고른 것도 알려야 한다).
 * 개·고양이·공고중은 바로 위 빠른 조건 칩이 보이므로 넣지 않는다. 마감 임박순은 공고중 고정이라 다른 상태가 없다.
 * 이름은 [SearchFilter]의 표시 이름만 쓴다 — 코드표를 부르지 않는다(03 4절 1번).
 */
fun conditionParts(filter: SearchFilter, sort: SortOrder, today: LocalDate): List<UiText> =
    buildList {
        if (filter.kind == AnimalKind.OTHER) add(uiText(Res.string.kind_other))
        if (filter.kindCode != null) filter.kindName?.let { add(UiText.Raw(it)) }
        add(
            regionName(filter)?.let { UiText.Raw(it) }
                ?: uiText(Res.string.condition_all_regions)
        )
        add(dateText(filter, today))
        if (sort != SortOrder.CLOSING_SOON) {
            if (filter.state == NoticeState.PROTECT) add(uiText(Res.string.state_protect))
            if (filter.showsEndedByDeath) add(uiText(Res.string.chip_include_deaths))
        }
        filter.sex?.let { add(it.toUiText()) }
        filter.neutered?.let { add(it.toUiText()) }
    }

/** 보호소를 골랐으면 그 이름, 아니면 "시도 시군구", 고르지 않았으면 null. */
internal fun regionName(filter: SearchFilter): String? {
    if (filter.shelterRegNo != null) filter.shelterName?.let { return it }
    val names = listOfNotNull(
        filter.sidoName.takeIf { filter.sidoCode != null },
        filter.sigunguName.takeIf { filter.sigunguCode != null }
    )
    return names.joinToString(" ").ifEmpty { null }
}

private fun dateText(filter: SearchFilter, today: LocalDate): UiText {
    val from = filter.dateFrom
    val to = filter.dateTo
    if (from == null && to == null) return uiText(Res.string.date_default)
    return when (quickDateOf(filter, today)) {
        QuickDate.LAST_7 -> uiText(Res.string.date_last_7)

        QuickDate.LAST_30 -> uiText(Res.string.date_last_30)

        else -> uiText(
            Res.string.date_range,
            from?.let { formatShortDate(it, today) }.orEmpty(),
            to?.let { formatShortDate(it, today) }.orEmpty()
        )
    }
}
