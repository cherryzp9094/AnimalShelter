package com.cherryzp.animalshelter.ui.common

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow

private const val WORD_JOINER = '\u2060'

/**
 * 한글 낱말이 줄 끝에서 끊기지 않게 한다("12월 24일 접/수" → 낱말째 다음 줄). 웹의 글 엔진은 한글을 글자마다 끊고
 * `WordBreak.Phrase`를 따르지 않아, 한글과 이어진 글자 사이에 보이지 않는 이음 문자(U+2060)를 넣는다.
 * 낱말이 한 줄보다 길면 그때만 중간에서 끊긴다.
 *
 * 눈에 보이는 글에만 쓴다 — 화면 읽기 이름·복사·공유에는 원문을 준다.
 */
fun String.keepWords(): String = buildString(length * 2) {
    this@keepWords.forEachIndexed { i, c ->
        val previous = this@keepWords.getOrNull(i - 1)
        if (previous != null && joins(previous, c)) append(WORD_JOINER)
        append(c)
    }
}

private fun joins(a: Char, b: Char): Boolean =
    (a.isHangul() && (b.isLetterOrDigit())) || (b.isHangul() && a.isLetterOrDigit())

private fun Char.isHangul(): Boolean = this in '\uAC00'..'\uD7A3'

/** 낱말이 끊기지 않는 글. 화면 읽기에는 원문을 준다. */
@Composable
fun WordText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    onTextLayout: (TextLayoutResult) -> Unit = {},
) {
    Text(
        text = text.keepWords(),
        style = style,
        color = color,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = onTextLayout,
        modifier = modifier.semantics { this.text = AnnotatedString(text) }
    )
}
