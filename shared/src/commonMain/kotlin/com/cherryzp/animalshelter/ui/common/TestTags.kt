package com.cherryzp.animalshelter.ui.common

/**
 * UI 흐름 테스트가 로케일과 무관하게 찾는 태그(브리핑 C6). 화면 동작에는 영향이 없다.
 */
object TestTags {
    const val OPEN_FILTER = "open_filter"
    const val OPEN_BOOKMARKS = "open_bookmarks"
    const val DETAIL_BOOKMARK = "detail_bookmark"
    const val DETAIL_TITLE = "detail_title"
    const val DETAIL_SCROLL = "detail_scroll"
    const val DETAIL_SHARE = "detail_share"
    const val FILTER_MORE = "filter:more"
    const val FILTER_APPLY = "filter_apply"
    const val QUICK_CHIPS = "quick_chips"
    const val QUICK_NOTICING = "quick_noticing"
    const val CONDITION_ROW = "condition_row"
    const val SORT_BUTTON = "sort_button"
    const val LIST_TOP_BAR = "list_top_bar"
    const val BOOKMARKS_TOP_BAR = "bookmarks_top_bar"
    const val ANIMAL_GRID = "animal_grid"
    const val LICENSES_SCROLL = "licenses_scroll"

    fun card(desertionNo: String): String = "card:$desertionNo"

    fun cardBookmark(desertionNo: String): String = "card_bookmark:$desertionNo"

    /** 목록의 빠른 축종 칩(`null`이면 모든 동물). */
    fun quickKind(kind: Any?): String = "quick_kind:${kind ?: "all"}"

    /** 상세 요약 격자의 항목(0부터, 3e E1). */
    fun summaryItem(index: Int): String = "summary_item:$index"

    /** 라이선스 화면 묶음의 [전문 보기]/[전문 접기](5a O1). */
    fun licenseToggle(groupKey: String): String = "license_toggle:$groupKey"

    /** 필터 세그먼트 하나: 묶음 이름 + 값(`null`이면 "all"). */
    fun choice(group: String, value: Any?): String = "choice:$group:${value ?: "all"}"
}
