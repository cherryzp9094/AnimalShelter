package com.cherryzp.animalshelter.ui.common

import kotlin.test.Test
import kotlin.test.assertEquals

/** 한글 낱말 안쪽만 잇고 띄어쓰기·기호에서는 끊기게 둔다. */
class KeepWordsTest {
    private fun shown(text: String) = text.keepWords().replace('\u2060', '|')

    @Test
    fun `한글에 붙은 글자와 숫자만 잇는다`() {
        assertEquals("12|월 접|수", shown("12월 접수"))
        assertEquals("전|국, 최|근 1|개|월", shown("전국, 최근 1개월"))
        assertEquals("9.3kg · D-10", shown("9.3kg · D-10"))
        assertEquals("", shown(""))
    }
}
