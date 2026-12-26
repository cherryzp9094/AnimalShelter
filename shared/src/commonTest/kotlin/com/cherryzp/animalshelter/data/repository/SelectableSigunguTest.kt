package com.cherryzp.animalshelter.data.repository

import com.cherryzp.animalshelter.model.Sigungu
import kotlin.test.Test
import kotlin.test.assertEquals

/** 고르면 늘 0건이 되는 시군구 줄은 고를 수 없다. */
class SelectableSigunguTest {
    private fun sigungu(upr: String, vararg entries: Pair<String, String>) =
        entries.map { (code, name) -> Sigungu(upr, code, name) }

    private fun List<Sigungu>.names(sido: String) = selectable(sido).map { it.name }

    @Test
    fun `시도 자신과 공고가 없는 구를 뺀다`() {
        val list = sigungu(
            "6410000",
            "4090000" to "안산시",
            "6410000" to "경기도",
            "6419998" to "경기도",
            "3760000" to "권선구",
            "3740000" to "수원시"
        )
        assertEquals(listOf("안산시", "수원시"), list.names("6410000"))
    }

    @Test
    fun `상위 코드가 비어 온 시도 자신도 뺀다`() {
        val list = listOf(
            Sigungu("", "6410000", "경기도"),
            Sigungu("6410000", "4160000", "가평군")
        )
        assertEquals(listOf("가평군"), list.names("6410000"))
    }

    @Test
    fun `가정보호는 지역이 아니라서 뺀다`() {
        val list = sigungu("6110000", "6119999" to "가정보호", "3220000" to "강남구")
        assertEquals(listOf("강남구"), list.names("6110000"))
    }

    @Test
    fun `창원시는 공고가 있는 하나만 남긴다`() {
        val list = sigungu(
            "6480000",
            "5280000" to "창원시",
            "5320000" to "창원시",
            "5670000" to "창원시"
        )
        assertEquals(listOf("5670000"), list.selectable("6480000").map { it.code })
    }

    @Test
    fun `세종은 하나뿐인 줄을 남긴다`() {
        val list = sigungu("5690000", "5690000" to "세종특별자치시")
        assertEquals(listOf("세종특별자치시"), list.names("5690000"))
    }

    @Test
    fun `제주는 시로 나누지 않는다`() {
        val list = sigungu(
            "6500000",
            "6520000" to "서귀포시",
            "6510000" to "제주시",
            "6500000" to "제주특별자치도"
        )
        assertEquals(emptyList(), list.names("6500000"))
    }
}
