package com.cherryzp.animalshelter.ui.list

import com.cherryzp.animalshelter.model.AnimalKind
import com.cherryzp.animalshelter.model.Neutered
import com.cherryzp.animalshelter.model.NoticeState
import com.cherryzp.animalshelter.model.SearchFilter
import com.cherryzp.animalshelter.model.Sex
import com.cherryzp.animalshelter.model.SortOrder
import com.cherryzp.animalshelter.resources.Res
import com.cherryzp.animalshelter.resources.chip_include_deaths
import com.cherryzp.animalshelter.resources.condition_all_regions
import com.cherryzp.animalshelter.resources.date_default
import com.cherryzp.animalshelter.resources.date_last_7
import com.cherryzp.animalshelter.resources.date_range
import com.cherryzp.animalshelter.resources.kind_other
import com.cherryzp.animalshelter.resources.neuter_unknown
import com.cherryzp.animalshelter.resources.neuter_yes
import com.cherryzp.animalshelter.resources.sex_female
import com.cherryzp.animalshelter.resources.sex_unknown
import com.cherryzp.animalshelter.resources.state_protect
import com.cherryzp.animalshelter.ui.common.UiText
import com.cherryzp.animalshelter.ui.common.uiText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDate

/** 조건 한 줄 요약: 순서, 늘 있는 지역·접수일, 빠른 칩과 겹치지 않기. */
class ConditionPartsTest {
    private val today = LocalDate(2026, 11, 4)
    private val nationwide = uiText(Res.string.condition_all_regions)
    private val month = uiText(Res.string.date_default)
    private val deaths = uiText(Res.string.chip_include_deaths)

    private fun parts(filter: SearchFilter, sort: SortOrder = SortOrder.LATEST) =
        conditionParts(filter, sort, today)

    @Test
    fun `조건이 없어도 전국·최근 1개월은 알린다`() {
        assertEquals(listOf(nationwide, month), parts(SearchFilter()))
    }

    @Test
    fun `품종·지역·날짜·상태·성별·중성화 순, 축종은 칩에 있어 뺀다`() {
        val full = SearchFilter(
            kind = AnimalKind.CAT,
            kindCode = "000116",
            kindName = "한국 고양이",
            sidoCode = "6110000",
            sidoName = "서울특별시",
            sigunguCode = "3220000",
            sigunguName = "강남구",
            state = NoticeState.PROTECT,
            dateFrom = LocalDate(2026, 10, 29),
            dateTo = today,
            sex = Sex.FEMALE,
            neutered = Neutered.YES
        )
        assertEquals(
            listOf(
                UiText.Raw("한국 고양이"),
                UiText.Raw("서울특별시 강남구"),
                uiText(Res.string.date_last_7),
                uiText(Res.string.state_protect),
                uiText(Res.string.sex_female),
                uiText(Res.string.neuter_yes)
            ),
            parts(full)
        )
    }

    @Test
    fun `기타 축종은 칩이 없으므로 맨 앞에, 공고중은 칩이 있으므로 뺀다`() {
        val filter = SearchFilter(kind = AnimalKind.OTHER, state = NoticeState.NOTICE)
        assertEquals(listOf(uiText(Res.string.kind_other), nationwide, month), parts(filter))
    }

    @Test
    fun `보호소를 골랐으면 지역은 보호소 이름, 그 밖의 날짜는 범위`() {
        val filter = SearchFilter(
            sidoCode = "6110000",
            sidoName = "서울특별시",
            shelterRegNo = "311322200900001",
            shelterName = "서울동물복지지원센터",
            dateFrom = LocalDate(2026, 10, 1),
            dateTo = LocalDate(2026, 10, 15)
        )
        assertEquals(
            listOf(UiText.Raw("서울동물복지지원센터"), uiText(Res.string.date_range, "10-01", "10-15")),
            parts(filter)
        )
    }

    @Test
    fun `성별·중성화는 라벨 없이 혼자 읽히는 문구(F2)`() {
        assertEquals(
            listOf(uiText(Res.string.sex_unknown), uiText(Res.string.neuter_unknown)),
            parts(SearchFilter(sex = Sex.UNKNOWN, neutered = Neutered.UNKNOWN)).takeLast(2)
        )
    }

    @Test
    fun `사망 포함은 켬·상태 전체·최신순일 때만(5d U5)`() {
        val on = SearchFilter(includeEndedByDeath = true)
        assertEquals(listOf(nationwide, month, deaths), parts(on))
        assertEquals(listOf(nationwide, month), parts(on.copy(state = NoticeState.NOTICE)))
        assertEquals(listOf(nationwide, month), parts(on, SortOrder.CLOSING_SOON))
    }

    @Test
    fun `마감 임박순은 공고중 고정이라 보호중을 적지 않는다`() {
        val filter = SearchFilter(state = NoticeState.PROTECT)
        assertEquals(listOf(nationwide, month), parts(filter, SortOrder.CLOSING_SOON))
    }
}
