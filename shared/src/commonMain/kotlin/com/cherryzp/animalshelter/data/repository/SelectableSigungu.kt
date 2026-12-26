package com.cherryzp.animalshelter.data.repository

import com.cherryzp.animalshelter.model.Sigungu

/** 제주. 공고가 거의 다 도 이름(6500000)에 걸리고 시로는 갈리지 않는다. */
private const val JEJU_CODE = "6500000"

/** "가정보호"·이름 없는 줄·시도 이름 중복에 붙는 끝자리. 지역이 아니다. */
private val pseudoCodeEndings = listOf("9998", "9999")

/**
 * 공고가 걸리지 않는 옛 코드(2026-09-26~12-26 공고 20,111건 대조). 수원·용인은 시 코드에, 창원은 5670000에,
 * 연기군은 세종에 공고가 있다.
 */
private val emptyCodes = setOf(
    "3760000", // 경기 권선구
    "5630000", // 경기 기흥구
    "5610000", // 경기 영통구
    "3750000", // 경기 장안구
    "3770000", // 경기 팔달구
    "5280000", // 경남 창원시(중복)
    "5320000", // 경남 창원시(중복)
    "4560000" // 충남 연기군
)

/**
 * 고르면 늘 0건이 되는 줄을 뺀 시군구. API는 시도 자신("경기도")과 없어진 구를 시군구로 함께 준다.
 * 시도 자신을 고르려던 사람은 "전체"가 맞다. 세종은 자기 이름 한 줄이 전부라 남긴다.
 * 시도 자신의 줄에는 `uprCd`가 없기도 해서 고른 시도 코드와 견준다. 저장된 표에도 걸리게 받을 때가 아니라 내보낼 때 거른다.
 */
internal fun List<Sigungu>.selectable(sidoCode: String): List<Sigungu> {
    if (size <= 1) return this
    if (sidoCode == JEJU_CODE) return emptyList()
    return filterNot { sigungu ->
        sigungu.code == sidoCode ||
            sigungu.code in emptyCodes ||
            pseudoCodeEndings.any(sigungu.code::endsWith)
    }
}
